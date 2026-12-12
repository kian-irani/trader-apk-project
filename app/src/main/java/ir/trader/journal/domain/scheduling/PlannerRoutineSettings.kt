package ir.trader.journal.domain.scheduling

import ir.trader.journal.domain.model.PlannerTimeWindow
import java.util.Locale

/**
 * Parses comma-separated local trading windows such as "10:00-13:00, 22:00-02:00".
 * End times at or before the start are interpreted as crossing midnight; equal endpoints are invalid.
 * Windows are user-entered local schedule metadata, never market data.
 */
fun parseTradingWindowsInput(value: String): List<PlannerTimeWindow> {
    val entries = value.split(',').map(String::trim).filter(String::isNotEmpty)
    require(entries.size <= 8) { "At most eight trading windows are supported" }
    return entries.mapIndexed { index, entry ->
        val parts = entry.split('-').map(String::trim)
        require(parts.size == 2) { "Each window must use HH:mm-HH:mm" }
        val start = parseMinute(parts[0])
        val end = parseMinute(parts[1])
        val duration = (end - start + 1440) % 1440
        require(duration in 1..1439) { "A trading window cannot have zero duration" }
        PlannerTimeWindow(
            id = "user-window-${index + 1}",
            label = "پنجره معاملاتی ${index + 1}",
            daysMask = 127,
            startMinuteOfDay = start,
            durationMinutes = duration,
        )
    }
}

fun formatTradingWindowsInput(windows: List<PlannerTimeWindow>): String =
    windows.joinToString(", ") { window ->
        val end = (window.startMinuteOfDay + window.durationMinutes) % 1440
        "${formatMinute(window.startMinuteOfDay)}-${formatMinute(end)}"
    }

private fun parseMinute(raw: String): Int {
    val normalized = raw
        .replace('۰', '0').replace('۱', '1').replace('۲', '2').replace('۳', '3')
        .replace('۴', '4').replace('۵', '5').replace('۶', '6').replace('۷', '7')
        .replace('۸', '8').replace('۹', '9')
        .replace('٠', '0').replace('١', '1').replace('٢', '2').replace('٣', '3')
        .replace('٤', '4').replace('٥', '5').replace('٦', '6').replace('٧', '7')
        .replace('٨', '8').replace('٩', '9')
    require(normalized.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d"))) { "Time must use HH:mm" }
    val pieces = normalized.split(':')
    return pieces[0].toInt() * 60 + pieces[1].toInt()
}

private fun formatMinute(value: Int): String =
    String.format(Locale.ROOT, "%02d:%02d", value / 60, value % 60)
