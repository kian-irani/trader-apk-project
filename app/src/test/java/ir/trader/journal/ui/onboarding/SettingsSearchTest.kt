package ir.trader.journal.ui.onboarding

import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsSearchTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun searchMatchesPersianAndEnglishTermsAfterWhitespaceNormalization() {
        assertTrue(settingsSearchMatches("timezone", "time zone", "منطقه زمانی"))
        assertTrue(settingsSearchMatches("منطقه‌زمانی", "timezone", "منطقه زمانی"))
        assertTrue(settingsSearchMatches("پشتیبان‌گیری", "backup", "پشتیبان گیری"))
        assertTrue(settingsSearchMatches("MT5", "ژورنال خودکار از اعلان‌های MT5"))
        assertFalse(settingsSearchMatches("unrelated", "timezone", "منطقه زمانی"))
    }

    @Test
    fun settingsSearchFiltersOptionsWithoutChangingTheirSavedValues() {
        var saved: AppSettings? = null
        val initial = AppSettings(hasCompletedOnboarding = true)
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(settings = initial, onSave = { saved = it })
            }
        }

        composeRule.onNodeWithTag("settings_search").performTextInput("پشتیبان")
        composeRule.onNodeWithTag("settings_open_backup").assertIsDisplayed()
        composeRule.runOnIdle { assertTrue(composeRule.onAllNodesWithTag("settings_timezone").fetchSemanticsNodes().isEmpty()) }
        composeRule.onNodeWithTag("settings_save").assertIsDisplayed()
        composeRule.runOnIdle { assertTrue(saved == null) }

        composeRule.onNodeWithTag("settings_search").performTextClearance()
        composeRule.onNodeWithTag("settings_search").performTextInput("timezone")
        composeRule.onNodeWithTag("settings_timezone").assertIsDisplayed()
        composeRule.runOnIdle { assertTrue(composeRule.onAllNodesWithTag("settings_open_backup").fetchSemanticsNodes().isEmpty()) }
    }

    @Test
    fun searchingModuleNameFiltersTheRegistryBackedPicker() {
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(settings = AppSettings(hasCompletedOnboarding = true), onSave = {})
            }
        }

        composeRule.onNodeWithTag("settings_search").performTextInput("fitness")
        composeRule.onNodeWithTag("settings_module_fitness").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle {
            assertTrue(
                composeRule.onAllNodesWithTag("settings_module_sleep").fetchSemanticsNodes().isEmpty(),
            )
        }
    }

    @Test
    fun unmatchedSearchShowsAnExplicitEmptyState() {
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(settings = AppSettings(hasCompletedOnboarding = true), onSave = {})
            }
        }

        composeRule.onNodeWithTag("settings_search").performTextInput("not-a-setting")
        composeRule.onNodeWithTag("settings_search_empty_state").assertIsDisplayed()
        composeRule.onNodeWithText("نتیجه‌ای پیدا نشد").assertIsDisplayed()
    }
}
