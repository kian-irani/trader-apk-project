package ir.trader.journal.domain.presentation

import ir.trader.journal.domain.calendar.JalaliDate
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.util.DateFormatterResources
import org.junit.Assert.assertEquals
import org.junit.Test

class DateFormatterTest {
    private val persianResources = DateFormatterResources(
        persianMonths = listOf("فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"),
        persianWeekdays = listOf("شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"),
        longJalaliDateFormat = "%1\$s، %2\$d %3\$s %4\$d",
        monthYearFormat = "%1\$s %2\$d",
        durationHoursMinutesFormat = "%1\$d ساعت و %2\$d دقیقه",
        durationMinutesFormat = "%1\$d دقیقه",
    )
    private val englishResources = DateFormatterResources(
        persianMonths = listOf("Farvardin", "Ordibehesht", "Khordad", "Tir", "Mordad", "Shahrivar", "Mehr", "Aban", "Azar", "Dey", "Bahman", "Esfand"),
        persianWeekdays = listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri"),
        longJalaliDateFormat = "%1\$s, %2\$d %3\$s %4\$d",
        monthYearFormat = "%1\$s %2\$d",
        durationHoursMinutesFormat = "%1\$d hours and %2\$d minutes",
        durationMinutesFormat = "%1\$d minutes",
    )

    @Test
    fun formatsJalaliAndGregorianDatesAndParsesPersianDigits() {
        val gregorian = java.time.LocalDate.of(2026, 12, 12)
        assertEquals("۱۴۰۵/۰۹/۲۱", DateFormatter.formatDate(gregorian, "fa-IR"))
        assertEquals("2026/12/12", DateFormatter.formatDate(gregorian, "en-US"))
        assertEquals(gregorian, DateFormatter.parseDate("۱۴۰۵/۰۹/۲۱"))
        assertEquals(gregorian, DateFormatter.parseDate("2026-12-12"))
        assertEquals("شنبه، ۲۱ آذر ۱۴۰۵", DateFormatter.longDate(gregorian, "fa-IR", persianResources))
        assertEquals("Saturday, 12 December 2026", DateFormatter.longDate(gregorian, "en-US", englishResources))
        assertEquals("آذر ۱۴۰۵", DateFormatter.formatMonthYear(JalaliDate.fromGregorian(gregorian), persianResources))
        assertEquals("۱۲:۰۵", DateFormatter.formatTime(java.time.LocalTime.of(12, 5), "fa-IR"))
        assertEquals("12:05", DateFormatter.formatTime(java.time.LocalTime.of(12, 5), "en-US"))
    }

    @Test
    fun formatsEpochInConfiguredTimezoneAndHandlesLongDurations() {
        assertEquals("1970/01/01 03:30", DateFormatter.dateTime(0L, "Asia/Tehran", "en-US"))
        assertEquals("۱۳۴۸/۱۰/۱۱ ۰۳:۳۰", DateFormatter.dateTime(0L, "Asia/Tehran", "fa-IR"))
        assertEquals("2 ساعت و 5 دقیقه", DateFormatter.durationMinutes(125L, persianResources))
        assertEquals("45 دقیقه", DateFormatter.durationMinutes(45L, persianResources))
        assertEquals("2 hours and 5 minutes", DateFormatter.durationMinutes(125L, englishResources))
        assertEquals("45 minutes", DateFormatter.durationMinutes(45L, englishResources))
    }
}
