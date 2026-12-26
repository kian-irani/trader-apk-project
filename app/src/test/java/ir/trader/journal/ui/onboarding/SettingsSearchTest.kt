package ir.trader.journal.ui.onboarding

import ir.trader.journal.ui.setContentWithActivityResultRegistryOwner

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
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
    @get:Rule val composeRule = createAndroidComposeRule<ComponentActivity>()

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
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(settings = initial, onSave = { saved = it })
            }
        }

        composeRule.onNodeWithTag("settings_search").performTextInput("پشتیبان")
        composeRule.onNodeWithTag("settings_open_backup").assertIsDisplayed()
        composeRule.runOnIdle { assertTrue(composeRule.onAllNodesWithTag("settings_timezone").fetchSemanticsNodes().isEmpty()) }
        composeRule.onNodeWithTag("settings_save").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle { assertTrue(saved == null) }

        composeRule.onNodeWithTag("settings_search").performTextClearance()
        composeRule.onNodeWithTag("settings_search").performTextInput("timezone")
        composeRule.onNodeWithTag("settings_timezone").assertIsDisplayed()
        composeRule.runOnIdle { assertTrue(composeRule.onAllNodesWithTag("settings_open_backup").fetchSemanticsNodes().isEmpty()) }
    }

    @Test
    fun searchingModuleNameFiltersTheRegistryBackedPicker() {
        setPersianContent {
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
        setPersianContent {
            TraderJournalTheme {
                SettingsScreen(settings = AppSettings(hasCompletedOnboarding = true), onSave = {})
            }
        }

        composeRule.onNodeWithTag("settings_search").performTextInput("not-a-setting")
        composeRule.onNodeWithTag("settings_search_empty_state").assertIsDisplayed()
        composeRule.onNodeWithText("نتیجه‌ای پیدا نشد").assertIsDisplayed()
    }

    @Test
    fun settingsAndPermissionSectionsUseEnglishResourcesAndKeepPersianModuleSearch() {
        composeRule.setContentWithActivityResultRegistryOwner {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("en-US"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                TraderJournalTheme(localeTag = "en-US") {
                    SettingsScreen(
                        settings = AppSettings(hasCompletedOnboarding = true),
                        onSave = {},
                    )
                }
            }
        }

        composeRule.onNodeWithText("Settings").assertIsDisplayed()
        composeRule.onNodeWithText("Search settings").assertIsDisplayed()
        composeRule.onNodeWithText("Permission center").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("MT5 notification access").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_mt5_consent").performScrollTo().assertContentDescriptionContains("Consent to use MT5 notifications")
        composeRule.onNodeWithTag("settings_search").performTextInput("برنامه")
        composeRule.onNodeWithTag("settings_module_planner").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle {
            assertTrue(
                composeRule.onAllNodesWithTag("settings_module_sleep").fetchSemanticsNodes().isEmpty(),
            )
        }
    }

    @Test
    fun moduleSearchKeywordResourceMapsEverySupportedModule() {
        val moduleIds = listOf("planner", "sleep", "habits", "fitness", "study", "personal", "trading", "journal", "reports")
        val resourceIds = moduleIds.map(::moduleSearchKeywordResource)
        assertTrue(resourceIds.all { it != 0 })
        assertEquals(moduleIds.size, resourceIds.distinct().size)
        assertEquals(0, moduleSearchKeywordResource("unknown"))
    }

    private fun setPersianContent(content: @Composable () -> Unit) {
        composeRule.setContentWithActivityResultRegistryOwner {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("fa-IR"))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                content()
            }
        }
    }

}
