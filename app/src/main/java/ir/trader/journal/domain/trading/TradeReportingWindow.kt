package ir.trader.journal.domain.trading

import java.time.Instant
import java.time.ZoneId

/**
 * Inclusive local-calendar reporting windows for trade journals.
 *
 * The current local date is included in the window. A seven-day window therefore starts at
 * local midnight six calendar days before today, including across daylight-saving transitions.
 */
object TradeReportingWindow {
    fun startEpochMillis(
        nowEpochMillis: Long,
        days: Long?,
        zoneId: ZoneId,
    ): Long {
        if (days == null) return 0L
        require(days > 0) { "Reporting window must contain at least one calendar day" }
        val today = Instant.ofEpochMilli(nowEpochMillis).atZone(zoneId).toLocalDate()
        return today.minusDays(days - 1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }
}
