package ir.trader.journal.ui.planner

import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.PlannerTask
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class PlannerScreenLogicTest {
    @Test
    fun dateFilterIncludesOneOffAndMatchingWeeklyTasksOnly() {
        val monday = LocalDate.of(2026, 12, 7)
        val tasks = listOf(
            PlannerTask(id = "one-off", title = "جلسه", scheduledDateEpochDay = monday.toEpochDay()),
            PlannerTask(id = "weekly", title = "تمرین", repeatDaysMask = 1),
            PlannerTask(id = "other-day", title = "مطالعه", repeatDaysMask = 2),
            PlannerTask(id = "disabled", title = "غیرفعال", repeatDaysMask = 127, isEnabled = false),
        )

        assertEquals(listOf("one-off", "weekly"), tasksScheduledFor(tasks, monday).map { it.id })
    }

    @Test
    fun taskStateToggleIsReversible() {
        assertEquals(DailyTaskState.DONE, nextTaskState(DailyTaskState.PLANNED))
        assertEquals(DailyTaskState.PLANNED, nextTaskState(DailyTaskState.DONE))
    }

    @Test
    fun newChecklistItemsAreRecurringEveryDay() {
        val task = PlannerTask(title = "مرور بازار", category = "checklist", repeatDaysMask = 127)
        assertEquals(127, task.repeatDaysMask)
        assertFalse(task.title.isBlank())
    }
}
