package ir.trader.journal.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.v2.traderEnter
import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import java.time.LocalDate
import java.util.Locale

/**
 * Chronological day view. The current-time marker is informational; it never changes task state.
 */
@Composable
fun DailyTimeline(
    tasks: List<PlannerTask>,
    statuses: List<DailyTaskStatus>,
    date: LocalDate,
    currentMinuteOfDay: Int,
    modifier: Modifier = Modifier,
) {
    val dayEpoch = date.toEpochDay()
    val scheduled = tasks.filter { it.startMinuteOfDay != null }.sortedBy { it.startMinuteOfDay }
    val unscheduled = tasks.filter { it.startMinuteOfDay == null }
    val now = currentMinuteOfDay.coerceIn(0, 1439)
    if (scheduled.isEmpty() && unscheduled.isEmpty()) {
        Text("برای این روز فعالیتی برنامه‌ریزی نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = modifier)
    } else {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            var markerShown = false
            scheduled.forEachIndexed { index, task ->
                val minute = task.startMinuteOfDay ?: 0
                if (!markerShown && minute >= now) {
                    NowMarker(now)
                    markerShown = true
                }
                val state = statuses.firstOrNull { it.taskId == task.id && it.dateEpochDay == dayEpoch }?.state
                    ?: DailyTaskState.PLANNED
                TimelineTaskRow(task, state, modifier = Modifier.traderEnter(index))
            }
            if (!markerShown) NowMarker(now)
            if (unscheduled.isNotEmpty()) {
                Text("بدون زمان مشخص", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                unscheduled.forEachIndexed { index, task ->
                    val state = statuses.firstOrNull { it.taskId == task.id && it.dateEpochDay == dayEpoch }?.state
                        ?: DailyTaskState.PLANNED
                    TimelineTaskRow(
                        task,
                        state,
                        showUnscheduledTime = true,
                        modifier = Modifier.traderEnter(scheduled.size + index),
                    )
                }
            }
        }
    }
}

@Composable
private fun NowMarker(minute: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().testTag("timeline_now").semantics {
            contentDescription = "اکنون، ${formatTimelineMinute(minute)}"
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
    ) {
        Text(formatTimelineMinute(minute), modifier = Modifier.width(58.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        }
        Text("اکنون", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun TimelineTaskRow(
    task: PlannerTask,
    state: DailyTaskState,
    showUnscheduledTime: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val markerColor = when (state) {
        DailyTaskState.DONE -> MaterialTheme.colorScheme.primary
        DailyTaskState.STARTED -> MaterialTheme.colorScheme.tertiary
        DailyTaskState.SKIPPED -> MaterialTheme.colorScheme.error
        DailyTaskState.CANCELLED -> MaterialTheme.colorScheme.error
        DailyTaskState.RESCHEDULED -> MaterialTheme.colorScheme.secondary
        DailyTaskState.PLANNED -> MaterialTheme.colorScheme.outline
    }
    Row(
        modifier = modifier.fillMaxWidth()
            .testTag("timeline_task_${task.id}")
            .semantics(mergeDescendants = true) {
                val time = if (showUnscheduledTime) "بدون زمان" else formatTimelineMinute(task.startMinuteOfDay ?: 0)
                contentDescription = "$time، ${task.title}، ${timelineStateLabel(state)}"
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
    ) {
        Text(
            if (showUnscheduledTime) "—" else formatTimelineMinute(task.startMinuteOfDay ?: 0),
            modifier = Modifier.width(58.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(Modifier.width(18.dp).height(62.dp), contentAlignment = Alignment.Center) {
            Spacer(Modifier.width(2.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
            Box(Modifier.size(10.dp).clip(CircleShape).background(markerColor).semantics {
                contentDescription = timelineStateLabel(state)
            })
        }
        Card(Modifier.weight(1f)) {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(task.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    timelineStateLabel(state),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun formatTimelineMinute(value: Int): String {
    val safe = value.coerceIn(0, 1439)
    return String.format(Locale.ROOT, "%02d:%02d", safe / 60, safe % 60)
}

private fun timelineStateLabel(state: DailyTaskState): String = when (state) {
    DailyTaskState.DONE -> "انجام‌شده"
    DailyTaskState.STARTED -> "شروع‌شده"
    DailyTaskState.SKIPPED -> "ردشده"
    DailyTaskState.CANCELLED -> "لغوشده"
    DailyTaskState.RESCHEDULED -> "تغییرزمان‌یافته"
    DailyTaskState.PLANNED -> "در انتظار"
}
