package ir.trader.journal.domain.security

/** Persisted lock bookkeeping only. PIN hashes and biometric material belong to secure storage. */
data class AppLockState(
    val failedAttempts: Int = 0,
    val lockedUntilEpochMillis: Long = 0L,
    val lastUnlockedAtEpochMillis: Long? = null,
)

sealed interface PinValidation {
    data object Valid : PinValidation
    data object WrongLength : PinValidation
    data object NotDigits : PinValidation
    data object TooSimple : PinValidation
}

/**
 * Fail-closed lock rules. Invalid or inconsistent timestamps require unlock.
 * Repeated PIN failures use capped exponential backoff without overflowing stored times.
 */
class AppLockPolicy(
    private val maxFreeAttempts: Int = 3,
    private val baseLockoutMillis: Long = 30_000L,
    private val maxLockoutMillis: Long = 15 * 60_000L,
    private val backgroundTimeoutMillis: Long = 60_000L,
) {
    init {
        require(maxFreeAttempts >= 1)
        require(baseLockoutMillis > 0L)
        require(maxLockoutMillis >= baseLockoutMillis)
        require(backgroundTimeoutMillis >= 0L)
    }

    fun isLockedOut(state: AppLockState, nowMillis: Long): Boolean {
        if (nowMillis < 0L || hasInvalidState(state)) return true
        return positiveDifference(state.lockedUntilEpochMillis, nowMillis) > 0L
    }

    fun remainingLockoutMillis(state: AppLockState, nowMillis: Long): Long {
        if (nowMillis < 0L || hasInvalidState(state)) return maxLockoutMillis
        return positiveDifference(state.lockedUntilEpochMillis, nowMillis).coerceAtMost(maxLockoutMillis)
    }

    fun onFailure(state: AppLockState, nowMillis: Long): AppLockState {
        if (nowMillis < 0L || hasInvalidState(state)) {
            return AppLockState(
                failedAttempts = Int.MAX_VALUE,
                lockedUntilEpochMillis = Long.MAX_VALUE,
                lastUnlockedAtEpochMillis = null,
            )
        }
        val failures = if (state.failedAttempts == Int.MAX_VALUE) Int.MAX_VALUE else state.failedAttempts + 1
        val overFree = failures - maxFreeAttempts
        val duration = if (overFree <= 0) 0L else backoff(overFree - 1)
        return state.copy(
            failedAttempts = failures,
            lockedUntilEpochMillis = if (duration == 0L) 0L else saturatedAdd(nowMillis, duration),
            lastUnlockedAtEpochMillis = null,
        )
    }

    fun onSuccess(state: AppLockState, nowMillis: Long): AppLockState =
        if (nowMillis < 0L) {
            AppLockState(
                failedAttempts = state.failedAttempts.coerceAtLeast(0),
                lockedUntilEpochMillis = Long.MAX_VALUE,
                lastUnlockedAtEpochMillis = null,
            )
        } else {
            AppLockState(failedAttempts = 0, lockedUntilEpochMillis = 0L, lastUnlockedAtEpochMillis = nowMillis)
        }

    /** True when private content must remain hidden until the user unlocks. */
    fun requiresUnlock(state: AppLockState, nowMillis: Long, backgroundedAtMillis: Long?): Boolean {
        if (nowMillis < 0L || hasInvalidState(state) || isLockedOut(state, nowMillis)) return true
        val unlockedAt = state.lastUnlockedAtEpochMillis ?: return true
        if (nowMillis < unlockedAt) return true

        if (backgroundedAtMillis != null) {
            if (backgroundedAtMillis < 0L || nowMillis < backgroundedAtMillis) return true
            if (positiveDifference(nowMillis, backgroundedAtMillis) >= backgroundTimeoutMillis) return true
        }
        return false
    }

    fun validatePin(pin: String): PinValidation {
        if (pin.length !in 4..8) return PinValidation.WrongLength
        if (!pin.all { it in '0'..'9' }) return PinValidation.NotDigits
        val allSame = pin.all { it == pin[0] }
        val steps = pin.zipWithNext { a, b -> b - a }
        val sequential = steps.all { it == 1 } || steps.all { it == -1 }
        return if (allSame || sequential) PinValidation.TooSimple else PinValidation.Valid
    }

    private fun hasInvalidState(state: AppLockState): Boolean =
        state.failedAttempts < 0 ||
            state.lockedUntilEpochMillis < 0L ||
            (state.lastUnlockedAtEpochMillis?.let { it < 0L } == true)

    private fun positiveDifference(later: Long, earlier: Long): Long {
        if (later <= earlier) return 0L
        return runCatching { Math.subtractExact(later, earlier) }.getOrDefault(Long.MAX_VALUE)
    }

    private fun saturatedAdd(timestamp: Long, duration: Long): Long =
        if (timestamp > Long.MAX_VALUE - duration) Long.MAX_VALUE else timestamp + duration

    private fun backoff(step: Int): Long {
        var duration = baseLockoutMillis
        repeat(step.coerceAtMost(63)) {
            duration = if (duration >= maxLockoutMillis - duration) maxLockoutMillis else duration * 2L
        }
        return duration.coerceAtMost(maxLockoutMillis)
    }
}
