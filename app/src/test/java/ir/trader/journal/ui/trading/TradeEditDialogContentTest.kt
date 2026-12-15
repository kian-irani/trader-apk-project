package ir.trader.journal.ui.trading

import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import ir.trader.journal.R
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.TradeEditField
import ir.trader.journal.domain.trading.FieldPatch
import ir.trader.journal.domain.trading.ManualMarkResult
import ir.trader.journal.domain.trading.TradeEdit
import ir.trader.journal.domain.trading.TradeEditResult
import ir.trader.journal.domain.trading.TradeManualMark
import ir.trader.journal.domain.trading.TradeEditRecord
import ir.trader.journal.domain.trading.TradeFieldChange
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradeEditDialogContentTest {
    @get:Rule val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()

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

    @Test
    fun hostStateOpensClosedEditorOnlyForClosedTrades() {
        val idle = TradeEditDialogHostState()

        assertNull(idle.showClosedTrade(openTradeWithManualMark).activeTarget)
        assertEquals(
            TradeEditDialogHostTarget.ClosedTradeEditor(closedTrade),
            idle.showClosedTrade(closedTrade).activeTarget,
        )
        assertNull(idle.activeTarget)
    }

    @Test
    fun hostStateOpensManualMarkOnlyForOpenTrades() {
        val idle = TradeEditDialogHostState()

        assertNull(idle.showManualMark(closedTrade).activeTarget)
        assertEquals(
            TradeEditDialogHostTarget.ManualMarkEditor(openTradeWithManualMark),
            idle.showManualMark(openTradeWithManualMark).activeTarget,
        )
    }

    @Test
    fun hostStateReplacesTheActiveDialogAndDismissIsIdempotent() {
        val idle = TradeEditDialogHostState()
        val closed = idle.showClosedTrade(closedTrade)
        val manual = closed.showManualMark(openTradeWithManualMark)

        assertEquals(TradeEditDialogHostTarget.ClosedTradeEditor(closedTrade), closed.activeTarget)
        assertEquals(TradeEditDialogHostTarget.ManualMarkEditor(openTradeWithManualMark), manual.activeTarget)
        assertNull(manual.dismiss().activeTarget)
        assertNull(manual.dismiss().dismiss().activeTarget)
    }

    @Test
    fun closedEditCallbacksDispatchEveryFieldAndTerminalActionSeparately() {
        val events = mutableListOf<String>()
        val callbacks = TradeClosedEditDialogCallbacks(
            onEntryChange = { events += "entry:$it" },
            onStopChange = { events += "stop:$it" },
            onInitialStopChange = { events += "initialStop:$it" },
            onTargetChange = { events += "target:$it" },
            onExitChange = { events += "exit:$it" },
            onVolumeChange = { events += "volume:$it" },
            onProfitLossChange = { events += "profitLoss:$it" },
            onCurrencyChange = { events += "currency:$it" },
            onNotesChange = { events += "notes:$it" },
            onReasonChange = { events += "reason:$it" },
            onSave = { events += "save" },
            onDismiss = { events += "dismiss" },
        )

        callbacks.onEntryChange("101")
        callbacks.onStopChange("99")
        callbacks.onInitialStopChange("98")
        callbacks.onTargetChange("105")
        callbacks.onExitChange("104")
        callbacks.onVolumeChange("0.2")
        callbacks.onProfitLossChange("12")
        callbacks.onCurrencyChange("USD")
        callbacks.onNotesChange("updated")
        callbacks.onReasonChange("correction")
        callbacks.onSave()
        callbacks.onDismiss()

        assertEquals(
            listOf(
                "entry:101",
                "stop:99",
                "initialStop:98",
                "target:105",
                "exit:104",
                "volume:0.2",
                "profitLoss:12",
                "currency:USD",
                "notes:updated",
                "reason:correction",
                "save",
                "dismiss",
            ),
            events,
        )
    }

    @Test
    fun manualMarkCallbacksDispatchPriceSaveClearAndDismissSeparately() {
        val events = mutableListOf<String>()
        val callbacks = TradeManualMarkDialogCallbacks(
            onPriceChange = { events += "price:$it" },
            onSave = { events += "save" },
            onClear = { events += "clear" },
            onDismiss = { events += "dismiss" },
        )

        callbacks.onPriceChange("102.5")
        callbacks.onSave()
        callbacks.onClear()
        callbacks.onDismiss()

        assertEquals(listOf("price:102.5", "save", "clear", "dismiss"), events)
    }


    @Test
    fun statefulClosedEditHostValidatesAndDispatchesRepositoryEdit() {
        var savedEdit: TradeEdit? = null
        var dismissed = false
        val target = TradeEditDialogHostState().showClosedTrade(closedTrade).activeTarget

        compose.setContent {
            TraderJournalTheme {
                TradeEditDialogHost(
                    target = target,
                    observeEditHistory = { kotlinx.coroutines.flow.flowOf(history) },
                    localeTag = "en-US",
                    timezoneId = "UTC",
                    onDismiss = { dismissed = true },
                    onEditClosedTrade = { _, edit ->
                        savedEdit = edit
                        TradeEditResult.Applied(closedTrade, history.single(), emptySet())
                    },
                    onSetManualMark = { _, _ ->
                        ManualMarkResult.Rejected(ir.trader.journal.domain.trading.ManualMarkError.TRADE_NOT_FOUND)
                    },
                )
            }
        }

        compose.onNodeWithTag("trade_closed_edit_entry").performTextReplacement("101")
        compose.onNodeWithTag("trade_closed_edit_save").performScrollTo().performClick()
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(FieldPatch.Set(101.0), savedEdit?.entryPrice)
            assertTrue(!dismissed)
        }
        compose.onNodeWithTag("trade_closed_edit_save").performScrollTo().performClick()
        compose.runOnIdle { assertTrue(dismissed) }
    }

    @Test
    fun statefulManualMarkHostDispatchesUserEnteredPrice() {
        var savedPrice: Double? = null
        val target = TradeEditDialogHostState().showManualMark(openTradeWithManualMark).activeTarget

        compose.setContent {
            TraderJournalTheme {
                TradeEditDialogHost(
                    target = target,
                    observeEditHistory = { kotlinx.coroutines.flow.flowOf(emptyList()) },
                    localeTag = "en-US",
                    timezoneId = "UTC",
                    onDismiss = {},
                    onEditClosedTrade = { _, _ -> TradeEditResult.NoChange },
                    onSetManualMark = { _, price ->
                        savedPrice = price
                        ManualMarkResult.Applied(
                            openTradeWithManualMark.copy(manualMarkPrice = price, manualMarkAtEpochMillis = 4_000L),
                        )
                    },
                )
            }
        }

        compose.onNodeWithTag("trade_manual_mark_price").performTextReplacement("102.75")
        compose.onNodeWithTag("trade_manual_mark_save").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(102.75, savedPrice!!, 0.0) }
    }

    @Test
    fun statefulManualMarkHostDispatchesClearAsNull() {
        var wasCalled = false
        var clearedPrice: Double? = 1.0
        val target = TradeEditDialogHostState().showManualMark(openTradeWithManualMark).activeTarget

        compose.setContent {
            TraderJournalTheme {
                TradeEditDialogHost(
                    target = target,
                    observeEditHistory = { kotlinx.coroutines.flow.flowOf(emptyList()) },
                    localeTag = "en-US",
                    timezoneId = "UTC",
                    onDismiss = {},
                    onEditClosedTrade = { _, _ -> TradeEditResult.NoChange },
                    onSetManualMark = { _, price ->
                        wasCalled = true
                        clearedPrice = price
                        ManualMarkResult.Applied(TradeManualMark.clear(openTradeWithManualMark))
                    },
                )
            }
        }

        compose.onNodeWithTag("trade_manual_mark_clear").performScrollTo().performClick()
        compose.runOnIdle {
            assertTrue(wasCalled)
            assertEquals(null, clearedPrice)
        }
    }


    @Test
    fun tradeHistoryRoutesClosedEditAndOpenManualMarkToTheirDedicatedDialogs() {
        val openTrade = openTradeWithManualMark
        val closed = closedTrade
        var edited: TradeEdit? = null
        var markedPrice: Double? = null
        compose.setContent {
            val hostState = androidx.compose.runtime.remember {
                androidx.compose.runtime.mutableStateOf(TradeEditDialogHostState())
            }
            TraderJournalTheme {
                androidx.compose.foundation.layout.Column {
                    TradeHistorySection(
                        isLoading = false,
                        trades = listOf(openTrade, closed),
                        filteredTrades = listOf(openTrade, closed),
                        setups = emptyList(),
                        onReview = {},
                        onEdit = { trade ->
                            hostState.value = if (trade.closedAtEpochMillis != null || trade.exitPrice != null) {
                                hostState.value.showClosedTrade(trade)
                            } else {
                                hostState.value.dismiss()
                            }
                        },
                        onManualMark = { trade -> hostState.value = hostState.value.showManualMark(trade) },
                        onDelete = {},
                    )
                    TradeEditDialogHost(
                        target = hostState.value.activeTarget,
                        observeEditHistory = { kotlinx.coroutines.flow.flowOf(history) },
                        localeTag = "en-US",
                        timezoneId = "UTC",
                        onDismiss = { hostState.value = hostState.value.dismiss() },
                        onEditClosedTrade = { _, edit ->
                            edited = edit
                            TradeEditResult.NoChange
                        },
                        onSetManualMark = { _, price ->
                            markedPrice = price
                            ManualMarkResult.Applied(
                                openTrade.copy(manualMarkPrice = price, manualMarkAtEpochMillis = 5_000L),
                            )
                        },
                    )
                }
            }
        }

        compose.onNodeWithTag("trade_edit_" + closed.id).performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_closed_edit_entry").performTextReplacement("101")
        compose.onNodeWithTag("trade_closed_edit_save").performScrollTo().performClick()
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(FieldPatch.Set(101.0), edited?.entryPrice)
        }
        compose.onNodeWithTag("trade_closed_edit_cancel").performScrollTo().performClick()

        compose.onNodeWithTag("trade_manual_mark_action_" + openTrade.id)
            .performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_manual_mark_price").performTextReplacement("102.5")
        compose.onNodeWithTag("trade_manual_mark_save").performScrollTo().performClick()
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(102.5, markedPrice!!, 0.0)
        }
    }

}
