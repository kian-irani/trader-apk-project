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
        title = { Text("قالب و تولید برنامه") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                Text("قالب برنامه", style = MaterialTheme.typography.titleSmall)
                templates.forEach { template ->
                    FilterChip(
                        selected = selectedTemplateId == template.id,
                        onClick = {
                            selectedTemplateId = template.id
                            preview = null
                            error = null
                        },
                        label = { Text("${template.name} · نسخه ${template.version}") },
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
                        ) { Text("ویرایش قالب") }
                        if (onDeleteTemplate != null) {
                            TextButton(
                                onClick = { showDeleteTemplate = true },
                                modifier = Modifier.testTag("planner_delete_template"),
                            ) { Text("حذف قالب") }
                        }
                    }
                }
                Text("بازه تولید", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    listOf(7, 14, 28).forEach { days ->
                        FilterChip(
                            selected = dayCount == days,
                            onClick = { dayCount = days; preview = null },
                            label = { Text("$days روز") },
                        )
                    }
                }
                Text(
                    "از ${DateFormatter.formatDate(selectedDate, localeTag)}؛ امروز و روزهای گذشته تغییر نمی‌کنند.",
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
                            Text("پیش‌نمایش: ${result.templateName}", style = MaterialTheme.typography.titleSmall)
                            Text("ایجاد: ${result.createCount}  •  جایگزینی امن: ${result.replaceCount}")
                            Text("حذف فعالیت‌های تولیدی منسوخ: ${result.taskIdsToDelete.size}")
                            Text("محافظت‌شده: ${result.protectedTaskIds.size}  •  تعارض زمان: ${result.conflicts.size}")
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
                                    label = { Text(task.scheduledDateEpochDay?.let { DateFormatter.formatDate(LocalDate.ofEpochDay(it), localeTag) } ?: "فعالیت") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("planner_preview_title_${task.id}"),
                                )
                            }
                            if (result.tasksToUpsert.size > 12) {
                                Text("و ${result.tasksToUpsert.size - 12} فعالیت دیگر در پیش‌نمایش", style = MaterialTheme.typography.bodySmall)
                            }
                            result.conflicts.take(4).forEach { conflict ->
                                Text(
                                    "تداخل «${conflict.proposed.title}» با «${conflict.existing.title}»",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            if (result.conflicts.size > 4) {
                                Text("و ${result.conflicts.size - 4} تعارض دیگر", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                if (onSaveTemplate != null && dayTasks.isNotEmpty()) {
                    TextButton(
                        onClick = { showSaveTemplate = true },
                        modifier = Modifier.testTag("planner_save_day_as_template"),
                    ) { Text("ذخیره فعالیت‌های این روز به‌عنوان قالب") }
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
                                    .onFailure { error = it.message ?: "پیش‌نمایش برنامه انجام نشد." }
                                busy = false
                            }
                        },
                        modifier = Modifier.testTag("planner_preview_template"),
                    ) { Text(if (busy) "در حال بررسی…" else "پیش‌نمایش") }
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
                                    .onFailure { error = it.message ?: "اعمال برنامه انجام نشد." }
                                busy = false
                            }
                        },
                        modifier = Modifier.testTag("planner_apply_template"),
                    ) { Text(if (busy) "در حال اعمال…" else "اعمال برنامه") }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = {
                if (preview != null) preview = null else onDismiss()
            }, enabled = !busy) {
                Text(if (preview != null) "بازگشت" else "انصراف")
            }
        },
    )

    if (showEditTemplate && selectedTemplate != null && onSaveTemplate != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) showEditTemplate = false },
            title = { Text("ویرایش قالب شخصی") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                ) {
                    OutlinedTextField(
                        value = editTemplateName,
                        onValueChange = { editTemplateName = it },
                        label = { Text("نام قالب") },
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
                            label = { Text("فعالیت ${index + 1}") },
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
                                .onFailure { error = it.message ?: "ویرایش قالب انجام نشد." }
                            busy = false
                        }
                    },
                    modifier = Modifier.testTag("planner_save_template_edit"),
                ) { Text("ذخیره تغییرات") }
            },
            dismissButton = {
                TextButton(onClick = { showEditTemplate = false }, enabled = !busy) { Text("انصراف") }
            },
        )
    }
    if (showDeleteTemplate && selectedTemplate != null && onDeleteTemplate != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) showDeleteTemplate = false },
            title = { Text("حذف قالب شخصی؟") },
            text = { Text("فقط قالب «${selectedTemplate.name}» حذف می‌شود؛ فعالیت‌های ایجادشده و ژورنال تغییر نمی‌کنند.") },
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
                                .onFailure { error = it.message ?: "حذف قالب انجام نشد." }
                            busy = false
                        }
                    },
                    modifier = Modifier.testTag("planner_confirm_delete_template"),
                ) { Text("حذف") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteTemplate = false }, enabled = !busy) { Text("انصراف") }
            },
        )
    }

    if (showSaveTemplate && onSaveTemplate != null) {
        AlertDialog(
            onDismissRequest = { if (!busy) showSaveTemplate = false },
            title = { Text("ذخیره قالب جدید") },
            text = {
                OutlinedTextField(
                    value = saveTemplateName,
                    onValueChange = { saveTemplateName = it },
                    label = { Text("نام قالب") },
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
                                description = "ساخته‌شده از فعالیت‌های روز انتخاب‌شده",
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
                            error = cause.message ?: "فعالیت‌های روز برای ساخت قالب معتبر نیستند."
                            return@Button
                        }
                        busy = true
                        scope.launch {
                            runCatching { onSaveTemplate(template) }
                                .onSuccess { showSaveTemplate = false; saveTemplateName = "" }
                                .onFailure { error = it.message ?: "ذخیره قالب انجام نشد." }
                            busy = false
                        }
                    },
                ) { Text("ذخیره") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveTemplate = false }, enabled = !busy) { Text("انصراف") }
            },
        )
    }
}
