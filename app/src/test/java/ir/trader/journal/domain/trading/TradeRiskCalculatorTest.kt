package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TradeRiskCalculatorTest {
    @Test fun buyCalculatesRiskRewardAndRealizedR() {
        val trade = TradeRecord(symbol="XAUUSD", direction=TradeDirection.BUY, entryPrice=2000.0,
            stopLoss=1990.0, takeProfit=2020.0, exitPrice=2010.0, openedAtEpochMillis=1)
        val metrics = TradeRiskCalculator.calculate(trade)
        assertEquals(10.0, metrics.stopDistance!!, 0.000001)
        assertEquals(20.0, metrics.rewardDistance!!, 0.000001)
        assertEquals(2.0, metrics.rewardToRisk!!, 0.000001)
        assertEquals(1.0, metrics.realizedR!!, 0.000001)
    }

    @Test fun sellCalculatesSignedRealizedR() {
        val trade = TradeRecord(symbol="XAUUSD", direction=TradeDirection.SELL, entryPrice=2000.0,
            stopLoss=2010.0, takeProfit=1980.0, exitPrice=1995.0, openedAtEpochMillis=1)
        assertEquals(0.5, TradeRiskCalculator.calculate(trade).realizedR!!, 0.000001)
    }

    @Test fun missingStopLossDoesNotInventRisk() {
        val trade = TradeRecord(symbol="XAUUSD", direction=TradeDirection.BUY, entryPrice=2000.0, openedAtEpochMillis=1)
        val metrics = TradeRiskCalculator.calculate(trade)
        assertNull(metrics.stopDistance)
        assertNull(metrics.rewardToRisk)
        assertNull(metrics.realizedR)
    }

    @Test fun directionallyInvalidStopAndTargetAreNotCounted() {
        val buy = TradeRecord(symbol="XAUUSD", direction=TradeDirection.BUY, entryPrice=2000.0,
            stopLoss=2010.0, takeProfit=1990.0, exitPrice=2015.0, openedAtEpochMillis=1)
        val buyMetrics = TradeRiskCalculator.calculate(buy)
        assertNull(buyMetrics.stopDistance)
        assertNull(buyMetrics.rewardDistance)
        assertNull(buyMetrics.rewardToRisk)
        assertNull(buyMetrics.realizedR)

        val sell = TradeRecord(symbol="XAUUSD", direction=TradeDirection.SELL, entryPrice=2000.0,
            stopLoss=1990.0, takeProfit=2010.0, exitPrice=1985.0, openedAtEpochMillis=1)
        val sellMetrics = TradeRiskCalculator.calculate(sell)
        assertNull(sellMetrics.stopDistance)
        assertNull(sellMetrics.rewardDistance)
        assertNull(sellMetrics.rewardToRisk)
        assertNull(sellMetrics.realizedR)
    }

    @Test fun invalidExitDoesNotProduceRealizedR() {
        val trade = TradeRecord(symbol="XAUUSD", direction=TradeDirection.BUY, entryPrice=2000.0,
            stopLoss=1990.0, exitPrice=Double.NaN, openedAtEpochMillis=1)
        assertNull(TradeRiskCalculator.calculate(trade).realizedR)
    }

    @Test fun checklistRoundTripsAndLegacyNotesRemainReadable() {
        val checklist = TradeChecklist(true, false, true, true, false, true)
        val encoded = TradeNotesCodec.encode("setup A", checklist)
        val decoded = TradeNotesCodec.decode(encoded)
        assertEquals("setup A", decoded.first)
        assertEquals(checklist, decoded.second)
        assertEquals("legacy note", TradeNotesCodec.decode("legacy note").first)
    }
}
