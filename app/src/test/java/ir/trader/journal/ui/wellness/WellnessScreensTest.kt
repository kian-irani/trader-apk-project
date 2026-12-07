package ir.trader.journal.ui.wellness

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextClearance
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.NutritionEntry
import ir.trader.journal.domain.model.WorkoutPlan
import ir.trader.journal.domain.model.WorkoutSession
import ir.trader.journal.domain.model.ExerciseSet
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WellnessScreensTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun render(
        onSaveWorkoutPlan: (WorkoutPlan) -> Unit = {},
        onDeleteWorkoutPlan: (String) -> Unit = {},
        workoutPlans: List<WorkoutPlan> = emptyList(),
        hydrationEntries: List<HydrationEntry> = emptyList(),
        nutritionEntries: List<NutritionEntry> = emptyList(),
        onSaveHydration: (HydrationEntry) -> Unit = {},
        onDeleteHydration: (String) -> Unit = {},
        onSaveNutrition: (NutritionEntry) -> Unit = {},
        onDeleteNutrition: (String) -> Unit = {},
        onSaveFocus: (FocusSession) -> Unit = {},
        workoutSessions: List<WorkoutSession> = emptyList(),
        exerciseSets: List<ExerciseSet> = emptyList(),
        focusSessions: List<FocusSession> = emptyList(),
        onSaveWorkoutSession: (WorkoutSession) -> Unit = {},
        onDeleteWorkoutSession: (String) -> Unit = {},
        onSaveExerciseSet: (ExerciseSet) -> Unit = {},
        onDeleteExerciseSet: (String) -> Unit = {},
        onDeleteFocusSession: (String) -> Unit = {},
    ) {
        composeRule.setContent {
            TraderJournalTheme {
                WellnessScreen(
                    workoutPlans = workoutPlans,
                    workoutSessions = workoutSessions,
                    exerciseSets = exerciseSets,
                    hydrationEntries = hydrationEntries,
                    nutritionEntries = nutritionEntries,
                    focusSessions = focusSessions,
                    timezoneId = "Asia/Tehran",
                    onSaveWorkoutPlan = { onSaveWorkoutPlan(it) },
                    onDeleteWorkoutPlan = { onDeleteWorkoutPlan(it) },
                    onSaveWorkoutSession = { onSaveWorkoutSession(it) },
                    onDeleteWorkoutSession = { onDeleteWorkoutSession(it) },
                    onSaveExerciseSet = { onSaveExerciseSet(it) },
                    onDeleteExerciseSet = { onDeleteExerciseSet(it) },
                    onSaveHydration = { onSaveHydration(it) },
                    onDeleteHydration = { onDeleteHydration(it) },
                    onSaveNutrition = { onSaveNutrition(it) },
                    onDeleteNutrition = { onDeleteNutrition(it) },
                    onSaveFocusSession = { onSaveFocus(it) },
                    onDeleteFocusSession = { onDeleteFocusSession(it) },
                )
            }
        }
    }

    @Test
    fun createsWorkoutPlan() {
        var saved: WorkoutPlan? = null
        render(onSaveWorkoutPlan = { saved = it })
        composeRule.onNodeWithTag("workout_add_plan").performClick()
        composeRule.onNodeWithTag("workout_plan_title").performTextInput("تمرین قدرتی")
        composeRule.onNodeWithTag("workout_save_plan").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals("تمرین قدرتی", saved!!.title)
        }
    }

    @Test
    fun startsWorkoutSession() {
        var started: WorkoutSession? = null
        render(onSaveWorkoutSession = { started = it })
        composeRule.onNodeWithTag("workout_start_session").performClick()
        composeRule.runOnIdle {
            assertNotNull(started)
            assertEquals("تمرین آزاد", started!!.title)
            assertEquals(null, started!!.endedAtEpochMillis)
        }
    }

    @Test
    fun recordsExerciseSetInActiveWorkout() {
        var savedSet: ExerciseSet? = null
        val active = WorkoutSession(id = "active-session", title = "تمرین", startedAtEpochMillis = 100L, createdAtEpochMillis = 100L)
        render(workoutSessions = listOf(active), onSaveExerciseSet = { savedSet = it })
        composeRule.onNodeWithText("جلسه فعال: تمرین").fetchSemanticsNode()
        composeRule.onNodeWithTag("workout_add_set").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ثبت حرکت", substring = false).fetchSemanticsNode()
        composeRule.onNodeWithTag("workout_exercise_name").performTextInput("اسکوات")
        composeRule.onNodeWithTag("workout_save_set").performClick()
        composeRule.runOnIdle {
            assertNotNull(savedSet)
            assertEquals(active.id, savedSet!!.sessionId)
            assertEquals("اسکوات", savedSet!!.exerciseName)
            assertEquals(8, savedSet!!.repetitions)
        }
    }

    @Test
    fun deletingWorkoutSetRequiresConfirmation() {
        var deletedId: String? = null
        val active = WorkoutSession(id = "active-delete", title = "تمرین", startedAtEpochMillis = 100L, createdAtEpochMillis = 100L)
        val set = ExerciseSet(id = "set-delete", sessionId = active.id, exerciseName = "اسکوات", setNumber = 1, repetitions = 8)
        render(workoutSessions = listOf(active), exerciseSets = listOf(set), onDeleteExerciseSet = { deletedId = it })

        composeRule.onNodeWithTag("workout_delete_set").performScrollTo().performClick()
        composeRule.onNodeWithText("حذف ست تمرین", substring = false).fetchSemanticsNode()
        composeRule.onNodeWithTag("workout_cancel_delete").performClick()
        composeRule.runOnIdle { assertEquals(null, deletedId) }

        composeRule.onNodeWithTag("workout_delete_set").performScrollTo().performClick()
        composeRule.onNodeWithTag("workout_confirm_delete").performClick()
        composeRule.runOnIdle { assertEquals(set.id, deletedId) }
    }

    @Test
    fun deletingWorkoutSessionRequiresConfirmation() {
        var deletedId: String? = null
        val completed = WorkoutSession(
            id = "completed-delete", title = "تمرین تمام‌شده", startedAtEpochMillis = 100L, endedAtEpochMillis = 200L, createdAtEpochMillis = 100L,
        )
        render(workoutSessions = listOf(completed), onDeleteWorkoutSession = { deletedId = it })

        composeRule.onNodeWithTag("workout_delete_session").performScrollTo().performClick()
        composeRule.onNodeWithText("حذف جلسه تمرین", substring = false).fetchSemanticsNode()
        composeRule.onNodeWithTag("workout_cancel_delete").performClick()
        composeRule.runOnIdle { assertEquals(null, deletedId) }

        composeRule.onNodeWithTag("workout_delete_session").performScrollTo().performClick()
        composeRule.onNodeWithTag("workout_confirm_delete").performClick()
        composeRule.runOnIdle { assertEquals(completed.id, deletedId) }
    }

    @Test
    fun deletingFocusSessionRequiresConfirmation() {
        var deletedId: String? = null
        val completed = FocusSession(
            id = "focus-completed-delete", subject = "مطالعه", startedAtEpochMillis = 100L, endedAtEpochMillis = 200L,
        )
        render(focusSessions = listOf(completed), onDeleteFocusSession = { deletedId = it })
        composeRule.onNodeWithText("مطالعه و تمرکز").performClick()
        composeRule.onNodeWithTag("focus_delete_session").performScrollTo().performClick()
        composeRule.onNodeWithText("حذف جلسه تمرکز", substring = false).fetchSemanticsNode()
        composeRule.onNodeWithTag("focus_cancel_delete").performClick()
        composeRule.runOnIdle { assertEquals(null, deletedId) }

        composeRule.onNodeWithTag("focus_delete_session").performScrollTo().performClick()
        composeRule.onNodeWithTag("focus_confirm_delete").performClick()
        composeRule.runOnIdle { assertEquals(completed.id, deletedId) }
    }

    @Test
    fun logsHydrationInMillilitres() {
        var saved: HydrationEntry? = null
        render(onSaveHydration = { saved = it })
        composeRule.onNodeWithText("آب").performClick()
        composeRule.onNodeWithText("500 ml").performClick()
        composeRule.onNodeWithTag("hydration_save").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals(500, saved!!.amountMl)
        }
    }

    @Test
    fun nutritionFieldsRemainOptional() {
        var saved: NutritionEntry? = null
        render(onSaveNutrition = { saved = it })
        composeRule.onNodeWithText("تغذیه").performClick()
        composeRule.onNodeWithTag("nutrition_add").performClick()
        composeRule.onNodeWithTag("nutrition_description").performTextInput("عدس پلو")
        composeRule.onNodeWithTag("nutrition_save").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals("عدس پلو", saved!!.description)
            assertEquals(null, saved!!.caloriesKcal)
            assertEquals(null, saved!!.proteinGrams)
        }
    }

    @Test
    fun startsFocusSessionWithExplicitSubject() {
        var saved: FocusSession? = null
        render(onSaveFocus = { saved = it })
        composeRule.onNodeWithText("مطالعه و تمرکز").performClick()
        composeRule.onNodeWithTag("focus_start").performClick()
        composeRule.onNodeWithTag("focus_subject").performTextInput("مطالعه زبان")
        composeRule.onNodeWithTag("focus_save").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals("مطالعه زبان", saved!!.subject)
            assertEquals(null, saved!!.endedAtEpochMillis)
        }
    }
}
