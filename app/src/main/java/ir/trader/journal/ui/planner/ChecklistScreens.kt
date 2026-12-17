package ir.trader.journal.ui.planner

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.calendar.JalaliDate
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.presentation.formatReportNumber
import ir.trader.journal.domain.scheduling.scheduledTasksForDate
import ir.trader.journal.domain.scheduling.summarizePlannerDay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ChecklistScreen(
    tasks: List<PlannerTask>,
    statuses: List<DailyTaskStatus>,
    selectedDate: LocalDate,
    localeTag: String,
    onDateChange: (LocalDate) -> Unit,
    onStatusChange: suspend (DailyTaskStatus) -> Unit,
    isLoading: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var actionError by remember { mutableStateOf<String?>(null) }
    val locale = remember(localeTag) { Locale.forLanguageTag(localeTag) }
    val dayTasks = scheduledTasksForDate(tasks, selectedDate)
    val summary = summarizePlannerDay(tasks, statuses, selectedDate)
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        Text(stringResource(R.string.checklist_title), style = MaterialTheme.typography.headlineMedium)
        WeekDateSelector(selectedDate, locale, localeTag, onDateChange, onPickDate = null)
        Text(stringResource(R.string.checklist_progress, formatReportNumber(summary.completed, localeTag), formatReportNumber(summary.total, localeTag)), style = MaterialTheme.typography.titleMedium)
        LinearProgressIndicator(progress = { summary.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
        actionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        TraderStateHost(
            state = when {
                isLoading -> TraderScreenState.Loading(stringResource(R.string.checklist_loading), "checklist_loading")
                dayTasks.isEmpty() -> TraderScreenState.Empty(
                    stringResource(R.string.checklist_empty_title),
                    stringResource(R.string.checklist_empty_description),
                    "checklist_empty_state",
                )
                else -> TraderScreenState.Success
            },
        ) {
            dayTasks.forEach { task ->
                val status = statuses.firstOrNull { it.taskId == task.id && it.dateEpochDay == selectedDate.toEpochDay() }
                ChecklistTaskCard(
                    task = task,
                    state = status?.state ?: DailyTaskState.PLANNED,
                    localeTag = localeTag,
                    onStateChange = { state ->
                        val updated = DailyTaskStatus(
                            taskId = task.id,
                            dateEpochDay = selectedDate.toEpochDay(),
                            state = state,
                            updatedAtEpochMillis = System.currentTimeMillis(),
                        )
                        scope.launch {
                            try {
                                onStatusChange(updated)
                                actionError = null
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                actionError = context.getString(R.string.checklist_status_save_failed)
                            }
                        }
                    },
                )
            }
        }
    }
}


@Composable
internal fun JalaliDatePickerDialog(
    selectedDate: LocalDate,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
) {
    val initial = remember(selectedDate) { JalaliDate.fromGregorian(selectedDate) }
    var visibleMonth by remember(selectedDate) { mutableStateOf(initial.copy(day = 1)) }
    var selectedDay by remember(selectedDate) { mutableStateOf(initial.day) }
    val monthNames = stringArrayResource(R.array.jalali_months)
    val weekdays = stringArrayResource(R.array.jalali_weekdays)
    val dayCount = JalaliDate.daysInMonth(visibleMonth.year, visibleMonth.month)
    val firstWeekday = JalaliDate(visibleMonth.year, visibleMonth.month, 1).toGregorian().dayOfWeek.value
    val leadingCells = (firstWeekday + 1) % 7
    val cells = buildList<Int?> {
        repeat(leadingCells) { add(null) }
        for (day in 1..dayCount) add(day)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("planner_jalali_picker"),
        title = { Text(stringResource(R.string.jalali_date_picker_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = {
                            val previous = visibleMonth.plusMonths(-1)
                            visibleMonth = previous
                            selectedDay = selectedDay.coerceAtMost(JalaliDate.daysInMonth(previous.year, previous.month))
                        },
                        modifier = Modifier.testTag("planner_jalali_previous_month"),
                    ) { Text(stringResource(R.string.jalali_previous_month)) }
                    Text("${monthNames[visibleMonth.month - 1]} ${PersianDigits.toPersian(visibleMonth.year.toString())}", style = MaterialTheme.typography.titleMedium)
                    TextButton(
                        onClick = {
                            val next = visibleMonth.plusMonths(1)
                            visibleMonth = next
                            selectedDay = selectedDay.coerceAtMost(JalaliDate.daysInMonth(next.year, next.month))
                        },
                        modifier = Modifier.testTag("planner_jalali_next_month"),
                    ) { Text(stringResource(R.string.jalali_next_month)) }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    weekdays.forEach { weekday ->
                        Text(
                            text = weekday,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
                cells.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            if (day == null) {
                                Spacer(modifier = Modifier.weight(1f).heightIn(min = 42.dp))
                            } else {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 42.dp)
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selectedDay == day) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surface,
                                        )
                                        .clickable { selectedDay = day }
                                        .testTag("planner_jalali_day_${visibleMonth.year}_${visibleMonth.month}_$day"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        PersianDigits.toPersian(day.toString()),
                                        color = if (selectedDay == day) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                        repeat(7 - week.size) {
                            Spacer(modifier = Modifier.weight(1f).heightIn(min = 42.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDateSelected(JalaliDate(visibleMonth.year, visibleMonth.month, selectedDay).toGregorian())
                    onDismiss()
                },
                modifier = Modifier.testTag("planner_jalali_picker_confirm"),
            ) { Text(stringResource(R.string.jalali_pick_date)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
internal fun WeekDateSelector(
    selectedDate: LocalDate,
    locale: Locale,
    localeTag: String,
    onDateChange: (LocalDate) -> Unit,
    onPickDate: (() -> Unit)?,
) {
    val weekStartOffset = if (DateFormatter.isPersianLocale(localeTag)) {
        (selectedDate.dayOfWeek.value + 1) % 7
    } else {
        selectedDate.dayOfWeek.value - 1
    }
    val weekStart = selectedDate.minusDays(weekStartOffset.toLong())
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            (0L..6L).forEach { offset ->
                val date = weekStart.plusDays(offset)
                val weekday = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale)
                FilterChip(
                    selected = date == selectedDate,
                    onClick = { onDateChange(date) },
                    label = { Text("${weekday.take(2)} ${DateFormatter.formatDayNumber(date.dayOfMonth, localeTag)}") },
                    modifier = Modifier.testTag("planner_day_${date.dayOfWeek.value}"),
                )
            }
        }
        if (onPickDate != null) {
            TextButton(onClick = onPickDate, modifier = Modifier.testTag("planner_pick_date")) {
                Text(stringResource(R.string.jalali_pick_date))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlannerTaskCard(task: PlannerTask, state: DailyTaskState, localeTag: String, onEdit: () -> Unit) {
    Card(onClick = onEdit, modifier = Modifier.fillMaxWidth().testTag("planner_task_${task.id}")) {
        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
            Text(task.title, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.planner_task_time_priority, task.startMinuteOfDay?.let { formatMinute(it, localeTag) } ?: stringResource(R.string.planner_no_time), task.priority),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(stateLabel(state), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            TextButton(onClick = onEdit) { Text(stringResource(R.string.planner_edit)) }
        }
    }
}

@Composable
private fun ChecklistTaskCard(
    task: PlannerTask,
    state: DailyTaskState,
    localeTag: String,
    onStateChange: (DailyTaskState) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth().testTag("checklist_task_${task.id}")) {
        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            Text(task.title, style = MaterialTheme.typography.titleMedium)
            Text(task.startMinuteOfDay?.let { formatMinute(it, localeTag) } ?: stringResource(R.string.planner_no_time_scheduled), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                listOf(
                    DailyTaskState.PLANNED to stringResource(R.string.planner_state_planned),
                    DailyTaskState.STARTED to stringResource(R.string.planner_state_started),
                    DailyTaskState.DONE to stringResource(R.string.planner_state_done),
                    DailyTaskState.SKIPPED to stringResource(R.string.planner_state_skipped),
                ).forEach { (value, label) ->
                    FilterChip(
                        selected = state == value,
                        onClick = { onStateChange(value) },
                        label = { Text(label) },
                        modifier = Modifier.testTag("checklist_task-${task.id}_${value.name.lowercase()}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskSummaryRow(task: PlannerTask, state: DailyTaskState) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(task.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(stateLabel(state), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
