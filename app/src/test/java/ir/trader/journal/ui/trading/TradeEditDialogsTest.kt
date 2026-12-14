package ir.trader.journal.ui.trading

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.app.ActivityOptionsCompat

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.FieldPatch
import ir.trader.journal.domain.trading.ManualMarkResult
import ir.trader.journal.domain.trading.TradeEdit
import ir.trader.journal.domain.trading.TradeEditField
import ir.trader.journal.domain.trading.TradeEditRecord
import ir.trader.journal.domain.trading.TradeEditResult
import ir.trader.journal.domain.trading.TradeEditWarning
import ir.trader.journal.domain.trading.TradeFieldChange
import ir.trader.journal.ui.theme.TraderJournalTheme
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config


@Composable
private fun TradeEditTestTheme(content: @Composable () -> Unit) {
    val registryOwner = TestActivityResultRegistryOwner
    CompositionLocalProvider(LocalActivityResultRegistryOwner provides registryOwner) {
        TraderJournalTheme(content = content)
    }
}

private object TestActivityResultRegistryOwner : ActivityResultRegistryOwner {
    override val activityResultRegistry: ActivityResultRegistry =
        object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int,
                contract: ActivityResultContract<I, O>,
                input: I,
                options: ActivityOptionsCompat?,
            ) = Unit
        }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradeEditDialogsTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun closedTradeEditorPersistsPatchReasonAndDisplaysRevisionHistory() {
        val trade = closedTrade()
        val history = TradeEditRecord(
            id = "history-1",
            tradeId = trade.id,
            revision = 1,
            editedAtEpochMillis = 3L,
            changes = listOf(TradeFieldChange(TradeEditField.NOTES, "old", "corrected")),
            reason = "earlier correction",
        )
        var submitted: TradeEdit? = null
        compose.setContent {
            TradeEditTestTheme {
                TradingScreen(
                    trades = listOf(trade),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    observeTradeEditHistory = { flowOf(listOf(history)) },
                    onEditClosedTrade = { _, edit ->
                        submitted = edit
                        TradeEditResult.Applied(
                            trade = trade.copy(entryPrice = 2_001.0),
                            record = TradeEditRecord(
                                id = "history-2",
                                tradeId = trade.id,
                                revision = 2,
                                editedAtEpochMillis = 4L,
                                changes = listOf(TradeFieldChange(TradeEditField.ENTRY_PRICE, "2000", "2001")),
                                reason = edit.reason,
                            ),
                            warnings = setOf(TradeEditWarning.PROFIT_LOSS_NOT_RECALCULATED),
                        )
                    },
                )
            }
        }

        compose.onNodeWithTag("trade_edit_${trade.id}").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_edit_history_1").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_closed_edit_entry").performTextReplacement("2001")
        compose.onNodeWithTag("trade_closed_edit_reason").performTextReplacement("corrected typo")
        compose.onNodeWithTag("trade_closed_edit_save").performClick()
        compose.waitForIdle()

        compose.runOnIdle {
            assertEquals(FieldPatch.Set(2_001.0), submitted?.entryPrice)
            assertEquals("corrected typo", submitted?.reason)
        }
        compose.onNodeWithTag("trade_closed_edit_feedback").assertIsDisplayed()
        compose.onNodeWithTag("trade_closed_edit_pnl_warning").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("trade_closed_edit_save").performClick()
        compose.waitForIdle()
        assertTrue(compose.onAllNodesWithTag("trade_closed_edit_entry").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun openTradeCanSaveManualObservedPriceAndShowsFloatingRAndTimestamp() {
        val trade = openTrade()
        var markedPrice: Double? = null
        compose.setContent {
            TradeEditTestTheme {
                TradingScreen(
                    trades = listOf(trade),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    onSetManualMark = { _, price ->
                        markedPrice = price
                        ManualMarkResult.Applied(
                            trade.copy(
                                manualMarkPrice = price,
                                manualMarkAtEpochMillis = 5L,
                                updatedAtEpochMillis = 5L,
                            ),
                        )
                    },
                )
            }
        }

        compose.onNodeWithTag("trade_manual_mark_action_${trade.id}").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_manual_mark_price").performTextReplacement("2010")
        compose.onNodeWithTag("trade_manual_mark_save").performClick()
        compose.waitForIdle()

        compose.runOnIdle { assertEquals(2_010.0, markedPrice!!, 0.0) }
        compose.onNodeWithTag("trade_manual_mark_feedback").assertIsDisplayed()
        compose.onNodeWithTag("trade_manual_mark_current_r").assertIsDisplayed()
        compose.onNodeWithTag("trade_manual_mark_save").performClick()
        compose.waitForIdle()
        assertTrue(compose.onAllNodesWithTag("trade_manual_mark_price").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun openTradeManualPriceCanBeClearedWithoutChangingInitialStopLoss() {
        val trade = openTrade().copy(manualMarkPrice = 2_010.0, manualMarkAtEpochMillis = 4L)
        var clearedPrice: Double? = 10.0
        var cleared = false
        compose.setContent {
            TradeEditTestTheme {
                TradingScreen(
                    trades = listOf(trade),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    onSetManualMark = { _, price ->
                        clearedPrice = price
                        val result = trade.copy(manualMarkPrice = null, manualMarkAtEpochMillis = null)
                        cleared = result.initialStopLoss == 1_990.0
                        ManualMarkResult.Applied(result)
                    },
                )
            }
        }

        compose.onNodeWithTag("trade_manual_mark_action_${trade.id}").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_manual_mark_clear").performClick()
        compose.waitForIdle()

        compose.runOnIdle {
            assertNull(clearedPrice)
            assertTrue(cleared)
        }
        compose.onNodeWithTag("trade_manual_mark_feedback").assertIsDisplayed()
    }

    @Test
    fun manualMarkWithoutValidRiskShowsReasonAndDisablesSave() {
        val trade = openTrade().copy(stopLoss = null, initialStopLoss = null)
        var saveInvoked = false
        compose.setContent {
            TradeEditTestTheme {
                TradingScreen(
                    trades = listOf(trade),
                    primarySymbol = "XAUUSD",
                    isLoading = false,
                    onSaveTrade = {},
                    onDeleteTrade = {},
                    onSetManualMark = { _, _ ->
                        saveInvoked = true
                        ManualMarkResult.Rejected(
                            ir.trader.journal.domain.trading.ManualMarkError.NO_VALID_RISK,
                        )
                    },
                )
            }
        }

        compose.onNodeWithTag("trade_manual_mark_action_${trade.id}").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("trade_manual_mark_price").performTextReplacement("2010")
        compose.onNodeWithTag("trade_manual_mark_no_risk").assertIsDisplayed()
        compose.onNodeWithTag("trade_manual_mark_save").assertIsNotEnabled()
        compose.runOnIdle { assertTrue(!saveInvoked) }
    }

    private fun closedTrade() = TradeRecord(
        id = "closed-ui",
        symbol = "XAUUSD",
        direction = TradeDirection.BUY,
        entryPrice = 2_000.0,
        stopLoss = 1_985.0,
        initialStopLoss = 1_990.0,
        takeProfit = 2_025.0,
        exitPrice = 2_010.0,
        volume = 0.1,
        openedAtEpochMillis = 1L,
        closedAtEpochMillis = 2L,
        profitLoss = 10.0,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 2L,
    )

    private fun openTrade() = closedTrade().copy(
        id = "open-ui",
        exitPrice = null,
        closedAtEpochMillis = null,
        profitLoss = null,
        manualMarkPrice = null,
        manualMarkAtEpochMillis = null,
    )
}

