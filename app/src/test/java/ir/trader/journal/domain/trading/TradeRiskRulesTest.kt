package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class TradeRiskRulesTest {
    private val zone = ZoneId.of("UTC")
    private val now = Instant.parse("2026-01-14T15:00:00Z")
    private val day = now.toEpochMilli() - 3 * 3_600_000L

    private fun trade(
        id: String,
        pl: Double?,
        cur: String? = "USD",
        closedAt: Long? = day,
        openedAt: Long = day - 3_600_000L,
        alias: String? = null,
    ) = TradeRecord(
        id = id,
        symbol = "XAUUSD",
        direction = TradeDirection.BUY,
        entryPrice = 2_600.0,
        volume = 0.1,
        openedAtEpochMillis = openedAt,
        closedAtEpochMillis = closedAt,
        exitPrice = if (closedAt != null) 2_610.0 else null,
        profitLoss = pl,
        profitCurrencyCode = cur,
        accountAlias = alias,
    )

    private fun one(rule: TradeRiskRule, vararg trades: TradeRecord) =
        TradeRiskRuleEvaluator.evaluate(listOf(rule), trades.toList(), now, zone).single()

    @Test
    fun dailyLossBandsOkWarningBreachedAndNetsRecordedPnl() {
        val rule = TradeRiskRule.DailyLossLimit(100.0, "USD")
        assertEquals(RuleStatus.OK, one(rule, trade("a", -50.0)).status)
        assertEquals(RuleStatus.WARNING, one(rule, trade("a", -85.0)).status)
        assertEquals(RuleStatus.BREACHED, one(rule, trade("a", -60.0), trade("b", -40.0)).status)
        assertEquals(RuleStatus.OK, one(rule, trade("a", 500.0)).status)
        assertEquals(RuleStatus.OK, one(rule, trade("a", -100.0), trade("b", 150.0)).status)
    }

    @Test
    fun missingPlMissingCurrencyMismatchedCurrencyAndInvalidRulesAreUnknown() {
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyLossLimit(100.0, "USD"), trade("a", null)).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyLossLimit(100.0, "USD"), trade("a", -10.0, cur = null)).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyLossLimit(100.0, "USD"), trade("a", -10.0, cur = "EUR")).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyLossLimit(100.0, "USD"), trade("a", -10.0, cur = "XXX")).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyLossLimit(0.0, "USD")).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyLossLimit(100.0, "XXX")).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyLossLimit(Double.NaN, "USD")).status)
    }

    @Test
    fun yesterdayTradesDoNotCountToday() {
        val yesterday = day - 24 * 3_600_000L
        val rule = TradeRiskRule.DailyLossLimit(100.0, "USD")
        assertEquals(
            RuleStatus.OK,
            one(rule, trade("old", -500.0, closedAt = yesterday, openedAt = yesterday - 1_000L)).status,
        )
    }

    @Test
    fun maxTradesPerDayCountsOpenedTodayAndRejectsInvalidLimit() {
        val rule = TradeRiskRule.MaxTradesPerDay(3)
        val evaluation = one(rule, trade("1", 1.0), trade("2", 1.0), trade("3", 1.0))
        assertEquals(RuleStatus.BREACHED, evaluation.status)
        assertEquals(3.0, evaluation.observed!!, 0.0)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.MaxTradesPerDay(0)).status)
        assertEquals(
            RuleStatus.OK,
            one(TradeRiskRule.MaxTradesPerDay(2, " a "), trade("alias", 1.0, alias = "A")).status,
        )
    }

    @Test
    fun cooldownCountsDownAfterALossAndRejectsFutureCloseTime() {
        val evaluation = one(TradeRiskRule.CooldownAfterLoss(minutes = 240), trade("loss", -10.0))
        assertEquals(RuleStatus.BREACHED, evaluation.status)
        assertEquals(60.0, evaluation.observed!!, 0.001)
        assertEquals(RuleStatus.OK, one(TradeRiskRule.CooldownAfterLoss(120), trade("loss", -10.0)).status)
        assertEquals(
            RuleStatus.UNKNOWN,
            one(
                TradeRiskRule.CooldownAfterLoss(60),
                trade("future", -1.0, closedAt = now.toEpochMilli() + 60_000L),
            ).status,
        )
    }

    @Test
    fun cooldownFailsClosedWhenClosedTradeLossDataIsUnknown() {
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.CooldownAfterLoss(60), trade("unknown-pl", null)).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.CooldownAfterLoss(60), trade("unknown-currency", -1.0, cur = null)).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.CooldownAfterLoss(0), trade("loss", -1.0)).status)
    }

    @Test
    fun accountAliasScopesTheRule() {
        val rule = TradeRiskRule.MaxTradesPerDay(1, accountAlias = "A")
        assertEquals(RuleStatus.OK, one(rule, trade("x", 1.0, alias = "B"), trade("y", 1.0, alias = "B")).status)
    }

    @Test
    fun initialBalanceDrawdownUsesOnlyExplicitBalanceAndFailsClosedOnMissingCurrency() {
        val rule = TradeRiskRule.InitialBalanceDrawdownLimit(1_000.0, 10.0, "USD")
        assertEquals(RuleStatus.WARNING, one(rule, trade("loss", -85.0)).status)
        assertEquals(RuleStatus.BREACHED, one(rule, trade("loss", -100.0)).status)
        assertEquals(RuleStatus.UNKNOWN, one(rule, trade("unknown", -1.0, cur = null)).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.InitialBalanceDrawdownLimit(0.0, 10.0, "USD")).status)
    }

    @Test
    fun weeklyLossUsesLocalMondayBoundaryAndExplicitCurrency() {
        val monday = Instant.parse("2026-01-12T10:00:00Z").toEpochMilli()
        val previousSunday = Instant.parse("2026-01-11T10:00:00Z").toEpochMilli()
        val current = trade("current", -85.0, closedAt = monday, openedAt = monday - 3_600_000L)
        val old = trade("old", -300.0, closedAt = previousSunday, openedAt = previousSunday - 3_600_000L)
        val result = TradeRiskRuleEvaluator.evaluate(
            listOf(TradeRiskRule.WeeklyLossLimit(100.0, "USD")), listOf(current, old), now, zone,
        ).single()
        assertEquals(85.0, result.observed!!, 0.001)
        assertEquals(RuleStatus.WARNING, result.status)
    }
}
