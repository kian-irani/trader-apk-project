package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TradeEditPolicyTest {
    @Test
    fun closedTradeEditPreservesInitialEntryDirectionAndStopLossSnapshot() {
        val original = TradeRecord(
            id = "closed-1",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_990.0,
            takeProfit = 2_020.0,
            exitPrice = 2_010.0,
            openedAtEpochMillis = 1_000L,
            closedAtEpochMillis = 2_000L,
            createdAtEpochMillis = 900L,
            updatedAtEpochMillis = 2_100L,
        )
        val proposed = original.copy(
            entryPrice = 2_001.0,
            stopLoss = 1_998.0,
            exitPrice = 2_011.0,
            initialEntryPrice = 1.0,
            initialDirection = TradeDirection.SELL,
            initialStopLoss = 3.0,
        )

        val (updated, history) = TradeEditPolicy.applyClosedTradeEdit(
            current = original,
            proposed = proposed,
            revision = 1L,
            editedAtEpochMillis = 3_000L,
        )

        assertEquals(2_000.0, updated.initialEntryPrice, 0.000001)
        assertEquals(TradeDirection.BUY, updated.initialDirection)
        assertEquals(1_990.0, updated.initialStopLoss!!, 0.000001)
        assertEquals(2_001.0, updated.entryPrice, 0.000001)
        assertEquals(1_998.0, updated.stopLoss!!, 0.000001)
        assertEquals(original, history.before)
        assertEquals(updated, history.after)
        assertEquals(1L, history.revision)
    }

    @Test(expected = IllegalArgumentException::class)
    fun openTradeCannotUseClosedTradeAuditEditPolicy() {
        val open = TradeRecord(
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = 1_000L,
        )
        TradeEditPolicy.applyClosedTradeEdit(open, open, 1L, 2_000L)
    }

    @Test(expected = IllegalArgumentException::class)
    fun proposedTradeCannotReopenClosedTrade() {
        val closed = TradeRecord(
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            exitPrice = 2_010.0,
            openedAtEpochMillis = 1_000L,
            closedAtEpochMillis = 2_000L,
        )
        TradeEditPolicy.applyClosedTradeEdit(closed, closed.copy(exitPrice = null, closedAtEpochMillis = null), 1L, 3_000L)
    }

    @Test
    fun manualMarkIsClearedOnClosedTradeEdit() {
        val closed = TradeRecord(
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            exitPrice = 2_010.0,
            openedAtEpochMillis = 1_000L,
            closedAtEpochMillis = 2_000L,
        )
        val (updated, _) = TradeEditPolicy.applyClosedTradeEdit(
            current = closed,
            proposed = closed,
            revision = 1L,
            editedAtEpochMillis = 3_000L,
        )
        assertNull(updated.manualCurrentPrice)
        assertNull(updated.manualCurrentPriceUpdatedAtEpochMillis)
    }
}
