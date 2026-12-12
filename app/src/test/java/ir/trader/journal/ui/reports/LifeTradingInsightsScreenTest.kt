package ir.trader.journal.ui.reports

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import ir.trader.journal.domain.model.DisciplineWeights
import ir.trader.journal.domain.model.WeeklyReviewDraft
import ir.trader.journal.ui.theme.TraderJournalTheme
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fa")
class LifeTradingInsightsScreenTest {
    @get:Rule val compose = createComposeRule()

    private val now = Instant.parse("2026-01-10T12:00:00Z").toEpochMilli()

    @Test
    fun emptyInsightsShowSampleLimitsFormulaAndLocalBackupBoundary() {
        compose.setContent {
            TraderJournalTheme {
                LifeTradingInsightsScreen(
                    trades = emptyList(),
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    habitLogs = emptyList(),
                    focusSessions = emptyList(),
                    hydrationEntries = emptyList(),
                    timezoneId = "UTC",
                    localeTag = "fa-IR",
                    weights = DisciplineWeights(),
                    weeklyReviews = emptyList(),
                    nowEpochMillis = now,
                    onSaveWeights = {},
                    onSaveWeeklyReview = {},
                )
            }
        }

        compose.onNodeWithTag("life_trading_insights_screen").assertExists()
        compose.onNodeWithTag("insights_correlation_empty").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("insights_discipline_score").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("insights_weekly_no_trades").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("insights_weekly_life_summary").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("insights_backup_note").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun savesOnlyWeightsThatSumToOneHundredAndStoresWeeklyReflectionForSaturdayWeek() {
        var savedWeights: DisciplineWeights? = null
        var savedReview: WeeklyReviewDraft? = null
        compose.setContent {
            TraderJournalTheme {
                LifeTradingInsightsScreen(
                    trades = emptyList(),
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    habitLogs = emptyList(),
                    focusSessions = emptyList(),
                    hydrationEntries = emptyList(),
                    timezoneId = "UTC",
                    localeTag = "fa-IR",
                    weights = DisciplineWeights(),
                    weeklyReviews = emptyList(),
                    nowEpochMillis = now,
                    onSaveWeights = { savedWeights = it },
                    onSaveWeeklyReview = { savedReview = it },
                )
            }
        }

        compose.onNodeWithTag("insights_weight_habits")
            .performScrollTo().performTextClearance().performTextInput("50")
        compose.onNodeWithTag("insights_weight_plan")
            .performScrollTo().performTextClearance().performTextInput("30")
        compose.onNodeWithTag("insights_weight_checklist")
            .performScrollTo().performTextClearance().performTextInput("20")
        compose.onNodeWithTag("insights_weights_save").performScrollTo().performClick()
        compose.waitForIdle()

        compose.onNodeWithTag("insights_weekly_what_worked")
            .performScrollTo().performTextInput("ثبت معاملات با برنامه")
        compose.onNodeWithTag("insights_weekly_what_to_improve")
            .performScrollTo().performTextInput("کاهش ورود دیرهنگام")
        compose.onNodeWithTag("insights_weekly_next_plan")
            .performScrollTo().performTextInput("بازبینی ستاپ پیش از ورود")
        compose.onNodeWithTag("insights_weekly_save").performScrollTo().performClick()
        compose.waitForIdle()

        compose.runOnIdle {
            assertEquals(DisciplineWeights(50, 30, 20), savedWeights)
            assertNotNull(savedReview)
            assertEquals(LocalDate.of(2026, 1, 10).toEpochDay(), savedReview!!.weekStartEpochDay)
            assertEquals("ثبت معاملات با برنامه", savedReview!!.whatWorked)
            assertEquals("کاهش ورود دیرهنگام", savedReview!!.whatToImprove)
            assertEquals("بازبینی ستاپ پیش از ورود", savedReview!!.nextWeekPlan)
        }
    }

    @Test
    fun rejectsWeightsThatDoNotSumToOneHundred() {
        compose.setContent {
            TraderJournalTheme {
                LifeTradingInsightsScreen(
                    trades = emptyList(),
                    sleepRecords = emptyList(),
                    habits = emptyList(),
                    habitLogs = emptyList(),
                    focusSessions = emptyList(),
                    hydrationEntries = emptyList(),
                    timezoneId = "UTC",
                    localeTag = "fa-IR",
                    weights = DisciplineWeights(),
                    weeklyReviews = emptyList(),
                    nowEpochMillis = now,
                    onSaveWeights = {},
                    onSaveWeeklyReview = {},
                )
            }
        }

        compose.onNodeWithTag("insights_weight_habits")
            .performScrollTo().performTextClearance().performTextInput("60")
        compose.onNodeWithTag("insights_weights_save").performScrollTo().performClick()

        compose.onNodeWithTag("insights_weights_error").performScrollTo().assertIsDisplayed()
    }
}
