package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeRecord
import java.util.Locale

const val MINIMUM_SAMPLE_SIZE_FOR_REPORTS = 30

/**
 * Deterministic analytics over user-recorded closed trades.
 *
 * Monetary metrics use only explicit TradeRecord.profitLoss values. No account balance,
 * contract size, tick value, leverage or broker metadata is inferred. Monetary analytics are
 * strictly scoped to one account profile identity (or a legacy normalized alias) and explicit P/L currency.
 */
data class TradeAnalyticsSummary(
    val openTradeCount: Int,
    val closedTradeCount: Int,
    val scoredTradeCount: Int,
    val unscoredClosedTradeCount: Int,
    val unknownCurrencyTradeCount: Int,
    val wins: Int,
    val losses: Int,
    val breakeven: Int,
    val winRatePercent: Double?,
    val grossProfit: Double,
    val grossLoss: Double,
    val netProfit: Double,
    val profitFactor: Double?,
    val expectancyPerTrade: Double?,
    val averageWin: Double?,
    val averageLoss: Double?,
    val maximumDrawdown: Double,
    val riskScoredTradeCount: Int,
    val maximumDrawdownR: Double?,
    val maximumConsecutiveLosses: Int?,
    val averageRealizedR: Double?,
    val bestTradeProfitLoss: Double?,
    val worstTradeProfitLoss: Double?,
) {
    /** Informational threshold only; it is not a profitability guarantee or trading recommendation. */
    val shouldWarnSmallSample: Boolean
        get() = scoredTradeCount in 1 until MINIMUM_SAMPLE_SIZE_FOR_REPORTS
}

data class TradeAnalyticsGroup(
    val accountProfileId: String?,
    val accountAlias: String?,
    val profitCurrencyCode: String?,
    val trades: List<TradeRecord>,
    val summary: TradeAnalyticsSummary,
)

private data class AccountCurrencyKey(
    val accountProfileId: String?,
    val normalizedAccountAlias: String?,
    val profitCurrencyCode: String?,
) {
    val hasAccountIdentity: Boolean
        get() = accountProfileId != null || normalizedAccountAlias != null
}

object TradeAnalytics {
    /** Group by profile identity first, legacy alias second, and explicit P/L currency always. */
    fun groupByAccountAndCurrency(trades: List<TradeRecord>): List<TradeAnalyticsGroup> =
        trades.groupBy { trade ->
            val key = accountCurrencyKey(trade)
            // A recorded monetary value without either account identity or currency cannot be
            // safely combined. Risk-only records without account identity are isolated as well.
            val isolateUnknownMoney =
                trade.profitLoss != null && (!key.hasAccountIdentity || key.profitCurrencyCode == null)
            val isolateUnknownAccountRisk =
                !key.hasAccountIdentity && TradeRiskCalculator.calculate(trade).realizedR != null
            Triple(key, trade.id.takeIf { isolateUnknownMoney || isolateUnknownAccountRisk })
        }
            .map { (_, rows) ->
                TradeAnalyticsGroup(
                    accountProfileId = rows.firstOrNull()?.accountProfileId?.takeIf { it.isNotBlank() },
                    accountAlias = rows.firstOrNull()?.accountAlias,
                    profitCurrencyCode = rows.firstOrNull()?.profitCurrencyCode,
                    trades = rows,
                    summary = summarizeSingleGroup(rows),
                )
            }
            .sortedWith(compareBy<TradeAnalyticsGroup>(
                { it.accountAlias?.lowercase(Locale.ROOT) ?: it.accountProfileId?.lowercase(Locale.ROOT).orEmpty() },
                { it.accountProfileId.orEmpty() },
                { it.profitCurrencyCode.orEmpty() },
                { it.trades.firstOrNull()?.id.orEmpty() },
            ))

    /**
     * Cumulative R series from recorded closed trades only. The close timestamp and stable id define
     * ordering; trades without a valid initial stop-risk result contribute no point.
     */
    fun cumulativeRealizedR(trades: List<TradeRecord>): List<Double> {
        var cumulative = 0.0
        return trades.asSequence()
            .filter { it.closedAtEpochMillis != null || it.exitPrice != null }
            .sortedWith(compareBy<TradeRecord>({ it.closedAtEpochMillis ?: it.openedAtEpochMillis }, { it.id }))
            .mapNotNull { TradeRiskCalculator.calculate(it).realizedR }
            .map { realizedR ->
                cumulative += realizedR
                cumulative
            }
            .toList()
    }

    fun summarize(trades: List<TradeRecord>): TradeAnalyticsSummary {
        require(trades.map(::accountCurrencyKey).distinct().size <= 1) {
            "Trade analytics must be scoped to one account profile (or legacy alias) and P/L currency"
        }
        val unsafeUnknownMoney = trades.count { trade ->
            val key = accountCurrencyKey(trade)
            trade.profitLoss != null && (!key.hasAccountIdentity || key.profitCurrencyCode.isNullOrBlank())
        }
        val unsafeUnknownAccountRisk = trades.count { trade ->
            !accountCurrencyKey(trade).hasAccountIdentity &&
                TradeRiskCalculator.calculate(trade).realizedR != null
        }
        require(unsafeUnknownMoney <= 1 && unsafeUnknownAccountRisk <= 1) {
            "Trades with unknown account or P/L currency must not be financially or risk-aggregated"
        }
        return summarizeSingleGroup(trades)
    }

    private fun summarizeSingleGroup(trades: List<TradeRecord>): TradeAnalyticsSummary {
        val closed = trades.filter { it.closedAtEpochMillis != null || it.exitPrice != null }
        val openCount = trades.size - closed.size
        val orderedClosed = closed.sortedWith(
            compareBy<TradeRecord>({ it.closedAtEpochMillis ?: it.openedAtEpochMillis }, { it.id }),
        )
        val scored = orderedClosed.filter { it.profitLoss != null && it.profitCurrencyCode != null }
        val values = scored.mapNotNull(TradeRecord::profitLoss)
        val wins = values.count { it > 0.0 }
        val losses = values.count { it < 0.0 }
        val breakeven = values.count { it == 0.0 }
        val grossProfit = values.filter { it > 0.0 }.sum()
        val grossLoss = values.filter { it < 0.0 }.sumOf { -it }
        val netProfit = values.sum()
        val realizedRs = orderedClosed.mapNotNull { TradeRiskCalculator.calculate(it).realizedR }
        val drawdown = maximumAbsoluteDrawdown(values)
        val drawdownR = realizedRs.takeIf { it.isNotEmpty() }?.let(::maximumAbsoluteDrawdown)
        val longestLossStreak = values.takeIf { it.isNotEmpty() }?.let(::maximumConsecutiveLosses)
        return TradeAnalyticsSummary(
            openTradeCount = openCount,
            closedTradeCount = closed.size,
            scoredTradeCount = scored.size,
            unscoredClosedTradeCount = closed.count { it.profitLoss == null },
            unknownCurrencyTradeCount = closed.count { it.profitLoss != null && it.profitCurrencyCode == null },
            wins = wins,
            losses = losses,
            breakeven = breakeven,
            winRatePercent = if (values.isEmpty()) null else wins * 100.0 / values.size,
            grossProfit = grossProfit,
            grossLoss = grossLoss,
            netProfit = netProfit,
            profitFactor = if (grossLoss > 0.0) grossProfit / grossLoss else null,
            expectancyPerTrade = if (values.isEmpty()) null else netProfit / values.size,
            averageWin = if (wins == 0) null else grossProfit / wins,
            averageLoss = if (losses == 0) null else values.filter { it < 0.0 }.average(),
            maximumDrawdown = drawdown,
            riskScoredTradeCount = realizedRs.size,
            maximumDrawdownR = drawdownR,
            maximumConsecutiveLosses = longestLossStreak,
            averageRealizedR = realizedRs.takeIf { it.isNotEmpty() }?.average(),
            bestTradeProfitLoss = values.maxOrNull(),
            worstTradeProfitLoss = values.minOrNull(),
        )
    }

    private fun accountCurrencyKey(trade: TradeRecord): AccountCurrencyKey {
        val profileId = trade.accountProfileId?.trim()?.takeIf { it.isNotEmpty() }
        val legacyAlias = if (profileId == null) {
            trade.accountAlias?.trim()?.replace(Regex("\\s+"), " ")?.lowercase(Locale.ROOT)
                ?.takeIf { it.isNotEmpty() }
        } else {
            null
        }
        return AccountCurrencyKey(
            accountProfileId = profileId,
            normalizedAccountAlias = legacyAlias,
            profitCurrencyCode = trade.profitCurrencyCode,
        )
    }

    /**
     * Longest sequence of strictly negative, scored P/L outcomes in close-time order.
     * A win or breakeven resets the sequence; unknown-currency and unscored trades are excluded.
     */
    private fun maximumConsecutiveLosses(values: List<Double>): Int {
        var current = 0
        var maximum = 0
        values.forEach { value ->
            current = if (value < 0.0) current + 1 else 0
            if (current > maximum) maximum = current
        }
        return maximum
    }

    /**
     * Absolute currency drawdown from the highest cumulative recorded P/L peak.
     * Percentage drawdown is intentionally omitted because starting account balance is unknown.
     */
    private fun maximumAbsoluteDrawdown(values: List<Double>): Double {
        var equity = 0.0
        var peak = 0.0
        var maximum = 0.0
        values.forEach { value ->
            equity += value
            if (equity > peak) peak = equity
            val drawdown = peak - equity
            if (drawdown > maximum) maximum = drawdown
        }
        return maximum
    }
}
