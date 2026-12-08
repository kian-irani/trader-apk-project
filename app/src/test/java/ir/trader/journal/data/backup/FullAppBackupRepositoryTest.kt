package ir.trader.journal.data.backup

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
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
import java.io.IOException
import java.nio.file.Files
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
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
        withRepositories { database, reminders, repository, _ ->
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
            assertTrue(!reminders.hasPendingFullAppRestore())
            assertTrue(journalStore.read() == null)
        }
    }

    @Test
    fun invalidReminderSnapshotIsRejectedBeforeRoomOrDataStoreMutation() = runBlocking {
        withRepositories { database, reminders, repository, _ ->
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
    fun datastoreFailureAfterRoomRestoreCompensatesBothStores() = runBlocking {
        withFailOnceDataStore { database, reminders, failingStore, repository ->
            val backupTrade = sampleTrade().copy(id = "backup-trade")
            val backupReminder = sampleReminder().copy(id = "backup-reminder")
            val backupLog = ReminderLog(backupReminder.id, 20_001L, ReminderOutcome.DONE, 3L)
            database.tradeRecordDao().upsert(backupTrade)
            reminders.saveReminder(backupReminder)
            reminders.saveLog(backupLog)
            val encrypted = repository.createEncryptedBackup(PASSPHRASE)

            val previousTrade = sampleTrade().copy(id = "previous-trade", symbol = "EURUSD")
            val previousReminder = sampleReminder().copy(id = "previous-reminder", title = "Previous")
            val previousLog = ReminderLog(previousReminder.id, 19_999L, ReminderOutcome.SKIPPED, 4L)
            database.tradeRecordDao().clearAll()
            database.tradeRecordDao().upsert(previousTrade)
            reminders.deleteReminder(backupReminder.id)
            reminders.saveReminder(previousReminder)
            reminders.saveLog(previousLog)

            failingStore.failNextUpdate = true
            val failure = runCatching {
                repository.restoreEncryptedBackup(encrypted, PASSPHRASE)
            }.exceptionOrNull() as FullAppBackupRestoreException

            assertTrue(failure.rollbackSucceeded)
            assertEquals(listOf(previousTrade), database.tradeRecordDao().observeAll().first())
            assertEquals(listOf(previousReminder), reminders.observeReminders().first())
            assertEquals(listOf(previousLog), reminders.observeLogs().first())
        }
    }

    @Test
    fun pendingJournalReplaysRoomSnapshotAfterProcessRestart() = runBlocking {
        withRepositories { database, reminders, _, journalStore ->
            val previousTrade = sampleTrade().copy(id = "before-restore", symbol = "EURUSD")
            val targetTrade = sampleTrade().copy(id = "after-restore", symbol = "XAUUSD")
            val previousReminder = sampleReminder().copy(id = "before-reminder")
            val targetReminder = sampleReminder().copy(id = "after-reminder")

            database.tradeRecordDao().upsert(previousTrade)
            reminders.saveReminder(previousReminder)

            database.tradeRecordDao().upsert(targetTrade)
            reminders.saveReminder(targetReminder)
            val targetPayload = FullAppBackupPayload(
                room = repositoryRoomSnapshot(database),
                reminders = reminders.exportBackupSnapshot(),
            )

            // Simulate process death after the journal + DataStore marker commit but before
            // the Room replacement transaction begins.
            database.tradeRecordDao().clearAll()
            database.tradeRecordDao().upsert(previousTrade)
            reminders.restoreBackupSnapshot(ReminderBackupSnapshot(listOf(previousReminder), emptyList()))
            journalStore.write(targetPayload)
            reminders.restoreBackupSnapshot(targetPayload.reminders, markRestorePending = true)

            val processRestartedRepository = FullAppBackupRepository(
                FullAppRoomBackupRepository(database),
                reminders,
                journalStore,
            )
            processRestartedRepository.recoverPendingRestore()

            assertEquals(listOf(targetTrade), database.tradeRecordDao().observeAll().first())
            assertEquals(listOf(targetReminder), reminders.observeReminders().first())
            assertTrue(reminders.observeLogs().first().isEmpty())
            assertTrue(!reminders.hasPendingFullAppRestore())
            assertTrue(journalStore.read() == null)
        }
    }

    @Test
    fun pendingMarkerWithoutJournalFailsClosedAndKeepsMarker() = runBlocking {
        withRepositories { database, reminders, _, _ ->
            reminders.restoreBackupSnapshot(
                ReminderBackupSnapshot(emptyList(), emptyList()),
                markRestorePending = true,
            )
            val repository = FullAppBackupRepository(
                FullAppRoomBackupRepository(database),
                reminders,
                EncryptedFileFullAppRestoreJournalStore(
                    File.createTempFile("missing-restore-journal", ".bin"),
                    TestJournalCipher(),
                ),
            )

            assertTrue(runCatching { repository.recoverPendingRestore() }.isFailure)
            assertTrue(reminders.hasPendingFullAppRestore())
        }
    }

    @Test
    fun wrongPassphraseCannotMutateCurrentData() = runBlocking {
        withRepositories { database, reminders, repository, _ ->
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

    private class TestJournalCipher : RestoreJournalCipher {
        private val key = SecretKeySpec(ByteArray(32) { (it + 1).toByte() }, "AES")

        override fun encrypt(plainText: ByteArray): ByteArray {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            return cipher.iv + cipher.doFinal(plainText)
        }

        override fun decrypt(cipherText: ByteArray): ByteArray {
            require(cipherText.size > 12)
            val iv = cipherText.copyOfRange(0, 12)
            val encrypted = cipherText.copyOfRange(12, cipherText.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            return cipher.doFinal(encrypted)
        }
    }

    private class FailOnceDataStore(
        private val delegate: DataStore<Preferences>,
    ) : DataStore<Preferences> {
        var failNextUpdate = false

        override val data: Flow<Preferences>
            get() = delegate.data

        override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
            if (failNextUpdate) {
                failNextUpdate = false
                throw IOException("Injected DataStore restore failure")
            }
            return delegate.updateData(transform)
        }
    }

    private suspend fun withFailOnceDataStore(
        block: suspend (
            TraderDatabase,
            DataStoreReminderRepository,
            FailOnceDataStore,
            FullAppBackupRepository,
        ) -> Unit,
    ) {
        val database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            TraderDatabase::class.java,
        ).allowMainThreadQueries().build()
        val directory = Files.createTempDirectory("full-app-backup-rollback").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val delegate = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "reminders.preferences_pb") },
            )
            val failingStore = FailOnceDataStore(delegate)
            val reminderRepository = DataStoreReminderRepository(failingStore)
            val journalStore = EncryptedFileFullAppRestoreJournalStore(
                File(directory, "restore-journal.bin"),
                TestJournalCipher(),
            )
            val repository = FullAppBackupRepository(
                FullAppRoomBackupRepository(database),
                reminderRepository,
                journalStore,
            )
            block(database, reminderRepository, failingStore, repository)
        } finally {
            scope.cancel()
            database.close()
            directory.deleteRecursively()
        }
    }

    private suspend fun withRepositories(
        block: suspend (
            TraderDatabase,
            DataStoreReminderRepository,
            FullAppBackupRepository,
            FullAppRestoreJournalStore,
        ) -> Unit,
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
            val journalStore = EncryptedFileFullAppRestoreJournalStore(
                File(directory, "restore-journal.bin"),
                TestJournalCipher(),
            )
            val repository = FullAppBackupRepository(
                FullAppRoomBackupRepository(database),
                reminderRepository,
                journalStore,
            )
            block(database, reminderRepository, repository, journalStore)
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
