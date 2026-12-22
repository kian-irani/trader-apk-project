package ir.trader.journal.ui.reports

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.ui.theme.TraderJournalTheme
import ir.trader.journal.ui.components.TraderStateTags
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fa")
class TradingReportsScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun loadingReportStateShowsLoadingIndicator() {
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(trades = emptyList(), timezoneId = "Asia/Tehran", isLoading = true)
            }
        }
        compose.onNodeWithTag("trading_reports_loading").assertIsDisplayed()
    }

    @Test
    fun emptyReportStateShowsNoDataContent() {
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(trades = emptyList(), timezoneId = "Asia/Tehran", isLoading = false)
            }
        }
        compose.onNodeWithTag("trading_reports_empty").assertIsDisplayed()
    }

    @Test
    fun reportErrorStateOffersRetryAndDoesNotShowNoDataState() {
        var retryCount = 0
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(
                    trades = emptyList(),
                    timezoneId = "Asia/Tehran",
                    isLoading = false,
                    loadError = "خواندن گزارش ناموفق بود.",
                    onRetry = { retryCount++ },
                )
            }
        }

        compose.onNodeWithTag("trading_reports_error").assertIsDisplayed()
        compose.onNodeWithTag(TraderStateTags.RETRY).performClick()
        compose.runOnIdle { assertEquals(1, retryCount) }
        assertEquals(0, compose.onAllNodesWithTag("trading_reports_empty").fetchSemanticsNodes().size)
    }

    @Test
    fun reportsRiskDrawdownAndSmallSampleWarningFromRecordedTrades() {
        val now = System.currentTimeMillis()
        val trades = listOf(
            TradeRecord(
                id = "risk-win", symbol = "XAUUSD", direction = TradeDirection.BUY,
                entryPrice = 100.0, stopLoss = 90.0, exitPrice = 120.0,
                openedAtEpochMillis = now - 3_000L, closedAtEpochMillis = now - 2_000L,
                profitLoss = 100.0, accountAlias = "Risk Test", profitCurrencyCode = "USD",
            ),
            TradeRecord(
                id = "risk-loss", symbol = "XAUUSD", direction = TradeDirection.BUY,
                entryPrice = 100.0, stopLoss = 90.0, exitPrice = 90.0,
                openedAtEpochMillis = now - 1_500L, closedAtEpochMillis = now - 1_000L,
                profitLoss = -50.0, accountAlias = "Risk Test", profitCurrencyCode = "USD",
            ),
        )
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(
                    trades = trades,
                    timezoneId = "Asia/Tehran",
                    isLoading = false,
                    nowEpochMillis = now,
                )
            }
        }

        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasTestTag("report_maximum_drawdown_r"))
        compose.onNodeWithTag("report_maximum_drawdown_r").assertTextContains("1.00R")
        compose.onNodeWithTag("report_maximum_loss_streak").assertTextContains("1")
        compose.onNodeWithTag("report_small_sample_warning").assertIsDisplayed()
        compose.onNodeWithText("معاملات دارای R معتبر: ۲").assertIsDisplayed()
    }

    @Test
    fun sevenDayPeriodUsesLocalCalendarMidnightAcrossSpringDstBoundary() {
        val zone = ZoneId.of("America/New_York")
        val now = ZonedDateTime.of(2026, 3, 8, 12, 0, 0, 0, zone).toInstant().toEpochMilli()
        val boundary = LocalDate.of(2026, 3, 2)
        val justBefore = boundary.minusDays(1).atTime(23, 59).atZone(zone).toInstant().toEpochMilli()
        val atBoundary = boundary.atStartOfDay(zone).toInstant().toEpochMilli()
        val trades = listOf(
            TradeRecord(
                id = "before-window", symbol = "XAUUSD", direction = TradeDirection.BUY,
                entryPrice = 2_000.0, exitPrice = 2_010.0,
                openedAtEpochMillis = justBefore - 60_000L, closedAtEpochMillis = justBefore,
                profitLoss = 500.0, accountAlias = "Window Test", profitCurrencyCode = "USD",
            ),
            TradeRecord(
                id = "inside-window", symbol = "EURUSD", direction = TradeDirection.SELL,
                entryPrice = 1.1, exitPrice = 1.09,
                openedAtEpochMillis = atBoundary - 60_000L, closedAtEpochMillis = atBoundary,
                profitLoss = 100.0, accountAlias = "Window Test", profitCurrencyCode = "USD",
            ),
        )
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(
                    trades = trades,
                    timezoneId = zone.id,
                    isLoading = false,
                    nowEpochMillis = now,
                    localeTag = "en-US",
                )
            }
        }

        compose.onNodeWithText("۷ روز").performClick()
        compose.onNodeWithText("شروع بازه: 2026/03/02").assertIsDisplayed()
        compose.onNodeWithTag("report_net_inside-window").assertTextContains("+100.00 USD")
        assertEquals(
            0,
            compose.onAllNodesWithTag("report_net_before-window").fetchSemanticsNodes().size,
        )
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
        compose.onNodeWithTag("report_net_winner").assertTextContains("+60.00 USD")
        compose.onNodeWithText("ضریب سود").fetchSemanticsNode()
        compose.onNodeWithText("حساب: Monta Primary").fetchSemanticsNode()
        compose.onNodeWithText("ارز سود/زیان: USD").fetchSemanticsNode()
    }

    @Test
    fun profileLinkedAccountsWithSameAliasRenderSeparateProfileNamesAndMetrics() {
        val now = System.currentTimeMillis()
        val accountProfiles = listOf(
            TradingAccountProfile(
                id = "account-a",
                name = "Demo Account A",
                currencyCode = "USD",
                createdAtEpochMillis = 1L,
                updatedAtEpochMillis = 1L,
            ),
            TradingAccountProfile(
                id = "account-b",
                name = "Demo Account B",
                currencyCode = "USD",
                createdAtEpochMillis = 1L,
                updatedAtEpochMillis = 1L,
            ),
        )
        val trades = listOf(
            TradeRecord(
                id = "profile-trade-a",
                symbol = "XAUUSD",
                direction = TradeDirection.BUY,
                entryPrice = 100.0,
                exitPrice = 110.0,
                openedAtEpochMillis = now - 3_000L,
                closedAtEpochMillis = now - 2_000L,
                profitLoss = 100.0,
                accountAlias = "Shared Alias",
                accountProfileId = "account-a",
                profitCurrencyCode = "USD",
            ),
            TradeRecord(
                id = "profile-trade-b",
                symbol = "XAUUSD",
                direction = TradeDirection.BUY,
                entryPrice = 100.0,
                exitPrice = 105.0,
                openedAtEpochMillis = now - 1_500L,
                closedAtEpochMillis = now - 1_000L,
                profitLoss = 25.0,
                accountAlias = "Shared Alias",
                accountProfileId = "account-b",
                profitCurrencyCode = "USD",
            ),
        )

        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(
                    trades = trades,
                    timezoneId = "Asia/Tehran",
                    isLoading = false,
                    nowEpochMillis = now,
                    accountProfiles = accountProfiles,
                )
            }
        }

        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasTestTag("report_net_profile-trade-a"))
        compose.onNodeWithText("حساب: Demo Account A").assertIsDisplayed()
        compose.onNodeWithTag("report_net_profile-trade-a").assertTextContains("+100.00 USD")

        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasTestTag("report_net_profile-trade-b"))
        compose.onNodeWithText("حساب: Demo Account B").assertIsDisplayed()
        compose.onNodeWithTag("report_net_profile-trade-b").assertTextContains("+25.00 USD")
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
        compose.onNodeWithTag("report_net_eur").assertTextContains("+40.00 EUR")
        compose.onNodeWithTag("trading_reports_list").performScrollToNode(hasTestTag("report_net_usd"))
        compose.onNodeWithTag("report_net_usd").assertTextContains("+100.00 USD")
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
        compose.onNodeWithTag("report_net_known-usd").assertTextContains("+100.00 USD")
        compose.onNodeWithTag("trading_reports_list").performScrollToNode(hasTestTag("report_net_unknown-currency"))
        compose.onNodeWithTag("report_net_unknown-currency").assertTextContains("—")
        compose.onNodeWithText("نتیجه ثبت‌شده بدون کد ارز: ۱").fetchSemanticsNode()
        compose.onNodeWithText("سود ناخالص: — ارز نامشخص", substring = true).fetchSemanticsNode()
        compose.onNodeWithText("حداکثر افت سرمایه مطلق").fetchSemanticsNode()
    }


    @Test
    fun weekdayBreakdownUsesCloseDateInTheSelectedLocalTimezone() {
        val zone = ZoneId.of("Asia/Tehran")
        val saturday = LocalDate.of(2026, 12, 12).atTime(10, 0).atZone(zone).toInstant().toEpochMilli()
        val monday = LocalDate.of(2026, 12, 14).atTime(10, 0).atZone(zone).toInstant().toEpochMilli()
        val trades = listOf(
            TradeRecord(
                id = "saturday", symbol = "XAUUSD", direction = TradeDirection.BUY,
                entryPrice = 2_000.0, exitPrice = 2_010.0,
                openedAtEpochMillis = saturday - 60_000L, closedAtEpochMillis = saturday,
                profitLoss = 75.0, accountAlias = "Weekday Test", profitCurrencyCode = "USD",
            ),
            TradeRecord(
                id = "monday", symbol = "XAUUSD", direction = TradeDirection.BUY,
                entryPrice = 2_000.0, exitPrice = 2_010.0,
                openedAtEpochMillis = monday - 60_000L, closedAtEpochMillis = monday,
                profitLoss = 25.0, accountAlias = "Weekday Test", profitCurrencyCode = "USD",
            ),
        )
        val now = LocalDate.of(2026, 12, 14).atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(
                    trades = trades,
                    timezoneId = zone.id,
                    isLoading = false,
                    nowEpochMillis = now,
                )
            }
        }

        compose.onNodeWithText("همه").performClick()
        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasText("عملکرد بر اساس روز هفته"))
        compose.onNodeWithText("عملکرد بر اساس روز هفته").assertIsDisplayed()
        compose.onNodeWithTag("report_weekday_saturday").assertTextContains("+75.00 USD")
        compose.onNodeWithTag("report_weekday_monday").assertTextContains("+25.00 USD")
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
        compose.onNodeWithTag("report_net_within-week").assertTextContains("+100.00 USD")

        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasText("همه"))
        compose.onNodeWithText("همه").performClick()
        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasTestTag("report_net_older-than-week"))
        compose.onNodeWithTag("report_net_older-than-week").assertTextContains("+300.00 USD")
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


    @Test
    fun openTradesShowExplicitEmptyTimeBreakdownsAndAStableEmptyGrid() {
        val now = java.time.Instant.parse("2026-01-10T12:00:00Z").toEpochMilli()
        val openTrade = TradeRecord(
            id = "still-open",
            symbol = "XAUUSD",
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            openedAtEpochMillis = now - 60_000L,
            accountAlias = "Open-only",
            profitCurrencyCode = "USD",
        )
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(
                    trades = listOf(openTrade),
                    timezoneId = "Asia/Tehran",
                    isLoading = false,
                    nowEpochMillis = now,
                )
            }
        }

        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasTestTag("report_cumulative_r_sparkline"))
        compose.onNodeWithTag("report_cumulative_r_sparkline")
            .assertContentDescriptionContains("برای رسم روند", substring = true)
        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasTestTag("report_session_empty"))
        compose.onNodeWithTag("report_session_empty").assertIsDisplayed()
        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasTestTag("report_heatmap_empty"))
        compose.onNodeWithTag("report_heatmap_empty").assertIsDisplayed()
        assertEquals(
            168,
            compose.onAllNodesWithTag("report_heatmap_cell").fetchSemanticsNodes().size,
        )
    }

    @Test
    fun cumulativeRealizedRTrendUsesOnlyClosedTradesWithValidRisk() {
        val now = java.time.Instant.parse("2026-01-10T12:00:00Z").toEpochMilli()
        val earlyLoss = TradeRecord(
            id = "r-early-loss", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 100.0, stopLoss = 90.0, exitPrice = 90.0,
            openedAtEpochMillis = now - 3_000L, closedAtEpochMillis = now - 2_000L,
            profitLoss = -10.0, accountAlias = "R Trend", profitCurrencyCode = "USD",
        )
        val lateWin = TradeRecord(
            id = "r-late-win", symbol = "EURUSD", direction = TradeDirection.SELL,
            entryPrice = 100.0, stopLoss = 110.0, exitPrice = 90.0,
            openedAtEpochMillis = now - 1_500L, closedAtEpochMillis = now - 1_000L,
            profitLoss = 10.0, accountAlias = "R Trend", profitCurrencyCode = "USD",
        )
        val missingRisk = TradeRecord(
            id = "r-no-stop", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 100.0, exitPrice = 105.0,
            openedAtEpochMillis = now - 900L, closedAtEpochMillis = now - 500L,
            profitLoss = 5.0, accountAlias = "R Trend", profitCurrencyCode = "USD",
        )
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(
                    trades = listOf(lateWin, missingRisk, earlyLoss),
                    timezoneId = "Asia/Tehran",
                    isLoading = false,
                    nowEpochMillis = now,
                )
            }
        }

        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasTestTag("report_cumulative_r_sparkline"))
        compose.onNodeWithTag("report_cumulative_r_sparkline")
            .assertContentDescriptionContains("حساب R Trend", substring = true)
            .assertContentDescriptionContains("تعداد نقاط معتبر: ۲", substring = true)
    }

    @Test
    fun oneValidClosedTradeUsesTheSparklineEmptyStateInsteadOfDrawingAOnePointChart() {
        val now = java.time.Instant.parse("2026-01-10T12:00:00Z").toEpochMilli()
        val single = TradeRecord(
            id = "single-r-point", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 100.0, stopLoss = 90.0, exitPrice = 110.0,
            openedAtEpochMillis = now - 2_000L, closedAtEpochMillis = now - 1_000L,
            profitLoss = 10.0, accountAlias = "Single Point", profitCurrencyCode = "USD",
        )
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(
                    trades = listOf(single),
                    timezoneId = "Asia/Tehran",
                    isLoading = false,
                    nowEpochMillis = now,
                )
            }
        }

        compose.onNodeWithTag("trading_reports_list")
            .performScrollToNode(hasTestTag("report_cumulative_r_sparkline"))
        compose.onNodeWithTag("report_cumulative_r_sparkline")
            .assertContentDescriptionContains("برای رسم روند", substring = true)
    }

    @Test
    fun rendersSessionBreakdownAndLocalHourHeatCellsWithSmallSampleNotice() {
        val now = java.time.Instant.parse("2026-01-10T12:00:00Z").toEpochMilli()
        val close = java.time.Instant.parse("2026-01-05T09:00:00Z").toEpochMilli()
        val trade = TradeRecord(
            id = "time-cell", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 2_000.0, exitPrice = 2_001.0,
            openedAtEpochMillis = close - 60_000, closedAtEpochMillis = close,
            profitLoss = 12.0, accountAlias = "Time Test", profitCurrencyCode = "USD",
        )
        compose.setContent {
            TraderJournalTheme {
                TradingReportsScreen(listOf(trade), "Europe/London", false, nowEpochMillis = now)
            }
        }

        compose.onNodeWithTag("trading_reports_list").performScrollToNode(hasTestTag("report_session_london"))
        compose.onNodeWithTag("report_session_london").assertIsDisplayed()
        compose.onNodeWithTag("report_heatmap_grid").assertExists()
        compose.onNodeWithTag("report_heatmap_hour_9").assertTextEquals("۰۹")
        compose.onNodeWithTag("report_heatmap_hour_23").assertTextEquals("۲۳")
        compose.onNodeWithTag("report_heat_monday_9")
            .assertContentDescriptionContains("دوشنبه ساعت", substring = true)
            .assertContentDescriptionContains("معاملات بسته:", substring = true)
            .assertContentDescriptionContains("۰۹:۰۰", substring = true)
        compose.onNodeWithTag("report_heat_saturday_0").assertExists()
        compose.onNodeWithTag("report_heatmap_hour_23").assertExists()
        assertEquals(
            168,
            compose.onAllNodesWithTag("report_heatmap_cell").fetchSemanticsNodes().size,
        )
        listOf("saturday", "sunday", "monday", "tuesday", "wednesday", "thursday", "friday")
            .forEach { day -> compose.onNodeWithTag("report_heatmap_row_$day").assertExists() }
        compose.onNodeWithTag("report_heatmap_sample_warning").assertExists()
        compose.onNodeWithText("کمتر از ۳۰ معامله دارای نتیجه؛ فقط توصیفی است.").assertExists()
    }

    @Test
    fun heatmapHourAxisAndTalkBackUseEnglishDigits() {
        val now = java.time.Instant.parse("2026-01-10T12:00:00Z").toEpochMilli()
        val close = java.time.Instant.parse("2026-01-05T09:00:00Z").toEpochMilli()
        val trade = TradeRecord(
            id = "time-cell-en", symbol = "XAUUSD", direction = TradeDirection.BUY,
            entryPrice = 2_000.0, exitPrice = 2_001.0,
            openedAtEpochMillis = close - 60_000, closedAtEpochMillis = close,
            profitLoss = 12.0, accountAlias = "Time Test", profitCurrencyCode = "USD",
        )
        compose.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                TradingReportsScreen(listOf(trade), "Europe/London", false, nowEpochMillis = now)
            }
        }

        compose.onNodeWithTag("trading_reports_list").performScrollToNode(hasTestTag("report_session_london"))
        compose.onNodeWithTag("report_heatmap_hour_9").assertTextEquals("09")
        compose.onNodeWithTag("report_heatmap_hour_23").assertTextEquals("23")
        compose.onNodeWithTag("report_heat_monday_9")
            .assertContentDescriptionContains("Monday at 09:00", substring = true)
    }
}
