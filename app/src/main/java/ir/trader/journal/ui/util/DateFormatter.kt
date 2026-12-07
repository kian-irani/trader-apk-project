package ir.trader.journal.ui.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {
    fun dateTime(
        epochMillis: Long,
        timezoneId: String,
        localeTag: String = "fa-IR",
    ): String = Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.of(timezoneId))
        .format(DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm", Locale.forLanguageTag(localeTag)))

    fun durationMinutes(minutes: Long): String {
        val hours = minutes / 60
        val remainder = minutes % 60
        return if (hours > 0) hours.toString() + " ساعت و " + remainder + " دقیقه"
        else remainder.toString() + " دقیقه"
    }
}
