package ir.trader.journal.ui.trading

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeEditHistory
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fa")
class TradeEditHistoryDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val closedTrade = TradeRecord(
        id = "history-trade",
        symbol = "XAUUSD",
        direction = TradeDirection.BUY,
        entryPrice = 2_000.0,
        stopLoss = 1_990.0,
        exitPrice = 2_010.0,
        openedAtEpochMillis = 1_000L,
        closedAtEpochMillis = 2_000L,
        createdAtEpochMillis = 900L,
        updatedAtEpochMillis = 3_000L,
    )

    @Test
    fun emptyHistoryShowsExplicitEmptyState() {
        render(history = emptyList())

        composeRule.onNodeWithTag("trade_edit_history_empty").assertIsDisplayed()
        composeRule.onNodeWithTag("trade_edit_history_close").assertIsDisplayed()
    }

    @Test
    fun historyShowsRevisionBeforeAndAfterSnapshots() {
        val before = closedTrade.copy(exitPrice = 2_005.0, stopLoss = 1_990.0)
        val after = closedTrade.copy(exitPrice = 2_010.0, stopLoss = 1_995.0)
        val history = listOf(
            TradeEditHistory(
                tradeId = closedTrade.id,
                revision = 1L,
                editedAtEpochMillis = 4_000L,
                before = before,
                after = after,
            ),
        )
        render(history = history)

        composeRule.onNodeWithTag("trade_edit_history_revision_1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("پیش از ویرایش").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("پس از ویرایش").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ورود: 2000").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("خروج: 2010").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun errorStateOffersRetryAction() {
        var retries = 0
        render(history = emptyList(), error = "خطا", onRetry = { retries++ })

        composeRule.onNodeWithTag("trade_edit_history_error").assertIsDisplayed()
        composeRule.onNodeWithTag("trade_edit_history_retry").performScrollTo().performClick()
        composeRule.runOnIdle { assertEquals(1, retries) }
    }

    @Test
    fun loadingStateIsVisibleWhileHistoryIsBeingRead() {
        render(history = emptyList(), isLoading = true)

        composeRule.onNodeWithTag("trade_edit_history_loading").assertIsDisplayed()
    }

    private fun render(
        history: List<TradeEditHistory>,
        isLoading: Boolean = false,
        error: String? = null,
        onRetry: () -> Unit = {},
    ) {
        composeRule.setContent {
            TraderJournalTheme {
                TradeEditHistoryDialog(
                    trade = closedTrade,
                    history = history,
                    isLoading = isLoading,
                    error = error,
                    timezoneId = "Asia/Tehran",
                    localeTag = "fa-IR",
                    onRetry = onRetry,
                    onDismiss = {},
                )
            }
        }
    }
}
