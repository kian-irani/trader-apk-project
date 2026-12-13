package ir.trader.journal.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.platform.testTag
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.ui.components.v2.TraderChoice
import ir.trader.journal.ui.components.v2.TraderChoiceChips
import ir.trader.journal.ui.components.v2.traderEnter
import ir.trader.journal.domain.model.PlannerTemplate
import ir.trader.journal.domain.model.defaultPlannerTemplates
import ir.trader.journal.domain.model.PlannerGenerationPreview
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.PlannerRoutineConstraints
import ir.trader.journal.domain.scheduling.PlannerPlanGenerator
import java.time.LocalDate
import kotlinx.coroutines.launch
import ir.trader.journal.domain.scheduling.formatTradingWindowsInput
import ir.trader.journal.domain.scheduling.parseTradingWindowsInput
import java.time.ZoneId

@Composable
fun OnboardingScreen(
    initial: AppSettings,
    templates: List<PlannerTemplate> = defaultPlannerTemplates(),
    existingTasks: List<PlannerTask> = emptyList(),
    existingStatuses: List<DailyTaskStatus> = emptyList(),
    existingReminders: List<Reminder> = emptyList(),
    existingDataLoaded: Boolean = true,
    today: LocalDate = LocalDate.now(ZoneId.of(initial.timezoneId)),
    showWelcomeTour: Boolean = false,
    showTemplateSelection: Boolean = false,
    onApplyTemplate: suspend (PlannerGenerationPreview) -> Unit = {},
    onComplete: (AppSettings) -> Unit,
) {
    var welcomeSeen by rememberSaveable { mutableStateOf(!showWelcomeTour) }
    var step by rememberSaveable { mutableStateOf(0) }
    var selectedTemplateId by rememberSaveable(initial.selectedPlannerTemplateId) {
        mutableStateOf(initial.selectedPlannerTemplateId)
    }
    var displayName by rememberSaveable(initial.displayName) { mutableStateOf(initial.displayName) }
    var timezone by rememberSaveable(initial.timezoneId) { mutableStateOf(initial.timezoneId) }
    var locale by rememberSaveable(initial.localeTag) { mutableStateOf(initial.localeTag) }
    var units by rememberSaveable(initial.unitsSystem) { mutableStateOf(initial.unitsSystem) }
    var symbol by rememberSaveable(initial.primarySymbol) { mutableStateOf(initial.primarySymbol) }
    var tradingWindowsText by rememberSaveable { mutableStateOf(formatTradingWindowsInput(initial.tradingWindows)) }
    var wakeTime by rememberSaveable(initial.wakeTimeLocal) { mutableStateOf(initial.wakeTimeLocal) }
    var sleepTime by rememberSaveable(initial.sleepTimeLocal) { mutableStateOf(initial.sleepTimeLocal) }
    var trainingDays by rememberSaveable(initial.trainingDaysMask) { mutableStateOf(initial.trainingDaysMask) }
    var enabledModules by rememberSaveable(initial.enabledModules) {
        mutableStateOf(AppModuleRegistry.resolveEnabled(initial.enabledModules))
    }
    var moduleChangeNotice by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val tradingWindowsLabel = stringResource(R.string.planner_trading_windows_label)
    val tradingWindowsHelp = stringResource(R.string.planner_trading_windows_help)
    val tradingWindowsError = stringResource(R.string.planner_trading_windows_invalid)
    val templateApplyError = stringResource(R.string.onboarding_template_apply_error)
    val modulesHint = stringResource(R.string.v2_onboarding_modules_hint)
    val modulesEnabledNotice = stringResource(R.string.v2_onboarding_modules_enabled_notice)
    val modulesDisabledNotice = stringResource(R.string.v2_onboarding_modules_disabled_notice)
    val noModulesSelected = stringResource(R.string.v2_onboarding_modules_none)
    val moduleListSeparator = stringResource(R.string.v2_module_list_separator)
    val moduleTitles = mapOf(
        "planner" to stringResource(R.string.v2_module_title_planner),
        "sleep" to stringResource(R.string.v2_module_title_sleep),
        "habits" to stringResource(R.string.v2_module_title_habits),
        "fitness" to stringResource(R.string.v2_module_title_fitness),
        "study" to stringResource(R.string.v2_module_title_study),
        "personal" to stringResource(R.string.v2_module_title_personal),
        "trading" to stringResource(R.string.v2_module_title_trading),
        "journal" to stringResource(R.string.v2_module_title_journal),
        "reports" to stringResource(R.string.v2_module_title_reports),
    )
    fun setModuleEnabled(moduleId: String, checked: Boolean) {
        val before = enabledModules
        val updated = if (checked) AppModuleRegistry.enable(before, moduleId)
        else AppModuleRegistry.disable(before, moduleId)
        val added = updated - before
        val removed = before - updated
        enabledModules = updated
        moduleChangeNotice = when {
            added.isNotEmpty() -> modulesEnabledNotice
            removed.isNotEmpty() -> modulesDisabledNotice
            else -> null
        }
    }
    var showPermissions by rememberSaveable { mutableStateOf(false) }
    val onboardingScope = rememberCoroutineScope()

    if (!welcomeSeen) {
        WelcomeTourScreen(
            onStart = { welcomeSeen = true },
            onSkip = { welcomeSeen = true },
        )
        return
    }
    val draftWindows = runCatching { parseTradingWindowsInput(tradingWindowsText) }.getOrDefault(emptyList())
    val selectedTemplate = templates.firstOrNull { it.id == selectedTemplateId }
    val templatePreview = if (!existingDataLoaded) null else selectedTemplate?.let { template ->
        runCatching {
            PlannerPlanGenerator.preview(
                template = template,
                existingTasks = existingTasks,
                statuses = existingStatuses,
                startDate = today,
                dayCount = 7,
                today = today,
                generatedAtEpochMillis = System.currentTimeMillis(),
                routineConstraints = PlannerRoutineConstraints(
                    timezoneId = timezone,
                    wakeTimeLocal = wakeTime,
                    sleepTimeLocal = sleepTime,
                    trainingDaysMask = trainingDays,
                    tradingWindows = draftWindows,
                ),
                existingReminders = existingReminders,
            )
        }.getOrNull()
    }
    val stepTitles = if (showTemplateSelection) {
        listOf("شناسه و تنظیمات پایه", "روتین و بخش‌ها", "انتخاب قالب برنامه", "بازبینی و دسترسی‌های اختیاری")
    } else {
        listOf("شناسه و تنظیمات پایه", "روتین و بخش‌ها", "بازبینی و دسترسی‌های اختیاری")
    }
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        OnboardingProgressHeader(step = step, stepTitles = stepTitles)

        when (step) {
            0 -> {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it.take(60); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_display_name"),
                    label = { Text("نام نمایشی (اختیاری)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = timezone,
                    onValueChange = { timezone = it.trim(); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_timezone"),
                    label = { Text("منطقه زمانی") },
                    supportingText = { Text("شناسه معتبر مانند Asia/Tehran یا Europe/Berlin") },
                    singleLine = true,
                )
                ChoiceRow("زبان", locale, listOf("fa-IR" to "فارسی", "en-US" to "English")) { locale = it }
                ChoiceRow("واحد اندازه‌گیری", units, listOf("metric" to "متریک", "imperial" to "امپریال")) { units = it }
            }
            1 -> {
                Text("روتین روزانه", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = wakeTime,
                    onValueChange = { wakeTime = it.take(5); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_wake_time"),
                    label = { Text("ساعت بیداری (HH:mm)") },
                    supportingText = { Text("پیش‌فرض 07:30؛ قابل تغییر در تنظیمات") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = sleepTime,
                    onValueChange = { sleepTime = it.take(5); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_sleep_time"),
                    label = { Text("ساعت خواب (HH:mm)") },
                    supportingText = { Text("پیش‌فرض 00:00؛ قابل تغییر در تنظیمات") },
                    singleLine = true,
                )
                Text("روزهای تمرین", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    listOf("ش" to 32, "ی" to 64, "د" to 1, "س" to 2, "چ" to 4, "پ" to 8, "ج" to 16).forEach { (label, bit) ->
                        androidx.compose.material3.FilterChip(
                            selected = trainingDays and bit != 0,
                            onClick = { trainingDays = trainingDays xor bit },
                            label = { Text(label) },
                            modifier = Modifier.testTag("onboarding_training_day_$bit"),
                        )
                    }
                }
                OutlinedTextField(
                    value = symbol,
                    onValueChange = { symbol = it.uppercase().filter { c -> c in 'A'..'Z' || c in '0'..'9' || c in "._-" }.take(16); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_symbol"),
                    label = { Text("نماد اصلی بازار") },
                    supportingText = { Text("مثلاً XAUUSD؛ فقط برای نمایش و ژورنال دستی") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = tradingWindowsText,
                    onValueChange = { tradingWindowsText = it.take(120); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_trading_windows"),
                    label = { Text(tradingWindowsLabel) },
                    supportingText = { Text(tradingWindowsHelp) },
                    singleLine = false,
                )
                Text("بخش‌های فعال", style = MaterialTheme.typography.titleMedium)
                Text(
                    modulesHint,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                TraderChoiceChips(
                    choices = AppModuleRegistry.modules.map { TraderChoice(it.id, moduleTitles.getValue(it.id)) },
                    selectedIds = enabledModules,
                    onToggle = { id -> setModuleEnabled(id, id !in enabledModules) },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_module_choices").traderEnter(),
                )
                moduleChangeNotice?.let {
                    Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.testTag("onboarding_module_dependency_notice"))
                }
            }
            2 -> if (showTemplateSelection) {
                Text(stringResource(R.string.onboarding_template_selection_intro), style = MaterialTheme.typography.bodyMedium)
                templates.forEach { template ->
                    androidx.compose.material3.FilterChip(
                        selected = selectedTemplateId == template.id,
                        onClick = { selectedTemplateId = template.id; error = null },
                        label = { Text(template.name) },
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_template_${template.id}"),
                    )
                }
                selectedTemplate?.let { template ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            Text(template.name, style = MaterialTheme.typography.titleMedium)
                            Text(template.description)
                            Text(stringResource(R.string.onboarding_template_activity_count, template.activities.size))
                            template.activities.take(5).forEach { activity -> Text("• ${activity.title}") }
                            if (!existingDataLoaded) {
                                Text(stringResource(R.string.onboarding_template_preview_loading))
                            } else templatePreview?.let { preview ->
                                Text(stringResource(R.string.onboarding_template_preview_activity_count, preview.tasksToUpsert.size))
                                Text(stringResource(R.string.onboarding_template_conflict_count, preview.conflicts.size))
                                Text(stringResource(
                                    R.string.onboarding_template_reminder_impact,
                                    preview.remindersToCreateCount,
                                    preview.remindersToUpdateCount,
                                    preview.remindersToCancelCount,
                                ))
                                preview.conflicts.take(3).forEach { conflict ->
                                    Text(stringResource(
                                        R.string.onboarding_template_conflict,
                                        conflict.proposed.title,
                                        conflict.existing.title,
                                    ))
                                }
                            }
                        }
                    }
                }
            } else {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            Text("پیش‌نمایش تنظیمات", style = MaterialTheme.typography.titleMedium)
                            Text("منطقه زمانی: $timezone")
                            Text("روتین: بیداری $wakeTime · خواب $sleepTime")
                            Text("نماد ژورنال: $symbol")
                            Text(stringResource(R.string.planner_trading_windows_count, runCatching { parseTradingWindowsInput(tradingWindowsText).size }.getOrDefault(0)))
                            Text("روزهای تمرین: ${Integer.bitCount(trainingDays)} روز در هفته")
                            Text(stringResource(R.string.v2_onboarding_modules_summary, AppModuleRegistry.modules.filter { it.id in enabledModules }.map { moduleTitles.getValue(it.id) }.joinToString(moduleListSeparator).ifBlank { noModulesSelected }))
                            Text(
                                "هیچ معامله‌ای اجرا نمی‌شود و هیچ دسترسی‌ای به‌صورت خودکار درخواست نخواهد شد.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    TextButton(
                        onClick = { showPermissions = !showPermissions },
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_permissions_toggle"),
                    ) { Text(if (showPermissions) "بستن مدیریت دسترسی‌ها" else "مرکز دسترسی‌های اختیاری") }
                    if (showPermissions) {
                        PermissionCenter()
                        TextButton(
                            onClick = { showPermissions = false },
                            modifier = Modifier.fillMaxWidth().testTag("onboarding_permissions_back"),
                        ) { Text("بازگشت به پیش‌نمایش") }
                    }
                }
            else -> {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        Text("پیش‌نمایش تنظیمات", style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.onboarding_template_selected, selectedTemplate?.name ?: stringResource(R.string.onboarding_template_not_selected)))
                        templatePreview?.let { Text(stringResource(R.string.onboarding_template_review_summary, it.tasksToUpsert.size, it.conflicts.size)) }
                        Text("منطقه زمانی: $timezone")
                        Text("روتین: بیداری $wakeTime · خواب $sleepTime")
                        Text("نماد ژورنال: $symbol")
                        Text(stringResource(R.string.planner_trading_windows_count, runCatching { parseTradingWindowsInput(tradingWindowsText).size }.getOrDefault(0)))
                        Text("روزهای تمرین: ${Integer.bitCount(trainingDays)} روز در هفته")
                        Text(stringResource(R.string.v2_onboarding_modules_summary, AppModuleRegistry.modules.filter { it.id in enabledModules }.joinToString(moduleListSeparator) { stringResource(moduleTitleResource(it.id)) }.ifBlank { noModulesSelected }))
                        Text(
                            "هیچ معامله‌ای اجرا نمی‌شود و هیچ دسترسی‌ای به‌صورت خودکار درخواست نخواهد شد.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                TextButton(
                    onClick = { showPermissions = !showPermissions },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_permissions_toggle"),
                ) { Text(if (showPermissions) "بستن مدیریت دسترسی‌ها" else "مرکز دسترسی‌های اختیاری") }
                if (showPermissions) {
                    PermissionCenter()
                    TextButton(
                        onClick = { showPermissions = false },
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_permissions_back"),
                    ) { Text("بازگشت به پیش‌نمایش") }
                }
            }
        }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("onboarding_error")) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step -= 1; error = null },
                    modifier = Modifier.weight(1f).testTag("onboarding_back"),
                ) { Text("مرحله قبل") }
            }
            if (step < (if (showTemplateSelection) 3 else 2)) {
                Button(
                    onClick = {
                        when {
                            step == 0 && runCatching { ZoneId.of(timezone) }.isFailure ->
                                error = "منطقه زمانی معتبر نیست."
                            step == 1 && !wakeTime.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")) ->
                                error = "ساعت بیداری باید با قالب HH:mm وارد شود."
                            step == 1 && !sleepTime.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")) ->
                                error = "ساعت خواب باید با قالب HH:mm وارد شود."
                            step == 1 && !symbol.matches(Regex("[A-Z0-9._-]{1,16}")) ->
                                error = "نماد بازار را وارد کنید."
                            step == 1 && runCatching { parseTradingWindowsInput(tradingWindowsText) }.isFailure ->
                                error = tradingWindowsError
                            showTemplateSelection && step == 2 && selectedTemplate == null ->
                                error = "یک قالب برنامه انتخاب کنید."
                            else -> { step += 1; error = null }
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("onboarding_next"),
                ) { Text("ادامه") }
            } else {
                Button(
                    onClick = {
                        if (runCatching { ZoneId.of(timezone) }.isFailure) {
                            error = "منطقه زمانی معتبر نیست."
                        } else if (!wakeTime.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")) ||
                            !sleepTime.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d"))
                        ) {
                            error = "ساعت خواب و بیداری باید با قالب HH:mm وارد شوند."
                        } else if (!symbol.matches(Regex("[A-Z0-9._-]{1,16}"))) {
                            error = "نماد بازار را وارد کنید."
                        } else if (runCatching { parseTradingWindowsInput(tradingWindowsText) }.isFailure) {
                            error = tradingWindowsError
                        } else {
                            val completedSettings = initial.copy(
                                hasCompletedOnboarding = true,
                                displayName = displayName.trim(),
                                timezoneId = timezone,
                                localeTag = locale,
                                unitsSystem = units,
                                primarySymbol = symbol,
                                tradingWindows = parseTradingWindowsInput(tradingWindowsText),
                                selectedPlannerTemplateId = selectedTemplateId,
                                wakeTimeLocal = wakeTime,
                                sleepTimeLocal = sleepTime,
                                trainingDaysMask = trainingDays,
                                enabledModules = AppModuleRegistry.resolveEnabled(enabledModules),
                            )
                            if (showTemplateSelection && templatePreview == null) {
                                error = templateApplyError
                            } else if (showTemplateSelection) {
                                onboardingScope.launch {
                                    runCatching { onApplyTemplate(checkNotNull(templatePreview)) }
                                        .onSuccess { onComplete(completedSettings) }
                                        .onFailure { error = templateApplyError }
                                }
                            } else {
                                onComplete(completedSettings)
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("onboarding_save"),
                ) { Text("تأیید و شروع") }
            }
        }
        TextButton(
            onClick = { onComplete(initial.copy(hasCompletedOnboarding = true)) },
            modifier = Modifier.fillMaxWidth().testTag("onboarding_skip"),
        ) { Text("رد کردن و استفاده از پیش‌فرض‌ها") }
    }
}
