package ir.trader.journal.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.Reminder
import java.io.File
import java.nio.file.Files
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.junit.Assert.assertTrue
import org.junit.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DataStoreReminderRepositoryTest {
    @Test
    fun generatedReminderReconciliationIsAtomicAndKeepsManualReminder() = runBlocking {
        withRepository { repository ->
            val manual = Reminder(id = "manual", title = "Water", hour = 8, minute = 0)
            repository.saveReminder(manual)
            val task = generatedTask("task-1", LocalDate.of(2026, 12, 13))
            val first = repository.reconcilePlannerReminders(listOf(task), emptyList(), zone, now)
            val second = repository.reconcilePlannerReminders(listOf(task), emptyList(), zone, now)
            val reminders = repository.observeReminders().first()

            assertEquals(1, first.createdCount)
            assertEquals(0, second.createdCount)
            assertEquals(2, reminders.size)
            assertTrue(reminders.any { it.id == "manual" })
            assertTrue(reminders.any { it.id == "planner-task:task-1" })
        }
    }

    @Test
    fun reconciliationPreservesEditedDisabledAndSnoozedGeneratedReminders() = runBlocking {
        withRepository { repository ->
            val tasks = listOf(
                generatedTask("edited", LocalDate.of(2026, 12, 13), 9 * 60),
                generatedTask("disabled", LocalDate.of(2026, 12, 13), 10 * 60),
                generatedTask("snoozed", LocalDate.of(2026, 12, 13), 11 * 60),
            )
            repository.reconcilePlannerReminders(tasks, emptyList(), zone, now)
            repository.saveReminder(
                repository.observeReminders().first().first { it.id == "planner-task:edited" }
                    .copy(title = "User title"),
            )
            repository.saveReminder(
                repository.observeReminders().first().first { it.id == "planner-task:disabled" }
                    .copy(isEnabled = false),
            )
            repository.saveReminder(
                repository.observeReminders().first().first { it.id == "planner-task:snoozed" }
                    .copy(snoozedUntilEpochMillis = now + 600_000L),
            )

            val changedTasks = tasks.map { it.copy(title = "Changed ${it.title}", updatedAtEpochMillis = now + 1) }
            val result = repository.reconcilePlannerReminders(changedTasks, emptyList(), zone, now)
            val saved = repository.observeReminders().first()

            assertEquals(3, result.protectedCount)
            assertTrue(saved.any { it.title == "User title" })
            assertTrue(saved.any { it.id == "planner-task:disabled" && !it.isEnabled })
            assertTrue(saved.any { it.id == "planner-task:snoozed" && it.snoozedUntilEpochMillis != null })
        }
    }

    @Test
    fun deletingGeneratedReminderBecomesAProtectedUserCancellation() = runBlocking {
        withRepository { repository ->
            val task = generatedTask("task-cancelled", LocalDate.of(2026, 12, 13))
            repository.reconcilePlannerReminders(listOf(task), emptyList(), zone, now)
            repository.deleteReminder("planner-task:task-cancelled")

            val saved = repository.observeReminders().first().single()
            assertTrue(!saved.isEnabled)
            val result = repository.reconcilePlannerReminders(listOf(task), emptyList(), zone, now)
            assertEquals(1, result.protectedCount)
            assertTrue(repository.observeReminders().first().single().isEnabled.not())
        }
    }

    @Test
    fun removedTaskDeletesOnlyUntouchedGeneratedReminder() = runBlocking {
        withRepository { repository ->
            val task = generatedTask("task-removed", LocalDate.of(2026, 12, 13))
            repository.reconcilePlannerReminders(listOf(task), emptyList(), zone, now)
            val result = repository.reconcilePlannerReminders(emptyList(), emptyList(), zone, now)

            assertEquals(1, result.removedCount)
            assertTrue(repository.observeReminders().first().isEmpty())
        }
    }

    private suspend fun withRepository(block: suspend (DataStoreReminderRepository) -> Unit) {
        val directory = Files.createTempDirectory("planner-reminders").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "reminders.preferences_pb") },
            )
            block(DataStoreReminderRepository(store))
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }

    private fun generatedTask(
        id: String,
        date: LocalDate,
        startMinute: Int = 9 * 60,
    ) = PlannerTask(
        id = id,
        title = "Task $id",
        category = "planning",
        scheduledDateEpochDay = date.toEpochDay(),
        startMinuteOfDay = startMinute,
        durationMinutes = 30,
        createdAtEpochMillis = now,
        updatedAtEpochMillis = now,
        generatedFromTemplateId = "template",
        generatedFromTemplateVersion = 1,
        generatedFingerprint = "b".repeat(64),
    )

    private companion object {
        val zone = ZoneId.of("Asia/Tehran")
        val now = LocalDate.of(2026, 12, 12).atStartOfDay(zone).toInstant().toEpochMilli()
    }
}
