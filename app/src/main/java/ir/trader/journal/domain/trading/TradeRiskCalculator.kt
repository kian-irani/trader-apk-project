package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord

/**
 * @property floatingR offline estimate for an OPEN position from a user-typed price; null otherwise.
 *   It is never derived from market data and must be labelled as a manual estimate in the UI.
 */
data class TradeRiskMetrics(
    val stopDistance: Double?,
    val rewardDistance: Double?,
    val rewardToRisk: Double?,
    val realizedR: Double?,
    val floatingR: Double? = null,
)

object TradeRiskCalculator {
    /** Risk basis: the stop at entry. Falls back to the current stop for legacy rows without an initial stop. */
    fun riskBasisStop(trade: TradeRecord): Double? =
        (trade.initialStopLoss ?: trade.stopLoss)?.takeIf { it.isFinite() && it > 0.0 }

    fun calculate(trade: TradeRecord): TradeRiskMetrics {
        val entry = trade.entryPrice.takeIf { it.isFinite() && it > 0.0 }
        val stop = riskBasisStop(trade)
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
        val realized = if (risk != null && entry != null && exit != null) rMultiple(trade.direction, entry, exit, risk) else null
        val isOpen = trade.closedAtEpochMillis == null && trade.exitPrice == null
        val mark = trade.manualMarkPrice?.takeIf { it.isFinite() && it > 0.0 }
        val floating = if (isOpen && risk != null && entry != null && mark != null) rMultiple(trade.direction, entry, mark, risk) else null
        return TradeRiskMetrics(risk, reward, if (risk != null && reward != null) reward / risk else null, realized, floating)
    }

    private fun rMultiple(direction: TradeDirection, entry: Double, price: Double, risk: Double): Double? {
        val move = when (direction) {
            TradeDirection.BUY -> price - entry
            TradeDirection.SELL -> entry - price
        }
        return (move / risk).takeIf { it.isFinite() }
    }
}
