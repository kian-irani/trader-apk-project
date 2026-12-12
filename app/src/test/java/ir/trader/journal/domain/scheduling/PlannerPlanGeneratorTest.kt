package ir.trader.journal.domain.scheduling

import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.PlannerTaskFingerprint
import ir.trader.journal.domain.model.PlannerTemplate
import ir.trader.journal.domain.model.PlannerTemplateActivity
import java.time.LocalDate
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
        val replaceable = generatedTask("replaceable", date1, "Market review")
        val edited = generatedTask("edited", date2, "Renamed by user")
        val completed = generatedTask("completed", date3, "Market review")
        val oldSlot = generatedTask("old-slot", date3, "Old activity").copy(
            generatedFingerprint = generatedTask("old-slot", date3, "Old activity").let { PlannerTaskFingerprint.compute(it) },
        )
        val preview = PlannerPlanGenerator.preview(
            template = template,
            existingTasks = listOf(replaceable, edited, completed, oldSlot),
            statuses = listOf(DailyTaskStatus("completed", date3.toEpochDay(), DailyTaskState.DONE)),
            startDate = date1,
            dayCount = 3,
            today = today,
            generatedAtEpochMillis = 200L,
        )

        assertTrue("replaceable" in preview.replacedTaskIds)
        assertTrue("edited" in preview.protectedTaskIds)
        assertTrue("completed" in preview.protectedTaskIds)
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
