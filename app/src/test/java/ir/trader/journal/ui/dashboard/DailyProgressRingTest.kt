package ir.trader.journal.ui.dashboard

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.junit.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DailyProgressRingTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun clampsProgressToValidPercentage() {
        composeRule.setContent {
            TraderJournalTheme { DailyProgressRing(progressPercent = 140) }
        }
        composeRule.onNodeWithText("100%").fetchSemanticsNode()
        composeRule.onNodeWithContentDescription("پیشرفت امروز: 100 درصد").fetchSemanticsNode()
        composeRule.onNodeWithTag("today_progress").fetchSemanticsNode()
    }
}
