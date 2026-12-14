package ir.trader.journal.data.backup

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TradingAccountProfileEntity
import ir.trader.journal.data.local.TradingInstrumentProfileEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.repository.DataStoreReminderRepository
import ir.trader.journal.data.repository.ReminderBackupSnapshot
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.ReminderLog
import ir.trader.journal.domain.model.ReminderOutcome
import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
            val accountProfile = sampleAccountProfile()
            val instrumentProfile = sampleInstrumentProfile()
            val trade = sampleTrade().copy(
                accountProfileId = accountProfile.id,
                instrumentProfileId = instrumentProfile.id,
            )
            database.tradingAccountProfileDao().upsert(accountProfile)
            database.tradingInstrumentProfileDao().upsert(instrumentProfile)
            database.tradeRecordDao().upsert(trade)
            val reminder = sampleReminder()
            reminders.saveReminder(reminder)
            reminders.saveLog(ReminderLog(reminder.id, 20_000L, ReminderOutcome.DONE, 2L))

            val encrypted = repository.createEncryptedBackup(PASSPHRASE)
            val preview = repository.previewEncryptedBackup(encrypted, PASSPHRASE)
            assertEquals(1, preview.roomTableCounts["trade_records"])
            assertEquals(1, preview.roomTableCounts["trading_account_profiles"])
            assertEquals(1, preview.roomTableCounts["trading_instrument_profiles"])
            assertEquals(1, preview.reminderCount)
            assertEquals(1, preview.reminderLogCount)

            database.tradeRecordDao().delete("trade-1")
            database.tradingAccountProfileDao().clearAll()
            database.tradingInstrumentProfileDao().clearAll()
            reminders.deleteReminder(reminder.id)
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
            assertTrue(database.tradingAccountProfileDao().observeAll(true).first().isEmpty())
            assertTrue(database.tradingInstrumentProfileDao().observeAll(true).first().isEmpty())
            assertTrue(reminders.observeReminders().first().isEmpty())

            val restored = repository.restoreEncryptedBackup(encrypted, PASSPHRASE)
            assertEquals(1, restored.restoredTableCounts["trade_records"])
            assertEquals(1, restored.restoredTableCounts["trading_account_profiles"])
            assertEquals(1, restored.restoredTableCounts["trading_instrument_profiles"])
            assertEquals(1, restored.restoredReminderCount)
            assertEquals(1, restored.restoredReminderLogCount)
            assertEquals(listOf(trade), database.tradeRecordDao().observeAll().first())
            assertEquals(listOf(accountProfile), database.tradingAccountProfileDao().observeAll(true).first())
            assertEquals(listOf(instrumentProfile), database.tradingInstrumentProfileDao().observeAll(true).first())
            assertEquals(listOf(reminder), reminders.observeReminders().first())
            assertEquals(1, reminders.observeLogs().first().size)
        }
    }

    @Test
    fun largeDatasetBackupRestoresAllTradeAndReminderRows() = runBlocking {
        withRepositories { database, reminders, repository ->
            val trades = (0 until 1_500).map { index ->
                sampleTrade().copy(
                    id = "bulk-trade-$index",
                    symbol = if (index % 2 == 0) "XAUUSD" else "EURUSD",
                    openedAtEpochMillis = 1_700_000_000_000L + index,
                    notes = "Large backup fixture row $index",
                )
            }
            trades.forEach { database.tradeRecordDao().upsert(it) }

            val reminderRecords = (0 until 300).map { index ->
                sampleReminder().copy(
                    id = "bulk-reminder-$index",
                    title = "Reminder $index",
                    hour = index % 24,
                    minute = index % 60,
                )
            }
            reminders.restoreBackupSnapshot(ReminderBackupSnapshot(reminderRecords, emptyList()))

            val encrypted = repository.createEncryptedBackup(PASSPHRASE)
            val preview = repository.previewEncryptedBackup(encrypted, PASSPHRASE)
            assertEquals(1_500, preview.roomTableCounts["trade_records"])
            assertEquals(300, preview.reminderCount)

            database.tradeRecordDao().clearAll()
            reminders.restoreBackupSnapshot(ReminderBackupSnapshot(emptyList(), emptyList()))
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
            assertTrue(reminders.observeReminders().first().isEmpty())

            val restored = repository.restoreEncryptedBackup(encrypted, PASSPHRASE)
            assertEquals(1_500, restored.restoredTableCounts["trade_records"])
            assertEquals(300, restored.restoredReminderCount)
            assertEquals(1_500, database.tradeRecordDao().observeAll().first().size)
            assertEquals(300, reminders.observeReminders().first().size)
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

    @Test
    fun interruptedRestoreIsRolledBackFromDurableJournalBeforeStartup() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            TraderDatabase::class.java,
        ).allowMainThreadQueries().build()
        val directory = Files.createTempDirectory("full-app-restore-journal").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "reminders.preferences_pb") },
            )
            val reminders = DataStoreReminderRepository(store)
            val roomBackup = FullAppRoomBackupRepository(database)
            val journalFile = File(directory, "restore-journal.json")
            val journal = FullAppRestoreJournal(journalFile)
            val previousTrade = sampleTrade().copy(id = "before-restore", symbol = "XAUUSD")
            val previousReminder = sampleReminder().copy(id = "before-reminder", title = "Before")
            database.tradeRecordDao().upsert(previousTrade)
            reminders.saveReminder(previousReminder)

            // This is the durable point written immediately before a real restore mutates either store.
            journal.write(
                FullAppBackupPayload(
                    room = roomBackup.exportSnapshot(),
                    reminders = reminders.exportBackupSnapshot(),
                ),
            )

            // Simulate process death after Room committed a replacement and before DataStore did.
            database.tradeRecordDao().clearAll()
            database.tradeRecordDao().upsert(sampleTrade().copy(id = "partially-restored", symbol = "EURUSD"))
            reminders.deleteReminder(previousReminder.id)
            reminders.saveReminder(sampleReminder().copy(id = "partially-restored-reminder", title = "Partial"))

            // A new repository instance represents the next process start.
            val restartedRepository = FullAppBackupRepository(
                roomBackup,
                reminders,
                FullAppRestoreJournal(journalFile),
            )
            assertTrue(restartedRepository.recoverInterruptedRestore())
            assertEquals(listOf(previousTrade), database.tradeRecordDao().observeAll().first())
            assertEquals(listOf(previousReminder), reminders.observeReminders().first())
            assertNull(FullAppRestoreJournal(journalFile).read())
            assertFalse(restartedRepository.recoverInterruptedRestore())
        } finally {
            scope.cancel()
            database.close()
            directory.deleteRecursively()
        }
    }


    @Test
    fun corruptTruncatedWrongPasswordAndFutureVersionBackupsCannotMutateLocalStores() = runBlocking {
        withRepositories { database, reminders, repository ->
            val currentAccount = sampleAccountProfile().copy(id = "live-account-profile")
            val currentInstrument = sampleInstrumentProfile().copy(id = "live-instrument-profile")
            val currentTrade = sampleTrade().copy(
                id = "live-trade",
                symbol = "EURUSD",
                accountProfileId = currentAccount.id,
                instrumentProfileId = currentInstrument.id,
            )
            val currentReminder = sampleReminder().copy(id = "live-reminder", title = "Current")
            val currentLog = ReminderLog(currentReminder.id, 20_001L, ReminderOutcome.SKIPPED, 3L)
            database.tradingAccountProfileDao().upsert(currentAccount)
            database.tradingInstrumentProfileDao().upsert(currentInstrument)
            database.tradeRecordDao().upsert(currentTrade)
            reminders.saveReminder(currentReminder)
            reminders.saveLog(currentLog)

            val beforeTrades = database.tradeRecordDao().observeAll().first()
            val beforeAccounts = database.tradingAccountProfileDao().observeAll(true).first()
            val beforeInstruments = database.tradingInstrumentProfileDao().observeAll(true).first()
            val beforeReminders = reminders.observeReminders().first()
            val beforeLogs = reminders.observeLogs().first()
            val validEncrypted = repository.createEncryptedBackup(PASSPHRASE)
            val truncated = validEncrypted.dropLast(12)
            val tamperIndex = validEncrypted.length - 5
            val replacement = if (validEncrypted[tamperIndex] == 'A') "B" else "A"
            val tampered = validEncrypted.replaceRange(tamperIndex, tamperIndex + 1, replacement)
            val malformedJson = BackupEncryption.encrypt("{broken", PASSPHRASE)

            val currentPayload = FullAppBackupPayload(
                room = repositoryRoomSnapshot(database),
                reminders = reminders.exportBackupSnapshot(),
            )
            val futureJson = FullAppBackupCodec.encode(currentPayload)
                .replace("\"schemaVersion\":12", "\"schemaVersion\":99")
            val futureVersion = BackupEncryption.encrypt(futureJson, PASSPHRASE)

            assertTrue(runCatching {
                repository.restoreEncryptedBackup(validEncrypted, "incorrect passphrase".toCharArray())
            }.isFailure)
            assertTrue(runCatching { repository.restoreEncryptedBackup(truncated, PASSPHRASE) }.isFailure)
            assertTrue(runCatching { repository.restoreEncryptedBackup(tampered, PASSPHRASE) }.isFailure)
            assertTrue(runCatching { repository.restoreEncryptedBackup(malformedJson, PASSPHRASE) }.isFailure)
            assertTrue(runCatching { repository.restoreEncryptedBackup(futureVersion, PASSPHRASE) }.isFailure)

            assertEquals(beforeTrades, database.tradeRecordDao().observeAll().first())
            assertEquals(beforeAccounts, database.tradingAccountProfileDao().observeAll(true).first())
            assertEquals(beforeInstruments, database.tradingInstrumentProfileDao().observeAll(true).first())
            assertEquals(beforeReminders, reminders.observeReminders().first())
            assertEquals(beforeLogs, reminders.observeLogs().first())
        }
    }

    @Test
    fun legacyV4BackupIsRestoredThroughTheRepositoryWithoutLosingKnownRecords() = runBlocking {
        withRepositories { database, reminders, repository ->
            val legacyTrade = sampleTrade().copy(id = "legacy-trade", notes = "from old backup")
            val legacyReminder = sampleReminder().copy(
                id = "legacy-reminder",
                generatedContentFingerprint = "legacy-fingerprint",
                snoozedUntilEpochMillis = 42_000L,
            )
            database.tradeRecordDao().upsert(legacyTrade)
            reminders.saveReminder(legacyReminder)

            val sourcePayload = FullAppBackupPayload(
                room = FullAppRoomBackupRepository(database).exportSnapshot(exportedAtEpochMillis = 2_000L),
                reminders = reminders.exportBackupSnapshot(),
            )
            val legacyJson = FullAppBackupCodec.encode(sourcePayload)
                .replace("\"schemaVersion\":12", "\"schemaVersion\":4")
                .replace(",\"plannerTemplates\":[]", "")
                .replace(",\"generatedContentFingerprint\":\"legacy-fingerprint\"", "")
                .replace(",\"snoozedUntilEpochMillis\":42000", "")
            val encryptedLegacyBackup = BackupEncryption.encrypt(legacyJson, PASSPHRASE)

            val currentTrade = sampleTrade().copy(id = "current-only", symbol = "EURUSD")
            val currentReminder = sampleReminder().copy(id = "current-only-reminder", title = "Current")
            database.tradeRecordDao().clearAll()
            database.tradeRecordDao().upsert(currentTrade)
            reminders.restoreBackupSnapshot(ReminderBackupSnapshot(listOf(currentReminder), emptyList()))

            val restored = repository.restoreEncryptedBackup(encryptedLegacyBackup, PASSPHRASE)

            assertEquals(1, restored.restoredTableCounts["trade_records"])
            assertEquals(listOf(legacyTrade), database.tradeRecordDao().observeAll().first())
            assertEquals(
                listOf(legacyReminder.copy(generatedContentFingerprint = null, snoozedUntilEpochMillis = null)),
                reminders.observeReminders().first(),
            )
        }
    }

    @Test
    fun interruptedRecoveryRetainsJournalWhenDataStoreRollbackFailsAndRetries() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            TraderDatabase::class.java,
        ).allowMainThreadQueries().build()
        val directory = Files.createTempDirectory("full-app-restore-retry").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val delegate = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "reminders.preferences_pb") },
            )
            val failingStore = FailOnceDataStore(delegate)
            val reminders = DataStoreReminderRepository(failingStore)
            val roomBackup = FullAppRoomBackupRepository(database)
            val journalFile = File(directory, "restore-journal.json")
            val journal = FullAppRestoreJournal(journalFile)
            val previousTrade = sampleTrade().copy(id = "before-retry", symbol = "XAUUSD")
            val previousReminder = sampleReminder().copy(id = "before-retry-reminder", title = "Before")
            val previousLog = ReminderLog(previousReminder.id, 20_000L, ReminderOutcome.DONE, 2L)
            database.tradeRecordDao().upsert(previousTrade)
            reminders.saveReminder(previousReminder)
            reminders.saveLog(previousLog)
            journal.write(
                FullAppBackupPayload(
                    room = roomBackup.exportSnapshot(),
                    reminders = reminders.exportBackupSnapshot(),
                ),
            )

            val partialTrade = sampleTrade().copy(id = "partial-retry", symbol = "EURUSD")
            val partialReminder = sampleReminder().copy(id = "partial-retry-reminder", title = "Partial")
            val partialLog = ReminderLog(partialReminder.id, 20_001L, ReminderOutcome.SKIPPED, 3L)
            database.tradeRecordDao().clearAll()
            database.tradeRecordDao().upsert(partialTrade)
            reminders.restoreBackupSnapshot(ReminderBackupSnapshot(listOf(partialReminder), listOf(partialLog)))

            val repository = FullAppBackupRepository(roomBackup, reminders, journal)
            failingStore.failNextUpdate = true
            assertTrue(runCatching { repository.recoverInterruptedRestore() }.isFailure)
            assertTrue(journal.read() != null)
            assertEquals(listOf(previousTrade), database.tradeRecordDao().observeAll().first())
            assertEquals(listOf(partialReminder), reminders.observeReminders().first())
            assertEquals(listOf(partialLog), reminders.observeLogs().first())

            assertTrue(repository.recoverInterruptedRestore())
            assertEquals(listOf(previousTrade), database.tradeRecordDao().observeAll().first())
            assertEquals(listOf(previousReminder), reminders.observeReminders().first())
            assertEquals(listOf(previousLog), reminders.observeLogs().first())
            assertNull(journal.read())
        } finally {
            scope.cancel()
            database.close()
            directory.deleteRecursively()
        }
    }

    private suspend fun repositoryRoomSnapshot(database: TraderDatabase) =
        FullAppRoomBackupRepository(database).exportSnapshot(2_000L)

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
            val repository = FullAppBackupRepository(
                FullAppRoomBackupRepository(database),
                reminderRepository,
            )
            block(database, reminderRepository, failingStore, repository)
        } finally {
            scope.cancel()
            database.close()
            directory.deleteRecursively()
        }
    }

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

    private fun sampleAccountProfile() = TradingAccountProfileEntity(
        id = "account-profile-1",
        name = "Main account",
        currencyCode = "USD",
        balance = 10_000.0,
        equity = 10_500.0,
        riskBasis = "EQUITY",
        riskPercent = 1.0,
        provenance = "USER_ENTERED",
        confirmedAtEpochMillis = 2L,
        archivedAtEpochMillis = null,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 2L,
    )

    private fun sampleInstrumentProfile() = TradingInstrumentProfileEntity(
        id = "instrument-profile-1",
        symbol = "XAUUSD",
        contractSize = 100.0,
        tickSize = 0.01,
        tickValuePerLot = 1.0,
        tickValueCurrencyCode = "USD",
        minimumVolume = 0.01,
        maximumVolume = 100.0,
        volumeStep = 0.01,
        provenance = "USER_ENTERED",
        confirmedAtEpochMillis = 2L,
        archivedAtEpochMillis = null,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 2L,
    )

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
