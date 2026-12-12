package ir.trader.journal.domain.sessions

import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime

/**
 * A local-hours session in an IANA zone. Built-in hours are conventional local business
 * hours, NOT official exchange hours; callers must present them as approximate.
 */
data class MarketSession(
    val id: String,
    val zoneId: String,
    val open: LocalTime,
    val close: LocalTime,
    val tradingDays: Set<DayOfWeek> = setOf(
        DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY, DayOfWeek.FRIDAY,
    ),
) {
    init {
        require(id.isNotBlank())
        require(open < close) { "session must open and close on the same local day" }
        require(tradingDays.isNotEmpty())
        ZoneId.of(zoneId)
    }

    val zone: ZoneId get() = ZoneId.of(zoneId)
}

data class SessionStatus(
    val session: MarketSession,
    val localNow: ZonedDateTime,
    val isOpen: Boolean,
    /** Next open when closed, or next close when open. */
    val nextChange: Instant?,
    val untilNextChange: Duration?,
)

/** A plain wall clock for a zone (Tehran does not need a session window). */
data class ZoneClock(val zoneId: String, val localNow: ZonedDateTime)

object MarketSessionClock {
    /**
     * Approximate local business-hour windows, not official exchange schedules.
     * IANA rules apply DST changes independently for each location.
     */
    val defaultSessions: List<MarketSession> = listOf(
        MarketSession("london", "Europe/London", LocalTime.of(8, 0), LocalTime.of(17, 0)),
        MarketSession("new_york", "America/New_York", LocalTime.of(8, 0), LocalTime.of(17, 0)),
        MarketSession("tokyo", "Asia/Tokyo", LocalTime.of(9, 0), LocalTime.of(18, 0)),
    )

    private const val LOOKAHEAD_DAYS = 8L

    /** DST and zone rules come from the device tz database; no network or market data is used. */
    fun status(session: MarketSession, now: Instant): SessionStatus {
        val zone = session.zone
        val local = now.atZone(zone)
        val localTime = local.toLocalTime()
        val isOpen = local.dayOfWeek in session.tradingDays &&
            !localTime.isBefore(session.open) && localTime.isBefore(session.close)

        val nextChange = (0..LOOKAHEAD_DAYS)
            .map(local.toLocalDate()::plusDays)
            .filter { it.dayOfWeek in session.tradingDays }
            .flatMap { date ->
                listOf(
                    date.atTime(session.open).atZone(zone).toInstant(),
                    date.atTime(session.close).atZone(zone).toInstant(),
                )
            }
            .filter { it.isAfter(now) }
            .minOrNull()

        return SessionStatus(
            session = session,
            localNow = local,
            isOpen = isOpen,
            nextChange = nextChange,
            untilNextChange = nextChange?.let { Duration.between(now, it) },
        )
    }

    fun statuses(now: Instant, sessions: List<MarketSession> = defaultSessions): List<SessionStatus> =
        sessions.map { status(it, now) }

    fun zoneClock(zoneId: String, now: Instant): ZoneClock =
        ZoneClock(zoneId, now.atZone(ZoneId.of(zoneId)))

    /** Broker server time is display-only and requires a supplied user setting; null means unknown. */
    fun serverTime(now: Instant, serverUtcOffsetMinutes: Int?): OffsetDateTime? {
        val offset = serverUtcOffsetMinutes ?: return null
        if (offset !in -18 * 60..18 * 60) return null
        return now.atOffset(ZoneOffset.ofTotalSeconds(offset * 60))
    }
}
