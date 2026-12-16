package ir.trader.journal.ui.dashboard

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.ui.theme.TraderJournalTheme
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DailyTimelineTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun timelineShowsCurrentMarkerAndOrdersScheduledTasks() {
        val date = LocalDate.of(2026, 12, 7)
        val later = PlannerTask(id="later", title="تمرین", scheduledDateEpochDay=date.toEpochDay(),
            startMinuteOfDay=900, priority=2, createdAtEpochMillis=1, updatedAtEpochMillis=1)
        val earlier = PlannerTask(id="earlier", title="مطالعه", scheduledDateEpochDay=date.toEpochDay(),
            startMinuteOfDay=600, priority=2, createdAtEpochMillis=1, updatedAtEpochMillis=1)
        composeRule.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                DailyTimeline(
                    tasks = listOf(later, earlier),
                    statuses = listOf(
                        DailyTaskStatus("earlier", date.toEpochDay(), DailyTaskState.DONE),
                        DailyTaskStatus("later", date.toEpochDay(), DailyTaskState.CANCELLED),
                    ),
                    date = date,
                    currentMinuteOfDay = 500,
                )
            }
        }
        composeRule.onNodeWithText("08:20").fetchSemanticsNode()
        composeRule.onNodeWithText("اکنون").fetchSemanticsNode()
        composeRule.onNodeWithText("مطالعه").fetchSemanticsNode()
        composeRule.onNodeWithText("تمرین").fetchSemanticsNode()
        composeRule.onNodeWithText("انجام‌شده").fetchSemanticsNode()
        composeRule.onNodeWithText("لغوشده").fetchSemanticsNode()
        composeRule.onNodeWithTag("timeline_now").fetchSemanticsNode()
        composeRule.onNodeWithContentDescription("اکنون، 08:20").fetchSemanticsNode()
        composeRule.onNodeWithContentDescription("10:00، مطالعه، انجام‌شده").fetchSemanticsNode()
        composeRule.onNodeWithTag("timeline_task_earlier").fetchSemanticsNode()
    }


    @Test fun timelineRowsExposeOneCompleteScreenReaderAnnouncement() {
        val date = LocalDate.of(2026, 12, 8)
        val task = PlannerTask(
            id = "screen-reader",
            title = "تمرین قدرتی",
            scheduledDateEpochDay = date.toEpochDay(),
            startMinuteOfDay = 450,
            priority = 1,
            createdAtEpochMillis = 1,
            updatedAtEpochMillis = 1,
        )
        composeRule.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                DailyTimeline(
                    tasks = listOf(task),
                    statuses = listOf(DailyTaskStatus("screen-reader", date.toEpochDay(), DailyTaskState.STARTED)),
                    date = date,
                    currentMinuteOfDay = 420,
                )
            }
        }

        composeRule.onNodeWithContentDescription("07:30، تمرین قدرتی، شروع‌شده").fetchSemanticsNode()
    }

    @Test fun timelineUsesPersianDigitsForCurrentMarkerAndTaskAnnouncement() {
        val date = LocalDate.of(2026, 12, 9)
        val task = PlannerTask(
            id = "persian-locale",
            title = "تمرین قدرتی",
            scheduledDateEpochDay = date.toEpochDay(),
            startMinuteOfDay = 450,
            priority = 1,
            createdAtEpochMillis = 1,
            updatedAtEpochMillis = 1,
        )
        composeRule.setContent {
            TraderJournalTheme(localeTag = "fa-IR") {
                DailyTimeline(
                    tasks = listOf(task),
                    statuses = listOf(DailyTaskStatus("persian-locale", date.toEpochDay(), DailyTaskState.STARTED)),
                    date = date,
                    currentMinuteOfDay = 420,
                )
            }
        }

        composeRule.onNodeWithText("۰۷:۰۰").fetchSemanticsNode()
        composeRule.onNodeWithText("۰۷:۳۰").fetchSemanticsNode()
        composeRule.onNodeWithContentDescription("اکنون، ۰۷:۰۰").fetchSemanticsNode()
        composeRule.onNodeWithContentDescription("۰۷:۳۰، تمرین قدرتی، شروع‌شده").fetchSemanticsNode()
    }

    @Test fun timelineKeepsUnscheduledTasksVisible() {
        val date = LocalDate.of(2026, 12, 7)
        val task = PlannerTask(id="unscheduled", title="یادداشت", scheduledDateEpochDay=date.toEpochDay(),
            startMinuteOfDay=null, priority=1, createdAtEpochMillis=1, updatedAtEpochMillis=1)
        composeRule.setContent {
            TraderJournalTheme {
                DailyTimeline(listOf(task), emptyList(), date, 600)
            }
        }
        composeRule.onNodeWithText("بدون زمان مشخص").fetchSemanticsNode()
        composeRule.onNodeWithText("یادداشت").fetchSemanticsNode()
    }
}
