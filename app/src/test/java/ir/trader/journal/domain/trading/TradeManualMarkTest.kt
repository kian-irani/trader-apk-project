package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeManualMarkTest {
    private fun open(direction: TradeDirection = TradeDirection.BUY, stop: Double? = 1990.0, initial: Double? = null) = TradeRecord(
        id = "o", symbol = "XAUUSD", direction = direction, entryPrice = 2000.0,
        stopLoss = if (direction == TradeDirection.BUY) stop else stop?.let { 4000.0 - it },
        initialStopLoss = initial, openedAtEpochMillis = 1_000, createdAtEpochMillis = 1_000, updatedAtEpochMillis = 1_000,
    )

    @Test fun floatingRBuyAndSell() {
        val buy = (TradeManualMark.set(open(), 2005.0, 5_000) as ManualMarkResult.Applied).trade
        assertEquals(0.5, TradeRiskCalculator.calculate(buy).floatingR!!, 1e-9)
        assertNull(TradeRiskCalculator.calculate(buy).realizedR)
        val sell = (TradeManualMark.set(open(TradeDirection.SELL), 1995.0, 5_000) as ManualMarkResult.Applied).trade
        assertEquals(0.5, TradeRiskCalculator.calculate(sell).floatingR!!, 1e-9)
        val losing = (TradeManualMark.set(open(), 1995.0, 5_000) as ManualMarkResult.Applied).trade
        assertEquals(-0.5, TradeRiskCalculator.calculate(losing).floatingR!!, 1e-9)
    }

    @Test fun floatingRUsesInitialStopNotCurrent() {
        val t = open(stop = 1999.0, initial = 1990.0)
        val m = (TradeManualMark.set(t, 2010.0, 5_000) as ManualMarkResult.Applied).trade
        assertEquals(1.0, TradeRiskCalculator.calculate(m).floatingR!!, 1e-9)
    }

    @Test fun noMarkMeansNoFloatingR() {
        assertNull(TradeRiskCalculator.calculate(open()).floatingR)
    }

    @Test fun rejectsClosedInvalidPriceAndMissingRisk() {
        val closed = open().copy(closedAtEpochMillis = 2_000, exitPrice = 2001.0)
        assertEquals(ManualMarkError.TRADE_CLOSED, (TradeManualMark.set(closed, 2005.0, 5_000) as ManualMarkResult.Rejected).error)
        for (p in listOf(0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY))
            assertEquals(ManualMarkError.INVALID_PRICE, (TradeManualMark.set(open(), p, 5_000) as ManualMarkResult.Rejected).error)
        assertEquals(ManualMarkError.NO_VALID_RISK, (TradeManualMark.set(open(stop = null), 2005.0, 5_000) as ManualMarkResult.Rejected).error)
    }

    @Test fun markIsIgnoredOnceTradeIsClosed() {
        val m = (TradeManualMark.set(open(), 2005.0, 5_000) as ManualMarkResult.Applied).trade
        val closed = m.copy(closedAtEpochMillis = 6_000, exitPrice = 2008.0)
        val metrics = TradeRiskCalculator.calculate(closed)
        assertNull(metrics.floatingR)
        assertEquals(0.8, metrics.realizedR!!, 1e-9)
    }

    @Test fun clearAndStaleness() {
        val m = (TradeManualMark.set(open(), 2005.0, 5_000) as ManualMarkResult.Applied).trade
        assertNull(TradeManualMark.clear(m).manualMarkPrice)
        assertNull(TradeManualMark.clear(m).manualMarkAtEpochMillis)
        assertTrue(TradeManualMark.isStale(m, 5_000 + 61, 60))
        assertFalse(TradeManualMark.isStale(m, 5_000 + 60, 60))
        assertFalse(TradeManualMark.isStale(open(), 99_999, 1))
    }

    @Test(expected = IllegalArgumentException::class)
    fun markPriceAndTimeMustComeTogether() {
        open().copy(manualMarkPrice = 2001.0)
    }
}
