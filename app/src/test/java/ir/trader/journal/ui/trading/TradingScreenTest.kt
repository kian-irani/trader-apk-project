package ir.trader.journal.ui.trading

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Rule
import org.junit.Test

class TradingScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun emptyStateAndAddActionAreVisible() {
        compose.setContent {
            TradingScreen(emptyList(), "XAUUSD", false, {}, {})
        }
        compose.onNodeWithText("هنوز معامله‌ای ثبت نشده است.").assertExists()
        compose.onNodeWithTag("trade_add").assertExists()
    }

    @Test fun tradeSummaryShowsCalculatedRiskAndRMultiple() {
        val trade = TradeRecord(symbol="XAUUSD", direction=TradeDirection.BUY, entryPrice=2000.0,
            stopLoss=1990.0, takeProfit=2020.0, exitPrice=2010.0, profitLoss=10.0, openedAtEpochMillis=1)
        compose.setContent {
            TradingScreen(listOf(trade), "XAUUSD", false, {}, {})
        }
        compose.onNodeWithText("XAUUSD • خرید").assertExists()
        compose.onNodeWithText("ریسک قیمتی: 10  |  نسبت سود به ریسک: 2.00").assertExists()
    }
}
