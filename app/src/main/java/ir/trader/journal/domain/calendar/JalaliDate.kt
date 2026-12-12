package ir.trader.journal.domain.calendar

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** A validated Jalali (Solar Hijri) date. Stored application dates remain Gregorian epoch days. */
data class JalaliDate(val year: Int, val month: Int, val day: Int) {
    init {
        require(year in MIN_SUPPORTED_YEAR..MAX_SUPPORTED_YEAR) { "Jalali year is outside the supported range." }
        require(month in 1..12) { "Jalali month must be between 1 and 12." }
        require(day in 1..daysInMonth(year, month)) { "Jalali day is invalid for this month." }
    }

    fun toGregorian(): LocalDate {
        val firstDay = startOfYear(year)
        val offset = if (month <= 6) {
            (month - 1) * 31L + (day - 1)
        } else {
            186L + (month - 7) * 30L + (day - 1)
        }
        return firstDay.plusDays(offset)
    }

    fun plusMonths(months: Int): JalaliDate {
        val absoluteMonth = year.toLong() * 12L + (month - 1) + months
        val nextYear = Math.floorDiv(absoluteMonth, 12L).toInt()
        val nextMonth = (Math.floorMod(absoluteMonth, 12L) + 1L).toInt()
        return JalaliDate(nextYear, nextMonth, day.coerceAtMost(daysInMonth(nextYear, nextMonth)))
    }

    companion object {
        const val MIN_SUPPORTED_YEAR = -61
        const val MAX_SUPPORTED_YEAR = 3177
        private val BREAK_YEARS = intArrayOf(
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
            1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178,
        )

        fun fromGregorian(date: LocalDate): JalaliDate {
            var jalaliYear = date.year - 621
            if (date.isBefore(startOfYear(jalaliYear))) jalaliYear--
            val dayOfYear = ChronoUnit.DAYS.between(startOfYear(jalaliYear), date).toInt()
            return if (dayOfYear <= 185) {
                JalaliDate(jalaliYear, dayOfYear / 31 + 1, dayOfYear % 31 + 1)
            } else {
                val remaining = dayOfYear - 186
                JalaliDate(jalaliYear, remaining / 30 + 7, remaining % 30 + 1)
            }
        }

        fun isLeapYear(year: Int): Boolean = yearData(year).leap == 0

        fun daysInMonth(year: Int, month: Int): Int {
            require(year in MIN_SUPPORTED_YEAR..MAX_SUPPORTED_YEAR) { "Jalali year is outside the supported range." }
            require(month in 1..12) { "Jalali month must be between 1 and 12." }
            return when (month) {
                in 1..6 -> 31
                in 7..11 -> 30
                else -> if (isLeapYear(year)) 30 else 29
            }
        }

        private fun startOfYear(year: Int): LocalDate {
            require(year in MIN_SUPPORTED_YEAR..MAX_SUPPORTED_YEAR) { "Jalali year is outside the supported range." }
            val info = yearData(year)
            return LocalDate.of(info.gregorianYear, 3, info.marchDay)
        }

        private fun yearData(year: Int): YearData {
            require(year in MIN_SUPPORTED_YEAR..MAX_SUPPORTED_YEAR) { "Jalali year is outside the supported range." }
            val gregorianYear = year + 621
            var leapJ = -14
            var previousBreak = BREAK_YEARS.first()
            var jump = 0
            for (index in 1 until BREAK_YEARS.size) {
                val currentBreak = BREAK_YEARS[index]
                jump = currentBreak - previousBreak
                if (year < currentBreak) break
                leapJ += (jump / 33) * 8 + (jump % 33) / 4
                previousBreak = currentBreak
            }
            var yearsSinceBreak = year - previousBreak
            leapJ += (yearsSinceBreak / 33) * 8 + (yearsSinceBreak % 33 + 3) / 4
            if (jump % 33 == 4 && jump - yearsSinceBreak == 4) leapJ++

            val leapG = gregorianYear / 4 - ((gregorianYear / 100 + 1) * 3) / 4 - 150
            val marchDay = 20 + leapJ - leapG
            if (jump - yearsSinceBreak < 6) {
                yearsSinceBreak = yearsSinceBreak - jump + (jump + 4) / 33 * 33
            }
            var leap = (((yearsSinceBreak + 1) % 33) - 1) % 4
            if (leap == -1) leap = 4
            return YearData(gregorianYear, marchDay, leap)
        }

        private data class YearData(val gregorianYear: Int, val marchDay: Int, val leap: Int)
    }
}
