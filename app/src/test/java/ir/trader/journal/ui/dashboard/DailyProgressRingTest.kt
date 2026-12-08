package ir.trader.journal.ui.dashboard

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.junit.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DailyProgressRingTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun zeroProgressIsAnnouncedAsAnEmptyProgressRange() {
        composeRule.setContent {
            TraderJournalTheme { DailyProgressRing(progressPercent = -20) }
        }

        val progressNode = composeRule.onNodeWithText("0%").fetchSemanticsNode()
        val progressRange = progressNode.config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(0f, progressRange.current, 0.001f)
        assertEquals(0f..1f, progressRange.range)
    }

    @Test fun clampsProgressToValidPercentage() {
        composeRule.setContent {
            TraderJournalTheme { DailyProgressRing(progressPercent = 140) }
        }
        composeRule.onNodeWithText("100%").fetchSemanticsNode()
        val progressNode = composeRule.onNodeWithText("100%").fetchSemanticsNode()
        val description = progressNode.config[SemanticsProperties.ContentDescription].single()
        val normalizedDigits = description.filter { it.isDigit() }
            .map { Character.getNumericValue(it) }
            .joinToString("")
        assertEquals("100", normalizedDigits)
        val progressRange = progressNode.config[SemanticsProperties.ProgressBarRangeInfo]
        assertEquals(1f, progressRange.current, 0.001f)
        assertEquals(0f..1f, progressRange.range)
        composeRule.onNodeWithTag("today_progress").fetchSemanticsNode()
    }
}
