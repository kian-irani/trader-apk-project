package ir.trader.journal.ui.onboarding

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import ir.trader.journal.ui.components.TraderErrorState
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsControlsAccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun switchAnnouncesItsLabelAndCheckedStateAndRemainsActionable() {
        composeRule.setContent {
            var checked by remember { mutableStateOf(true) }
            TraderJournalTheme(localeTag = "en-US") {
                SettingSwitch(
                    label = "Reduce motion",
                    checked = checked,
                    switchTag = "a11y_reduce_motion",
                    onCheckedChange = { checked = it },
                )
            }
        }

        val switch = composeRule.onNodeWithTag("a11y_reduce_motion")
        switch.assertContentDescriptionEquals("Reduce motion")
        switch.assertIsOn()
        switch.performClick()
        switch.assertIsOff()
    }

    @Test
    fun switchRemainsVisibleAndAccessibleAtLargeFontScale() {
        composeRule.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 1.8f)) {
                    SettingSwitch(
                        label = "Reduce motion",
                        checked = false,
                        switchTag = "a11y_large_font_switch",
                        onCheckedChange = {},
                    )
                }
            }
        }

        composeRule.onNodeWithTag("a11y_large_font_switch")
            .assertIsDisplayed()
            .assertContentDescriptionEquals("Reduce motion")
            .assertIsOff()
    }

    @Test
    fun errorStateIsGroupedAndAnnouncedPolitely() {
        composeRule.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                TraderErrorState(message = "Could not save settings.", testTag = "a11y_error")
            }
        }

        val error = composeRule.onNodeWithTag("a11y_error")
        error.assertIsDisplayed()
        assertEquals(
            LiveRegionMode.Polite,
            error.fetchSemanticsNode().config[SemanticsProperties.LiveRegion],
        )
    }
}
