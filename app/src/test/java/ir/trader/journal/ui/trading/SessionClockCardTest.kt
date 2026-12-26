package ir.trader.journal.ui.trading

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertContentDescriptionContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import ir.trader.journal.ui.theme.TraderJournalTheme
import java.time.Instant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SessionClockCardTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun showsEverySessionRowAndTehranClock() {
        composeRule.setContent {
            TraderJournalTheme {
                SessionClockCard(now = Instant.parse("2026-01-14T10:00:00Z"), serverUtcOffsetMinutes = 120)
            }
        }
        composeRule.onNodeWithTag(SessionClockTags.CARD).assertIsDisplayed()
        listOf("london", "new_york", "tokyo").forEach {
            composeRule.onNodeWithTag(SessionClockTags.row(it)).assertIsDisplayed()
        }
        composeRule.onNodeWithTag(SessionClockTags.TEHRAN).assertIsDisplayed()
    }

    @Test
    fun sessionClockContentDescriptionUsesEnglishSeparatorAndDigits() {
        composeRule.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                SessionClockCard(now = Instant.parse("2026-01-14T10:00:00Z"), serverUtcOffsetMinutes = 120)
            }
        }

        composeRule.onNodeWithTag(SessionClockTags.row("london"))
            .assertContentDescriptionContains(", ", substring = true)
            .assertContentDescriptionContains("10:00", substring = true)
        composeRule.onNodeWithTag(SessionClockTags.TEHRAN)
            .assertContentDescriptionContains("13:30", substring = true)
    }

    @Test
    fun sessionClockUsesPersianDigitsForAllLocalTimes() {
        composeRule.setContent {
            TraderJournalTheme(localeTag = "fa-IR") {
                SessionClockCard(now = Instant.parse("2026-01-14T10:00:00Z"), serverUtcOffsetMinutes = 120)
            }
        }

        composeRule.onNodeWithTag(SessionClockTags.row("london"))
            .assertContentDescriptionContains("۱۰:۰۰", substring = true)
        composeRule.onNodeWithTag(SessionClockTags.TEHRAN)
            .assertContentDescriptionContains("۱۳:۳۰", substring = true)
    }

}
