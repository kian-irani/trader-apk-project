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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import ir.trader.journal.R
import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.ui.components.v2.traderEnter
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.util.currentLocaleTag
import java.time.LocalDate
import java.time.LocalTime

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
    val localeTag = currentLocaleTag()
    val dayEpoch = date.toEpochDay()
    val scheduled = tasks.filter { it.startMinuteOfDay != null }.sortedBy { it.startMinuteOfDay }
    val unscheduled = tasks.filter { it.startMinuteOfDay == null }
    val now = currentMinuteOfDay.coerceIn(0, 1439)
    if (scheduled.isEmpty() && unscheduled.isEmpty()) {
        Text(stringResource(R.string.timeline_empty), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = modifier)
    } else {
        Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            var markerShown = false
            scheduled.forEachIndexed { index, task ->
                val minute = task.startMinuteOfDay ?: 0
                if (!markerShown && minute >= now) {
                    NowMarker(now, localeTag)
                    markerShown = true
                }
                val state = statuses.firstOrNull { it.taskId == task.id && it.dateEpochDay == dayEpoch }?.state
                    ?: DailyTaskState.PLANNED
                TimelineTaskRow(task, state, localeTag, modifier = Modifier.traderEnter(index))
            }
            if (!markerShown) NowMarker(now, localeTag)
            if (unscheduled.isNotEmpty()) {
                Text(stringResource(R.string.timeline_unscheduled), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                unscheduled.forEachIndexed { index, task ->
                    val state = statuses.firstOrNull { it.taskId == task.id && it.dateEpochDay == dayEpoch }?.state
                        ?: DailyTaskState.PLANNED
                    TimelineTaskRow(
                        task,
                        state,
                        localeTag,
                        showUnscheduledTime = true,
                        modifier = Modifier.traderEnter(scheduled.size + index),
                    )
                }
            }
        }
    }
}

@Composable
private fun NowMarker(minute: Int, localeTag: String) {
    val timeLabel = formatTimelineMinute(minute, localeTag)
    val nowLabel = stringResource(R.string.timeline_now)
    val announcement = stringResource(R.string.timeline_now_description, timeLabel)
    Row(
        modifier = Modifier.fillMaxWidth().testTag("timeline_now").semantics {
            contentDescription = announcement
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
    ) {
        Text(timeLabel, modifier = Modifier.width(58.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Box(Modifier.size(18.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        }
        Text(nowLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun TimelineTaskRow(
    task: PlannerTask,
    state: DailyTaskState,
    localeTag: String,
    showUnscheduledTime: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val stateLabel = timelineStateLabel(state)
    val timeLabel = if (showUnscheduledTime) stringResource(R.string.timeline_without_time) else formatTimelineMinute(task.startMinuteOfDay ?: 0, localeTag)
    val announcement = stringResource(R.string.timeline_task_announcement, timeLabel, task.title, stateLabel)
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
            .testTag("timeline_task_\${task.id}")
            .semantics(mergeDescendants = true) {
                contentDescription = announcement
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
    ) {
        Text(
            if (showUnscheduledTime) "—" else timeLabel,
            modifier = Modifier.width(58.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box(Modifier.width(18.dp).height(62.dp), contentAlignment = Alignment.Center) {
            Spacer(Modifier.width(2.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
            Box(Modifier.size(10.dp).clip(CircleShape).background(markerColor).semantics {
                contentDescription = stateLabel
            })
        }
        Card(Modifier.weight(1f)) {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(task.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    stateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun formatTimelineMinute(value: Int, localeTag: String): String {
    val safe = value.coerceIn(0, 1439)
    return DateFormatter.formatTime(LocalTime.of(safe / 60, safe % 60), localeTag)
}

@Composable
private fun timelineStateLabel(state: DailyTaskState): String = when (state) {
    DailyTaskState.DONE -> stringResource(R.string.timeline_state_done)
    DailyTaskState.STARTED -> stringResource(R.string.timeline_state_started)
    DailyTaskState.SKIPPED -> stringResource(R.string.timeline_state_skipped)
    DailyTaskState.CANCELLED -> stringResource(R.string.timeline_state_cancelled)
    DailyTaskState.RESCHEDULED -> stringResource(R.string.timeline_state_rescheduled)
    DailyTaskState.PLANNED -> stringResource(R.string.timeline_state_planned)
}
