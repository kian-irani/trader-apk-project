package ir.trader.journal.ui.onboarding

import android.Manifest
import android.app.AlarmManager
import android.net.Uri
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.data.settings.TradeRiskSettings
import ir.trader.journal.ui.trading.TradeRiskSettingsEditor
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.ModuleCategory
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
    var planner by rememberSaveable(initial.enabledModules) { mutableStateOf("planner" in initial.enabledModules) }
    var sleep by rememberSaveable(initial.enabledModules) { mutableStateOf("sleep" in initial.enabledModules) }
    var trading by rememberSaveable(initial.enabledModules) { mutableStateOf("trading" in initial.enabledModules) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val tradingWindowsLabel = stringResource(R.string.planner_trading_windows_label)
    val tradingWindowsHelp = stringResource(R.string.planner_trading_windows_help)
    val tradingWindowsError = stringResource(R.string.planner_trading_windows_invalid)
    val templateApplyError = stringResource(R.string.onboarding_template_apply_error)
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
        Text("به دستیار زندگی و ترید خوش آمدید", style = MaterialTheme.typography.headlineMedium)
        Text(
            "مرحله ${step + 1} از ${stepTitles.size} · ${stepTitles[step]}",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("onboarding_step_title"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
            repeat(stepTitles.size) { index ->
                Card(
                    modifier = Modifier.weight(1f).height(6.dp).testTag("onboarding_step_${index + 1}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (index <= step) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {}
            }
        }
        Text(
            "اطلاعات روی همین دستگاه ذخیره می‌شود. هر مرحله را می‌توانید رد کنید و بعداً از تنظیمات تغییر دهید.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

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
                SettingSwitch("برنامه‌ریزی روزانه", planner, switchTag = "onboarding_module_planner") { planner = it }
                SettingSwitch("خواب و عادت‌ها", sleep, switchTag = "onboarding_module_sleep") { sleep = it }
                SettingSwitch("ترید و ژورنال", trading, switchTag = "onboarding_module_trading") { trading = it }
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
                            Text("بخش‌ها: " + listOfNotNull(
                                if (planner) "برنامه‌ریزی" else null,
                                if (sleep) "خواب و عادت‌ها" else null,
                                if (trading) "ترید و ژورنال" else null,
                            ).ifEmpty { listOf("بدون انتخاب؛ بعداً قابل فعال‌سازی است") }.joinToString("، "))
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
                        Text("بخش‌ها: " + listOfNotNull(
                            if (planner) "برنامه‌ریزی" else null,
                            if (sleep) "خواب و عادت‌ها" else null,
                            if (trading) "ترید و ژورنال" else null,
                        ).ifEmpty { listOf("بدون انتخاب؛ بعداً قابل فعال‌سازی است") }.joinToString("، "))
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
                                enabledModules = buildSet {
                                    if (planner) add("planner")
                                    if (sleep) add("sleep")
                                    if (trading) add("trading")
                                },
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

internal fun settingsSearchMatches(query: String, vararg keywords: String): Boolean {
    val normalizedQuery = normalizeSettingsSearchText(query)
    return normalizedQuery.isBlank() || keywords.any {
        normalizeSettingsSearchText(it).contains(normalizedQuery)
    }
}

private fun normalizeSettingsSearchText(value: String): String =
    value.lowercase(java.util.Locale.ROOT).filter(Char::isLetterOrDigit)

private fun moduleTitle(id: String): String = when (id) {
    "planner" -> "برنامه‌ریزی روزانه"
    "sleep" -> "خواب"
    "habits" -> "عادت‌ها"
    "fitness" -> "ورزش و تحرک"
    "study" -> "مطالعه و تمرکز"
    "personal" -> "رویدادها و امور مالی"
    "trading" -> "ترید"
    "journal" -> "ژورنال معاملات"
    "reports" -> "گزارش‌ها و تحلیل"
    else -> id
}

private fun moduleDescription(id: String): String = when (id) {
    "planner" -> "برنامه روزانه، زمان‌بندی و چک‌لیست فعالیت‌ها"
    "sleep" -> "خواب و بیداری و داده‌های واردشده از Health Connect"
    "habits" -> "عادت‌های روزانه و پیگیری روند انجام آن‌ها"
    "fitness" -> "برنامه تمرین، جلسه‌ها و ثبت فعالیت ورزشی"
    "study" -> "مطالعه، یادگیری و جلسه‌های تمرکز"
    "personal" -> "رویدادها، درآمد و هزینه‌های شخصی"
    "trading" -> "تنظیمات بازار و بخش اصلی معاملات"
    "journal" -> "ثبت، بررسی و ارزیابی معاملات"
    "reports" -> "گزارش‌های زندگی، مالی و معاملاتی"
    else -> ""
}

private fun moduleCategoryTitle(category: ModuleCategory): String = when (category) {
    ModuleCategory.LIFE -> "زندگی روزمره"
    ModuleCategory.WELLNESS -> "سلامت و عادت‌ها"
    ModuleCategory.PRODUCTIVITY -> "تمرکز و یادگیری"
    ModuleCategory.TRADING -> "معاملات"
    ModuleCategory.INSIGHTS -> "گزارش و تحلیل"
}

private fun moduleSearchKeywords(id: String): Array<String> = when (id) {
    "planner" -> arrayOf("برنامه", "چک‌لیست", "روزانه", "schedule", "checklist")
    "sleep" -> arrayOf("خواب", "بیداری", "sleep", "health connect")
    "habits" -> arrayOf("عادت", "habit", "streak")
    "fitness" -> arrayOf("ورزش", "تمرین", "fitness", "workout")
    "study" -> arrayOf("مطالعه", "تمرکز", "study", "focus")
    "personal" -> arrayOf("رویداد", "درآمد", "هزینه", "مالی", "event", "expense")
    "trading" -> arrayOf("ترید", "معامله", "بازار", "trade", "market")
    "journal" -> arrayOf("ژورنال", "معاملات", "trade journal")
    "reports" -> arrayOf("گزارش", "تحلیل", "report", "analytics")
    else -> emptyArray()
}

@Composable
fun WelcomeTourScreen(
    onStart: () -> Unit,
    onSkip: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        TraderSectionHeader(
            title = stringResource(R.string.welcome_tour_title),
            subtitle = stringResource(R.string.welcome_tour_subtitle),
        )
        listOf(
            R.string.welcome_tour_planner to R.string.welcome_tour_planner_detail,
            R.string.welcome_tour_journal to R.string.welcome_tour_journal_detail,
            R.string.welcome_tour_privacy to R.string.welcome_tour_privacy_detail,
        ).forEach { (title, detail) ->
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(detail), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Button(onClick = onStart, modifier = Modifier.fillMaxWidth().testTag("welcome_tour_start")) {
            Text(stringResource(R.string.welcome_tour_start))
        }
        TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth().testTag("welcome_tour_skip")) {
            Text(stringResource(R.string.welcome_tour_skip))
        }
    }
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    initialGroup: String = "all",
    onOpenBackup: () -> Unit = {},
    onOpenWelcomeTour: () -> Unit = {},
    onResetPreferences: () -> Unit = {},
    riskSettings: TradeRiskSettings = TradeRiskSettings(),
    onSaveRiskSettings: suspend (TradeRiskSettings) -> Unit = {},
    onSave: (AppSettings) -> Unit,
) {
    var searchQuery by remember(settings) { mutableStateOf("") }
    var selectedGroup by remember(settings, initialGroup) { mutableStateOf(initialGroup) }
    var tradingWindowsText by remember(settings) { mutableStateOf(formatTradingWindowsInput(settings.tradingWindows)) }
    var displayName by remember(settings) { mutableStateOf(settings.displayName) }
    var wakeTime by remember(settings) { mutableStateOf(settings.wakeTimeLocal) }
    var sleepTime by remember(settings) { mutableStateOf(settings.sleepTimeLocal) }
    var trainingDays by remember(settings) { mutableStateOf(settings.trainingDaysMask) }
    var timezone by remember(settings) { mutableStateOf(settings.timezoneId) }
    var locale by remember(settings) { mutableStateOf(settings.localeTag) }
    var units by remember(settings) { mutableStateOf(settings.unitsSystem) }
    var theme by remember(settings) { mutableStateOf(settings.themeMode) }
    var symbol by remember(settings) { mutableStateOf(settings.primarySymbol) }
    var brokerOffset by remember(settings) { mutableStateOf(settings.brokerUtcOffsetHours.toString()) }
    var enabledModules by remember(settings) {
        mutableStateOf(AppModuleRegistry.resolveEnabled(settings.enabledModules))
    }
    var moduleChangeNotice by remember(settings) { mutableStateOf<String?>(null) }
    var notifications by remember(settings) { mutableStateOf(settings.notificationsEnabled) }
    var journalConsent by remember(settings) { mutableStateOf(settings.autoJournalEnabled) }
    var error by remember { mutableStateOf<String?>(null) }
    var showResetPreferencesDialog by rememberSaveable { mutableStateOf(false) }
    val tradingWindowsLabel = stringResource(R.string.planner_trading_windows_label)
    val tradingWindowsHelp = stringResource(R.string.planner_trading_windows_help)
    val tradingWindowsError = stringResource(R.string.planner_trading_windows_invalid)
    fun setModuleEnabled(moduleId: String, checked: Boolean) {
        val before = enabledModules
        val updated = if (checked) {
            AppModuleRegistry.enable(before, moduleId)
        } else {
            AppModuleRegistry.disable(before, moduleId)
        }
        val added = updated - before
        val removed = before - updated
        enabledModules = updated
        moduleChangeNotice = when {
            added.isNotEmpty() ->
                "برای فعال‌کردن " + moduleTitle(moduleId) +
                    "، پیش‌نیازهای زیر هم فعال شدند: " +
                    added.joinToString("، ") { moduleTitle(it) }
            removed.isNotEmpty() ->
                "با غیرفعال‌کردن " + moduleTitle(moduleId) +
                    "، مسیرهای وابسته از بخش‌های اصلی برنامه پنهان شدند: " +
                    removed.joinToString("، ") { moduleTitle(it) } +
                    ". گزینه‌ها برای فعال‌سازی دوباره باقی می‌مانند و داده‌ها حذف نمی‌شوند."
            else -> null
        }
    }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var notificationListenerEnabled by remember(context) {
        mutableStateOf(NotificationListenerAccess.isEnabled(context))
    }
    DisposableEffect(context, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationListenerEnabled = NotificationListenerAccess.isEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun groupMatches(vararg groups: String) = selectedGroup == "all" || selectedGroup in groups
    val settingsGroups = listOf(
        "all" to stringResource(R.string.settings_group_all),
        "profile" to stringResource(R.string.settings_group_profile),
        "general" to stringResource(R.string.settings_group_general),
        "appearance" to stringResource(R.string.settings_group_appearance),
        "daily" to stringResource(R.string.settings_group_daily),
        "trading" to stringResource(R.string.settings_group_trading),
        "risk" to stringResource(R.string.settings_group_risk),
        "reminders" to stringResource(R.string.settings_group_reminders),
        "mt5" to stringResource(R.string.settings_group_mt5),
        "health" to stringResource(R.string.settings_group_health),
        "modules" to stringResource(R.string.settings_group_modules),
        "backup" to stringResource(R.string.settings_group_backup),
        "privacy" to stringResource(R.string.settings_group_privacy),
    )
    val showBackup = groupMatches("backup") && settingsSearchMatches(searchQuery, "backup", "restore", "پشتیبان‌گیری", "بازیابی اطلاعات")
    val showProfile = groupMatches("profile") && settingsSearchMatches(searchQuery, "profile", "name", "پروفایل", "نام نمایشی")
    val showRoutine = groupMatches("daily") && settingsSearchMatches(searchQuery, "routine", "wake", "sleep", "training", "روتین", "خواب", "بیداری", "تمرین")
    val showTradingWindows = groupMatches("trading") && settingsSearchMatches(searchQuery, "trading window", "market session", "پنجره معاملاتی", "سشن بازار")
    val showWelcomeTour = groupMatches("general") && settingsSearchMatches(searchQuery, "welcome", "tour", "guide", "راهنما", "راهنمای شروع")
    val showTimezone = groupMatches("general") && settingsSearchMatches(searchQuery, "timezone", "time zone", "منطقه زمانی", "زمان")
    val showLocale = groupMatches("general") && settingsSearchMatches(searchQuery, "language", "locale", "زبان")
    val showUnits = groupMatches("general") && settingsSearchMatches(searchQuery, "units", "measurement", "واحد اندازه‌گیری")
    val showTheme = groupMatches("appearance") && settingsSearchMatches(searchQuery, "theme", "appearance", "پوسته", "تم")
    val showSymbol = groupMatches("trading") && settingsSearchMatches(searchQuery, "symbol", "market", "نماد بازار")
    val showBrokerOffset = groupMatches("trading") && settingsSearchMatches(searchQuery, "broker", "utc", "اختلاف ساعت", "بروکر")
    val showAllModules = groupMatches("modules") && settingsSearchMatches(searchQuery, "modules", "module", "ماژول‌ها", "بخش‌های فعال")
    val visibleModules = AppModuleRegistry.modules.filter { module ->
        searchQuery.isBlank() || showAllModules ||
            settingsSearchMatches(
                searchQuery,
                module.id,
                moduleTitle(module.id),
                *moduleSearchKeywords(module.id),
            )
    }
    val showModules = visibleModules.isNotEmpty()
    val showNotifications = groupMatches("reminders") && settingsSearchMatches(searchQuery, "notifications", "اعلان‌های برنامه", "اعلان‌ها", "نوتیفیکیشن")
    val showMt5Consent = groupMatches("mt5") && settingsSearchMatches(searchQuery, "mt5", "auto journal", "ژورنال خودکار", "رضایت اعلان", "ترید")
    val showPermissionCenter = groupMatches("privacy", "reminders", "mt5") && settingsSearchMatches(searchQuery, "permissions", "permission", "access", "مجوز", "دسترسی", "آلارم", "اعلان")
    val hasSearchResults = showBackup || showProfile || showRoutine || showTradingWindows || showTimezone || showLocale || showUnits || showTheme ||
        showSymbol || showBrokerOffset || showModules || showNotifications || showMt5Consent || showPermissionCenter || showWelcomeTour ||
        selectedGroup in setOf("risk", "health")

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        TraderSectionHeader(
            title = "تنظیمات برنامه",
            subtitle = "شخصی‌سازی تجربه، دسترسی‌ها و بخش‌های فعال برنامه",
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
        ) {
            settingsGroups.forEach { (id, label) ->
                androidx.compose.material3.FilterChip(
                    selected = selectedGroup == id,
                    onClick = { selectedGroup = id },
                    label = { Text(label) },
                    modifier = Modifier.testTag("settings_group_${id}"),
                )
            }
        }
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth().testTag("settings_search"),
            label = { Text("جست‌وجو در تنظیمات") },
            supportingText = { Text("نام گزینه را فارسی یا انگلیسی بنویسید.") },
            singleLine = true,
        )
        if (searchQuery.isNotBlank() && !hasSearchResults) {
            Card(
                modifier = Modifier.fillMaxWidth().testTag("settings_search_empty_state"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    Text("نتیجه‌ای پیدا نشد", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "واژه دیگری را امتحان کنید؛ جست‌وجو در این صفحه فقط گزینه‌ها را فیلتر می‌کند و تنظیمات را تغییر نمی‌دهد.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (selectedGroup == "risk" || selectedGroup == "health") {
            val riskGroup = selectedGroup == "risk"
            if (riskGroup) {
                TradeRiskSettingsEditor(riskSettings, onSaveRiskSettings)
            } else Card(modifier = Modifier.fillMaxWidth().testTag("settings_group_placeholder")) {
                Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    Text(
                        stringResource(if (riskGroup) R.string.settings_risk_placeholder_title else R.string.settings_health_placeholder_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        stringResource(if (riskGroup) R.string.settings_risk_placeholder_detail else R.string.settings_health_placeholder_detail),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (showProfile) {
            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(60) },
                modifier = Modifier.fillMaxWidth().testTag("settings_display_name"),
                label = { Text("نام نمایشی (اختیاری)") },
                singleLine = true,
            )
        }
        if (showTradingWindows) {
            OutlinedTextField(
                value = tradingWindowsText,
                onValueChange = { tradingWindowsText = it.take(120); error = null },
                modifier = Modifier.fillMaxWidth().testTag("settings_trading_windows"),
                label = { Text(tradingWindowsLabel) },
                supportingText = { Text(tradingWindowsHelp) },
                minLines = 2,
            )
        }
        if (showRoutine) {
            Card(modifier = Modifier.fillMaxWidth().testTag("settings_routine_card")) {
                Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    Text("روتین روزانه", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = wakeTime,
                        onValueChange = { wakeTime = it.take(5); error = null },
                        modifier = Modifier.fillMaxWidth().testTag("settings_wake_time"),
                        label = { Text("ساعت بیداری (HH:mm)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = sleepTime,
                        onValueChange = { sleepTime = it.take(5); error = null },
                        modifier = Modifier.fillMaxWidth().testTag("settings_sleep_time"),
                        label = { Text("ساعت خواب (HH:mm)") },
                        singleLine = true,
                    )
                    Text("روزهای تمرین", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        listOf("ش" to 32, "ی" to 64, "د" to 1, "س" to 2, "چ" to 4, "پ" to 8, "ج" to 16).forEach { (label, bit) ->
                            androidx.compose.material3.FilterChip(
                                selected = trainingDays and bit != 0,
                                onClick = { trainingDays = trainingDays xor bit },
                                label = { Text(label) },
                                modifier = Modifier.testTag("settings_training_day_$bit"),
                            )
                        }
                    }
                }
            }
        }
        if (showBackup) {
            OutlinedButton(onClick = onOpenBackup, modifier = Modifier.fillMaxWidth().testTag("settings_open_backup")) {
                Text("پشتیبان‌گیری و بازیابی اطلاعات")
            }
        }
        if (showWelcomeTour) {
            OutlinedButton(
                onClick = onOpenWelcomeTour,
                modifier = Modifier.fillMaxWidth().testTag("settings_open_welcome_tour"),
            ) {
                Text(stringResource(R.string.settings_welcome_tour))
            }
        }
        if (showTimezone) {
            OutlinedTextField(
                timezone,
                { timezone = it.trim(); error = null },
                modifier = Modifier.fillMaxWidth().testTag("settings_timezone"),
                label = { Text("منطقه زمانی") },
                supportingText = { Text("مثلاً Asia/Tehran") },
                singleLine = true,
            )
        }
        if (showLocale) {
            ChoiceRow("زبان", locale, listOf("fa-IR" to "فارسی", "en-US" to "English")) { locale = it }
        }
        if (showUnits) {
            ChoiceRow("واحد اندازه‌گیری", units, listOf("metric" to "متریک", "imperial" to "امپریال")) { units = it }
        }
        if (showTheme) {
            ChoiceRow("پوسته", theme, listOf("system" to "سیستم", "light" to "روشن", "dark" to "تیره", "amoled" to stringResource(R.string.theme_amoled))) { theme = it }
        }
        if (showSymbol) {
            OutlinedTextField(
                symbol,
                { symbol = it.uppercase().filter { c -> c in 'A'..'Z' || c in '0'..'9' || c in "._-" }.take(16) },
                modifier = Modifier.fillMaxWidth().testTag("settings_primary_symbol"),
                label = { Text("نماد اصلی") },
                singleLine = true,
            )
        }
        if (showBrokerOffset) {
            OutlinedTextField(
                brokerOffset,
                { brokerOffset = it.filterIndexed { index, c -> c.isDigit() || (index == 0 && c == '-') }.take(3); error = null },
                modifier = Modifier.fillMaxWidth().testTag("settings_broker_offset"),
                label = { Text("اختلاف ساعت سرور بروکر با UTC") },
                singleLine = true,
            )
        }
        if (showModules) {
            Text("بخش‌های برنامه", style = MaterialTheme.typography.titleMedium)
            ModuleCategory.values().forEach { category ->
                val categoryModules = visibleModules.filter { it.category == category }
                if (categoryModules.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("settings_module_category_" + category.name.lowercase()),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                        ) {
                            Text(moduleCategoryTitle(category), style = MaterialTheme.typography.titleSmall)
                            categoryModules.forEach { module ->
                                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                                    SettingSwitch(
                                        label = moduleTitle(module.id),
                                        checked = module.id in enabledModules,
                                        onCheckedChange = { setModuleEnabled(module.id, it) },
                                        switchTag = "settings_module_" + module.id,
                                    )
                                    Text(
                                        moduleDescription(module.id),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            moduleChangeNotice?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.testTag("settings_module_dependency_notice"),
                )
            }
            Text(
                "ماژول‌های خاموش از مسیرها و تب‌های اصلی برنامه پنهان می‌شوند؛ گزینه‌های این فهرست برای فعال‌سازی دوباره باقی می‌مانند و داده‌های ثبت‌شده حذف نمی‌شوند.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (showNotifications) {
            SettingSwitch("اعلان‌های برنامه", notifications) { notifications = it }
        }
        if (showMt5Consent) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    Text("ژورنال خودکار از اعلان‌های MT5", style = MaterialTheme.typography.titleMedium)
                    SettingSwitch(
                        "ثبت رضایت برای استفاده از اعلان‌های MT5",
                        journalConsent,
                        switchTag = "settings_mt5_consent",
                    ) { journalConsent = it }
                    Text(
                        "پس از فعال‌کردن رضایت و اعطای دسترسی Android، اعلان‌های معاملاتی MT5 به صف رویدادهای در انتظار بررسی افزوده می‌شوند. اعلان برنامه‌های دیگر پردازش نمی‌شوند و هیچ معامله‌ای بدون تأیید شما نهایی نمی‌شود.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        if (notificationListenerEnabled) "وضعیت دسترسی Android: فعال" else "وضعیت دسترسی Android: غیرفعال",
                        color = if (notificationListenerEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (!journalConsent) {
                        Text(
                            "برای فعال‌کردن دسترسی، ابتدا رضایت را روشن و تنظیمات را ذخیره کنید.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    OutlinedButton(
                        onClick = { NotificationListenerAccess.openSettings(context) },
                        enabled = journalConsent,
                        modifier = Modifier.fillMaxWidth().testTag("settings_mt5_notification_access"),
                    ) {
                        Text(if (notificationListenerEnabled) "مدیریت دسترسی اعلان‌ها در Android" else "اعطای دسترسی اعلان‌ها در Android")
                    }
                }
            }
        }
        if (showPermissionCenter) PermissionCenter()
        if (selectedGroup == "privacy" || selectedGroup == "all") {
            Card(modifier = Modifier.fillMaxWidth().testTag("settings_reset_preferences_card")) {
                Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    Text(stringResource(R.string.settings_reset_preferences_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.settings_reset_preferences_detail), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(
                        onClick = { showResetPreferencesDialog = true },
                        modifier = Modifier.testTag("settings_reset_preferences"),
                    ) { Text(stringResource(R.string.settings_reset_preferences_action)) }
                }
            }
        }
        if (showResetPreferencesDialog) {
            AlertDialog(
                onDismissRequest = { showResetPreferencesDialog = false },
                title = { Text(stringResource(R.string.settings_reset_preferences_title)) },
                text = { Text(stringResource(R.string.settings_reset_preferences_confirm)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showResetPreferencesDialog = false
                            onResetPreferences()
                        },
                        modifier = Modifier.testTag("settings_reset_confirm"),
                    ) { Text(stringResource(R.string.settings_reset_preferences_action)) }
                },
                dismissButton = {
                    TextButton(onClick = { showResetPreferencesDialog = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                },
            )
        }
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("settings_error"))
        if (searchQuery.isBlank()) {
            Text(
                "فونت فارسی: Vazirmatn • فونت لاتین: Inter • مجوز هر دو: SIL Open Font License 1.1",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Button(
            onClick = {
                val offset = brokerOffset.toIntOrNull()
                when {
                    runCatching { ZoneId.of(timezone) }.isFailure -> error = "منطقه زمانی معتبر نیست."
                    !wakeTime.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")) -> error = "ساعت بیداری باید با قالب HH:mm وارد شود."
                    !sleepTime.matches(Regex("(?:[01]\\d|2[0-3]):[0-5]\\d")) -> error = "ساعت خواب باید با قالب HH:mm وارد شود."
                    runCatching { parseTradingWindowsInput(tradingWindowsText) }.isFailure -> error = tradingWindowsError
                    !symbol.matches(Regex("[A-Z0-9._-]{1,16}")) -> error = "نماد بازار معتبر نیست."
                    offset == null || offset !in -12..14 -> error = "اختلاف ساعت بروکر باید بین ۱۲- تا ۱۴ باشد."
                    else -> onSave(
                        settings.copy(
                            displayName = displayName.trim(),
                            wakeTimeLocal = wakeTime,
                            sleepTimeLocal = sleepTime,
                            trainingDaysMask = trainingDays,
                            tradingWindows = parseTradingWindowsInput(tradingWindowsText),
                            timezoneId = timezone,
                            localeTag = locale,
                            unitsSystem = units,
                            themeMode = theme,
                            primarySymbol = symbol,
                            brokerUtcOffsetHours = offset,
                            enabledModules = enabledModules,
                            notificationsEnabled = notifications,
                            autoJournalEnabled = journalConsent,
                        ),
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("settings_save"),
        ) { Text("ذخیره تنظیمات") }
    }
}

@Composable
private fun PermissionCenter() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val alarmManager = remember(context) { context.getSystemService(AlarmManager::class.java) }
    var notificationGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var exactAlarmGranted by remember {
        mutableStateOf(Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms())
    }
    var mt5ListenerGranted by remember {
        mutableStateOf(NotificationListenerAccess.isEnabled(context))
    }
    val requestNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationGranted = it
    }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationGranted = Build.VERSION.SDK_INT < 33 ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                exactAlarmGranted = Build.VERSION.SDK_INT < 31 || alarmManager.canScheduleExactAlarms()
                mt5ListenerGranted = NotificationListenerAccess.isEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Card {
        Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            Text("مرکز دسترسی‌ها", style = MaterialTheme.typography.titleLarge)
            Text("اعلان‌های برنامه", style = MaterialTheme.typography.titleMedium)
            Text(
                if (notificationGranted) "دسترسی اعلان‌ها فعال است." else "برای یادآورها، اجازه اعلان لازم است. درخواست فقط با انتخاب شما انجام می‌شود.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!notificationGranted && Build.VERSION.SDK_INT >= 33) {
                Button(onClick = { requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                    Text("درخواست اجازه اعلان")
                }
                TextButton(onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                    )
                }) { Text("بازکردن تنظیمات اعلان برنامه") }
            }
            Spacer(Modifier.height(TraderSpacing.xs))
            Text("آلارم دقیق یادآورها", style = MaterialTheme.typography.titleMedium)
            Text(
                if (exactAlarmGranted) "اجازه زمان‌بندی دقیق فعال است." else "برای یادآورهای دقیق، این دسترسی اختیاری است و فقط با انتخاب شما درخواست می‌شود.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!exactAlarmGranted && Build.VERSION.SDK_INT >= 31) {
                Button(
                    onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                                .setData(Uri.parse("package:${context.packageName}")),
                        )
                    },
                    modifier = Modifier.testTag("permission_exact_alarm_request"),
                ) { Text("تنظیم اجازه آلارم دقیق") }
            }
            Spacer(Modifier.height(TraderSpacing.xs))
            Text("دسترسی اعلان‌های MT5", style = MaterialTheme.typography.titleMedium)
            Text(
                if (mt5ListenerGranted) "دسترسی اعلان‌های MT5 در Android فعال است." else "برای دریافت اعلان‌های MT5، رضایت را در تنظیمات برنامه فعال و ذخیره کنید؛ سپس از همان‌جا دسترسی Notification Listener را در Android اعطا کنید.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            Text("دسترسی آلارم دقیق فقط هنگام فعال‌شدن قابلیت یادآورها درخواست خواهد شد.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ChoiceRow(
    title: String,
    selected: String,
    choices: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.compact)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
            choices.forEach { (value, label) ->
                androidx.compose.material3.FilterChip(
                    selected = selected == value,
                    onClick = { onSelected(value) },
                    label = { Text(label) },
                )
            }
        }
    }
}

@Composable
private fun SettingSwitch(
    label: String,
    checked: Boolean,
    switchTag: String? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (switchTag == null) Modifier else Modifier.testTag(switchTag),
        )
    }
}
