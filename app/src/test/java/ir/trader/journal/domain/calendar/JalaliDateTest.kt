package ir.trader.journal.domain.calendar

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JalaliDateTest {
    @Test
    fun convertsNowruzAndLeapYearBoundariesInBothDirections() {
        assertEquals(JalaliDate(1403, 1, 1), JalaliDate.fromGregorian(LocalDate.of(2024, 3, 20)))
        assertEquals(LocalDate.of(2024, 3, 20), JalaliDate(1403, 1, 1).toGregorian())
        assertEquals(JalaliDate(1403, 12, 30), JalaliDate.fromGregorian(LocalDate.of(2025, 3, 20)))
        assertEquals(JalaliDate(1404, 1, 1), JalaliDate.fromGregorian(LocalDate.of(2025, 3, 21)))
        assertEquals(JalaliDate(1402, 12, 29), JalaliDate.fromGregorian(LocalDate.of(2024, 3, 19)))
    }

    @Test
    fun validatesMonthLengthsAndClampsWhenMovingAcrossMonths() {
        assertTrue(JalaliDate.isLeapYear(1403))
        assertFalse(JalaliDate.isLeapYear(1404))
        assertEquals(30, JalaliDate.daysInMonth(1403, 12))
        assertEquals(29, JalaliDate.daysInMonth(1404, 12))
        assertEquals(JalaliDate(1404, 7, 30), JalaliDate(1404, 6, 31).plusMonths(1))
        assertEquals(JalaliDate(1404, 8, 30), JalaliDate(1404, 9, 30).plusMonths(-1))
        assertEquals(JalaliDate(1405, 1, 29), JalaliDate(1404, 12, 29).plusMonths(1))
    }

    @Test
    fun mapsJalaliDateToGregorian() {
        assertEquals(LocalDate.of(2026, 12, 12), JalaliDate(1405, 9, 21).toGregorian())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInvalidEsfandDayInCommonYear() { JalaliDate(1404, 12, 30) }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsUnsupportedYears() { JalaliDate(3178, 1, 1) }
}
