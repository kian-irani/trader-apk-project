package ir.trader.journal.ui.reports

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.runtime.CompositionLocalProvider
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.FinanceKind
import ir.trader.journal.domain.model.FinanceTransaction
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.NutritionEntry
import ir.trader.journal.domain.model.WorkoutSession
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.SleepRecord
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LifeAndFinanceReportsScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun reportLoadingStateIsExplicit() {
        setPersianContent {
            TraderJournalTheme {
                LifeAndFinanceReportsScreen(
                    trades = emptyList(), sleepRecords = emptyList(), habits = emptyList(),
                    habitLogs = emptyList(), workoutSessions = emptyList(), hydrationEntries = emptyList(),
                    nutritionEntries = emptyList(), focusSessions = emptyList(), financeTransactions = emptyList(),
                    timezoneId = "Asia/Tehran", isLoading = true,
                )
            }
        }
        compose.onNodeWithTag("reports_loading").assertIsDisplayed()
    }

    @Test
    fun reportDisabledStateIsExplicit() {
        setPersianContent {
            TraderJournalTheme {
                LifeAndFinanceReportsScreen(
                    trades = emptyList(), sleepRecords = emptyList(), habits = emptyList(),
                    habitLogs = emptyList(), workoutSessions = emptyList(), hydrationEntries = emptyList(),
                    nutritionEntries = emptyList(), focusSessions = emptyList(), financeTransactions = emptyList(),
                    timezoneId = "Asia/Tehran", isLoading = false, enabledModules = emptySet(),
                )
            }
        }
        compose.onNodeWithTag("reports_disabled_empty").assertIsDisplayed()
    }

    @Test
    fun disabledSleepFitnessAndFinanceModulesHideTheirReportSectionsAndMetrics() {
        val enabledModules = AppModuleRegistry.resolveEnabled(
            setOf("planner", "trading", "reports", "habits", "study"),
        )
        val now = System.currentTimeMillis()
        setPersianContent {
            TraderJournalTheme {
                LifeAndFinanceReportsScreen(
                    trades = emptyList(),
                    sleepRecords = emptyList(),
                    habits = listOf(Habit(id = "active-habit", title = "مطالعه")),
                    habitLogs = emptyList(),
                    workoutSessions = emptyList(),
                    hydrationEntries = emptyList(),
                    nutritionEntries = emptyList(),
                    focusSessions = listOf(FocusSession(subject = "مطالعه", startedAtEpochMillis = now)),
                    financeTransactions = emptyList(),
                    timezoneId = "Asia/Tehran",
                    isLoading = false,
                    enabledModules = enabledModules,
                )
            }
        }

        compose.onNodeWithTag("reports_section_life").performClick()
        compose.onNodeWithText("عادت‌های فعال").performScrollTo().assertIsDisplayed()
        assertEquals(0, compose.onAllNodesWithText("میانگین خواب").fetchSemanticsNodes().size)
        assertEquals(0, compose.onAllNodesWithTag("reports_section_finance").fetchSemanticsNodes().size)

        compose.onNodeWithTag("reports_section_wellness").performClick()
        compose.onNodeWithText("جلسه‌های تمرکز").performScrollTo().assertIsDisplayed()
        assertEquals(0, compose.onAllNodesWithText("جلسه‌های تمرین تکمیل‌شده").fetchSemanticsNodes().size)
    }

    @Test
    fun lifeAndWellnessSectionsShowActionableEmptyStatesWithoutRecordedData() {
        setPersianContent {
            TraderJournalTheme {
                LifeAndFinanceReportsScreen(
                    trades = emptyList(),
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    habitLogs = emptyList(),
                    workoutSessions = emptyList(),
                    hydrationEntries = emptyList(),
                    nutritionEntries = emptyList(),
                    focusSessions = emptyList(),
                    financeTransactions = emptyList(),
                    timezoneId = "Asia/Tehran",
                    isLoading = false,
                )
            }
        }

        compose.onNodeWithTag("reports_section_life").performClick()
        compose.onNodeWithTag("life_report_empty").assertIsDisplayed()
        compose.onNodeWithText("هنوز داده‌ای برای گزارش زندگی ثبت نشده است.").assertIsDisplayed()

        compose.onNodeWithTag("reports_section_wellness").performClick()
        compose.onNodeWithTag("wellness_report_empty").assertIsDisplayed()
        compose.onNodeWithText("هنوز داده‌ای برای گزارش سلامت و ورزش ثبت نشده است.").assertIsDisplayed()
    }

    @Test
    fun archivedHabitHistoryAndActiveFocusSessionCountAsRecordedData() {
        val now = System.currentTimeMillis()
        val today = java.time.Instant.ofEpochMilli(now)
            .atZone(java.time.ZoneId.of("Asia/Tehran"))
            .toLocalDate()
        setPersianContent {
            TraderJournalTheme {
                LifeAndFinanceReportsScreen(
                    trades = emptyList(),
                    sleepRecords = emptyList(),
                    habits = listOf(Habit(id = "archived-habit", title = "مطالعه", isArchived = true)),
                    habitLogs = listOf(HabitLog(
                        habitId = "archived-habit",
                        dateEpochDay = today.toEpochDay(),
                        value = 1.0,
                    )),
                    workoutSessions = listOf(
                        WorkoutSession(
                            title = "تمرین",
                            startedAtEpochMillis = now - 60_000L,
                            endedAtEpochMillis = now,
                        ),
                    ),
                    hydrationEntries = listOf(HydrationEntry(consumedAtEpochMillis = now, amountMl = 250)),
                    nutritionEntries = listOf(
                        NutritionEntry(
                            consumedAtEpochMillis = now,
                            mealType = "lunch",
                            description = "وعده",
                            caloriesKcal = 180.5,
                        ),
                    ),
                    focusSessions = listOf(
                        FocusSession(subject = "مطالعه", startedAtEpochMillis = now),
                    ),
                    financeTransactions = emptyList(),
                    timezoneId = "Asia/Tehran",
                    isLoading = false,
                )
            }
        }

        compose.onNodeWithTag("reports_section_life").performClick()
        compose.onNodeWithText("ثبت‌های مثبت عادت در ۳۰ روز").performScrollTo().assertIsDisplayed()
        assertEquals(0, compose.onAllNodesWithTag("life_report_empty").fetchSemanticsNodes().size)

        compose.onNodeWithTag("reports_section_wellness").performClick()
        compose.onNodeWithText("جلسه‌های تمرین تکمیل‌شده").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("۱ از ۱").fetchSemanticsNode()
        compose.onNodeWithText("۲۵۰ میلی‌لیتر").fetchSemanticsNode()
        compose.onNodeWithText("وعده‌های ثبت‌شده").performScrollTo().assertIsDisplayed()
        assertEquals(2, compose.onAllNodesWithText("۱").fetchSemanticsNodes().size)
        compose.onNodeWithText("۱۸۰.۵ کیلوکالری").fetchSemanticsNode()
        compose.onNodeWithText("جلسه‌های تمرکز").performScrollTo().assertIsDisplayed()
        assertEquals(0, compose.onAllNodesWithTag("wellness_report_empty").fetchSemanticsNodes().size)
    }

    @Test
    fun reportsRemainReadableInRtlAtLargeFontScale() {
        var renderedDirection: LayoutDirection? = null
        setPersianContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 1.8f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    renderedDirection = LocalLayoutDirection.current
                    LifeAndFinanceReportsScreen(
                        trades = emptyList(),
                        sleepRecords = emptyList(),
                        habits = emptyList(),
                        habitLogs = emptyList(),
                        workoutSessions = emptyList(),
                        hydrationEntries = emptyList(),
                        nutritionEntries = emptyList(),
                        focusSessions = emptyList(),
                        financeTransactions = emptyList(),
                        timezoneId = "Asia/Tehran",
                        isLoading = false,
                    )
                }
            }
        }

        compose.onNodeWithText("گزارش‌ها").assertIsDisplayed()
        compose.onNodeWithTag("reports_section_trading").assertIsDisplayed()
        compose.onNodeWithTag("reports_section_finance").performScrollTo().performClick()
        compose.onNodeWithTag("finance_report_empty").assertIsDisplayed()
        compose.runOnIdle { assertEquals(LayoutDirection.Rtl, renderedDirection) }
    }

    @Test
    fun financeTotalsRemainSeparatedByCurrency() {
        val now = System.currentTimeMillis()
        val rows = listOf(
            FinanceTransaction(
                id = "usd-income",
                kind = FinanceKind.INCOME,
                amountMinor = 125_000L,
                currencyCode = "USD",
                category = "salary",
                occurredAtEpochMillis = now,
            ),
            FinanceTransaction(
                id = "usd-expense",
                kind = FinanceKind.EXPENSE,
                amountMinor = 25_000L,
                currencyCode = "USD",
                category = "food",
                occurredAtEpochMillis = now,
            ),
            FinanceTransaction(
                id = "eur-income",
                kind = FinanceKind.INCOME,
                amountMinor = 90_000L,
                currencyCode = "EUR",
                category = "other",
                occurredAtEpochMillis = now,
            ),
        )
        setPersianContent {
            TraderJournalTheme {
                LifeAndFinanceReportsScreen(
                    trades = emptyList(),
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    habitLogs = emptyList(),
                    workoutSessions = emptyList(),
                    hydrationEntries = emptyList(),
                    nutritionEntries = emptyList(),
                    focusSessions = emptyList(),
                    financeTransactions = rows,
                    timezoneId = "Asia/Tehran",
                    isLoading = false,
                )
            }
        }

        compose.onNodeWithText("مالی").performClick()
        compose.onNodeWithText("USD").fetchSemanticsNode()
        compose.onNodeWithText("EUR").fetchSemanticsNode()
        compose.onNodeWithText("تعداد تراکنش: ۲").fetchSemanticsNode()
        compose.onNodeWithText("تعداد تراکنش: ۱").fetchSemanticsNode()
        compose.onNodeWithText("۱۰۰,۰۰۰").fetchSemanticsNode()
        assertEquals(2, compose.onAllNodesWithText("۹۰,۰۰۰").fetchSemanticsNodes().size)
        compose.onNodeWithText("هر ارز جداگانه محاسبه می‌شود؛ مقادیر ارزهای متفاوت با یکدیگر جمع یا تبدیل نمی‌شوند. مبالغ به واحد خرد ذخیره‌شده نمایش داده می‌شوند.").fetchSemanticsNode()
    }

    @Test
    fun lifeReportUsesOnlyRecordedSleepAndHabitData() {
        val now = System.currentTimeMillis()
        setPersianContent {
            TraderJournalTheme {
                LifeAndFinanceReportsScreen(
                    trades = emptyList(),
                    sleepRecords = listOf(
                        SleepRecord(
                            id = "sleep",
                            bedtimeEpochMillis = now - 9L * 60L * 60L * 1000L,
                            wakeTimeEpochMillis = now,
                        ),
                    ),
                    habits = emptyList(),
                    habitLogs = emptyList(),
                    workoutSessions = emptyList(),
                    hydrationEntries = emptyList(),
                    nutritionEntries = emptyList(),
                    focusSessions = emptyList(),
                    financeTransactions = emptyList(),
                    timezoneId = "Asia/Tehran",
                    isLoading = false,
                )
            }
        }

        compose.onNodeWithText("زندگی").performClick()
        compose.onNodeWithText("میانگین خواب").fetchSemanticsNode()
        compose.onNodeWithText("۹ ساعت و ۰ دقیقه").fetchSemanticsNode()
        compose.onNodeWithText("شب‌های ثبت‌شده").fetchSemanticsNode()
    }

    @Test
    fun reportSectionsAndEmptyStatesUseEnglishResources() {
        compose.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("en-US"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                TraderJournalTheme(localeTag = "en-US") {
                    LifeAndFinanceReportsScreen(
                        trades = emptyList(),
                        sleepRecords = emptyList(),
                        habits = emptyList(),
                        habitLogs = emptyList(),
                        workoutSessions = emptyList(),
                        hydrationEntries = emptyList(),
                        nutritionEntries = emptyList(),
                        focusSessions = emptyList(),
                        financeTransactions = emptyList(),
                        timezoneId = "UTC",
                        isLoading = false,
                        localeTag = "en-US",
                    )
                }
            }
        }

        compose.onNodeWithText("Reports").assertIsDisplayed()
        compose.onNodeWithText("Metrics are calculated only from recorded data; missing data is never estimated. Life, wellness and finance reports cover the last 30 days.").assertIsDisplayed()
        compose.onNodeWithText("Trading").assertIsDisplayed()
        compose.onNodeWithTag("reports_section_life").performClick()
        compose.onNodeWithText("No life report data yet").assertIsDisplayed()
        compose.onNodeWithTag("reports_section_wellness").performClick()
        compose.onNodeWithText("No wellness and fitness report data yet").assertIsDisplayed()
        compose.onNodeWithTag("reports_section_finance").performScrollTo().performClick()
        compose.onNodeWithText("No financial transactions recorded in the last 30 days.").assertIsDisplayed()
        compose.onNodeWithText("After you record income or expenses, each currency is summarized separately.").assertIsDisplayed()
    }

    private fun setPersianContent(content: @Composable () -> Unit) {
        compose.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("fa-IR"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                content()
            }
        }
    }

}
