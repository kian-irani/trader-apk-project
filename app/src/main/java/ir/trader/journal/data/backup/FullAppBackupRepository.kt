package ir.trader.journal.data.backup

import ir.trader.journal.data.repository.DataStoreReminderRepository
import ir.trader.journal.domain.model.FullAppBackupRestorePreview
import ir.trader.journal.domain.model.FullAppBackupRestoreResult
import java.io.FileNotFoundException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class FullAppBackupRestoreException(
    message: String,
    cause: Throwable,
    val rollbackSucceeded: Boolean,
) : IllegalStateException(message, cause)

/**
 * Coordinates Room and DataStore restore as one recoverable operation.
 *
 * A durable pre-restore snapshot is committed before either store is changed. If the process
 * dies between the Room transaction and DataStore edit (or before journal deletion), startup
 * restores the previous snapshot to both stores before the app UI is exposed.
 */
class FullAppBackupRepository(
    private val roomRepository: FullAppRoomBackupRepository,
    private val reminderRepository: DataStoreReminderRepository,
    private val restoreJournal: FullAppRestoreJournal? = null,
) {
    private val restoreMutex = Mutex()

    suspend fun createEncryptedBackup(passphrase: CharArray): String = restoreMutex.withLock {
        val payload = FullAppBackupPayload(
            room = roomRepository.exportSnapshot(),
            reminders = reminderRepository.exportBackupSnapshot(),
        )
        roomRepository.validateSnapshot(payload.room)
        reminderRepository.validateBackupSnapshot(payload.reminders)
        FullAppBackupCodec.encodeEncrypted(payload, passphrase)
    }

    fun previewEncryptedBackup(encrypted: String, passphrase: CharArray): FullAppBackupRestorePreview {
        val payload = FullAppBackupCodec.decodeEncrypted(encrypted, passphrase)
        validate(payload)
        return payload.toPreview()
    }

    /**
     * Rolls back a restore interrupted by process death. The caller must invoke this before
     * exposing repository-backed screens or allowing user mutations.
     */
    suspend fun recoverInterruptedRestore(): Boolean = restoreMutex.withLock {
        val previous = withContext(Dispatchers.IO) {
            try {
                restoreJournal?.read()
            } catch (missing: FileNotFoundException) {
                null
            }
        } ?: return@withLock false

        withContext(NonCancellable) {
            roomRepository.restoreSnapshot(previous.room)
            reminderRepository.restoreBackupSnapshot(previous.reminders)
            withContext(Dispatchers.IO) { restoreJournal?.clear() }
            runCatching { roomRepository.removeAttachmentsWithoutTrades() }
        }
        true
    }

    suspend fun restoreEncryptedBackup(
        encrypted: String,
        passphrase: CharArray,
    ): FullAppBackupRestoreResult = restoreMutex.withLock {
        val payload = FullAppBackupCodec.decodeEncrypted(encrypted, passphrase)
        validate(payload)

        val previous = FullAppBackupPayload(
            room = roomRepository.exportSnapshot(),
            reminders = reminderRepository.exportBackupSnapshot(),
        )
        // A failed journal write aborts before any live data is changed.
        withContext(Dispatchers.IO) { restoreJournal?.write(previous) }

        try {
            roomRepository.restoreSnapshot(payload.room)
            reminderRepository.restoreBackupSnapshot(payload.reminders)
            withContext(Dispatchers.IO) { restoreJournal?.clear() }
            runCatching { roomRepository.removeAttachmentsWithoutTrades() }
        } catch (failure: Throwable) {
            val rollbackSucceeded = withContext(NonCancellable) {
                val roomRollback = runCatching { roomRepository.restoreSnapshot(previous.room) }
                val reminderRollback = runCatching { reminderRepository.restoreBackupSnapshot(previous.reminders) }
                val restored = roomRollback.isSuccess && reminderRollback.isSuccess
                if (restored) {
                    withContext(Dispatchers.IO) { runCatching { restoreJournal?.clear() } }
                    runCatching { roomRepository.removeAttachmentsWithoutTrades() }
                }
                restored
            }
            if (failure is CancellationException) {
                if (!rollbackSucceeded) failure.addSuppressed(
                    IllegalStateException("Full-app backup rollback did not fully complete; recovery journal retained"),
                )
                throw failure
            }
            throw FullAppBackupRestoreException(
                message = if (rollbackSucceeded) {
                    "Backup restore failed; previous data was restored"
                } else {
                    "Backup restore failed and recovery journal was retained"
                },
                cause = failure,
                rollbackSucceeded = rollbackSucceeded,
            )
        }
        payload.toResult()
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
        "trading_account_profiles" to tradingAccountProfiles.size,
        "trading_instrument_profiles" to tradingInstrumentProfiles.size,
        "trade_edit_history" to tradeEditHistory.size,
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
