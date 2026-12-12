package ir.trader.journal.ui.trading

import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import ir.trader.journal.domain.model.InstrumentMetadata
import ir.trader.journal.domain.model.SizingCapitalBasis
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountMetadata
import ir.trader.journal.ui.theme.TraderJournalTheme
import java.time.Instant
import org.junit.Rule
import org.junit.Assert.assertTrue
import org.junit.Test

class TradePositionSizePreviewTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun onlyShowsEstimateWhenTheAccountAndInstrumentAreCompleteAndConfirmed() {
        val now = Instant.parse("2026-01-05T12:00:00Z").toEpochMilli()
        val trade = TradeRecord(
            id = "synthetic-trade",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_990.0,
            openedAtEpochMillis = now - 60_000L,
            accountAlias = "Monta Primary",
        )
        val account = TradingAccountMetadata(
            id = "account-1",
            accountAlias = "Monta Primary",
            currencyCode = "USD",
            balance = 10_000.0,
            sizingCapitalBasis = SizingCapitalBasis.BALANCE,
            riskPercent = 1.0,
            sourceLabel = "Synthetic account fixture",
            confirmedAtEpochMillis = now - 10_000L,
        )
        val instrument = InstrumentMetadata(
            symbol = "XAUUSD",
            contractSize = 100.0,
            tickSize = 0.5,
            tickValuePerLot = 0.5,
            tickValueCurrencyCode = "USD",
            lotStep = 0.01,
            minimumLot = 0.01,
            maximumLot = 100.0,
            sourceLabel = "Synthetic specification",
            confirmedAtEpochMillis = now - 10_000L,
        )

        compose.setContent {
            TraderJournalTheme {
                TradePositionSizePreview(
                    trade = trade,
                    accounts = listOf(account),
                    instruments = listOf(instrument),
                    nowEpochMillis = now,
                )
            }
        }

        compose.onNodeWithTag("trade_position_size_value_synthetic-trade").assertIsDisplayed()
        assertTrue(compose.onAllNodesWithTag("trade_position_size_unavailable_synthetic-trade").fetchSemanticsNodes().isEmpty())
    }
}
