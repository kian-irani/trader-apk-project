package ir.trader.journal.ui.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.performTextInput
import ir.trader.journal.domain.model.PropFirmRiskProfile
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class TradeRiskProfilesSettingsPanelTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun savesOnlyExplicitlyEnteredRiskThresholds() {
        var saved: PropFirmRiskProfile? = null
        compose.setContent {
            TraderJournalTheme {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    TradeRiskProfilesSettingsPanel(
                    profiles = emptyList(),
                    onSave = { saved = it },
                    onDelete = {},
                    )
                }
            }
        }

        compose.onNodeWithTag("risk_profile_name").performScrollTo().performTextInput("Manual challenge")
        compose.onNodeWithTag("risk_profile_source").performScrollTo().performTextInput("Challenge rulebook")
        compose.onNodeWithTag("risk_profile_currency").performScrollTo().performTextInput("USD")
        compose.onNodeWithTag("risk_profile_daily_loss").performScrollTo().performTextInput("۱۰۰٫۵")
        compose.onNodeWithTag("risk_profile_weekly_loss").performScrollTo().performTextInput("200")
        compose.onNodeWithTag("risk_profile_daily_drawdown").performScrollTo().performTextInput("350")
        compose.onNodeWithTag("risk_profile_total_drawdown").performScrollTo().performTextInput("500")
        compose.onNodeWithTag("risk_profile_max_trades").performScrollTo().performTextInput("3")
        compose.onNodeWithTag("risk_profile_save").performScrollTo().performClick()
        compose.waitForIdle()

        compose.runOnIdle {
            assertNotNull(saved)
            assertEquals(100.5, saved!!.dailyLossLimit!!, 0.0)
            assertEquals(200.0, saved!!.weeklyLossLimit!!, 0.0)
            assertEquals(350.0, saved!!.dailyDrawdownLimit!!, 0.0)
            assertEquals(500.0, saved!!.totalDrawdownLimit!!, 0.0)
            assertEquals(3, saved!!.maxTradesPerDay)
            assertEquals("USD", saved!!.currencyCode)
        }
    }

    @Test
    fun rejectsMoneyThresholdWithoutAnExplicitCurrency() {
        compose.setContent {
            TraderJournalTheme {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    TradeRiskProfilesSettingsPanel(
                    profiles = emptyList(),
                    onSave = {},
                    onDelete = {},
                    )
                }
            }
        }

        compose.onNodeWithTag("risk_profile_name").performScrollTo().performTextInput("No currency")
        compose.onNodeWithTag("risk_profile_source").performScrollTo().performTextInput("Personal plan")
        compose.onNodeWithTag("risk_profile_daily_loss").performScrollTo().performTextInput("100")
        compose.onNodeWithTag("risk_profile_save").performScrollTo().performClick()

        compose.onNodeWithTag("risk_profile_validation_error").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun deleteInvokesCallbackOnlyForTheSelectedProfile() {
        var deleted: String? = null
        val profile = PropFirmRiskProfile(
            id = "profile-delete",
            name = "Delete me",
            sourceLabel = "Personal plan",
            maxTradesPerDay = 2,
        )
        compose.setContent {
            TraderJournalTheme {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    TradeRiskProfilesSettingsPanel(
                    profiles = listOf(profile),
                    onSave = {},
                    onDelete = { deleted = it },
                    )
                }
            }
        }

        compose.onNodeWithTag("risk_profile_delete").performScrollTo().performClick()
        compose.waitForIdle()

        compose.runOnIdle { assertEquals("profile-delete", deleted) }
    }
}
