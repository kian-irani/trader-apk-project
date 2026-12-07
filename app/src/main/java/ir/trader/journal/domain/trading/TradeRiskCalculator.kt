package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord

data class TradeRiskMetrics(val stopDistance: Double?, val rewardDistance: Double?, val rewardToRisk: Double?, val realizedR: Double?)

object TradeRiskCalculator {
    fun calculate(trade: TradeRecord): TradeRiskMetrics {
        val entry = trade.entryPrice.takeIf { it.isFinite() && it > 0.0 }
        val stop = trade.stopLoss?.takeIf { it.isFinite() && it > 0.0 }
        val target = trade.takeProfit?.takeIf { it.isFinite() && it > 0.0 }
        val validStop = entry != null && stop != null && when (trade.direction) {
            TradeDirection.BUY -> stop < entry
            TradeDirection.SELL -> stop > entry
        }
        val validTarget = entry != null && target != null && when (trade.direction) {
            TradeDirection.BUY -> target > entry
            TradeDirection.SELL -> target < entry
        }
        val risk = if (validStop) kotlin.math.abs(entry!! - stop!!) else null
        val reward = if (validTarget) kotlin.math.abs(target!! - entry!!) else null
        val exit = trade.exitPrice?.takeIf { it.isFinite() && it > 0.0 }
        val realized = if (risk != null && entry != null && exit != null) {
            val move = when (trade.direction) {
                TradeDirection.BUY -> exit - entry
                TradeDirection.SELL -> entry - exit
            }
            (move / risk).takeIf { it.isFinite() }
        } else null
        return TradeRiskMetrics(risk, reward, if (risk != null && reward != null) reward / risk else null, realized)
    }
}
