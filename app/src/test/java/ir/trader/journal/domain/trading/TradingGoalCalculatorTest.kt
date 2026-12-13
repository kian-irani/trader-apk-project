package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TradingGoalCalculatorTest {
    @Test
    fun weeklyWindowUsesLocaleFirstDayAndTimezoneStartOfDay() {
        val date = LocalDate.parse("2026-12-14")
        val persian = TradingGoalCalendar.window(date, TradingGoalPeriod.WEEKLY, "Asia/Tehran", "fa-IR")
        val english = TradingGoalCalendar.window(date, TradingGoalPeriod.WEEKLY, "Asia/Tehran", "en-US")

        assertEquals(LocalDate.parse("2026-12-12"), persian.startDate)
        assertEquals(LocalDate.parse("2026-12-13"), english.startDate)
        assertEquals(persian.startDate.plusWeeks(1), persian.endDateExclusive)
        assertEquals(
            persian.startDate.atStartOfDay(ZoneId.of("Asia/Tehran")).toInstant().toEpochMilli(),
            persian.startEpochMillis,
        )
    }

    @Test
    fun monthlyWindowUsesCalendarMonthHalfOpenInterval() {
        val window = TradingGoalCalendar.window(
            LocalDate.parse("2026-02-28"), TradingGoalPeriod.MONTHLY, "Asia/Tehran", "fa-IR",
        )
        assertEquals(LocalDate.parse("2026-02-01"), window.startDate)
        assertEquals(LocalDate.parse("2026-03-01"), window.endDateExclusive)
    }

    @Test
    fun missingMetricsAreUnknownButTradeCountIsKnownZero() {
        val goals = listOf(
            goal(TradingGoalMetric.REALIZED_R, 2.0),
            goal(TradingGoalMetric.PROFIT_LOSS, 100.0, "USD"),
            goal(TradingGoalMetric.DISCIPLINE, 80.0),
            goal(TradingGoalMetric.TRADE_COUNT, 5.0),
        )
        val actual = TradingGoalCalculator.calculate(
            goals, emptyList(), LocalDate.parse("2026-12-14"), "UTC", "en-US",
        )
        assertNull(actual[0].currentValue)
        assertNull(actual[1].currentValue)
        assertNull(actual[2].currentValue)
        assertEquals(0.0, actual[3].currentValue!!, 0.0)
        assertNull(actual[0].progressFraction)
        assertTrue(!actual[0].isReached)
    }

    @Test
    fun profitLossNeverMixesCurrenciesAndIgnoresUnknownCurrency() {
        val goals = listOf(goal(TradingGoalMetric.PROFIT_LOSS, 100.0, "USD"), goal(TradingGoalMetric.PROFIT_LOSS, 100.0, "EUR"))
        val trades = listOf(
            trade("usd", 20_000L, profit = 50.0, currency = "USD"),
            trade("eur", 20_000L, profit = 75.0, currency = "EUR"),
            trade("unknown", 20_000L, profit = 900.0, currency = null),
        )
        val values = TradingGoalCalculator.calculate(
            goals, trades, LocalDate.parse("1970-01-01"), "UTC", "en-US",
        ).map { it.currentValue }
        assertEquals(50.0, values[0]!!, 0.0)
        assertEquals(75.0, values[1]!!, 0.0)
    }

    @Test
    fun disciplineUsesOnlyRecordedClosedTradesAndCountUsesOpenedTime() {
        val goals = listOf(goal(TradingGoalMetric.TRADE_COUNT, 5.0), goal(TradingGoalMetric.DISCIPLINE, 75.0))
        val trades = listOf(
            trade("yes", 900_000_000L, closedAt = 1_000_000_000L, adherence = true),
            trade("no", 900_000_000L, closedAt = 1_000_000_000L, adherence = false),
            trade("missing", 900_000_000L, closedAt = 1_000_000_000L, adherence = null),
            trade("opened-before", 1L, closedAt = 1_000_000_000L, adherence = true),
        )
        val values = TradingGoalCalculator.calculate(
            goals, trades, LocalDate.parse("1970-01-12"), "UTC", "en-US",
        ).map { it.currentValue }
        assertEquals(3.0, values[0]!!, 0.0)
        assertEquals(200.0 / 3.0, values[1]!!, 0.0001)
    }

    @Test
    fun realizedRExcludesTradesWithoutValidInitialRisk() {
        val goal = goal(TradingGoalMetric.REALIZED_R, 2.0)
        val values = TradingGoalCalculator.calculate(
            listOf(goal),
            listOf(
                trade("valid", 20_000L, entry = 100.0, stop = 95.0, exit = 110.0),
                trade("no-stop", 20_000L, stop = null, exit = 130.0),
            ),
            LocalDate.parse("1970-01-01"), "UTC", "en-US",
        )
        assertEquals(2.0, values.single().currentValue!!, 0.0)
    }

    @Test
    fun invalidTargetsAndCurrencyCodesAreRejected() {
        assertTrue(runCatching { goal(TradingGoalMetric.TRADE_COUNT, 1.5) }.isFailure)
        assertTrue(runCatching { goal(TradingGoalMetric.DISCIPLINE, 101.0) }.isFailure)
        assertTrue(runCatching { goal(TradingGoalMetric.PROFIT_LOSS, 1.0, "US") }.isFailure)
    }

    private fun goal(metric: TradingGoalMetric, target: Double, currency: String? = null) =
        TradingPeriodGoal(
            period = TradingGoalPeriod.WEEKLY,
            metric = metric,
            targetValue = target,
            currencyCode = currency,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L,
        )

    private fun trade(
        id: String,
        openedAt: Long,
        entry: Double = 100.0,
        stop: Double? = 95.0,
        exit: Double? = 105.0,
        closedAt: Long? = 20_000L,
        profit: Double? = null,
        currency: String? = null,
        adherence: Boolean? = null,
    ) = TradeRecord(
        id = id,
        symbol = "EURUSD",
        direction = TradeDirection.BUY,
        entryPrice = entry,
        stopLoss = stop,
        takeProfit = 120.0,
        exitPrice = exit,
        openedAtEpochMillis = openedAt,
        closedAtEpochMillis = closedAt,
        profitLoss = profit,
        profitCurrencyCode = currency,
        planAdherence = adherence,
    )
}
