package ir.trader.journal.ui.personal

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import ir.trader.journal.domain.model.CalendarEvent
import ir.trader.journal.domain.model.FinanceTransaction
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.ZoneId

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PersonalScreensTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun personalScreenShowsLoadingInsteadOfPrematureEmptyRecords() {
        composeRule.setContent {
            TraderJournalTheme {
                PersonalScreen(
                    events = emptyList(), transactions = emptyList(),
                    timezoneId = "Asia/Tehran", localeTag = "fa-IR",
                    onSaveEvent = {}, onDeleteEvent = {},
                    onSaveTransaction = {}, onDeleteTransaction = {},
                    isLoading = true,
                )
            }
        }
        composeRule.onNodeWithTag("personal_loading").assertIsDisplayed()
        composeRule.onNodeWithText("در حال بارگذاری اطلاعات…").assertIsDisplayed()
    }

    @Test
    fun createsCalendarEventWithValidLocalTimes() {
        var saved: CalendarEvent? = null
        composeRule.setContent {
            TraderJournalTheme {
                PersonalScreen(
                    events = emptyList(), transactions = emptyList(),
                    timezoneId = "Asia/Tehran", localeTag = "fa-IR",
                    onSaveEvent = { saved = it }, onDeleteEvent = {},
                    onSaveTransaction = {}, onDeleteTransaction = {},
                )
            }
        }
        composeRule.onNodeWithTag("personal_add_event").performClick()
        composeRule.onNodeWithTag("personal_event_title").performTextClearance()
        composeRule.onNodeWithTag("personal_event_title").performTextInput("جلسه مهم")
        composeRule.onNodeWithTag("personal_event_save").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals("جلسه مهم", saved!!.title)
            val zone = ZoneId.of("Asia/Tehran")
            assertEquals(9, Instant.ofEpochMilli(saved!!.startsAtEpochMillis).atZone(zone).hour)
            assertEquals(10, Instant.ofEpochMilli(saved!!.endsAtEpochMillis).atZone(zone).hour)
            assertEquals(true, saved!!.endsAtEpochMillis > saved!!.startsAtEpochMillis)
        }
    }

    @Test
    fun createsFinanceTransactionUsingMinorUnits() {
        var saved: FinanceTransaction? = null
        composeRule.setContent {
            TraderJournalTheme {
                PersonalScreen(
                    events = emptyList(), transactions = emptyList(),
                    timezoneId = "Asia/Tehran", localeTag = "fa-IR",
                    onSaveEvent = {}, onDeleteEvent = {},
                    onSaveTransaction = { saved = it }, onDeleteTransaction = {},
                )
            }
        }
        composeRule.onNodeWithText("درآمد و هزینه").performClick()
        composeRule.onNodeWithTag("personal_add_transaction").performClick()
        composeRule.onNodeWithTag("personal_finance_amount").performTextClearance()
        composeRule.onNodeWithTag("personal_finance_amount").performTextInput("125.00")
        composeRule.onNodeWithTag("personal_finance_save").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals(12500L, saved!!.amountMinor)
            assertEquals("IRR", saved!!.currencyCode)
        }
    }
    @Test
    fun showsDesignSystemEmptyStatesForEventsAndFinance() {
        composeRule.setContent {
            TraderJournalTheme {
                PersonalScreen(
                    events = emptyList(), transactions = emptyList(),
                    timezoneId = "Asia/Tehran", localeTag = "fa-IR",
                    onSaveEvent = {}, onDeleteEvent = {},
                    onSaveTransaction = {}, onDeleteTransaction = {},
                )
            }
        }
        composeRule.onNodeWithTag("personal_events_empty").fetchSemanticsNode()
        composeRule.onNodeWithText("تقویم و قرارها").assertExists()
        composeRule.onNodeWithText("درآمد و هزینه").performClick()
        composeRule.onNodeWithTag("personal_transactions_empty").assertExists()
        composeRule.onNodeWithText("ثبت مالی").assertExists()
    }

}
