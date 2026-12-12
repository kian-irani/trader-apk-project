package ir.trader.journal.ui.util

import ir.trader.journal.domain.calendar.JalaliDate
import ir.trader.journal.domain.calendar.PersianDigits
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {
    private val persianMonths = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
    )
    private val persianWeekdays = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه",
    )

    fun isPersianLocale(localeTag: String): Boolean =
        Locale.forLanguageTag(localeTag).language == "fa"

    fun formatDate(date: LocalDate, localeTag: String = "fa-IR"): String {
        if (isPersianLocale(localeTag)) {
            val jalali = JalaliDate.fromGregorian(date)
            return PersianDigits.toPersian("%04d/%02d/%02d".format(Locale.ROOT, jalali.year, jalali.month, jalali.day))
        }
        return date.format(DateTimeFormatter.ofPattern("uuuu/MM/dd", Locale.forLanguageTag(localeTag)))
    }

    /** Parses either Gregorian (1700+) or Jalali (before 1700) dates with Persian/Arabic digits accepted. */
    fun parseDate(value: String): LocalDate {
        val normalized = PersianDigits.toAscii(value.trim())
        val match = DATE_PATTERN.matchEntire(normalized)
            ?: throw IllegalArgumentException("Enter a date as YYYY/MM/DD.")
        val year = match.groupValues[1].toInt()
        val month = match.groupValues[2].toInt()
        val day = match.groupValues[3].toInt()
        return if (year < GREGORIAN_YEAR_THRESHOLD) {
            JalaliDate(year, month, day).toGregorian()
        } else {
            LocalDate.of(year, month, day)
        }
    }

    fun longDate(date: LocalDate, localeTag: String = "fa-IR"): String {
        if (!isPersianLocale(localeTag)) {
            return date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM uuuu", Locale.forLanguageTag(localeTag)))
        }
        val jalali = JalaliDate.fromGregorian(date)
        val weekdayIndex = (date.dayOfWeek.value + 1) % 7
        val raw = "${persianWeekdays[weekdayIndex]}، ${jalali.day} ${persianMonths[jalali.month - 1]} ${jalali.year}"
        return PersianDigits.toPersian(raw)
    }

    fun formatDayNumber(day: Int, localeTag: String = "fa-IR"): String =
        if (isPersianLocale(localeTag)) PersianDigits.toPersian(day.toString()) else day.toString()

    fun formatMonthYear(date: JalaliDate): String =
        PersianDigits.toPersian("${persianMonths[date.month - 1]} ${date.year}")

    fun formatTime(time: LocalTime, localeTag: String = "fa-IR"): String {
        val formatted = time.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT))
        return if (isPersianLocale(localeTag)) PersianDigits.toPersian(formatted) else formatted
    }

    fun time(epochMillis: Long, timezoneId: String, localeTag: String = "fa-IR"): String =
        formatTime(Instant.ofEpochMilli(epochMillis).atZone(ZoneId.of(timezoneId)).toLocalTime(), localeTag)

    fun dateTime(epochMillis: Long, timezoneId: String, localeTag: String = "fa-IR"): String {
        val localDateTime = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.of(timezoneId))
        return "${formatDate(localDateTime.toLocalDate(), localeTag)} ${formatTime(localDateTime.toLocalTime(), localeTag)}"
    }

    fun durationMinutes(minutes: Long): String {
        val hours = minutes / 60
        val remainder = minutes % 60
        return if (hours > 0) hours.toString() + " ساعت و " + remainder + " دقیقه"
        else remainder.toString() + " دقیقه"
    }

    private val DATE_PATTERN = Regex("""^(\d{3,4})[/-](\d{1,2})[/-](\d{1,2})$""")
    private const val GREGORIAN_YEAR_THRESHOLD = 1700
}
