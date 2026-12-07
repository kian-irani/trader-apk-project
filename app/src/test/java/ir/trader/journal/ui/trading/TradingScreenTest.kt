package ir.trader.journal.ui.trading

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradingScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun emptyStateAndAddActionAreVisible() {
        compose.setContent {
            TraderJournalTheme { TradingScreen(emptyList(), "XAUUSD", false, {}, {}) }
        }
        compose.onNodeWithText("هنوز معامله‌ای ثبت نشده است.").fetchSemanticsNode()
        compose.onNodeWithTag("trade_add").fetchSemanticsNode()
    }

    @Test fun tradeSummaryShowsCalculatedRiskAndRMultiple() {
        val trade = TradeRecord(symbol="XAUUSD", direction=TradeDirection.BUY, entryPrice=2000.0,
            stopLoss=1990.0, takeProfit=2020.0, exitPrice=2010.0, profitLoss=10.0, openedAtEpochMillis=1)
        compose.setContent {
            TraderJournalTheme { TradingScreen(listOf(trade), "XAUUSD", false, {}, {}) }
        }
        compose.onNodeWithText("XAUUSD • خرید").fetchSemanticsNode()
        compose.onNodeWithText("ریسک قیمتی: 10  |  نسبت سود به ریسک: 2.00").fetchSemanticsNode()
    }
    
    @Test fun tradeCardsKeepFinancialValuesInStableLtrFormat() {
        val trade = TradeRecord(
            symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2650.5,
            stopLoss = 2640.0, takeProfit = 2670.0, openedAtEpochMillis = 1,
        )
        compose.setContent {
            TraderJournalTheme { TradingScreen(listOf(trade), "XAUUSD", false, {}, {}) }
        }
        compose.onNodeWithText("ورود: 2,650.5  |  حد ضرر: 2,640  |  هدف: 2,670").fetchSemanticsNode()
    }
    
}
