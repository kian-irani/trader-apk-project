package ir.trader.journal.domain.model

import org.junit.Assert.assertThrows
import org.junit.Assert.assertNull
import org.junit.Test

class WellnessModelsTest {
    @Test
    fun rejectsInvalidWorkoutScheduleAndSessionIntervals() {
        assertThrows(IllegalArgumentException::class.java) {
            WorkoutPlan(title = "Strength", daysMask = 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            WorkoutSession(title = "Workout", startedAtEpochMillis = 2_000L, endedAtEpochMillis = 1_000L)
        }
    }

    @Test
    fun exerciseSetsRequireAtLeastOneMeasuredValue() {
        assertThrows(IllegalArgumentException::class.java) {
            ExerciseSet(sessionId = "session", exerciseName = "Squat", setNumber = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            ExerciseSet(sessionId = "session", exerciseName = "Squat", setNumber = 1, repetitions = 8, weightKg = -1.0)
        }
    }

    @Test
    fun validatesHydrationNutritionAndFocusValuesWithoutInventingNutrition() {
        assertThrows(IllegalArgumentException::class.java) {
            HydrationEntry(consumedAtEpochMillis = 1L, amountMl = 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            NutritionEntry(consumedAtEpochMillis = 1L, mealType = "lunch", description = "meal", caloriesKcal = -1.0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            FocusSession(subject = "Study", startedAtEpochMillis = 1L, interruptionCount = -1)
        }
        val optionalNutrition = NutritionEntry(
            consumedAtEpochMillis = 1L,
            mealType = "lunch",
            description = "meal",
        )
        assertNull(optionalNutrition.caloriesKcal)
        assertNull(optionalNutrition.proteinGrams)
    }
}
