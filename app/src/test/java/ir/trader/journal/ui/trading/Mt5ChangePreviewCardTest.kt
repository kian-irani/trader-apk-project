package ir.trader.journal.ui.trading

import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import ir.trader.journal.domain.trading.Mt5FieldChange
import ir.trader.journal.domain.trading.Mt5JournalChangePreview
import ir.trader.journal.domain.trading.Mt5JournalField
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class Mt5ChangePreviewCardTest {
    @get:Rule val composeRule = createComposeRule()

    private fun renderAccessibilityPreview(localeTag: String) {
        val preview = Mt5JournalChangePreview.Ready(
            "trade-1",
            listOf(Mt5FieldChange(Mt5JournalField.EXIT_PRICE, null, "2650.5", applicable = true)),
        )
        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag(localeTag))
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
                TraderJournalTheme(localeTag = localeTag) { Mt5ChangePreviewCard(preview) }
            }
        }
    }

    @Test
    fun changeAccessibilityDescriptionUsesEnglishJoinPhrase() {
        renderAccessibilityPreview("en-US")
        composeRule.onNodeWithContentDescription("Exit price. — to 2650.5").assertIsDisplayed()
    }

    @Test
    fun changeAccessibilityDescriptionUsesPersianJoinPhrase() {
        renderAccessibilityPreview("fa-IR")
        composeRule.onNodeWithContentDescription("قیمت خروج؛ از — به 2650.5").assertIsDisplayed()
    }

    @Test
    fun previewIsReadOnlyUnlessCallbacksAreExplicitlyProvided() {
        val preview = Mt5JournalChangePreview.Ready(
            "trade-1",
            listOf(Mt5FieldChange(Mt5JournalField.EXIT_PRICE, null, "2650.5", applicable = true)),
        )
        composeRule.setContent {
            TraderJournalTheme { Mt5ChangePreviewCard(preview) }
        }
        composeRule.onNodeWithTag(Mt5PreviewTags.CARD).assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag(Mt5PreviewTags.APPROVE).fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag(Mt5PreviewTags.REJECT).fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun historyOnlyChangeCannotBeApproved() {
        val preview = Mt5JournalChangePreview.Ready(
            "trade-1",
            listOf(Mt5FieldChange(Mt5JournalField.STOP_LOSS, "2590.0", "2595.0", applicable = false)),
        )
        composeRule.setContent {
            TraderJournalTheme { Mt5ChangePreviewCard(preview, onApprove = {}, onReject = {}) }
        }
        composeRule.onNodeWithTag(Mt5PreviewTags.HISTORY_ONLY + "_stop_loss", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag(Mt5PreviewTags.APPROVE).assertIsNotEnabled()
    }

    @Test
    fun explicitCallbacksAreInvokedOnlyByTheirButtons() {
        var approved = 0
        var rejected = 0
        val preview = Mt5JournalChangePreview.Ready(
            "trade-1",
            listOf(Mt5FieldChange(Mt5JournalField.EXIT_PRICE, null, "2650.5", applicable = true)),
        )
        composeRule.setContent {
            TraderJournalTheme {
                Mt5ChangePreviewCard(preview, onApprove = { approved++ }, onReject = { rejected++ })
            }
        }
        composeRule.onNodeWithTag(Mt5PreviewTags.APPROVE).performClick()
        composeRule.onNodeWithTag(Mt5PreviewTags.REJECT).performClick()
        composeRule.runOnIdle {
            assertEquals(1, approved)
            assertEquals(1, rejected)
        }
    }
}
