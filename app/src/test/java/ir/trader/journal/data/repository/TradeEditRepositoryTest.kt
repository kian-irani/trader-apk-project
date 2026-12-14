package ir.trader.journal.data.repository

import androidx.room.Room
import ir.trader.journal.data.backup.FullAppRoomBackupRepository
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TradingAccountProfileEntity
import ir.trader.journal.data.local.TradingInstrumentProfileEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.FieldPatch
import ir.trader.journal.domain.trading.ManualMarkError
import ir.trader.journal.domain.trading.ManualMarkResult
import ir.trader.journal.domain.trading.TradeEdit
import ir.trader.journal.domain.trading.TradeEditError
import ir.trader.journal.domain.trading.TradeEditField
import ir.trader.journal.domain.trading.TradeEditHistoryRules
import ir.trader.journal.domain.trading.TradeEditResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradeEditRepositoryTest {
    @Test
    fun closedTradeEditPersistsRevisionAndAppendOnlyHistory() = runBlocking {
        val database = newDatabase()
        try {
            database.tradeRecordDao().upsert(closedTrade())
            val repository = RoomTradeRepository(database)

            val result = repository.editTrade(
                tradeId = "trade-edit",
                edit = TradeEdit(notes = FieldPatch.Set("corrected notes"), reason = "fix a typo"),
                nowMillis = 3_000L,
            )

            val applied = result as TradeEditResult.Applied
            assertEquals("corrected notes", applied.trade.notes)
            assertEquals(1, applied.record.revision)
            assertEquals("fix a typo", applied.record.reason)
            assertEquals(TradeEditField.NOTES, applied.record.changes.single().field)
            assertEquals(listOf(1), repository.observeEditHistory("trade-edit").first().map { it.revision })
            val persisted = database.tradeRecordDao().getById("trade-edit")!!
            assertEquals("XAUUSD", persisted.symbol)
            assertEquals("BUY", persisted.direction)
            assertEquals("Primary", persisted.accountAlias)
            assertEquals("123456", persisted.mt5AccountTicket)
            assertEquals(1_990.0, persisted.initialStopLoss!!, 0.0)
            assertEquals("corrected notes", persisted.notes)
        } finally {
            database.close()
        }
    }

    @Test
    fun noChangeRejectedAndMissingTradeDoNotWrite() = runBlocking {
        val database = newDatabase()
        try {
            val original = closedTrade()
            database.tradeRecordDao().upsert(original)
            val repository = RoomTradeRepository(database)

            assertEquals(
                TradeEditResult.NoChange,
                repository.editTrade(
                    "trade-edit",
                    TradeEdit(notes = FieldPatch.Set(original.notes)),
                    nowMillis = 3_000L,
                ),
            )
            val rejected = repository.editTrade(
                "trade-edit",
                TradeEdit(closedAtEpochMillis = FieldPatch.Set(null)),
                nowMillis = 3_001L,
            ) as TradeEditResult.Rejected
            assertTrue(TradeEditError.CannotReopen in rejected.errors)
            val missing = repository.editTrade("missing", TradeEdit(notes = FieldPatch.Set("x")), 3_002L)
                as TradeEditResult.Rejected
            assertTrue(TradeEditError.NotFound in missing.errors)

            assertEquals(original, database.tradeRecordDao().getById("trade-edit"))
            assertTrue(database.tradeEditHistoryDao().getForTrade("trade-edit").isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun rejectedInvalidHistoryTimestampAndCorruptedHistoryFailClosedWithoutWrites() = runBlocking {
        val database = newDatabase()
        try {
            val original = closedTrade()
            database.tradeRecordDao().upsert(original)
            val repository = RoomTradeRepository(database)
            val invalidTimestamp = repository.editTrade(
                "trade-edit",
                TradeEdit(notes = FieldPatch.Set("new")),
                nowMillis = 0L,
            ) as TradeEditResult.Rejected
            assertTrue(invalidTimestamp.errors.any { it is TradeEditError.InvalidRecord })

            database.openHelper.writableDatabase.execSQL(
                """INSERT INTO trade_edit_history (id, tradeId, revision, editedAtEpochMillis, reason, changesJson)
                    VALUES ('bad-history', 'trade-edit', 2, 3000, NULL, '{broken')""".trimIndent(),
            )
            val corrupted = repository.editTrade(
                "trade-edit",
                TradeEdit(notes = FieldPatch.Set("new")),
                nowMillis = 4_000L,
            ) as TradeEditResult.Rejected
            assertTrue(corrupted.errors.any { it is TradeEditError.InvalidRecord })
            assertEquals(original, database.tradeRecordDao().getById("trade-edit"))
        } finally {
            database.close()
        }
    }

    @Test
    fun manualMarkOnlyAcceptsValidOpenRiskAndClearsWithoutChangingInitialStop() = runBlocking {
        val database = newDatabase()
        try {
            val open = openTrade()
            database.tradeRecordDao().upsert(open)
            val repository = RoomTradeRepository(database)

            val marked = repository.setManualMark("trade-edit", 2_005.0, 3_000L) as ManualMarkResult.Applied
            assertEquals(2_005.0, marked.trade.manualMarkPrice!!, 0.0)
            assertEquals(3_000L, marked.trade.manualMarkAtEpochMillis)
            assertEquals(2_005.0, database.tradeRecordDao().getById("trade-edit")!!.manualMarkPrice!!, 0.0)
            assertEquals(1_990.0, database.tradeRecordDao().getById("trade-edit")!!.initialStopLoss!!, 0.0)

            val beforeInvalid = database.tradeRecordDao().getById("trade-edit")
            val invalid = repository.setManualMark("trade-edit", 0.0, 3_100L) as ManualMarkResult.Rejected
            assertEquals(ManualMarkError.INVALID_PRICE, invalid.error)
            assertEquals(beforeInvalid, database.tradeRecordDao().getById("trade-edit"))
            val cleared = repository.setManualMark("trade-edit", null, 3_200L) as ManualMarkResult.Applied
            assertNull(cleared.trade.manualMarkPrice)
            assertNull(cleared.trade.manualMarkAtEpochMillis)
            val persisted = database.tradeRecordDao().getById("trade-edit")!!
            assertNull(persisted.manualMarkPrice)
            assertNull(persisted.manualMarkAtEpochMillis)
            assertEquals(1_990.0, persisted.initialStopLoss!!, 0.0)

            database.tradeRecordDao().upsert(closedTrade().copy(id = "closed"))
            val closedMark = repository.setManualMark("closed", 2_005.0, 3_300L) as ManualMarkResult.Rejected
            assertEquals(ManualMarkError.TRADE_CLOSED, closedMark.error)
            database.tradeRecordDao().upsert(open.copy(id = "no-risk", stopLoss = null, initialStopLoss = null))
            val noRisk = repository.setManualMark("no-risk", 2_005.0, 3_400L) as ManualMarkResult.Rejected
            assertEquals(ManualMarkError.NO_VALID_RISK, noRisk.error)
            assertNull(database.tradeRecordDao().getById("no-risk")!!.manualMarkPrice)
            val missing = repository.setManualMark("missing", 2_005.0, 3_500L) as ManualMarkResult.Rejected
            assertEquals(ManualMarkError.TRADE_NOT_FOUND, missing.error)
        } finally {
            database.close()
        }
    }

    @Test
    fun concurrentEditsSerializeAndProduceAContinuousRevisionChain() = runBlocking {
        val database = newDatabase()
        try {
            database.tradeRecordDao().upsert(closedTrade())
            val repository = RoomTradeRepository(database)

            val first = async(Dispatchers.IO) {
                repository.editTrade("trade-edit", TradeEdit(notes = FieldPatch.Set("first")), 3_000L)
            }
            val second = async(Dispatchers.IO) {
                repository.editTrade("trade-edit", TradeEdit(takeProfit = FieldPatch.Set(2_030.0)), 3_001L)
            }
            val results = listOf(first.await(), second.await())
            assertTrue(results.all { it is TradeEditResult.Applied })
            val history = repository.observeEditHistory("trade-edit").first()
            assertEquals(listOf(1, 2), history.map { it.revision })
            assertTrue(TradeEditHistoryRules.isValidChain(history))
            val persisted = database.tradeRecordDao().getById("trade-edit")!!
            assertEquals("first", persisted.notes)
            assertEquals(2_030.0, persisted.takeProfit!!, 0.0)
        } finally {
            database.close()
        }
    }

    @Test
    fun failedHistoryInsertRollsBackTheTradeUpdate() = runBlocking {
        val database = newDatabase()
        try {
            val original = closedTrade()
            database.tradeRecordDao().upsert(original)
            database.openHelper.writableDatabase.execSQL(
                """
                CREATE TRIGGER reject_trade_edit_history
                BEFORE INSERT ON trade_edit_history
                BEGIN
                    SELECT RAISE(ABORT, 'blocked by rollback test');
                END
                """.trimIndent(),
            )
            val repository = RoomTradeRepository(database)

            val failure = runCatching {
                repository.editTrade(
                    "trade-edit",
                    TradeEdit(notes = FieldPatch.Set("must roll back")),
                    nowMillis = 3_000L,
                )
            }
            assertTrue(failure.isFailure)
            assertEquals(original, database.tradeRecordDao().getById("trade-edit"))
            assertTrue(database.tradeEditHistoryDao().getForTrade("trade-edit").isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun deletingTradeCascadesItsEditHistory() = runBlocking {
        val database = newDatabase()
        try {
            database.tradeRecordDao().upsert(closedTrade())
            val repository = RoomTradeRepository(database)
            val result = repository.editTrade(
                "trade-edit",
                TradeEdit(notes = FieldPatch.Set("retained until delete")),
                nowMillis = 3_000L,
            )
            assertTrue(result is TradeEditResult.Applied)
            assertEquals(1, database.tradeEditHistoryDao().getForTrade("trade-edit").size)

            repository.deleteTrade("trade-edit")

            assertNull(database.tradeRecordDao().getById("trade-edit"))
            assertTrue(database.tradeEditHistoryDao().getForTrade("trade-edit").isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun backupRestorePreservesRepositoryGeneratedEditHistory() = runBlocking {
        val database = newDatabase()
        try {
            database.tradeRecordDao().upsert(closedTrade())
            val tradeRepository = RoomTradeRepository(database)
            val result = tradeRepository.editTrade(
                "trade-edit",
                TradeEdit(notes = FieldPatch.Set("backup this revision"), reason = "backup regression"),
                nowMillis = 3_000L,
            )
            assertTrue(result is TradeEditResult.Applied)

            val backup = FullAppRoomBackupRepository(database)
            val snapshot = backup.exportSnapshot(exportedAtEpochMillis = 4_000L)
            assertEquals(1, snapshot.tradeEditHistory.size)

            database.tradeRecordDao().delete("trade-edit")
            backup.restoreSnapshot(snapshot)

            assertEquals("backup this revision", database.tradeRecordDao().getById("trade-edit")!!.notes)
            val restored = tradeRepository.observeEditHistory("trade-edit").first()
            assertEquals(1, restored.size)
            assertEquals(1, restored.single().revision)
            assertEquals("backup regression", restored.single().reason)
        } finally {
            database.close()
        }
    }

    @Test
    fun tradeEntityMappingRetainsInitialStopAndManualMarkFields() = runBlocking {
        val database = newDatabase()
        try {
            database.tradingAccountProfileDao().upsert(
                TradingAccountProfileEntity(
                    id = "account-profile-1",
                    name = "Primary account",
                    currencyCode = "USD",
                    balance = 9_500.0,
                    equity = 10_000.0,
                    riskBasis = "EQUITY",
                    riskPercent = 1.0,
                    provenance = "USER_ENTERED",
                    confirmedAtEpochMillis = 500L,
                    archivedAtEpochMillis = null,
                    createdAtEpochMillis = 100L,
                    updatedAtEpochMillis = 500L,
                ),
            )
            database.tradingInstrumentProfileDao().upsert(
                TradingInstrumentProfileEntity(
                    id = "instrument-profile-1",
                    symbol = "XAUUSD",
                    contractSize = 100.0,
                    tickSize = 0.1,
                    tickValuePerLot = 1.0,
                    tickValueCurrencyCode = "USD",
                    minimumVolume = 0.01,
                    maximumVolume = 100.0,
                    volumeStep = 0.01,
                    provenance = "USER_ENTERED",
                    confirmedAtEpochMillis = 500L,
                    archivedAtEpochMillis = null,
                    createdAtEpochMillis = 100L,
                    updatedAtEpochMillis = 500L,
                ),
            )
            val trade = openTrade().copy(
                accountProfileId = "account-profile-1",
                instrumentProfileId = "instrument-profile-1",
            ).toDomainTrade()
            val repository = RoomTradeRepository(database)

            repository.saveTrade(trade)

            assertEquals(trade, repository.observeTrades().first().single())
        } finally {
            database.close()
        }
    }

    private fun closedTrade() = TradeRecordEntity(
        id = "trade-edit",
        symbol = "XAUUSD",
        direction = "BUY",
        entryPrice = 2_000.0,
        stopLoss = 1_985.0,
        takeProfit = 2_025.0,
        exitPrice = 2_010.0,
        volume = 0.1,
        openedAtEpochMillis = 1_000L,
        closedAtEpochMillis = 2_000L,
        profitLoss = 10.0,
        notes = "before",
        createdAtEpochMillis = 1_000L,
        updatedAtEpochMillis = 2_000L,
        accountAlias = "Primary",
        profitCurrencyCode = "USD",
        mt5AccountTicket = "123456",
        initialStopLoss = 1_990.0,
    )

    private fun openTrade() = closedTrade().copy(
        exitPrice = null,
        closedAtEpochMillis = null,
        profitLoss = null,
        manualMarkPrice = null,
        manualMarkAtEpochMillis = null,
    )

    private fun TradeRecordEntity.toDomainTrade() = TradeRecord(
        id = id,
        symbol = symbol,
        direction = TradeDirection.valueOf(direction),
        entryPrice = entryPrice,
        stopLoss = stopLoss,
        takeProfit = takeProfit,
        openedAtEpochMillis = openedAtEpochMillis,
        createdAtEpochMillis = createdAtEpochMillis,
        initialStopLoss = initialStopLoss,
        manualMarkPrice = 2_005.0,
        manualMarkAtEpochMillis = 3_000L,
        updatedAtEpochMillis = updatedAtEpochMillis,
        accountAlias = accountAlias,
        profitCurrencyCode = profitCurrencyCode,
        mt5AccountTicket = mt5AccountTicket,
        accountProfileId = accountProfileId,
        instrumentProfileId = instrumentProfileId,
    )

    private fun newDatabase() = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(),
        TraderDatabase::class.java,
    ).allowMainThreadQueries().build()
}
