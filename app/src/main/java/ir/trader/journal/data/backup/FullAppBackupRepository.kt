package ir.trader.journal.data.backup

import ir.trader.journal.data.repository.DataStoreReminderRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

data class FullAppBackupRestorePreview(
    val schemaVersion: Int,
    val exportedAtEpochMillis: Long,
    val roomTableCounts: Map<String, Int>,
    val reminderCount: Int,
    val reminderLogCount: Int,
)

data class FullAppBackupRestoreResult(
    val restoredTableCounts: Map<String, Int>,
    val restoredReminderCount: Int,
    val restoredReminderLogCount: Int,
)

class FullAppBackupRestoreException(
    message: String,
    cause: Throwable,
    val rollbackSucceeded: Boolean,
) : IllegalStateException(message, cause)

/**
 * Coordinates the Room and DataStore parts of a full-app backup.
 *
 * Each store has its own atomic write boundary. If the second store fails, the previous
 * snapshots are restored as compensation. A process kill between the two store commits is
 * not crash-atomic; the restore journal/recovery marker is a separate remaining task.
 */
class FullAppBackupRepository(
    private val roomRepository: FullAppRoomBackupRepository,
    private val reminderRepository: DataStoreReminderRepository,
) {
    suspend fun createEncryptedBackup(passphrase: CharArray): String {
        val payload = FullAppBackupPayload(
            room = roomRepository.exportSnapshot(),
            reminders = reminderRepository.exportBackupSnapshot(),
        )
        roomRepository.validateSnapshot(payload.room)
        reminderRepository.validateBackupSnapshot(payload.reminders)
        return FullAppBackupCodec.encodeEncrypted(payload, passphrase)
    }

    fun previewEncryptedBackup(encrypted: String, passphrase: CharArray): FullAppBackupRestorePreview {
        val payload = FullAppBackupCodec.decodeEncrypted(encrypted, passphrase)
        validate(payload)
        return payload.toPreview()
    }

    suspend fun restoreEncryptedBackup(
        encrypted: String,
        passphrase: CharArray,
    ): FullAppBackupRestoreResult {
        val payload = FullAppBackupCodec.decodeEncrypted(encrypted, passphrase)
        validate(payload)

        val previousRoom = roomRepository.exportSnapshot()
        val previousReminders = reminderRepository.exportBackupSnapshot()
        try {
            roomRepository.restoreSnapshot(payload.room)
            reminderRepository.restoreBackupSnapshot(payload.reminders)
        } catch (failure: Throwable) {
            val rollbackSucceeded = withContext(NonCancellable) {
                val roomRollback = runCatching { roomRepository.restoreSnapshot(previousRoom) }
                val reminderRollback = runCatching { reminderRepository.restoreBackupSnapshot(previousReminders) }
                roomRollback.isSuccess && reminderRollback.isSuccess
            }
            if (failure is CancellationException) {
                if (!rollbackSucceeded) failure.addSuppressed(
                    IllegalStateException("Full-app backup rollback did not fully complete"),
                )
                throw failure
            }
            throw FullAppBackupRestoreException(
                message = if (rollbackSucceeded) {
                    "Backup restore failed; previous data was restored"
                } else {
                    "Backup restore failed and rollback was incomplete"
                },
                cause = failure,
                rollbackSucceeded = rollbackSucceeded,
            )
        }
        return payload.toResult()
    }

    private fun validate(payload: FullAppBackupPayload) {
        roomRepository.validateSnapshot(payload.room)
        reminderRepository.validateBackupSnapshot(payload.reminders)
    }

    private fun FullAppBackupPayload.toPreview() = FullAppBackupRestorePreview(
        schemaVersion = FullAppBackupCodec.SCHEMA_VERSION,
        exportedAtEpochMillis = room.exportedAtEpochMillis,
        roomTableCounts = room.tableCounts(),
        reminderCount = reminders.reminders.size,
        reminderLogCount = reminders.logs.size,
    )

    private fun FullAppBackupPayload.toResult() = FullAppBackupRestoreResult(
        restoredTableCounts = room.tableCounts(),
        restoredReminderCount = reminders.reminders.size,
        restoredReminderLogCount = reminders.logs.size,
    )

    private fun FullAppRoomSnapshot.tableCounts() = linkedMapOf(
        "planner_tasks" to plannerTasks.size,
        "daily_task_status" to dailyTaskStatuses.size,
        "sleep_records" to sleepRecords.size,
        "habits" to habits.size,
        "habit_logs" to habitLogs.size,
        "trade_records" to tradeRecords.size,
        "workout_plans" to workoutPlans.size,
        "workout_sessions" to workoutSessions.size,
        "exercise_sets" to exerciseSets.size,
        "hydration_entries" to hydrationEntries.size,
        "nutrition_entries" to nutritionEntries.size,
        "focus_sessions" to focusSessions.size,
        "calendar_events" to calendarEvents.size,
        "finance_transactions" to financeTransactions.size,
        "mt5_notification_inbox" to mt5InboxEvents.size,
    )
}
