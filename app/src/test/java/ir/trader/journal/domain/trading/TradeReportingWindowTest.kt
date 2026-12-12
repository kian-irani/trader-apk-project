package ir.trader.journal.domain.trading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class TradeReportingWindowTest {
    @Test
    fun allHistoryHasAnUnboundedEpochStart() {
        assertEquals(0L, TradeReportingWindow.startEpochMillis(
            nowEpochMillis = 1_800_000_000_000L,
            days = null,
            zoneId = ZoneId.of("Asia/Tehran"),
        ))
    }

    @Test
    fun sevenDayWindowStartsAtMidnightOfTheFirstIncludedLocalDate() {
        val zone = ZoneId.of("Asia/Tehran")
        val now = ZonedDateTime.of(2026, 12, 12, 16, 45, 0, 0, zone).toInstant().toEpochMilli()
        val actual = TradeReportingWindow.startEpochMillis(now, 7L, zone)
        val expected = LocalDate.of(2026, 12, 6).atStartOfDay(zone).toInstant().toEpochMilli()

        assertEquals(expected, actual)
        assertEquals("2026-12-06", java.time.Instant.ofEpochMilli(actual).atZone(zone).toLocalDate().toString())
    }

    @Test
    fun sevenDayWindowUsesCalendarDaysAcrossSpringDstTransition() {
        val zone = ZoneId.of("America/New_York")
        val now = ZonedDateTime.of(2026, 3, 8, 12, 0, 0, 0, zone).toInstant().toEpochMilli()
        val actual = TradeReportingWindow.startEpochMillis(now, 7L, zone)
        val expected = LocalDate.of(2026, 3, 2).atStartOfDay(zone).toInstant().toEpochMilli()
        val elapsedHours = (now - actual) / 3_600_000L

        assertEquals(expected, actual)
        assertEquals(155L, elapsedHours)
        assertTrue(actual < now)
    }

    @Test
    fun sevenDayWindowUsesCalendarDaysAcrossAutumnDstTransition() {
        val zone = ZoneId.of("America/New_York")
        val now = ZonedDateTime.of(2026, 11, 1, 12, 0, 0, 0, zone).toInstant().toEpochMilli()
        val actual = TradeReportingWindow.startEpochMillis(now, 7L, zone)
        val expected = LocalDate.of(2026, 10, 26).atStartOfDay(zone).toInstant().toEpochMilli()
        val elapsedHours = (now - actual) / 3_600_000L

        assertEquals(expected, actual)
        assertEquals(169L, elapsedHours)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroLengthReportingWindow() {
        TradeReportingWindow.startEpochMillis(1_800_000_000_000L, 0L, ZoneId.of("UTC"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsNegativeReportingWindow() {
        TradeReportingWindow.startEpochMillis(1_800_000_000_000L, -7L, ZoneId.of("UTC"))
    }
}
