package ir.trader.journal.ui.personal

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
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
    fun personalFinanceTabRemainsReadableInRtlAtLargeFontScale() {
        var renderedDirection: LayoutDirection? = null
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 1.8f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    renderedDirection = LocalLayoutDirection.current
                    PersonalScreen(
                        events = emptyList(),
                        transactions = emptyList(),
                        timezoneId = "Asia/Tehran",
                        localeTag = "fa-IR",
                        onSaveEvent = {},
                        onDeleteEvent = {},
                        onSaveTransaction = {},
                        onDeleteTransaction = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("امور شخصی").assertIsDisplayed()
        composeRule.onNodeWithText("درآمد و هزینه").performClick()
        composeRule.onNodeWithTag("personal_transactions_empty").assertIsDisplayed()
        composeRule.onNodeWithTag("personal_add_transaction").assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(LayoutDirection.Rtl, renderedDirection) }
    }

    @Test
    fun financeSummaryKeepsBalanceOnItsOwnReadableRowAtLargeFontScale() {
        val transactions = listOf(
            FinanceTransaction(kind = ir.trader.journal.domain.model.FinanceKind.INCOME, amountMinor = 12_500,
                currencyCode = "USD", category = "کار", occurredAtEpochMillis = 1_767_430_800_000L),
            FinanceTransaction(kind = ir.trader.journal.domain.model.FinanceKind.EXPENSE, amountMinor = 3_250,
                currencyCode = "USD", category = "هزینه", occurredAtEpochMillis = 1_767_430_800_000L),
        )
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 1.8f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    PersonalScreen(
                        events = emptyList(), transactions = transactions,
                        timezoneId = "Asia/Tehran", localeTag = "fa-IR",
                        onSaveEvent = {}, onDeleteEvent = {}, onSaveTransaction = {}, onDeleteTransaction = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("درآمد و هزینه").performClick()
        composeRule.onNodeWithTag("personal_income_USD").assertIsDisplayed()
        composeRule.onNodeWithTag("personal_expense_USD").assertIsDisplayed()
        composeRule.onNodeWithTag("personal_balance_USD").assertIsDisplayed()
        composeRule.onNodeWithText("مانده").assertIsDisplayed()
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
        composeRule.onNodeWithTag("personal_event_date").performTextClearance()
        composeRule.onNodeWithTag("personal_event_date").performTextInput("۱۴۰۵/۰۹/۲۱")
        composeRule.onNodeWithTag("personal_event_save").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertEquals("جلسه مهم", saved!!.title)
            val zone = ZoneId.of("Asia/Tehran")
            assertEquals("2026-12-12", Instant.ofEpochMilli(saved!!.startsAtEpochMillis).atZone(zone).toLocalDate().toString())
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
        composeRule.onNodeWithTag("personal_finance_amount").performTextInput("۱۲۵.۰۰")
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
