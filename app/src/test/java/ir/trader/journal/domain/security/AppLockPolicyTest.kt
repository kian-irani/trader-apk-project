package ir.trader.journal.domain.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockPolicyTest {
    private val policy = AppLockPolicy(
        maxFreeAttempts = 3,
        baseLockoutMillis = 30_000L,
        maxLockoutMillis = 120_000L,
        backgroundTimeoutMillis = 60_000L,
    )

    @Test
    fun neverUnlockedAlwaysRequiresUnlock() {
        assertTrue(policy.requiresUnlock(AppLockState(), 1_000L, null))
    }

    @Test
    fun resumeWithinTimeoutStaysUnlockedButLongerBackgroundLocks() {
        val unlocked = policy.onSuccess(AppLockState(), 1_000L)
        assertFalse(policy.requiresUnlock(unlocked, 30_000L, 20_000L))
        assertTrue(policy.requiresUnlock(unlocked, 100_000L, 20_000L))
    }

    @Test
    fun lockedOutStateRequiresUnlockEvenWhenPreviousSessionWasUnlocked() {
        val unlocked = policy.onSuccess(AppLockState(), 1_000L)
        val locked = unlocked.copy(lockedUntilEpochMillis = 50_000L)
        assertTrue(policy.requiresUnlock(locked, 30_000L, null))
    }

    @Test
    fun clockGoingBackwardsFailsClosed() {
        val unlocked = policy.onSuccess(AppLockState(), 50_000L)
        assertTrue(policy.requiresUnlock(unlocked, 10_000L, null))
        assertTrue(policy.requiresUnlock(unlocked, 60_000L, 70_000L))
    }

    @Test
    fun anyFailedAuthenticationInvalidatesPreviousUnlock() {
        val unlocked = policy.onSuccess(AppLockState(), 1_000L)
        val failed = policy.onFailure(unlocked, 2_000L)
        assertTrue(policy.requiresUnlock(failed, 2_001L, null))
    }

    @Test
    fun freeAttemptsAreHonoredBeforeCappedBackoffBegins() {
        var state = AppLockState()
        repeat(3) { state = policy.onFailure(state, 0L) }
        assertEquals(0L, policy.remainingLockoutMillis(state, 0L))
        state = policy.onFailure(state, 0L)
        assertEquals(30_000L, policy.remainingLockoutMillis(state, 0L))
        state = policy.onFailure(state, 0L)
        assertEquals(60_000L, policy.remainingLockoutMillis(state, 0L))
        repeat(10) { state = policy.onFailure(state, 0L) }
        assertEquals(120_000L, policy.remainingLockoutMillis(state, 0L))
        assertFalse(policy.isLockedOut(state, 120_000L))
    }

    @Test
    fun implausiblyFarLockoutTimestampIsTreatedAsLockedAndCapped() {
        val tampered = AppLockState(failedAttempts = 9, lockedUntilEpochMillis = Long.MAX_VALUE / 2)
        assertTrue(policy.isLockedOut(tampered, 0L))
        assertEquals(120_000L, policy.remainingLockoutMillis(tampered, 0L))
    }

    @Test
    fun lockoutArithmeticSaturatesNearLongMaxValue() {
        var state = AppLockState()
        repeat(3) { state = policy.onFailure(state, Long.MAX_VALUE - 10L) }
        state = policy.onFailure(state, Long.MAX_VALUE - 10L)
        assertEquals(Long.MAX_VALUE, state.lockedUntilEpochMillis)
        assertEquals(10L, policy.remainingLockoutMillis(state, Long.MAX_VALUE - 10L))
        assertTrue(policy.isLockedOut(state, Long.MAX_VALUE - 10L))
    }

    @Test
    fun corruptNegativeStateFailsClosed() {
        val corrupt = AppLockState(
            failedAttempts = -1,
            lockedUntilEpochMillis = -10L,
            lastUnlockedAtEpochMillis = -1L,
        )
        assertTrue(policy.isLockedOut(corrupt, 100L))
        assertTrue(policy.requiresUnlock(corrupt, 100L, null))
        assertEquals(120_000L, policy.remainingLockoutMillis(corrupt, 100L))
    }

    @Test
    fun successResetsFailures() {
        val state = policy.onSuccess(policy.onFailure(AppLockState(), 0L), 5L)
        assertEquals(0, state.failedAttempts)
        assertEquals(0L, state.lockedUntilEpochMillis)
    }

    @Test
    fun pinValidation() {
        assertEquals(PinValidation.WrongLength, policy.validatePin("123"))
        assertEquals(PinValidation.NotDigits, policy.validatePin("12a45"))
        assertEquals(PinValidation.TooSimple, policy.validatePin("1111"))
        assertEquals(PinValidation.TooSimple, policy.validatePin("1234"))
        assertEquals(PinValidation.TooSimple, policy.validatePin("9876"))
        assertEquals(PinValidation.Valid, policy.validatePin("5827"))
    }
}
