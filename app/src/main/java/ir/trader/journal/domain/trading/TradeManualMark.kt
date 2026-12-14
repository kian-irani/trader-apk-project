package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeRecord

enum class ManualMarkError { TRADE_NOT_FOUND, TRADE_CLOSED, INVALID_PRICE, NO_VALID_RISK }

sealed interface ManualMarkResult {
    data class Applied(val trade: TradeRecord) : ManualMarkResult
    data class Rejected(val error: ManualMarkError) : ManualMarkResult
}

/** Optional, user-typed price for an OPEN position. Only feeds offline floating R; no price is ever fetched or guessed. */
object TradeManualMark {
    fun set(trade: TradeRecord, price: Double, nowMillis: Long): ManualMarkResult {
        if (trade.closedAtEpochMillis != null || trade.exitPrice != null) return ManualMarkResult.Rejected(ManualMarkError.TRADE_CLOSED)
        if (!price.isFinite() || price <= 0.0 || nowMillis <= 0L) return ManualMarkResult.Rejected(ManualMarkError.INVALID_PRICE)
        val probe = runCatching { trade.copy(manualMarkPrice = price, manualMarkAtEpochMillis = nowMillis) }.getOrNull()
            ?: return ManualMarkResult.Rejected(ManualMarkError.INVALID_PRICE)
        if (TradeRiskCalculator.calculate(probe).stopDistance == null) return ManualMarkResult.Rejected(ManualMarkError.NO_VALID_RISK)
        return ManualMarkResult.Applied(probe.copy(updatedAtEpochMillis = maxOf(nowMillis, trade.updatedAtEpochMillis)))
    }

    fun clear(trade: TradeRecord): TradeRecord =
        if (trade.manualMarkPrice == null) trade else trade.copy(manualMarkPrice = null, manualMarkAtEpochMillis = null)

    fun isStale(trade: TradeRecord, nowMillis: Long, maxAgeMillis: Long): Boolean {
        val at = trade.manualMarkAtEpochMillis ?: return false
        return nowMillis - at > maxAgeMillis
    }
}
