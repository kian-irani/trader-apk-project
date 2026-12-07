package ir.trader.journal.data.backup

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.repository.DataStoreReminderRepository
import ir.trader.journal.data.repository.ReminderBackupSnapshot
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.ReminderLog
import ir.trader.journal.domain.model.ReminderOutcome
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FullAppBackupRepositoryTest {
    @Test
    fun encryptedBackupPreviewsAndRestoresRoomAndReminderData() = runBlocking {
        withRepositories { database, reminders, repository ->
            database.tradeRecordDao().upsert(sampleTrade())
            val reminder = sampleReminder()
            reminders.saveReminder(reminder)
            reminders.saveLog(ReminderLog(reminder.id, 20_000L, ReminderOutcome.DONE, 2L))

            val encrypted = repository.createEncryptedBackup(PASSPHRASE)
            val preview = repository.previewEncryptedBackup(encrypted, PASSPHRASE)
            assertEquals(1, preview.roomTableCounts["trade_records"])
            assertEquals(1, preview.reminderCount)
            assertEquals(1, preview.reminderLogCount)

            database.tradeRecordDao().delete("trade-1")
            reminders.deleteReminder(reminder.id)
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
            assertTrue(reminders.observeReminders().first().isEmpty())

            val restored = repository.restoreEncryptedBackup(encrypted, PASSPHRASE)
            assertEquals(1, restored.restoredTableCounts["trade_records"])
            assertEquals(1, restored.restoredReminderCount)
            assertEquals(1, restored.restoredReminderLogCount)
            assertEquals(listOf(sampleTrade()), database.tradeRecordDao().observeAll().first())
            assertEquals(listOf(reminder), reminders.observeReminders().first())
            assertEquals(1, reminders.observeLogs().first().size)
        }
    }

    @Test
    fun invalidReminderSnapshotIsRejectedBeforeRoomOrDataStoreMutation() = runBlocking {
        withRepositories { database, reminders, repository ->
            database.tradeRecordDao().upsert(sampleTrade())
            val currentReminder = sampleReminder()
            reminders.saveReminder(currentReminder)

            val validPayload = FullAppBackupPayload(
                room = repositoryRoomSnapshot(database),
                reminders = ReminderBackupSnapshot(
                    reminders = listOf(currentReminder, currentReminder),
                    logs = emptyList(),
                ),
            )
            val invalidEncrypted = FullAppBackupCodec.encodeEncrypted(validPayload, PASSPHRASE)

            assertTrue(runCatching {
                repository.restoreEncryptedBackup(invalidEncrypted, PASSPHRASE)
            }.isFailure)
            assertEquals(listOf(sampleTrade()), database.tradeRecordDao().observeAll().first())
            assertEquals(listOf(currentReminder), reminders.observeReminders().first())
        }
    }

    @Test
    fun wrongPassphraseCannotMutateCurrentData() = runBlocking {
        withRepositories { database, reminders, repository ->
            database.tradeRecordDao().upsert(sampleTrade())
            val encrypted = repository.createEncryptedBackup(PASSPHRASE)
            database.tradeRecordDao().delete("trade-1")

            assertTrue(runCatching {
                repository.restoreEncryptedBackup(encrypted, "wrong passphrase".toCharArray())
            }.isFailure)
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
        }
    }

    private suspend fun repositoryRoomSnapshot(database: TraderDatabase) =
        FullAppRoomBackupRepository(database).exportSnapshot(2_000L)

    private suspend fun withRepositories(
        block: suspend (TraderDatabase, DataStoreReminderRepository, FullAppBackupRepository) -> Unit,
    ) {
        val database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            TraderDatabase::class.java,
        ).allowMainThreadQueries().build()
        val directory = Files.createTempDirectory("full-app-backup-orchestration").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "reminders.preferences_pb") },
            )
            val reminderRepository = DataStoreReminderRepository(store)
            val repository = FullAppBackupRepository(
                FullAppRoomBackupRepository(database),
                reminderRepository,
            )
            block(database, reminderRepository, repository)
        } finally {
            scope.cancel()
            database.close()
            directory.deleteRecursively()
        }
    }

    private fun sampleTrade() = TradeRecordEntity(
        id = "trade-1",
        symbol = "XAUUSD",
        direction = "BUY",
        entryPrice = 2_650.0,
        stopLoss = 2_640.0,
        takeProfit = 2_670.0,
        exitPrice = null,
        volume = 0.1,
        openedAtEpochMillis = 100L,
        closedAtEpochMillis = null,
        profitLoss = null,
        notes = "sample",
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 2L,
    )

    private fun sampleReminder() = Reminder(
        id = "reminder-1",
        title = "Water",
        note = null,
        hour = 8,
        minute = 30,
        daysMask = 127,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 2L,
    )

    private companion object {
        val PASSPHRASE = "correct horse battery".toCharArray()
    }
}
