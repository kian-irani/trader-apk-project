package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeRecord

/**
 * Deterministic analytics over user-recorded closed trades.
 *
 * Monetary metrics use only explicit TradeRecord.profitLoss values. No account balance,
 * contract size, tick value, leverage or broker metadata is inferred. Callers must scope input
 * to one account/reporting currency because TradeRecord does not yet persist currency metadata.
 */
data class TradeAnalyticsSummary(
    val openTradeCount: Int,
    val closedTradeCount: Int,
    val scoredTradeCount: Int,
    val unscoredClosedTradeCount: Int,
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
    val averageRealizedR: Double?,
    val bestTradeProfitLoss: Double?,
    val worstTradeProfitLoss: Double?,
)

object TradeAnalytics {
    fun summarize(trades: List<TradeRecord>): TradeAnalyticsSummary {
        val closed = trades.filter { it.closedAtEpochMillis != null || it.exitPrice != null }
        val openCount = trades.size - closed.size
        val scored = closed.filter { it.profitLoss != null }
            .sortedBy { it.closedAtEpochMillis ?: it.openedAtEpochMillis }
        val values = scored.mapNotNull(TradeRecord::profitLoss)
        val wins = values.count { it > 0.0 }
        val losses = values.count { it < 0.0 }
        val breakeven = values.count { it == 0.0 }
        val grossProfit = values.filter { it > 0.0 }.sum()
        val grossLoss = values.filter { it < 0.0 }.sumOf { -it }
        val netProfit = values.sum()
        val realizedRs = scored.mapNotNull { TradeRiskCalculator.calculate(it).realizedR }
        val drawdown = maximumAbsoluteDrawdown(values)
        return TradeAnalyticsSummary(
            openTradeCount = openCount,
            closedTradeCount = closed.size,
            scoredTradeCount = scored.size,
            unscoredClosedTradeCount = closed.size - scored.size,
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
            averageRealizedR = realizedRs.takeIf { it.isNotEmpty() }?.average(),
            bestTradeProfitLoss = values.maxOrNull(),
            worstTradeProfitLoss = values.minOrNull(),
        )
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
