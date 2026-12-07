package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord

data class TradeRiskMetrics(val stopDistance: Double?, val rewardDistance: Double?, val rewardToRisk: Double?, val realizedR: Double?)

object TradeRiskCalculator {
    fun calculate(trade: TradeRecord): TradeRiskMetrics {
        val risk = trade.stopLoss?.let { kotlin.math.abs(trade.entryPrice - it) }?.takeIf { it.isFinite() && it > 0.0 }
        val reward = trade.takeProfit?.let { kotlin.math.abs(it - trade.entryPrice) }?.takeIf { it.isFinite() && it > 0.0 }
        val realized = if (risk != null && trade.exitPrice != null) {
            val move = when (trade.direction) {
                TradeDirection.BUY -> trade.exitPrice - trade.entryPrice
                TradeDirection.SELL -> trade.entryPrice - trade.exitPrice
            }
            (move / risk).takeIf { it.isFinite() }
        } else null
        return TradeRiskMetrics(risk, reward, if (risk != null && reward != null) reward / risk else null, realized)
    }
}
