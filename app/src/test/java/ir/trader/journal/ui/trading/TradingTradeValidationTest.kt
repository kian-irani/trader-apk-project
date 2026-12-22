package ir.trader.journal.ui.trading

import ir.trader.journal.ui.setContentWithActivityResultRegistryOwner

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fa")
class TradingTradeValidationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun invalidBuyStopLossShowsPersianErrorAndDoesNotSave() {
        var saved: TradeRecord? = null
        render { saved = it }

        openTradeEditor()
        composeRule.onNodeWithTag("trade_entry_price").performTextInput("2000")
        composeRule.onNodeWithTag("trade_stop_loss").performScrollTo().performTextInput("2010")
        composeRule.onNodeWithTag("trade_save").performClick()

        composeRule.onNodeWithText("حد ضرر خرید باید پایین‌تر از قیمت ورود باشد.").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle { assertNull(saved) }
    }

    @Test
    fun invalidSellTakeProfitShowsPersianErrorAndDoesNotSave() {
        var saved: TradeRecord? = null
        render { saved = it }

        openTradeEditor()
        composeRule.onNodeWithTag("trade_direction_sell").performClick()
        composeRule.onNodeWithTag("trade_entry_price").performTextInput("2000")
        composeRule.onNodeWithTag("trade_take_profit").performScrollTo().performTextInput("2010")
        composeRule.onNodeWithTag("trade_save").performClick()

        composeRule.onNodeWithText("حد سود فروش باید پایین‌تر از قیمت ورود باشد.").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle { assertNull(saved) }
    }

    @Test
    fun optionalStopsAllowAnOpenTradeToBeSaved() {
        var saved: TradeRecord? = null
        render { saved = it }

        openTradeEditor()
        composeRule.onNodeWithTag("trade_entry_price").performTextInput("2000")
        composeRule.onNodeWithTag("trade_save").performClick()

        composeRule.runOnIdle {
            assertNotNull(saved)
            assertNull(saved?.stopLoss)
            assertNull(saved?.takeProfit)
            assertNull(saved?.exitPrice)
            assertNull(saved?.profitLoss)
            assertNull(saved?.closedAtEpochMillis)
        }
    }

    @Test
    fun profitLossWithoutExitShowsValidationErrorAndDoesNotSave() {
        var saved: TradeRecord? = null
        render { saved = it }

        openTradeEditor()
        composeRule.onNodeWithTag("trade_entry_price").performTextInput("2000")
        composeRule.onNodeWithTag("trade_profit_loss").performScrollTo().performTextInput("10")
        composeRule.onNodeWithTag("trade_save").performClick()

        composeRule.onNodeWithText("برای ثبت سود/زیان، قیمت خروج را هم وارد کنید.").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle { assertNull(saved) }
    }

    private fun render(onSave: (TradeRecord) -> Unit) {
        composeRule.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = emptyList(),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = onSave,
                    onDeleteTrade = {},
                )
            }
        }
    }

    private fun openTradeEditor() {
        composeRule.onNodeWithTag("trade_add").performScrollTo().performClick()
    }
}
