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
    val timezoneInvalidMessage = stringResource(R.string.v2_onboarding_error_timezone)
    val wakeTimeInvalidMessage = stringResource(R.string.v2_onboarding_error_wake_time)
    val sleepTimeInvalidMessage = stringResource(R.string.v2_onboarding_error_sleep_time)
    val timesInvalidMessage = stringResource(R.string.v2_onboarding_error_times)
    val symbolInvalidMessage = stringResource(R.string.v2_onboarding_error_symbol)
    val templateSelectionError = stringResource(R.string.v2_onboarding_error_template)
    val modulesHint = stringResource(R.string.v2_onboarding_modules_hint)
    val moduleEnabledNoticeTemplate = stringResource(R.string.v2_settings_module_enabled_notice)
    val moduleDisabledNoticeTemplate = stringResource(R.string.v2_settings_module_disabled_notice)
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
        val change = AppModuleRegistry.changeSelection(enabledModules, moduleId, checked)
        enabledModules = change.enabledModules
        moduleChangeNotice = when {
            change.enabledPrerequisiteIds.isNotEmpty() -> moduleEnabledNoticeTemplate
                .replace("%1\$s", moduleTitles[moduleId].orEmpty())
                .replace(
                    "%2\$s",
                    change.enabledPrerequisiteIds.joinToString(moduleListSeparator) {
                        moduleTitles[it].orEmpty()
                    },
                )
            change.disabledDependentIds.isNotEmpty() -> moduleDisabledNoticeTemplate
                .replace("%1\$s", moduleTitles[moduleId].orEmpty())
                .replace(
                    "%2\$s",
                    change.disabledDependentIds.joinToString(moduleListSeparator) {
                        moduleTitles[it].orEmpty()
                    },
                )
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
        listOf(
            stringResource(R.string.v2_onboarding_step_identity),
            stringResource(R.string.v2_onboarding_step_routine),
            stringResource(R.string.v2_onboarding_step_template),
            stringResource(R.string.v2_onboarding_step_review),
        )
    } else {
        listOf(
            stringResource(R.string.v2_onboarding_step_identity),
            stringResource(R.string.v2_onboarding_step_routine),
            stringResource(R.string.v2_onboarding_step_review),
        )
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
                    label = { Text(stringResource(R.string.v2_onboarding_display_name_label)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = timezone,
                    onValueChange = { timezone = it.trim(); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_timezone"),
                    label = { Text(stringResource(R.string.v2_onboarding_timezone_label)) },
                    supportingText = { Text(stringResource(R.string.v2_onboarding_timezone_help)) },
                    singleLine = true,
                )
                ChoiceRow(
                    stringResource(R.string.v2_onboarding_language_label),
                    locale,
                    listOf(
                        "fa-IR" to stringResource(R.string.v2_onboarding_language_fa),
                        "en-US" to stringResource(R.string.v2_onboarding_language_en),
                    ),
                ) { locale = it }
                ChoiceRow(
                    stringResource(R.string.v2_onboarding_units_label),
                    units,
                    listOf(
                        "metric" to stringResource(R.string.v2_onboarding_units_metric),
                        "imperial" to stringResource(R.string.v2_onboarding_units_imperial),
                    ),
                ) { units = it }
            }
            1 -> {
                Text(stringResource(R.string.v2_onboarding_routine_title), style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = wakeTime,
                    onValueChange = { wakeTime = it.take(5); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_wake_time"),
                    label = { Text(stringResource(R.string.v2_onboarding_wake_time_label)) },
                    supportingText = { Text(stringResource(R.string.v2_onboarding_wake_time_help)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = sleepTime,
                    onValueChange = { sleepTime = it.take(5); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_sleep_time"),
                    label = { Text(stringResource(R.string.v2_onboarding_sleep_time_label)) },
                    supportingText = { Text(stringResource(R.string.v2_onboarding_sleep_time_help)) },
                    singleLine = true,
                )
                Text(stringResource(R.string.v2_onboarding_training_days_title), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    listOf(
                        stringResource(R.string.v2_onboarding_day_sat) to 32,
                        stringResource(R.string.v2_onboarding_day_sun) to 64,
                        stringResource(R.string.v2_onboarding_day_mon) to 1,
                        stringResource(R.string.v2_onboarding_day_tue) to 2,
                        stringResource(R.string.v2_onboarding_day_wed) to 4,
                        stringResource(R.string.v2_onboarding_day_thu) to 8,
                        stringResource(R.string.v2_onboarding_day_fri) to 16,
                    ).forEach { (label, bit) ->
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
                    label = { Text(stringResource(R.string.v2_onboarding_symbol_label)) },
                    supportingText = { Text(stringResource(R.string.v2_onboarding_symbol_help)) },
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
                Text(stringResource(R.string.v2_onboarding_modules_title), style = MaterialTheme.typography.titleMedium)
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
                            Text(stringResource(R.string.v2_onboarding_preview_title), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.v2_onboarding_preview_timezone, timezone))
                            Text(stringResource(R.string.v2_onboarding_preview_routine, wakeTime, sleepTime))
                            Text(stringResource(R.string.v2_onboarding_preview_symbol, symbol))
                            Text(stringResource(R.string.planner_trading_windows_count, runCatching { parseTradingWindowsInput(tradingWindowsText).size }.getOrDefault(0)))
                            Text(stringResource(R.string.v2_onboarding_preview_training_days, Integer.bitCount(trainingDays)))
                            Text(stringResource(R.string.v2_onboarding_modules_summary, AppModuleRegistry.modules.filter { it.id in enabledModules }.map { moduleTitles.getValue(it.id) }.joinToString(moduleListSeparator).ifBlank { noModulesSelected }))
                            Text(
                                stringResource(R.string.v2_onboarding_trade_safety),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    TextButton(
                        onClick = { showPermissions = !showPermissions },
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_permissions_toggle"),
                    ) { Text(stringResource(if (showPermissions) R.string.v2_onboarding_permissions_close else R.string.v2_onboarding_permissions_open)) }
                    if (showPermissions) {
                        PermissionCenter()
                        TextButton(
                            onClick = { showPermissions = false },
                            modifier = Modifier.fillMaxWidth().testTag("onboarding_permissions_back"),
                        ) { Text(stringResource(R.string.v2_onboarding_permissions_back)) }
                    }
                }
            else -> {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        Text(stringResource(R.string.v2_onboarding_preview_title), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.onboarding_template_selected, selectedTemplate?.name ?: stringResource(R.string.onboarding_template_not_selected)))
                        templatePreview?.let { Text(stringResource(R.string.onboarding_template_review_summary, it.tasksToUpsert.size, it.conflicts.size)) }
                        Text(stringResource(R.string.v2_onboarding_preview_timezone, timezone))
                        Text(stringResource(R.string.v2_onboarding_preview_routine, wakeTime, sleepTime))
                        Text(stringResource(R.string.v2_onboarding_preview_symbol, symbol))
                        Text(stringResource(R.string.planner_trading_windows_count, runCatching { parseTradingWindowsInput(tradingWindowsText).size }.getOrDefault(0)))
                        Text(stringResource(R.string.v2_onboarding_preview_training_days, Integer.bitCount(trainingDays)))
                        Text(stringResource(R.string.v2_onboarding_modules_summary, AppModuleRegistry.modules.filter { it.id in enabledModules }.map { moduleTitles.getValue(it.id) }.joinToString(moduleListSeparator).ifBlank { noModulesSelected }))
                        Text(
                            stringResource(R.string.v2_onboarding_trade_safety),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                TextButton(
                    onClick = { showPermissions = !showPermissions },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_permissions_toggle"),
                ) { Text(stringResource(if (showPermissions) R.string.v2_onboarding_permissions_close else R.string.v2_onboarding_permissions_open)) }
                if (showPermissions) {
                    PermissionCenter()
                    TextButton(
                        onClick = { showPermissions = false },
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_permissions_back"),
                    ) { Text(stringResource(R.string.v2_onboarding_permissions_back)) }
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
                ) { Text(stringResource(R.string.v2_onboarding_back)) }
            }
            if (step < (if (showTemplateSelection) 3 else 2)) {
                Button(
                    onClick = {
                        when {
                            step == 0 && runCatching { ZoneId.of(timezone) }.isFailure ->
                                error = timezoneInvalidMessage
                            step == 1 && !wakeTime.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")) ->
                                error = wakeTimeInvalidMessage
                            step == 1 && !sleepTime.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")) ->
                                error = sleepTimeInvalidMessage
                            step == 1 && !symbol.matches(Regex("[A-Z0-9._-]{1,16}")) ->
                                error = symbolInvalidMessage
                            step == 1 && runCatching { parseTradingWindowsInput(tradingWindowsText) }.isFailure ->
                                error = tradingWindowsError
                            showTemplateSelection && step == 2 && selectedTemplate == null ->
                                error = templateSelectionError
                            else -> { step += 1; error = null }
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("onboarding_next"),
                ) { Text(stringResource(R.string.v2_onboarding_next)) }
            } else {
                Button(
                    onClick = {
                        if (runCatching { ZoneId.of(timezone) }.isFailure) {
                            error = timezoneInvalidMessage
                        } else if (!wakeTime.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")) ||
                            !sleepTime.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d"))
                        ) {
                            error = timesInvalidMessage
                        } else if (!symbol.matches(Regex("[A-Z0-9._-]{1,16}"))) {
                            error = symbolInvalidMessage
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
                ) { Text(stringResource(R.string.v2_onboarding_save)) }
            }
        }
        TextButton(
            onClick = { onComplete(initial.copy(hasCompletedOnboarding = true)) },
            modifier = Modifier.fillMaxWidth().testTag("onboarding_skip"),
        ) { Text(stringResource(R.string.v2_onboarding_skip)) }
    }
}
