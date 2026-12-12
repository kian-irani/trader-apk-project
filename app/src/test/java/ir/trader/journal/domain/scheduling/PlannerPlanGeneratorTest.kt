package ir.trader.journal.domain.scheduling

import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.PlannerTaskFingerprint
import ir.trader.journal.domain.model.PlannerTemplate
import ir.trader.journal.domain.model.PlannerTemplateActivity
import ir.trader.journal.domain.model.PlannerRoutineConstraints
import ir.trader.journal.domain.model.PlannerTimeWindow
import ir.trader.journal.domain.model.PlannerGenerationConflictReason
import ir.trader.journal.domain.model.Reminder
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlannerPlanGeneratorTest {
    private val today = LocalDate.of(2026, 12, 12)
    private val template = PlannerTemplate(
        id = "custom:trading",
        name = "Trading",
        description = "Test template",
        version = 3,
        createdAtEpochMillis = 10L,
        activities = listOf(
            PlannerTemplateActivity(
                id = "review",
                title = "Market review",
                category = "trading",
                startMinuteOfDay = 9 * 60,
                durationMinutes = 30,
                daysMask = 127,
            ),
        ),
    )

    @Test
    fun routinePreviewRejectsActivitiesOutsideAwakeWindow() {
        val earlyTemplate = template.copy(
            id = "custom:early",
            activities = listOf(
                PlannerTemplateActivity(
                    id = "early-review",
                    title = "Early review",
                    category = "trading",
                    startMinuteOfDay = 6 * 60,
                    durationMinutes = 30,
                ),
            ),
        )
        val date = today.plusDays(1)
        val preview = PlannerPlanGenerator.preview(
            template = earlyTemplate,
            existingTasks = emptyList(),
            statuses = emptyList(),
            startDate = date,
            dayCount = 1,
            today = today,
            generatedAtEpochMillis = 100L,
            routineConstraints = PlannerRoutineConstraints(
                timezoneId = "Asia/Tehran",
                wakeTimeLocal = "07:30",
                sleepTimeLocal = "00:00",
                trainingDaysMask = 127,
            ),
        )

        assertTrue(preview.tasksToUpsert.isEmpty())
        assertEquals(PlannerGenerationConflictReason.OUTSIDE_AWAKE_WINDOW, preview.conflicts.single().reason)
    }

    @Test
    fun routinePreviewRejectsWorkoutOnUnselectedTrainingDay() {
        val workoutTemplate = template.copy(
            id = "custom:workout",
            activities = listOf(
                PlannerTemplateActivity(
                    id = "workout",
                    title = "Strength training",
                    category = "workout",
                    startMinuteOfDay = 9 * 60,
                    durationMinutes = 45,
                ),
            ),
        )
        val date = today.plusDays(1)
        val preview = PlannerPlanGenerator.preview(
            template = workoutTemplate,
            existingTasks = emptyList(),
            statuses = emptyList(),
            startDate = date,
            dayCount = 1,
            today = today,
            generatedAtEpochMillis = 100L,
            routineConstraints = PlannerRoutineConstraints(
                timezoneId = "Asia/Tehran",
                wakeTimeLocal = "07:30",
                sleepTimeLocal = "00:00",
                trainingDaysMask = 1,
            ),
        )

        assertEquals(PlannerGenerationConflictReason.NON_TRAINING_DAY, preview.conflicts.single().reason)
    }

    @Test
    fun routinePreviewExplainsTradingActivityOutsideConfiguredWindow() {
        val date = today.plusDays(1)
        val preview = PlannerPlanGenerator.preview(
            template = template,
            existingTasks = emptyList(),
            statuses = emptyList(),
            startDate = date,
            dayCount = 1,
            today = today,
            generatedAtEpochMillis = 100L,
            routineConstraints = PlannerRoutineConstraints(
                timezoneId = "Asia/Tehran",
                wakeTimeLocal = "07:30",
                sleepTimeLocal = "00:00",
                trainingDaysMask = 127,
                tradingWindows = listOf(
                    PlannerTimeWindow("london", "London", 127, 10 * 60, 3 * 60),
                ),
            ),
        )

        assertTrue(preview.tasksToUpsert.isEmpty())
        assertEquals(PlannerGenerationConflictReason.OUTSIDE_TRADING_WINDOW, preview.conflicts.single().reason)
    }

    @Test
    fun tradingWindowCanContinueAcrossMidnightUsingPreviousWeekdayMask() {
        val overnightTemplate = template.copy(
            id = "custom:overnight",
            activities = listOf(
                PlannerTemplateActivity(
                    id = "overnight-review",
                    title = "Overnight review",
                    category = "trading",
                    startMinuteOfDay = 30,
                    durationMinutes = 30,
                ),
            ),
        )
        val sunday = today.plusDays(1)
        val saturdayBit = 1 shl (sunday.minusDays(1).dayOfWeek.value - 1)
        val preview = PlannerPlanGenerator.preview(
            template = overnightTemplate,
            existingTasks = emptyList(),
            statuses = emptyList(),
            startDate = sunday,
            dayCount = 1,
            today = today,
            generatedAtEpochMillis = 100L,
            routineConstraints = PlannerRoutineConstraints(
                timezoneId = "Asia/Tehran",
                wakeTimeLocal = "00:00",
                sleepTimeLocal = "00:00",
                trainingDaysMask = 127,
                tradingWindows = listOf(
                    PlannerTimeWindow(
                        id = "overnight",
                        label = "Overnight",
                        daysMask = saturdayBit,
                        startMinuteOfDay = 22 * 60,
                        durationMinutes = 4 * 60,
                    ),
                ),
            ),
        )

        assertEquals(1, preview.tasksToUpsert.size)
        assertTrue(preview.conflicts.isEmpty())
    }

    @Test
    fun previewReportsReminderCreateAndCancelEffectsWithoutMutatingManualReminders() {
        val date = today.plusDays(1)
        val staleDraft = PlannerTask(
            id = "old-generated",
            title = "Old slot",
            category = "trading",
            scheduledDateEpochDay = date.toEpochDay(),
            startMinuteOfDay = 8 * 60,
            durationMinutes = 30,
            createdAtEpochMillis = 10L,
            updatedAtEpochMillis = 10L,
            generatedFromTemplateId = template.id,
            generatedFromTemplateVersion = template.version,
            generatedFingerprint = "a".repeat(64),
        )
        val staleTask = staleDraft.copy(generatedFingerprint = PlannerTaskFingerprint.compute(staleDraft))
        val generatedReminder = PlannerReminderReconciler.reconcile(
            existing = emptyList(),
            tasks = listOf(staleTask),
            statuses = emptyList(),
            zoneId = ZoneId.of("Asia/Tehran"),
            nowEpochMillis = 100L,
        ).reminders.single()
        val manualReminder = Reminder(id = "manual", title = "Manual", hour = 8, minute = 0)
        val replacementTemplate = template.copy(
            activities = listOf(
                PlannerTemplateActivity(
                    id = "new-review",
                    title = "New market review",
                    category = "trading",
                    startMinuteOfDay = 11 * 60,
                    durationMinutes = 30,
                ),
            ),
        )

        val preview = PlannerPlanGenerator.preview(
            template = replacementTemplate,
            existingTasks = listOf(staleTask),
            statuses = emptyList(),
            startDate = date,
            dayCount = 1,
            today = today,
            generatedAtEpochMillis = 100L,
            routineConstraints = PlannerRoutineConstraints(
                timezoneId = "Asia/Tehran",
                wakeTimeLocal = "07:30",
                sleepTimeLocal = "00:00",
                trainingDaysMask = 127,
            ),
            existingReminders = listOf(manualReminder, generatedReminder),
        )

        assertEquals(1, preview.remindersToCreateCount)
        assertEquals(1, preview.remindersToCancelCount)
        assertEquals(0, preview.remindersToUpdateCount)
    }

    @Test
    fun previewIsDeterministicAndNeverGeneratesForTodayOrPastDates() {
        val first = PlannerPlanGenerator.preview(
            template = template,
            existingTasks = emptyList(),
            statuses = emptyList(),
            startDate = today.minusDays(2),
            dayCount = 7,
            today = today,
            generatedAtEpochMillis = 100L,
        )
        val second = PlannerPlanGenerator.preview(
            template = template,
            existingTasks = emptyList(),
            statuses = emptyList(),
            startDate = today.minusDays(2),
            dayCount = 7,
            today = today,
            generatedAtEpochMillis = 100L,
        )

        assertEquals(4, first.tasksToUpsert.size)
        assertEquals(first.tasksToUpsert.map { it.id }, second.tasksToUpsert.map { it.id })
        assertTrue(first.tasksToUpsert.all { it.scheduledDateEpochDay!! > today.toEpochDay() })
        assertTrue(first.tasksToUpsert.all { it.repeatDaysMask == 0 })
        assertTrue(first.tasksToUpsert.all { PlannerTaskFingerprint.isUntouchedGenerated(it) })
    }

    @Test
    fun conflictingManualTaskIsReportedAndNotOverwritten() {
        val date = today.plusDays(1)
        val manual = PlannerTask(
            id = "manual",
            title = "Family appointment",
            category = "personal",
            scheduledDateEpochDay = date.toEpochDay(),
            startMinuteOfDay = 9 * 60 + 15,
            durationMinutes = 30,
            createdAtEpochMillis = 1L,
        )
        val preview = PlannerPlanGenerator.preview(
            template = template,
            existingTasks = listOf(manual),
            statuses = emptyList(),
            startDate = date,
            dayCount = 1,
            today = today,
            generatedAtEpochMillis = 100L,
        )

        assertTrue(preview.tasksToUpsert.isEmpty())
        assertEquals(1, preview.conflicts.size)
        assertEquals("manual", preview.conflicts.single().existing.id)
        assertFalse(preview.canApply)
    }

    @Test
    fun regenerationReplacesOnlyUntouchedFutureItemsAndProtectsEditedOrCompletedItems() {
        val date1 = today.plusDays(1)
        val date2 = today.plusDays(2)
        val date3 = today.plusDays(3)
        val replaceableId = stableTaskId(date1, "review")
        val editedId = stableTaskId(date2, "review")
        val completedId = stableTaskId(date3, "review")
        val replaceable = generatedTask(replaceableId, date1, "Market review")
        val edited = generatedTask(editedId, date2, "Market review").copy(title = "Renamed by user")
        val completed = generatedTask(completedId, date3, "Market review")
        val oldSlot = generatedTask("old-slot", date3, "Old activity").copy(
            generatedFingerprint = generatedTask("old-slot", date3, "Old activity").let { PlannerTaskFingerprint.compute(it) },
        )
        val preview = PlannerPlanGenerator.preview(
            template = template,
            existingTasks = listOf(replaceable, edited, completed, oldSlot),
            statuses = listOf(DailyTaskStatus(completedId, date3.toEpochDay(), DailyTaskState.DONE)),
            startDate = date1,
            dayCount = 3,
            today = today,
            generatedAtEpochMillis = 200L,
        )

        assertTrue(replaceableId in preview.replacedTaskIds)
        assertTrue(editedId in preview.protectedTaskIds)
        assertTrue(completedId in preview.protectedTaskIds)
        assertTrue("old-slot" in preview.taskIdsToDelete)
        assertEquals(1, preview.replaceCount)
    }

    @Test
    fun malformedTemplateOverlapsAreRejectedAtConstruction() {
        val first = PlannerTemplateActivity(
            id = "one",
            title = "First",
            startMinuteOfDay = 9 * 60,
            durationMinutes = 60,
            daysMask = 127,
        )
        val second = PlannerTemplateActivity(
            id = "two",
            title = "Second",
            startMinuteOfDay = 9 * 60 + 30,
            durationMinutes = 30,
            daysMask = 1,
        )

        assertTrue(runCatching {
            template.copy(activities = listOf(first, second))
        }.isFailure)
    }

    private fun stableTaskId(date: LocalDate, activityId: String): String =
        java.util.UUID.nameUUIDFromBytes(
            "${template.id}|${date.toEpochDay()}|${activityId}".toByteArray(Charsets.UTF_8),
        ).toString()

    private fun generatedTask(id: String, date: LocalDate, title: String): PlannerTask {
        val draft = PlannerTask(
            id = id,
            title = title,
            category = "trading",
            scheduledDateEpochDay = date.toEpochDay(),
            startMinuteOfDay = 9 * 60,
            durationMinutes = 30,
            priority = 3,
            createdAtEpochMillis = 10L,
            updatedAtEpochMillis = 10L,
        )
        return draft.copy(
            generatedFromTemplateId = template.id,
            generatedFromTemplateVersion = template.version,
            generatedFingerprint = PlannerTaskFingerprint.compute(draft),
        )
    }
}
