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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.components.TraderLoadingState
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.calendar.JalaliDate
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.ui.dashboard.DailyProgressRing
import ir.trader.journal.ui.trading.TradeRiskBanner
import ir.trader.journal.ui.dashboard.DailyTimeline
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.PropFirmRiskProfile
import ir.trader.journal.domain.model.PlannerTemplate
import ir.trader.journal.domain.model.PlannerTemplateActivity
import ir.trader.journal.domain.model.PlannerGenerationPreview
import ir.trader.journal.domain.scheduling.nextPlannerTask
import ir.trader.journal.domain.scheduling.scheduledTasksForDate
import ir.trader.journal.domain.scheduling.summarizePlannerDay
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

@Composable
fun TodayScreen(
    tasks: List<PlannerTask>,
    statuses: List<DailyTaskStatus>,
    date: LocalDate,
    localeTag: String,
    currentMinuteOfDay: Int,
    isLoading: Boolean = false,
    onOpenPlanner: () -> Unit,
    onOpenLife: () -> Unit = {},
    onOpenWellness: () -> Unit = {},
    onOpenPersonal: () -> Unit = {},
    plannerEnabled: Boolean = true,
    showLifeEntry: Boolean = true,
    lifeEntryLabel: String = "خواب و عادت‌ها",
    showWellnessEntry: Boolean = true,
    wellnessEntryLabel: String = "ورزش، آب، تغذیه و تمرکز",
    showPersonalEntry: Boolean = true,
    trades: List<TradeRecord> = emptyList(),
    riskProfiles: List<PropFirmRiskProfile> = emptyList(),
    riskTimezoneId: String = "Asia/Tehran",
    riskDataLoading: Boolean = false,
    riskNowEpochMillis: Long = System.currentTimeMillis(),
) {
    val dayTasks = scheduledTasksForDate(tasks, date)
    val summary = summarizePlannerDay(tasks, statuses, date)
    val nextTask = nextPlannerTask(tasks, statuses, date, currentMinuteOfDay)
    val dateLabel = remember(date, localeTag) { DateFormatter.longDate(date, localeTag) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        TraderSectionHeader(
            title = "امروز",
            subtitle = "نمای کلی برنامه و فعالیت‌های روزانه",
            modifier = Modifier.testTag("today_screen_header"),
        )
        Text(dateLabel, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TradeRiskBanner(
            trades = trades,
            profiles = riskProfiles,
            timezoneId = riskTimezoneId,
            nowEpochMillis = riskNowEpochMillis,
            isLoading = riskDataLoading,
        )
        if (plannerEnabled) {
            if (isLoading) {
                TraderLoadingState("در حال بارگذاری اطلاعات روز…", testTag = "today_loading")
            } else if (dayTasks.isEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TraderEmptyState(
                        title = "هنوز فعالیتی برای امروز برنامه‌ریزی نشده است.",
                        message = "برای ساختن برنامه روزانه، یک فعالیت اضافه کنید.",
                        modifier = Modifier.testTag("today_empty_state"),
                    )
                    Button(
                        onClick = onOpenPlanner,
                        modifier = Modifier.fillMaxWidth().testTag("today_open_planner"),
                    ) {
                        Text("افزودن فعالیت")
                    }
                }
            } else {
                Card {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                        horizontalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DailyProgressRing(progressPercent = summary.progressPercent)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                        ) {
                            Text("پیشرفت امروز", style = MaterialTheme.typography.titleMedium)
                            Text("${summary.completed} از ${summary.total} فعالیت انجام شده")
                            Text("شروع‌شده: ${summary.started}  •  ردشده: ${summary.skipped}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Card {
                    Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        Text("اقدام بعدی", style = MaterialTheme.typography.titleMedium)
                        if (nextTask == null) {
                            Text("برای ادامه روز فعالیت باقی نمانده است.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Text(nextTask.title, style = MaterialTheme.typography.titleLarge)
                            Text(
                                nextTask.startMinuteOfDay?.let(::formatMinute) ?: "بدون ساعت مشخص",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Text("برنامه زمانی امروز", style = MaterialTheme.typography.titleMedium)
                DailyTimeline(
                    tasks = dayTasks,
                    statuses = statuses,
                    date = date,
                    currentMinuteOfDay = currentMinuteOfDay,
                )
                Button(onClick = onOpenPlanner, modifier = Modifier.fillMaxWidth().testTag("today_open_planner")) {
                    Text("رفتن به برنامه‌ریز")
                }
            }
        } else {
            Text(
                "ماژول برنامه‌ریزی غیرفعال است؛ برای فعال‌سازی دوباره به تنظیمات بروید.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (showLifeEntry || showWellnessEntry || showPersonalEntry) {
            Text("بخش‌های زندگی", style = MaterialTheme.typography.titleMedium)
            if (showLifeEntry) {
                TodayEntryCard(
                    title = lifeEntryLabel,
                    description = "خواب، عادت‌ها و برنامه‌های شخصی",
                    testTag = "today_open_life",
                    onClick = onOpenLife,
                )
            }
            if (showWellnessEntry) {
                TodayEntryCard(
                    title = wellnessEntryLabel,
                    description = "تمرین، آب، تغذیه و تمرکز روزانه",
                    testTag = "today_open_wellness",
                    onClick = onOpenWellness,
                )
            }
            if (showPersonalEntry) {
                TodayEntryCard(
                    title = "رویدادها، درآمد و هزینه",
                    description = "مدیریت اتفاق‌ها و جریان مالی زندگی",
                    testTag = "today_open_personal",
                    onClick = onOpenPersonal,
                )
            }
        }
    }
}


@Composable
private fun TodayEntryCard(
    title: String,
    description: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp).testTag(testTag),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = TraderSpacing.lg, vertical = TraderSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text("←", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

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
    val label = DateFormatter.longDate(selectedDate, localeTag)

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        TraderSectionHeader(
            title = "برنامه‌ریز",
            subtitle = "برنامه‌ریزی فعالیت‌ها و پیگیری پیشرفت روزانه",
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
            TextButton(onClick = { onDateChange(selectedDate.minusWeeks(1)) }) { Text("هفته قبل") }
            TextButton(onClick = { onDateChange(selectedDate.plusWeeks(1)) }) { Text("هفته بعد") }
        }
        Text("فعالیت‌ها: ${summary.total}  •  انجام‌شده: ${summary.completed}", style = MaterialTheme.typography.bodyMedium)
        if (isLoading) {
            TraderLoadingState("در حال بارگذاری برنامه…", testTag = "planner_loading")
        } else if (dayTasks.isEmpty()) {
            TraderEmptyState("برای این روز فعالیتی وجود ندارد.", "اولین فعالیت را اضافه کنید تا برنامه این روز شکل بگیرد.", Modifier.testTag("planner_empty_state"))
        } else {
            dayTasks.forEach { task ->
                val status = statuses.firstOrNull { it.taskId == task.id && it.dateEpochDay == selectedDate.toEpochDay() }
                PlannerTaskCard(
                    task = task,
                    state = status?.state ?: DailyTaskState.PLANNED,
                    onEdit = { editingTask = task; showEditor = true },
                )
            }
        }
        Button(
            onClick = { editingTask = null; showEditor = true },
            modifier = Modifier.fillMaxWidth().testTag("planner_add_task"),
        ) { Text("افزودن فعالیت") }
        if (templates.isNotEmpty() && onPreviewGeneration != null && onApplyGeneration != null) {
            TextButton(
                onClick = { showTemplateGeneration = true },
                modifier = Modifier.fillMaxWidth().testTag("planner_open_templates"),
            ) { Text("ساخت برنامه از قالب") }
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


@Composable
private fun PlannerTemplateGenerationDialog(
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
    var actionError by remember { mutableStateOf<String?>(null) }
    val locale = remember(localeTag) { Locale.forLanguageTag(localeTag) }
    val dayTasks = scheduledTasksForDate(tasks, selectedDate)
    val summary = summarizePlannerDay(tasks, statuses, selectedDate)
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        Text("چک‌لیست روزانه", style = MaterialTheme.typography.headlineMedium)
        WeekDateSelector(selectedDate, locale, localeTag, onDateChange, onPickDate = null)
        Text("${summary.completed} از ${summary.total} انجام شده", style = MaterialTheme.typography.titleMedium)
        LinearProgressIndicator(progress = { summary.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
        actionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (isLoading) {
            TraderLoadingState("در حال بارگذاری چک‌لیست…", testTag = "checklist_loading")
        } else if (dayTasks.isEmpty()) {
            TraderEmptyState("چک‌لیست این روز خالی است.", "فعالیت‌های روز را از برنامه‌ریز اضافه کنید؛ هیچ موردی به‌صورت خودکار تکمیل نمی‌شود.", Modifier.testTag("checklist_empty_state"))
        } else {
            dayTasks.forEach { task ->
                val status = statuses.firstOrNull { it.taskId == task.id && it.dateEpochDay == selectedDate.toEpochDay() }
                ChecklistTaskCard(
                    task = task,
                    state = status?.state ?: DailyTaskState.PLANNED,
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
                                actionError = "ذخیره وضعیت فعالیت انجام نشد. دوباره تلاش کنید."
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
private fun WeekDateSelector(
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
                Text("انتخاب تاریخ")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlannerTaskCard(task: PlannerTask, state: DailyTaskState, onEdit: () -> Unit) {
    Card(onClick = onEdit, modifier = Modifier.fillMaxWidth().testTag("planner_task_${task.id}")) {
        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
            Text(task.title, style = MaterialTheme.typography.titleMedium)
            Text(
                "${task.startMinuteOfDay?.let(::formatMinute) ?: "بدون ساعت"}  •  اولویت ${task.priority}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(stateLabel(state), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
            TextButton(onClick = onEdit) { Text("ویرایش") }
        }
    }
}

@Composable
private fun ChecklistTaskCard(
    task: PlannerTask,
    state: DailyTaskState,
    onStateChange: (DailyTaskState) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth().testTag("checklist_task_${task.id}")) {
        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            Text(task.title, style = MaterialTheme.typography.titleMedium)
            Text(task.startMinuteOfDay?.let(::formatMinute) ?: "بدون ساعت مشخص", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                listOf(
                    DailyTaskState.PLANNED to "برنامه",
                    DailyTaskState.STARTED to "شروع",
                    DailyTaskState.DONE to "انجام",
                    DailyTaskState.SKIPPED to "رد",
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

@Composable
private fun TaskEditorDialog(
    task: PlannerTask?,
    selectedDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: suspend (PlannerTask) -> Unit,
    onDelete: suspend (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var saving by remember(task) { mutableStateOf(false) }
    var confirmDelete by remember(task) { mutableStateOf(false) }
    var operationError by remember(task) { mutableStateOf<String?>(null) }
    var title by remember(task) { mutableStateOf(task?.title.orEmpty()) }
    var description by remember(task) { mutableStateOf(task?.description.orEmpty()) }
    var category by remember(task) { mutableStateOf(task?.category ?: "general") }
    var startTime by remember(task) { mutableStateOf(task?.startMinuteOfDay?.let(::formatMinute).orEmpty()) }
    var duration by remember(task) { mutableStateOf(task?.durationMinutes?.toString().orEmpty()) }
    var priority by remember(task) { mutableStateOf(task?.priority ?: 2) }
    var repeatMask by remember(task) { mutableStateOf(task?.repeatDaysMask ?: 0) }
    var error by remember(task) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "فعالیت جدید" else "ویرایش فعالیت") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; error = null },
                    modifier = Modifier.fillMaxWidth().testTag("planner_title"),
                    label = { Text("عنوان فعالیت") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("توضیحات (اختیاری)") },
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("دسته‌بندی") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("ساعت شروع (مثلاً 09:30)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter(Char::isDigit).take(4); error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("مدت به دقیقه (اختیاری)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                Text("اولویت", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    (1..5).forEach { value ->
                        FilterChip(
                            selected = priority == value,
                            onClick = { priority = value },
                            label = { Text(value.toString()) },
                        )
                    }
                }
                Text("تکرار هفتگی (اختیاری)", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    listOf("د" to 0, "س" to 1, "چ" to 2, "پ" to 3, "ج" to 4, "ش" to 5, "ی" to 6).forEach { (label, bit) ->
                        val selected = repeatMask and (1 shl bit) != 0
                        FilterChip(
                            selected = selected,
                            onClick = { repeatMask = if (selected) repeatMask and (1 shl bit).inv() else repeatMask or (1 shl bit) },
                            label = { Text(label) },
                        )
                    }
                }
                Text("تاریخ شروع: ${selectedDate}", style = MaterialTheme.typography.bodySmall)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                operationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (saving) Text("در حال ذخیره…", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                onClick = {
                    val parsedStart = try {
                        if (startTime.isBlank()) null else {
                            val parsed = LocalTime.parse(startTime, DateTimeFormatter.ofPattern("H:mm"))
                            parsed.hour * 60 + parsed.minute
                        }
                    } catch (_: Exception) {
                        error = "ساعت را با قالب 09:30 وارد کنید."
                        return@Button
                    }
                    val parsedDuration = duration.toIntOrNull()
                    if (title.isBlank()) {
                        error = "عنوان فعالیت الزامی است."
                    } else if (duration.isNotBlank() && (parsedDuration == null || parsedDuration !in 1..1440)) {
                        error = "مدت باید بین ۱ تا ۱۴۴۰ دقیقه باشد."
                    } else if (category.isBlank()) {
                        error = "دسته‌بندی الزامی است."
                    } else {
                        val now = System.currentTimeMillis()
                        val created = task?.createdAtEpochMillis ?: now
                        val candidate = runCatching {
                            PlannerTask(
                                id = task?.id ?: UUID.randomUUID().toString(),
                                title = title.trim(),
                                description = description.trim().ifBlank { null },
                                category = category.trim(),
                                scheduledDateEpochDay = task?.scheduledDateEpochDay ?: selectedDate.toEpochDay(),
                                startMinuteOfDay = parsedStart,
                                durationMinutes = parsedDuration,
                                priority = priority,
                                repeatDaysMask = repeatMask,
                                isEnabled = true,
                                createdAtEpochMillis = created,
                                updatedAtEpochMillis = maxOf(now, created),
                            )
                        }.getOrElse {
                            error = "اطلاعات فعالیت معتبر نیست."
                            return@Button
                        }
                        scope.launch {
                            saving = true
                            operationError = null
                            try {
                                onSave(candidate)
                                onDismiss()
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                operationError = "ذخیره فعالیت انجام نشد. اطلاعات را بررسی و دوباره تلاش کنید."
                                saving = false
                            }
                        }
                    }
                },
                modifier = Modifier.testTag("planner_save_task"),
            ) { Text("ذخیره") }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                if (task != null) {
                    TextButton(
                        onClick = { confirmDelete = true },
                        enabled = !saving,
                        modifier = Modifier.testTag("planner_delete_task"),
                    ) { Text("حذف") }
                }
                TextButton(onClick = onDismiss) { Text("انصراف") }
            }
        },
    )

    if (confirmDelete && task != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("حذف فعالیت؟") },
            text = { Text("با حذف این فعالیت، وضعیت‌های روزانه ثبت‌شده آن نیز پاک می‌شوند. این کار قابل بازگشت نیست.") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            saving = true
                            try {
                                onDelete(task.id)
                                confirmDelete = false
                                onDismiss()
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                operationError = "حذف فعالیت انجام نشد. دوباره تلاش کنید."
                                saving = false
                                confirmDelete = false
                            }
                        }
                    },
                    modifier = Modifier.testTag("planner_confirm_delete"),
                ) { Text("حذف نهایی") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("انصراف") }
            },
        )
    }
}

private fun stateLabel(state: DailyTaskState): String = when (state) {
    DailyTaskState.PLANNED -> "برنامه‌ریزی‌شده"
    DailyTaskState.STARTED -> "در حال انجام"
    DailyTaskState.DONE -> "انجام‌شده"
    DailyTaskState.SKIPPED -> "ردشده"
    DailyTaskState.CANCELLED -> "لغوشده"
    DailyTaskState.RESCHEDULED -> "منتقل‌شده"
}

private fun formatMinute(minute: Int): String =
    "%02d:%02d".format(Locale.ROOT, minute / 60, minute % 60)
