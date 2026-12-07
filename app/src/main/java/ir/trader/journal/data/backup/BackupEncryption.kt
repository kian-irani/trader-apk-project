package ir.trader.journal.data.backup

import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Password-based authenticated encryption for portable local backups.
 *
 * The passphrase is never persisted. AES-GCM authenticates both the payload and its
 * metadata; PBKDF2 derives a fresh key from a per-backup random salt.
 */
object BackupEncryption {
    private const val HEADER = "LTA_BACKUP_V1."
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128
    private const val KEY_BITS = 256
    private const val PBKDF2_ITERATIONS = 210_000
    private val random = SecureRandom()

    fun encrypt(plainText: String, passphrase: CharArray): String {
        require(plainText.isNotEmpty()) { "Backup payload is empty" }
        validatePassphrase(passphrase)
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(passphrase, salt), GCMParameterSpec(TAG_BITS, iv))
        val encrypted = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        val payload = ByteBuffer.allocate(salt.size + iv.size + encrypted.size)
            .put(salt).put(iv).put(encrypted).array()
        return HEADER + Base64.getUrlEncoder().withoutPadding().encodeToString(payload)
    }

    fun decrypt(encryptedBackup: String, passphrase: CharArray): String {
        validatePassphrase(passphrase)
        require(encryptedBackup.startsWith(HEADER)) { "Unsupported backup format" }
        val payload = runCatching {
            Base64.getUrlDecoder().decode(encryptedBackup.removePrefix(HEADER))
        }.getOrElse { throw IllegalArgumentException("Backup payload is malformed", it) }
        require(payload.size > SALT_BYTES + IV_BYTES + TAG_BITS / 8) { "Backup payload is truncated" }
        val buffer = ByteBuffer.wrap(payload)
        val salt = ByteArray(SALT_BYTES).also(buffer::get)
        val iv = ByteArray(IV_BYTES).also(buffer::get)
        val ciphertext = ByteArray(buffer.remaining()).also(buffer::get)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(passphrase, salt), GCMParameterSpec(TAG_BITS, iv))
        val plaintext = try {
            cipher.doFinal(ciphertext)
        } catch (error: AEADBadTagException) {
            throw IllegalArgumentException("Backup password is incorrect or the file was modified", error)
        }
        return String(plaintext, StandardCharsets.UTF_8)
    }

    private fun validatePassphrase(passphrase: CharArray) {
        require(passphrase.size in 12..128) { "Backup passphrase must contain 12 to 128 characters" }
    }

    private fun deriveKey(passphrase: CharArray, salt: ByteArray): SecretKeySpec {
        val copy = passphrase.copyOf()
        val spec = PBEKeySpec(copy, salt, PBKDF2_ITERATIONS, KEY_BITS)
        return try {
            val encoded = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).encoded
            try {
                SecretKeySpec(encoded, "AES")
            } finally {
                encoded.fill(0)
            }
        } finally {
            spec.clearPassword()
            copy.fill('\u0000')
        }
    }
}
