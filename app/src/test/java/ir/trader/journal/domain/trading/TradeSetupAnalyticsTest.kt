package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.model.TradeSetupRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeSetupAnalyticsTest {
    @Test
    fun summarizesOnlyClosedTradesWithValidInitialStopAndExit() {
        val setup = TradeSetup(
            id = "setup-breakout",
            name = "Breakout",
            rules = listOf(TradeSetupRule("r1", "Retest"), TradeSetupRule("r2", "Session")),
            createdAtEpochMillis = 1L,
        )
        val winner = TradeRecord(
            id = "winner",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_990.0,
            exitPrice = 2_020.0,
            openedAtEpochMillis = 10L,
            closedAtEpochMillis = 20L,
            setupId = setup.id,
        )
        val loser = TradeRecord(
            id = "loser",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_990.0,
            exitPrice = 1_990.0,
            openedAtEpochMillis = 30L,
            closedAtEpochMillis = 40L,
            setupId = setup.id,
        )
        val unscored = TradeRecord(
            id = "unscored",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            exitPrice = 2_010.0,
            openedAtEpochMillis = 50L,
            closedAtEpochMillis = 60L,
            setupId = setup.id,
        )
        val closedWithoutExit = TradeRecord(
            id = "closed-without-exit-price",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_990.0,
            openedAtEpochMillis = 65L,
            closedAtEpochMillis = 66L,
            setupId = setup.id,
        )
        val open = TradeRecord(
            id = "open",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_990.0,
            openedAtEpochMillis = 70L,
            setupId = setup.id,
        )

        val summary = TradeSetupAnalytics.summarize(
            listOf(winner, loser, unscored, closedWithoutExit, open),
            listOf(setup),
        ).single()

        assertEquals(4, summary.closedTradeCount)
        assertEquals(2, summary.scoredTradeCount)
        assertEquals(0, summary.incompleteChecklistTradeCount)
        assertEquals(1, summary.wins)
        assertEquals(50.0, summary.winRatePercent!!, 0.000001)
        assertEquals(0.5, summary.averageRealizedR!!, 0.000001)
    }

    @Test
    fun countsIncompleteSoftChecklistsWithoutBlockingOrInventingTradeResults() {
        val setup = TradeSetup(
            id = "setup-soft",
            name = "Soft checklist",
            rules = listOf(TradeSetupRule("r1", "Session"), TradeSetupRule("r2", "Retest")),
            createdAtEpochMillis = 1L,
        )
        val trade = TradeRecord(
            id = "incomplete-checklist",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = 10L,
            setupId = setup.id,
            setupRuleTitles = mapOf("r1" to "Session", "r2" to "Retest"),
            setupChecklist = mapOf("r1" to true, "r2" to false),
        )

        val summary = TradeSetupAnalytics.summarize(listOf(trade), listOf(setup)).single()

        assertEquals(1, summary.incompleteChecklistTradeCount)
        assertEquals(0, summary.closedTradeCount)
        assertNull(summary.winRatePercent)
        assertNull(summary.averageRealizedR)
    }

    @Test
    fun doesNotInventWinRateOrAverageRWhenNoTradeHasAValidInitialStop() {
        val setup = TradeSetup(id = "setup-empty", name = "Empty", createdAtEpochMillis = 1L)
        val invalidR = TradeRecord(
            id = "without-stop",
            symbol = "EURUSD",
            direction = TradeDirection.SELL,
            entryPrice = 1.1,
            exitPrice = 1.09,
            openedAtEpochMillis = 10L,
            closedAtEpochMillis = 20L,
            setupId = setup.id,
        )
        val summary = TradeSetupAnalytics.summarize(listOf(invalidR), listOf(setup)).single()
        assertEquals(1, summary.closedTradeCount)
        assertEquals(0, summary.scoredTradeCount)
        assertEquals(0, summary.wins)
        assertNull(summary.winRatePercent)
        assertNull(summary.averageRealizedR)
    }
}
