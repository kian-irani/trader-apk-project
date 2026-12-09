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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.ModuleCategory
import java.time.ZoneId

@Composable
fun OnboardingScreen(
    initial: AppSettings,
    onComplete: (AppSettings) -> Unit,
) {
    var timezone by remember(initial) { mutableStateOf(initial.timezoneId) }
    var locale by remember(initial) { mutableStateOf(initial.localeTag) }
    var units by remember(initial) { mutableStateOf(initial.unitsSystem) }
    var symbol by remember(initial) { mutableStateOf(initial.primarySymbol) }
    var planner by remember(initial) { mutableStateOf("planner" in initial.enabledModules) }
    var sleep by remember(initial) { mutableStateOf("sleep" in initial.enabledModules) }
    var trading by remember(initial) { mutableStateOf("trading" in initial.enabledModules) }
    var error by remember { mutableStateOf<String?>(null) }
    var showPermissions by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        Text("به ژورنال تریدر خوش آمدید", style = MaterialTheme.typography.headlineMedium)
        Text(
            "برای شروع، تنظیمات پایه را انتخاب کنید. همه این موارد بعداً از صفحه تنظیمات قابل تغییر هستند.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = timezone,
            onValueChange = { timezone = it.trim(); error = null },
            modifier = Modifier.fillMaxWidth().testTag("onboarding_timezone"),
            label = { Text("منطقه زمانی") },
            supportingText = { Text("شناسه معتبر مانند Asia/Tehran یا Europe/Berlin") },
            singleLine = true,
        )
        OutlinedTextField(
            value = symbol,
            onValueChange = { symbol = it.uppercase().filter { c -> c in 'A'..'Z' || c in '0'..'9' || c in "._-" }.take(16) },
            modifier = Modifier.fillMaxWidth().testTag("onboarding_symbol"),
            label = { Text("نماد اصلی بازار") },
            supportingText = { Text("مثلاً XAUUSD") },
            singleLine = true,
        )
        ChoiceRow("زبان", locale, listOf("fa-IR" to "فارسی", "en-US" to "English")) { locale = it }
        ChoiceRow("واحد اندازه‌گیری", units, listOf("metric" to "متریک", "imperial" to "امپریال")) { units = it }
        Text("بخش‌های فعال", style = MaterialTheme.typography.titleMedium)
        SettingSwitch("برنامه‌ریزی روزانه", planner, switchTag = "onboarding_module_planner") { planner = it }
        SettingSwitch("خواب و عادت‌ها", sleep, switchTag = "onboarding_module_sleep") { sleep = it }
        SettingSwitch("ترید و ژورنال", trading, switchTag = "onboarding_module_trading") { trading = it }
        TextButton(
            onClick = { showPermissions = !showPermissions },
            modifier = Modifier.fillMaxWidth().testTag("onboarding_permissions_toggle"),
        ) { Text(if (showPermissions) "بستن مدیریت دسترسی‌ها" else "مدیریت دسترسی‌های اختیاری") }
        if (showPermissions) {
            PermissionCenter()
            TextButton(
                onClick = { showPermissions = false },
                modifier = Modifier.fillMaxWidth().testTag("onboarding_permissions_back"),
            ) { Text("بازگشت به تنظیمات اولیه") }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = {
                val validZone = runCatching { ZoneId.of(timezone) }.isSuccess
                if (!validZone) {
                    error = "منطقه زمانی معتبر نیست."
                } else if (!symbol.matches(Regex("[A-Z0-9._-]{1,16}"))) {
                    error = "نماد بازار را وارد کنید."
                } else {
                    onComplete(
                        initial.copy(
                            hasCompletedOnboarding = true,
                            timezoneId = timezone,
                            localeTag = locale,
                            unitsSystem = units,
                            primarySymbol = symbol,
                            enabledModules = buildSet {
                                if (planner) add("planner")
                                if (sleep) add("sleep")
                                if (trading) add("trading")
                            },
                        ),
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().testTag("onboarding_save"),
        ) { Text("ذخیره و شروع") }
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
fun SettingsScreen(
    settings: AppSettings,
    onOpenBackup: () -> Unit = {},
    onSave: (AppSettings) -> Unit,
) {
    var searchQuery by remember(settings) { mutableStateOf("") }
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

    val showBackup = settingsSearchMatches(searchQuery, "backup", "restore", "پشتیبان‌گیری", "بازیابی اطلاعات")
    val showTimezone = settingsSearchMatches(searchQuery, "timezone", "time zone", "منطقه زمانی", "زمان")
    val showLocale = settingsSearchMatches(searchQuery, "language", "locale", "زبان")
    val showUnits = settingsSearchMatches(searchQuery, "units", "measurement", "واحد اندازه‌گیری")
    val showTheme = settingsSearchMatches(searchQuery, "theme", "appearance", "پوسته", "تم")
    val showSymbol = settingsSearchMatches(searchQuery, "symbol", "market", "نماد بازار")
    val showBrokerOffset = settingsSearchMatches(searchQuery, "broker", "utc", "اختلاف ساعت", "بروکر")
    val showAllModules = settingsSearchMatches(searchQuery, "modules", "module", "ماژول‌ها", "بخش‌های فعال")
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
    val showNotifications = settingsSearchMatches(searchQuery, "notifications", "اعلان‌های برنامه", "اعلان‌ها", "نوتیفیکیشن")
    val showMt5Consent = settingsSearchMatches(searchQuery, "mt5", "auto journal", "ژورنال خودکار", "رضایت اعلان", "ترید")
    val showPermissionCenter = settingsSearchMatches(searchQuery, "permissions", "permission", "access", "مجوز", "دسترسی", "آلارم", "اعلان")
    val hasSearchResults = showBackup || showTimezone || showLocale || showUnits || showTheme ||
        showSymbol || showBrokerOffset || showModules || showNotifications || showMt5Consent || showPermissionCenter

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        TraderSectionHeader(
            title = "تنظیمات برنامه",
            subtitle = "شخصی‌سازی تجربه، دسترسی‌ها و بخش‌های فعال برنامه",
        )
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
        if (showBackup) {
            OutlinedButton(onClick = onOpenBackup, modifier = Modifier.fillMaxWidth().testTag("settings_open_backup")) {
                Text("پشتیبان‌گیری و بازیابی اطلاعات")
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
        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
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
                    !symbol.matches(Regex("[A-Z0-9._-]{1,16}")) -> error = "نماد بازار معتبر نیست."
                    offset == null || offset !in -12..14 -> error = "اختلاف ساعت بروکر باید بین ۱۲- تا ۱۴ باشد."
                    else -> onSave(
                        settings.copy(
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
