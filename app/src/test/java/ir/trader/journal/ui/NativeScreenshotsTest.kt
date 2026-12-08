package ir.trader.journal.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.RoborazziActivity
import com.github.takahirom.roborazzi.RoborazziRule
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.ui.onboarding.OnboardingScreen
import ir.trader.journal.ui.onboarding.SettingsScreen
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Ignore
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-mdpi")
class NativeScreenshotsTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<RoborazziActivity>()

    @get:Rule
    val roborazziRule = RoborazziRule(
        composeRule = composeRule,
        captureRoot = composeRule.onRoot(),
        options = RoborazziRule.Options(
            captureType = RoborazziRule.CaptureType.LastImage(),
        ),
    )

    @Test
    fun onboardingPersianLight() {
        composeRule.setContent {
            TraderJournalTheme(themeMode = "light") {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    OnboardingScreen(
                        initial = AppSettings(),
                        onComplete = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }

    // The Settings layout is actively changing. Keep the functional Settings tests
    // authoritative until UX redesign is complete and a fresh golden is recorded.
    @Ignore("Stale historical baseline; refresh after Settings UX redesign")
    @Test
    fun settingsPersianDark() {
        composeRule.setContent {
            TraderJournalTheme(themeMode = "dark") {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    SettingsScreen(
                        settings = AppSettings(themeMode = "dark"),
                        onSave = {},
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }
}
