package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeRecord
import java.time.Instant
import java.time.ZoneId
import java.util.Currency
import java.util.Locale

/** User-defined limits only. No balance, position size or threshold is inferred. */
sealed interface TradeRiskRule {
    /** Maximum net realized loss for one local day, in one explicit currency. [limit] must be > 0. */
    data class DailyLossLimit(
        val limit: Double,
        val currencyCode: String,
        val accountAlias: String? = null,
    ) : TradeRiskRule

    data class WeeklyLossLimit(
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

    /** Drawdown from a user-entered initial balance; it does not infer a live account equity. */
    data class InitialBalanceDrawdownLimit(
        val initialBalance: Double,
        val maximumPercent: Double,
        val currencyCode: String,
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
 * Loss-based rules fail closed when required P/L or currency data is missing or inconsistent.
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
        fun unknown(limit: Double) = RuleEvaluation(rule, RuleStatus.UNKNOWN, null, limit)

        return when (rule) {
            is TradeRiskRule.WeeklyLossLimit -> {
                val currency = normalizeCurrency(rule.currencyCode)
                if (!rule.limit.isFinite() || rule.limit <= 0.0 || currency == null || !validAlias(rule.accountAlias)) {
                    unknown(rule.limit)
                } else {
                    val monday = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                    val closedThisWeek = scoped(rule.accountAlias).filter { trade ->
                        trade.closedAtEpochMillis?.let { !day(it).isBefore(monday) && day(it) <= today } == true
                    }
                    if (closedThisWeek.any { it.profitLoss?.isFinite() != true || normalizeCurrency(it.profitCurrencyCode) != currency }) {
                        unknown(rule.limit)
                    } else {
                        val net = closedThisWeek.sumOf { it.profitLoss!! }
                        if (!net.isFinite()) unknown(rule.limit) else {
                            val loss = (-net).coerceAtLeast(0.0)
                            RuleEvaluation(rule, band(loss, rule.limit), loss, rule.limit)
                        }
                    }
                }
            }
            is TradeRiskRule.InitialBalanceDrawdownLimit -> {
                val currency = normalizeCurrency(rule.currencyCode)
                val valid = rule.initialBalance.isFinite() && rule.initialBalance > 0.0 &&
                    rule.maximumPercent.isFinite() && rule.maximumPercent in 0.01..100.0 &&
                    currency != null && validAlias(rule.accountAlias)
                if (!valid) unknown(rule.maximumPercent) else {
                    val closed = scoped(rule.accountAlias).filter { it.closedAtEpochMillis != null }
                    if (closed.any { it.profitLoss?.isFinite() != true || normalizeCurrency(it.profitCurrencyCode) != currency }) {
                        unknown(rule.maximumPercent)
                    } else {
                        val net = closed.sumOf { it.profitLoss!! }
                        val drawdownPercent = ((-net).coerceAtLeast(0.0) / rule.initialBalance) * 100.0
                        if (!drawdownPercent.isFinite()) unknown(rule.maximumPercent)
                        else RuleEvaluation(rule, band(drawdownPercent, rule.maximumPercent), drawdownPercent, rule.maximumPercent)
                    }
                }
            }
            is TradeRiskRule.DailyLossLimit -> {
                val limit = rule.limit
                val currency = normalizeCurrency(rule.currencyCode)
                if (!limit.isFinite() || limit <= 0.0 || currency == null || !validAlias(rule.accountAlias)) {
                    unknown(limit)
                } else {
                    val closedToday = scoped(rule.accountAlias).filter { trade ->
                        trade.closedAtEpochMillis?.let { day(it) == today } == true
                    }
                    val incompleteOrMixedCurrency = closedToday.any { trade ->
                        trade.profitLoss?.isFinite() != true ||
                            normalizeCurrency(trade.profitCurrencyCode) != currency
                    }
                    if (incompleteOrMixedCurrency) {
                        unknown(limit)
                    } else {
                        val netProfitLoss = closedToday.sumOf { it.profitLoss!! }
                        if (!netProfitLoss.isFinite()) {
                            unknown(limit)
                        } else {
                            val realizedLoss = (-netProfitLoss).coerceAtLeast(0.0)
                            RuleEvaluation(rule, band(realizedLoss, limit), realizedLoss, limit)
                        }
                    }
                }
            }

            is TradeRiskRule.MaxTradesPerDay -> {
                val limit = rule.limit.toDouble()
                if (rule.limit <= 0 || !validAlias(rule.accountAlias)) {
                    unknown(limit)
                } else {
                    val count = scoped(rule.accountAlias).count { day(it.openedAtEpochMillis) == today }
                    RuleEvaluation(rule, band(count.toDouble(), limit), count.toDouble(), limit)
                }
            }

            is TradeRiskRule.CooldownAfterLoss -> {
                val limit = rule.minutes.toDouble()
                if (rule.minutes <= 0 || !validAlias(rule.accountAlias)) {
                    unknown(limit)
                } else {
                    val closed = scoped(rule.accountAlias).filter { it.closedAtEpochMillis != null }
                    val unknownLossData = closed.any { trade ->
                        trade.profitLoss?.isFinite() != true || normalizeCurrency(trade.profitCurrencyCode) == null
                    }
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
