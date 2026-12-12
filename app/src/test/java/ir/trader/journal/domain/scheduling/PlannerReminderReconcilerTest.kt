package ir.trader.journal.domain.scheduling

import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.Reminder
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlannerReminderReconcilerTest {
    private val zone = ZoneId.of("Asia/Tehran")
    private val now = LocalDate.of(2026, 12, 12).atStartOfDay(zone).toInstant().toEpochMilli()

    @Test
    fun createsStableOneTimeReminderAndReconciliationIsIdempotent() {
        val task = generatedTask("task-1", LocalDate.of(2026, 12, 13), 9 * 60)
        val first = PlannerReminderReconciler.reconcile(emptyList(), listOf(task), emptyList(), zone, now)
        val second = PlannerReminderReconciler.reconcile(first.reminders, listOf(task), emptyList(), zone, now)

        assertEquals(1, first.createdCount)
        assertEquals(0, second.createdCount)
        assertEquals(0, second.updatedCount)
        assertEquals(first.reminders.single().id, second.reminders.single().id)
        assertEquals("planner-task:task-1", second.reminders.single().id)
        assertNotNull(second.reminders.single().generatedContentFingerprint)
    }

    @Test
    fun manualPlannerTasksNeverCreateGeneratedReminders() {
        val manual = generatedTask("manual-task", LocalDate.of(2026, 12, 13)).copy(
            generatedFromTemplateId = null,
            generatedFromTemplateVersion = null,
            generatedFingerprint = null,
        )
        val result = PlannerReminderReconciler.reconcile(emptyList(), listOf(manual), emptyList(), zone, now)

        assertTrue(result.reminders.isEmpty())
        assertEquals(0, result.createdCount)
    }

    @Test
    fun changedTaskUpdatesOnlyAnUntouchedGeneratedReminder() {
        val date = LocalDate.of(2026, 12, 13)
        val original = generatedTask("task-2", date, 9 * 60)
        val current = PlannerReminderReconciler.reconcile(emptyList(), listOf(original), emptyList(), zone, now).reminders.single()
        val changedTask = original.copy(title = "Updated task", startMinuteOfDay = 10 * 60, updatedAtEpochMillis = now + 1)
        val result = PlannerReminderReconciler.reconcile(listOf(current), listOf(changedTask), emptyList(), zone, now)

        assertEquals(1, result.updatedCount)
        assertEquals("Updated task", result.reminders.single().title)
        assertEquals(10, result.reminders.single().hour)
    }

    @Test
    fun userEditedDisabledAndSnoozedRemindersAreProtected() {
        val date = LocalDate.of(2026, 12, 13)
        val tasks = listOf(
            generatedTask("task-3a", date, 9 * 60),
            generatedTask("task-3b", date, 10 * 60),
            generatedTask("task-3c", date, 11 * 60),
        )
        val generated = PlannerReminderReconciler.reconcile(emptyList(), tasks, emptyList(), zone, now).reminders
        val edited = generated[0].copy(title = "My custom reminder")
        val disabled = generated[1].copy(isEnabled = false)
        val snoozed = generated[2].copy(snoozedUntilEpochMillis = now + 600_000L)
        val result = PlannerReminderReconciler.reconcile(
            listOf(edited, disabled, snoozed),
            tasks,
            emptyList(),
            zone,
            now,
        )

        assertEquals(3, result.protectedCount)
        assertTrue(result.reminders.any { it.title == "My custom reminder" })
        assertTrue(result.reminders.any { !it.isEnabled })
        assertTrue(result.reminders.any { it.snoozedUntilEpochMillis != null })
    }

    @Test
    fun staleGeneratedReminderIsRemovedButManualReminderIsNeverTouched() {
        val task = generatedTask("task-4", LocalDate.of(2026, 12, 13), 9 * 60)
        val generated = PlannerReminderReconciler.reconcile(emptyList(), listOf(task), emptyList(), zone, now).reminders.single()
        val manual = Reminder(id = "manual", title = "Manual", hour = 8, minute = 0)
        val result = PlannerReminderReconciler.reconcile(listOf(generated, manual), emptyList(), emptyList(), zone, now)

        assertEquals(1, result.removedCount)
        assertEquals(listOf(manual), result.reminders)
    }

    @Test
    fun removedTaskDoesNotDeleteAUserEditedGeneratedReminder() {
        val task = generatedTask("edited-stale", LocalDate.of(2026, 12, 13))
        val generated = PlannerReminderReconciler.reconcile(emptyList(), listOf(task), emptyList(), zone, now).reminders.single()
        val edited = generated.copy(note = "Keep my note")
        val result = PlannerReminderReconciler.reconcile(listOf(edited), emptyList(), emptyList(), zone, now)

        assertEquals(0, result.removedCount)
        assertEquals(1, result.protectedCount)
        assertEquals("Keep my note", result.reminders.single().note)
    }

    @Test
    fun completedTaskCancelsOnlyItsUntouchedGeneratedReminder() {
        val date = LocalDate.of(2026, 12, 13)
        val task = generatedTask("task-5", date, 9 * 60)
        val reminder = PlannerReminderReconciler.reconcile(emptyList(), listOf(task), emptyList(), zone, now).reminders.single()
        val status = DailyTaskStatus(
            taskId = task.id,
            dateEpochDay = date.toEpochDay(),
            state = DailyTaskState.DONE,
            note = null,
            updatedAtEpochMillis = now,
        )
        val result = PlannerReminderReconciler.reconcile(listOf(reminder), listOf(task), listOf(status), zone, now)

        assertEquals(1, result.removedCount)
        assertTrue(result.reminders.isEmpty())
    }

    @Test
    fun startedTaskDoesNotKeepASecondReminderPending() {
        val date = LocalDate.of(2026, 12, 13)
        val task = generatedTask("started-task", date)
        val reminder = PlannerReminderReconciler.reconcile(emptyList(), listOf(task), emptyList(), zone, now).reminders.single()
        val status = DailyTaskStatus(
            taskId = task.id,
            dateEpochDay = date.toEpochDay(),
            state = DailyTaskState.STARTED,
            note = null,
            updatedAtEpochMillis = now,
        )
        val result = PlannerReminderReconciler.reconcile(listOf(reminder), listOf(task), listOf(status), zone, now)

        assertEquals(1, result.removedCount)
        assertTrue(result.reminders.isEmpty())
    }

    @Test
    fun localReminderTimeUsesIanaDstRules() {
        val berlin = ZoneId.of("Europe/Berlin")
        val date = LocalDate.of(2027, 3, 28)
        val task = generatedTask("dst-task", date, 2 * 60 + 30)
        val result = PlannerReminderReconciler.reconcile(
            emptyList(),
            listOf(task),
            emptyList(),
            berlin,
            date.minusDays(1).atStartOfDay(berlin).toInstant().toEpochMilli(),
        )

        val reminder = result.reminders.single()
        assertEquals(3, reminder.hour)
        assertEquals(30, reminder.minute)
        assertEquals(1_806_197_400_000L, reminder.oneTimeAtEpochMillis)
    }

    @Test
    fun ambiguousLocalTimeUsesTheZoneRulesEarlierOffsetDeterministically() {
        val berlin = ZoneId.of("Europe/Berlin")
        val date = LocalDate.of(2027, 10, 31)
        val task = generatedTask("dst-overlap", date, 2 * 60 + 30)
        val result = PlannerReminderReconciler.reconcile(
            emptyList(),
            listOf(task),
            emptyList(),
            berlin,
            date.minusDays(1).atStartOfDay(berlin).toInstant().toEpochMilli(),
        )

        val reminder = result.reminders.single()
        assertEquals(2, reminder.hour)
        assertEquals(30, reminder.minute)
        assertEquals(1_824_942_600_000L, reminder.oneTimeAtEpochMillis)
    }

    private fun generatedTask(id: String, date: LocalDate, start: Int = 9 * 60) = PlannerTask(
        id = id,
        title = "Generated $id",
        category = "planning",
        scheduledDateEpochDay = date.toEpochDay(),
        startMinuteOfDay = start,
        durationMinutes = 30,
        createdAtEpochMillis = now,
        updatedAtEpochMillis = now,
        generatedFromTemplateId = "template",
        generatedFromTemplateVersion = 1,
        generatedFingerprint = "a".repeat(64),
    )
}
