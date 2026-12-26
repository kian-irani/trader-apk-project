package ir.trader.journal.ui.personal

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
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
        setPersianContent {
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
        setPersianContent {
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
        setPersianContent {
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
    fun financeSummaryAndTransactionsUsePersianDigitsAndGroupedCurrencyAmounts() {
        val transactions = listOf(
            FinanceTransaction(
                kind = ir.trader.journal.domain.model.FinanceKind.INCOME,
                amountMinor = 12_345_678L,
                currencyCode = "USD",
                category = "حقوق",
                occurredAtEpochMillis = 1_767_430_800_000L,
            ),
        )
        setPersianContent {
            TraderJournalTheme {
                PersonalScreen(
                    events = emptyList(),
                    transactions = transactions,
                    timezoneId = "Asia/Tehran",
                    localeTag = "fa-IR",
                    onSaveEvent = {},
                    onDeleteEvent = {},
                    onSaveTransaction = {},
                    onDeleteTransaction = {},
                )
            }
        }

        composeRule.onNodeWithText("درآمد و هزینه").performClick()
        composeRule.onNodeWithTag("personal_income_USD")
            .assertContentDescriptionContains("۱۲۳,۴۵۶.۷۸", substring = true)
        composeRule.onNodeWithTag("personal_balance_USD")
            .assertContentDescriptionContains("۱۲۳,۴۵۶.۷۸", substring = true)
        composeRule.onNodeWithText("۱۲۳,۴۵۶.۷۸ USD", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun createsCalendarEventWithValidLocalTimes() {
        var saved: CalendarEvent? = null
        setPersianContent {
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
        setPersianContent {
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
        setPersianContent {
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


    @Test
    fun personalAndFinanceScreensUseEnglishResourcesAndLocalizedEditorLabels() {
        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("en-US"))
            }
            CompositionLocalProvider(
                LocalConfiguration provides configuration,
                LocalLayoutDirection provides LayoutDirection.Ltr,
            ) {
                TraderJournalTheme(localeTag = "en-US") {
                    PersonalScreen(
                        events = emptyList(),
                        transactions = emptyList(),
                        timezoneId = "UTC",
                        localeTag = "en-US",
                        onSaveEvent = {},
                        onDeleteEvent = {},
                        onSaveTransaction = {},
                        onDeleteTransaction = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("Personal").assertIsDisplayed()
        composeRule.onNodeWithText("Events").assertIsDisplayed()
        composeRule.onNodeWithText("Calendar and appointments").assertIsDisplayed()
        composeRule.onNodeWithTag("personal_add_event").performClick()
        composeRule.onNodeWithText("New event").assertIsDisplayed()
        composeRule.onNodeWithText("Title").assertIsDisplayed()
        composeRule.onNodeWithText("Start HH:mm").assertIsDisplayed()
        composeRule.onNodeWithText("Save").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()

        composeRule.onNodeWithText("Income and expenses").performClick()
        composeRule.onNodeWithText("Finance tracking").assertIsDisplayed()
        composeRule.onNodeWithText("No transactions yet").assertIsDisplayed()
        composeRule.onNodeWithTag("personal_add_transaction").performClick()
        composeRule.onNodeWithText("Financial transaction").assertIsDisplayed()
        composeRule.onNodeWithText("Amount (in major units)").assertIsDisplayed()
        composeRule.onNodeWithText("Currency (code)").assertIsDisplayed()
        composeRule.onNodeWithText("Category").assertIsDisplayed()
        composeRule.onNodeWithText("Save").assertIsDisplayed()
    }

    private fun setPersianContent(content: @Composable () -> Unit) {
        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("fa-IR"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                content()
            }
        }
    }

}
