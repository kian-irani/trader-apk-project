package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import java.time.Instant
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeExportFormatterTest {
    private val setup = TradeSetup(
        id = "setup-private",
        name = "London|Breakout",
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 1L,
    )

    @Test
    fun csvUsesQuotedCellsStableNumbersAndExcludesPrivateIdentifiersAndNotes() {
        val trade = sampleTrade().copy(
            id = "private-record-id",
            accountAlias = "Personal account label",
            mt5AccountTicket = "998877665544",
            notes = "PRIVATE_FREE_TEXT_NOTE",
        )

        val output = TradeExportFormatter.format(
            trades = listOf(trade),
            setups = listOf(setup),
            timezoneId = "Europe/London",
            localeTag = "fa-IR",
            format = TradeExportFormat.CSV,
        )

        assertTrue(output.startsWith("\"نماد\",\"جهت\""))
        assertTrue(output.contains("\"خرید\""))
        assertTrue(output.contains("\"2,000\"").not())
        assertTrue(output.contains("\"2000\""))
        assertTrue(output.contains("\"London|Breakout\""))
        assertFalse(output.contains("private-record-id"))
        assertFalse(output.contains("Personal account label"))
        assertFalse(output.contains("998877665544"))
        assertFalse(output.contains("PRIVATE_FREE_TEXT_NOTE"))
    }

    @Test
    fun markdownEscapesTableSeparatorsAndKeepsUserTimezoneOffset() {
        val trade = sampleTrade()
        val output = TradeExportFormatter.format(
            trades = listOf(trade),
            setups = listOf(setup),
            timezoneId = "Europe/London",
            localeTag = "en-US",
            format = TradeExportFormat.MARKDOWN,
        )

        assertTrue(output.contains("London\\|Breakout"))
        assertTrue(output.contains("2026-01-05T10:00:00Z"))
        assertTrue(output.contains("| Symbol | Direction |"))
        assertFalse(output.contains("notes"))
    }

    @Test
    fun emptyExportContainsOnlyTheLocalizedHeaderAndNoInventedTotals() {
        val output = TradeExportFormatter.format(
            trades = emptyList(),
            setups = emptyList(),
            timezoneId = "Asia/Tehran",
            localeTag = "en-US",
            format = TradeExportFormat.CSV,
        )

        assertTrue(output.contains("\"Symbol\""))
        assertFalse(output.contains("Total"))
    }

    private fun sampleTrade() = TradeRecord(
        id = "synthetic-trade",
        symbol = "XAUUSD",
        direction = TradeDirection.BUY,
        entryPrice = 2_000.0,
        stopLoss = 1_990.0,
        takeProfit = 2_020.0,
        exitPrice = 2_010.0,
        volume = 0.1,
        openedAtEpochMillis = Instant.parse("2026-01-05T09:00:00Z").toEpochMilli(),
        closedAtEpochMillis = Instant.parse("2026-01-05T10:00:00Z").toEpochMilli(),
        profitLoss = 12.5,
        profitCurrencyCode = "USD",
        setupId = setup.id,
    )
}
