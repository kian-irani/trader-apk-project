package ir.trader.journal.ui.planner

import androidx.compose.ui.test.junit4.createComposeRule
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerGenerationPreview
import ir.trader.journal.domain.model.PlannerTemplate
import ir.trader.journal.domain.model.PlannerTemplateActivity
import ir.trader.journal.domain.model.PlannerTaskFingerprint
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.ui.theme.TraderJournalTheme
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PlannerScreensTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val date = LocalDate.of(2026, 12, 7)

    private fun sampleTask(id: String = "task-1") = PlannerTask(
        id = id,
        title = "مطالعه",
        scheduledDateEpochDay = date.toEpochDay(),
        startMinuteOfDay = 600,
        priority = 3,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 1L,
    )

    @Test
    fun jalaliDatePickerUsesPersianMonthDaysAndReturnsGregorianLocalDate() {
        var selected: LocalDate? = null
        setPersianContent {
            TraderJournalTheme {
                PlannerScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    selectedDate = LocalDate.of(2026, 12, 7),
                    localeTag = "fa-IR",
                    onDateChange = { selected = it },
                    onSaveTask = {},
                    onDeleteTask = {},
                )
            }
        }
        composeRule.onNodeWithTag("planner_pick_date").performClick()
        composeRule.onNodeWithTag("planner_jalali_picker").assertIsDisplayed()
        composeRule.onNodeWithTag("planner_jalali_day_1405_9_21").performClick()
        composeRule.onNodeWithTag("planner_jalali_picker_confirm").performClick()
        composeRule.runOnIdle { assertEquals(LocalDate.of(2026, 12, 12), selected) }
    }

    @Test
    fun disabledModulesRemoveTheirTodayEntryPointsAndPlannerSummary() {
        setPersianContent {
            TraderJournalTheme {
                TodayScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    date = date,
                    localeTag = "fa-IR",
                    currentMinuteOfDay = 500,
                    onOpenPlanner = {},
                    plannerEnabled = false,
                    showLifeEntry = false,
                    showWellnessEntry = false,
                    showPersonalEntry = false,
                )
            }
        }

        composeRule.onNodeWithText(
            "ماژول برنامه‌ریزی غیرفعال است؛ برای فعال‌سازی دوباره به تنظیمات بروید.",
        ).fetchSemanticsNode()
        assertEquals(0, composeRule.onAllNodesWithTag("today_open_planner").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("today_open_life").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("today_open_wellness").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("today_open_personal").fetchSemanticsNodes().size)
    }

    @Test
    fun todayLifeModulesAreClearActionCardsAndKeepTheirNavigationCallbacks() {
        var openedLife = false
        var openedWellness = false
        var openedPersonal = false
        setPersianContent {
            TraderJournalTheme {
                TodayScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    date = date,
                    localeTag = "fa-IR",
                    currentMinuteOfDay = 500,
                    onOpenPlanner = {},
                    onOpenLife = { openedLife = true },
                    onOpenWellness = { openedWellness = true },
                    onOpenPersonal = { openedPersonal = true },
                )
            }
        }

        composeRule.onNodeWithText("بخش‌های زندگی").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("خواب، عادت‌ها و برنامه‌های شخصی").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("تمرین، آب، تغذیه و تمرکز روزانه").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("مدیریت اتفاق‌ها و جریان مالی زندگی").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("today_open_life").performScrollTo().performClick()
        composeRule.onNodeWithTag("today_open_wellness").performScrollTo().performClick()
        composeRule.onNodeWithTag("today_open_personal").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertEquals(true, openedLife)
            assertEquals(true, openedWellness)
            assertEquals(true, openedPersonal)
        }
    }


    @Test
    fun plannerTemplatePreviewCanEditGeneratedTitlesBeforeAtomicApply() {
        var applied: PlannerGenerationPreview? = null
        val template = PlannerTemplate(
            id = "custom:week",
            name = "قالب شخصی",
            description = "قالب آزمایشی",
            version = 2,
            activities = listOf(
                PlannerTemplateActivity(
                    id = "review",
                    title = "بررسی بازار",
                    category = "trading",
                    startMinuteOfDay = 600,
                    durationMinutes = 30,
                ),
            ),
            createdAtEpochMillis = 1L,
        )
        val draft = PlannerTask(
            id = "generated-task",
            title = "بررسی بازار",
            category = "trading",
            scheduledDateEpochDay = date.plusDays(1).toEpochDay(),
            startMinuteOfDay = 600,
            durationMinutes = 30,
            priority = 3,
            repeatDaysMask = 0,
            isEnabled = true,
            createdAtEpochMillis = 10L,
            updatedAtEpochMillis = 10L,
        )
        val generated = draft.copy(
            generatedFromTemplateId = template.id,
            generatedFromTemplateVersion = template.version,
            generatedFingerprint = PlannerTaskFingerprint.compute(draft),
        )
        assertTrue(PlannerTaskFingerprint.isUntouchedGenerated(generated))
        val preview = PlannerGenerationPreview(
            templateId = template.id,
            templateName = template.name,
            startDate = date,
            endDate = date.plusDays(6),
            tasksToUpsert = listOf(generated),
            taskIdsToDelete = emptyList(),
            replacedTaskIds = emptyList(),
            protectedTaskIds = emptyList(),
            conflicts = emptyList(),
        )
        setPersianContent {
            TraderJournalTheme {
                PlannerScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "fa-IR",
                    onDateChange = {},
                    onSaveTask = {},
                    onDeleteTask = {},
                    templates = listOf(template),
                    onPreviewGeneration = { _, _, _ -> preview },
                    onApplyGeneration = { applied = it },
                )
            }
        }

        composeRule.onNodeWithTag("planner_open_templates").performScrollTo().performClick()
        composeRule.onNodeWithTag("planner_preview_template").performClick()
        composeRule.onNodeWithTag("planner_generation_reminder_impact").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("planner_preview_title_generated-task").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("planner_preview_title_generated-task").performScrollTo()
            .performTextInput("بررسی بازار نیویورک")
        composeRule.onNodeWithTag("planner_apply_template").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertNotNull(applied)
            assertEquals("بررسی بازار نیویورک", applied!!.tasksToUpsert.single().title)
            assertEquals(
                false,
                PlannerTaskFingerprint.isUntouchedGenerated(applied!!.tasksToUpsert.single()),
            )
        }
    }

    @Test
    fun cancellingPlannerTemplatePreviewDoesNotApplyChanges() {
        var applyCount = 0
        val template = PlannerTemplate(
            id = "builtin:test",
            name = "قالب آزمایشی",
            description = "قالب داخلی",
            version = 1,
            isBuiltIn = true,
            activities = listOf(PlannerTemplateActivity(id = "review", title = "مرور بازار")),
            createdAtEpochMillis = 1L,
        )
        val preview = PlannerGenerationPreview(
            templateId = template.id,
            templateName = template.name,
            startDate = date,
            endDate = date.plusDays(6),
            tasksToUpsert = listOf(sampleTask("new-task").copy(generatedFromTemplateId = template.id, generatedFromTemplateVersion = 1, generatedFingerprint = "a".repeat(64))),
            taskIdsToDelete = emptyList(),
            replacedTaskIds = emptyList(),
            protectedTaskIds = emptyList(),
            conflicts = emptyList(),
        )
        setPersianContent {
            TraderJournalTheme {
                PlannerScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "fa-IR",
                    onDateChange = {},
                    onSaveTask = {},
                    onDeleteTask = {},
                    templates = listOf(template),
                    onPreviewGeneration = { _, _, _ -> preview },
                    onApplyGeneration = { applyCount += 1 },
                )
            }
        }
        composeRule.onNodeWithTag("planner_open_templates").performScrollTo().performClick()
        composeRule.onNodeWithTag("planner_preview_template").performClick()
        composeRule.onNodeWithText("بازگشت").performClick()
        composeRule.onNodeWithText("انصراف").performClick()

        composeRule.runOnIdle { assertEquals(0, applyCount) }
    }

    @Test
    fun plannerCreatesTaskThroughTheEditor() {
        var saved: PlannerTask? = null
        setPersianContent {
            TraderJournalTheme {
                PlannerScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "fa-IR",
                    onDateChange = {},
                    onSaveTask = { saved = it },
                    onDeleteTask = {},
                )
            }
        }

        composeRule.onNodeWithTag("planner_screen_header").assertIsDisplayed()
        composeRule.onNodeWithTag("planner_add_task").performScrollTo().performClick()
        composeRule.onNodeWithTag("planner_title").performTextInput("مطالعه زبان")
        composeRule.onNodeWithTag("planner_save_task").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals("مطالعه زبان", saved!!.title)
            assertEquals(date.toEpochDay(), saved!!.scheduledDateEpochDay)
        }
    }

    @Test
    fun plannerEditsExistingTaskWithoutChangingItsIdentity() {
        var saved: PlannerTask? = null
        val task = sampleTask()
        setPersianContent {
            TraderJournalTheme {
                PlannerScreen(
                    tasks = listOf(task),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "fa-IR",
                    onDateChange = {},
                    onSaveTask = { saved = it },
                    onDeleteTask = {},
                )
            }
        }
        composeRule.onNodeWithTag("planner_task_${task.id}").performClick()
        composeRule.onNodeWithTag("planner_title").performTextClearance()
        composeRule.onNodeWithTag("planner_title").performTextInput("مطالعه پیشرفته")
        composeRule.onNodeWithTag("planner_save_task").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals(task.id, saved!!.id)
            assertEquals("مطالعه پیشرفته", saved!!.title)
        }
    }

    @Test
    fun plannerDeletesExistingTask() {
        var deletedId: String? = null
        val task = sampleTask()
        setPersianContent {
            TraderJournalTheme {
                PlannerScreen(
                    tasks = listOf(task),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "fa-IR",
                    onDateChange = {},
                    onSaveTask = {},
                    onDeleteTask = { deletedId = it },
                )
            }
        }
        composeRule.onNodeWithTag("planner_task_${task.id}").performClick()
        composeRule.onNodeWithTag("planner_delete_task").performClick()
        composeRule.onNodeWithTag("planner_confirm_delete").performClick()
        composeRule.runOnIdle { assertEquals(task.id, deletedId) }
    }

    @Test
    fun plannerWeekSelectorChangesSelectedDate() {
        var selected: LocalDate? = null
        setPersianContent {
            TraderJournalTheme {
                PlannerScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "fa-IR",
                    onDateChange = { selected = it },
                    onSaveTask = {},
                    onDeleteTask = {},
                )
            }
        }
        composeRule.onNodeWithTag("planner_day_2").performClick()
        composeRule.runOnIdle { assertEquals(date.plusDays(1), selected) }
    }

    @Test
    fun checklistPersistsSelectedDailyStateThroughCallback() {
        var saved: DailyTaskStatus? = null
        val task = sampleTask()
        setPersianContent {
            TraderJournalTheme {
                ChecklistScreen(
                    tasks = listOf(task),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "fa-IR",
                    onDateChange = {},
                    onStatusChange = { saved = it },
                )
            }
        }
        composeRule.onNodeWithTag("checklist_task-${task.id}_done").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals(task.id, saved!!.taskId)
            assertEquals(date.toEpochDay(), saved!!.dateEpochDay)
            assertEquals(DailyTaskState.DONE, saved!!.state)
        }
    }

    @Test
    fun todayDashboardDoesNotShowAnEmptySummaryWhileInitialDataLoads() {
        setPersianContent {
            TraderJournalTheme {
                TodayScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    date = date,
                    localeTag = "fa-IR",
                    currentMinuteOfDay = 500,
                    isLoading = true,
                    onOpenPlanner = {},
                )
            }
        }

        composeRule.onNodeWithTag("today_loading").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("today_progress").fetchSemanticsNodes().size)
        assertEquals(
            0,
            composeRule.onAllNodesWithText("0 از 0 فعالیت انجام شده").fetchSemanticsNodes().size,
        )
        assertEquals(
            0,
            composeRule.onAllNodesWithText("برای ادامه روز فعالیت باقی نمانده است.").fetchSemanticsNodes().size,
        )
        assertEquals(0, composeRule.onAllNodesWithTag("timeline_now").fetchSemanticsNodes().size)
    }

    @Test
    fun todayDashboardShowsAnExplicitEmptyStateWhenNoTasksAreScheduled() {
        setPersianContent {
            TraderJournalTheme {
                TodayScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    date = date,
                    localeTag = "fa-IR",
                    currentMinuteOfDay = 500,
                    onOpenPlanner = {},
                )
            }
        }

        composeRule.onNodeWithTag("today_empty_state").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("هنوز فعالیتی برای امروز برنامه‌ریزی نشده است.").assertIsDisplayed()
        composeRule.onNodeWithText("برای ساختن برنامه روزانه، یک فعالیت اضافه کنید.").assertIsDisplayed()
        composeRule.onNodeWithTag("today_open_planner").performScrollTo().assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("today_progress").fetchSemanticsNodes().size)
        assertEquals(
            0,
            composeRule.onAllNodesWithText("برای ادامه روز فعالیت باقی نمانده است.").fetchSemanticsNodes().size,
        )
    }

    @Test
    fun todayDashboardShowsActualDailyProgress() {
        val task = sampleTask()
        setPersianContent {
            TraderJournalTheme {
                TodayScreen(
                    tasks = listOf(task),
                    statuses = listOf(DailyTaskStatus(task.id, date.toEpochDay(), DailyTaskState.DONE)),
                    date = date,
                    localeTag = "fa-IR",
                    currentMinuteOfDay = 500,
                    onOpenPlanner = {},
                )
            }
        }
        composeRule.onNodeWithTag("today_screen_header").assertIsDisplayed()
        composeRule.onNodeWithTag("today_progress").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("۱ از ۱ فعالیت انجام شده").assertIsDisplayed()
        composeRule.onNodeWithText("۱۰۰%").assertIsDisplayed()
        composeRule.onNodeWithTag("today_progress").fetchSemanticsNode()
        composeRule.onNodeWithTag("timeline_task_task-1").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun todayDashboardShowsOnlyEnabledLifeWellnessAndPersonalEntryPoints() {
        var lifeOpened = false
        var wellnessOpened = false
        var personalOpened = false
        setPersianContent {
            TraderJournalTheme {
                TodayScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    date = date,
                    localeTag = "fa-IR",
                    currentMinuteOfDay = 500,
                    onOpenPlanner = {},
                    onOpenLife = { lifeOpened = true },
                    onOpenWellness = { wellnessOpened = true },
                    onOpenPersonal = { personalOpened = true },
                    plannerEnabled = false,
                    showLifeEntry = true,
                    lifeEntryLabel = "خواب و عادت‌ها",
                    showWellnessEntry = true,
                    wellnessEntryLabel = "ورزش، آب و تغذیه",
                    showPersonalEntry = true,
                )
            }
        }

        composeRule.onNodeWithText("ماژول برنامه‌ریزی غیرفعال است؛ برای فعال‌سازی دوباره به تنظیمات بروید.")
            .assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("today_open_planner").fetchSemanticsNodes().size)
        composeRule.onNodeWithText("خواب و عادت‌ها").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithText("ورزش، آب و تغذیه").performScrollTo().assertIsDisplayed().performClick()
        composeRule.onNodeWithText("رویدادها، درآمد و هزینه").performScrollTo().assertIsDisplayed().performClick()
        composeRule.runOnIdle {
            assertEquals(true, lifeOpened)
            assertEquals(true, wellnessOpened)
            assertEquals(true, personalOpened)
        }
    }


    @Test
    fun plannerUsesEnglishResourcesForScreenStatesAndTaskStatuses() {
        setEnglishContent {
            TraderJournalTheme(localeTag = "en-US") {
                PlannerScreen(
                    tasks = listOf(sampleTask()),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "en-US",
                    onDateChange = {},
                    onSaveTask = {},
                    onDeleteTask = {},
                )
            }
        }

        composeRule.onNodeWithTag("planner_screen_header").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Planner").assertIsDisplayed()
        composeRule.onNodeWithText("Plan activities and track daily progress").assertIsDisplayed()
        composeRule.onNodeWithText("Previous week").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Next week").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Add activity").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Planned").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("10:00 • Priority 3").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun checklistUsesEnglishResourcesForScreenStatesAndTaskStatuses() {
        setEnglishContent {
            TraderJournalTheme(localeTag = "en-US") {
                ChecklistScreen(
                    tasks = listOf(sampleTask()),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "en-US",
                    onDateChange = {},
                    onStatusChange = {},
                )
            }
        }

        composeRule.onNodeWithText("Daily checklist").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("0 of 1 completed").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Planned").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("10:00").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Started").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Done").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Skipped").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun plannerUsesPersianDigitsForTimesAndProgressCounters() {
        setPersianContent {
            TraderJournalTheme {
                PlannerScreen(
                    tasks = listOf(sampleTask()),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "fa-IR",
                    onDateChange = {},
                    onSaveTask = {},
                    onDeleteTask = {},
                )
            }
        }
        composeRule.onNodeWithText("۱۰:۰۰", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("فعالیت‌ها: ۱ • انجام‌شده: ۰").assertIsDisplayed()
    }

    @Test
    fun checklistUsesPersianDigitsForTimesAndProgressCounters() {
        setPersianContent {
            TraderJournalTheme {
                ChecklistScreen(
                    tasks = listOf(sampleTask()),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "fa-IR",
                    onDateChange = {},
                    onStatusChange = {},
                )
            }
        }
        composeRule.onNodeWithText("۱۰:۰۰").assertIsDisplayed()
        composeRule.onNodeWithText("۰ از ۱ انجام شده").assertIsDisplayed()
    }

    private fun setPersianContent(content: @Composable () -> Unit) {
        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("fa-IR"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                content()
            }
        }
    }


    @Test
    fun plannerEditorUsesEnglishResources() {
        setEnglishContent {
            TraderJournalTheme(localeTag = "en-US") {
                PlannerScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "en-US",
                    onDateChange = {},
                    onSaveTask = {},
                    onDeleteTask = {},
                )
            }
        }

        composeRule.onNodeWithTag("planner_add_task").performScrollTo().performClick()
        composeRule.onNodeWithText("New activity").assertIsDisplayed()
        composeRule.onNodeWithText("Activity title").assertIsDisplayed()
        composeRule.onNodeWithText("Description (optional)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Category").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Start time (for example, 09:30)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Duration in minutes (optional)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Repeat weekly (optional)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Start date:", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("planner_save_task").performClick()
        composeRule.onNodeWithText("Activity title is required.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun plannerTemplateGenerationUsesEnglishResources() {
        val template = PlannerTemplate(
            id = "builtin:english",
            name = "Weekly",
            description = "A sample weekly template",
            version = 1,
            isBuiltIn = true,
            activities = listOf(PlannerTemplateActivity(id = "review", title = "Review market")),
            createdAtEpochMillis = 1L,
        )
        val preview = PlannerGenerationPreview(
            templateId = template.id,
            templateName = template.name,
            startDate = date,
            endDate = date.plusDays(6),
            tasksToUpsert = listOf(sampleTask("generated").copy(title = "Review market")),
            taskIdsToDelete = emptyList(),
            replacedTaskIds = emptyList(),
            protectedTaskIds = emptyList(),
            conflicts = emptyList(),
        )
        setEnglishContent {
            TraderJournalTheme(localeTag = "en-US") {
                PlannerScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    selectedDate = date,
                    localeTag = "en-US",
                    onDateChange = {},
                    onSaveTask = {},
                    onDeleteTask = {},
                    templates = listOf(template),
                    onPreviewGeneration = { _, _, _ -> preview },
                    onApplyGeneration = {},
                )
            }
        }

        composeRule.onNodeWithTag("planner_open_templates").performScrollTo().performClick()
        composeRule.onNodeWithText("Plan templates and generation").assertIsDisplayed()
        composeRule.onNodeWithText("Plan template").assertIsDisplayed()
        composeRule.onNodeWithText("Generation range").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("7 days").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("planner_preview_template").performClick()
        composeRule.onNodeWithText("Preview: Weekly").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Create: 1 • Safe replacements: 0").performScrollTo().assertIsDisplayed()
    }

    private fun setEnglishContent(content: @Composable () -> Unit) {
        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("en-US"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                content()
            }
        }
    }

}
