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
            matchesFields(
                criteria.query,
                trade.symbol,
                TradeNotesCodec.decode(trade.notes).first,
                trade.accountAlias,
                setupNames[trade.setupId],
                trade.setupRuleTitles.values.joinToString(" "),
                trade.mistakeTags.joinToString(" "),
                trade.direction.name,
            ) &&
                matchesFields(criteria.symbol, trade.symbol) &&
                matchesFields(criteria.accountAlias, trade.accountAlias) &&
                (criteria.setupId == null || trade.setupId == criteria.setupId) &&
                (criteria.sessionId == null || matchesSession(trade, criteria.sessionId)) &&
                matchesDateRange(trade, criteria, zone)
        }
    }

    private fun matchesFields(query: String, vararg fields: String?): Boolean =
        query.isBlank() || PersianTextNormalizer.matches(query, *fields)

    private fun matchesDateRange(
        trade: TradeRecord,
        criteria: TradeFilterCriteria,
        zone: ZoneId,
    ): Boolean {
        if (criteria.fromEpochDay == null && criteria.toEpochDay == null) return true
        val timestamp = trade.closedAtEpochMillis ?: trade.openedAtEpochMillis
        val epochDay = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate().toEpochDay()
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
