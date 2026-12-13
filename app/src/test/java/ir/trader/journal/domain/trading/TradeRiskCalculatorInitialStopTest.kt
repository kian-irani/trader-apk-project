package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Assert.assertEquals
import org.junit.Test

class TradeRiskCalculatorInitialStopTest {
    @Test fun legacyRowsWithoutInitialStopKeepOldBehaviour() {
        val t = TradeRecord(symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2000.0,
            stopLoss = 1990.0, exitPrice = 2010.0, openedAtEpochMillis = 1)
        assertEquals(1.0, TradeRiskCalculator.calculate(t).realizedR!!, 1e-9)
    }

    @Test fun initialStopWinsOverMovedStop() {
        val t = TradeRecord(symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2000.0,
            stopLoss = 1999.0, initialStopLoss = 1990.0, exitPrice = 2010.0, openedAtEpochMillis = 1)
        val m = TradeRiskCalculator.calculate(t)
        assertEquals(10.0, m.stopDistance!!, 1e-9)
        assertEquals(1.0, m.realizedR!!, 1e-9)
    }

    @Test fun initialStopAloneIsEnoughWhenCurrentStopWasRemoved() {
        val t = TradeRecord(symbol = "XAUUSD", direction = TradeDirection.SELL, entryPrice = 2000.0,
            stopLoss = null, initialStopLoss = 2010.0, exitPrice = 1990.0, openedAtEpochMillis = 1)
        assertEquals(1.0, TradeRiskCalculator.calculate(t).realizedR!!, 1e-9)
    }

    @Test(expected = IllegalArgumentException::class)
    fun initialStopOnWrongSideIsRejected() {
        TradeRecord(symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2000.0, initialStopLoss = 2010.0, openedAtEpochMillis = 1)
    }
}
