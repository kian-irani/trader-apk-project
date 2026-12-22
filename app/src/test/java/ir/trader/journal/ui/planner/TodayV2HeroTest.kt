package ir.trader.journal.ui.planner

import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.ui.components.TraderStateTags
import ir.trader.journal.ui.theme.TraderJournalTheme
import ir.trader.journal.ui.trading.SessionClockTags
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    private fun renderAtWidth(widthDp: Int) {
        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                screenWidthDp = widthDp
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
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
        }
    }

    @Test
    fun expandedWidthRendersSeparatePlannerAndQuickEntryPanes() {
        renderAtWidth(840)

        composeRule.onNodeWithTag("today_expanded_two_pane").assertIsDisplayed()
        composeRule.onNodeWithTag("today_expanded_primary_pane").assertIsDisplayed()
        composeRule.onNodeWithTag("today_expanded_entries_pane").assertIsDisplayed()
        assertEquals(1, composeRule.onAllNodesWithTag("today_open_life").fetchSemanticsNodes().size)
        assertEquals(1, composeRule.onAllNodesWithTag("today_open_wellness").fetchSemanticsNodes().size)
        assertEquals(1, composeRule.onAllNodesWithTag("today_open_personal").fetchSemanticsNodes().size)
    }

    @Test
    fun expandedTodayPanesFollowRtlReadingOrder() {
        composeRule.setContent {
            val configuration = Configuration(LocalConfiguration.current).apply {
                screenWidthDp = 840
            }
            CompositionLocalProvider(
                LocalConfiguration provides configuration,
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme(localeTag = "fa-IR") {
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
        }

        composeRule.onNodeWithTag("today_expanded_primary_pane").assertIsDisplayed()
        composeRule.onNodeWithTag("today_expanded_entries_pane").assertIsDisplayed()
        val primaryLeft = composeRule.onNodeWithTag("today_expanded_primary_pane")
            .fetchSemanticsNode().boundsInRoot.left
        val entriesLeft = composeRule.onNodeWithTag("today_expanded_entries_pane")
            .fetchSemanticsNode().boundsInRoot.left
        assertTrue("RTL places the first (primary) pane to the right", primaryLeft > entriesLeft)
    }

    @Test
    fun mediumWidthKeepsTodayInTheSingleColumnFlow() {
        renderAtWidth(839)

        assertEquals(0, composeRule.onAllNodesWithTag("today_expanded_two_pane").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("today_expanded_primary_pane").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("today_expanded_entries_pane").fetchSemanticsNodes().size)
        assertEquals(1, composeRule.onAllNodesWithTag("today_open_life").fetchSemanticsNodes().size)
        assertEquals(1, composeRule.onAllNodesWithTag("today_open_wellness").fetchSemanticsNodes().size)
        assertEquals(1, composeRule.onAllNodesWithTag("today_open_personal").fetchSemanticsNodes().size)
    }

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
    fun sameCompositionResizePreservesTodaySelectedDate() {
        val widthState = AtomicReference<MutableState<Int>?>(null)
        composeRule.setContent {
            val width = remember { mutableStateOf(839) }
            widthState.set(width)
            val configuration = Configuration(LocalConfiguration.current).apply {
                screenWidthDp = width.value
            }
            CompositionLocalProvider(LocalConfiguration provides configuration) {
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
        }

        val initialDate = composeRule.onNodeWithTag("today_selected_date")
            .fetchSemanticsNode().config[SemanticsProperties.Text].first().text
        assertEquals(0, composeRule.onAllNodesWithTag("today_expanded_two_pane").fetchSemanticsNodes().size)

        composeRule.runOnIdle { widthState.get()!!.value = 840 }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_expanded_two_pane").assertIsDisplayed()
        val expandedDate = composeRule.onNodeWithTag("today_selected_date")
            .fetchSemanticsNode().config[SemanticsProperties.Text].first().text
        assertEquals(initialDate, expandedDate)

        composeRule.runOnIdle { widthState.get()!!.value = 839 }
        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodesWithTag("today_expanded_two_pane").fetchSemanticsNodes().size)
        val mediumDate = composeRule.onNodeWithTag("today_selected_date")
            .fetchSemanticsNode().config[SemanticsProperties.Text].first().text
        assertEquals(initialDate, mediumDate)
    }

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
        composeRule.onNodeWithTag("today_hero").assertIsDisplayed()
        composeRule.onNodeWithText("زمان برنامه‌ریزی‌شده: ۱۰:۰۰").assertIsDisplayed()
        composeRule.onNodeWithTag(SessionClockTags.CARD).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(SessionClockTags.row("london")).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag(SessionClockTags.TEHRAN).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("timeline_task_today-next").performScrollTo().assertIsDisplayed()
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
        composeRule.onNodeWithTag(SessionClockTags.CARD).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("today_empty_state").performScrollTo().assertIsDisplayed()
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
    fun todayDashboardLocalizesProgressAndTimelineForEnglish() {
        val laterTask = PlannerTask(
            id = "today-later",
            title = "Workout",
            scheduledDateEpochDay = date.toEpochDay(),
            startMinuteOfDay = 720,
            priority = 1,
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L,
        )
        composeRule.setContent {
            TraderJournalTheme(themeMode = "dark", localeTag = "en-US") {
                TodayScreen(
                    tasks = listOf(nextTask(), laterTask),
                    statuses = listOf(
                        DailyTaskStatus(nextTask().id, date.toEpochDay(), DailyTaskState.DONE),
                        DailyTaskStatus(laterTask.id, date.toEpochDay(), DailyTaskState.STARTED),
                    ),
                    date = date,
                    localeTag = "en-US",
                    currentMinuteOfDay = 540,
                    sessionNow = now,
                    onOpenPlanner = {},
                )
            }
        }

        composeRule.onNodeWithText("Today").assertIsDisplayed()
        composeRule.onNodeWithText("Scheduled for 10:00").assertIsDisplayed()
        composeRule.onNodeWithTag("today_progress").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Today's progress").assertIsDisplayed()
        composeRule.onNodeWithText("1 of 2 activities completed").assertIsDisplayed()
        composeRule.onNodeWithText("Now").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Completed").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Started").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Sleep and habits").assertIsDisplayed()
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
