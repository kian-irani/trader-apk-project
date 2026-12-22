package ir.trader.journal.ui.wellness

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextClearance
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.NutritionEntry
import ir.trader.journal.domain.model.WorkoutPlan
import ir.trader.journal.domain.model.WorkoutSession
import java.time.Instant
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

    private fun renderActiveWellnessTimestamps(localeTag: String) {
        val timestamp = Instant.parse("2026-12-16T08:30:00Z").toEpochMilli()
        val activeWorkout = WorkoutSession(
            id = "locale-active-workout",
            title = "Active workout",
            startedAtEpochMillis = timestamp,
            createdAtEpochMillis = timestamp,
        )
        val focus = FocusSession(
            id = "locale-active-focus",
            subject = "Deep work",
            startedAtEpochMillis = timestamp,
        )
        val hydration = HydrationEntry(
            id = "locale-hydration",
            consumedAtEpochMillis = timestamp,
            amountMl = 250,
        )
        val meal = NutritionEntry(
            id = "locale-nutrition",
            consumedAtEpochMillis = timestamp,
            mealType = if (localeTag.startsWith("fa")) "ناهار" else "Lunch",
            description = "Oatmeal",
        )
        render(
            workoutSessions = listOf(activeWorkout),
            focusSessions = listOf(focus),
            hydrationEntries = listOf(hydration),
            nutritionEntries = listOf(meal),
            enabledModules = setOf("fitness", "study"),
            localeTag = localeTag,
        )
    }

    @Test
    fun activeWellnessTimestampsRespectEnglishLocale() {
        renderActiveWellnessTimestamps("en-US")
        composeRule.onNodeWithText("2026/12/16 12:00", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_hydration").performClick()
        composeRule.onNodeWithText("2026/12/16 12:00", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_nutrition").performClick()
        composeRule.onNodeWithText("2026/12/16 12:00", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_focus").performClick()
        composeRule.onNodeWithText("2026/12/16 12:00", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun activeWellnessTimestampsRespectPersianLocale() {
        renderActiveWellnessTimestamps("fa-IR")
        composeRule.onNodeWithText("۱۴۰۵/۰۹/۲۵ ۱۲:۰۰", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_hydration").performClick()
        composeRule.onNodeWithText("۱۴۰۵/۰۹/۲۵ ۱۲:۰۰", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_nutrition").performClick()
        composeRule.onNodeWithText("۱۴۰۵/۰۹/۲۵ ۱۲:۰۰", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_focus").performClick()
        composeRule.onNodeWithText("۱۴۰۵/۰۹/۲۵ ۱۲:۰۰", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun wellnessCountersUseEnglishLocaleDigits() {
        val timestamp = Instant.parse("2026-12-16T08:30:00Z").toEpochMilli()
        val hydrationTimestamp = System.currentTimeMillis()
        render(
            workoutSessions = listOf(
                WorkoutSession(
                    id = "english-workout",
                    title = "English workout",
                    startedAtEpochMillis = timestamp,
                    endedAtEpochMillis = timestamp + 60L * 60L * 1000L,
                    createdAtEpochMillis = timestamp,
                ),
            ),
            exerciseSets = listOf(
                ExerciseSet(
                    id = "english-set",
                    sessionId = "english-workout",
                    exerciseName = "Squat",
                    setNumber = 12,
                    repetitions = 8,
                    weightKg = 7.5,
                ),
            ),
            hydrationEntries = listOf(
                HydrationEntry(id = "english-hydration-1", consumedAtEpochMillis = hydrationTimestamp, amountMl = 250),
                HydrationEntry(id = "english-hydration-2", consumedAtEpochMillis = hydrationTimestamp, amountMl = 500),
            ),
            focusSessions = listOf(
                FocusSession(
                    id = "english-focus",
                    subject = "English focus",
                    startedAtEpochMillis = timestamp,
                    endedAtEpochMillis = timestamp + 60L * 60L * 1000L,
                    interruptionCount = 12,
                ),
            ),
            enabledModules = setOf("fitness", "hydration", "nutrition", "study"),
            localeTag = "en-US",
        )

        composeRule.onNodeWithText("Recorded exercises / sets: 1", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Squat", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_hydration").performClick()
        composeRule.onNodeWithText("Logged today: 750 mL", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_focus").performClick()
        composeRule.onNodeWithText("12 interruptions", substring = true).assertIsDisplayed()
    }

    @Test
    fun wellnessCountersUsePersianLocaleDigits() {
        val timestamp = Instant.parse("2026-12-16T08:30:00Z").toEpochMilli()
        val hydrationTimestamp = System.currentTimeMillis()
        render(
            workoutSessions = listOf(
                WorkoutSession(
                    id = "persian-workout",
                    title = "تمرین فارسی",
                    startedAtEpochMillis = timestamp,
                    endedAtEpochMillis = timestamp + 60L * 60L * 1000L,
                    createdAtEpochMillis = timestamp,
                ),
            ),
            exerciseSets = listOf(
                ExerciseSet(
                    id = "persian-set",
                    sessionId = "persian-workout",
                    exerciseName = "اسکوات",
                    setNumber = 12,
                    repetitions = 8,
                    weightKg = 7.5,
                ),
            ),
            hydrationEntries = listOf(
                HydrationEntry(id = "persian-hydration-1", consumedAtEpochMillis = hydrationTimestamp, amountMl = 250),
                HydrationEntry(id = "persian-hydration-2", consumedAtEpochMillis = hydrationTimestamp, amountMl = 500),
            ),
            focusSessions = listOf(
                FocusSession(
                    id = "persian-focus",
                    subject = "تمرکز فارسی",
                    startedAtEpochMillis = timestamp,
                    endedAtEpochMillis = timestamp + 60L * 60L * 1000L,
                    interruptionCount = 12,
                ),
            ),
            enabledModules = setOf("fitness", "hydration", "nutrition", "study"),
            localeTag = "fa-IR",
        )

        composeRule.onNodeWithText("حرکت/ست ثبت‌شده: ۱", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("اسکوات", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_hydration").performClick()
        composeRule.onNodeWithText("مجموع ثبت‌شده امروز: ۷۵۰ میلی‌لیتر", substring = true).assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_focus").performClick()
        composeRule.onNodeWithText("۱۲ وقفه", substring = true).assertIsDisplayed()
    }

    private fun renderCompletedWorkoutDate(localeTag: String) {
        val startedAt = Instant.parse("2026-12-16T08:30:00Z").toEpochMilli()
        val session = WorkoutSession(
            id = "locale-completed-workout",
            title = "Completed workout",
            startedAtEpochMillis = startedAt,
            endedAtEpochMillis = startedAt + 65L * 60L * 1000L,
            createdAtEpochMillis = startedAt,
        )
        render(
            workoutSessions = listOf(session),
            enabledModules = setOf("fitness"),
            localeTag = localeTag,
        )
    }

    @Test
    fun completedWorkoutDateAndTimeRespectEnglishLocale() {
        renderCompletedWorkoutDate("en-US")
        composeRule.onNodeWithText("2026/12/16 12:00", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun completedWorkoutDateAndTimeRespectPersianLocale() {
        renderCompletedWorkoutDate("fa-IR")
        composeRule.onNodeWithText("۱۴۰۵/۰۹/۲۵ ۱۲:۰۰", substring = true).performScrollTo().assertIsDisplayed()
    }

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
        enabledModules: Set<String> = AppModuleRegistry.ids,
        isLoading: Boolean = false,
        localeTag: String = "fa-IR",
    ) {
        composeRule.setContent {
            TraderJournalTheme(localeTag = localeTag) {
                WellnessScreen(
                    workoutPlans = workoutPlans,
                    workoutSessions = workoutSessions,
                    exerciseSets = exerciseSets,
                    hydrationEntries = hydrationEntries,
                    nutritionEntries = nutritionEntries,
                    focusSessions = focusSessions,
                    timezoneId = "Asia/Tehran",
                    enabledModules = enabledModules,
                    isLoading = isLoading,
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
    fun englishLocaleUsesEnglishResourcesAcrossWellnessSections() {
        render(localeTag = "en-US", enabledModules = setOf("fitness", "study"))

        composeRule.onNodeWithText("Exercise, nutrition & focus").assertIsDisplayed()
        composeRule.onNodeWithText("Workout").assertIsDisplayed()
        composeRule.onNodeWithText("Workout plans").assertIsDisplayed()
        composeRule.onNodeWithText("No workout plan has been recorded yet.").assertIsDisplayed()

        composeRule.onNodeWithText("Hydration").performClick()
        composeRule.onNodeWithText("No water or drinks logged yet.").assertIsDisplayed()
        composeRule.onNodeWithText("Nutrition").performClick()
        composeRule.onNodeWithText("No meals have been recorded yet.").assertIsDisplayed()
        composeRule.onNodeWithText("Study & focus").performClick()
        composeRule.onNodeWithText("No focus sessions have been recorded yet.").assertIsDisplayed()
    }

    @Test
    fun wellnessLoadingStateIsDistinctFromAnEmptyModule() {
        render(enabledModules = setOf("fitness"), isLoading = true)
        composeRule.onNodeWithTag("wellness_loading").assertIsDisplayed()
        composeRule.onNodeWithText("در حال بارگذاری اطلاعات…").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("هنوز برنامه تمرینی ثبت نشده است.").fetchSemanticsNodes().size)
    }

    @Test
    fun wellnessHydrationActionsRemainReachableInRtlAtLargeFontScale() {
        var renderedDirection: LayoutDirection? = null
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 1.8f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    renderedDirection = LocalLayoutDirection.current
                    WellnessScreen(
                        workoutPlans = emptyList(),
                        workoutSessions = emptyList(),
                        exerciseSets = emptyList(),
                        hydrationEntries = emptyList(),
                        nutritionEntries = emptyList(),
                        focusSessions = emptyList(),
                        timezoneId = "Asia/Tehran",
                        onSaveWorkoutPlan = {},
                        onDeleteWorkoutPlan = {},
                        onSaveWorkoutSession = {},
                        onDeleteWorkoutSession = {},
                        onSaveExerciseSet = {},
                        onDeleteExerciseSet = {},
                        onSaveHydration = {},
                        onDeleteHydration = {},
                        onSaveNutrition = {},
                        onDeleteNutrition = {},
                        onSaveFocusSession = {},
                        onDeleteFocusSession = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("ورزش، تغذیه و تمرکز").assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_hydration").performClick()
        composeRule.onNodeWithTag("hydration_empty").assertIsDisplayed()
        composeRule.onNodeWithTag("hydration_save").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(LayoutDirection.Rtl, renderedDirection) }
    }

    @Test
    fun studyModuleKeepsFocusAvailableWithoutPlanner() {
        render(enabledModules = setOf("study"))

        composeRule.onNodeWithTag("wellness_tab_focus").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("wellness_tab_workout").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("wellness_tab_hydration").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("wellness_tab_nutrition").fetchSemanticsNodes().size)
    }

    @Test
    fun fitnessTabsStayAvailableWithoutPlannerAndDoNotExposeStudy() {
        render(enabledModules = setOf("fitness"))

        composeRule.onNodeWithTag("wellness_tab_workout").assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_hydration").assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_nutrition").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("wellness_tab_focus").fetchSemanticsNodes().size)
    }

    @Test
    fun disablingAllWellnessModulesShowsEmptyStateWithoutPlanner() {
        render(enabledModules = emptySet())

        composeRule.onNodeWithText(
            "هیچ بخش فعالی در این صفحه وجود ندارد.",
        ).assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("wellness_tab_workout").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("wellness_tab_hydration").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("wellness_tab_nutrition").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("wellness_tab_focus").fetchSemanticsNodes().size)
    }
    @Test
    fun emptyWorkoutStateExplainsTheNextAction() {
        render(enabledModules = setOf("fitness"))
        composeRule.onNodeWithTag("wellness_workout_empty").assertIsDisplayed()
        composeRule.onNodeWithText("برای ثبت جلسه ورزشی، ابتدا یک برنامه تمرینی بسازید.").assertIsDisplayed()
    }

    @Test
    fun hydrationNutritionAndFocusExplainTheirEmptyStates() {
        render(enabledModules = setOf("fitness", "study"))
        composeRule.onNodeWithTag("wellness_tab_hydration").performClick()
        composeRule.onNodeWithTag("hydration_empty").assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_nutrition").performClick()
        composeRule.onNodeWithTag("nutrition_empty").assertIsDisplayed()
        composeRule.onNodeWithTag("wellness_tab_focus").performClick()
        composeRule.onNodeWithTag("focus_empty").assertIsDisplayed()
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
        composeRule.onNodeWithTag("workout_exercise_name").assertIsDisplayed()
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
        composeRule.onNodeWithTag("workout_cancel_delete").assertIsDisplayed()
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
        composeRule.onNodeWithTag("workout_cancel_delete").assertIsDisplayed()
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
        composeRule.onNodeWithTag("wellness_tab_focus").performClick()
        composeRule.onNodeWithTag("focus_delete_session").performScrollTo().performClick()
        composeRule.onNodeWithTag("focus_cancel_delete").assertIsDisplayed()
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
        composeRule.onNodeWithTag("wellness_tab_hydration").performClick()
        composeRule.onNodeWithTag("hydration_preset_500").performClick()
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
        composeRule.onNodeWithTag("wellness_tab_nutrition").performClick()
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
        composeRule.onNodeWithTag("wellness_tab_focus").performClick()
        composeRule.onNodeWithTag("focus_start").performClick()
        composeRule.onNodeWithTag("focus_subject").performTextInput("مطالعه زبان")
        composeRule.onNodeWithTag("focus_save").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals("مطالعه زبان", saved!!.subject)
            assertEquals(null, saved!!.endedAtEpochMillis)
        }
    }
    @Test
    fun deletingWorkoutPlanRequiresConfirmation() {
        var deletedId: String? = null
        val plan = WorkoutPlan(id = "plan-delete", title = "برنامه حذف", createdAtEpochMillis = 100L)
        render(workoutPlans = listOf(plan), onDeleteWorkoutPlan = { deletedId = it })
        composeRule.onNodeWithTag("workout_delete_plan").performScrollTo().performClick()
        composeRule.onNodeWithTag("workout_cancel_delete").assertIsDisplayed()
        composeRule.onNodeWithTag("workout_cancel_delete").performClick()
        composeRule.runOnIdle { assertEquals(null, deletedId) }
        composeRule.onNodeWithTag("workout_delete_plan").performScrollTo().performClick()
        composeRule.onNodeWithTag("workout_confirm_delete").performClick()
        composeRule.runOnIdle { assertEquals(plan.id, deletedId) }
    }

    @Test
    fun editsHydrationEntryWithoutChangingItsIdentityOrTimestamp() {
        var saved: HydrationEntry? = null
        val original = HydrationEntry(id = "water-edit", consumedAtEpochMillis = 1_700_000_000_000L, amountMl = 250)
        render(hydrationEntries = listOf(original), onSaveHydration = { saved = it })
        composeRule.onNodeWithTag("wellness_tab_hydration").performClick()
        composeRule.onNodeWithTag("hydration_edit").performScrollTo().performClick()
        composeRule.onNodeWithTag("hydration_edit_amount").performTextClearance()
        composeRule.onNodeWithTag("hydration_edit_amount").performTextInput("500")
        composeRule.onNodeWithTag("hydration_edit_save").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals(original.id, saved!!.id)
            assertEquals(original.consumedAtEpochMillis, saved!!.consumedAtEpochMillis)
            assertEquals(500, saved!!.amountMl)
        }
    }

    @Test
    fun deletingHydrationEntryRequiresConfirmation() {
        var deletedId: String? = null
        val entry = HydrationEntry(id = "water-delete", consumedAtEpochMillis = 1_700_000_000_000L, amountMl = 250)
        render(hydrationEntries = listOf(entry), onDeleteHydration = { deletedId = it })
        composeRule.onNodeWithTag("wellness_tab_hydration").performClick()
        composeRule.onNodeWithTag("hydration_delete").performScrollTo().performClick()
        composeRule.onNodeWithTag("hydration_cancel_delete").performClick()
        composeRule.runOnIdle { assertEquals(null, deletedId) }
        composeRule.onNodeWithTag("hydration_delete").performScrollTo().performClick()
        composeRule.onNodeWithTag("hydration_confirm_delete").performClick()
        composeRule.runOnIdle { assertEquals(entry.id, deletedId) }
    }

    @Test
    fun editsNutritionEntryAndPreservesOptionalFieldsAndIdentity() {
        var saved: NutritionEntry? = null
        val original = NutritionEntry(
            id = "meal-edit", consumedAtEpochMillis = 1_700_000_000_000L,
            mealType = "ناهار", description = "غذای قبلی", caloriesKcal = 420.0,
            proteinGrams = 20.0,
        )
        render(nutritionEntries = listOf(original), onSaveNutrition = { saved = it })
        composeRule.onNodeWithTag("wellness_tab_nutrition").performClick()
        composeRule.onNodeWithTag("nutrition_edit").performScrollTo().performClick()
        composeRule.onNodeWithTag("nutrition_description").performTextClearance()
        composeRule.onNodeWithTag("nutrition_description").performTextInput("غذای اصلاح‌شده")
        composeRule.onNodeWithTag("nutrition_save").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals(original.id, saved!!.id)
            assertEquals(original.consumedAtEpochMillis, saved!!.consumedAtEpochMillis)
            assertEquals("غذای اصلاح‌شده", saved!!.description)
            assertEquals(420.0, saved!!.caloriesKcal!!, 0.0)
            assertEquals(20.0, saved!!.proteinGrams!!, 0.0)
        }
    }

    @Test
    fun deletingNutritionEntryRequiresConfirmation() {
        var deletedId: String? = null
        val entry = NutritionEntry(
            id = "meal-delete", consumedAtEpochMillis = 1_700_000_000_000L,
            mealType = "ناهار", description = "غذای حذف",
        )
        render(nutritionEntries = listOf(entry), onDeleteNutrition = { deletedId = it })
        composeRule.onNodeWithTag("wellness_tab_nutrition").performClick()
        composeRule.onNodeWithTag("nutrition_delete").performScrollTo().performClick()
        composeRule.onNodeWithTag("nutrition_cancel_delete").performClick()
        composeRule.runOnIdle { assertEquals(null, deletedId) }
        composeRule.onNodeWithTag("nutrition_delete").performScrollTo().performClick()
        composeRule.onNodeWithTag("nutrition_confirm_delete").performClick()
        composeRule.runOnIdle { assertEquals(entry.id, deletedId) }
    }

}
