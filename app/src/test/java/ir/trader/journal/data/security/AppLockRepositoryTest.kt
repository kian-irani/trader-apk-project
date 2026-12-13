package ir.trader.journal.data.security

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.security.MessageDigest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockRepositoryTest {
    private val policy = ir.trader.journal.domain.security.AppLockPolicy(
        maxFreeAttempts = 1,
        baseLockoutMillis = 30_000L,
        maxLockoutMillis = 120_000L,
        backgroundTimeoutMillis = 60_000L,
    )

    @Test
    fun setupStoresOnlySaltAndDigestAndEnablesTheLock() = runBlocking {
        withRepository { store, repository ->
            val pin = "5827".toCharArray()
            assertEquals(AppLockOperationResult.Success, repository.setupPin(pin, 1_000L, useBiometrics = true))
            assertTrue(pin.all { it == '\u0000' })
            val config = repository.readConfig()
            assertTrue(config.enabled)
            assertTrue(config.pinConfigured)
            assertTrue(config.biometricEnabled)
            assertEquals(0, config.state.failedAttempts)
            assertEquals(1_000L, config.state.lastUnlockedAtEpochMillis)
            val values = store.data.first().asMap().values.joinToString("|")
            assertFalse(values.contains("5827"))
        }
    }

    @Test
    fun invalidAndWeakPinsAreRejectedWithoutEnabling() = runBlocking {
        withRepository { _, repository ->
            val short = repository.setupPin("123".toCharArray(), 1_000L, useBiometrics = false)
            assertEquals(AppLockOperationResult.InvalidPin(ir.trader.journal.domain.security.PinValidation.WrongLength), short)
            val weak = repository.setupPin("1234".toCharArray(), 1_000L, useBiometrics = false)
            assertEquals(AppLockOperationResult.InvalidPin(ir.trader.journal.domain.security.PinValidation.TooSimple), weak)
            assertFalse(repository.readConfig().enabled)
        }
    }

    @Test
    fun correctPinUnlocksAndWrongPinUsesCappedBackoff() = runBlocking {
        withRepository { _, repository ->
            repository.setupPin("5827".toCharArray(), 1_000L, useBiometrics = false)
            assertEquals(AppLockOperationResult.WrongPin, repository.verifyPin("4827".toCharArray(), 2_000L))
            assertEquals(AppLockOperationResult.LockedOut(30_000L), repository.verifyPin("4827".toCharArray(), 3_000L))
            assertEquals(AppLockOperationResult.LockedOut(29_000L), repository.verifyPin("5827".toCharArray(), 4_000L))
            assertEquals(AppLockOperationResult.Success, repository.verifyPin("5827".toCharArray(), 33_000L))
            val state = repository.readConfig().state
            assertEquals(0, state.failedAttempts)
            assertEquals(33_000L, state.lastUnlockedAtEpochMillis)
        }
    }

    @Test
    fun backgroundTimeoutLocksOnResumeButShortBackgroundDoesNot() = runBlocking {
        withRepository { _, repository ->
            repository.setupPin("5827".toCharArray(), 10_000L, useBiometrics = false)
            repository.markBackgrounded(20_000L)
            assertFalse(repository.evaluateForeground(79_999L))
            repository.markBackgrounded(80_000L)
            assertTrue(repository.evaluateForeground(140_000L))
            assertEquals(AppLockOperationResult.Success, repository.verifyPin("5827".toCharArray(), 140_000L))
            assertFalse(repository.requiresUnlock(140_001L))
        }
    }

    @Test
    fun clockRollbackFailsClosedAndDoesNotClearBackgroundTimestamp() = runBlocking {
        withRepository { _, repository ->
            repository.setupPin("5827".toCharArray(), 50_000L, useBiometrics = false)
            repository.markBackgrounded(60_000L)
            assertTrue(repository.evaluateForeground(55_000L))
            assertEquals(60_000L, repository.readConfig().backgroundedAtEpochMillis)
        }
    }

    @Test
    fun changePinRequiresCurrentPinAndNewPinWorks() = runBlocking {
        withRepository { _, repository ->
            repository.setupPin("5827".toCharArray(), 1_000L, useBiometrics = true)
            assertEquals(
                AppLockOperationResult.WrongPin,
                repository.changePin("4827".toCharArray(), "6392".toCharArray(), 2_000L),
            )
            assertEquals(
                AppLockOperationResult.Success,
                repository.changePin("5827".toCharArray(), "6392".toCharArray(), 3_000L),
            )
            assertEquals(AppLockOperationResult.Success, repository.verifyPin("6392".toCharArray(), 4_000L))
            assertTrue(repository.readConfig().biometricEnabled)
        }
    }

    @Test
    fun recoveryAfterDeviceCredentialAllowsAReplacementPin() = runBlocking {
        withRepository { _, repository ->
            repository.setupPin("5827".toCharArray(), 1_000L, useBiometrics = true)
            assertEquals(
                AppLockOperationResult.Success,
                repository.recoverPinAfterDeviceCredential("6392".toCharArray(), 2_000L),
            )
            assertEquals(AppLockOperationResult.WrongPin, repository.verifyPin("5827".toCharArray(), 3_000L))
            assertEquals(AppLockOperationResult.Success, repository.verifyPin("6392".toCharArray(), 4_000L))
        }
    }

    @Test
    fun everyNewProcessRequiresUnlockEvenWhenPreviousSessionWasUnlocked() = runBlocking {
        withRepository { _, repository ->
            repository.setupPin("5827".toCharArray(), 1_000L, useBiometrics = false)
            assertFalse(repository.requiresUnlock(1_001L))
            repository.requireUnlockOnProcessStart()
            assertTrue(repository.requiresUnlock(System.currentTimeMillis()))
            assertEquals(AppLockOperationResult.Success, repository.verifyPin("5827".toCharArray(), System.currentTimeMillis()))
            assertFalse(repository.requiresUnlock(System.currentTimeMillis()))
        }
    }

    @Test
    fun disableRequiresPinAndClearsOnlyLockMetadata() = runBlocking {
        withRepository { store, repository ->
            repository.setupPin("5827".toCharArray(), 1_000L, useBiometrics = false)
            assertEquals(AppLockOperationResult.WrongPin, repository.disableWithPin("4827".toCharArray(), 2_000L))
            assertTrue(repository.readConfig().enabled)
            assertEquals(AppLockOperationResult.Success, repository.disableWithPin("5827".toCharArray(), 3_000L))
            assertFalse(repository.readConfig().enabled)
            assertTrue(store.data.first().asMap().isEmpty())
        }
    }

    @Test
    fun biometricUnlockIsIgnoredWhenItWasNotEnabled() = runBlocking {
        withRepository { _, repository ->
            repository.setupPin("5827".toCharArray(), 1_000L, useBiometrics = false)
            repository.markBackgrounded(80_000L)
            repository.markBiometricUnlocked(140_001L)
            assertTrue(repository.requiresUnlock(140_002L))
        }
    }

    private suspend fun withRepository(
        block: suspend (androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>, AppLockRepository) -> Unit,
    ) {
        val directory = Files.createTempDirectory("app-lock-test").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "app_lock.preferences_pb") },
            )
            val repository = AppLockRepository(store, TestPinHasher(), policy)
            block(store, repository)
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }

    private class TestPinHasher : AppLockPinHasher {
        override fun hash(pin: CharArray, salt: ByteArray): ByteArray {
            val encoded = StandardCharsets.UTF_8.encode(CharBuffer.wrap(pin))
            val bytes = ByteArray(encoded.remaining()).also(encoded::get)
            return try {
                MessageDigest.getInstance("SHA-256").digest(salt + bytes)
            } finally {
                bytes.fill(0)
            }
        }
    }
}
