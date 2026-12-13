package ir.trader.journal.data.repository

import androidx.room.Room
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.trading.FieldPatch
import ir.trader.journal.domain.trading.ManualMarkError
import ir.trader.journal.domain.trading.ManualMarkResult
import ir.trader.journal.domain.trading.TradeEdit
import ir.trader.journal.domain.trading.TradeEditError
import ir.trader.journal.domain.trading.TradeEditResult
import ir.trader.journal.domain.trading.TradeEditWarning
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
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
    private val database = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(),
        TraderDatabase::class.java,
    ).allowMainThreadQueries().build()
    private val repository = RoomTradeRepository(
        dao = database.tradeRecordDao(),
        database = database,
        editHistoryDao = database.tradeEditHistoryDao(),
    )

    @After fun tearDown() { database.close() }

    @Test
    fun closedTradeEditAndHistoryAreCommittedTogether() = runBlocking {
        seedClosedBuy()
        val outcome = repository.editTrade(
            "trade-1",
            TradeEdit(exitPrice = FieldPatch.Set(2_015.0), notes = FieldPatch.Set("corrected"), reason = "typo"),
            nowMillis = 3_000L,
        )
        val applied = outcome as TradeEditResult.Applied
        assertEquals(2_015.0, applied.trade.exitPrice!!, 0.0)
        assertEquals(1_990.0, applied.trade.initialStopLoss!!, 0.0)
        assertEquals("corrected", applied.trade.notes)
        assertEquals(setOf(TradeEditWarning.PROFIT_LOSS_NOT_RECALCULATED), applied.warnings)
        val stored = database.tradeRecordDao().getById("trade-1")!!
        assertEquals(2_015.0, stored.exitPrice!!, 0.0)
        val history = database.tradeEditHistoryDao().getForTrade("trade-1")
        assertEquals(1, history.size)
        assertEquals(1, history.single().revision)
        assertEquals("typo", history.single().reason)
        assertEquals(3_000L, history.single().editedAtEpochMillis)
    }

    @Test
    fun rejectedAndNoOpEditsDoNotWriteTradeOrHistory() = runBlocking {
        seedClosedBuy()
        val before = database.tradeRecordDao().getById("trade-1")
        val noOp = repository.editTrade("trade-1", TradeEdit(), nowMillis = 3_000L)
        assertEquals(TradeEditResult.NoChange, noOp)
        val rejected = repository.editTrade(
            "trade-1",
            TradeEdit(closedAtEpochMillis = FieldPatch.Set(null)),
            nowMillis = 3_000L,
        )
        assertTrue(rejected is TradeEditResult.Rejected)
        assertEquals(listOf(TradeEditError.CannotReopen), (rejected as TradeEditResult.Rejected).errors)
        assertEquals(before, database.tradeRecordDao().getById("trade-1"))
        assertTrue(database.tradeEditHistoryDao().getForTrade("trade-1").isEmpty())
    }

    @Test
    fun revisionsAreContiguousAndDeletingTradeCascadesHistory() = runBlocking {
        seedClosedBuy()
        val first = repository.editTrade(
            "trade-1",
            TradeEdit(notes = FieldPatch.Set("one")),
            nowMillis = 3_000L,
        ) as TradeEditResult.Applied
        val second = repository.editTrade(
            "trade-1",
            TradeEdit(notes = FieldPatch.Set("two")),
            nowMillis = 4_000L,
        ) as TradeEditResult.Applied
        assertEquals(1, first.record.revision)
        assertEquals(2, second.record.revision)
        assertEquals(2, repository.observeEditHistory("trade-1").first().size)
        repository.deleteTrade("trade-1")
        assertNull(database.tradeRecordDao().getById("trade-1"))
        assertTrue(database.tradeEditHistoryDao().getForTrade("trade-1").isEmpty())
    }

    @Test
    fun historyInsertFailureRollsBackEditedTrade() = runBlocking {
        seedClosedBuy()
        val conflictRepository = RoomTradeRepository(
            dao = database.tradeRecordDao(),
            database = database,
            editHistoryDao = database.tradeEditHistoryDao(),
            editHistoryIdFactory = { "fixed-history-id" },
        )
        conflictRepository.editTrade(
            "trade-1",
            TradeEdit(notes = FieldPatch.Set("first")),
            nowMillis = 3_000L,
        )
        val before = database.tradeRecordDao().getById("trade-1")
        val failure = runCatching {
            conflictRepository.editTrade(
                "trade-1",
                TradeEdit(notes = FieldPatch.Set("second")),
                nowMillis = 4_000L,
            )
        }
        assertTrue(failure.isFailure)
        assertEquals(before, database.tradeRecordDao().getById("trade-1"))
        assertEquals(1, database.tradeEditHistoryDao().getForTrade("trade-1").size)
    }

    @Test
    fun manualMarkPersistsOnlyForOpenTradeAndCanBeCleared() = runBlocking {
        seedOpenBuy()
        val marked = repository.setManualMark("open-1", 2_005.0, nowMillis = 3_000L)
        assertTrue(marked is ManualMarkResult.Applied)
        val stored = database.tradeRecordDao().getById("open-1")!!
        assertEquals(2_005.0, stored.manualMarkPrice!!, 0.0)
        assertEquals(3_000L, stored.manualMarkAtEpochMillis)
        val cleared = repository.setManualMark("open-1", null, nowMillis = 4_000L)
        assertTrue(cleared is ManualMarkResult.Applied)
        val after = database.tradeRecordDao().getById("open-1")!!
        assertNull(after.manualMarkPrice)
        assertNull(after.manualMarkAtEpochMillis)
        assertTrue(database.tradeEditHistoryDao().getForTrade("open-1").isEmpty())
    }

    @Test
    fun manualMarkRejectsClosedTradeAndDoesNotPersistInvalidPrice() = runBlocking {
        seedClosedBuy()
        assertEquals(
            ManualMarkError.TRADE_CLOSED,
            (repository.setManualMark("trade-1", 2_005.0, nowMillis = 3_000L) as ManualMarkResult.Rejected).error,
        )
        assertNull(database.tradeRecordDao().getById("trade-1")!!.manualMarkPrice)
    }

    private suspend fun seedClosedBuy() {
        database.tradeRecordDao().upsert(
            TradeRecordEntity(
                id = "trade-1",
                symbol = "XAUUSD",
                direction = TradeDirection.BUY.name,
                entryPrice = 2_000.0,
                stopLoss = 1_995.0,
                initialStopLoss = 1_990.0,
                takeProfit = 2_020.0,
                exitPrice = 2_010.0,
                volume = 0.1,
                openedAtEpochMillis = 1_000L,
                closedAtEpochMillis = 2_000L,
                profitLoss = 10.0,
                notes = "seed",
                createdAtEpochMillis = 1L,
                updatedAtEpochMillis = 2L,
            ),
        )
    }

    private suspend fun seedOpenBuy() {
        database.tradeRecordDao().upsert(
            TradeRecordEntity(
                id = "open-1",
                symbol = "XAUUSD",
                direction = TradeDirection.BUY.name,
                entryPrice = 2_000.0,
                stopLoss = 1_990.0,
                initialStopLoss = 1_990.0,
                takeProfit = 2_020.0,
                exitPrice = null,
                volume = 0.1,
                openedAtEpochMillis = 1_000L,
                closedAtEpochMillis = null,
                profitLoss = null,
                notes = null,
                createdAtEpochMillis = 1L,
                updatedAtEpochMillis = 2L,
            ),
        )
    }
}
