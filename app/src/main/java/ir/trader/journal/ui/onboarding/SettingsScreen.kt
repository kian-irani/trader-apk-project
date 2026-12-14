package ir.trader.journal.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.platform.testTag
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.data.settings.TradeRiskSettings
import ir.trader.journal.ui.trading.TradeRiskSettingsEditor
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.scheduling.formatTradingWindowsInput
import ir.trader.journal.domain.scheduling.parseTradingWindowsInput
import java.time.ZoneId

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
    var reduceMotion by remember(settings) { mutableStateOf(settings.reduceMotion) }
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
    val localizedModuleTitles = mapOf(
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
    val moduleListSeparator = stringResource(R.string.v2_module_list_separator)
    val moduleEnabledNoticeTemplate = stringResource(R.string.v2_settings_module_enabled_notice)
    val moduleDisabledNoticeTemplate = stringResource(R.string.v2_settings_module_disabled_notice)
    val context = LocalContext.current
    fun setModuleEnabled(moduleId: String, checked: Boolean) {
        val change = AppModuleRegistry.changeSelection(enabledModules, moduleId, checked)
        enabledModules = change.enabledModules
        moduleChangeNotice = when {
            change.enabledPrerequisiteIds.isNotEmpty() -> moduleEnabledNoticeTemplate
                .replace("%1\$s", localizedModuleTitles[moduleId].orEmpty())
                .replace(
                    "%2\$s",
                    change.enabledPrerequisiteIds.joinToString(moduleListSeparator) {
                        localizedModuleTitles[it].orEmpty()
                    },
                )
            change.disabledDependentIds.isNotEmpty() -> moduleDisabledNoticeTemplate
                .replace("%1\$s", localizedModuleTitles[moduleId].orEmpty())
                .replace(
                    "%2\$s",
                    change.disabledDependentIds.joinToString(moduleListSeparator) {
                        localizedModuleTitles[it].orEmpty()
                    },
                )
            else -> null
        }
    }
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
    val showBackup = groupMatches("backup") && settingsSearchMatches(searchQuery, "backup", "restore", "پشتیبان‌گیری", "بازیابی اطلاعات")
    val showProfile = groupMatches("profile") && settingsSearchMatches(searchQuery, "profile", "name", "پروفایل", "نام نمایشی")
    val showRoutine = groupMatches("daily") && settingsSearchMatches(searchQuery, "routine", "wake", "sleep", "training", "روتین", "خواب", "بیداری", "تمرین")
    val showTradingWindows = groupMatches("trading") && settingsSearchMatches(searchQuery, "trading window", "market session", "پنجره معاملاتی", "سشن بازار")
    val showWelcomeTour = groupMatches("general") && settingsSearchMatches(searchQuery, "welcome", "tour", "guide", "راهنما", "راهنمای شروع")
    val showTimezone = groupMatches("general") && settingsSearchMatches(searchQuery, "timezone", "time zone", "منطقه زمانی", "زمان")
    val showLocale = groupMatches("general") && settingsSearchMatches(searchQuery, "language", "locale", "زبان")
    val showUnits = groupMatches("general") && settingsSearchMatches(searchQuery, "units", "measurement", "واحد اندازه‌گیری")
    val showTheme = groupMatches("appearance") && settingsSearchMatches(searchQuery, "theme", "appearance", "پوسته", "تم")
    val showReducedMotion = groupMatches("appearance") && settingsSearchMatches(searchQuery, "reduced motion", "animations", "کاهش حرکت", "حرکت کمتر", "انیمیشن")
    val showSymbol = groupMatches("trading") && settingsSearchMatches(searchQuery, "symbol", "market", "نماد بازار")
    val showBrokerOffset = groupMatches("trading") && settingsSearchMatches(searchQuery, "broker", "utc", "اختلاف ساعت", "بروکر")
    val showAllModules = groupMatches("modules") && settingsSearchMatches(searchQuery, "modules", "module", "ماژول‌ها", "بخش‌های فعال")
    val visibleModules = AppModuleRegistry.modules.filter { module ->
        searchQuery.isBlank() || showAllModules ||
            settingsSearchMatches(
                searchQuery,
                module.id,
                localizedModuleTitles[module.id].orEmpty(),
                *moduleSearchKeywords(module.id),
            )
    }
    val showModules = visibleModules.isNotEmpty()
    val showNotifications = groupMatches("reminders") && settingsSearchMatches(searchQuery, "notifications", "اعلان‌های برنامه", "اعلان‌ها", "نوتیفیکیشن")
    val showMt5Consent = groupMatches("mt5") && settingsSearchMatches(searchQuery, "mt5", "auto journal", "ژورنال خودکار", "رضایت اعلان", "ترید")
    val showPermissionCenter = groupMatches("privacy", "reminders", "mt5") && settingsSearchMatches(searchQuery, "permissions", "permission", "access", "مجوز", "دسترسی", "آلارم", "اعلان")
    val hasSearchResults = showBackup || showProfile || showRoutine || showTradingWindows || showTimezone || showLocale || showUnits || showTheme || showReducedMotion ||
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
        SettingsSearchControls(
            selectedGroup = selectedGroup,
            onGroupSelected = { selectedGroup = it },
            searchQuery = searchQuery,
            onSearchQueryChanged = { searchQuery = it },
            hasSearchResults = hasSearchResults,
        )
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
        if (showReducedMotion) {
            SettingSwitch(
                label = stringResource(R.string.settings_reduce_motion_title),
                checked = reduceMotion,
                switchTag = "settings_reduce_motion",
            ) { reduceMotion = it }
            Text(
                text = stringResource(R.string.settings_reduce_motion_help),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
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
            SettingsModulesSection(
                modules = visibleModules,
                enabledModules = enabledModules,
                dependencyNotice = moduleChangeNotice,
                onModuleEnabled = { id, checked -> setModuleEnabled(id, checked) },
            )
        }
        if (showNotifications) {
            SettingSwitch("اعلان‌های برنامه", notifications) { notifications = it }
        }
        if (showMt5Consent) {
            SettingsMt5ConsentSection(
                journalConsent = journalConsent,
                onConsentChange = { journalConsent = it },
                notificationListenerEnabled = notificationListenerEnabled,
                context = context,
            )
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
                            reduceMotion = reduceMotion,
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
