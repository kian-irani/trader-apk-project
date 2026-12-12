package ir.trader.journal.ui.components

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TraderScreenStateTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun successRendersDestinationContent() {
        composeRule.setContent {
            TraderJournalTheme { TraderStateHost(TraderScreenState.Success) { Text("loaded-content") } }
        }
        composeRule.onNodeWithText("loaded-content").assertIsDisplayed()
    }

    @Test
    fun emptyAndNoDataUseDifferentTagsAndDoNotRenderContent() {
        composeRule.setContent {
            TraderJournalTheme {
                TraderStateHost(TraderScreenState.Empty("خالی", "موردی ثبت نشده است")) { Text("loaded-content") }
            }
        }
        composeRule.onNodeWithTag(TraderStateTags.EMPTY).assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("loaded-content").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun loadingDoesNotRenderDestinationContent() {
        composeRule.setContent {
            TraderJournalTheme { TraderStateHost(TraderScreenState.Loading("در حال بارگذاری")) { Text("loaded-content") } }
        }
        composeRule.onNodeWithTag(TraderStateTags.LOADING).assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("loaded-content").fetchSemanticsNodes().isEmpty())
    }

    @Test
    fun errorRetryRunsOnlyWhenProvided() {
        var retries = 0
        composeRule.setContent {
            TraderJournalTheme { TraderStateHost(TraderScreenState.Error("خطا", onRetry = { retries++ })) { Text("loaded-content") } }
        }
        composeRule.onNodeWithTag(TraderStateTags.ERROR).assertIsDisplayed()
        composeRule.onNodeWithTag(TraderStateTags.RETRY).performClick()
        composeRule.runOnIdle { assertEquals(1, retries) }
    }

    @Test
    fun permissionStateOffersExplicitSettingsAction() {
        var opened = false
        composeRule.setContent {
            TraderJournalTheme {
                TraderStateHost(TraderScreenState.PermissionDenied("اعلان", "از تنظیمات فعال کنید", onOpenSettings = { opened = true })) {
                    Text("loaded-content")
                }
            }
        }
        composeRule.onNodeWithTag(TraderStateTags.PERMISSION_DENIED).assertIsDisplayed()
        composeRule.onNodeWithTag(TraderStateTags.OPEN_SETTINGS).performClick()
        composeRule.runOnIdle { assertEquals(true, opened) }
    }

    @Test
    fun disabledStateDoesNotMasqueradeAsEmpty() {
        composeRule.setContent {
            TraderJournalTheme {
                TraderStateHost(TraderScreenState.Disabled("بخش غیرفعال", "این بخش در تنظیمات خاموش است")) { Text("loaded-content") }
            }
        }
        composeRule.onNodeWithTag(TraderStateTags.DISABLED).assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag(TraderStateTags.EMPTY).fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("loaded-content").fetchSemanticsNodes().isEmpty())
    }
}
