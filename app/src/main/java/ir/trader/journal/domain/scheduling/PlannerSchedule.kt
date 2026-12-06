package ir.trader.journal.domain.scheduling

import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import java.time.LocalDate

/**
 * repeatDaysMask uses Monday as bit 0 through Sunday as bit 6.
 * A task with a start date never repeats before that date.
 */
fun PlannerTask.isScheduledOn(date: LocalDate): Boolean {
    if (!isEnabled) return false
    val dateEpochDay = date.toEpochDay()
    if (scheduledDateEpochDay == dateEpochDay) return true
    if (repeatDaysMask == 0) return false
    if (scheduledDateEpochDay != null && dateEpochDay < scheduledDateEpochDay) return false
    val dayBit = 1 shl (date.dayOfWeek.value - 1)
    return repeatDaysMask and dayBit != 0
}

fun scheduledTasksForDate(tasks: List<PlannerTask>, date: LocalDate): List<PlannerTask> =
    tasks.filter { it.isScheduledOn(date) }
        .sortedWith(compareBy<PlannerTask> { it.startMinuteOfDay ?: Int.MAX_VALUE }
            .thenByDescending { it.priority }
            .thenBy { it.title.lowercase() })

data class PlannerDaySummary(
    val total: Int,
    val completed: Int,
    val started: Int,
    val skipped: Int,
) {
    val progressPercent: Int
        get() = if (total == 0) 0 else (completed * 100) / total
}

fun summarizePlannerDay(
    tasks: List<PlannerTask>,
    statuses: List<DailyTaskStatus>,
    date: LocalDate,
): PlannerDaySummary {
    val dayTasks = scheduledTasksForDate(tasks, date)
    val stateByTask = statuses.asSequence()
        .filter { it.dateEpochDay == date.toEpochDay() }
        .associate { it.taskId to it.state }
    return PlannerDaySummary(
        total = dayTasks.size,
        completed = dayTasks.count { stateByTask[it.id] == DailyTaskState.DONE },
        started = dayTasks.count { stateByTask[it.id] == DailyTaskState.STARTED },
        skipped = dayTasks.count { stateByTask[it.id] == DailyTaskState.SKIPPED },
    )
}

/**
 * Prefer an already-started task, then the next timed task, then an untimed
 * task ordered by priority. Completed/skipped/cancelled/rescheduled tasks
 * are never returned as the next action.
 */
fun nextPlannerTask(
    tasks: List<PlannerTask>,
    statuses: List<DailyTaskStatus>,
    date: LocalDate,
    currentMinuteOfDay: Int,
): PlannerTask? {
    val dayTasks = scheduledTasksForDate(tasks, date)
    val stateByTask = statuses.asSequence()
        .filter { it.dateEpochDay == date.toEpochDay() }
        .associate { it.taskId to it.state }
    val openTasks = dayTasks.filter { task ->
        stateByTask[task.id] !in setOf(
            DailyTaskState.DONE,
            DailyTaskState.SKIPPED,
            DailyTaskState.CANCELLED,
            DailyTaskState.RESCHEDULED,
        )
    }
    return openTasks.firstOrNull { stateByTask[it.id] == DailyTaskState.STARTED }
        ?: openTasks.filter { it.startMinuteOfDay != null && it.startMinuteOfDay >= currentMinuteOfDay }
            .minByOrNull { it.startMinuteOfDay!! }
        ?: openTasks.filter { it.startMinuteOfDay == null }
            .maxByOrNull { it.priority }
}
