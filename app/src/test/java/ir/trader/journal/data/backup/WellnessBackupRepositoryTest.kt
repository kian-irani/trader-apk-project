package ir.trader.journal.data.backup

import androidx.room.Room
import ir.trader.journal.data.local.ExerciseSetEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.local.WorkoutPlanEntity
import ir.trader.journal.data.local.WorkoutSessionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WellnessBackupRepositoryTest {
    @Test
    fun exportIncludesAllExerciseSetsFromEverySession() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            TraderDatabase::class.java,
        ).allowMainThreadQueries().build()
        try {
            val workout = database.workoutDao()
            workout.upsertPlan(WorkoutPlanEntity("plan-1", "Strength", null, 21, true, 1L))
            workout.upsertSession(WorkoutSessionEntity("session-1", "plan-1", "Workout A", 100L, 200L, null, 1L))
            workout.upsertSession(WorkoutSessionEntity("session-2", "plan-1", "Workout B", 210L, 300L, null, 1L))
            workout.upsertSet(ExerciseSetEntity("set-1", "session-1", "Squat", 1, 8, 40.0, null, null, null))
            workout.upsertSet(ExerciseSetEntity("set-2", "session-1", "Row", 2, 10, 25.0, null, null, null))
            workout.upsertSet(ExerciseSetEntity("set-3", "session-2", "Deadlift", 1, 5, 60.0, null, null, null))

            val json = WellnessBackupRepository(database).exportJson(exportedAtEpochMillis = 300L)
            val snapshot = WellnessBackupCodec.decode(json)

            assertEquals(listOf("set-1", "set-2", "set-3"), snapshot.exerciseSets.map { it.id })
            assertEquals(2, snapshot.workoutSessions.size)
            assertTrue(snapshot.workoutSessions.all { it.planId == "plan-1" })
        } finally {
            database.close()
        }
    }

    @Test
    fun invalidRestoreDoesNotDeleteExistingWellnessRecords() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            TraderDatabase::class.java,
        ).allowMainThreadQueries().build()
        try {
            val workout = database.workoutDao()
            workout.upsertPlan(WorkoutPlanEntity("keep-plan", "Keep me", null, 1, true, 1L))
            val repository = WellnessBackupRepository(database)

            val result = runCatching { repository.restoreJson("""{"schemaVersion":99}""") }

            assertTrue(result.isFailure)
            assertEquals("keep-plan", workout.observePlans(includeInactive = true).first().single().id)
        } finally {
            database.close()
        }
    }
}
