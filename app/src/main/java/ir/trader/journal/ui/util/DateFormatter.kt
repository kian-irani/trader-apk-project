package ir.trader.journal.ui.util

import ir.trader.journal.domain.calendar.JalaliDate
import ir.trader.journal.domain.calendar.PersianDigits
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

internal data class DateFormatterResources(
    val persianMonths: List<String>,
    val persianWeekdays: List<String>,
    val longJalaliDateFormat: String,
    val monthYearFormat: String,
    val durationHoursMinutesFormat: String,
    val durationMinutesFormat: String,
)

@Composable
internal fun rememberDateFormatterResources(): DateFormatterResources {
    val months = stringArrayResource(R.array.jalali_months).toList()
    val weekdays = stringArrayResource(R.array.jalali_weekdays).toList()
    val longDateFormat = stringResource(R.string.date_formatter_long_jalali_date)
    val monthYearFormat = stringResource(R.string.date_formatter_jalali_month_year)
    val hoursMinutesFormat = stringResource(R.string.date_formatter_duration_hours_minutes)
    val minutesFormat = stringResource(R.string.date_formatter_duration_minutes)
    return remember(months, weekdays, longDateFormat, monthYearFormat, hoursMinutesFormat, minutesFormat) {
        DateFormatterResources(
            persianMonths = months,
            persianWeekdays = weekdays,
            longJalaliDateFormat = longDateFormat,
            monthYearFormat = monthYearFormat,
            durationHoursMinutesFormat = hoursMinutesFormat,
            durationMinutesFormat = minutesFormat,
        )
    }
}

@Composable
internal fun currentLocaleTag(): String =
    LocalConfiguration.current.locales[0].toLanguageTag()

object DateFormatter {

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

    internal fun longDate(
        date: LocalDate,
        localeTag: String,
        resources: DateFormatterResources,
    ): String {
        if (!isPersianLocale(localeTag)) {
            return date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM uuuu", Locale.forLanguageTag(localeTag)))
        }
        val jalali = JalaliDate.fromGregorian(date)
        val weekdayIndex = (date.dayOfWeek.value + 1) % 7
        val raw = String.format(
            Locale.ROOT,
            resources.longJalaliDateFormat,
            resources.persianWeekdays[weekdayIndex],
            jalali.day,
            resources.persianMonths[jalali.month - 1],
            jalali.year,
        )
        return PersianDigits.toPersian(raw)
    }

    fun formatDayNumber(day: Int, localeTag: String = "fa-IR"): String =
        if (isPersianLocale(localeTag)) PersianDigits.toPersian(day.toString()) else day.toString()

    internal fun formatMonthYear(date: JalaliDate, resources: DateFormatterResources): String =
        PersianDigits.toPersian(
            String.format(Locale.ROOT, resources.monthYearFormat, resources.persianMonths[date.month - 1], date.year),
        )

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

    internal fun durationMinutes(minutes: Long, resources: DateFormatterResources): String {
        val hours = minutes / 60
        val remainder = minutes % 60
        return if (hours > 0) {
            String.format(Locale.ROOT, resources.durationHoursMinutesFormat, hours, remainder)
        } else {
            String.format(Locale.ROOT, resources.durationMinutesFormat, remainder)
        }
    }

    private val DATE_PATTERN = Regex("""^(\d{3,4})[/-](\d{1,2})[/-](\d{1,2})$""")
    private const val GREGORIAN_YEAR_THRESHOLD = 1700
}
