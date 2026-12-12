package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Mt5TradeMatcherTest {
    private val posted = 1_800_000_000_000L
    private fun deal(account: String = "123456", ticket: String = "0987", related: String? = null) =
        Mt5NotificationParser.parse(
            "'$account': deal #$ticket sell 0.10 XAUUSD at 2650.50 done" +
                (related?.let { ", based on order #$it" } ?: ""),
            posted,
        )!!

    @Test fun exactMatchUsesAccountAndDealTicketWithoutDroppingLeadingZeros() {
        val result = Mt5TradeMatcher.match(deal(), listOf(
            Mt5TradeIdentity("short", "123456", dealTickets = setOf("987")),
            Mt5TradeIdentity("exact", "123456", dealTickets = setOf("0987")),
        ))
        assertEquals(Mt5MatchResult.Exact("exact", Mt5MatchKey.DEAL_TICKET), result)
    }

    @Test fun sameTicketOnAnotherAccountNeverMatches() {
        assertTrue(Mt5TradeMatcher.match(
            deal(), listOf(Mt5TradeIdentity("other", "654321", dealTickets = setOf("0987"))),
        ) is Mt5MatchResult.NoMatch)
    }

    @Test fun knownDifferentServersNeverMatch() {
        val result = Mt5TradeMatcher.match(
            deal(),
            listOf(Mt5TradeIdentity("other-server", "123456", server = "Demo-2", dealTickets = setOf("0987"))),
            eventServer = "Live-1",
        )
        assertTrue(result is Mt5MatchResult.NoMatch)
    }

    @Test fun missingServerOnEitherSideDoesNotInventAnIdentityField() {
        val result = Mt5TradeMatcher.match(
            deal(),
            listOf(Mt5TradeIdentity("known", "123456", server = "Demo-2", dealTickets = setOf("0987"))),
        )
        assertEquals(Mt5MatchResult.Exact("known", Mt5MatchKey.DEAL_TICKET), result)
    }

    @Test fun relatedOrderTicketCanLinkADealToAnExplicitOrderIdentity() {
        val result = Mt5TradeMatcher.match(
            deal(ticket = "555", related = "111"),
            listOf(Mt5TradeIdentity("t1", "123456", orderTickets = setOf("111"))),
        )
        assertEquals(Mt5MatchResult.Exact("t1", Mt5MatchKey.RELATED_ORDER_TICKET), result)
    }

    @Test fun multipleTradesSharingOneTicketAreAmbiguousAndSorted() {
        val result = Mt5TradeMatcher.match(deal(), listOf(
            Mt5TradeIdentity("z", "123456", dealTickets = setOf("0987")),
            Mt5TradeIdentity("m", "123456", dealTickets = setOf("0987")),
        ))
        assertEquals(Mt5MatchResult.Ambiguous(listOf("m", "z")), result)
    }

    @Test fun symbolSideAndVolumeAreHintsOnly() {
        val trade = TradeRecord(
            id = "manual", symbol = "XAUUSD", direction = TradeDirection.SELL, entryPrice = 2700.0,
            volume = 0.1, openedAtEpochMillis = 1_700_000_000_000L,
        )
        assertEquals(
            Mt5MatchResult.NoMatch(listOf("manual")),
            Mt5TradeMatcher.match(deal(), emptyList(), listOf(trade)),
        )
    }

    @Test fun replayedEventProducesTheSamePureResult() {
        val identities = listOf(Mt5TradeIdentity("t", "123456", dealTickets = setOf("0987")))
        assertEquals(Mt5TradeMatcher.match(deal(), identities), Mt5TradeMatcher.match(deal(), identities))
    }
}
