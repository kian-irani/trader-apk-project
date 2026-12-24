package ir.trader.journal.ui.components.v2

import androidx.compose.ui.test.assertIsDisplayed
import android.content.Context
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import ir.trader.journal.domain.presentation.PnlTone
import ir.trader.journal.domain.presentation.TradeReviewDraft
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
import java.util.concurrent.atomic.AtomicBoolean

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
        composeRule.onNodeWithContentDescription("Win rate, +1.50R").assertIsDisplayed()
    }

    @Test
    fun statTileUsesPersianAccessibilitySeparatorForPersianLocale() {
        composeRule.setContent {
            TraderJournalTheme(localeTag = "fa-IR") {
                TraderStatTile(label = "درصد برد", value = "+1.50R", tone = PnlTone.PROFIT)
            }
        }
        composeRule.onNodeWithContentDescription("درصد برد، +1.50R").assertIsDisplayed()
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
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TradeReviewContent(
                    initial = TradeReviewDraft(),
                    setups = listOf(TraderChoice("s1", "Breakout")),
                    mistakeOptions = listOf(TraderChoice("FOMO", "FOMO")),
                        onSave = { saved = it },
                    )
                }
            }
        }
        composeRule.onNodeWithTag("trader_choice_s1").performClick()
        composeRule.onNodeWithTag("trader_choice_FOMO").performClick()
        composeRule.onNodeWithTag("trader_choice_s1").assertIsSelected()
        composeRule.onNodeWithTag("trader_choice_FOMO").assertIsSelected()
        composeRule.onNodeWithTag("trade_review_save").performScrollTo().performClick()
        assertNotNull(saved)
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
    fun systemAnimatorScaleChangeIsObservedWhileComposeRemainsActive() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val resolver = context.contentResolver
        val settingUri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        val original = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        val reducedMotion = AtomicBoolean(true)
        try {
            Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
            resolver.notifyChange(settingUri, null)
            composeRule.setContent {
                TraderJournalTheme(reduceMotionEnabled = false) {
                    reducedMotion.set(rememberReducedMotion())
                }
            }
            composeRule.waitUntil(timeoutMillis = 2_000) { !reducedMotion.get() }

            Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
            assertEquals(0f, Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f), 0f)
            resolver.notifyChange(settingUri, null)
            composeRule.waitUntil(timeoutMillis = 2_000) { reducedMotion.get() }
        } finally {
            Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, original)
            resolver.notifyChange(settingUri, null)
        }
    }

    @Test
    fun localReducedMotionPreferenceOverridesEnabledSystemAnimations() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val resolver = context.contentResolver
        val original = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        try {
            Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
            resolver.notifyChange(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), null)
            val reducedMotion = AtomicBoolean(false)
            composeRule.setContent {
                TraderJournalTheme(reduceMotionEnabled = true) {
                    reducedMotion.set(rememberReducedMotion())
                }
            }
            composeRule.waitUntil(timeoutMillis = 2_000) { reducedMotion.get() }
        } finally {
            Settings.Global.putFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, original)
            resolver.notifyChange(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), null)
        }
    }

    @Test
    fun reducedMotionSkipsEntranceAnimationAndStartsFullyVisible() {
        assertEquals(1f, initialEnterProgress(reducedMotion = true), 0f)
        assertEquals(0f, initialEnterProgress(reducedMotion = false), 0f)
        assertFalse(shouldAnimateEnter(reducedMotion = true))
        assertTrue(shouldAnimateEnter(reducedMotion = false))
    }
}
