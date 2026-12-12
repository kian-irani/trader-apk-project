package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeFilterCriteria
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.search.PersianTextNormalizer
import ir.trader.journal.domain.sessions.MarketSessionClock
import java.time.Instant
import java.time.ZoneId

/** Local-only journal filtering. It deliberately never searches broker account tickets or inbox text. */
object TradeFilterEngine {
    fun filter(
        trades: List<TradeRecord>,
        setups: List<TradeSetup>,
        criteria: TradeFilterCriteria,
        timezoneId: String,
    ): List<TradeRecord> {
        if (criteria.isEmpty) return trades
        val zone = ZoneId.of(timezoneId)
        val setupNames = setups.associate { it.id to it.name }
        return trades.filter { trade ->
            matchesText(criteria.query, trade, setupNames[trade.setupId]) &&
                matchesText(criteria.symbol, trade, null, symbolOnly = true) { trade.symbol } &&
                matchesText(criteria.accountAlias, trade, null, accountOnly = true) { trade.accountAlias.orEmpty() } &&
                (criteria.setupId == null || trade.setupId == criteria.setupId) &&
                (criteria.sessionId == null || matchesSession(trade, criteria.sessionId)) &&
                matchesDateRange(trade, criteria, zone)
        }
    }

    private fun matchesText(
        query: String,
        trade: TradeRecord,
        setupName: String?,
        symbolOnly: Boolean = false,
        accountOnly: Boolean = false,
        value: () -> String = { "" },
    ): Boolean {
        if (query.isBlank()) return true
        if (symbolOnly || accountOnly) return PersianTextNormalizer.matches(query, value())
        val plainNotes = TradeNotesCodec.decode(trade.notes).first
        return PersianTextNormalizer.matches(
            query,
            trade.symbol,
            plainNotes,
            trade.accountAlias,
            setupName,
            trade.setupRuleTitles.values.joinToString(" "),
            trade.mistakeTags.joinToString(" "),
            trade.direction.name,
        )
    }

    private fun matchesDateRange(
        trade: TradeRecord,
        criteria: TradeFilterCriteria,
        zone: ZoneId,
    ): Boolean {
        if (criteria.fromEpochDay == null && criteria.toEpochDay == null) return true
        val timestamp = trade.closedAtEpochMillis ?: trade.openedAtEpochMillis
        val date = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val epochDay = date.toEpochDay()
        return (criteria.fromEpochDay == null || epochDay >= criteria.fromEpochDay) &&
            (criteria.toEpochDay == null || epochDay <= criteria.toEpochDay)
    }

    private fun matchesSession(trade: TradeRecord, sessionId: String): Boolean {
        if (trade.closedAtEpochMillis == null && trade.exitPrice == null) return false
        val session = MarketSessionClock.defaultSessions.singleOrNull { it.id == sessionId } ?: return false
        val timestamp = trade.closedAtEpochMillis ?: trade.openedAtEpochMillis
        val local = Instant.ofEpochMilli(timestamp).atZone(session.zone)
        val time = local.toLocalTime()
        return local.dayOfWeek in session.tradingDays &&
            !time.isBefore(session.open) && time.isBefore(session.close)
    }
}
