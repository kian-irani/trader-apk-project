package ir.trader.journal.ui.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.PlannerTemplate
import ir.trader.journal.domain.model.PlannerTemplateActivity
import ir.trader.journal.domain.model.PlannerGenerationPreview
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

@Composable
internal fun PlannerTemplateGenerationDialog(
    templates: List<PlannerTemplate>,
    selectedDate: LocalDate,
    localeTag: String,
    dayTasks: List<PlannerTask>,
    onDismiss: () -> Unit,
    onPreview: suspend (String, LocalDate, Int) -> PlannerGenerationPreview,
    onApply: suspend (PlannerGenerationPreview) -> Unit,
    onSaveTemplate: (suspend (PlannerTemplate) -> Unit)?,
    onDeleteTemplate: (suspend (String) -> Unit)?,
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var selectedTemplateId by remember(templates) { mutableStateOf(templates.firstOrNull()?.id.orEmpty()) }
    var dayCount by remember { mutableStateOf(7) }
    var preview by remember { mutableStateOf<PlannerGenerationPreview?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var saveTemplateName by remember { mutableStateOf("") }
    var showSaveTemplate by remember { mutableStateOf(false) }
    var showEditTemplate by remember { mutableStateOf(false) }
    var showDeleteTemplate by remember { mutableStateOf(false) }
    var editTemplateName by remember { mutableStateOf("") }
    var editTemplateActivities by remember { mutableStateOf(emptyList<PlannerTemplateActivity>()) }
    var titleEdits by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    val selectedTemplate = templates.firstOrNull { it.id == selectedTemplateId }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(stringResource(R.string.planner_template_dialog_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                Text(stringResource(R.string.planner_template_section_title), style = MaterialTheme.typography.titleSmall)
                templates.forEach { template ->
                    FilterChip(
                        selected = selectedTemplateId == template.id,
                        onClick = {
                            selectedTemplateId = template.id
                            preview = null
                            error = null
                        },
                        label = { Text(stringResource(R.string.planner_template_version_label, template.name, template.version)) },
                    )
                }
                if (selectedTemplate != null && !selectedTemplate.isBuiltIn && onSaveTemplate != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        TextButton(
                            onClick = {
                                editTemplateName = selectedTemplate.name
                                editTemplateActivities = selectedTemplate.activities
                                showEditTemplate = true
                            },
                            modifier = Modifier.testTag("planner_edit_template"),
                        ) { Text(stringResource(R.string.planner_template_edit_button)) }
                        if (onDeleteTemplate != null) {
                            TextButton(
                                onClick = { showDeleteTemplate = true },
                                modifier = Modifier.testTag("planner_delete_template"),
                            ) { Text(stringResource(R.string.planner_template_delete_button)) }
                        }
                    }
                }
                Text(stringResource(R.string.planner_template_generation_range), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    listOf(7, 14, 28).forEach { days ->
                        FilterChip(
                            selected = dayCount == days,
                            onClick = { dayCount = days; preview = null },
                            label = { Text(stringResource(R.string.planner_template_days, days)) },
                        )
                    }
                }
                Text(
                    stringResource(R.string.planner_template_date_note, DateFormatter.formatDate(selectedDate, localeTag)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                preview?.let { result ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                        ) {
                            Text(stringResource(R.string.planner_template_preview_title, result.templateName), style = MaterialTheme.typography.titleSmall)
                            Text(stringResource(R.string.planner_template_preview_counts, result.createCount, result.replaceCount))
                            Text(stringResource(R.string.planner_template_preview_delete_count, result.taskIdsToDelete.size))
                            Text(stringResource(R.string.planner_template_preview_protected_conflicts, result.protectedTaskIds.size, result.conflicts.size))
                            Text(
                                if (result.reminderImpactAvailable) {
                                    stringResource(
                                        R.string.planner_reminder_impact,
                                        result.remindersToCreateCount,
                                        result.remindersToUpdateCount,
                                        result.remindersToCancelCount,
                                    )
                                } else {
                                    stringResource(R.string.planner_reminder_impact_loading)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.testTag("planner_generation_reminder_impact"),
                            )
                            result.tasksToUpsert.take(12).forEach { task ->
                                OutlinedTextField(
                                    value = titleEdits[task.id] ?: task.title,
                                    onValueChange = { updatedTitle ->
                                        titleEdits = titleEdits + (task.id to updatedTitle)
                                    },
                                    label = { Text(task.scheduledDateEpochDay?.let { DateFormatter.formatDate(LocalDate.ofEpochDay(it), localeTag) } ?: stringResource(R.string.planner_template_activity_fallback)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("planner_preview_title_${task.id}"),
                                )
                            }
                            if (result.tasksToUpsert.size > 12) {
                                Text(stringResource(R.string.planner_template_more_activities, result.tasksToUpsert.size - 12), style = MaterialTheme.typography.bodySmall)
                            }
                            result.conflicts.take(4).forEach { conflict ->
                                Text(
                                    stringResource(R.string.planner_template_conflict, conflict.proposed.title, conflict.existing.title),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            if (result.conflicts.size > 4) {
                                Text(stringResource(R.string.planner_template_more_conflicts, result.conflicts.size - 4), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                if (onSaveTemplate != null && dayTasks.isNotEmpty()) {
                    TextButton(
                        onClick = { showSaveTemplate = true },
                        modifier = Modifier.testTag("planner_save_day_as_template"),
                    ) { Text(stringResource(R.string.planner_template_save_day)) }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                if (preview == null) {
                    Button(
                        enabled = selectedTemplate != null && !busy,
                        onClick = {
                            val id = selectedTemplateId
                            titleEdits = emptyMap()
                            busy = true
                            error = null
                            scope.launch {
                                runCatching { onPreview(id, selectedDate, dayCount) }
                                    .onSuccess { preview = it }
                                    .onFailure { error = it.message ?: context.getString(R.string.planner_template_preview_failed) }
                                busy = false
                            }
                        },
                        modifier = Modifier.testTag("planner_preview_template"),
                    ) { Text(stringResource(if (busy) R.string.planner_template_checking else R.string.planner_template_preview_button)) }
                } else {
                    Button(
                        enabled = preview?.canApply == true && !busy && titleEdits.values.all { it.isNotBlank() },
                        onClick = {
                            val ready = preview ?: return@Button
                            val editedTasks = ready.tasksToUpsert.map { task ->
                                val editedTitle = titleEdits[task.id]?.trim().orEmpty()
                                if (editedTitle.isBlank() || editedTitle == task.title) task
                                else task.copy(title = editedTitle)
                            }
                            busy = true
                            error = null
                            scope.launch {
                                runCatching { onApply(ready.copy(tasksToUpsert = editedTasks)) }
                                    .onSuccess { onDismiss() }
                                    .onFailure { error = it.message ?: context.getString(R.string.planner_template_apply_failed) }
                                busy = false
                            }
                        },
                        modifier = Modifier.testTag("planner_apply_template"),
                    ) { Text(stringResource(if (busy) R.string.planner_template_applying else R.string.planner_template_apply_button)) }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                if (preview != null) preview = null else onDismiss()
            }, enabled = !busy) {
                Text(stringResource(if (preview != null) R.string.planner_template_back else R.string.planner_template_cancel))
            }
        },
    )

    if (showEditTemplate && selectedTemplate != null && onSaveTemplate != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) showEditTemplate = false },
            title = { Text(stringResource(R.string.planner_template_edit_title)) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                ) {
                    OutlinedTextField(
                        value = editTemplateName,
                        onValueChange = { editTemplateName = it },
                        label = { Text(stringResource(R.string.planner_template_name_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("planner_edit_template_name"),
                    )
                    editTemplateActivities.forEachIndexed { index, activity ->
                        OutlinedTextField(
                            value = activity.title,
                            onValueChange = { value ->
                                editTemplateActivities = editTemplateActivities.toMutableList().also {
                                    it[index] = activity.copy(title = value)
                                }
                            },
                            label = { Text(stringResource(R.string.planner_template_activity_label, index + 1)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("planner_edit_template_activity_${activity.id}"),
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = editTemplateName.isNotBlank() && editTemplateActivities.all { it.title.isNotBlank() } && !busy,
                    onClick = {
                        val updated = selectedTemplate.copy(
                            name = editTemplateName.trim(),
                            activities = editTemplateActivities,
                            updatedAtEpochMillis = System.currentTimeMillis(),
                        )
                        busy = true
                        scope.launch {
                            runCatching { onSaveTemplate(updated) }
                                .onSuccess { showEditTemplate = false; preview = null }
                                .onFailure { error = it.message ?: context.getString(R.string.planner_template_edit_failed) }
                            busy = false
                        }
                    },
                    modifier = Modifier.testTag("planner_save_template_edit"),
                ) { Text(stringResource(R.string.planner_template_save_changes)) }
            },
            dismissButton = {
                TextButton(onClick = { showEditTemplate = false }, enabled = !busy) { Text(stringResource(R.string.planner_template_cancel)) }
            },
        )
    }
    if (showDeleteTemplate && selectedTemplate != null && onDeleteTemplate != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) showDeleteTemplate = false },
            title = { Text(stringResource(R.string.planner_template_delete_title)) },
            text = { Text(stringResource(R.string.planner_template_delete_warning, selectedTemplate.name)) },
            confirmButton = {
                Button(
                    enabled = !busy,
                    onClick = {
                        val id = selectedTemplate.id
                        busy = true
                        scope.launch {
                            runCatching { onDeleteTemplate(id) }
                                .onSuccess {
                                    showDeleteTemplate = false
                                    selectedTemplateId = templates.firstOrNull { it.id != id }?.id.orEmpty()
                                    preview = null
                                }
                                .onFailure { error = it.message ?: context.getString(R.string.planner_template_delete_failed) }
                            busy = false
                        }
                    },
                    modifier = Modifier.testTag("planner_confirm_delete_template"),
                ) { Text(stringResource(R.string.planner_template_confirm_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteTemplate = false }, enabled = !busy) { Text(stringResource(R.string.planner_template_cancel)) }
            },
        )
    }

    if (showSaveTemplate && onSaveTemplate != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) showSaveTemplate = false },
            title = { Text(stringResource(R.string.planner_template_save_new_title)) },
            text = {
                OutlinedTextField(
                    value = saveTemplateName,
                    onValueChange = { saveTemplateName = it },
                    label = { Text(stringResource(R.string.planner_template_name_label)) },
                    singleLine = true,
                    modifier = Modifier.testTag("planner_template_name"),
                )
            },
            confirmButton = {
                Button(
                    enabled = saveTemplateName.isNotBlank() && !busy,
                    onClick = {
                        val now = System.currentTimeMillis()
                        val dayMask = 1 shl (selectedDate.dayOfWeek.value - 1)
                        val template = try {
                            PlannerTemplate(
                                id = UUID.randomUUID().toString(),
                                name = saveTemplateName.trim(),
                                description = context.getString(R.string.planner_template_created_description),
                                version = 1,
                                activities = dayTasks.map { task ->
                                    PlannerTemplateActivity(
                                        id = UUID.randomUUID().toString(),
                                        title = task.title,
                                        description = task.description,
                                        category = task.category,
                                        startMinuteOfDay = task.startMinuteOfDay,
                                        durationMinutes = task.durationMinutes,
                                        priority = task.priority,
                                        daysMask = dayMask,
                                    )
                                },
                                createdAtEpochMillis = now,
                            )
                        } catch (cause: IllegalArgumentException) {
                            error = cause.message ?: context.getString(R.string.planner_template_invalid_day)
                            return@Button
                        }
                        busy = true
                        scope.launch {
                            runCatching { onSaveTemplate(template) }
                                .onSuccess { showSaveTemplate = false; saveTemplateName = "" }
                                .onFailure { error = it.message ?: context.getString(R.string.planner_template_save_failed) }
                            busy = false
                        }
                    },
                ) { Text(stringResource(R.string.planner_template_save_button)) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveTemplate = false }, enabled = !busy) { Text(stringResource(R.string.planner_template_cancel)) }
            },
        )
    }
}
