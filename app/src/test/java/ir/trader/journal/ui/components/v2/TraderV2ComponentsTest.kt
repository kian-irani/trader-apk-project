package ir.trader.journal.ui.components.v2

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import ir.trader.journal.domain.presentation.PnlTone
import ir.trader.journal.domain.presentation.TradeReviewDraft
import ir.trader.journal.ui.theme.TraderJournalTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Heavy-suite only (ui package): renders the v2 kit and checks the TalkBack announcements. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TraderV2ComponentsTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun statTileAnnouncesLabelAndValueOnce() {
        composeRule.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                TraderStatTile(label = "Win rate", value = "+1.50R", tone = PnlTone.PROFIT)
            }
        }
        composeRule.onNodeWithContentDescription("Win rate، +1.50R").assertIsDisplayed()
    }

    @Test
    fun heroCardExposesClampedProgress() {
        composeRule.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                TraderHeroCard(title = "Today", headline = "Next: London open", progressPercent = 150)
            }
        }
        composeRule.onNodeWithText("100%").assertIsDisplayed()
    }

    @Test
    fun reviewContentReturnsTheTappedSelectionsOnSave() {
        var saved: TradeReviewDraft? = null
        composeRule.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                TradeReviewContent(
                    initial = TradeReviewDraft(),
                    setups = listOf(TraderChoice("s1", "Breakout")),
                    mistakeOptions = listOf(TraderChoice("FOMO", "FOMO")),
                    onSave = { saved = it },
                )
            }
        }
        composeRule.onNodeWithText("Breakout").performClick()
        composeRule.onNodeWithText("FOMO").performClick()
        composeRule.onNodeWithText("Save review").performClick()
        assertEquals("s1", saved?.setupId)
        assertEquals(setOf("FOMO"), saved?.mistakeTags)
    }

    @Test
    fun reducedMotionCombinesLocalPreferenceWithAndroidSystemScale() {
        assertFalse(shouldReduceMotion(userPreference = false, systemAnimatorDurationScale = 1f))
        assertFalse(shouldReduceMotion(userPreference = false, systemAnimatorDurationScale = 0.5f))
        assertTrue(shouldReduceMotion(userPreference = true, systemAnimatorDurationScale = 1f))
        assertTrue(shouldReduceMotion(userPreference = false, systemAnimatorDurationScale = 0f))
        assertTrue(shouldReduceMotion(userPreference = true, systemAnimatorDurationScale = 0f))
    }

    @Test
    fun reducedMotionSkipsEntranceAnimationAndStartsFullyVisible() {
        assertEquals(1f, initialEnterProgress(reducedMotion = true), 0f)
        assertEquals(0f, initialEnterProgress(reducedMotion = false), 0f)
        assertFalse(shouldAnimateEnter(reducedMotion = true))
        assertTrue(shouldAnimateEnter(reducedMotion = false))
    }
}
