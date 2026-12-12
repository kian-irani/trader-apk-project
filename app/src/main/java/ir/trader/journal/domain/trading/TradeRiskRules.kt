package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeRecord
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.util.Currency
import java.util.Locale

/** User-defined thresholds only. No balance, position size or account equity is inferred. */
sealed interface TradeRiskRule {
    /** Net realized loss for one local day, in one explicit currency. [limit] must be > 0. */
    data class DailyLossLimit(
        val limit: Double,
        val currencyCode: String,
        val accountAlias: String? = null,
    ) : TradeRiskRule

    /** Net realized loss from Saturday through the current local day in one currency. */
    data class WeeklyLossLimit(
        val limit: Double,
        val currencyCode: String,
        val accountAlias: String? = null,
    ) : TradeRiskRule

    /** Peak-to-trough drawdown in the selected local day's recorded closed-trade P/L curve. */
    data class DailyDrawdownLimit(
        val limit: Double,
        val currencyCode: String,
        val accountAlias: String? = null,
    ) : TradeRiskRule

    /**
     * Peak-to-trough drawdown across the recorded closed-trade P/L curve from a zero baseline.
     * It is not broker account-equity drawdown and excludes floating/open P/L.
     */
    data class OverallDrawdownLimit(
        val limit: Double,
        val currencyCode: String,
        val accountAlias: String? = null,
    ) : TradeRiskRule

    data class MaxTradesPerDay(
        val limit: Int,
        val accountAlias: String? = null,
    ) : TradeRiskRule

    /** Minimum minutes to wait after a losing trade closes. */
    data class CooldownAfterLoss(
        val minutes: Int,
        val accountAlias: String? = null,
    ) : TradeRiskRule
}

enum class RuleStatus { OK, WARNING, BREACHED, UNKNOWN }

data class RuleEvaluation(
    val rule: TradeRiskRule,
    val status: RuleStatus,
    /** Observed value in the rule's own unit (currency amount, trade count or minutes remaining). */
    val observed: Double?,
    val limit: Double,
)

/**
 * Local, advisory evaluation. It never blocks saving and never places or changes orders.
 * Money rules fail closed when required P/L, close-time or currency data is missing or inconsistent.
 */
object TradeRiskRuleEvaluator {
    const val WARNING_FRACTION = 0.8

    fun evaluate(
        rules: List<TradeRiskRule>,
        trades: List<TradeRecord>,
        now: Instant,
        zone: ZoneId,
    ): List<RuleEvaluation> = rules.map { evaluate(it, trades, now, zone) }

    private fun evaluate(
        rule: TradeRiskRule,
        all: List<TradeRecord>,
        now: Instant,
        zone: ZoneId,
    ): RuleEvaluation {
        val today = now.atZone(zone).toLocalDate()

        fun day(epochMillis: Long) = Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()
        fun normalizedAlias(value: String?): String? = value
            ?.trim()
            ?.replace(Regex("\\s+"), " ")
            ?.lowercase(Locale.ROOT)
            ?.takeIf(String::isNotEmpty)
        fun validAlias(value: String?): Boolean = value == null || normalizedAlias(value) != null
        fun scoped(alias: String?): List<TradeRecord> {
            val target = normalizedAlias(alias)
            return if (alias == null) all else all.filter { normalizedAlias(it.accountAlias) == target }
        }
        fun hasAmbiguousAccountScope(alias: String?): Boolean = when {
            alias == null -> all.map { normalizedAlias(it.accountAlias) }.distinct().size > 1
            else -> all.any { normalizedAlias(it.accountAlias) == null }
        }
        fun unknown(limit: Double) = RuleEvaluation(rule, RuleStatus.UNKNOWN, null, limit)

        fun evaluateMoney(
            limit: Double,
            currencyCode: String,
            accountAlias: String?,
            isInPeriod: (TradeRecord) -> Boolean,
            metric: MoneyMetric,
        ): RuleEvaluation {
            val currency = normalizeCurrency(currencyCode)
            if (!limit.isFinite() || limit <= 0.0 || currency == null ||
                !validAlias(accountAlias) || hasAmbiguousAccountScope(accountAlias)
            ) {
                return unknown(limit)
            }

            val closedCandidates = scoped(accountAlias).filter {
                it.closedAtEpochMillis != null || it.exitPrice != null
            }
            // A row that appears closed but lacks its close time cannot safely be assigned to a day/week.
            if (closedCandidates.any { it.closedAtEpochMillis == null }) return unknown(limit)

            val closed = closedCandidates.filter { trade ->
                trade.closedAtEpochMillis?.let { isInPeriod(trade) } == true
            }
            val incompleteOrMixedCurrency = closed.any { trade ->
                trade.profitLoss?.isFinite() != true ||
                    normalizeCurrency(trade.profitCurrencyCode) != currency
            }
            if (incompleteOrMixedCurrency) return unknown(limit)

            val amount = when (metric) {
                MoneyMetric.NET_LOSS -> {
                    var netProfitLoss = 0.0
                    for (trade in closed) {
                        netProfitLoss += trade.profitLoss!!
                        if (!netProfitLoss.isFinite()) return unknown(limit)
                    }
                    (-netProfitLoss).coerceAtLeast(0.0)
                }
                MoneyMetric.DRAWDOWN -> maximumRecordedDrawdown(closed) ?: return unknown(limit)
            }
            return RuleEvaluation(rule, band(amount, limit), amount, limit)
        }

        return when (rule) {
            is TradeRiskRule.DailyLossLimit -> evaluateMoney(
                limit = rule.limit,
                currencyCode = rule.currencyCode,
                accountAlias = rule.accountAlias,
                isInPeriod = { trade -> trade.closedAtEpochMillis?.let { day(it) == today } == true },
                metric = MoneyMetric.NET_LOSS,
            )

            is TradeRiskRule.WeeklyLossLimit -> {
                val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SATURDAY))
                evaluateMoney(
                    limit = rule.limit,
                    currencyCode = rule.currencyCode,
                    accountAlias = rule.accountAlias,
                    isInPeriod = { trade ->
                        trade.closedAtEpochMillis?.let { closedAt ->
                            val closeDate = day(closedAt)
                            !closeDate.isBefore(weekStart) && !closeDate.isAfter(today)
                        } == true
                    },
                    metric = MoneyMetric.NET_LOSS,
                )
            }

            is TradeRiskRule.DailyDrawdownLimit -> evaluateMoney(
                limit = rule.limit,
                currencyCode = rule.currencyCode,
                accountAlias = rule.accountAlias,
                isInPeriod = { trade -> trade.closedAtEpochMillis?.let { day(it) == today } == true },
                metric = MoneyMetric.DRAWDOWN,
            )

            is TradeRiskRule.OverallDrawdownLimit -> evaluateMoney(
                limit = rule.limit,
                currencyCode = rule.currencyCode,
                accountAlias = rule.accountAlias,
                isInPeriod = { true },
                metric = MoneyMetric.DRAWDOWN,
            )

            is TradeRiskRule.MaxTradesPerDay -> {
                val limit = rule.limit.toDouble()
                if (rule.limit <= 0 || !validAlias(rule.accountAlias) ||
                    hasAmbiguousAccountScope(rule.accountAlias)
                ) {
                    unknown(limit)
                } else {
                    val count = scoped(rule.accountAlias).count { day(it.openedAtEpochMillis) == today }
                    RuleEvaluation(rule, band(count.toDouble(), limit), count.toDouble(), limit)
                }
            }

            is TradeRiskRule.CooldownAfterLoss -> {
                val limit = rule.minutes.toDouble()
                if (rule.minutes <= 0 || !validAlias(rule.accountAlias) ||
                    hasAmbiguousAccountScope(rule.accountAlias)
                ) {
                    unknown(limit)
                } else {
                    val closedCandidates = scoped(rule.accountAlias).filter {
                        it.closedAtEpochMillis != null || it.exitPrice != null
                    }
                    val unknownLossData = closedCandidates.any { trade ->
                        trade.closedAtEpochMillis == null ||
                            trade.profitLoss?.isFinite() != true ||
                            normalizeCurrency(trade.profitCurrencyCode) == null
                    }
                    val closed = closedCandidates.filter { it.closedAtEpochMillis != null }
                    if (unknownLossData) {
                        unknown(limit)
                    } else {
                        val lastLoss = closed.asSequence()
                            .filter { (it.profitLoss ?: 0.0) < 0.0 }
                            .mapNotNull(TradeRecord::closedAtEpochMillis)
                            .maxOrNull()
                        if (lastLoss == null) {
                            RuleEvaluation(rule, RuleStatus.OK, 0.0, limit)
                        } else {
                            val nowMillis = now.toEpochMilli()
                            if (nowMillis < lastLoss) {
                                unknown(limit)
                            } else {
                                val elapsedMinutes = (nowMillis.toDouble() - lastLoss.toDouble()) / 60_000.0
                                val remaining = (limit - elapsedMinutes).coerceAtLeast(0.0)
                                if (!remaining.isFinite()) {
                                    unknown(limit)
                                } else {
                                    RuleEvaluation(
                                        rule,
                                        if (remaining > 0.0) RuleStatus.BREACHED else RuleStatus.OK,
                                        remaining,
                                        limit,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private enum class MoneyMetric { NET_LOSS, DRAWDOWN }

    /**
     * Peak-to-trough drawdown in the recorded closed-trade P/L curve, starting at zero.
     * Closes at the same recorded millisecond are one atomic batch; deposits, withdrawals,
     * open P/L and unrecorded history are intentionally unavailable.
     */
    private fun maximumRecordedDrawdown(closedTrades: List<TradeRecord>): Double? {
        var recordedEquity = 0.0
        var recordedPeak = 0.0
        var maximumDrawdown = 0.0
        if (closedTrades.any { it.closedAtEpochMillis == null }) return null
        val closesByTimestamp = closedTrades.groupBy { it.closedAtEpochMillis!! }.toSortedMap()
        for (sameTimestampTrades in closesByTimestamp.values) {
            var batchProfitLoss = 0.0
            for (trade in sameTimestampTrades) {
                val profitLoss = trade.profitLoss?.takeIf { it.isFinite() } ?: return null
                batchProfitLoss += profitLoss
                if (!batchProfitLoss.isFinite()) return null
            }
            recordedEquity += batchProfitLoss
            if (!recordedEquity.isFinite()) return null
            if (recordedEquity > recordedPeak) recordedPeak = recordedEquity
            val drawdown = recordedPeak - recordedEquity
            if (!drawdown.isFinite()) return null
            if (drawdown > maximumDrawdown) maximumDrawdown = drawdown
        }
        return maximumDrawdown
    }

    private fun normalizeCurrency(code: String?): String? {
        val normalized = code?.trim()?.uppercase(Locale.ROOT) ?: return null
        if (!normalized.matches(Regex("[A-Z]{3}")) || normalized == "XXX") return null
        return runCatching { Currency.getInstance(normalized).currencyCode }.getOrNull()
    }

    private fun band(observed: Double, limit: Double): RuleStatus = when {
        !observed.isFinite() || !limit.isFinite() || limit <= 0.0 -> RuleStatus.UNKNOWN
        observed >= limit -> RuleStatus.BREACHED
        observed >= limit * WARNING_FRACTION -> RuleStatus.WARNING
        else -> RuleStatus.OK
    }
}
