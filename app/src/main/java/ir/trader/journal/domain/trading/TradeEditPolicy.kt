package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeEditHistory
import ir.trader.journal.domain.model.TradeRecord

object TradeEditPolicy {
    /**
     * Applies an explicit edit to a closed trade while preserving the original risk baseline.
     * The caller persists the returned trade and history entry in one database transaction.
     */
    fun applyClosedTradeEdit(
        current: TradeRecord,
        proposed: TradeRecord,
        revision: Long,
        editedAtEpochMillis: Long,
    ): Pair<TradeRecord, TradeEditHistory> {
        require(current.closedAtEpochMillis != null || current.exitPrice != null) {
            "Only a closed trade can be edited through the audit-history flow"
        }
        require(proposed.closedAtEpochMillis != null || proposed.exitPrice != null) {
            "A closed trade edit must remain closed"
        }
        require(current.id == proposed.id) { "Trade identity cannot change during an edit" }
        require(current.createdAtEpochMillis == proposed.createdAtEpochMillis) {
            "Original creation time cannot change during an edit"
        }
        require(revision > 0L && editedAtEpochMillis > 0L)
        require(current.updatedAtEpochMillis < Long.MAX_VALUE) { "Trade revision timestamp is exhausted" }

        val updated = proposed.copy(
            initialEntryPrice = current.initialEntryPrice,
            initialDirection = current.initialDirection,
            initialStopLoss = current.initialStopLoss,
            manualCurrentPrice = null,
            manualCurrentPriceUpdatedAtEpochMillis = null,
            updatedAtEpochMillis = maxOf(editedAtEpochMillis, current.updatedAtEpochMillis + 1L),
        )
        return updated to TradeEditHistory(
            tradeId = current.id,
            revision = revision,
            editedAtEpochMillis = editedAtEpochMillis,
            before = current,
            after = updated,
        )
    }
}
