package ir.trader.journal.domain.sessions

import java.time.Instant
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MarketSessionClockTest {
    private val london = MarketSessionClock.defaultSessions.first { it.id == "london" }
    private val tokyo = MarketSessionClock.defaultSessions.first { it.id == "tokyo" }

    @Test
    fun londonOpensAtLocalEightInBothWinterAndSummerTime() {
        assertTrue(MarketSessionClock.status(london, Instant.parse("2026-01-14T08:00:00Z")).isOpen)
        assertFalse(MarketSessionClock.status(london, Instant.parse("2026-01-14T07:59:00Z")).isOpen)
        assertTrue(MarketSessionClock.status(london, Instant.parse("2026-07-01T07:00:00Z")).isOpen)
        assertFalse(MarketSessionClock.status(london, Instant.parse("2026-07-01T06:59:00Z")).isOpen)
    }

    @Test
    fun closedSessionReportsNextOpenAcrossTheWeekend() {
        val status = MarketSessionClock.status(london, Instant.parse("2026-01-17T12:00:00Z"))
        assertFalse(status.isOpen)
        assertEquals(Instant.parse("2026-01-19T08:00:00Z"), status.nextChange)
    }

    @Test
    fun openSessionCountsDownToClose() {
        val status = MarketSessionClock.status(tokyo, Instant.parse("2026-01-14T01:00:00Z"))
        assertTrue(status.isOpen)
        assertEquals(Instant.parse("2026-01-14T09:00:00Z"), status.nextChange)
        assertEquals(8L * 60, status.untilNextChange!!.toMinutes())
    }

    @Test
    fun springForwardDayKeepsCorrectLocalOpenInstant() {
        val ny = MarketSessionClock.defaultSessions.first { it.id == "new_york" }
        val status = MarketSessionClock.status(ny, Instant.parse("2026-03-08T12:00:00Z"))
        assertEquals(Instant.parse("2026-03-09T12:00:00Z"), status.nextChange)
    }

    @Test
    fun tehranZoneClockAndUserEnteredServerOffset() {
        val now = Instant.parse("2026-01-14T00:00:00Z")
        val tehran = MarketSessionClock.zoneClock("Asia/Tehran", now).localNow
        assertEquals(3, tehran.hour)
        assertEquals(30, tehran.minute)
        assertNull(MarketSessionClock.serverTime(now, null))
        assertNull(MarketSessionClock.serverTime(now, 99 * 60))
        assertEquals(2, MarketSessionClock.serverTime(now, 120)!!.hour)
    }

    @Test(expected = IllegalArgumentException::class)
    fun overnightWindowIsRejected() {
        MarketSession("overnight", "Europe/London", LocalTime.of(22, 0), LocalTime.of(6, 0))
    }

    @Test
    fun allDefaultSessionsProduceANextChange() {
        MarketSessionClock.statuses(Instant.parse("2026-06-01T00:00:00Z")).forEach { assertNotNull(it.nextChange) }
    }
}
