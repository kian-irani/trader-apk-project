package ir.trader.journal.ui.trading

import ir.trader.journal.domain.model.TradeRecord

/**
 * The single active Trade Edit dialog target owned by the TradingScreen host.
 * A closed-trade editor and an open-position manual mark cannot be active together.
 */
internal sealed interface TradeEditDialogHostTarget {
    val trade: TradeRecord

    data class ClosedTradeEditor(override val trade: TradeRecord) : TradeEditDialogHostTarget

    data class ManualMarkEditor(override val trade: TradeRecord) : TradeEditDialogHostTarget
}

/**
 * Immutable host state for Trade Edit dialogs.
 *
 * The guards mirror the Trading history contract: a trade is closed when either its close
 * timestamp or exit price is present; manual marks are available only while both are absent.
 */
internal data class TradeEditDialogHostState(
    val activeTarget: TradeEditDialogHostTarget? = null,
) {
    fun showClosedTrade(trade: TradeRecord): TradeEditDialogHostState =
        if (trade.closedAtEpochMillis != null || trade.exitPrice != null) {
            copy(activeTarget = TradeEditDialogHostTarget.ClosedTradeEditor(trade))
        } else {
            this
        }

    fun showManualMark(trade: TradeRecord): TradeEditDialogHostState =
        if (trade.closedAtEpochMillis == null && trade.exitPrice == null) {
            copy(activeTarget = TradeEditDialogHostTarget.ManualMarkEditor(trade))
        } else {
            this
        }

    fun dismiss(): TradeEditDialogHostState = copy(activeTarget = null)
}
