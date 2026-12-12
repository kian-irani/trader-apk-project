package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import ir.trader.journal.domain.model.InstrumentMetadata
import ir.trader.journal.domain.model.SizingCapitalBasis
import ir.trader.journal.domain.model.TradingAccountMetadata
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TradingMetadataPanelTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun capturesOnlyExplicitlyEnteredAccountCapitalAndSourceConfirmation() {
        var saved: TradingAccountMetadata? = null
        compose.setContent {
            TraderJournalTheme {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    TradingMetadataPanel(
                        accounts = emptyList(),
                        instruments = emptyList(),
                        onSaveAccount = { saved = it },
                        onDeleteAccount = {},
                        onSaveInstrument = {},
                        onDeleteInstrument = {},
                    )
                }
            }
        }

        compose.onNodeWithTag("trading_metadata_add_account").performClick()
        compose.onNodeWithTag("trading_account_alias").performTextInput("Monta Primary")
        compose.onNodeWithTag("trading_account_currency").performTextInput("USD")
        compose.onNodeWithTag("trading_account_balance").performTextInput("۱۰٬۰۰۰")
        compose.onNodeWithTag("trading_account_basis_balance").performClick()
        compose.onNodeWithTag("trading_account_risk_percent").performTextInput("۱")
        compose.onNodeWithTag("trading_account_source").performTextInput("Synthetic statement")
        compose.onNodeWithTag("trading_account_source_confirmation").performClick()
        compose.onNodeWithTag("trading_account_save").performScrollTo().performClick()
        compose.waitForIdle()

        compose.runOnIdle {
            assertNotNull(saved)
            assertEquals("Monta Primary", saved!!.accountAlias)
            assertEquals("USD", saved!!.currencyCode)
            assertEquals(10_000.0, saved!!.balance!!, 0.000001)
            assertEquals(SizingCapitalBasis.BALANCE, saved!!.sizingCapitalBasis)
            assertEquals(1.0, saved!!.riskPercent!!, 0.000001)
            assertEquals("Synthetic statement", saved!!.sourceLabel)
            assertTrue(saved!!.confirmedAtEpochMillis > 0L)
        }
    }

    @Test
    fun requiresAnExplicitSourceConfirmationBeforeSavingAnAccount() {
        compose.setContent {
            TraderJournalTheme {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    TradingMetadataPanel(
                        accounts = emptyList(),
                        instruments = emptyList(),
                        onSaveAccount = {},
                        onDeleteAccount = {},
                        onSaveInstrument = {},
                        onDeleteInstrument = {},
                    )
                }
            }
        }

        compose.onNodeWithTag("trading_metadata_add_account").performClick()
        compose.onNodeWithTag("trading_account_alias").performTextInput("Demo")
        compose.onNodeWithTag("trading_account_source").performTextInput("Personal record")
        compose.onNodeWithTag("trading_account_save").performScrollTo().performClick()
        compose.onNodeWithTag("trading_account_error").assertIsDisplayed()
    }

    @Test
    fun capturesCompleteSyntheticInstrumentSpecificationAfterConfirmation() {
        var saved: InstrumentMetadata? = null
        compose.setContent {
            TraderJournalTheme {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    TradingMetadataPanel(
                        accounts = emptyList(),
                        instruments = emptyList(),
                        onSaveAccount = {},
                        onDeleteAccount = {},
                        onSaveInstrument = { saved = it },
                        onDeleteInstrument = {},
                    )
                }
            }
        }

        compose.onNodeWithTag("trading_metadata_add_instrument").performClick()
        compose.onNodeWithTag("trading_instrument_symbol").performTextInput("XAUUSD")
        compose.onNodeWithTag("trading_instrument_contract_size").performTextInput("100")
        compose.onNodeWithTag("trading_instrument_tick_size").performTextInput("0.5")
        compose.onNodeWithTag("trading_instrument_tick_value").performTextInput("0.5")
        compose.onNodeWithTag("trading_instrument_tick_currency").performTextInput("USD")
        compose.onNodeWithTag("trading_instrument_lot_step").performTextInput("0.01")
        compose.onNodeWithTag("trading_instrument_minimum_lot").performTextInput("0.01")
        compose.onNodeWithTag("trading_instrument_maximum_lot").performTextInput("100")
        compose.onNodeWithTag("trading_instrument_source").performTextInput("Synthetic specification")
        compose.onNodeWithTag("trading_instrument_source_confirmation").performClick()
        compose.onNodeWithTag("trading_instrument_save").performScrollTo().performClick()
        compose.waitForIdle()

        compose.runOnIdle {
            assertNotNull(saved)
            assertEquals("XAUUSD", saved!!.symbol)
            assertEquals(100.0, saved!!.contractSize!!, 0.000001)
            assertEquals(0.5, saved!!.tickSize!!, 0.000001)
            assertEquals(0.5, saved!!.tickValuePerLot!!, 0.000001)
            assertEquals("USD", saved!!.tickValueCurrencyCode)
            assertEquals(0.01, saved!!.lotStep!!, 0.000001)
            assertEquals(100.0, saved!!.maximumLot!!, 0.000001)
            assertEquals("Synthetic specification", saved!!.sourceLabel)
        }
    }

    @Test
    fun savedMetadataListOffersEditAndConfirmedDeleteEntryPoints() {
        val account = TradingAccountMetadata(
            id = "account-1",
            accountAlias = "Monta Primary",
            sourceLabel = "Statement",
            confirmedAtEpochMillis = 100L,
        )
        val instrument = InstrumentMetadata(
            symbol = "XAUUSD",
            sourceLabel = "Specification",
            confirmedAtEpochMillis = 100L,
        )
        compose.setContent {
            TraderJournalTheme {
                TradingMetadataPanel(
                    accounts = listOf(account),
                    instruments = listOf(instrument),
                    onSaveAccount = {},
                    onDeleteAccount = {},
                    onSaveInstrument = {},
                    onDeleteInstrument = {},
                )
            }
        }

        compose.onNodeWithTag("trading_metadata_account_account-1").assertExists()
        compose.onNodeWithTag("trading_metadata_instrument_XAUUSD").assertExists()
        compose.onNodeWithTag("trading_metadata_edit_account_account-1").assertExists()
        compose.onNodeWithTag("trading_metadata_delete_instrument_XAUUSD").assertExists()
    }
}
