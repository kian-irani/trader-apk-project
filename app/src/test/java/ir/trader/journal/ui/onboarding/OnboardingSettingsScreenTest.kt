package ir.trader.journal.ui.onboarding

import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.hasSetTextAction
import ir.trader.journal.data.TraderAppContainer
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.ui.navigation.AppNavigation
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.RuntimeEnvironment
import kotlinx.coroutines.runBlocking

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class OnboardingSettingsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun firstRunShowsWelcomeAndSavesInitialPreferences() {
        var completed: AppSettings? = null
        composeRule.setContent {
            TraderJournalTheme {
                OnboardingScreen(initial = AppSettings()) { completed = it }
            }
        }

        composeRule.onNodeWithText("به ژورنال تریدر خوش آمدید").assertExists()
        composeRule.onNodeWithText("ذخیره و شروع").performClick()
        composeRule.runOnIdle {
            assertNotNull(completed)
            assertTrue(completed!!.hasCompletedOnboarding)
            assertEquals("Asia/Tehran", completed!!.timezoneId)
            assertEquals("metric", completed!!.unitsSystem)
        }
    }

    @Test
    fun invalidTimezoneDoesNotCompleteOnboarding() {
        var completed: AppSettings? = null
        composeRule.setContent {
            TraderJournalTheme {
                OnboardingScreen(initial = AppSettings()) { completed = it }
            }
        }

        composeRule.onAllNodes(hasSetTextAction())[0].performTextClearance()
        composeRule.onAllNodes(hasSetTextAction())[0].performTextInput("Not/AZone")
        composeRule.onNodeWithText("ذخیره و شروع").performClick()
        composeRule.onNodeWithText("منطقه زمانی معتبر نیست.").assertExists()
        composeRule.runOnIdle { assertFalse(completed?.hasCompletedOnboarding == true) }
    }

    @Test
    fun settingsExposePermissionCenterAndKeepMt5ListenerFailClosed() {
        var saved: AppSettings? = null
        composeRule.setContent {
            TraderJournalTheme {
                SettingsScreen(settings = AppSettings(hasCompletedOnboarding = true)) { saved = it }
            }
        }

        composeRule.onNodeWithText("مرکز دسترسی‌ها").assertExists()
        composeRule.onNodeWithText("دسترسی اعلان‌های MT5").assertExists()
        composeRule.onNodeWithText("درخواست اجازه اعلان").assertExists()
        composeRule.onNodeWithText(
            "سرویس MT5 تا زمان پیاده‌سازی رضایت عملیاتی، مدیریت صف و امکان بازبینی/حذف رویدادها غیرفعال است؛ هیچ اعلانی در پس‌زمینه خوانده نمی‌شود.",
        ).assertExists()
        composeRule.onNodeWithText("ذخیره تنظیمات").performClick()
        composeRule.runOnIdle {
            assertNotNull(saved)
            assertTrue(saved!!.hasCompletedOnboarding)
        }
    }
}
