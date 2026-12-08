package ir.trader.journal.data.backup

import ir.trader.journal.data.repository.DataStoreReminderRepository
import ir.trader.journal.domain.model.FullAppBackupRestorePreview
import ir.trader.journal.domain.model.FullAppBackupRestoreResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class FullAppBackupRestoreException(
    message: String,
    cause: Throwable,
    val rollbackSucceeded: Boolean,
) : IllegalStateException(message, cause)

/**
 * Coordinates the Room and DataStore parts of a full-app backup.
 *
 * The encrypted redo journal is durable before DataStore's pending marker is committed.
 * The marker is written atomically with the target reminder snapshot. On process restart,
 * recoverPendingRestore replays the Room snapshot before navigation is allowed.
 */
class FullAppBackupRepository(
    private val roomRepository: FullAppRoomBackupRepository,
    private val reminderRepository: DataStoreReminderRepository,
    private val journalStore: FullAppRestoreJournalStore,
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

    /**
     * Replays an interrupted restore before any feature screen or reminder alarm is started.
     * A pending marker without a readable authenticated journal is a hard recovery error;
     * callers must keep the app behind its recovery gate rather than expose mixed-store data.
     */
    suspend fun recoverPendingRestore() {
        if (!reminderRepository.hasPendingFullAppRestore()) {
            // A crash before the marker commit can leave an unused encrypted journal.
            // It is harmless and will be atomically replaced by the next restore.
            return
        }
        val payload = journalStore.read()
            ?: throw IllegalStateException("A restore is pending but its recovery journal is missing")
        validate(payload)
        roomRepository.restoreSnapshot(payload.room)
        reminderRepository.restoreBackupSnapshot(payload.reminders)
        reminderRepository.clearPendingFullAppRestore()
        journalStore.delete()
    }

    suspend fun restoreEncryptedBackup(
        encrypted: String,
        passphrase: CharArray,
    ): FullAppBackupRestoreResult {
        val payload = FullAppBackupCodec.decodeEncrypted(encrypted, passphrase)
        validate(payload)

        val previousRoom = roomRepository.exportSnapshot()
        val previousReminders = reminderRepository.exportBackupSnapshot()

        // Stage and fsync the encrypted redo journal before the first live-store mutation.
        journalStore.write(payload)
        try {
            // The marker and target reminder data share one DataStore atomic edit.
            reminderRepository.restoreBackupSnapshot(payload.reminders, markRestorePending = true)
            roomRepository.restoreSnapshot(payload.room)
            reminderRepository.clearPendingFullAppRestore()
            journalStore.delete()
        } catch (failure: Exception) {
            val rollbackSucceeded = withContext(NonCancellable) {
                val roomRollback = runCatching { roomRepository.restoreSnapshot(previousRoom) }
                val reminderRollback = runCatching { reminderRepository.restoreBackupSnapshot(previousReminders) }
                val markerCleanup = if (roomRollback.isSuccess && reminderRollback.isSuccess) {
                    runCatching { reminderRepository.clearPendingFullAppRestore() }
                } else {
                    Result.failure(IllegalStateException("Rollback incomplete; recovery journal retained"))
                }
                val journalCleanup = if (markerCleanup.isSuccess) {
                    runCatching { journalStore.delete() }
                } else {
                    Result.failure(IllegalStateException("Recovery journal retained for startup replay"))
                }
                roomRollback.isSuccess && reminderRollback.isSuccess &&
                    markerCleanup.isSuccess && journalCleanup.isSuccess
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
                    "Backup restore failed and the recovery journal was retained"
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
