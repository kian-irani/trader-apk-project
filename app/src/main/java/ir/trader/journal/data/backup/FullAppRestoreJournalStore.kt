package ir.trader.journal.data.backup

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Durable redo journal for the cross-store Room + DataStore restore boundary.
 *
 * The journal contains the intended restore snapshot, encrypted with a non-exportable
 * Android Keystore key. DataStore's pending marker is committed atomically with the target
 * reminder snapshot. On process restart, the app replays the Room snapshot before navigation.
 */
interface FullAppRestoreJournalStore {
    suspend fun write(payload: FullAppBackupPayload)
    suspend fun read(): FullAppBackupPayload?
    suspend fun delete()
}

interface RestoreJournalCipher {
    fun encrypt(plainText: ByteArray): ByteArray
    fun decrypt(cipherText: ByteArray): ByteArray
}

class AndroidKeystoreRestoreJournalCipher(
    private val keyAlias: String = DEFAULT_KEY_ALIAS,
) : RestoreJournalCipher {
    override fun encrypt(plainText: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val encrypted = cipher.doFinal(plainText)
        return byteArrayOf(cipher.iv.size.toByte()) + cipher.iv + encrypted
    }

    override fun decrypt(cipherText: ByteArray): ByteArray {
        require(cipherText.size > IV_LENGTH_PREFIX) { "Restore journal is truncated" }
        val ivLength = cipherText[0].toInt() and 0xff
        require(ivLength == GCM_IV_LENGTH && cipherText.size > 1 + ivLength) {
            "Restore journal header is invalid"
        }
        val iv = cipherText.copyOfRange(1, 1 + ivLength)
        val encrypted = cipherText.copyOfRange(1 + ivLength, cipherText.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
        return cipher.doFinal(encrypted)
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(keyAlias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                keyAlias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val DEFAULT_KEY_ALIAS = "ir.trader.journal.full-app-restore-journal.v1"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_BITS = 128
        const val GCM_IV_LENGTH = 12
        const val IV_LENGTH_PREFIX = 1
    }
}

class EncryptedFileFullAppRestoreJournalStore(
    private val file: File,
    private val cipher: RestoreJournalCipher,
) : FullAppRestoreJournalStore {
    constructor(context: Context) : this(
        File(context.noBackupFilesDir, JOURNAL_FILE_NAME),
        AndroidKeystoreRestoreJournalCipher(),
    )

    override suspend fun write(payload: FullAppBackupPayload) = withContext(Dispatchers.IO) {
        val encoded = FullAppBackupCodec.encode(payload).toByteArray(StandardCharsets.UTF_8)
        val encrypted = cipher.encrypt(encoded)
        val parent = file.parentFile ?: error("Restore journal directory is unavailable")
        check(parent.exists() || parent.mkdirs()) { "Cannot create restore journal directory" }
        val temporary = File(parent, "${file.name}.tmp")
        try {
            FileOutputStream(temporary).use { output ->
                output.write(encrypted)
                output.fd.sync()
            }
            Files.move(
                temporary.toPath(),
                file.toPath(),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING,
            )
            Unit
        } finally {
            if (temporary.exists()) temporary.delete()
        }
    }

    override suspend fun read(): FullAppBackupPayload? = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext null
        require(file.isFile && file.length() in 1..MAX_JOURNAL_BYTES) {
            "Restore journal is missing or exceeds the supported size"
        }
        val plain = cipher.decrypt(file.readBytes())
        val json = String(plain, StandardCharsets.UTF_8)
        FullAppBackupCodec.decode(json)
    }

    override suspend fun delete() = withContext(Dispatchers.IO) {
        if (file.exists()) check(file.delete()) { "Cannot remove completed restore journal" }
    }

    private companion object {
        const val JOURNAL_FILE_NAME = "full-app-restore-journal.bin"
        const val MAX_JOURNAL_BYTES = 64L * 1024L * 1024L
    }
}
