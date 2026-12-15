package ir.trader.journal.ui.trading

import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.junit4.createComposeRule
import ir.trader.journal.R
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.TradeEditField
import ir.trader.journal.domain.trading.TradeEditRecord
import ir.trader.journal.domain.trading.TradeFieldChange
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradeEditDialogContentTest {
    @get:Rule val compose = createComposeRule()

    private val closedTrade = TradeRecord(
        id = "closed-xauusd",
        symbol = "XAUUSD",
        direction = TradeDirection.BUY,
        entryPrice = 100.0,
        stopLoss = 99.0,
        initialStopLoss = 99.0,
        takeProfit = 102.0,
        exitPrice = 101.0,
        volume = 0.1,
        openedAtEpochMillis = 1_000L,
        closedAtEpochMillis = 2_000L,
        profitLoss = 1.0,
        profitCurrencyCode = "USD",
        createdAtEpochMillis = 1_000L,
        updatedAtEpochMillis = 2_000L,
    )

    private val openTradeWithManualMark = TradeRecord(
        id = "open-xauusd",
        symbol = "XAUUSD",
        direction = TradeDirection.BUY,
        entryPrice = 100.0,
        stopLoss = 99.0,
        initialStopLoss = 99.0,
        volume = 0.1,
        openedAtEpochMillis = 1_000L,
        manualMarkPrice = 101.5,
        manualMarkAtEpochMillis = 3_000L,
        createdAtEpochMillis = 1_000L,
        updatedAtEpochMillis = 3_000L,
    )

    private val history = listOf(
        TradeEditRecord(
            id = "closed-xauusd-revision-1",
            tradeId = closedTrade.id,
            revision = 1,
            editedAtEpochMillis = 4_000L,
            changes = listOf(
                TradeFieldChange(
                    field = TradeEditField.STOP_LOSS,
                    before = "98",
                    after = "99",
                ),
            ),
            reason = "Risk review",
        ),
    )

    @Test
    fun revisionFieldLabelsCoverEveryPersistedEditField() {
        val fields = TradeEditField.entries
        val resourceIds = fields.map(::tradeEditFieldLabelResource)

        assertEquals(fields.size, resourceIds.size)
        assertEquals(fields.size, resourceIds.toSet().size)
        assertEquals(R.string.trade_edit_field_entry, tradeEditFieldLabelResource(TradeEditField.ENTRY_PRICE))
        assertEquals(R.string.trade_edit_field_initial_stop, tradeEditFieldLabelResource(TradeEditField.INITIAL_STOP_LOSS))
        assertEquals(R.string.trade_edit_field_currency, tradeEditFieldLabelResource(TradeEditField.PROFIT_CURRENCY))
    }

    @Test
    fun historyTimestampUsesTheInjectedTimezone() {
        val utc = formatTradeEditTimestamp(1_765_000_000_000L, "en-US", "UTC")
        val tehran = formatTradeEditTimestamp(1_765_000_000_000L, "en-US", "Asia/Tehran")

        assertTrue(utc.isNotBlank())
        assertTrue(tehran.isNotBlank())
        assertNotEquals(utc, tehran)
    }

    @Test
    fun invalidTimezoneFallsBackToRecordedEpochMillis() {
        val recordedAt = 1_765_000_000_000L
        assertEquals(
            recordedAt.toString(),
            formatTradeEditTimestamp(recordedAt, "en-US", "not/a-timezone"),
        )
    }

    @Test
    fun closedTradeContentRendersFieldsAndRevisionHistoryDirectly() {
        compose.setContent {
            TraderJournalTheme {
                TradeClosedEditDialogContent(
                    state = TradeClosedEditDialogContentState(
                        trade = closedTrade,
                        history = history,
                        localeTag = "en-US",
                        timezoneId = "UTC",
                        entry = "100",
                        stop = "99",
                        initialStop = "99",
                        target = "102",
                        exit = "101",
                        volume = "0.1",
                        profitLoss = "1",
                        currency = "USD",
                        notes = "Journal note",
                        reason = "Correction",
                        isSaving = false,
                        saved = false,
                        validationError = null,
                        feedback = null,
                        feedbackIsError = false,
                        showProfitLossWarning = false,
                    ),
                    callbacks = TradeClosedEditDialogCallbacks(
                        onEntryChange = {},
                        onStopChange = {},
                        onInitialStopChange = {},
                        onTargetChange = {},
                        onExitChange = {},
                        onVolumeChange = {},
                        onProfitLossChange = {},
                        onCurrencyChange = {},
                        onNotesChange = {},
                        onReasonChange = {},
                        onSave = {},
                        onDismiss = {},
                    ),
                )
            }
        }

        compose.onNodeWithTag("trade_closed_edit_entry").assertIsDisplayed()
        compose.onNodeWithTag("trade_edit_history_1").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Risk review", substring = true).assertIsDisplayed()
    }

    @Test
    fun manualMarkContentRendersPriceAndDispatchesInjectedCallbacks() {
        var changedPrice: String? = null
        var clearPressed = false

        compose.setContent {
            TraderJournalTheme {
                TradeManualMarkDialogContent(
                    state = TradeManualMarkDialogContentState(
                        trade = openTradeWithManualMark,
                        price = "101.5",
                        localeTag = "en-US",
                        timezoneId = "UTC",
                        riskAvailable = true,
                        currentFloatingRLabel = "0.5R",
                        isSaving = false,
                        saved = false,
                        canSave = true,
                        validationError = null,
                        feedback = null,
                        feedbackIsError = false,
                    ),
                    callbacks = TradeManualMarkDialogCallbacks(
                        onPriceChange = { changedPrice = it },
                        onSave = {},
                        onClear = { clearPressed = true },
                        onDismiss = {},
                    ),
                )
            }
        }

        compose.onNodeWithTag("trade_manual_mark_price").performTextInput("102")
        compose.onNodeWithTag("trade_manual_mark_current_r").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_manual_mark_clear").performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle {
            assertNotNull(changedPrice)
            assertTrue(changedPrice!!.contains("102"))
            assertTrue(clearPressed)
        }
    }

    @Test
    fun clearActionIsAbsentWhenTheHostHidesIt() {
        compose.setContent {
            TraderJournalTheme {
                TradeManualMarkClearAction(
                    visible = false,
                    enabled = true,
                    onClear = {},
                )
            }
        }

        assertEquals(0, compose.onAllNodesWithTag("trade_manual_mark_clear").fetchSemanticsNodes().size)
    }
}
