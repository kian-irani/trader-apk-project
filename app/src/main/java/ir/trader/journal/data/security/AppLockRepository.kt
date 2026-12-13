package ir.trader.journal.data.security

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.trader.journal.domain.security.AppLockPolicy
import ir.trader.journal.domain.security.AppLockState
import ir.trader.journal.domain.security.PinValidation
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.appLockDataStore by preferencesDataStore(name = "app_lock")

data class AppLockConfig(
    val enabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val pinConfigured: Boolean = false,
    val state: AppLockState = AppLockState(),
    val backgroundedAtEpochMillis: Long? = null,
)

sealed interface AppLockOperationResult {
    data object Success : AppLockOperationResult
    data object WrongPin : AppLockOperationResult
    data object NotConfigured : AppLockOperationResult
    data object RecoveryRequired : AppLockOperationResult
    data class InvalidPin(val reason: PinValidation) : AppLockOperationResult
    data class LockedOut(val remainingMillis: Long) : AppLockOperationResult
}

/** Local-only app lock metadata. It never stores a raw PIN, biometric template, or trade data. */
class AppLockRepository(
    private val dataStore: DataStore<Preferences>,
    private val hasher: AppLockPinHasher = AndroidKeystorePinHasher(),
    private val policy: AppLockPolicy = AppLockPolicy(),
) {
    constructor(context: Context) : this(context.applicationContext.appLockDataStore)

    val config: Flow<AppLockConfig> = dataStore.data.map(::toConfig)

    suspend fun readConfig(): AppLockConfig = dataStore.data.first().let(::toConfig)

    /** A new process always starts behind the lock; persisted unlock state is never a process credential. */
    suspend fun requireUnlockOnProcessStart() {
        dataStore.edit { preferences ->
            if (preferences[ENABLED] == true) {
                preferences.remove(LAST_UNLOCKED)
                preferences[BACKGROUNDED_AT] = System.currentTimeMillis()
            }
        }
    }

    suspend fun setupPin(pin: CharArray, nowMillis: Long, useBiometrics: Boolean): AppLockOperationResult {
        return persistNewPin(pin, nowMillis, useBiometrics)
    }

    suspend fun changePin(
        currentPin: CharArray,
        newPin: CharArray,
        nowMillis: Long,
    ): AppLockOperationResult {
        val verified = verifyPin(currentPin, nowMillis)
        if (verified !is AppLockOperationResult.Success) {
            newPin.fill('\u0000')
            return verified
        }
        val biometric = readConfig().biometricEnabled
        return persistNewPin(newPin, nowMillis, biometric)
    }

    suspend fun disableWithPin(pin: CharArray, nowMillis: Long): AppLockOperationResult {
        val verified = verifyPin(pin, nowMillis)
        if (verified !is AppLockOperationResult.Success) return verified
        dataStore.edit { preferences ->
            preferences.remove(ENABLED)
            preferences.remove(BIOMETRIC_ENABLED)
            preferences.remove(PIN_SALT)
            preferences.remove(PIN_DIGEST)
            preferences.remove(FAILED_ATTEMPTS)
            preferences.remove(LOCKED_UNTIL)
            preferences.remove(LAST_UNLOCKED)
            preferences.remove(BACKGROUNDED_AT)
        }
        return AppLockOperationResult.Success
    }

    /**
     * Recovery is called only after Android confirmed the device's secure lock-screen credential.
     * The secure device credential is mandatory for enabling the feature, so recovery remains available.
     */
    suspend fun recoverPinAfterDeviceCredential(
        newPin: CharArray,
        nowMillis: Long,
    ): AppLockOperationResult {
        val previous = readConfig()
        if (!previous.enabled) {
            newPin.fill('\u0000')
            return AppLockOperationResult.NotConfigured
        }
        return persistNewPin(newPin, nowMillis, previous.biometricEnabled)
    }

    suspend fun verifyPin(pin: CharArray, nowMillis: Long): AppLockOperationResult {
        try {
            val preferences = dataStore.data.first()
            val current = toConfig(preferences)
            if (!current.enabled || !current.pinConfigured) return AppLockOperationResult.RecoveryRequired
            if (policy.isLockedOut(current.state, nowMillis)) {
                return AppLockOperationResult.LockedOut(policy.remainingLockoutMillis(current.state, nowMillis))
            }

            val salt = decodeOrNull(preferences[PIN_SALT]) ?: return AppLockOperationResult.RecoveryRequired
            val expected = decodeOrNull(preferences[PIN_DIGEST]) ?: return AppLockOperationResult.RecoveryRequired
            val actual = runCatching { withContext(Dispatchers.IO) { hasher.hash(pin, salt) } }.getOrNull()
                ?: return AppLockOperationResult.RecoveryRequired
            return if (MessageDigest.isEqual(expected, actual)) {
                updateSuccessfulUnlock(nowMillis)
                AppLockOperationResult.Success
            } else {
                val failed = policy.onFailure(current.state, nowMillis)
                dataStore.edit { store ->
                    store[FAILED_ATTEMPTS] = failed.failedAttempts
                    store[LOCKED_UNTIL] = failed.lockedUntilEpochMillis
                    store.remove(LAST_UNLOCKED)
                    store.remove(BACKGROUNDED_AT)
                }
                val remaining = policy.remainingLockoutMillis(failed, nowMillis)
                if (remaining > 0L) AppLockOperationResult.LockedOut(remaining) else AppLockOperationResult.WrongPin
            }
        } finally {
            pin.fill('\u0000')
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            val config = toConfig(preferences)
            preferences[BIOMETRIC_ENABLED] = enabled && config.enabled && config.pinConfigured
        }
    }

    suspend fun markBiometricUnlocked(nowMillis: Long) {
        val current = readConfig()
        if (!current.enabled || !current.pinConfigured || !current.biometricEnabled) return
        updateSuccessfulUnlock(nowMillis)
    }

    suspend fun markBackgrounded(nowMillis: Long) {
        if (nowMillis < 0L) return
        dataStore.edit { preferences ->
            if (preferences[ENABLED] == true) preferences[BACKGROUNDED_AT] = nowMillis
        }
    }

    /** Returns true when the private UI must stay hidden. Clears a short, safe background interval. */
    suspend fun evaluateForeground(nowMillis: Long): Boolean {
        val current = readConfig()
        if (!current.enabled) return false
        val mustUnlock = !current.pinConfigured ||
            policy.requiresUnlock(current.state, nowMillis, current.backgroundedAtEpochMillis)
        if (!mustUnlock) dataStore.edit { it.remove(BACKGROUNDED_AT) }
        return mustUnlock
    }

    suspend fun requiresUnlock(nowMillis: Long): Boolean {
        val current = readConfig()
        return current.enabled && (
            !current.pinConfigured ||
                policy.requiresUnlock(current.state, nowMillis, current.backgroundedAtEpochMillis)
            )
    }

    private suspend fun persistNewPin(
        pin: CharArray,
        nowMillis: Long,
        useBiometrics: Boolean,
    ): AppLockOperationResult {
        try {
            if (nowMillis < 0L) return AppLockOperationResult.RecoveryRequired
            val validation = policy.validatePin(pin.concatToString())
            if (validation != PinValidation.Valid) return AppLockOperationResult.InvalidPin(validation)
            val salt = AndroidKeystorePinHasher.newSalt()
            val digest = runCatching { withContext(Dispatchers.IO) { hasher.hash(pin, salt) } }.getOrNull()
                ?: return AppLockOperationResult.RecoveryRequired
            dataStore.edit { preferences ->
                preferences[ENABLED] = true
                preferences[BIOMETRIC_ENABLED] = useBiometrics
                preferences[PIN_SALT] = Base64.encodeToString(salt, Base64.NO_WRAP)
                preferences[PIN_DIGEST] = Base64.encodeToString(digest, Base64.NO_WRAP)
                preferences[FAILED_ATTEMPTS] = 0
                preferences[LOCKED_UNTIL] = 0L
                preferences[LAST_UNLOCKED] = nowMillis
                preferences.remove(BACKGROUNDED_AT)
            }
            salt.fill(0)
            digest.fill(0)
            return AppLockOperationResult.Success
        } finally {
            pin.fill('\u0000')
        }
    }

    private suspend fun updateSuccessfulUnlock(nowMillis: Long) {
        val unlocked = policy.onSuccess(AppLockState(), nowMillis)
        dataStore.edit { preferences ->
            preferences[FAILED_ATTEMPTS] = unlocked.failedAttempts
            preferences[LOCKED_UNTIL] = unlocked.lockedUntilEpochMillis
            if (unlocked.lastUnlockedAtEpochMillis != null) {
                preferences[LAST_UNLOCKED] = unlocked.lastUnlockedAtEpochMillis
            } else {
                preferences.remove(LAST_UNLOCKED)
            }
            preferences.remove(BACKGROUNDED_AT)
        }
    }

    private fun toConfig(preferences: Preferences): AppLockConfig {
        val salt = decodeOrNull(preferences[PIN_SALT])
        val digest = decodeOrNull(preferences[PIN_DIGEST])
        return AppLockConfig(
            enabled = preferences[ENABLED] ?: false,
            biometricEnabled = preferences[BIOMETRIC_ENABLED] ?: false,
            pinConfigured = salt?.size == MIN_SALT_BYTES && digest?.size == DIGEST_BYTES,
            state = AppLockState(
                failedAttempts = preferences[FAILED_ATTEMPTS] ?: 0,
                lockedUntilEpochMillis = preferences[LOCKED_UNTIL] ?: 0L,
                lastUnlockedAtEpochMillis = preferences[LAST_UNLOCKED],
            ),
            backgroundedAtEpochMillis = preferences[BACKGROUNDED_AT],
        )
    }

    private fun decodeOrNull(value: String?): ByteArray? =
        value?.let { runCatching { Base64.decode(it, Base64.NO_WRAP) }.getOrNull() }

    private companion object {
        const val MIN_SALT_BYTES = 16
        const val DIGEST_BYTES = 32
        val ENABLED = booleanPreferencesKey("enabled")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val PIN_DIGEST = stringPreferencesKey("pin_digest")
        val FAILED_ATTEMPTS = intPreferencesKey("failed_attempts")
        val LOCKED_UNTIL = longPreferencesKey("locked_until_epoch_millis")
        val LAST_UNLOCKED = longPreferencesKey("last_unlocked_at_epoch_millis")
        val BACKGROUNDED_AT = longPreferencesKey("backgrounded_at_epoch_millis")

    }
}
