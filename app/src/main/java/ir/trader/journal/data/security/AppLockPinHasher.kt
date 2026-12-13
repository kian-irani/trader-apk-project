package ir.trader.journal.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.KeyGenerator
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** A PIN digest protected by a non-exportable Android Keystore pepper. */
fun interface AppLockPinHasher {
    fun hash(pin: CharArray, salt: ByteArray): ByteArray
}

/**
 * Uses a Keystore-backed HMAC pepper before PBKDF2. A copied DataStore file alone is not
 * sufficient to verify guesses offline, and neither the PIN nor the Keystore key is persisted.
 */
class AndroidKeystorePinHasher(
    private val alias: String = DEFAULT_KEY_ALIAS,
    private val iterations: Int = PBKDF2_ITERATIONS,
) : AppLockPinHasher {
    init {
        require(alias.isNotBlank())
        require(iterations >= 100_000)
    }

    override fun hash(pin: CharArray, salt: ByteArray): ByteArray {
        require(pin.isNotEmpty())
        require(salt.size >= MIN_SALT_BYTES)
        val encodedPin = StandardCharsets.UTF_8.encode(CharBuffer.wrap(pin))
        val pinBytes = ByteArray(encodedPin.remaining()).also(encodedPin::get)
        var input: ByteArray? = null
        var peppered: ByteArray? = null
        var password: CharArray? = null
        var spec: PBEKeySpec? = null
        try {
            input = ByteArray(salt.size + pinBytes.size)
            System.arraycopy(salt, 0, input, 0, salt.size)
            System.arraycopy(pinBytes, 0, input, salt.size, pinBytes.size)

            val mac = Mac.getInstance(HMAC_ALGORITHM)
            mac.init(loadOrCreateKey())
            peppered = mac.doFinal(input)
            password = Base64.encodeToString(peppered, Base64.NO_WRAP).toCharArray()
            spec = PBEKeySpec(password, salt, iterations, DERIVED_KEY_BITS)
            return SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
        } finally {
            pinBytes.fill(0)
            input?.fill(0)
            peppered?.fill(0)
            password?.fill('\u0000')
            spec?.clearPassword()
        }
    }

    @Synchronized
    private fun loadOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_HMAC_SHA256, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_SIGN)
                .setDigests(KeyProperties.DIGEST_SHA256)
                .build(),
        )
        return generator.generateKey()
    }

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val HMAC_ALGORITHM = "HmacSHA256"
        private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"
        private const val DEFAULT_KEY_ALIAS = "trader.app-lock.pin-pepper.v1"
        private const val PBKDF2_ITERATIONS = 120_000
        private const val DERIVED_KEY_BITS = 256
        private const val MIN_SALT_BYTES = 16

        internal fun newSalt(random: SecureRandom = SecureRandom()): ByteArray =
            ByteArray(MIN_SALT_BYTES).also(random::nextBytes)
    }
}
