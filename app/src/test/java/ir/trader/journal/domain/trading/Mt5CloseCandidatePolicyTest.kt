package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Assert.assertEquals
import org.junit.Test

class Mt5CloseCandidatePolicyTest {
    @Test
    fun onlyOffersOpenFullVolumeTradesBoundToTheSameAccountOrExplicitlyUnbound() {
        val event = notification()
        val candidates = filterMt5CloseCandidates(
            event,
            listOf(
                openTrade("same-account", account = "123456"),
                openTrade("unbound-manual", account = null),
                openTrade("wrong-symbol", symbol = "EURUSD", account = "123456"),
                openTrade("wrong-account", account = "654321"),
                openTrade("wrong-volume", volume = 0.2, account = "123456"),
                openTrade("closed-timestamp", closedAt = 1_750_000_000_000L, account = "123456"),
                openTrade("has-exit-price", exitPrice = 2_645.0, account = "123456"),
                openTrade("opened-after-event", openedAt = 1_900_000_000_000L, account = "123456"),
            ),
        )

        assertEquals(listOf("same-account", "unbound-manual"), candidates.map(TradeRecord::id))
    }

    @Test
    fun rejectsUnsupportedOrMalformedCloseEventsBeforeOfferingAnyCandidate() {
        val trade = openTrade("candidate", account = "123456")

        assertEquals(emptyList<TradeRecord>(), filterMt5CloseCandidates(notification(eventKind = Mt5EventKind.ORDER), listOf(trade)))
        assertEquals(emptyList<TradeRecord>(), filterMt5CloseCandidates(notification(account = "demo"), listOf(trade)))
        assertEquals(emptyList<TradeRecord>(), filterMt5CloseCandidates(notification(price = Double.NaN), listOf(trade)))
        assertEquals(emptyList<TradeRecord>(), filterMt5CloseCandidates(notification(volume = Double.POSITIVE_INFINITY), listOf(trade)))
        assertEquals(emptyList<TradeRecord>(), filterMt5CloseCandidates(notification(postedAt = 0L), listOf(trade)))
    }

    private fun notification(
        eventKind: Mt5EventKind = Mt5EventKind.DEAL,
        account: String = "123456",
        price: Double = 2_650.0,
        volume: Double = 0.1,
        postedAt: Long = 1_800_000_000_000L,
    ) = Mt5PendingNotification(
        id = "close-event",
        accountTicket = account,
        eventKind = eventKind,
        referenceTicket = "999",
        side = Mt5TradeSide.SELL,
        volume = volume,
        symbol = "XAUUSD",
        price = price,
        stopLoss = null,
        takeProfit = null,
        profit = null,
        profitCurrency = null,
        postedAtEpochMillis = postedAt,
        capturedAtEpochMillis = postedAt + 10L,
        reviewed = false,
    )

    private fun openTrade(
        id: String,
        symbol: String = "XAUUSD",
        volume: Double = 0.1,
        account: String? = "123456",
        openedAt: Long = 1_700_000_000_000L,
        closedAt: Long? = null,
        exitPrice: Double? = null,
    ) = TradeRecord(
        id = id,
        symbol = symbol,
        direction = TradeDirection.BUY,
        entryPrice = 2_600.0,
        exitPrice = exitPrice,
        volume = volume,
        openedAtEpochMillis = openedAt,
        closedAtEpochMillis = closedAt,
        mt5AccountTicket = account,
    )

    @Test
    fun keepsEveryEligibleSameSymbolPositionForExplicitUserSelection() {
        val candidates = filterMt5CloseCandidates(
            notification(),
            listOf(
                openTrade("position-1", account = "123456"),
                openTrade("position-2", account = "123456"),
            ),
        )

        // The policy returns the full candidate set; it never chooses a position implicitly.
        assertEquals(listOf("position-1", "position-2"), candidates.map(TradeRecord::id))
    }
}
