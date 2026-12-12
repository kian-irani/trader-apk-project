package ir.trader.journal.data.backup

import androidx.room.Room
import ir.trader.journal.data.local.CalendarEventEntity
import ir.trader.journal.data.local.DailyTaskStatusEntity
import ir.trader.journal.data.local.ExerciseSetEntity
import ir.trader.journal.data.local.FinanceTransactionEntity
import ir.trader.journal.data.local.FocusSessionEntity
import ir.trader.journal.data.local.HabitEntity
import ir.trader.journal.data.local.HabitLogEntity
import ir.trader.journal.data.local.HydrationEntryEntity
import ir.trader.journal.data.local.Mt5NotificationInboxEntity
import ir.trader.journal.data.local.NutritionEntryEntity
import ir.trader.journal.data.local.PlannerTaskEntity
import ir.trader.journal.data.local.PlannerTemplateEntity
import ir.trader.journal.data.local.SleepRecordEntity
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TradeSetupEntity
import ir.trader.journal.data.local.TradingAccountMetadataEntity
import ir.trader.journal.data.local.InstrumentMetadataEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.local.WorkoutPlanEntity
import ir.trader.journal.data.local.WorkoutSessionEntity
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
class FullAppRoomBackupRepositoryTest {
    @Test
    fun exportsAndAtomicallyRestoresAllNineteenRoomTables() = runBlocking {
        val database = newDatabase()
        try {
            seedAllTables(database)
            val repository = FullAppRoomBackupRepository(database)
            val snapshot = repository.exportSnapshot(exportedAtEpochMillis = 2_000L)

            assertEquals(1, snapshot.plannerTasks.size)
            assertEquals(1, snapshot.dailyTaskStatuses.size)
            assertEquals(1, snapshot.sleepRecords.size)
            assertEquals(1, snapshot.habits.size)
            assertEquals(1, snapshot.habitLogs.size)
            assertEquals(1, snapshot.tradeRecords.size)
            assertEquals(1, snapshot.workoutPlans.size)
            assertEquals(1, snapshot.workoutSessions.size)
            assertEquals(1, snapshot.exerciseSets.size)
            assertEquals(1, snapshot.hydrationEntries.size)
            assertEquals(1, snapshot.nutritionEntries.size)
            assertEquals(1, snapshot.focusSessions.size)
            assertEquals(1, snapshot.calendarEvents.size)
            assertEquals(1, snapshot.financeTransactions.size)
            assertEquals(2, snapshot.mt5InboxEvents.size)
            assertEquals(1, snapshot.plannerTemplates.size)
            assertEquals(1, snapshot.tradeSetups.size)
            assertEquals(1, snapshot.tradingAccounts.size)
            assertEquals(1, snapshot.instrumentMetadata.size)

            database.plannerTaskDao().upsertTask(
                PlannerTaskEntity("extra-task", "Extra", null, "general", null, null, null, 1, 0, true, 3L, 3L),
            )
            repository.restoreSnapshot(snapshot)

            assertEquals(listOf("task-1"), database.plannerTaskDao().observeAll().first().map { it.id })
            assertEquals(1, database.plannerTaskDao().observeAllStatuses().first().size)
            assertEquals(1, database.sleepRecordDao().observeAll().first().size)
            assertEquals(1, database.habitDao().observeHabits(true).first().size)
            assertEquals(1, database.habitDao().observeAllLogs().first().size)
            assertEquals(1, database.tradeRecordDao().observeAll().first().size)
            val restoredTrade = database.tradeRecordDao().observeAll().first().single()
            assertEquals("Monta Primary", restoredTrade.accountAlias)
            assertEquals("USD", restoredTrade.profitCurrencyCode)
            assertEquals("123456", restoredTrade.mt5AccountTicket)
            assertEquals("setup-1", restoredTrade.setupId)
            assertEquals(mapOf("rule-1" to "Retest"), restoredTrade.setupRuleTitlesJson?.let { org.json.JSONObject(it).let { json -> mapOf("rule-1" to json.getString("rule-1")) } })
            assertEquals(true, restoredTrade.planAdherence)
            val restoredSetup = database.tradeSetupDao().observeAll().first().single()
            assertEquals("Breakout", restoredSetup.name)
            assertEquals("[]", restoredSetup.rulesJson)
            val restoredAccount = database.tradingAccountMetadataDao().observeAll().first().single()
            assertEquals("Monta Primary", restoredAccount.accountAlias)
            assertEquals("USD", restoredAccount.currencyCode)
            assertEquals(10_000.0, restoredAccount.balance!!, 0.000001)
            assertEquals("BALANCE", restoredAccount.sizingCapitalBasis)
            assertEquals("Synthetic account fixture", restoredAccount.sourceLabel)
            val restoredInstrument = database.instrumentMetadataDao().observeAll().first().single()
            assertEquals("XAUUSD", restoredInstrument.symbol)
            assertEquals(100.0, restoredInstrument.contractSize!!, 0.000001)
            assertEquals(0.5, restoredInstrument.tickSize!!, 0.000001)
            assertEquals("USD", restoredInstrument.tickValueCurrencyCode)
            assertEquals(0.01, restoredInstrument.lotStep!!, 0.000001)
            assertEquals(1, database.workoutDao().observePlans(true).first().size)
            assertEquals(1, database.workoutDao().observeSessions(Long.MIN_VALUE, Long.MAX_VALUE).first().size)
            assertEquals(1, database.workoutDao().observeAllSets().first().size)
            assertEquals(1, database.hydrationDao().observeEntries(Long.MIN_VALUE, Long.MAX_VALUE).first().size)
            assertEquals(1, database.nutritionDao().observeEntries(Long.MIN_VALUE, Long.MAX_VALUE).first().size)
            assertEquals(1, database.focusSessionDao().observeSessions(Long.MIN_VALUE, Long.MAX_VALUE).first().size)
            assertEquals(1, database.calendarEventDao().observeAll().first().size)
            assertEquals(1, database.financeTransactionDao().observeAll().first().size)
            assertEquals(2, database.mt5NotificationInboxDao().observeRecent(500).first().size)
            assertEquals(1, database.mt5NotificationInboxDao().observeRecent(500).first().count { it.price == null })
            val restoredGenerated = database.plannerTaskDao().observeAll().first().single()
            assertEquals("template-1", restoredGenerated.generatedFromTemplateId)
            assertEquals(3, restoredGenerated.generatedFromTemplateVersion)
            assertEquals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", restoredGenerated.generatedFingerprint)
            val restoredTemplate = database.plannerTemplateDao().observeAll().first().single()
            assertEquals("Trading", restoredTemplate.name)
            assertEquals(3, restoredTemplate.version)
        } finally {
            database.close()
        }
    }

    @Test
    fun invalidForeignKeySnapshotIsRejectedBeforeAnyTableIsChanged() = runBlocking {
        val database = newDatabase()
        try {
            seedAllTables(database)
            val repository = FullAppRoomBackupRepository(database)
            val valid = repository.exportSnapshot(exportedAtEpochMillis = 2_000L)
            val invalid = valid.copy(
                habitLogs = listOf(HabitLogEntity("missing-habit", 20_000L, 1.0, null, 3L)),
            )

            assertTrue(runCatching { repository.restoreSnapshot(invalid) }.isFailure)
            assertEquals(listOf("task-1"), database.plannerTaskDao().observeAll().first().map { it.id })
            assertEquals(listOf("habit-1"), database.habitDao().observeHabits(true).first().map { it.id })
            assertEquals(1, database.habitDao().observeAllLogs().first().size)
        } finally {
            database.close()
        }
    }


    @Test
    fun invalidTradingMetadataIsRejectedBeforeAnyTableIsChanged() = runBlocking {
        val database = newDatabase()
        try {
            seedAllTables(database)
            val repository = FullAppRoomBackupRepository(database)
            val valid = repository.exportSnapshot(exportedAtEpochMillis = 2_000L)
            val invalidAccount = valid.copy(
                tradingAccounts = valid.tradingAccounts.map { it.copy(balance = Double.NaN) },
            )
            val invalidInstrument = valid.copy(
                instrumentMetadata = valid.instrumentMetadata.map {
                    it.copy(minimumLot = 10.0, maximumLot = 1.0)
                },
            )

            assertTrue(runCatching { repository.restoreSnapshot(invalidAccount) }.isFailure)
            assertTrue(runCatching { repository.restoreSnapshot(invalidInstrument) }.isFailure)
            assertEquals(listOf("trade-1"), database.tradeRecordDao().observeAll().first().map { it.id })
            assertEquals(listOf("Monta Primary"), database.tradingAccountMetadataDao().observeAll().first().map { it.accountAlias })
            assertEquals(listOf("XAUUSD"), database.instrumentMetadataDao().observeAll().first().map { it.symbol })
        } finally {
            database.close()
        }
    }


    @Test
    fun databaseTransactionRollsBackAllTablesWhenAnInsertFailsAfterClearing() = runBlocking {
        val database = newDatabase()
        try {
            seedAllTables(database)
            val repository = FullAppRoomBackupRepository(database)
            val valid = repository.exportSnapshot(exportedAtEpochMillis = 2_000L)
            database.openHelper.writableDatabase.execSQL(
                """
                CREATE TRIGGER fail_trade_restore
                BEFORE INSERT ON trade_records
                WHEN NEW.id = 'restore-fail'
                BEGIN
                    SELECT RAISE(ABORT, 'injected restore failure');
                END
                """.trimIndent(),
            )
            val failedSnapshot = valid.copy(
                tradeRecords = listOf(valid.tradeRecords.single().copy(id = "restore-fail")),
            )

            assertTrue(runCatching { repository.restoreSnapshot(failedSnapshot) }.isFailure)
            assertEquals(listOf("task-1"), database.plannerTaskDao().observeAll().first().map { it.id })
            assertEquals(listOf("habit-1"), database.habitDao().observeHabits(true).first().map { it.id })
            assertEquals(listOf("trade-1"), database.tradeRecordDao().observeAll().first().map { it.id })
            assertEquals(2, database.mt5NotificationInboxDao().observeRecent(500).first().size)
        } finally {
            database.close()
        }
    }

    private suspend fun seedAllTables(database: TraderDatabase) {
        database.plannerTaskDao().upsertTask(
            PlannerTaskEntity(
                "task-1", "Planner", null, "general", 20_000L, 480, 30, 2, 127, true, 1L, 1L,
                "template-1", 3, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
            ),
        )
        database.plannerTemplateDao().upsert(
            PlannerTemplateEntity("template-1", "Trading", "Daily plan", 3, "[]", 1L, 2L),
        )
        database.plannerTaskDao().upsertStatus(DailyTaskStatusEntity("task-1", 20_000L, "DONE", null, 2L))
        database.sleepRecordDao().upsert(SleepRecordEntity("sleep-1", 100_000L, 900_000L, 4, null, 1L, 2L))
        database.habitDao().upsertHabit(HabitEntity("habit-1", "Water", null, "ml", 2_000.0, 127, false, 1L))
        database.habitDao().upsertLog(HabitLogEntity("habit-1", 20_000L, 500.0, null, 2L))
        database.tradeSetupDao().upsert(TradeSetupEntity("setup-1", "Breakout", null, "[]", false, 1L, 2L))
        database.tradingAccountMetadataDao().upsert(
            TradingAccountMetadataEntity(
                id = "account-meta-1",
                accountAlias = "Monta Primary",
                normalizedAccountAlias = "monta primary",
                currencyCode = "USD",
                balance = 10_000.0,
                equity = 9_500.0,
                sizingCapitalBasis = "BALANCE",
                riskPercent = 1.0,
                sourceLabel = "Synthetic account fixture",
                confirmedAtEpochMillis = 1_500L,
                updatedAtEpochMillis = 1_600L,
            ),
        )
        database.instrumentMetadataDao().upsert(
            InstrumentMetadataEntity(
                symbol = "XAUUSD",
                contractSize = 100.0,
                tickSize = 0.5,
                tickValuePerLot = 0.5,
                tickValueCurrencyCode = "USD",
                lotStep = 0.01,
                minimumLot = 0.01,
                maximumLot = 100.0,
                sourceLabel = "Synthetic instrument fixture",
                confirmedAtEpochMillis = 1_500L,
                updatedAtEpochMillis = 1_600L,
            ),
        )
        database.tradeRecordDao().upsert(
            TradeRecordEntity(
                "trade-1", "XAUUSD", "BUY", 2_000.0, 1_990.0, 2_020.0, null, 0.1,
                100_000L, null, null, null, 1L, 2L, "Monta Primary", "USD", "123456",
                setupId = "setup-1",
                setupRuleTitlesJson = "{\"rule-1\":\"Retest\"}",
                setupChecklistJson = "{\"rule-1\":true}",
                emotionBefore = 2,
                emotionAfter = 4,
                mistakeTagsJson = "[\"FOMO\"]",
                planAdherence = true,
            ),
        )
        database.workoutDao().upsertPlan(WorkoutPlanEntity("plan-1", "Strength", null, 127, true, 1L))
        database.workoutDao().upsertSession(WorkoutSessionEntity("session-1", "plan-1", "Workout", 100_000L, 200_000L, null, 1L))
        database.workoutDao().upsertSet(ExerciseSetEntity("set-1", "session-1", "Squat", 1, 8, 40.0, null, null, null))
        database.hydrationDao().upsert(HydrationEntryEntity("water-1", 100_000L, 250, "water", null))
        database.nutritionDao().upsert(NutritionEntryEntity("meal-1", 110_000L, "lunch", "rice", 400.0, 10.0, 70.0, 5.0, null))
        database.focusSessionDao().upsert(FocusSessionEntity("focus-1", "Study", null, 120_000L, 180_000L, 0, null))
        database.calendarEventDao().upsert(CalendarEventEntity("event-1", "Appointment", null, 100_000L, 200_000L, null, 15, 1L, 2L))
        database.financeTransactionDao().upsert(FinanceTransactionEntity("finance-1", "EXPENSE", 1000L, "IRR", "food", 100_000L, null, 1L, 2L))
        database.mt5NotificationInboxDao().insertIfNew(
            Mt5NotificationInboxEntity(
                id = "inbox-1",
                deduplicationKey = "digest-1",
                accountTicket = "123456",
                eventKind = "DEAL",
                referenceTicket = "987",
                side = "BUY",
                volume = 0.1,
                symbol = "XAUUSD",
                price = 2_000.0,
                stopLoss = 1_990.0,
                takeProfit = 2_020.0,
                profit = 1.0,
                profitCurrency = "USD",
                postedAtEpochMillis = 100_000L,
                capturedAtEpochMillis = 101_000L,
                reviewState = "PENDING",
            ),
        )
        database.mt5NotificationInboxDao().insertIfNew(
            Mt5NotificationInboxEntity(
                id = "inbox-market",
                deduplicationKey = "digest-market",
                accountTicket = "123456",
                eventKind = "ORDER",
                referenceTicket = "988",
                side = "BUY",
                volume = 0.02,
                symbol = "BTCUSD",
                price = null,
                stopLoss = 43_877.70,
                takeProfit = 41_452.12,
                profit = null,
                profitCurrency = null,
                postedAtEpochMillis = 102_000L,
                capturedAtEpochMillis = 103_000L,
                reviewState = "PENDING",
            ),
        )
    }

    private fun newDatabase() = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(),
        TraderDatabase::class.java,
    ).allowMainThreadQueries().build()
}
