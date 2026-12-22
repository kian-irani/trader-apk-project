package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.junit4.createComposeRule
import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradingProfileValidator
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradingProfilesSectionTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun accountDraftKeepsUnknownRiskValuesNullAndUnconfirmed() {
        var saved: TradingAccountProfile? = null
        compose.setContent {
            TraderJournalTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TradingProfilesSection(emptyList(), emptyList(), { saved = it }, { false }, {}, { false })
                }
            }
        }
        compose.onNodeWithTag("trading_profiles_add_account").performClick()
        compose.onNodeWithTag("trading_profile_account_name").performTextInput("Demo")
        compose.onNodeWithTag("trading_profile_account_currency").performTextInput("USD")
        compose.onNodeWithTag("trading_profile_save_draft").performClick()
        compose.waitForIdle()
        compose.runOnIdle {
            assertNotNull(saved)
            assertEquals("Demo", saved?.name)
            assertEquals("USD", saved?.currencyCode)
            assertNull(saved?.balance)
            assertNull(saved?.equity)
            assertNull(saved?.riskPercent)
            assertNull(saved?.riskBasis)
            assertFalse(saved?.isConfirmed == true)
        }
    }

    @Test
    fun incompleteAccountCannotBeConfirmed() {
        var saved: TradingAccountProfile? = null
        compose.setContent {
            TraderJournalTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TradingProfilesSection(emptyList(), emptyList(), { saved = it }, { false }, {}, { false })
                }
            }
        }
        compose.onNodeWithTag("trading_profiles_add_account").performClick()
        compose.onNodeWithTag("trading_profile_account_name").performTextInput("Demo")
        compose.onNodeWithTag("trading_profile_account_currency").performTextInput("USD")
        compose.onNodeWithTag("trading_profile_confirm").performClick()
        compose.onNodeWithTag("trading_profile_validation_error").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { assertNull(saved) }
    }

    @Test
    fun completeAccountNeedsExplicitConfirmation() {
        var saved: TradingAccountProfile? = null
        compose.setContent {
            TraderJournalTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TradingProfilesSection(emptyList(), emptyList(), { saved = it }, { false }, {}, { false })
                }
            }
        }
        compose.onNodeWithTag("trading_profiles_add_account").performClick()
        compose.onNodeWithTag("trading_profile_account_name").performTextInput("Demo")
        compose.onNodeWithTag("trading_profile_account_currency").performTextInput("USD")
        compose.onNodeWithTag("trading_profile_account_balance").performTextInput("10000")
        compose.onNodeWithTag("trading_profile_account_risk_percent").performTextInput("1")
        compose.onNodeWithTag("trading_profile_risk_basis_balance").performClick()
        compose.onNodeWithTag("trading_profile_confirm").performClick()
        compose.waitForIdle()
        compose.runOnIdle {
            assertTrue(saved?.isConfirmed == true)
            assertNull(saved?.equity)
            assertEquals(AccountRiskBasis.BALANCE, saved?.riskBasis)
            assertNull(saved?.let { TradingProfileValidator.account(it) })
        }
    }

    @Test
    fun incompleteInstrumentCanOnlyBeSavedAsDraft() {
        var saved: TradingInstrumentProfile? = null
        compose.setContent {
            TraderJournalTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TradingProfilesSection(emptyList(), emptyList(), {}, { false }, { saved = it }, { false })
                }
            }
        }
        compose.onNodeWithTag("trading_profiles_add_instrument").performClick()
        compose.onNodeWithTag("trading_profile_instrument_symbol").performTextInput("XAUUSD")
        compose.onNodeWithTag("trading_profile_confirm").performClick()
        compose.onNodeWithTag("trading_profile_validation_error").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { assertNull(saved) }
        compose.onNodeWithTag("trading_profile_save_draft").performClick()
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals("XAUUSD", saved?.symbol)
            assertFalse(saved?.isConfirmed == true)
            assertNull(saved?.tickSize)
            assertNull(saved?.tickValuePerLot)
        }
    }

    @Test
    fun instrumentConfirmationRequiresEveryContractAndCurrencyField() {
        var saved: TradingInstrumentProfile? = null
        compose.setContent {
            TraderJournalTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TradingProfilesSection(emptyList(), emptyList(), {}, { false }, { saved = it }, { false })
                }
            }
        }
        compose.onNodeWithTag("trading_profiles_add_instrument").performClick()
        compose.onNodeWithTag("trading_profile_instrument_symbol").performTextInput("XAUUSD")
        compose.onNodeWithTag("trading_profile_contract_size").performTextInput("100")
        compose.onNodeWithTag("trading_profile_tick_size").performTextInput("0.01")
        compose.onNodeWithTag("trading_profile_tick_value").performTextInput("1")
        compose.onNodeWithTag("trading_profile_tick_currency").performTextInput("USD")
        compose.onNodeWithTag("trading_profile_minimum_volume").performTextInput("0.01")
        compose.onNodeWithTag("trading_profile_maximum_volume").performTextInput("100")
        compose.onNodeWithTag("trading_profile_volume_step").performTextInput("0.01")
        compose.onNodeWithTag("trading_profile_confirm").performClick()
        compose.waitForIdle()
        compose.runOnIdle {
            assertTrue(saved?.isConfirmed == true)
            assertEquals("XAUUSD", saved?.symbol)
            assertEquals("USD", saved?.tickValueCurrencyCode)
            assertNull(saved?.let { TradingProfileValidator.instrument(it) })
        }
    }
}
