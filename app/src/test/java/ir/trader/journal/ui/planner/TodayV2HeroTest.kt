package ir.trader.journal.ui.planner

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.ui.components.TraderStateTags
import ir.trader.journal.ui.theme.TraderJournalTheme
import ir.trader.journal.ui.trading.SessionClockTags
import java.time.Instant
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TodayV2HeroTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val date = LocalDate.of(2026, 12, 8)
    private val now = Instant.parse("2026-12-08T10:00:00Z")

    private fun nextTask() = PlannerTask(
        id = "today-next",
        title = "مطالعه",
        scheduledDateEpochDay = date.toEpochDay(),
        startMinuteOfDay = 600,
        priority = 2,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 1L,
    )

    @Test
    fun heroShowsNextTaskApproximateSessionHoursAndAnimatedTimelineRows() {
        composeRule.setContent {
            TraderJournalTheme {
                TodayScreen(
                    tasks = listOf(nextTask()),
                    statuses = emptyList(),
                    date = date,
                    localeTag = "fa-IR",
                    currentMinuteOfDay = 540,
                    sessionNow = now,
                    onOpenPlanner = {},
                )
            }
        }

        composeRule.onNodeWithTag("today_hero").assertIsDisplayed()
        composeRule.onNodeWithText("مطالعه").assertIsDisplayed()
        composeRule.onNodeWithTag(SessionClockTags.CARD).assertIsDisplayed()
        composeRule.onNodeWithTag(SessionClockTags.row("london")).assertIsDisplayed()
        composeRule.onNodeWithTag(SessionClockTags.TEHRAN).assertIsDisplayed()
        composeRule.onNodeWithTag("timeline_task_today-next").assertIsDisplayed()
    }

    @Test
    fun heroAndSessionHoursRemainAvailableWhenTodayHasNoPlannerTasks() {
        composeRule.setContent {
            TraderJournalTheme {
                TodayScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    date = date,
                    localeTag = "fa-IR",
                    currentMinuteOfDay = 540,
                    sessionNow = now,
                    onOpenPlanner = {},
                )
            }
        }

        composeRule.onNodeWithTag("today_hero").assertIsDisplayed()
        composeRule.onNodeWithTag(SessionClockTags.CARD).assertIsDisplayed()
        composeRule.onNodeWithTag("today_empty_state").assertIsDisplayed()
    }

    @Test
    fun errorStateShowsRetryAndDoesNotRenderReadyHero() {
        var retryCount = 0
        composeRule.setContent {
            TraderJournalTheme {
                TodayScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    date = date,
                    localeTag = "fa-IR",
                    currentMinuteOfDay = 540,
                    sessionNow = now,
                    loadError = "خواندن برنامه روزانه ناموفق بود.",
                    onRetry = { retryCount++ },
                    onOpenPlanner = {},
                )
            }
        }

        composeRule.onNodeWithTag("today_error").assertIsDisplayed()
        composeRule.onNodeWithTag(TraderStateTags.RETRY).performClick()
        composeRule.runOnIdle { assertEquals(1, retryCount) }
        assertEquals(0, composeRule.onAllNodesWithTag("today_hero").fetchSemanticsNodes().size)
    }

    @Test
    fun loadingStateUsesSkeletonAndDoesNotRenderReadyHero() {
        composeRule.setContent {
            TraderJournalTheme {
                TodayScreen(
                    tasks = emptyList(),
                    statuses = emptyList(),
                    date = date,
                    localeTag = "fa-IR",
                    currentMinuteOfDay = 540,
                    sessionNow = now,
                    isLoading = true,
                    onOpenPlanner = {},
                )
            }
        }

        composeRule.onNodeWithTag("today_loading").assertIsDisplayed()
        composeRule.onNodeWithTag("today_loading_skeleton_header").assertIsDisplayed()
        composeRule.onNodeWithTag("today_loading_skeleton_hero").assertIsDisplayed()
        composeRule.onNodeWithTag("today_loading_skeleton_list").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("today_hero").fetchSemanticsNodes().size)
    }
}
