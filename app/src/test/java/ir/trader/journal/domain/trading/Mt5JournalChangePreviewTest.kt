package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Mt5JournalChangePreviewTest {
    private val posted = 1_800_000_000_000L
    private val trade = TradeRecord(
        id = "t1", symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2600.0,
        volume = 0.1, openedAtEpochMillis = 1_700_000_000_000L, mt5AccountTicket = "123456",
    )
    private val event = Mt5NotificationParser.parse(
        "'123456': deal #987 sell 0.10 XAUUSD at 2650.50 done profit: 50.00 USD", posted,
    )!!
    private val pending = Mt5PendingNotification(
        id = "p1", accountTicket = event.accountTicket, eventKind = event.eventKind,
        referenceTicket = event.referenceTicket, side = event.side, volume = event.volume, symbol = event.symbol,
        price = event.price, stopLoss = null, takeProfit = null, profit = event.profit,
        profitCurrency = event.profitCurrency, postedAtEpochMillis = posted, capturedAtEpochMillis = posted + 1,
        reviewed = false,
    )

    private fun ready() = Mt5JournalChangePreviewBuilder.build(trade, event, pending) as Mt5JournalChangePreview.Ready

    @Test fun nothingChangesUntilTheUserApproves() {
        assertEquals(
            Mt5ApplyResult.NothingApproved,
            Mt5JournalChangePreviewBuilder.apply(trade, ready(), emptyMap(), posted),
        )
    }

    @Test fun approvedFieldsApplyAsOneValidatedCopy() {
        val decisions = mapOf(
            Mt5JournalField.EXIT_PRICE to Mt5FieldDecision.Approve,
            Mt5JournalField.CLOSED_AT to Mt5FieldDecision.Approve,
            Mt5JournalField.PROFIT_LOSS to Mt5FieldDecision.Reject,
        )
        val result = Mt5JournalChangePreviewBuilder.apply(trade, ready(), decisions, posted) as Mt5ApplyResult.Applied
        assertEquals(2650.50, result.trade.exitPrice!!, 0.0)
        assertEquals(posted, result.trade.closedAtEpochMillis)
        assertNull(result.trade.profitLoss)
    }

    @Test fun mismatchedInboxEventCannotBeCombinedWithAnotherEvent() {
        val other = pending.copy(referenceTicket = "different-ticket")
        assertEquals(
            Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.EVENT_MISMATCH),
            Mt5JournalChangePreviewBuilder.build(trade, event, other),
        )
    }

    @Test fun sideMismatchAndVolumeMismatchCannotPreviewAFullClose() {
        val wrongSide = pending.copy(side = Mt5TradeSide.BUY)
        assertEquals(
            Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.EVENT_MISMATCH),
            Mt5JournalChangePreviewBuilder.build(trade, event, wrongSide),
        )
        val bigger = trade.copy(volume = 0.2)
        assertEquals(
            Mt5JournalChangePreview.Blocked(Mt5PreviewBlock.NOT_A_CLOSE_CANDIDATE),
            Mt5JournalChangePreviewBuilder.build(bigger, event, pending),
        )
    }

    @Test fun profitAndCurrencyMustBeApprovedTogether() {
        val decisions = mapOf(Mt5JournalField.PROFIT_LOSS to Mt5FieldDecision.Approve)
        assertTrue(Mt5JournalChangePreviewBuilder.apply(trade, ready(), decisions, posted) is Mt5ApplyResult.Invalid)
    }

    @Test fun invalidEditRejectsTheWholeApply() {
        val decisions = mapOf(
            Mt5JournalField.EXIT_PRICE to Mt5FieldDecision.Approve,
            Mt5JournalField.PROFIT_LOSS to Mt5FieldDecision.Edit("not-a-number"),
            Mt5JournalField.PROFIT_CURRENCY to Mt5FieldDecision.Approve,
        )
        assertTrue(Mt5JournalChangePreviewBuilder.apply(trade, ready(), decisions, posted) is Mt5ApplyResult.Invalid)
    }

    @Test fun positionModifiedRowsAreHistoryOnly() {
        val modified = Mt5NotificationParser.parse(
            "'123456': position buy 0.10 XAUUSD modified: sl: 2590.0 -> sl: 2595.0", posted,
        )!!
        val previewPending = pending.copy(
            eventKind = Mt5EventKind.POSITION_MODIFIED,
            referenceTicket = modified.referenceTicket,
            side = modified.side,
            volume = modified.volume,
            symbol = modified.symbol,
            price = null,
            profit = null,
            profitCurrency = null,
            postedAtEpochMillis = modified.postedAtEpochMillis,
        )
        val preview = Mt5JournalChangePreviewBuilder.build(trade, modified, previewPending) as Mt5JournalChangePreview.Ready
        assertTrue(preview.changes.none(Mt5FieldChange::applicable))
        assertEquals(
            Mt5ApplyResult.NothingApproved,
            Mt5JournalChangePreviewBuilder.apply(
                trade, preview, mapOf(Mt5JournalField.STOP_LOSS to Mt5FieldDecision.Approve), posted,
            ),
        )
    }
}
