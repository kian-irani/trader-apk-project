package ir.trader.journal.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupEncryptionTest {
    @Test fun encryptsAndDecryptsWithAuthenticatedRandomizedPayloads() {
        val plaintext = """{"schemaVersion":1,"private":"local data"}"""
        val first = BackupEncryption.encrypt(plaintext, "a-long-passphrase-123".toCharArray())
        val second = BackupEncryption.encrypt(plaintext, "a-long-passphrase-123".toCharArray())

        assertNotEquals(first, second)
        assertEquals(plaintext, BackupEncryption.decrypt(first, "a-long-passphrase-123".toCharArray()))
        assertEquals(plaintext, BackupEncryption.decrypt(second, "a-long-passphrase-123".toCharArray()))
    }

    @Test fun rejectsWrongPassphraseAndTamperedPayload() {
        val encrypted = BackupEncryption.encrypt("backup", "correct-horse-battery".toCharArray())
        assertThrows(IllegalArgumentException::class.java) {
            BackupEncryption.decrypt(encrypted, "incorrect-passphrase".toCharArray())
        }
        val index = encrypted.length - 5
        val replacement = if (encrypted[index] == 'A') "B" else "A"
        val tampered = encrypted.replaceRange(index, index + 1, replacement)
        assertThrows(IllegalArgumentException::class.java) {
            BackupEncryption.decrypt(tampered, "correct-horse-battery".toCharArray())
        }
    }

    @Test fun rejectsUnsupportedTruncatedAndWeakInputs() {
        assertThrows(IllegalArgumentException::class.java) {
            BackupEncryption.encrypt("backup", "short".toCharArray())
        }
        assertThrows(IllegalArgumentException::class.java) {
            BackupEncryption.encrypt("backup", CharArray(129) { 'x' })
        }
        assertThrows(IllegalArgumentException::class.java) {
            BackupEncryption.decrypt("OTHER_FORMAT.payload", "a-long-passphrase-123".toCharArray())
        }
        assertThrows(IllegalArgumentException::class.java) {
            BackupEncryption.decrypt("LTA_BACKUP_V1.AA", "a-long-passphrase-123".toCharArray())
        }
        assertThrows(IllegalArgumentException::class.java) {
            BackupEncryption.encrypt("", "a-long-passphrase-123".toCharArray())
        }
    }
}
