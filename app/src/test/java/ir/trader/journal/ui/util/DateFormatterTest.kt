package ir.trader.journal.ui.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DateFormatterTest {
    @Test
    fun formatsJalaliDatesAndParsesPersianDigitsInBothCalendarForms() {
        val gregorian = java.time.LocalDate.of(2026, 12, 12)
        assertEquals("۱۴۰۵/۰۹/۲۱", DateFormatter.formatDate(gregorian))
        assertEquals("2026/12/12", DateFormatter.formatDate(gregorian))
        assertEquals(gregorian, DateFormatter.parseDate("۱۴۰۵/۰۹/۲۱"))
        assertEquals(gregorian, DateFormatter.parseDate("2026-12-12"))
        assertEquals("شنبه، ۲۱ آذر ۱۴۰۵", DateFormatter.longDate(gregorian))
        assertEquals("۱۲:۰۵", DateFormatter.formatTime(java.time.LocalTime.of(12, 5)))
    }

    @Test
    fun formatsEpochInConfiguredTimezoneAndHandlesLongDurations() {
        assertEquals("1970/01/01 03:30", DateFormatter.dateTime(0L, "Asia/Tehran"))
        assertEquals("2 ساعت و 5 دقیقه", DateFormatter.durationMinutes(125L))
        assertEquals("45 دقیقه", DateFormatter.durationMinutes(45L))
    }
}
