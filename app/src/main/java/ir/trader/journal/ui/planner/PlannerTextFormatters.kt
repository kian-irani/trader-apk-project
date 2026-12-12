package ir.trader.journal.ui.planner

import ir.trader.journal.domain.model.DailyTaskState
import java.util.Locale

internal fun stateLabel(state: DailyTaskState): String = when (state) {
    DailyTaskState.PLANNED -> "برنامه‌ریزی‌شده"
    DailyTaskState.STARTED -> "در حال انجام"
    DailyTaskState.DONE -> "انجام‌شده"
    DailyTaskState.SKIPPED -> "ردشده"
    DailyTaskState.CANCELLED -> "لغوشده"
    DailyTaskState.RESCHEDULED -> "منتقل‌شده"
}

internal fun formatMinute(minute: Int): String =
    "%02d:%02d".format(Locale.ROOT, minute / 60, minute % 60)
