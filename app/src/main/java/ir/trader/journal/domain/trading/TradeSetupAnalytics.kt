package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup

data class TradeSetupSummary(
    val setupId: String,
    val setupName: String,
    val closedTradeCount: Int,
    val incompleteChecklistTradeCount: Int,
    val scoredTradeCount: Int,
    val wins: Int,
    val winRatePercent: Double?,
    val averageRealizedR: Double?,
)

/**
 * Setup statistics use only closed trades with a valid initial stop and a recorded exit.
 * R is a price-movement ratio; no P/L currency is combined or converted.
 */
object TradeSetupAnalytics {
    fun summarize(
        trades: List<TradeRecord>,
        setups: List<TradeSetup>,
    ): List<TradeSetupSummary> {
        val bySetup = trades.filter { it.setupId != null }.groupBy { it.setupId }
        return setups.map { setup ->
            val linkedTrades = bySetup[setup.id].orEmpty()
            val closed = linkedTrades.filter { it.closedAtEpochMillis != null || it.exitPrice != null }
            val incompleteChecklistCount = linkedTrades.count { trade ->
                trade.setupRuleTitles.isNotEmpty() &&
                    trade.setupChecklist.values.count { checked -> checked } < trade.setupRuleTitles.size
            }
            val realizedR = closed.mapNotNull { TradeRiskCalculator.calculate(it).realizedR }
            val wins = realizedR.count { it > 0.0 }
            TradeSetupSummary(
                setupId = setup.id,
                setupName = setup.name,
                closedTradeCount = closed.size,
                incompleteChecklistTradeCount = incompleteChecklistCount,
                scoredTradeCount = realizedR.size,
                wins = wins,
                winRatePercent = if (realizedR.isEmpty()) null else wins * 100.0 / realizedR.size,
                averageRealizedR = realizedR.takeIf { it.isNotEmpty() }?.average(),
            )
        }
    }
}
