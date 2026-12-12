package ir.trader.journal.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TraderComponentsAccessibilityTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun metricCardAndStatusChipExposeMeaningfulTalkBackAnnouncements() {
        composeRule.setContent {
            TraderJournalTheme {
                Column {
                    TraderMetricCard(
                        label = "سود خالص",
                        value = "125 USD",
                        supportingText = "در حساب آزمایشی",
                    )
                    TraderStatusChip(
                        label = "در انتظار بررسی",
                        tone = TraderStatusTone.ATTENTION,
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("سود خالص، 125 USD").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("در انتظار بررسی").assertIsDisplayed()
    }


    @Test
    fun loadingAndErrorStatesExposeTextualMeaningWithoutRelyingOnColor() {
        composeRule.setContent {
            TraderJournalTheme {
                Column {
                    TraderLoadingState("در حال بارگذاری اطلاعات…", testTag = "screen_loading")
                    TraderErrorState("ذخیره اطلاعات انجام نشد.", testTag = "screen_error")
                }
            }
        }

        composeRule.onNodeWithTag("screen_loading").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("در حال بارگذاری اطلاعات…").assertIsDisplayed()
        composeRule.onNodeWithTag("screen_error").assertIsDisplayed()
        composeRule.onNodeWithText("ذخیره اطلاعات انجام نشد.").assertIsDisplayed()
    }

    @Test
    fun loadingAndErrorStatesRemainReadableAtLargeFontScale() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1.8f)) {
                TraderJournalTheme {
                    Column {
                        TraderLoadingState("در حال بارگذاری معاملات…")
                        TraderErrorState("ارتباط با مخزن محلی برقرار نشد.")
                    }
                }
            }
        }

        composeRule.onNodeWithText("در حال بارگذاری معاملات…").assertIsDisplayed()
        composeRule.onNodeWithText("ارتباط با مخزن محلی برقرار نشد.").assertIsDisplayed()
    }

    @Test
    fun metricCardContentRemainsVisibleAtLargeSystemFontScale() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                TraderJournalTheme {
                    TraderMetricCard(
                        label = "میانگین زمان خواب",
                        value = "7 ساعت و 30 دقیقه",
                        supportingText = "میانگین هفت روز اخیر",
                    )
                }
            }
        }

        composeRule.onNodeWithText("میانگین زمان خواب").assertIsDisplayed()
        composeRule.onNodeWithText("7 ساعت و 30 دقیقه").assertIsDisplayed()
        composeRule.onNodeWithText("میانگین هفت روز اخیر").assertIsDisplayed()
    }
}
