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
    fun dailyNetLossOffsetsRecordedGainsInsideTheSameLocalDay() {
        val lossAt = Instant.parse("2026-01-14T11:00:00Z").toEpochMilli()
        val gainAt = Instant.parse("2026-01-14T12:00:00Z").toEpochMilli()
        val evaluation = one(
            TradeRiskRule.DailyLossLimit(100.0, "USD"),
            trade("loss", -150.0, closedAt = lossAt, openedAt = lossAt - 60_000L),
            trade("gain", 70.0, closedAt = gainAt, openedAt = gainAt - 60_000L),
        )

        assertEquals(RuleStatus.WARNING, evaluation.status)
        assertEquals(80.0, evaluation.observed!!, 0.0)
    }

    @Test
    fun weeklyNetLossUsesSaturdayFirstWeekAndOffsetsWeeklyGains() {
        val saturday = Instant.parse("2026-01-10T09:00:00Z").toEpochMilli()
        val sunday = Instant.parse("2026-01-11T09:00:00Z").toEpochMilli()
        val fridayBefore = Instant.parse("2026-01-09T09:00:00Z").toEpochMilli()
        val evaluation = one(
            TradeRiskRule.WeeklyLossLimit(100.0, "USD"),
            trade("saturday-loss", -150.0, openedAt = saturday - 60_000L, closedAt = saturday),
            trade("sunday-gain", 30.0, openedAt = sunday - 60_000L, closedAt = sunday),
            trade("friday-before", -500.0, openedAt = fridayBefore - 60_000L, closedAt = fridayBefore),
        )

        assertEquals(RuleStatus.BREACHED, evaluation.status)
        assertEquals(120.0, evaluation.observed!!, 0.0)
    }

    @Test
    fun netLossRulesFailClosedOnMissingOrMixedCurrencyData() {
        assertEquals(
            RuleStatus.UNKNOWN,
            one(TradeRiskRule.DailyLossLimit(100.0, "USD"), trade("missing", null)).status,
        )
        assertEquals(
            RuleStatus.UNKNOWN,
            one(TradeRiskRule.WeeklyLossLimit(100.0, "USD"), trade("mixed", -10.0, cur = "EUR")).status,
        )
    }

    @Test
    fun dailyDrawdownBandsOkWarningAndBreached() {
        val rule = TradeRiskRule.DailyDrawdownLimit(100.0, "USD")
        assertEquals(RuleStatus.OK, one(rule, trade("a", -50.0)).status)
        assertEquals(RuleStatus.WARNING, one(rule, trade("a", -85.0)).status)
        assertEquals(RuleStatus.BREACHED, one(rule, trade("a", -60.0), trade("b", -40.0)).status)
        assertEquals(RuleStatus.OK, one(rule, trade("a", 500.0)).status)
        assertEquals(RuleStatus.OK, one(rule, trade("a", -100.0), trade("b", 150.0)).status)
    }

    @Test
    fun missingPlMissingCurrencyMismatchedCurrencyAndInvalidRulesAreUnknown() {
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyDrawdownLimit(100.0, "USD"), trade("a", null)).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyDrawdownLimit(100.0, "USD"), trade("a", -10.0, cur = null)).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyDrawdownLimit(100.0, "USD"), trade("a", -10.0, cur = "EUR")).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyDrawdownLimit(100.0, "USD"), trade("a", -10.0, cur = "XXX")).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyDrawdownLimit(0.0, "USD")).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyDrawdownLimit(100.0, "XXX")).status)
        assertEquals(RuleStatus.UNKNOWN, one(TradeRiskRule.DailyDrawdownLimit(Double.NaN, "USD")).status)
    }

    @Test
    fun yesterdayTradesDoNotCountToday() {
        val yesterday = day - 24 * 3_600_000L
        val rule = TradeRiskRule.DailyDrawdownLimit(100.0, "USD")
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
    fun weeklyDrawdownUsesSaturdayFirstLocalWeekAndExcludesPriorWeek() {
        val saturday = Instant.parse("2026-01-10T09:00:00Z").toEpochMilli()
        val fridayBefore = Instant.parse("2026-01-09T09:00:00Z").toEpochMilli()
        val rule = TradeRiskRule.WeeklyDrawdownLimit(100.0, "USD")
        val evaluation = one(
            rule,
            trade("saturday", -50.0, openedAt = saturday - 60_000L, closedAt = saturday),
            trade("friday-before", -500.0, openedAt = fridayBefore - 60_000L, closedAt = fridayBefore),
        )

        assertEquals(RuleStatus.OK, evaluation.status)
        assertEquals(50.0, evaluation.observed!!, 0.0)
    }

    @Test
    fun weeklyDrawdownFailsClosedOnMissingOrMixedCurrencyDataInTheCurrentWeek() {
        val rule = TradeRiskRule.WeeklyDrawdownLimit(100.0, "USD")
        assertEquals(RuleStatus.UNKNOWN, one(rule, trade("missing", null)).status)
        assertEquals(RuleStatus.UNKNOWN, one(rule, trade("mixed", -10.0, cur = "EUR")).status)
    }

    @Test
    fun overallDrawdownUsesOnlyRecordedClosedTradesAndIsCurrencyScoped() {
        val rule = TradeRiskRule.OverallDrawdownLimit(100.0, "USD")
        val oldLoss = trade(
            "old-loss",
            -120.0,
            openedAt = Instant.parse("2025-01-01T10:00:00Z").toEpochMilli(),
            closedAt = Instant.parse("2025-01-01T11:00:00Z").toEpochMilli(),
        )
        val oldGain = trade(
            "old-gain",
            30.0,
            openedAt = Instant.parse("2025-02-01T10:00:00Z").toEpochMilli(),
            closedAt = Instant.parse("2025-02-01T11:00:00Z").toEpochMilli(),
        )
        val evaluation = one(rule, oldLoss, oldGain)

        assertEquals(RuleStatus.BREACHED, evaluation.status)
        assertEquals(120.0, evaluation.observed!!, 0.0)
        assertEquals(
            RuleStatus.UNKNOWN,
            one(rule, oldLoss, trade("unknown-currency", 1.0, cur = null)).status,
        )
    }

    @Test
    fun lossRulesFailClosedWhenAClosedTradeHasNoCloseTimestamp() {
        val incomplete = trade("incomplete", -25.0, closedAt = null).copy(exitPrice = 2_590.0)
        assertEquals(
            RuleStatus.UNKNOWN,
            one(TradeRiskRule.DailyDrawdownLimit(100.0, "USD"), incomplete).status,
        )
        assertEquals(
            RuleStatus.UNKNOWN,
            one(TradeRiskRule.WeeklyDrawdownLimit(100.0, "USD"), incomplete).status,
        )
        assertEquals(
            RuleStatus.UNKNOWN,
            one(TradeRiskRule.CooldownAfterLoss(60), incomplete).status,
        )
        // Peak-to-trough drawdown requires the recorded close time to order the P/L curve.
        assertEquals(
            RuleStatus.UNKNOWN,
            one(TradeRiskRule.OverallDrawdownLimit(100.0, "USD"), incomplete).status,
        )
    }

    @Test
    fun drawdownUsesPeakToTroughSequenceRatherThanOnlyNetProfitLoss() {
        val firstGain = Instant.parse("2026-01-14T11:00:00Z").toEpochMilli()
        val laterLoss = Instant.parse("2026-01-14T12:00:00Z").toEpochMilli()
        val rule = TradeRiskRule.DailyDrawdownLimit(80.0, "USD")

        val evaluation = one(
            rule,
            trade("gain", 150.0, closedAt = firstGain, openedAt = firstGain - 60_000L),
            trade("loss", -85.0, closedAt = laterLoss, openedAt = laterLoss - 60_000L),
        )

        assertEquals(RuleStatus.BREACHED, evaluation.status)
        assertEquals(85.0, evaluation.observed!!, 0.0)
    }

    @Test
    fun mixedAccountsAreNotCombinedWhenNoJournalAccountIsSelected() {
        val rule = TradeRiskRule.DailyDrawdownLimit(100.0, "USD")
        assertEquals(
            RuleStatus.UNKNOWN,
            one(
                rule,
                trade("account-a", -60.0, alias = "A"),
                trade("account-b", -60.0, alias = "B"),
            ).status,
        )
        assertEquals(
            RuleStatus.UNKNOWN,
            one(
                TradeRiskRule.MaxTradesPerDay(1),
                trade("account-a", 1.0, alias = "A"),
                trade("account-b", 1.0, alias = "B"),
            ).status,
        )
        assertEquals(
            RuleStatus.UNKNOWN,
            one(
                TradeRiskRule.DailyDrawdownLimit(100.0, "USD", "A"),
                trade("account-a", -10.0, alias = "A"),
                trade("unassigned", -20.0, alias = null),
            ).status,
        )
    }

    @Test
    fun overallDrawdownIgnoresOpenTradesAndNeverRepresentsBrokerEquity() {
        val rule = TradeRiskRule.OverallDrawdownLimit(50.0, "USD")
        val open = trade("open", -5_000.0, closedAt = null)
        val closed = trade("closed", -40.0)

        val evaluation = one(rule, open, closed)

        assertEquals(RuleStatus.OK, evaluation.status)
        assertEquals(40.0, evaluation.observed!!, 0.0)
    }

    @Test
    fun accountAliasScopesTheRule() {
        val rule = TradeRiskRule.MaxTradesPerDay(1, accountAlias = "A")
        assertEquals(RuleStatus.OK, one(rule, trade("x", 1.0, alias = "B"), trade("y", 1.0, alias = "B")).status)
    }
}
