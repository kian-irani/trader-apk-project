package ir.trader.journal.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingProfileTest {
    @Test
    fun defaultProfileUsesTheSavedRoutineAndSessionWindowPreset() {
        val profile = OnboardingProfile()

        assertEquals(450, profile.wakeMinuteOfDay)
        assertEquals(0, profile.sleepMinuteOfDay)
        assertEquals(127, profile.trainingDaysMask)
        assertEquals(40, profile.trainingDurationMinutes)
        assertEquals("home", profile.trainingLocation)
        assertEquals("builtin:trading-day", profile.selectedPlannerTemplateId)
        assertEquals(4, profile.tradingWindows.size)
        assertFalse(profile.tradingWindows.last().enabled)
    }

    @Test
    fun rejectsInvalidRoutineAndTrainingSettings() {
        assertTrue(runCatching { OnboardingProfile(wakeMinuteOfDay = 1440) }.isFailure)
        assertTrue(runCatching { OnboardingProfile(trainingDaysMask = 128) }.isFailure)
        assertTrue(runCatching { OnboardingProfile(trainingDurationMinutes = 5) }.isFailure)
        assertTrue(runCatching { OnboardingProfile(trainingLocation = "unknown") }.isFailure)
        assertTrue(runCatching { OnboardingProfile(lastCompletedStep = 5) }.isFailure)
    }

    @Test
    fun rejectsOverlappingEnabledSessionWindowsButAllowsDisabledAndAdjacentWindows() {
        val adjacent = listOf(
            TradingSessionWindow("london", "London", 600, 780),
            TradingSessionWindow("new-york", "New York", 780, 1020),
            TradingSessionWindow("optional", "Optional", 750, 900, enabled = false),
        )
        assertEquals(adjacent, OnboardingProfile(tradingWindows = adjacent).tradingWindows)

        val overlapping = adjacent.take(2).mapIndexed { index, window ->
            if (index == 1) window.copy(startMinuteOfDay = 750) else window
        }
        assertTrue(runCatching { OnboardingProfile(tradingWindows = overlapping) }.isFailure)
    }

    @Test
    fun rejectsDuplicateSessionIdsAndInvalidTimeRanges() {
        assertTrue(
            runCatching {
                OnboardingProfile(
                    tradingWindows = listOf(
                        TradingSessionWindow("same", "A", 600, 700),
                        TradingSessionWindow("same", "B", 700, 800),
                    ),
                )
            }.isFailure,
        )
        assertTrue(runCatching { TradingSessionWindow("night", "Night", 1380, 60) }.isFailure)
        assertTrue(runCatching { TradingSessionWindow("invalid", "Invalid", 1440, 1500) }.isFailure)
    }
}
