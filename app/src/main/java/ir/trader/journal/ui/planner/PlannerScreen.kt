package ir.trader.journal.ui.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.platform.testTag
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.util.rememberDateFormatterResources
import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.presentation.formatReportNumber
import ir.trader.journal.domain.model.PlannerTemplate
import ir.trader.journal.domain.model.PlannerGenerationPreview
import ir.trader.journal.domain.scheduling.scheduledTasksForDate
import ir.trader.journal.domain.scheduling.summarizePlannerDay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    tasks: List<PlannerTask>,
    statuses: List<DailyTaskStatus>,
    selectedDate: LocalDate,
    localeTag: String,
    onDateChange: (LocalDate) -> Unit,
    onSaveTask: suspend (PlannerTask) -> Unit,
    onDeleteTask: suspend (String) -> Unit,
    templates: List<PlannerTemplate> = emptyList(),
    onPreviewGeneration: (suspend (String, LocalDate, Int) -> PlannerGenerationPreview)? = null,
    onApplyGeneration: (suspend (PlannerGenerationPreview) -> Unit)? = null,
    onSaveTemplate: (suspend (PlannerTemplate) -> Unit)? = null,
    onDeleteTemplate: (suspend (String) -> Unit)? = null,
    isLoading: Boolean = false,
) {
    var editingTask by remember { mutableStateOf<PlannerTask?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTemplateGeneration by remember { mutableStateOf(false) }
    val locale = remember(localeTag) { Locale.forLanguageTag(localeTag) }
    val dayTasks = scheduledTasksForDate(tasks, selectedDate)
    val summary = summarizePlannerDay(tasks, statuses, selectedDate)
    val dateFormatterResources = rememberDateFormatterResources()
    val label = DateFormatter.longDate(selectedDate, localeTag, dateFormatterResources)

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        TraderSectionHeader(
            title = stringResource(R.string.planner_title),
            subtitle = stringResource(R.string.planner_subtitle),
            modifier = Modifier.testTag("planner_screen_header"),
        )
        Text(label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        WeekDateSelector(
            selectedDate = selectedDate,
            locale = locale,
            localeTag = localeTag,
            onDateChange = onDateChange,
            onPickDate = { showDatePicker = true },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            TextButton(onClick = { onDateChange(selectedDate.minusWeeks(1)) }) { Text(stringResource(R.string.planner_previous_week)) }
            TextButton(onClick = { onDateChange(selectedDate.plusWeeks(1)) }) { Text(stringResource(R.string.planner_next_week)) }
        }
        Text(stringResource(R.string.planner_summary, formatReportNumber(summary.total, localeTag), formatReportNumber(summary.completed, localeTag)), style = MaterialTheme.typography.bodyMedium)
        TraderStateHost(
            state = when {
                isLoading -> TraderScreenState.Loading(stringResource(R.string.planner_loading), "planner_loading")
                dayTasks.isEmpty() -> TraderScreenState.Empty(
                    stringResource(R.string.planner_empty_title),
                    stringResource(R.string.planner_empty_description),
                    "planner_empty_state",
                )
                else -> TraderScreenState.Success
            },
        ) {
            dayTasks.forEach { task ->
                val status = statuses.firstOrNull { it.taskId == task.id && it.dateEpochDay == selectedDate.toEpochDay() }
                PlannerTaskCard(
                    task = task,
                    state = status?.state ?: DailyTaskState.PLANNED,
                    localeTag = localeTag,
                    onEdit = { editingTask = task; showEditor = true },
                )
            }
        }
        Button(
            onClick = { editingTask = null; showEditor = true },
            modifier = Modifier.fillMaxWidth().testTag("planner_add_task"),
        ) { Text(stringResource(R.string.planner_add_task)) }
        if (templates.isNotEmpty() && onPreviewGeneration != null && onApplyGeneration != null) {
            TextButton(
                onClick = { showTemplateGeneration = true },
                modifier = Modifier.fillMaxWidth().testTag("planner_open_templates"),
            ) { Text(stringResource(R.string.planner_create_from_template)) }
        }
    }

    if (showTemplateGeneration && onPreviewGeneration != null && onApplyGeneration != null) {
        PlannerTemplateGenerationDialog(
            templates = templates,
            selectedDate = selectedDate,
            localeTag = localeTag,
            dayTasks = dayTasks,
            onDismiss = { showTemplateGeneration = false },
            onPreview = onPreviewGeneration,
            onApply = onApplyGeneration,
            onSaveTemplate = onSaveTemplate,
            onDeleteTemplate = onDeleteTemplate,
        )
    }

    if (showEditor) {
        TaskEditorDialog(
            task = editingTask,
            selectedDate = selectedDate,
            localeTag = localeTag,
            onDismiss = { showEditor = false },
            onSave = { task -> onSaveTask(task); showEditor = false },
            onDelete = { id -> onDeleteTask(id); showEditor = false },
        )
    }

    if (showDatePicker) {
        if (DateFormatter.isPersianLocale(localeTag)) {
            JalaliDatePickerDialog(
                selectedDate = selectedDate,
                onDismiss = { showDatePicker = false },
                onDateSelected = onDateChange,
            )
        } else {
            val pickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate.toEpochDay() * 86_400_000L)
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onDateChange(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                        showDatePicker = false
                    }) { Text(stringResource(R.string.jalali_pick_date)) }
                },
                dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.cancel)) } },
            ) { DatePicker(state = pickerState) }
        }
    }
}
