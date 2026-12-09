package ir.trader.journal.ui.trading

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5TradeSide
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

    @Test fun mt5QueueWarningIsVisibleAndDismissible() {
        var dismissed = false
        compose.setContent {
            TraderJournalTheme {
                TradingScreen(
                    trades = emptyList(),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    mt5CaptureWarning = Mt5CaptureWarning.QUEUE_FULL,
                    onDismissMt5CaptureWarning = { dismissed = true },
                )
            }
        }

        compose.onNodeWithTag("mt5_capture_warning").assertIsDisplayed()
        compose.onNodeWithTag("mt5_capture_warning_dismiss")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        compose.runOnIdle { assertTrue(dismissed) }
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
    
    @Test fun tradeSummaryKeepsDifferentCurrencyBucketsSeparate() {
        val usd = TradeRecord(
            id = "usd", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 2000.0, exitPrice = 2010.0, profitLoss = 100.0,
            openedAtEpochMillis = 1L, closedAtEpochMillis = 2L,
            accountAlias = "Monta Primary", profitCurrencyCode = "USD",
        )
        val eur = TradeRecord(
            id = "eur", symbol = "EURUSD", direction = TradeDirection.SELL,
            entryPrice = 1.1, exitPrice = 1.09, profitLoss = 40.0,
            openedAtEpochMillis = 3L, closedAtEpochMillis = 4L,
            accountAlias = "Monta Primary", profitCurrencyCode = "EUR",
        )
        compose.setContent {
            TraderJournalTheme { TradingScreen(listOf(usd, eur), "XAUUSD", false, {}, {}) }
        }

        compose.onNodeWithText("حساب: Monta Primary  •  ارز: USD").fetchSemanticsNode()
        compose.onNodeWithText("حساب: Monta Primary  •  ارز: EUR").fetchSemanticsNode()
        compose.onNodeWithText("خالص: 100  •  برد: 1  •  نرخ برد: 100.0%").fetchSemanticsNode()
        compose.onNodeWithText("خالص: 40  •  برد: 1  •  نرخ برد: 100.0%").fetchSemanticsNode()
    }

    @Test fun tradeEditorSavesNormalizedAccountAliasAndIsoCurrency() {
        var saved: TradeRecord? = null
        compose.setContent {
            TraderJournalTheme {
                TradingScreen(emptyList(), "XAUUSD", false, { saved = it }, {})
            }
        }
        compose.onNodeWithTag("trade_add").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_entry_price").performScrollTo().performTextInput("2000")
        compose.onNodeWithTag("trade_account_alias").performScrollTo().performTextInput("  Monta   Primary ")
        compose.onNodeWithTag("trade_profit_currency").performScrollTo().performTextInput("usd")
        compose.onNodeWithText("ذخیره").performClick()

        compose.runOnIdle {
            assertEquals("Monta Primary", saved?.accountAlias)
            assertEquals("USD", saved?.profitCurrencyCode)
        }
    }

    @Test fun tradeEditorRejectsUnknownCurrencyCode() {
        var saved: TradeRecord? = null
        compose.setContent {
            TraderJournalTheme {
                TradingScreen(emptyList(), "XAUUSD", false, { saved = it }, {})
            }
        }
        compose.onNodeWithTag("trade_add").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_entry_price").performScrollTo().performTextInput("2000")
        compose.onNodeWithTag("trade_profit_currency").performScrollTo().performTextInput("ZZZ")
        compose.onNodeWithText("ذخیره").performClick()

        compose.onNodeWithText("کد ارز معتبر ISO 4217 وارد کنید.").fetchSemanticsNode()
        compose.runOnIdle { assertNull(saved) }
    }

    @Test fun pendingMt5NotificationShowsReviewEditAndDiscardActions() {
        val notification = Mt5PendingNotification(
            id = "inbox-1",
            accountTicket = "123456",
            eventKind = Mt5EventKind.DEAL,
            referenceTicket = "987",
            side = Mt5TradeSide.BUY,
            volume = 0.1,
            symbol = "XAUUSD",
            price = 2650.5,
            stopLoss = 2640.0,
            takeProfit = 2670.0,
            profit = 4.2,
            profitCurrency = "USD",
            postedAtEpochMillis = 1_800_000_000_000L,
            capturedAtEpochMillis = 1_800_000_000_010L,
            reviewed = false,
        )
        compose.setContent {
            TraderJournalTheme {
                TradingScreen(
                    trades = emptyList(),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    pendingNotifications = listOf(notification),
                    onReviewNotification = {},
                    onDiscardNotification = {},
                )
            }
        }
        compose.onNodeWithText("XAUUSD • خرید • DEAL").fetchSemanticsNode()
        compose.onNodeWithText("اصلاح اطلاعات").fetchSemanticsNode()
        compose.onNodeWithText("ثبت معامله باز").assertHasClickAction()
        compose.onNodeWithText("ثبت خروج").assertHasClickAction()
        compose.onNodeWithText("بررسی شد").assertHasClickAction()
        compose.onNodeWithText("حذف").assertHasClickAction()
    }

    @Test fun orderMt5NotificationOffersReviewButNoJournalImportActions() {
        val notification = Mt5PendingNotification(
            id = "order-inbox-1",
            accountTicket = "123456",
            eventKind = Mt5EventKind.ORDER,
            referenceTicket = "987",
            side = Mt5TradeSide.BUY,
            volume = 0.1,
            symbol = "XAUUSD",
            price = 2650.5,
            stopLoss = 2640.0,
            takeProfit = 2670.0,
            profit = null,
            profitCurrency = null,
            postedAtEpochMillis = 1_800_000_000_000L,
            capturedAtEpochMillis = 1_800_000_000_010L,
            reviewed = false,
        )
        compose.setContent {
            TraderJournalTheme {
                TradingScreen(
                    trades = emptyList(),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    pendingNotifications = listOf(notification),
                    onReviewNotification = {},
                    onDiscardNotification = {},
                )
            }
        }
        compose.onNodeWithText("XAUUSD • خرید • ORDER").fetchSemanticsNode()
        compose.onNodeWithText("اصلاح اطلاعات").assertHasClickAction()
        assertTrue(compose.onAllNodesWithText("ثبت معامله باز").fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithText("ثبت خروج").fetchSemanticsNodes().isEmpty())
        compose.onNodeWithText("بررسی شد").assertHasClickAction()
        compose.onNodeWithText("حذف").assertHasClickAction()
    }

    @Test fun mt5CloseDialogOnlyShowsCandidatesMatchingRepositoryGuards() {
        val notification = Mt5PendingNotification(
            id = "close-candidate-event", accountTicket = "123456", eventKind = Mt5EventKind.DEAL,
            referenceTicket = "999", side = Mt5TradeSide.SELL, volume = 0.1, symbol = "XAUUSD",
            price = 2650.0, stopLoss = null, takeProfit = null, profit = null, profitCurrency = null,
            postedAtEpochMillis = 1_800_000_000_000L, capturedAtEpochMillis = 1_800_000_000_010L,
            reviewed = false,
        )
        val sameAccount = TradeRecord(
            id = "same-account", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 2600.0, volume = 0.1, openedAtEpochMillis = 1_700_000_000_000L,
            mt5AccountTicket = "123456",
        )
        val unboundManual = TradeRecord(
            id = "unbound-manual", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 2590.0, volume = 0.1, openedAtEpochMillis = 1_700_000_000_000L,
        )
        val wrongVolume = TradeRecord(
            id = "wrong-volume", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 2580.0, volume = 0.2, openedAtEpochMillis = 1_700_000_000_000L,
            mt5AccountTicket = "123456",
        )
        val wrongAccount = TradeRecord(
            id = "wrong-account", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 2570.0, volume = 0.1, openedAtEpochMillis = 1_700_000_000_000L,
            mt5AccountTicket = "654321",
        )
        val openedAfterEvent = TradeRecord(
            id = "opened-after-event", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 2560.0, volume = 0.1, openedAtEpochMillis = 1_900_000_000_000L,
            mt5AccountTicket = "123456",
        )
        val alreadyClosed = TradeRecord(
            id = "already-closed", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 2550.0, exitPrice = 2560.0, volume = 0.1,
            openedAtEpochMillis = 1_700_000_000_000L, closedAtEpochMillis = 1_750_000_000_000L,
            mt5AccountTicket = "123456",
        )
        compose.setContent {
            TraderJournalTheme {
                TradingScreen(
                    trades = listOf(sameAccount, unboundManual, wrongVolume, wrongAccount, openedAfterEvent, alreadyClosed),
                    primarySymbol = "XAUUSD", isLoading = false, onSaveTrade = {}, onDeleteTrade = {},
                    pendingNotifications = listOf(notification), onReviewNotification = {}, onDiscardNotification = {},
                )
            }
        }
        compose.onNodeWithText("ثبت خروج").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("ثبت خروج روی معامله موجود").fetchSemanticsNode()
        assertTrue(compose.onAllNodesWithText("حساب MT5: 123456", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(compose.onAllNodesWithText("تیکت مرجع: 999", substring = true, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        compose.onNodeWithTag("mt5_close_candidate_same-account", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("mt5_close_candidate_unbound-manual", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        assertTrue(compose.onAllNodesWithTag("mt5_close_candidate_wrong-volume", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithTag("mt5_close_candidate_wrong-account", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithTag("mt5_close_candidate_opened-after-event", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithTag("mt5_close_candidate_already-closed", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
    }

    @Test fun reviewedHistoryCanBeClearedWithoutClearingPendingItems() {
        var cleared = false
        val reviewed = Mt5PendingNotification(
            id = "reviewed-1",
            accountTicket = "123456",
            eventKind = Mt5EventKind.DEAL,
            referenceTicket = "987",
            side = Mt5TradeSide.BUY,
            volume = 0.1,
            symbol = "XAUUSD",
            price = 2650.5,
            stopLoss = null,
            takeProfit = null,
            profit = null,
            profitCurrency = null,
            postedAtEpochMillis = 1_800_000_000_000L,
            capturedAtEpochMillis = 1_800_000_000_010L,
            reviewed = true,
        )
        compose.setContent {
            TraderJournalTheme {
                TradingScreen(
                    trades = emptyList(),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    recentReviewedNotifications = listOf(reviewed),
                    onClearReviewedHistory = { cleared = true },
                )
            }
        }

        compose.onNodeWithTag("mt5_clear_reviewed_history").performScrollTo().assertIsDisplayed().assertHasClickAction().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("پاک‌سازی تاریخچه اعلان‌ها", substring = false).fetchSemanticsNode()
        compose.onNodeWithTag("mt5_confirm_clear_reviewed_history").assertHasClickAction().performClick()
        compose.waitForIdle()
        compose.runOnIdle { assertTrue(cleared) }
    }


}
