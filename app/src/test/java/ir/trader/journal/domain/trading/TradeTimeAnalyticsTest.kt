package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId

class TradeTimeAnalyticsTest {
    private val zone = ZoneId.of("Asia/Tehran")

    @Test fun heatmapHasStableSaturdayFirstSevenByTwentyFourGrid() {
        val cells = TradeTimeAnalytics.heatmap(emptyList(), zone)
        assertEquals(168, cells.size)
        assertEquals(DayOfWeek.SATURDAY, cells.first().dayOfWeek)
        assertEquals(0, cells.first().hour)
        assertEquals(DayOfWeek.FRIDAY, cells.last().dayOfWeek)
        assertEquals(23, cells.last().hour)
        assertTrue(cells.all { it.isEmpty && it.netProfitLoss == null })
    }

    @Test fun heatmapUsesCloseTimestampAndSelectedZoneHour() {
        val close = Instant.parse("2026-01-03T08:30:00Z") // Saturday, 12:00 Tehran
        val trade = trade("close-zone", close.toEpochMilli(), 25.0)
        val cell = TradeTimeAnalytics.heatmap(listOf(trade), zone)
            .single { it.dayOfWeek == DayOfWeek.SATURDAY && it.hour == 12 }
        assertEquals(1, cell.tradeCount)
        assertEquals(1, cell.scoredCount)
        assertEquals(25.0, cell.netProfitLoss!!, 0.000001)
        assertEquals("USD", cell.profitCurrencyCode)
        assertTrue(cell.shouldWarnSmallSample)
    }

    @Test fun openingTimestampDoesNotReplaceMissingCloseTimestampForOpenTrade() {
        val opened = Instant.parse("2026-01-03T08:30:00Z").toEpochMilli()
        val open = TradeRecord(id = "open", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 2_000.0, openedAtEpochMillis = opened)
        assertTrue(TradeTimeAnalytics.heatmap(listOf(open), zone).all { it.isEmpty })
        assertEquals(0, TradeTimeAnalytics.sessions(listOf(open)).sumOf { it.tradeCount })
    }

    @Test fun mixedCurrenciesRemainUnaggregatedAndScoredSampleStillVisible() {
        val timestamp = Instant.parse("2026-01-03T08:30:00Z").toEpochMilli()
        val usd = trade("usd", timestamp, 10.0, "USD")
        val eur = trade("eur", timestamp, 20.0, "EUR")
        val cell = TradeTimeAnalytics.heatmap(listOf(usd, eur), zone)
            .single { it.dayOfWeek == DayOfWeek.SATURDAY && it.hour == 12 }
        assertEquals(2, cell.tradeCount)
        assertEquals(2, cell.scoredCount)
        assertNull(cell.netProfitLoss)
        assertNull(cell.profitCurrencyCode)
    }

    @Test fun missingPnlDoesNotEraseAComparableRecordedCurrencyTotal() {
        val timestamp = Instant.parse("2026-01-03T08:30:00Z").toEpochMilli()
        val result = TradeTimeAnalytics.heatmap(listOf(
            trade("scored", timestamp, -4.0),
            trade("unscored", timestamp, null),
        ), zone).single { it.dayOfWeek == DayOfWeek.SATURDAY && it.hour == 12 }
        assertEquals(2, result.tradeCount)
        assertEquals(1, result.scoredCount)
        assertEquals(-4.0, result.netProfitLoss!!, 0.000001)
        assertEquals("USD", result.profitCurrencyCode)
    }

    @Test fun approximateSessionsUseTheirOwnLocalWeekdayAndWindow() {
        val londonMorning = trade("london", Instant.parse("2026-01-05T09:00:00Z").toEpochMilli(), 8.0)
        val afterLondonClose = trade("closed", Instant.parse("2026-01-05T19:00:00Z").toEpochMilli(), 9.0)
        val rows = TradeTimeAnalytics.sessions(listOf(londonMorning, afterLondonClose))
        val london = rows.single { it.sessionId == "london" }
        assertEquals(1, london.tradeCount)
        assertEquals(1, london.scoredCount)
        assertEquals(8.0, london.netProfitLoss!!, 0.000001)
        assertEquals(3, rows.size)
        assertEquals(0, rows.single { it.sessionId == "tokyo" }.tradeCount)
    }

    @Test fun sampleWarningBeginsAtOneAndEndsAtThresholdMinusOne() {
        val first = TradeTimeAnalytics.heatmap(listOf(trade("one", 1_767_430_800_000L, 1.0)), zone)
            .first { !it.isEmpty }
        assertTrue(first.shouldWarnSmallSample)
        val threshold = (1..MINIMUM_SAMPLE_SIZE_FOR_REPORTS).map { index ->
            trade("trade-$index", 1_767_430_800_000L + index, 1.0)
        }
        val full = TradeTimeAnalytics.heatmap(threshold, zone).first { !it.isEmpty }
        assertEquals(MINIMUM_SAMPLE_SIZE_FOR_REPORTS, full.scoredCount)
        assertFalse(full.shouldWarnSmallSample)
    }

    private fun trade(id: String, closedAt: Long, pnl: Double?, currency: String? = "USD") = TradeRecord(
        id = id, symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2_000.0,
        exitPrice = 2_001.0, openedAtEpochMillis = closedAt - 60_000,
        closedAtEpochMillis = closedAt, profitLoss = pnl, accountAlias = "A", profitCurrencyCode = currency,
    )
}
