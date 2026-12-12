package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.sessions.MarketSessionClock
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

/** Local-time performance cells. P/L is omitted when a row has mixed or missing currencies. */
data class TradeTimeBucket(
    val dayOfWeek: DayOfWeek,
    val hour: Int,
    val tradeCount: Int,
    val scoredCount: Int,
    val netProfitLoss: Double?,
    val profitCurrencyCode: String?,
) {
    val isEmpty: Boolean get() = tradeCount == 0
    val shouldWarnSmallSample: Boolean get() = scoredCount in 1 until MINIMUM_SAMPLE_SIZE_FOR_REPORTS
}

data class TradeSessionBreakdown(
    val sessionId: String,
    val tradeCount: Int,
    val scoredCount: Int,
    val netProfitLoss: Double?,
    val profitCurrencyCode: String?,
) {
    val shouldWarnSmallSample: Boolean get() = scoredCount in 1 until MINIMUM_SAMPLE_SIZE_FOR_REPORTS
}

/** Calendar-hour / approximate session analytics; all timestamps are converted with the supplied IANA zone. */
object TradeTimeAnalytics {
    /** Returns all 168 cells in Saturday-first order, including empty cells for a stable heatmap. */
    fun heatmap(trades: List<TradeRecord>, zoneId: ZoneId): List<TradeTimeBucket> {
        val groups = trades.filter(::isClosed).groupBy { trade ->
            Instant.ofEpochMilli(trade.closedAtEpochMillis ?: trade.openedAtEpochMillis)
                .atZone(zoneId).let { it.dayOfWeek to it.hour }
        }
        val days = listOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY)
        return days.flatMap { day -> (0..23).map { hour ->
            val rows = groups[day to hour].orEmpty()
            bucket(day, hour, rows)
        } }
    }

    /** Session assignment uses approximate built-in business windows; overlapping sessions count independently. */
    fun sessions(trades: List<TradeRecord>): List<TradeSessionBreakdown> =
        MarketSessionClock.defaultSessions.map { session ->
            val rows = trades.filter { trade ->
                if (!isClosed(trade)) return@filter false
                val local = Instant.ofEpochMilli(trade.closedAtEpochMillis ?: trade.openedAtEpochMillis)
                    .atZone(session.zone)
                local.dayOfWeek in session.tradingDays &&
                    !local.toLocalTime().isBefore(session.open) && local.toLocalTime().isBefore(session.close)
            }
            val money = comparableMoney(rows)
            TradeSessionBreakdown(session.id, rows.size, money.first, money.second, money.third)
        }

    private fun bucket(day: DayOfWeek, hour: Int, rows: List<TradeRecord>): TradeTimeBucket {
        val money = comparableMoney(rows)
        return TradeTimeBucket(day, hour, rows.size, money.first, money.second, money.third)
    }

    /** Never combines a missing or mixed currency into a fabricated total. */
    private fun comparableMoney(rows: List<TradeRecord>): Triple<Int, Double?, String?> {
        val scored = rows.filter { it.profitLoss != null && !it.profitCurrencyCode.isNullOrBlank() }
        val currencies = scored.map { it.profitCurrencyCode!!.uppercase(Locale.ROOT) }.distinct()
        if (scored.isEmpty() || currencies.size != 1) {
            return Triple(scored.size, null, currencies.singleOrNull())
        }
        return Triple(scored.size, scored.sumOf { it.profitLoss!! }, currencies.single())
    }

    private fun isClosed(trade: TradeRecord) = trade.closedAtEpochMillis != null || trade.exitPrice != null
}
