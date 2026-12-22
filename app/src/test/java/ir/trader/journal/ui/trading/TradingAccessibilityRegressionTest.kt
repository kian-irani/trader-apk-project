package ir.trader.journal.ui.trading

import ir.trader.journal.ui.setContentWithActivityResultRegistryOwner

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradingAccessibilityRegressionTest {
    @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun tradingSummaryAndPrimaryActionRemainReachableInRtlAtLargeFontScale() {
        var renderedDirection: LayoutDirection? = null
        val trade = TradeRecord(
            id = "large-font-trade",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_650.5,
            stopLoss = 2_640.0,
            takeProfit = 2_670.0,
            exitPrice = 2_660.0,
            profitLoss = 9.5,
            openedAtEpochMillis = 1_800_000_000_000L,
            closedAtEpochMillis = 1_800_000_060_000L,
        )

        composeRule.setContentWithActivityResultRegistryOwner {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(currentDensity.density, fontScale = 1.8f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    renderedDirection = LocalLayoutDirection.current
                    TradingScreen(
                        trades = listOf(trade),
                        primarySymbol = "XAUUSD",
                        isLoading = false,
                        onSaveTrade = {},
                        onDeleteTrade = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("خلاصه معاملات بسته‌شده").assertIsDisplayed()
        composeRule.onNodeWithTag("trade_list").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("XAUUSD • خرید").assertIsDisplayed()
        composeRule.onNodeWithTag("trade_add").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(LayoutDirection.Rtl, renderedDirection)
        }
    }

    @Test
    fun tradingSummaryAndPrimaryActionRemainReachableAtIntermediateFontScale() {
        var renderedDirection: LayoutDirection? = null
        val trade = TradeRecord(
            id = "medium-font-trade",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_650.5,
            stopLoss = 2_640.0,
            takeProfit = 2_670.0,
            exitPrice = 2_660.0,
            profitLoss = 9.5,
            openedAtEpochMillis = 1_800_000_000_000L,
            closedAtEpochMillis = 1_800_000_060_000L,
        )

        composeRule.setContentWithActivityResultRegistryOwner {
            val currentDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(currentDensity.density, fontScale = 1.3f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    renderedDirection = LocalLayoutDirection.current
                    TradingScreen(
                        trades = listOf(trade),
                        primarySymbol = "XAUUSD",
                        isLoading = false,
                        onSaveTrade = {},
                        onDeleteTrade = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("خلاصه معاملات بسته‌شده").assertIsDisplayed()
        composeRule.onNodeWithTag("trade_list").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("XAUUSD • خرید").assertIsDisplayed()
        composeRule.onNodeWithTag("trade_add").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(LayoutDirection.Rtl, renderedDirection)
        }
    }

}
