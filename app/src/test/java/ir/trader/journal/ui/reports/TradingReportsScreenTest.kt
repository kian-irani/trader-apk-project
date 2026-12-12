package ir.trader.journal.ui.reports

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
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
class TradingReportsScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun emptyAndLoadingReportStatesAreDistinct() {
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(trades = emptyList(), timezoneId = "Asia/Tehran", isLoading = true)
            }
        }
        compose.onNodeWithTag("trading_reports_loading").assertIsDisplayed()
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(trades = emptyList(), timezoneId = "Asia/Tehran", isLoading = false)
            }
        }
        compose.onNodeWithTag("trading_reports_empty").assertIsDisplayed()
    }

    @Test
    fun showsTradingMetricsFromRecordedTrades() {
        val now = System.currentTimeMillis()
        val trades = listOf(
            TradeRecord(
                id = "winner", symbol = "XAUUSD", direction = TradeDirection.BUY,
                entryPrice = 2000.0, stopLoss = 1990.0, exitPrice = 2020.0,
                openedAtEpochMillis = now - 3_600_000L, closedAtEpochMillis = now - 1_800_000L,
                profitLoss = 100.0, accountAlias = "Monta Primary", profitCurrencyCode = "USD",
            ),
            TradeRecord(
                id = "loser", symbol = "EURUSD", direction = TradeDirection.SELL,
                entryPrice = 1.1, stopLoss = 1.11, exitPrice = 1.12,
                openedAtEpochMillis = now - 7_200_000L, closedAtEpochMillis = now - 900_000L,
                profitLoss = -40.0, accountAlias = "Monta Primary", profitCurrencyCode = "USD",
            ),
        )
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(trades = trades, timezoneId = "Asia/Tehran", isLoading = false)
            }
        }

        compose.onNodeWithTag("trading_reports_header").assertIsDisplayed()
        compose.onNodeWithText("گزارش عملکرد معاملات").fetchSemanticsNode()
        compose.onNodeWithTag("report_overview_closed").assertTextContains("2")
        compose.onNodeWithTag("report_overview_scored").assertTextContains("2")
        compose.onNodeWithTag("report_overview_wins").assertTextContains("1")
        compose.onNodeWithTag("report_overview_win_rate").assertTextContains("50.0%")
        compose.onNodeWithTag("trading_reports_list").performScrollToNode(hasTestTag("report_net_winner"))
        compose.onNodeWithText("خالص سود/زیان").fetchSemanticsNode()
        compose.onNodeWithText("60 USD").fetchSemanticsNode()
        compose.onNodeWithText("ضریب سود").fetchSemanticsNode()
        compose.onNodeWithText("حساب: Monta Primary").fetchSemanticsNode()
        compose.onNodeWithText("ارز سود/زیان: USD").fetchSemanticsNode()
    }

    @Test
    fun keepsDifferentCurrenciesInSeparateReportGroups() {
        val now = System.currentTimeMillis()
        val trades = listOf(
            TradeRecord(
                id = "usd", symbol = "XAUUSD", direction = TradeDirection.BUY,
                entryPrice = 2000.0, exitPrice = 2010.0,
                openedAtEpochMillis = now - 3_600_000L, closedAtEpochMillis = now - 1_800_000L,
                profitLoss = 100.0, accountAlias = "Monta Primary", profitCurrencyCode = "USD",
            ),
            TradeRecord(
                id = "eur", symbol = "EURUSD", direction = TradeDirection.SELL,
                entryPrice = 1.1, exitPrice = 1.09,
                openedAtEpochMillis = now - 7_200_000L, closedAtEpochMillis = now - 900_000L,
                profitLoss = 40.0, accountAlias = "Monta Primary", profitCurrencyCode = "EUR",
            ),
        )
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(trades = trades, timezoneId = "Asia/Tehran", isLoading = false)
            }
        }

        compose.onNodeWithTag("trading_reports_list").performScrollToNode(hasTestTag("report_net_eur"))
        compose.onNodeWithTag("report_net_eur").assertTextContains("40 EUR")
        compose.onNodeWithTag("trading_reports_list").performScrollToNode(hasTestTag("report_net_usd"))
        compose.onNodeWithTag("report_net_usd").assertTextContains("100 USD")
    }

    @Test
    fun doesNotAggregateProfitLossWithoutAnExplicitCurrency() {
        val now = System.currentTimeMillis()
        val trades = listOf(
            TradeRecord(
                id = "known-usd", symbol = "XAUUSD", direction = TradeDirection.BUY,
                entryPrice = 2_000.0, exitPrice = 2_010.0,
                openedAtEpochMillis = now - 3_600_000L, closedAtEpochMillis = now - 1_800_000L,
                profitLoss = 100.0, accountAlias = "Monta Primary", profitCurrencyCode = "USD",
            ),
            TradeRecord(
                id = "unknown-currency", symbol = "EURUSD", direction = TradeDirection.SELL,
                entryPrice = 1.1, exitPrice = 1.09,
                openedAtEpochMillis = now - 7_200_000L, closedAtEpochMillis = now - 900_000L,
                profitLoss = 900.0, accountAlias = "Monta Primary",
            ),
        )
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(trades = trades, timezoneId = "Asia/Tehran", isLoading = false)
            }
        }

        compose.onNodeWithTag("trading_reports_list").performScrollToNode(hasTestTag("report_net_known-usd"))
        compose.onNodeWithTag("report_net_known-usd").assertTextContains("100 USD")
        compose.onNodeWithTag("trading_reports_list").performScrollToNode(hasTestTag("report_net_unknown-currency"))
        compose.onNodeWithTag("report_net_unknown-currency").assertTextContains("—")
        compose.onNodeWithText("نتیجهٔ ثبت‌شده بدون کد ارز: 1").fetchSemanticsNode()
        compose.onNodeWithText("سود ناخالص: — ارز نامشخص", substring = true).fetchSemanticsNode()
        compose.onNodeWithText("حداکثر افت سرمایه مطلق").fetchSemanticsNode()
    }


    @Test
    fun periodFiltersScopeTradesByTheirCloseTimeAndAllShowsFullHistory() {
        val now = System.currentTimeMillis()
        val trades = listOf(
            TradeRecord(
                id = "older-than-week", symbol = "XAUUSD", direction = TradeDirection.BUY,
                entryPrice = 2_000.0, exitPrice = 2_010.0,
                openedAtEpochMillis = now - 11L * 24L * 60L * 60L * 1000L,
                closedAtEpochMillis = now - 10L * 24L * 60L * 60L * 1000L,
                profitLoss = 200.0, accountAlias = "Period Test", profitCurrencyCode = "USD",
            ),
            TradeRecord(
                id = "within-week", symbol = "EURUSD", direction = TradeDirection.SELL,
                entryPrice = 1.1, exitPrice = 1.09,
                openedAtEpochMillis = now - 3L * 24L * 60L * 60L * 1000L,
                closedAtEpochMillis = now - 2L * 24L * 60L * 60L * 1000L,
                profitLoss = 100.0, accountAlias = "Period Test", profitCurrencyCode = "USD",
            ),
        )
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(trades = trades, timezoneId = "Asia/Tehran", isLoading = false)
            }
        }

        compose.onNodeWithText("۷ روز").performClick()
        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasTestTag("report_net_within-week"))
        compose.onNodeWithTag("report_net_within-week").assertTextContains("100 USD")

        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasText("همه"))
        compose.onNodeWithText("همه").performClick()
        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasTestTag("report_net_older-than-week"))
        compose.onNodeWithTag("report_net_older-than-week").assertTextContains("300 USD")
    }

    @Test
    fun showsEmptyStateWhenNoTradesExist() {
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(emptyList(), "Asia/Tehran", false)
            }
        }
        compose.onNodeWithText("داده‌ای برای این بازه وجود ندارد").fetchSemanticsNode()
    }
}
