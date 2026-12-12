package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeFilterCriteria
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeFilterEngineTest {
    private val zone = ZoneId.of("Europe/London")
    private val setup = TradeSetup(
        id = "setup-breakout",
        name = "Breakout",
        rules = emptyList(),
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 1L,
    )

    @Test
    fun combinesNormalizedSearchSymbolSetupAndAccountFilters() {
        val londonClose = Instant.parse("2026-01-05T10:00:00Z").toEpochMilli()
        val match = trade(
            id = "match",
            closedAt = londonClose,
            symbol = "XAUUSD",
            notes = "کتاب قیمت ۲۶۵۰",
            accountAlias = "Monta Primary",
            setupId = setup.id,
        )
        val otherSymbol = match.copy(id = "other-symbol", symbol = "EURUSD")
        val otherAccount = match.copy(id = "other-account", accountAlias = "Demo")
        val criteria = TradeFilterCriteria(
            query = "كتاب ٢٦٥٠",
            symbol = "xau",
            accountAlias = "monta",
            setupId = setup.id,
        )

        val result = TradeFilterEngine.filter(listOf(match, otherSymbol, otherAccount), listOf(setup), criteria, zone.id)

        assertEquals(listOf("match"), result.map { it.id })
    }

    @Test
    fun searchDoesNotReadBrokerTicketsOrAnythingFromTheNotificationInbox() {
        val record = trade(
            id = "local-journal",
            closedAt = 1_767_608_000_000L,
            notes = "یادداشت شخصی",
            accountAlias = null,
        ).copy(mt5AccountTicket = "9988776655")

        val result = TradeFilterEngine.filter(
            listOf(record),
            emptyList(),
            TradeFilterCriteria(query = "9988776655"),
            zone.id,
        )

        assertTrue(result.isEmpty())
    }

    @Test
    fun dateRangeUsesCloseDateInSelectedTimezoneAndIncludesBothBounds() {
        val openedEarlier = Instant.parse("2026-01-04T22:30:00Z").toEpochMilli()
        val closedInside = Instant.parse("2026-01-05T00:30:00Z").toEpochMilli()
        val closedOutside = Instant.parse("2026-01-06T00:30:00Z").toEpochMilli()
        val localDay = LocalDate.of(2026, 1, 5).toEpochDay()
        val inside = trade("inside", openedEarlier, closedInside)
        val outside = trade("outside", openedEarlier, closedOutside)

        val result = TradeFilterEngine.filter(
            listOf(inside, outside),
            emptyList(),
            TradeFilterCriteria(fromEpochDay = localDay, toEpochDay = localDay),
            "Europe/London",
        )

        assertEquals(listOf("inside"), result.map { it.id })
    }

    @Test
    fun approximateLondonSessionUsesItsOwnIanaClockAndExcludesOpenTrades() {
        val close = Instant.parse("2026-01-05T10:00:00Z").toEpochMilli()
        val inSession = trade("session", close)
        val openTrade = trade("open", close).copy(closedAtEpochMillis = null, exitPrice = null)
        val outsideHours = trade("outside", Instant.parse("2026-01-05T18:00:00Z").toEpochMilli())

        val result = TradeFilterEngine.filter(
            listOf(inSession, openTrade, outsideHours),
            emptyList(),
            TradeFilterCriteria(sessionId = "london"),
            "Asia/Tehran",
        )

        assertEquals(listOf("session"), result.map { it.id })
    }

    @Test
    fun anEmptyCriteriaReturnsTheOriginalListWithoutReordering() {
        val trades = listOf(trade("first", 2L), trade("second", 1L))
        assertEquals(trades, TradeFilterEngine.filter(trades, emptyList(), TradeFilterCriteria(), zone.id))
    }

    private fun trade(
        id: String,
        openedAt: Long = 1L,
        closedAt: Long? = openedAt,
        symbol: String = "XAUUSD",
        notes: String? = null,
        accountAlias: String? = null,
        setupId: String? = null,
    ) = TradeRecord(
        id = id,
        symbol = symbol,
        direction = TradeDirection.BUY,
        entryPrice = 2_000.0,
        exitPrice = 2_001.0,
        openedAtEpochMillis = openedAt,
        closedAtEpochMillis = closedAt,
        notes = notes,
        accountAlias = accountAlias,
        setupId = setupId,
    )
}
