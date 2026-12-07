package ir.trader.journal.data.backup

import ir.trader.journal.domain.model.ExerciseSet
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.NutritionEntry
import ir.trader.journal.domain.model.WorkoutPlan
import ir.trader.journal.domain.model.WorkoutSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WellnessBackupCodecTest {
    @Test
    fun roundTripPreservesAllWellnessRecordsAndNullableNutritionValues() {
        val plan = WorkoutPlan(id = "plan-1", title = "Strength", daysMask = 21, createdAtEpochMillis = 1L)
        val session = WorkoutSession(
            id = "session-1",
            planId = plan.id,
            title = "Workout",
            startedAtEpochMillis = 100_000L,
            endedAtEpochMillis = 160_000L,
            createdAtEpochMillis = 1L,
        )
        val snapshot = WellnessBackupSnapshot(
            exportedAtEpochMillis = 200_000L,
            workoutPlans = listOf(plan),
            workoutSessions = listOf(session),
            exerciseSets = listOf(ExerciseSet("set-1", session.id, "Squat", 1, repetitions = 8, weightKg = 40.0)),
            hydrationEntries = listOf(HydrationEntry("water-1", 110_000L, 250)),
            nutritionEntries = listOf(NutritionEntry("meal-1", 120_000L, "lunch", "rice")),
            focusSessions = listOf(FocusSession("focus-1", "Reading", startedAtEpochMillis = 130_000L, endedAtEpochMillis = 190_000L)),
        )

        assertEquals(snapshot, WellnessBackupCodec.decode(WellnessBackupCodec.encode(snapshot)))
    }

    @Test
    fun rejectsUnsupportedVersionsAndOrphanExerciseSets() {
        assertThrows(IllegalArgumentException::class.java) {
            WellnessBackupCodec.decode("{\"schemaVersion\":99}")
        }
        val orphan = WellnessBackupSnapshot(
            exportedAtEpochMillis = 1L,
            workoutPlans = emptyList(),
            workoutSessions = emptyList(),
            exerciseSets = listOf(ExerciseSet("set-1", "missing", "Squat", 1, repetitions = 5)),
            hydrationEntries = emptyList(),
            nutritionEntries = emptyList(),
            focusSessions = emptyList(),
        )
        assertThrows(IllegalArgumentException::class.java) { WellnessBackupCodec.encode(orphan) }
    }
}
