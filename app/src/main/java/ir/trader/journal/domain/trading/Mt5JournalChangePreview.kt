package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import java.util.Currency
import java.util.Locale
import kotlin.math.abs

enum class Mt5JournalField { EXIT_PRICE, CLOSED_AT, PROFIT_LOSS, PROFIT_CURRENCY, STOP_LOSS, TAKE_PROFIT }
data class Mt5FieldChange(val field: Mt5JournalField, val before: String?, val after: String?, val applicable: Boolean)
enum class Mt5PreviewBlock { NOT_A_CLOSE_CANDIDATE, UNSUPPORTED_EVENT, EVENT_MISMATCH, MISSING_DEAL_PRICE }

sealed interface Mt5JournalChangePreview {
    data class Ready(val tradeId: String, val changes: List<Mt5FieldChange>) : Mt5JournalChangePreview
    data class Blocked(val reason: Mt5PreviewBlock) : Mt5JournalChangePreview
}

sealed interface Mt5FieldDecision {
    data object Approve : Mt5FieldDecision
    data object Reject : Mt5FieldDecision
    data class Edit(val value: String) : Mt5FieldDecision
}

sealed interface Mt5ApplyResult {
    data class Applied(val trade: TradeRecord) : Mt5ApplyResult
    data object NothingApproved : Mt5ApplyResult
    data class Invalid(val message: String) : Mt5ApplyResult
}

/**
 * Builds a user-reviewable diff. The builder never writes data. Applying approved values creates
 * one validated TradeRecord copy; SL/TP changes remain history-only until a compatible migration.
 */
object Mt5JournalChangePreviewBuilder {
    private const val VOLUME_EPSILON = 0.00000001

    fun build(
        trade: TradeRecord,
        event: Mt5NotificationEvent,
        pending: Mt5PendingNotification,
    ): Mt5JournalChangePreview {
        if (!matchesPending(event, pending)) return Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.EVENT_MISMATCH)
        return when (event.eventKind) {
            Mt5EventKind.DEAL -> {
                val dealPrice = event.dealPrice
                    ?.takeIf { it.isFinite() && it > 0.0 }
                    ?: return Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.MISSING_DEAL_PRICE)
                dealPreview(trade, pending, dealPrice, event.profit, event.profitCurrency)
            }
            Mt5EventKind.POSITION_MODIFIED -> {
                if (!validLevelChange(event.updatedStopLoss) || !validLevelChange(event.updatedTakeProfit)) {
                    return Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.UNSUPPORTED_EVENT)
                }
                val changes = buildList {
                    levelRow(Mt5JournalField.STOP_LOSS, trade.stopLoss, event.updatedStopLoss)?.let(::add)
                    levelRow(Mt5JournalField.TAKE_PROFIT, trade.takeProfit, event.updatedTakeProfit)?.let(::add)
                }
                if (changes.isEmpty()) Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.UNSUPPORTED_EVENT)
                else Mt5JournalChangePreview.Ready(trade.id, changes)
            }
            Mt5EventKind.ORDER -> Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.UNSUPPORTED_EVENT)
        }
    }

    /** Inbox-only close preview; import remains subject to the repository transaction boundary. */
    fun build(trade: TradeRecord, pending: Mt5PendingNotification): Mt5JournalChangePreview {
        if (pending.eventKind != Mt5EventKind.DEAL) {
            return Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.UNSUPPORTED_EVENT)
        }
        val price = pending.price?.takeIf { it.isFinite() && it > 0.0 }
            ?: return Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.MISSING_DEAL_PRICE)
        return dealPreview(trade, pending, price, pending.profit, pending.profitCurrency)
    }

    private fun matchesPending(event: Mt5NotificationEvent, pending: Mt5PendingNotification): Boolean =
        event.accountTicket == pending.accountTicket &&
            event.eventKind == pending.eventKind &&
            event.referenceTicket == pending.referenceTicket &&
            event.side == pending.side &&
            event.symbol.equals(pending.symbol, ignoreCase = true) &&
            abs(event.volume - pending.volume) <= VOLUME_EPSILON &&
            event.postedAtEpochMillis == pending.postedAtEpochMillis &&
            event.profit == pending.profit &&
            event.profitCurrency == pending.profitCurrency &&
            (event.eventKind != Mt5EventKind.DEAL ||
                (event.price != null && pending.price != null &&
                    abs(event.price - pending.price) <= VOLUME_EPSILON))

    private fun dealPreview(
        trade: TradeRecord,
        pending: Mt5PendingNotification,
        dealPrice: Double,
        profit: Double?,
        profitCurrency: String?,
    ): Mt5JournalChangePreview {
        if (!dealPrice.isFinite() || dealPrice <= 0.0 ||
            pending.postedAtEpochMillis <= 0L ||
            filterMt5CloseCandidates(pending, listOf(trade)).isEmpty()
        ) return Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.NOT_A_CLOSE_CANDIDATE)

        val expectedCloseSide = if (trade.direction == TradeDirection.BUY) Mt5TradeSide.SELL else Mt5TradeSide.BUY
        if (pending.side != expectedCloseSide) return Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.NOT_A_CLOSE_CANDIDATE)

        val changes = mutableListOf(
            Mt5FieldChange(Mt5JournalField.EXIT_PRICE, trade.exitPrice?.toString(), dealPrice.toString(), true),
            Mt5FieldChange(Mt5JournalField.CLOSED_AT, trade.closedAtEpochMillis?.toString(), pending.postedAtEpochMillis.toString(), true),
        )
        if (profit != null && profit.isFinite() && profitCurrency != null &&
            runCatching { Currency.getInstance(profitCurrency).currencyCode }.getOrNull() == profitCurrency.uppercase(Locale.ROOT)
        ) {
            changes += Mt5FieldChange(Mt5JournalField.PROFIT_LOSS, trade.profitLoss?.toString(), profit.toString(), true)
            changes += Mt5FieldChange(Mt5JournalField.PROFIT_CURRENCY, trade.profitCurrencyCode, profitCurrency.uppercase(Locale.ROOT), true)
        }
        return Mt5JournalChangePreview.Ready(trade.id, changes)
    }

    fun apply(
        trade: TradeRecord,
        preview: Mt5JournalChangePreview.Ready,
        decisions: Map<Mt5JournalField, Mt5FieldDecision>,
        nowEpochMillis: Long,
    ): Mt5ApplyResult {
        if (preview.tradeId != trade.id) return Mt5ApplyResult.Invalid("trade mismatch")
        val accepted = preview.changes.filter(Mt5FieldChange::applicable).mapNotNull { change ->
            when (val decision = decisions[change.field]) {
                null, Mt5FieldDecision.Reject -> null
                Mt5FieldDecision.Approve -> change.field to change.after
                is Mt5FieldDecision.Edit -> change.field to decision.value.trim()
            }
        }.toMap()
        if (accepted.isEmpty()) return Mt5ApplyResult.NothingApproved
        if (accepted.containsKey(Mt5JournalField.PROFIT_LOSS) != accepted.containsKey(Mt5JournalField.PROFIT_CURRENCY)) {
            return Mt5ApplyResult.Invalid("profit and currency must be approved together")
        }

        return try {
            val exitPrice = accepted[Mt5JournalField.EXIT_PRICE]?.toDoubleOrNull()
                ?.takeIf { it.isFinite() && it > 0.0 }
            val closedAt = accepted[Mt5JournalField.CLOSED_AT]?.toLongOrNull()
                ?.takeIf { it > 0L }
            val profitLoss = accepted[Mt5JournalField.PROFIT_LOSS]?.toDoubleOrNull()
                ?.takeIf(Double::isFinite)
            val currency = accepted[Mt5JournalField.PROFIT_CURRENCY]?.uppercase(Locale.ROOT)
                ?.takeIf { runCatching { Currency.getInstance(it) }.isSuccess }

            if (accepted.containsKey(Mt5JournalField.EXIT_PRICE) && exitPrice == null) {
                return Mt5ApplyResult.Invalid("invalid exit price")
            }
            if (accepted.containsKey(Mt5JournalField.CLOSED_AT) &&
                (closedAt == null || closedAt < trade.openedAtEpochMillis)
            ) return Mt5ApplyResult.Invalid("invalid close time")
            if (accepted.containsKey(Mt5JournalField.PROFIT_LOSS) && profitLoss == null) {
                return Mt5ApplyResult.Invalid("invalid profit/loss")
            }
            if (accepted.containsKey(Mt5JournalField.PROFIT_CURRENCY) && currency == null) {
                return Mt5ApplyResult.Invalid("invalid profit currency")
            }

            var updated = trade
            if (accepted.containsKey(Mt5JournalField.EXIT_PRICE)) updated = updated.copy(exitPrice = exitPrice)
            if (accepted.containsKey(Mt5JournalField.CLOSED_AT)) updated = updated.copy(closedAtEpochMillis = closedAt)
            if (accepted.containsKey(Mt5JournalField.PROFIT_LOSS)) updated = updated.copy(profitLoss = profitLoss)
            if (accepted.containsKey(Mt5JournalField.PROFIT_CURRENCY)) updated = updated.copy(profitCurrencyCode = currency)
            Mt5ApplyResult.Applied(
                updated.copy(updatedAtEpochMillis = maxOf(nowEpochMillis, trade.updatedAtEpochMillis)),
            )
        } catch (e: IllegalArgumentException) {
            Mt5ApplyResult.Invalid(e.message ?: "invalid value")
        }
    }

    private fun validLevelChange(change: Mt5LevelChange): Boolean =
        change !is Mt5LevelChange.Set || (change.price.isFinite() && change.price > 0.0)

    private fun levelRow(field: Mt5JournalField, current: Double?, change: Mt5LevelChange): Mt5FieldChange? =
        when (change) {
            Mt5LevelChange.Unspecified -> null
            Mt5LevelChange.Removed -> Mt5FieldChange(field, current?.toString(), null, applicable = false)
            is Mt5LevelChange.Set -> Mt5FieldChange(field, current?.toString(), change.price.toString(), applicable = false)
        }
}
