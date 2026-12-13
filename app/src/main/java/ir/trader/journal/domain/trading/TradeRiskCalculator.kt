package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import kotlin.math.abs

data class TradeRiskMetrics(
    val stopDistance: Double?,
    val rewardDistance: Double?,
    val rewardToRisk: Double?,
    val realizedR: Double?,
    val initialRiskDistance: Double? = null,
    val floatingR: Double? = null,
)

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
        val currentStopDistance = if (validStop) abs(entry!! - stop!!) else null
        val reward = if (validTarget) abs(target!! - entry!!) else null
        val initialEntry = trade.initialEntryPrice.takeIf { it.isFinite() && it > 0.0 }
        val initialStop = trade.initialStopLoss?.takeIf { it.isFinite() && it > 0.0 }
        val validInitialStop = initialEntry != null && initialStop != null && when (trade.initialDirection) {
            TradeDirection.BUY -> initialStop < initialEntry
            TradeDirection.SELL -> initialStop > initialEntry
        }
        val initialRisk = if (validInitialStop) abs(initialEntry!! - initialStop!!) else null
        val exit = trade.exitPrice?.takeIf { it.isFinite() && it > 0.0 }
        val realized = if (initialRisk != null && initialEntry != null && exit != null) {
            signedMove(trade.initialDirection, initialEntry, exit)
                .div(initialRisk)
                .takeIf { it.isFinite() }
        } else {
            null
        }
        val mark = trade.manualCurrentPrice?.takeIf { it.isFinite() && it > 0.0 }
        val floating = if (
            trade.closedAtEpochMillis == null &&
            trade.exitPrice == null &&
            initialRisk != null &&
            initialEntry != null &&
            mark != null
        ) {
            signedMove(trade.initialDirection, initialEntry, mark)
                .div(initialRisk)
                .takeIf { it.isFinite() }
        } else {
            null
        }

        return TradeRiskMetrics(
            stopDistance = currentStopDistance,
            rewardDistance = reward,
            rewardToRisk = if (currentStopDistance != null && reward != null) reward / currentStopDistance else null,
            realizedR = realized,
            initialRiskDistance = initialRisk,
            floatingR = floating,
        )
    }

    private fun signedMove(direction: TradeDirection, entry: Double, price: Double): Double =
        when (direction) {
            TradeDirection.BUY -> price - entry
            TradeDirection.SELL -> entry - price
        }
}
