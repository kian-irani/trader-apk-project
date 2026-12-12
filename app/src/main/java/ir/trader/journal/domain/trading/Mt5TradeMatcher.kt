package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import kotlin.math.abs

/** Ticket identity already known for one journal trade. Tickets remain Strings to preserve leading zeroes. */
data class Mt5TradeIdentity(
    val tradeId: String,
    val accountTicket: String,
    /** Source-backed server name; null when the source did not provide one. */
    val server: String? = null,
    val positionTicket: String? = null,
    val orderTickets: Set<String> = emptySet(),
    val dealTickets: Set<String> = emptySet(),
)

enum class Mt5MatchRejection { INVALID_ACCOUNT, NO_IDENTITY_TICKET }

sealed interface Mt5MatchResult {
    data class Exact(val tradeId: String, val matchedBy: Mt5MatchKey) : Mt5MatchResult
    data class Ambiguous(val tradeIds: List<String>) : Mt5MatchResult
    /** Hints are display-only; they must never be applied as an automatic match. */
    data class NoMatch(val hintTradeIds: List<String>) : Mt5MatchResult
    data class Rejected(val reason: Mt5MatchRejection) : Mt5MatchResult
}

enum class Mt5MatchKey { POSITION_TICKET, ORDER_TICKET, DEAL_TICKET, RELATED_ORDER_TICKET }

/**
 * Identity-first matcher. Account and a source-backed ticket are mandatory for an exact result.
 * Server names are compared only when both the event and stored identity provide them.
 */
object Mt5TradeMatcher {
    private val accountPattern = Regex("[0-9]{1,32}")
    private const val VOLUME_EPSILON = 0.00000001

    fun match(
        event: Mt5NotificationEvent,
        identities: List<Mt5TradeIdentity>,
        hintTrades: List<TradeRecord> = emptyList(),
        eventServer: String? = null,
    ): Mt5MatchResult {
        if (!accountPattern.matches(event.accountTicket)) {
            return Mt5MatchResult.Rejected(Mt5MatchRejection.INVALID_ACCOUNT)
        }
        val keys = eventKeys(event)
        if (keys.isEmpty()) return Mt5MatchResult.NoMatch(hints(event, hintTrades))

        val sameAccount = identities.filter { identity ->
            identity.accountTicket == event.accountTicket &&
                (eventServer == null || identity.server == null ||
                    identity.server.normalizedServer() == eventServer.normalizedServer())
        }
        // A higher-priority key that collides is ambiguous; do not fall through to weaker keys.
        for ((key, ticket) in keys) {
            val ids = sameAccount
                .filter { it.hasTicket(key, ticket) }
                .map(Mt5TradeIdentity::tradeId)
                .distinct()
            when {
                ids.size == 1 -> return Mt5MatchResult.Exact(ids.single(), key)
                ids.size > 1 -> return Mt5MatchResult.Ambiguous(ids.sorted())
            }
        }
        return Mt5MatchResult.NoMatch(hints(event, hintTrades))
    }

    private fun String.normalizedServer(): String = trim().lowercase()

    private fun eventKeys(event: Mt5NotificationEvent): List<Pair<Mt5MatchKey, String>> = buildList {
        event.positionTicket?.takeIf(String::isNotBlank)?.let { add(Mt5MatchKey.POSITION_TICKET to it) }
        when (event.eventKind) {
            Mt5EventKind.ORDER -> (event.orderTicket ?: event.referenceTicket)
                .takeIf(String::isNotBlank)?.let { add(Mt5MatchKey.ORDER_TICKET to it) }
            Mt5EventKind.DEAL -> {
                (event.dealTicket ?: event.referenceTicket)
                    .takeIf(String::isNotBlank)?.let { add(Mt5MatchKey.DEAL_TICKET to it) }
                event.relatedOrderTicket?.takeIf(String::isNotBlank)
                    ?.let { add(Mt5MatchKey.RELATED_ORDER_TICKET to it) }
            }
            Mt5EventKind.POSITION_MODIFIED -> Unit
        }
    }

    private fun Mt5TradeIdentity.hasTicket(key: Mt5MatchKey, ticket: String): Boolean = when (key) {
        Mt5MatchKey.POSITION_TICKET -> positionTicket == ticket
        Mt5MatchKey.ORDER_TICKET, Mt5MatchKey.RELATED_ORDER_TICKET -> ticket in orderTickets
        Mt5MatchKey.DEAL_TICKET -> ticket in dealTickets
    }

    private fun hints(event: Mt5NotificationEvent, trades: List<TradeRecord>): List<String> {
        val direction = if (event.side == Mt5TradeSide.BUY) TradeDirection.BUY else TradeDirection.SELL
        return trades.filter { trade ->
            trade.exitPrice == null && trade.closedAtEpochMillis == null &&
                trade.symbol.equals(event.symbol, ignoreCase = true) &&
                trade.direction == direction &&
                (trade.mt5AccountTicket == null || trade.mt5AccountTicket == event.accountTicket) &&
                trade.volume?.let { it.isFinite() && abs(it - event.volume) <= VOLUME_EPSILON } == true
        }.map(TradeRecord::id).distinct().sorted()
    }
}
