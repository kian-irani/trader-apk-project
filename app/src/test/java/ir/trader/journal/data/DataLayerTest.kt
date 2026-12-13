package ir.trader.journal.data

import android.database.sqlite.SQLiteConstraintException
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.backup.WellnessBackupRepository
import ir.trader.journal.data.backup.WellnessBackupSnapshot
import ir.trader.journal.data.backup.WellnessBackupCodec
import ir.trader.journal.data.local.*
import ir.trader.journal.data.settings.AppSettingsRepository
import ir.trader.journal.data.repository.*
import ir.trader.journal.domain.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DataLayerTest {
    private lateinit var database: TraderDatabase

    @Before fun setUp() {
        database = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), TraderDatabase::class.java)
            .allowMainThreadQueries().build()
    }
    @After fun tearDown() { database.close() }

    @Test fun plannerStatusIsObservedAndCascadesOnDelete() = runBlocking {
        database.plannerTaskDao().upsertTask(PlannerTaskEntity("t1", "تمرین", null, "fitness", null, 480, 40, 3, 127, true, 1, 1))
        database.plannerTaskDao().upsertStatus(DailyTaskStatusEntity("t1", 20000, "PLANNED", null, 2))
        assertEquals(1, database.plannerTaskDao().observeAll().first().size)
        assertEquals(1, database.plannerTaskDao().observeStatuses(20000).first().size)
        database.plannerTaskDao().deleteTask("t1")
        assertTrue(database.plannerTaskDao().observeStatuses(20000).first().isEmpty())
    }

    @Test fun orphanTaskStatusIsRejected() = runBlocking {
        try {
            database.plannerTaskDao().upsertStatus(DailyTaskStatusEntity("missing", 20000, "DONE", null, 2))
            fail("Expected foreign key constraint")
        } catch (_: SQLiteConstraintException) {
            // Expected: SQLite rejects orphan status rows.
        }
    }

    @Test fun habitLogsCascadeOnDelete() = runBlocking {
        database.habitDao().upsertHabit(HabitEntity("h1", "آب", null, "glass", 8.0, 127, false, 1))
        database.habitDao().upsertLog(HabitLogEntity("h1", 20000, 3.0, null, 2))
        assertEquals(1, database.habitDao().observeLogs("h1").first().size)
        database.habitDao().deleteHabit("h1")
        assertTrue(database.habitDao().observeLogs("h1").first().isEmpty())
    }

    @Test fun habitLogsCanBeObservedForAnInclusiveDateRange() = runBlocking {
        val repository = RoomHabitRepository(database.habitDao())
        repository.saveHabit(Habit(id = "range-habit", title = "آب"))
        repository.saveLog(HabitLog("range-habit", 10L, 1.0))
        repository.saveLog(HabitLog("range-habit", 20L, 2.0))
        repository.saveLog(HabitLog("range-habit", 30L, 3.0))

        val selected = repository.observeLogsBetween(15L, 25L).first()
        assertEquals(1, selected.size)
        assertEquals(20L, selected.single().dateEpochDay)
        assertTrue(runCatching {
            repository.observeLogsBetween(25L, 15L).first()
        }.isFailure)
    }

    @Test fun sleepAndTradeRecordsPersist() = runBlocking {
        database.sleepRecordDao().upsert(SleepRecordEntity("s1", 100000, 900000, 4, "rested", 1, 2))
        database.tradeRecordDao().upsert(TradeRecordEntity("tr1", "XAUUSD", "BUY", 2000.0, 1990.0, 2020.0, null, 0.1, 100000, null, null, null, 1, 2, "Monta Primary", "USD"))
        assertEquals(1, database.sleepRecordDao().observeAll().first().size)
        val persistedTrade = database.tradeRecordDao().observeAll().first().single()
        assertEquals("XAUUSD", persistedTrade.symbol)
        assertEquals("Monta Primary", persistedTrade.accountAlias)
        assertEquals("USD", persistedTrade.profitCurrencyCode)
    }


    @Test
    fun tradeSetupsAndOptionalPlaybookFieldsPersistThroughTypedRepositories() = runBlocking {
        val setupRepository = RoomTradeSetupRepository(database.tradeSetupDao())
        val tradeRepository = RoomTradeRepository(database.tradeRecordDao())
        val setup = TradeSetup(
            id = "setup-breakout",
            name = "Breakout",
            description = "Retest before entry",
            rules = listOf(
                TradeSetupRule("rule-session", "Trade in session"),
                TradeSetupRule("rule-retest", "Wait for retest"),
            ),
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 2L,
        )
        setupRepository.saveSetup(setup)
        val trade = TradeRecord(
            id = "trade-playbook",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_990.0,
            takeProfit = 2_020.0,
            openedAtEpochMillis = 10L,
            setupId = setup.id,
            setupRuleTitles = setup.rules.associate { it.id to it.title },
            setupChecklist = mapOf("rule-session" to true, "rule-retest" to false),
            emotionBefore = 4,
            emotionAfter = 2,
            mistakeTags = listOf(TradeMistakeTag.FOMO.name),
            planAdherence = false,
        )
        tradeRepository.saveTrade(trade)

        assertEquals(setup, setupRepository.observeSetups().first().single())
        assertEquals(trade, tradeRepository.observeTrades().first().single())

        setupRepository.archiveSetup(setup.id)
        assertTrue(setupRepository.observeSetups(includeArchived = false).first().isEmpty())
        assertTrue(setupRepository.observeSetups(includeArchived = true).first().single().isArchived)
        assertEquals(trade, tradeRepository.observeTrades().first().single())
    }

    @Test fun healthConnectImportIsIdempotentAndDoesNotOverwriteEditedRecords() = runBlocking {
        val repository = RoomSleepRepository(database.sleepRecordDao())
        val original = SleepRecord(
            id = "health-connect-source-1",
            bedtimeEpochMillis = 100_000L,
            wakeTimeEpochMillis = 900_000L,
            quality = 5,
            note = "user-edited note",
            createdAtEpochMillis = 10L,
            updatedAtEpochMillis = 20L,
        )
        repository.saveRecord(original)

        val repeatedImport = SleepRecord(
            id = original.id,
            bedtimeEpochMillis = 110_000L,
            wakeTimeEpochMillis = 910_000L,
            quality = null,
            note = "com.example.health",
            createdAtEpochMillis = 30L,
            sourceRecordId = "source-1",
            sourceProviderPackageName = "com.example.health",
            sourceStartZoneOffsetSeconds = 12_600,
            sourceEndZoneOffsetSeconds = 12_600,
            updatedAtEpochMillis = 30L,
        )

        assertFalse(repository.importRecordIfAbsent(repeatedImport))
        assertEquals(original, repository.observeRecords().first().single())

        val firstImport = repeatedImport.copy(id = "health-connect-source-2", sourceRecordId = "source-2")
        assertTrue(repository.importRecordIfAbsent(firstImport))
        assertEquals(2, repository.observeRecords().first().size)
        assertEquals(firstImport, repository.observeRecords().first().first { it.id == firstImport.id })
    }

    @Test fun reminderDataStorePersistsDefinitionsAndOutcomes() = runBlocking {
        val directory = Files.createTempDirectory("trader-reminders-test").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "reminders.preferences_pb") },
            )
            val repository = DataStoreReminderRepository(store)
            val reminder = Reminder(
                id = "water-reminder",
                title = "آب خوردن",
                hour = 9,
                minute = 30,
                daysMask = 127,
                createdAtEpochMillis = 1L,
                updatedAtEpochMillis = 1L,
            )
            repository.saveReminder(reminder)
            assertEquals(reminder, repository.observeReminders().first().single())

            val log = ReminderLog("water-reminder", 20_000L, ReminderOutcome.DONE, updatedAtEpochMillis = 2L)
            repository.saveLog(log)
            assertEquals(log, repository.observeLogs().first().single())

            repository.deleteReminder(reminder.id)
            assertTrue(repository.observeReminders().first().isEmpty())
            assertTrue(repository.observeLogs().first().isEmpty())
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }

    @Test fun reminderBackupSnapshotRoundTripsAndRejectsOrphanLogsBeforeMutation() = runBlocking {
        val directory = Files.createTempDirectory("trader-reminders-backup-test").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "reminders.preferences_pb") },
            )
            val repository = DataStoreReminderRepository(store)
            val reminder = Reminder(
                id = "water-backup",
                title = "آب خوردن",
                hour = 8,
                minute = 30,
                daysMask = 127,
                createdAtEpochMillis = 10L,
                updatedAtEpochMillis = 10L,
            )
            val log = ReminderLog("water-backup", 20_000L, ReminderOutcome.DONE, updatedAtEpochMillis = 11L)
            repository.saveReminder(reminder)
            repository.saveLog(log)
            val snapshot = repository.exportBackupSnapshot()
            assertEquals(listOf(reminder), snapshot.reminders)
            assertEquals(listOf(log), snapshot.logs)

            repository.deleteReminder(reminder.id)
            repository.restoreBackupSnapshot(snapshot)
            assertEquals(listOf(reminder), repository.observeReminders().first())
            assertEquals(listOf(log), repository.observeLogs().first())

            val invalid = snapshot.copy(
                logs = listOf(ReminderLog("missing-reminder", 20_001L, ReminderOutcome.SKIPPED, updatedAtEpochMillis = 12L)),
            )
            assertTrue(runCatching { repository.restoreBackupSnapshot(invalid) }.isFailure)
            assertEquals(listOf(reminder), repository.observeReminders().first())
            assertEquals(listOf(log), repository.observeLogs().first())
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }

    @Test fun wellnessBackupRoundTripsAndRejectsInvalidRestoreBeforeMutation() = runBlocking {
        val workoutDao = database.workoutDao()
        val hydrationDao = database.hydrationDao()
        val nutritionDao = database.nutritionDao()
        val focusDao = database.focusSessionDao()
        workoutDao.upsertPlan(WorkoutPlanEntity("plan-1", "قدرتی", null, 127, true, 1L))
        workoutDao.upsertSession(WorkoutSessionEntity("session-1", "plan-1", "تمرین", 100_000L, 160_000L, null, 1L))
        workoutDao.upsertSet(ExerciseSetEntity("set-1", "session-1", "اسکوات", 1, 8, 40.0, null, null, null))
        hydrationDao.upsert(HydrationEntryEntity("water-1", 100_000L, 250, "water", null))
        nutritionDao.upsert(NutritionEntryEntity("meal-1", 110_000L, "lunch", "rice", 400.0, 10.0, 70.0, 5.0, null))
        focusDao.upsert(FocusSessionEntity("focus-1", "مطالعه", null, 120_000L, 1_920_000L, 1, null))

        val backup = WellnessBackupRepository(database)
        val json = backup.exportJson(exportedAtEpochMillis = 2_000_000L)
        hydrationDao.upsert(HydrationEntryEntity("not-in-backup", 130_000L, 100, "water", null))
        backup.restoreJson(json)

        assertEquals(1, workoutDao.observePlans(true).first().size)
        assertEquals(1, workoutDao.observeSessions(0L, Long.MAX_VALUE).first().size)
        assertEquals(1, workoutDao.observeSets("session-1").first().size)
        assertEquals(1, hydrationDao.observeEntries(0L, Long.MAX_VALUE).first().size)
        assertEquals(1, nutritionDao.observeEntries(0L, Long.MAX_VALUE).first().size)
        assertEquals(1, focusDao.observeSessions(0L, Long.MAX_VALUE).first().size)

        try {
            backup.restoreJson("{\"schemaVersion\":99}")
            fail("Unsupported backup versions must be rejected before database mutation")
        } catch (_: IllegalArgumentException) {
            // Expected: unsupported version is rejected before the transaction.
        }
        assertEquals(1, workoutDao.observePlans(true).first().size)

        val invalidRelations = WellnessBackupSnapshot(
            exportedAtEpochMillis = 3_000_000L,
            workoutPlans = emptyList(),
            workoutSessions = emptyList(),
            exerciseSets = listOf(ExerciseSet("orphan-set", "missing-session", "اسکوات", 1, repetitions = 5)),
            hydrationEntries = emptyList(),
            nutritionEntries = emptyList(),
            focusSessions = emptyList(),
        )
        try {
            WellnessBackupCodec.encode(invalidRelations)
            fail("Orphan exercise sets must be rejected before restore")
        } catch (_: IllegalArgumentException) {
            // Expected: the backup is validated before any database mutation.
        }
        assertEquals(1, workoutDao.observePlans(true).first().size)
        assertEquals(1, hydrationDao.observeEntries(0L, Long.MAX_VALUE).first().size)
    }


    @Test fun calendarEventsPersistByOverlappingDateRangeAndDelete() = runBlocking {
        val repository = RoomCalendarEventRepository(database.calendarEventDao())
        val event = CalendarEvent(
            id = "event-1", title = "قرار", startsAtEpochMillis = 100_000L,
            endsAtEpochMillis = 200_000L, reminderMinutesBefore = 15,
            createdAtEpochMillis = 1L, updatedAtEpochMillis = 1L,
        )
        repository.save(event)
        assertEquals(event, repository.observeBetween(150_000L, 250_000L).first().single())
        assertTrue(repository.observeBetween(250_001L, 300_000L).first().isEmpty())
        repository.delete(event.id)
        assertTrue(repository.observeBetween(0L, 300_000L).first().isEmpty())
    }

    @Test fun financeUsesIntegerMinorUnitsAndPersistsKindAndCurrency() = runBlocking {
        val repository = RoomFinanceRepository(database.financeTransactionDao())
        val transaction = FinanceTransaction(
            id = "finance-1", kind = FinanceKind.EXPENSE, amountMinor = 12345L,
            currencyCode = "IRR", category = "household", occurredAtEpochMillis = 100_000L,
            createdAtEpochMillis = 1L, updatedAtEpochMillis = 1L,
        )
        repository.save(transaction)
        assertEquals(transaction, repository.observeBetween(0L, 200_000L).first().single())
        repository.delete(transaction.id)
        assertTrue(repository.observeBetween(0L, 200_000L).first().isEmpty())
    }

    @Test fun personalFinanceDomainRejectsInvalidMoneyAndCurrency() {
        try {
            FinanceTransaction(kind = FinanceKind.INCOME, amountMinor = 0L, currencyCode = "IRR",
                category = "salary", occurredAtEpochMillis = 1L, createdAtEpochMillis = 1L)
            fail("Zero-value transactions must be rejected")
        } catch (_: IllegalArgumentException) { }
        try {
            FinanceTransaction(kind = FinanceKind.INCOME, amountMinor = 100L, currencyCode = "irr",
                category = "salary", occurredAtEpochMillis = 1L, createdAtEpochMillis = 1L)
            fail("Currency codes must be normalized uppercase ISO-style codes")
        } catch (_: IllegalArgumentException) { }
    }

    @Test fun tradeAccountAliasAndCurrencyMustBeExplicitlyValid() {
        assertTrue(runCatching {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2_000.0,
                openedAtEpochMillis = 1L, accountAlias = "   ")
        }.isFailure)
        assertTrue(runCatching {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2_000.0,
                openedAtEpochMillis = 1L, profitCurrencyCode = "ZZZ")
        }.isFailure)
        assertTrue(runCatching {
            TradeRecord(symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2_000.0,
                openedAtEpochMillis = 1L, accountAlias = "Monta Primary", profitCurrencyCode = "USD")
        }.isSuccess)
    }

    @Test fun preferencesUpdatePersistsSettings() = runBlocking {
        val directory = Files.createTempDirectory("trader-settings-test").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val file = File(directory, "settings.preferences_pb")
            val store = PreferenceDataStoreFactory.create(scope = scope, produceFile = { file })
            val repository = AppSettingsRepository(store)
            repository.update { it.copy(hasCompletedOnboarding = true, primarySymbol = "US30", brokerUtcOffsetHours = 3, autoJournalEnabled = true, unitsSystem = "imperial") }
            val saved = repository.settings.first()
            assertTrue(saved.hasCompletedOnboarding)
            assertEquals("US30", saved.primarySymbol)
            assertEquals(3, saved.brokerUtcOffsetHours)
            assertTrue(saved.autoJournalEnabled)
            assertEquals("imperial", saved.unitsSystem)
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }

    @Test fun workoutRepositoryDeletesSetsAndCascadesSessionSets() = runBlocking {
        val repository = RoomWorkoutRepository(database.workoutDao())
        val session = WorkoutSession(
            id = "workout-delete-session", title = "تمرین", startedAtEpochMillis = 100L, createdAtEpochMillis = 100L,
        )
        val set = ExerciseSet(
            id = "workout-delete-set", sessionId = session.id, exerciseName = "اسکوات", setNumber = 1, repetitions = 8,
        )
        repository.saveSession(session)
        repository.saveSet(set)
        assertEquals(set, repository.observeSets(session.id).first().single())

        repository.deleteSet(set.id)
        assertTrue(repository.observeSets(session.id).first().isEmpty())

        repository.saveSet(set)
        repository.deleteSession(session.id)
        assertTrue(repository.observeAllSets().first().isEmpty())
        assertTrue(repository.observeSessions(Long.MIN_VALUE, Long.MAX_VALUE).first().isEmpty())
    }

    @Test fun focusRepositoryDeletesSessionFromHistory() = runBlocking {
        val repository = RoomFocusRepository(database.focusSessionDao())
        val session = FocusSession(
            id = "focus-delete-session", subject = "مطالعه", startedAtEpochMillis = 100L, endedAtEpochMillis = 200L,
        )
        repository.saveSession(session)
        assertEquals(session, repository.observeSessions(Long.MIN_VALUE, Long.MAX_VALUE).first().single())
        repository.deleteSession(session.id)
        assertTrue(repository.observeSessions(Long.MIN_VALUE, Long.MAX_VALUE).first().isEmpty())
    }

    @Test fun repositoriesRoundTripDomainModels() = runBlocking {
        val planner = RoomPlannerRepository(database.plannerTaskDao())
        val task = PlannerTask(
            id = "planner-domain", title = "برنامه روزانه", category = "routine",
            scheduledDateEpochDay = 20_000L, startMinuteOfDay = 420, durationMinutes = 30,
            priority = 4, repeatDaysMask = 127, createdAtEpochMillis = 1L, updatedAtEpochMillis = 1L,
        )
        planner.saveTask(task)
        planner.saveStatus(DailyTaskStatus(task.id, 20_000L, DailyTaskState.DONE, updatedAtEpochMillis = 2L))
        assertEquals(task, planner.observeTasks().first().single())
        assertEquals(DailyTaskState.DONE, planner.observeStatuses(20_000L).first().single().state)

        val sleep = SleepRecord(
            id = "sleep-domain", bedtimeEpochMillis = 1_000_000L, wakeTimeEpochMillis = 9_000_000L,
            quality = 4, createdAtEpochMillis = 1L, updatedAtEpochMillis = 1L,
        )
        val sleepRepository = RoomSleepRepository(database.sleepRecordDao())
        sleepRepository.saveRecord(sleep)
        assertEquals(sleep, sleepRepository.observeRecords().first().single())

        val habit = Habit(id = "habit-domain", title = "آب", createdAtEpochMillis = 1L)
        val habitRepository = RoomHabitRepository(database.habitDao())
        habitRepository.saveHabit(habit)
        val log = HabitLog(habit.id, 20_000L, 2.0, updatedAtEpochMillis = 2L)
        habitRepository.saveLog(log)
        assertEquals(habit, habitRepository.observeHabits().first().single())
        assertEquals(log, habitRepository.observeLogs(habit.id).first().single())
        assertEquals(log, habitRepository.observeLogsForDate(20_000L).first().single())

        val trade = TradeRecord(
            id = "trade-domain", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 2_000.0, stopLoss = 1_990.0, takeProfit = 2_020.0,
            openedAtEpochMillis = 1_000_000L, createdAtEpochMillis = 1L, updatedAtEpochMillis = 1L,
            accountAlias = "Monta Primary", profitCurrencyCode = "USD",
        )
        val tradeRepository = RoomTradeRepository(database.tradeRecordDao())
        tradeRepository.saveTrade(trade)
        assertEquals(trade, tradeRepository.observeTrades().first().single())
    }

    @Test
    fun tradeRepositoryPersistsManualOpenMarkAndInitialRiskSnapshot() = runBlocking {
        val repository = RoomTradeRepository(database.tradeRecordDao())
        val trade = TradeRecord(
            id = "manual-mark-trade",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_990.0,
            openedAtEpochMillis = 1_000L,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 2L,
            manualCurrentPrice = 2_005.0,
            manualCurrentPriceUpdatedAtEpochMillis = 3L,
        )

        repository.saveTrade(trade)

        assertEquals(trade, repository.observeTrades().first().single())
        val metrics = ir.trader.journal.domain.trading.TradeRiskCalculator.calculate(
            repository.observeTrades().first().single(),
        )
        assertEquals(0.5, metrics.floatingR!!, 0.000001)
    }

    @Test
    fun closedTradeEditCommitsUpdatedRowAndAppendOnlyHistoryAtomically() = runBlocking {
        val repository = RoomTradeRepository(database.tradeRecordDao())
        val original = TradeRecord(
            id = "closed-edit-trade",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_990.0,
            takeProfit = 2_020.0,
            exitPrice = 2_010.0,
            openedAtEpochMillis = 1_000L,
            closedAtEpochMillis = 2_000L,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 2L,
        )
        repository.saveTrade(original)

        val updated = repository.editClosedTrade(
            tradeId = original.id,
            proposed = original.copy(entryPrice = 2_001.0, stopLoss = 1_998.0, exitPrice = 2_012.0),
            expectedUpdatedAtEpochMillis = original.updatedAtEpochMillis,
            editedAtEpochMillis = 3L,
        )

        assertEquals(2_000.0, updated.initialEntryPrice, 0.000001)
        assertEquals(1_990.0, updated.initialStopLoss!!, 0.000001)
        assertEquals(1.2, ir.trader.journal.domain.trading.TradeRiskCalculator.calculate(updated).realizedR!!, 0.000001)
        assertEquals(updated, repository.observeTrades().first().single())
        val history = repository.getTradeEditHistory(original.id)
        assertEquals(1, history.size)
        assertEquals(1L, history.single().revision)
        assertEquals(original, history.single().before)
        assertEquals(updated, history.single().after)

        assertTrue(runCatching {
            repository.editClosedTrade(
                tradeId = original.id,
                proposed = updated.copy(exitPrice = 2_013.0),
                expectedUpdatedAtEpochMillis = original.updatedAtEpochMillis,
                editedAtEpochMillis = 4L,
            )
        }.isFailure)
        assertEquals(1, repository.getTradeEditHistory(original.id).size)
    }

    @Test
    fun deletingTradeCascadesItsEditHistory() = runBlocking {
        val repository = RoomTradeRepository(database.tradeRecordDao())
        val original = TradeRecord(
            id = "closed-delete-history",
            symbol = "EURUSD",
            direction = TradeDirection.SELL,
            entryPrice = 1.1,
            stopLoss = 1.11,
            exitPrice = 1.09,
            openedAtEpochMillis = 1_000L,
            closedAtEpochMillis = 2_000L,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 2L,
        )
        repository.saveTrade(original)
        repository.editClosedTrade(original.id, original.copy(exitPrice = 1.08), 2L, 3L)
        assertEquals(1, repository.getTradeEditHistory(original.id).size)

        repository.deleteTrade(original.id)

        assertTrue(repository.getTradeEditHistory(original.id).isEmpty())
    }
}
