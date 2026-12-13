package ir.trader.journal.ui.trading

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextClearance
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fa")
class TradingTradeValidationTest {
    @get:Rule
    val composeRule = createComposeRule()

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
        composeRule.setContent {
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

    @Test
    fun manualMarkIsOptionalAndPersistsAsUserEnteredOpenTradePrice() {
        var saved: TradeRecord? = null
        render { saved = it }

        openTradeEditor()
        composeRule.onNodeWithTag("trade_entry_price").performTextInput("2000")
        composeRule.onNodeWithTag("trade_stop_loss").performScrollTo().performTextInput("1990")
        composeRule.onNodeWithTag("trade_manual_mark").performScrollTo().performTextInput("2005")
        composeRule.onNodeWithTag("trade_save").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals(2_000.0, saved!!.initialEntryPrice, 0.000001)
            assertEquals(TradeDirection.BUY, saved!!.initialDirection)
            assertEquals(1_990.0, saved!!.initialStopLoss!!, 0.000001)
            assertEquals(2_005.0, saved!!.manualCurrentPrice!!, 0.000001)
            assertTrue((saved!!.manualCurrentPriceUpdatedAtEpochMillis ?: 0L) > 0L)
            assertNull(saved!!.closedAtEpochMillis)
            assertNull(saved!!.exitPrice)
        }
    }

    @Test
    fun invalidManualMarkIsRejectedWithoutPersistingTrade() {
        var saved: TradeRecord? = null
        render { saved = it }

        openTradeEditor()
        composeRule.onNodeWithTag("trade_entry_price").performTextInput("2000")
        composeRule.onNodeWithTag("trade_manual_mark").performScrollTo().performTextInput("-5")
        composeRule.onNodeWithTag("trade_save").performScrollTo().performClick()

        composeRule.onNodeWithText("قیمت فعلی باید عددی مثبت و معتبر باشد.").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle { assertNull(saved) }
    }

    @Test
    fun closedTradeEditUsesOptimisticRevisionAndKeepsDialogOpenForRetry() {
        var attempts = 0
        var expectedRevision: Long? = null
        var updated: TradeRecord? = null
        val closedTrade = TradeRecord(
            id = "closed-edit-ui",
            symbol = "XAUUSD",
            direction = ir.trader.journal.domain.model.TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_990.0,
            takeProfit = 2_020.0,
            exitPrice = 2_010.0,
            openedAtEpochMillis = 1_000L,
            closedAtEpochMillis = 2_000L,
            createdAtEpochMillis = 900L,
            updatedAtEpochMillis = 2_100L,
        )
        composeRule.setContent {
            TraderJournalTheme {
                TradingScreen(
                    trades = listOf(closedTrade),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onSaveClosedTrade = { trade, revision ->
                        attempts++
                        expectedRevision = revision
                        if (attempts == 1) error("temporary database failure")
                        updated = trade
                    },
                    onDeleteTrade = {},
                )
            }
        }

        composeRule.onNodeWithTag("trade_edit_closed-edit-ui").performScrollTo().performClick()
        composeRule.onNodeWithTag("trade_exit_price").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("trade_exit_price").performTextInput("2012")
        composeRule.onNodeWithTag("trade_save").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { attempts == 1 }
        composeRule.onNodeWithTag("trade_save_error").assertIsDisplayed()
        composeRule.onNodeWithTag("trade_save").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { attempts == 2 }

        composeRule.runOnIdle {
            assertEquals(2_100L, expectedRevision)
            assertNotNull(updated)
            assertEquals(2_000.0, updated!!.initialEntryPrice, 0.000001)
            assertEquals(1_990.0, updated!!.initialStopLoss!!, 0.000001)
            assertEquals(2_012.0, updated!!.exitPrice!!, 0.000001)
        }
    }
}
