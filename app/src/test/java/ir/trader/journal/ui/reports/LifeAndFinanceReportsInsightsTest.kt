package ir.trader.journal.ui.reports

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Rule
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fa")
class LifeAndFinanceReportsInsightsTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun insightsSectionIsAvailableOnlyWhenTradingAndLifeModulesAreEnabled() {
        compose.setContent {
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
                    timezoneId = "UTC",
                    isLoading = false,
                    enabledModules = setOf("trading", "sleep"),
                )
            }
        }

        compose.onNodeWithTag("reports_section_insights").performScrollTo().assertExists().performClick()
        compose.onNodeWithTag("life_trading_insights_screen").assertExists()
        compose.onNodeWithTag("insights_correlation_empty").performScrollTo().assertIsDisplayed()

        compose.setContent {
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
                    timezoneId = "UTC",
                    isLoading = false,
                    enabledModules = setOf("sleep"),
                )
            }
        }

        assertTrue(compose.onAllNodesWithTag("reports_section_insights").fetchSemanticsNodes().isEmpty())
    }
}
