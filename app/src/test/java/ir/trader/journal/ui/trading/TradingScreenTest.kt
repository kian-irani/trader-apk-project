package ir.trader.journal.ui.trading

import ir.trader.journal.ui.setContentWithActivityResultRegistryOwner

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import kotlinx.coroutines.CompletableDeferred
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale
import java.util.concurrent.atomic.AtomicReference
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import ir.trader.journal.ui.components.TraderStateTags
import androidx.compose.ui.test.assertContentDescriptionContains
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.model.TradeFilterCriteria
import ir.trader.journal.domain.model.TradeMistakeTag
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.model.TradeSetupRule
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5TradeSide
import ir.trader.journal.domain.trading.RuleEvaluation
import ir.trader.journal.domain.trading.RuleStatus
import ir.trader.journal.domain.trading.TradeRiskRule
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradingScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun riskAdvisoryBannerShowsWarningWithoutBlockingJournalContent() {
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradeRiskBanner(
                    listOf(RuleEvaluation(TradeRiskRule.MaxTradesPerDay(2), RuleStatus.WARNING, 2.0, 2.0)),
                )
            }
        }
        compose.onNodeWithTag("trade_risk_banner").assertIsDisplayed()
        compose.onNodeWithTag("risk_advisory_0").assertIsDisplayed()
    }

    @Test
    fun sameCompositionResizePreservesOpenTradeReviewSheet() {
        val widthState = AtomicReference<MutableState<Int>?>(null)
        val trade = TradeRecord(
            id = "resize-review",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = 10L,
        )
        compose.setContentWithActivityResultRegistryOwner {
            val width = remember { mutableStateOf(839) }
            widthState.set(width)
            val configuration = Configuration(LocalConfiguration.current).apply {
                screenWidthDp = width.value
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                TraderJournalTheme {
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

        compose.onNodeWithTag("trade_review_resize-review").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_review_sheet").assertIsDisplayed()
        assertEquals(0, compose.onAllNodesWithTag("trading_expanded_two_pane").fetchSemanticsNodes().size)

        compose.runOnIdle { widthState.get()!!.value = 840 }
        compose.waitForIdle()
        compose.onNodeWithTag("trading_expanded_two_pane").assertIsDisplayed()
        compose.onNodeWithTag("trade_review_sheet").assertIsDisplayed()

        compose.runOnIdle { widthState.get()!!.value = 839 }
        compose.waitForIdle()
        assertEquals(0, compose.onAllNodesWithTag("trading_expanded_two_pane").fetchSemanticsNodes().size)
        compose.onNodeWithTag("trade_review_sheet").assertIsDisplayed()
    }

    @Test
    fun expandedTradingPanesFollowLayoutDirectionDuringComposition() {
        val directionState = AtomicReference<MutableState<LayoutDirection>?>(null)
        compose.setContentWithActivityResultRegistryOwner {
            val direction = remember { mutableStateOf(LayoutDirection.Rtl) }
            directionState.set(direction)
            val configuration = Configuration(LocalConfiguration.current).apply {
                screenWidthDp = 840
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                TraderJournalTheme {
                    CompositionLocalProvider(LocalLayoutDirection provides direction.value) {
                        TradingScreen(emptyList(), "XAUUSD", false, {}, {})
                    }
                }
            }
        }

        compose.onNodeWithTag("trading_expanded_primary_pane").assertIsDisplayed()
        compose.onNodeWithTag("trading_expanded_history_pane").assertIsDisplayed()
        val rtlPrimaryLeft = compose.onNodeWithTag("trading_expanded_primary_pane")
            .fetchSemanticsNode().boundsInRoot.left
        val rtlHistoryLeft = compose.onNodeWithTag("trading_expanded_history_pane")
            .fetchSemanticsNode().boundsInRoot.left
        assertTrue("RTL places the first (primary) pane to the right", rtlPrimaryLeft > rtlHistoryLeft)

        compose.runOnIdle { directionState.get()!!.value = LayoutDirection.Ltr }
        compose.waitForIdle()
        val ltrPrimaryLeft = compose.onNodeWithTag("trading_expanded_primary_pane")
            .fetchSemanticsNode().boundsInRoot.left
        val ltrHistoryLeft = compose.onNodeWithTag("trading_expanded_history_pane")
            .fetchSemanticsNode().boundsInRoot.left
        assertTrue("LTR places the first (primary) pane to the left", ltrPrimaryLeft < ltrHistoryLeft)
    }

    @Test
    fun tradingErrorStateOffersRetryAndDoesNotShowAnEmptyHistoryMessage() {
        var retryCount = 0
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = emptyList(),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    loadError = "خواندن معاملات ناموفق بود.",
                    onRetry = { retryCount++ },
                )
            }
        }

        compose.onNodeWithTag("trading_error").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(TraderStateTags.RETRY).performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, retryCount) }
        assertTrue(compose.onAllNodesWithText("هنوز معامله‌ای ثبت نشده است.").fetchSemanticsNodes().isEmpty())
    }

    private fun renderTradingAtWidth(widthDp: Int) {
        compose.setContentWithActivityResultRegistryOwner {
            val configuration = Configuration(LocalConfiguration.current).apply {
                screenWidthDp = widthDp
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                TraderJournalTheme {
                    TradingScreen(emptyList(), "XAUUSD", false, {}, {})
                }
            }
        }
    }

    @Test
    fun expandedWidthSplitsTradingControlsAndHistoryPanes() {
        renderTradingAtWidth(840)

        compose.onNodeWithTag("trading_expanded_two_pane").assertIsDisplayed()
        compose.onNodeWithTag("trading_expanded_primary_pane").assertIsDisplayed()
        compose.onNodeWithTag("trading_expanded_history_pane").assertIsDisplayed()
    }

    @Test
    fun mediumWidthKeepsTradingInTheSingleColumnFlow() {
        renderTradingAtWidth(839)

        assertEquals(0, compose.onAllNodesWithTag("trading_expanded_two_pane").fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithTag("trading_expanded_primary_pane").fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithTag("trading_expanded_history_pane").fetchSemanticsNodes().size)
    }

    @Test
    fun tradingLoadingStateDoesNotShowAnEmptyHistoryMessage() {
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme { TradingScreen(emptyList(), "XAUUSD", true, {}, {}) }
        }
        compose.onNodeWithTag("trading_loading").assertIsDisplayed()
        compose.onNodeWithText("در حال بارگذاری معاملات…").assertIsDisplayed()
        assertEquals(0, compose.onAllNodesWithText("هنوز معامله‌ای ثبت نشده است.").fetchSemanticsNodes().size)
    }

    @Test fun emptyStateAndAddActionAreVisible() {
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme { TradingScreen(emptyList(), "XAUUSD", false, {}, {}) }
        }
        compose.onNodeWithText("هنوز معامله‌ای ثبت نشده است.").fetchSemanticsNode()
        compose.onNodeWithTag("trading_results_empty").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("mt5_inbox_empty").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_add").fetchSemanticsNode()
    }

    @Test fun mt5QueueWarningIsVisibleAndDismissible() {
        var dismissed = false
        compose.setContentWithActivityResultRegistryOwner {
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

        compose.onNodeWithTag("mt5_capture_warning").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("mt5_capture_warning_dismiss")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        compose.runOnIdle { assertTrue(dismissed) }
    }

    @Test
    fun reviewActionOpensSheetAndExplicitSaveSnapshotsTheSelectedSetup() {
        val trade = TradeRecord(
            id = "review-trade",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = 10L,
        )
        val setup = TradeSetup(
            id = "breakout",
            name = "Breakout",
            rules = listOf(
                TradeSetupRule("retest", "Retest"),
                TradeSetupRule("session", "Session"),
            ),
            createdAtEpochMillis = 1L,
        )
        var saved: TradeRecord? = null
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = listOf(trade),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    setups = listOf(setup),
                    onSaveTrade = { saved = it },
                    onDeleteTrade = {},
                )
            }
        }

        compose.onNodeWithTag("trade_review_review-trade").performScrollTo().performClick()
        compose.onNodeWithTag("trade_review_sheet").assertIsDisplayed()
        compose.onNodeWithTag("trade_review_sheet_content").assertIsDisplayed()
        compose.onNodeWithText("Breakout").performClick()
        compose.onNodeWithText("ورود از ترس جاماندن").performClick()
        compose.onNodeWithText("خیر").performClick()
        compose.onNodeWithText("ذخیره مرور").performClick()

        compose.runOnIdle {
            assertEquals("breakout", saved?.setupId)
            assertEquals(mapOf("retest" to "Retest", "session" to "Session"), saved?.setupRuleTitles)
            assertEquals(mapOf("retest" to false, "session" to false), saved?.setupChecklist)
            assertEquals(listOf(TradeMistakeTag.FOMO.name), saved?.mistakeTags)
            assertEquals(false, saved?.planAdherence)
        }
        assertEquals(0, compose.onAllNodesWithTag("trade_review_sheet").fetchSemanticsNodes().size)
    }

    @Test
    fun reviewSaveFailureStaysInSheetAndCanBeRetried() {
        val trade = TradeRecord(
            id = "review-retry",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = 10L,
        )
        var attempts = 0
        var saved: TradeRecord? = null
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = listOf(trade),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    onSaveReview = { reviewed ->
                        attempts++
                        if (attempts == 1) error("Simulated local write failure")
                        saved = reviewed
                    },
                )
            }
        }

        compose.onNodeWithTag("trade_review_review-retry").performScrollTo().performClick()
        compose.onNodeWithText("ذخیره مرور").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_review_save_error").assertIsDisplayed()
        compose.onNodeWithTag("trade_review_sheet").assertIsDisplayed()

        compose.onNodeWithText("ذخیره مرور").performClick()
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(2, attempts)
            assertEquals(trade.id, saved?.id)
        }
        assertEquals(0, compose.onAllNodesWithTag("trade_review_sheet").fetchSemanticsNodes().size)
    }

    @Test
    fun reviewSaveShowsProgressAndDisablesDuplicateSubmission() {
        val trade = TradeRecord(
            id = "review-saving",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = 10L,
        )
        val saveGate = CompletableDeferred<Unit>()
        var saved: TradeRecord? = null
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = listOf(trade),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    onSaveReview = { reviewed ->
                        saveGate.await()
                        saved = reviewed
                    },
                )
            }
        }

        compose.onNodeWithTag("trade_review_review-saving").performScrollTo().performClick()
        compose.onNodeWithText("ذخیره مرور").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("در حال ذخیره…").assertIsDisplayed().assertIsNotEnabled()

        saveGate.complete(Unit)
        compose.waitForIdle()
        compose.runOnIdle { assertEquals(trade.id, saved?.id) }
        assertEquals(0, compose.onAllNodesWithTag("trade_review_sheet").fetchSemanticsNodes().size)
    }

    @Test
    fun reviewSheetRemainsReachableInRtlAtLargeFontScale() {
        val trade = TradeRecord(
            id = "review-accessibility",
            symbol = "EURUSD",
            direction = TradeDirection.SELL,
            entryPrice = 1.1,
            openedAtEpochMillis = 10L,
        )
        var saved: TradeRecord? = null
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                CompositionLocalProvider(
                    LocalDensity provides Density(density = 1f, fontScale = 1.8f),
                    LocalLayoutDirection provides LayoutDirection.Rtl,
                ) {
                    TradingScreen(
                        trades = listOf(trade),
                        primarySymbol = "EURUSD",
                        isLoading = false,
                        onSaveTrade = { saved = it },
                        onDeleteTrade = {},
                    )
                }
            }
        }

        compose.onNodeWithTag("trade_review_review-accessibility").performScrollTo().performClick()
        compose.onNodeWithTag("trade_review_sheet").assertIsDisplayed()
        compose.onNodeWithText("ستاپ").assertIsDisplayed()
        compose.onNodeWithText("ذخیره مرور").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(trade.id, saved?.id) }
    }

    @Test
    fun reviewWithoutSetupsCanBeSavedWithoutTypingOrChangingTradeIdentity() {
        val trade = TradeRecord(
            id = "review-no-setup",
            symbol = "EURUSD",
            direction = TradeDirection.SELL,
            entryPrice = 1.1,
            openedAtEpochMillis = 10L,
        )
        var saved: TradeRecord? = null
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = listOf(trade),
                    primarySymbol = "EURUSD",
                    isLoading = false,
                    onSaveTrade = { saved = it },
                    onDeleteTrade = {},
                )
            }
        }

        compose.onNodeWithTag("trade_review_review-no-setup").performScrollTo().performClick()
        compose.onNodeWithText("هنوز ستاپی تعریف نشده است").assertIsDisplayed()
        compose.onNodeWithText("ذخیره مرور").performClick()

        compose.runOnIdle {
            assertEquals(trade.id, saved?.id)
            assertNull(saved?.setupId)
            assertEquals(emptyList<String>(), saved?.mistakeTags)
        }
    }

    @Test fun tradeSummaryShowsCalculatedRiskAndRMultiple() {
        val trade = TradeRecord(symbol="XAUUSD", direction=TradeDirection.BUY, entryPrice=2000.0,
            stopLoss=1990.0, takeProfit=2020.0, exitPrice=2010.0, profitLoss=10.0, openedAtEpochMillis=1)
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme { TradingScreen(listOf(trade), "XAUUSD", false, {}, {}) }
        }
        compose.onNodeWithText("XAUUSD • خرید").fetchSemanticsNode()
        compose.onNodeWithText("ریسک قیمتی: 10  |  نسبت سود به ریسک: 2.00").fetchSemanticsNode()
    }
    
    @Test
    fun tradingDashboardShowsCalculatedPerformanceMetricCards() {
        val openTrade = TradeRecord(
            id = "open-position",
            symbol = "US30",
            direction = TradeDirection.BUY,
            entryPrice = 42_000.0,
            openedAtEpochMillis = 5L,
        )
        val winningTrade = TradeRecord(
            id = "winner",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2000.0,
            exitPrice = 2010.0,
            profitLoss = 10.0,
            openedAtEpochMillis = 1L,
            closedAtEpochMillis = 2L,
            profitCurrencyCode = "USD",
        )
        val losingTrade = TradeRecord(
            id = "loser",
            symbol = "EURUSD",
            direction = TradeDirection.SELL,
            entryPrice = 1.1,
            exitPrice = 1.11,
            profitLoss = -5.0,
            openedAtEpochMillis = 3L,
            closedAtEpochMillis = 4L,
            profitCurrencyCode = "EUR",
        )
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(listOf(openTrade, winningTrade, losingTrade), "XAUUSD", false, {}, {})
            }
        }

        compose.onNodeWithTag("trade_metric_open").assertIsDisplayed()
        compose.onNodeWithTag("trade_metric_closed").assertIsDisplayed()
        compose.onNodeWithTag("trade_metric_scored").assertIsDisplayed()
        compose.onNodeWithTag("trade_metric_wins").assertIsDisplayed()
        compose.onNodeWithTag("trade_metric_win_rate").assertIsDisplayed()
        compose.onNodeWithTag("trade_metric_win_rate").assertContentDescriptionContains("50.0%", substring = true)
    }

    @Test
    fun tradingDashboardSeparatesOpenPositionsFromClosedResultsInEnglishDarkTheme() {
        val openTrade = TradeRecord(
            id = "open-status",
            symbol = "US30",
            direction = TradeDirection.BUY,
            entryPrice = 42_000.0,
            openedAtEpochMillis = 1L,
        )
        val closedTrade = TradeRecord(
            id = "closed-status",
            symbol = "XAUUSD",
            direction = TradeDirection.SELL,
            entryPrice = 2_000.0,
            exitPrice = 1_990.0,
            profitLoss = 10.0,
            openedAtEpochMillis = 2L,
            closedAtEpochMillis = 3L,
            profitCurrencyCode = "USD",
        )
        val mt5Event = Mt5PendingNotification(
            id = "english-mt5",
            accountTicket = "123456",
            eventKind = Mt5EventKind.DEAL,
            referenceTicket = "456",
            side = Mt5TradeSide.BUY,
            volume = 0.1,
            symbol = "US30",
            price = 42_001.0,
            stopLoss = 41_900.0,
            takeProfit = 42_100.0,
            profit = 1.5,
            profitCurrency = "USD",
            postedAtEpochMillis = 4L,
            capturedAtEpochMillis = 5L,
            reviewed = false,
        )
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme(themeMode = "dark", localeTag = "en-US") {
                TradingScreen(
                    trades = listOf(openTrade, closedTrade),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    pendingNotifications = listOf(mt5Event),
                )
            }
        }

        compose.onNodeWithText("Trading journal").assertIsDisplayed()
        compose.onNodeWithText("MT5 trading notifications").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Awaiting review: 1").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Ticket: 456").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Mark reviewed").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_metric_open").assertIsDisplayed()
        compose.onNodeWithTag("trade_open_section").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Open positions (1)").assertIsDisplayed()
        compose.onNodeWithTag("trade_card_open-status").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_status_open-status").assertIsDisplayed()
        compose.onNodeWithTag("trade_closed_section").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Closed trades (1)").assertIsDisplayed()
        compose.onNodeWithTag("trade_card_closed-status").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_status_closed-status").assertIsDisplayed()
        compose.onNodeWithText("Average realized R").assertIsDisplayed()
    }

    @Test fun tradeCardsKeepFinancialValuesInStableLtrFormat() {
        val trade = TradeRecord(
            symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2650.5,
            stopLoss = 2640.0, takeProfit = 2670.0, openedAtEpochMillis = 1,
        )
        compose.setContentWithActivityResultRegistryOwner {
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
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme { TradingScreen(listOf(usd, eur), "XAUUSD", false, {}, {}) }
        }

        compose.onNodeWithText("حساب: Monta Primary • ارز: USD").assertIsDisplayed()
        compose.onNodeWithText("حساب: Monta Primary • ارز: EUR").assertIsDisplayed()
        compose.onNodeWithTag("trade_group_net_usd")
            .assertIsDisplayed()
            .assertContentDescriptionContains("+100.00 USD", substring = true)
        compose.onNodeWithTag("trade_group_net_eur")
            .assertIsDisplayed()
            .assertContentDescriptionContains("+40.00 EUR", substring = true)
    }

    @Test fun tradeEditorSavesNormalizedAccountAliasAndIsoCurrency() {
        var saved: TradeRecord? = null
        compose.setContentWithActivityResultRegistryOwner {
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
        compose.setContentWithActivityResultRegistryOwner {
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
        compose.setContentWithActivityResultRegistryOwner {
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
        compose.setContentWithActivityResultRegistryOwner {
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
        compose.setContentWithActivityResultRegistryOwner {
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




    @Test
    fun autoAppliedCloseShowsAuditAndUndoOnlyUntilItIsUndone() {
        val autoApplied = Mt5PendingNotification(
            id = "auto-close-history",
            accountTicket = "123456",
            eventKind = Mt5EventKind.DEAL,
            referenceTicket = "987654",
            side = Mt5TradeSide.SELL,
            volume = 0.1,
            symbol = "XAUUSD",
            price = 2_650.5,
            stopLoss = null,
            takeProfit = null,
            profit = 12.5,
            profitCurrency = "USD",
            postedAtEpochMillis = 1_800_000_000_000L,
            capturedAtEpochMillis = 1_800_000_000_010L,
            reviewed = true,
            autoAppliedTradeId = "trade-auto",
            autoAppliedAction = "DEAL_CLOSE",
            autoAppliedBy = "RELATED_ORDER_TICKET",
            autoAppliedAtEpochMillis = 1_800_000_000_020L,
        )
        val undone = autoApplied.copy(
            id = "auto-close-undone",
            autoUndoneAtEpochMillis = 1_800_000_000_030L,
        )
        val undoRequests = mutableListOf<String>()

        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = emptyList(),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    recentReviewedNotifications = listOf(autoApplied, undone),
                    onUndoAutoApply = { undoRequests += it },
                )
            }
        }

        compose.onNodeWithTag("mt5_reviewed_auto-close-history").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(
            "ثبت خودکار برای معامله trade-auto • کلید تطبیق: شماره سفارش مرتبط",
        ).assertIsDisplayed()
        compose.onNodeWithTag("mt5_undo_auto_auto-close-history")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        compose.onNodeWithText("ثبت خودکار لغو شد").performScrollTo().assertIsDisplayed()
        assertTrue(
            compose.onAllNodesWithTag("mt5_undo_auto_auto-close-undone")
                .fetchSemanticsNodes().isEmpty(),
        )
        compose.runOnIdle { assertEquals(listOf("auto-close-history"), undoRequests) }
    }

    @Test
    fun tradeCanBeSavedWithIncompleteSetupChecklistAndOptionalPsychologyFields() {
        var saved: TradeRecord? = null
        val setup = TradeSetup(
            id = "setup-breakout",
            name = "Breakout",
            rules = listOf(
                TradeSetupRule("rule-session", "Trade in session"),
                TradeSetupRule("rule-retest", "Wait for retest"),
            ),
            createdAtEpochMillis = 1L,
        )
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = emptyList(),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = { saved = it },
                    onDeleteTrade = {},
                    setups = listOf(setup),
                )
            }
        }

        compose.onNodeWithTag("trade_add").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_entry_price").performScrollTo().performTextInput("2000")
        compose.onNodeWithTag("trade_setup_select_setup-breakout").performScrollTo().performClick()
        compose.onNodeWithTag("trade_setup_soft_warning").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_emotion_before_4").performScrollTo().performClick()
        compose.onNodeWithTag("trade_emotion_after_2").performScrollTo().performClick()
        compose.onNodeWithTag("trade_plan_adherence_no").performScrollTo().performClick()
        compose.onNodeWithTag("trade_mistake_FOMO").performScrollTo().performClick()
        compose.onNodeWithTag("trade_save").performClick()

        compose.runOnIdle {
            assertEquals("setup-breakout", saved?.setupId)
            assertEquals(
                mapOf("rule-session" to false, "rule-retest" to false),
                saved?.setupChecklist,
            )
            assertEquals(
                mapOf("rule-session" to "Trade in session", "rule-retest" to "Wait for retest"),
                saved?.setupRuleTitles,
            )
            assertEquals(4, saved?.emotionBefore)
            assertEquals(2, saved?.emotionAfter)
            assertEquals(listOf(TradeMistakeTag.FOMO.name), saved?.mistakeTags)
            assertEquals(false, saved?.planAdherence)
        }
    }

    @Test
    fun playbookSetupCanBeCreatedWithUserDefinedSoftRules() {
        var saved: TradeSetup? = null
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = emptyList(),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    onSaveSetup = { saved = it },
                )
            }
        }

        compose.onNodeWithTag("trade_setup_add").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_setup_name").performTextInput("London breakout")
        compose.onNodeWithTag("trade_setup_rules").performTextInput("Trade in session\nWait for retest")
        compose.onNodeWithTag("trade_setup_save").performClick()

        compose.runOnIdle {
            assertEquals("London breakout", saved?.name)
            assertEquals(listOf("Trade in session", "Wait for retest"), saved?.rules?.map { it.title })
            assertEquals(false, saved?.isArchived)
        }
    }

    @Test
    fun closeImportShowsAllMatchingSameSymbolPositionsAndWaitsForUserChoice() {
        var importedTradeId: String? = null
        val notification = Mt5PendingNotification(
            id = "ambiguous-close",
            accountTicket = "123456",
            eventKind = Mt5EventKind.DEAL,
            referenceTicket = "close-987",
            side = Mt5TradeSide.SELL,
            volume = 0.1,
            symbol = "XAUUSD",
            price = 2_650.0,
            stopLoss = null,
            takeProfit = null,
            profit = 0.0,
            profitCurrency = "USD",
            postedAtEpochMillis = 1_800_000_000_000L,
            capturedAtEpochMillis = 1_800_000_000_010L,
            reviewed = false,
        )
        val firstPosition = TradeRecord(
            id = "position-1",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_600.0,
            volume = 0.1,
            openedAtEpochMillis = 1_700_000_000_000L,
            mt5AccountTicket = "123456",
            accountAlias = "Monta Primary",
        )
        val secondPosition = TradeRecord(
            id = "position-2",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_610.0,
            volume = 0.1,
            openedAtEpochMillis = 1_710_000_000_000L,
            mt5AccountTicket = "123456",
            accountAlias = "Monta Secondary",
        )

        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = listOf(firstPosition, secondPosition),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    pendingNotifications = listOf(notification),
                    onImportAsCloseTrade = { _, tradeId -> importedTradeId = tradeId },
                )
            }
        }

        compose.onNodeWithText("ثبت خروج").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("معامله‌ای را که این اعلان می‌بندد انتخاب کنید:").assertIsDisplayed()
        compose.onNodeWithText("ورود 2,600 • حجم 0.1", substring = true).assertIsDisplayed()
        compose.onNodeWithText("ورود 2,610 • حجم 0.1", substring = true).assertIsDisplayed()
        compose.onNodeWithText("حساب ژورنال: Monta Primary").assertIsDisplayed()
        compose.onNodeWithText("حساب ژورنال: Monta Secondary").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { assertNull(importedTradeId) }
    }

    @Test
    fun normalizedPersianSearchFiltersTradeCardsWithoutLeavingTheDevice() {
        val match = TradeRecord(
            id = "search-match",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = 1_767_000_000_000L,
            closedAtEpochMillis = 1_767_000_100_000L,
            notes = "کتاب قیمت ۲۶۵۰",
        )
        val other = TradeRecord(
            id = "search-other",
            symbol = "EURUSD",
            direction = TradeDirection.SELL,
            entryPrice = 1.1,
            openedAtEpochMillis = 1_767_000_000_000L,
            closedAtEpochMillis = 1_767_000_100_000L,
            notes = "یادداشت نامرتبط",
        )

        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(listOf(match, other), "XAUUSD", false, {}, {})
            }
        }

        compose.onNodeWithTag("trade_filter_search")
            .performScrollTo()
            .performTextInput("كتاب ٢٦٥٠")
        compose.waitForIdle()

        compose.onNodeWithTag("trade_card_search-match").assertExists()
        assertTrue(compose.onAllNodesWithTag("trade_card_search-other").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun savedFilterCanBeAppliedToTheJournalList() {
        val matching = TradeRecord(
            id = "saved-filter-match",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = 1_767_000_000_000L,
        )
        val other = matching.copy(id = "saved-filter-other", symbol = "EURUSD")
        val saved = SavedTradeFilter(
            id = "saved-xau",
            name = "Gold only",
            criteria = TradeFilterCriteria(symbol = "XAU"),
            updatedAtEpochMillis = 10L,
        )

        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = listOf(matching, other),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    savedFilters = listOf(saved),
                )
            }
        }

        compose.onNodeWithTag("trade_saved_filter_saved-xau")
            .performScrollTo()
            .performClick()
        compose.waitForIdle()

        compose.onNodeWithTag("trade_card_saved-filter-match").assertExists()
        assertTrue(compose.onAllNodesWithTag("trade_card_saved-filter-other").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun exportRequiresPreviewAndExplainsRedactedFieldsBeforeOpeningSaf() {
        val trade = TradeRecord(
            id = "export-private-id",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = 1_767_000_000_000L,
            accountAlias = "PRIVATE_ACCOUNT_LABEL",
            mt5AccountTicket = "9988776655",
            notes = "PRIVATE_NOTE_CONTENT",
        )

        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(listOf(trade), "XAUUSD", false, {}, {})
            }
        }

        compose.onNodeWithTag("trade_filter_export").performScrollTo().performClick()
        compose.onNodeWithTag("trade_filter_export_preview").assertIsDisplayed()
        compose.onNodeWithTag("trade_filter_export_excluded").assertIsDisplayed()
        assertTrue(compose.onAllNodesWithText("PRIVATE_NOTE_CONTENT").fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithText("9988776655").fetchSemanticsNodes().isEmpty())
        compose.onNodeWithTag("trade_filter_export_confirm").assertHasClickAction()
    }

    @Test
    fun closeImportShowsReadOnlyPreviewForTheExplicitlySelectedCandidate() {
        val postedAt = 1_800_000_000_000L
        val notification = Mt5PendingNotification(
            id = "close-preview",
            accountTicket = "123456",
            eventKind = Mt5EventKind.DEAL,
            referenceTicket = "987",
            side = Mt5TradeSide.BUY,
            volume = 0.1,
            symbol = "XAUUSD",
            price = 2650.5,
            stopLoss = null,
            takeProfit = null,
            profit = 4.2,
            profitCurrency = "USD",
            postedAtEpochMillis = postedAt,
            capturedAtEpochMillis = postedAt + 10L,
            reviewed = false,
        )
        val openSell = TradeRecord(
            id = "linked-open-sell",
            symbol = "XAUUSD",
            direction = TradeDirection.SELL,
            entryPrice = 2660.0,
            volume = 0.1,
            openedAtEpochMillis = postedAt - 60_000L,
            mt5AccountTicket = "123456",
        )
        var approved = false
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme {
                TradingScreen(
                    trades = listOf(openSell),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    pendingNotifications = listOf(notification),
                    onImportAsCloseTrade = { _, tradeId ->
                        assertEquals(openSell.id, tradeId)
                        approved = true
                    },
                )
            }
        }

        compose.onNodeWithText("ثبت خروج").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue(compose.onAllNodesWithTag(Mt5PreviewTags.CARD).fetchSemanticsNodes().isEmpty())
        compose.onNodeWithTag("mt5_close_candidate_" + openSell.id).performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag(Mt5PreviewTags.CARD).performScrollTo().assertIsDisplayed()
        assertTrue(compose.onAllNodesWithTag(Mt5PreviewTags.APPROVE).fetchSemanticsNodes().isEmpty())
        assertTrue(compose.onAllNodesWithTag(Mt5PreviewTags.REJECT).fetchSemanticsNodes().isEmpty())
        compose.runOnIdle { assertEquals(false, approved) }
        compose.onNodeWithText("تأیید خروج").performClick()
        compose.runOnIdle { assertEquals(true, approved) }
    }



    @Test
    fun mt5EditDialogUsesEnglishResources() {
        val notification = sampleMt5PendingNotification()
        setEnglishContent {
            TraderJournalTheme(localeTag = "en-US") {
                Mt5InboxEditDialog(initial = notification, onDismiss = {}, onSave = {})
            }
        }

        compose.onNodeWithText("Edit MT5 notification").assertIsDisplayed()
        compose.onNodeWithText("Symbol").assertIsDisplayed()
        compose.onNodeWithText("Buy").assertIsDisplayed()
        compose.onNodeWithText("Sell").assertIsDisplayed()
        compose.onNodeWithText("Volume").assertIsDisplayed()
        compose.onNodeWithText("Price").assertIsDisplayed()
        compose.onNodeWithText("Stop loss").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Take profit").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Profit/loss (optional)").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Save corrections").assertIsDisplayed()
        compose.onNodeWithText("Cancel").assertIsDisplayed()
    }

    @Test
    fun mt5ClearHistoryConfirmationUsesEnglishResources() {
        setEnglishContent {
            TraderJournalTheme(localeTag = "en-US") {
                Mt5NotificationDialogHost(
                    showClearHistoryConfirmation = true,
                    importOpenTarget = null,
                    importCloseTarget = null,
                    trades = emptyList(),
                    onDismissClearHistory = {},
                    onConfirmClearHistory = {},
                    onDismissImportOpen = {},
                    onConfirmImportOpen = {},
                    onDismissImportClose = {},
                    onConfirmImportClose = { _, _ -> },
                )
            }
        }

        compose.onNodeWithText("Clear notification history").assertIsDisplayed()
        compose.onNodeWithText("Only reviewed events will be removed. Pending notifications will remain.").assertIsDisplayed()
        compose.onNodeWithText("Clear history").assertIsDisplayed()
        compose.onNodeWithText("Cancel").assertIsDisplayed()
    }

    @Test
    fun mt5OpenImportConfirmationUsesEnglishResources() {
        val notification = sampleMt5PendingNotification()
        setEnglishContent {
            TraderJournalTheme(localeTag = "en-US") {
                Mt5NotificationDialogHost(
                    showClearHistoryConfirmation = false,
                    importOpenTarget = notification,
                    importCloseTarget = null,
                    trades = emptyList(),
                    onDismissClearHistory = {},
                    onConfirmClearHistory = {},
                    onDismissImportOpen = {},
                    onConfirmImportOpen = {},
                    onDismissImportClose = {},
                    onConfirmImportClose = { _, _ -> },
                )
            }
        }

        compose.onNodeWithText("Add as an open trade").assertIsDisplayed()
        compose.onNodeWithText("Entry price:", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Volume:", substring = true).assertIsDisplayed()
        compose.onNodeWithText("This event will be added as a new trade only after you confirm.").assertIsDisplayed()
        compose.onNodeWithText("Confirm and add").assertIsDisplayed()
    }

    @Test
    fun mt5CloseImportWithoutCandidatesUsesEnglishResourcesAndStaysDisabled() {
        val notification = sampleMt5PendingNotification()
        setEnglishContent {
            TraderJournalTheme(localeTag = "en-US") {
                Mt5NotificationDialogHost(
                    showClearHistoryConfirmation = false,
                    importOpenTarget = null,
                    importCloseTarget = notification,
                    trades = emptyList(),
                    onDismissClearHistory = {},
                    onConfirmClearHistory = {},
                    onDismissImportOpen = {},
                    onConfirmImportOpen = {},
                    onDismissImportClose = {},
                    onConfirmImportClose = { _, _ -> },
                )
            }
        }

        compose.onNodeWithText("Add an exit to an existing trade").assertIsDisplayed()
        compose.onNodeWithText("No open trade matches the symbol, account, time and full volume. Keep the event in the inbox or review the trade details.")
            .performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Confirm exit").assertIsNotEnabled()
    }

    private fun sampleMt5PendingNotification(): Mt5PendingNotification = Mt5PendingNotification(
        id = "english-mt5-dialog",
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

    private fun setEnglishContent(content: @Composable () -> Unit) {
        compose.setContentWithActivityResultRegistryOwner {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("en-US"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                content()
            }
        }
    }

}
