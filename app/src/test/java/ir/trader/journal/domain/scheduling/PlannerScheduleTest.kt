package ir.trader.journal.domain.scheduling

import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class PlannerScheduleTest {
    private val monday = LocalDate.of(2026, 12, 7)

    private fun task(
        id: String,
        date: LocalDate? = monday,
        repeatMask: Int = 0,
        startMinute: Int? = null,
        priority: Int = 2,
        enabled: Boolean = true,
    ) = PlannerTask(
        id = id,
        title = id,
        scheduledDateEpochDay = date?.toEpochDay(),
        startMinuteOfDay = startMinute,
        priority = priority,
        repeatDaysMask = repeatMask,
        isEnabled = enabled,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 1L,
    )

    @Test
    fun repeatMaskUsesMondayToSundayBitsAndHonorsStartDate() {
        val recurring = task("recurring", repeatMask = (1 shl 0) or (1 shl 2))
        assertTrue(recurring.isScheduledOn(monday))
        assertFalse(recurring.isScheduledOn(monday.plusDays(1)))
        assertTrue(recurring.isScheduledOn(monday.plusDays(2)))
        assertFalse(recurring.isScheduledOn(monday.minusWeeks(1)))
    }

    @Test
    fun oneOffDisabledAndAllWeekTasksAreResolvedCorrectly() {
        val oneOff = task("one-off")
        val disabled = task("disabled", enabled = false)
        val everyDay = task("every-day", repeatMask = 127)
        assertTrue(oneOff.isScheduledOn(monday))
        assertFalse(oneOff.isScheduledOn(monday.plusDays(1)))
        assertFalse(disabled.isScheduledOn(monday))
        assertTrue(everyDay.isScheduledOn(monday.plusDays(6)))
    }

    @Test
    fun summaryCountsOnlyTasksScheduledForTheSelectedDate() {
        val tasks = listOf(task("a"), task("b"), task("c"), task("other", date = monday.plusDays(1)))
        val statuses = listOf(
            DailyTaskStatus("a", monday.toEpochDay(), DailyTaskState.DONE, updatedAtEpochMillis = 2L),
            DailyTaskStatus("b", monday.toEpochDay(), DailyTaskState.STARTED, updatedAtEpochMillis = 2L),
            DailyTaskStatus("c", monday.toEpochDay(), DailyTaskState.SKIPPED, updatedAtEpochMillis = 2L),
        )
        val summary = summarizePlannerDay(tasks, statuses, monday)
        assertEquals(3, summary.total)
        assertEquals(1, summary.completed)
        assertEquals(1, summary.started)
        assertEquals(1, summary.skipped)
        assertEquals(33, summary.progressPercent)
    }

    @Test
    fun nextTaskPrefersStartedThenFutureThenHighestPriorityUntimed() {
        val started = task("started", startMinute = 300)
        val future = task("future", startMinute = 700)
        val past = task("past", startMinute = 400)
        val untimedLow = task("untimed-low", startMinute = null, priority = 1)
        val untimedHigh = task("untimed-high", startMinute = null, priority = 5)
        val statuses = listOf(DailyTaskStatus("started", monday.toEpochDay(), DailyTaskState.STARTED))
        assertSame(started, nextPlannerTask(listOf(future, started, past), statuses, monday, 600))
        assertSame(future, nextPlannerTask(listOf(past, future), emptyList(), monday, 600))
        assertSame(untimedHigh, nextPlannerTask(listOf(untimedLow, untimedHigh), emptyList(), monday, 600))
    }

    @Test
    fun terminalStatusesAreNotSelectedAsNextAction() {
        val done = task("done", startMinute = 700)
        val skipped = task("skipped", startMinute = 800)
        val statuses = listOf(
            DailyTaskStatus("done", monday.toEpochDay(), DailyTaskState.DONE),
            DailyTaskStatus("skipped", monday.toEpochDay(), DailyTaskState.SKIPPED),
        )
        assertNull(nextPlannerTask(listOf(done, skipped), statuses, monday, 600))
    }
}
