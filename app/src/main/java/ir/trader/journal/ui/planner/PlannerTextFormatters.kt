package ir.trader.journal.ui.planner

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R

import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.ui.util.DateFormatter
import java.time.LocalTime
import java.util.Locale

@Composable
internal fun stateLabel(state: DailyTaskState): String = when (state) {
    DailyTaskState.PLANNED -> stringResource(R.string.planner_state_planned)
    DailyTaskState.STARTED -> stringResource(R.string.planner_state_started)
    DailyTaskState.DONE -> stringResource(R.string.planner_state_done)
    DailyTaskState.SKIPPED -> stringResource(R.string.planner_state_skipped)
    DailyTaskState.CANCELLED -> stringResource(R.string.planner_state_cancelled)
    DailyTaskState.RESCHEDULED -> stringResource(R.string.planner_state_rescheduled)
}

internal fun formatMinute(minute: Int): String =
    "%02d:%02d".format(Locale.ROOT, minute / 60, minute % 60)


internal fun formatMinute(minute: Int, localeTag: String): String {
    val safeMinute = minute.coerceIn(0, 1439)
    return DateFormatter.formatTime(
        LocalTime.of(safeMinute / 60, safeMinute % 60),
        localeTag,
    )
}
