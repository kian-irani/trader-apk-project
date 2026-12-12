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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import ir.trader.journal.domain.model.OnboardingProfile
import androidx.compose.material3.AlertDialog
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
    initialProfile: OnboardingProfile = OnboardingProfile(),
    startAtProfile: Boolean = false,
    onProfileSaved: ((AppSettings, OnboardingProfile) -> Unit)? = null,
    onSaveProgress: ((OnboardingProfile) -> Unit)? = null,
    onSaveSettingsDraft: ((AppSettings) -> Unit)? = null,
) {
    var step by remember(initialProfile, startAtProfile) {
        mutableStateOf(if (startAtProfile) 1 else initialProfile.lastCompletedStep.coerceIn(0, 4))
    }
    var profile by remember(initialProfile) { mutableStateOf(initialProfile) }
    var timezone by remember(initial) { mutableStateOf(initial.timezoneId) }
    var locale by remember(initial) { mutableStateOf(initial.localeTag) }
    var units by remember(initial) { mutableStateOf(initial.unitsSystem) }
    var symbol by remember(initial) { mutableStateOf(initial.primarySymbol) }
    var brokerOffsetText by remember(initial) { mutableStateOf(initial.brokerUtcOffsetHours.toString()) }
    var planner by remember(initial) { mutableStateOf("planner" in initial.enabledModules) }
    var sleep by remember(initial) { mutableStateOf("sleep" in initial.enabledModules) }
    var trading by remember(initial) { mutableStateOf("trading" in initial.enabledModules) }
    var wakeText by remember(initialProfile) { mutableStateOf(formatClock(initialProfile.wakeMinuteOfDay)) }
    var sleepText by remember(initialProfile) { mutableStateOf(formatClock(initialProfile.sleepMinuteOfDay)) }
    var windowTimes by remember(initialProfile) {
        mutableStateOf(initialProfile.tradingWindows.associate { it.id to (formatClock(it.startMinuteOfDay) to formatClock(it.endMinuteOfDay)) })
    }
    var error by remember { mutableStateOf<String?>(null) }
    var showPermissions by remember { mutableStateOf(false) }
    val templateChoices = listOf(
        "builtin:trading-day" to ("روز معاملاتی" to "آماده‌سازی، بررسی بازار و ثبت ژورنال"),
        "builtin:no-trade" to ("روز بدون معامله" to "بازبینی، تمرین و کارهای شخصی"),
        "builtin:pre-market" to ("آمادگی پیش از بازار" to "تقویم خبر، شرایط بازار و سناریوها"),
        "builtin:post-market" to ("جمع‌بندی پس از بازار" to "ثبت ژورنال و مرور اجرای برنامه"),
        "builtin:practice" to ("تمرین و بک‌تست" to "تمرین هدفمند بدون ورود به بازار"),
        "builtin:rest" to ("روز استراحت" to "بازیابی و زمان خانواده"),
        "builtin:personal" to ("روز شخصی" to "کارهای ثابت و برنامه شخصی"),
    )
    val stepTitles = listOf("آشنایی", "پروفایل", "روتین روزانه", "پنجره‌های معاملاتی", "قالب برنامه")

    fun currentSettings(completed: Boolean = false): AppSettings {
        require(runCatching { ZoneId.of(timezone) }.isSuccess) { "منطقه زمانی معتبر نیست." }
        require(symbol.matches(Regex("[A-Z0-9._-]{1,16}"))) { "نماد بازار را وارد کنید." }
        val brokerOffset = brokerOffsetText.trim().toIntOrNull()
            ?: throw IllegalArgumentException("اختلاف ساعت سرور باید عدد صحیح باشد.")
        require(brokerOffset in -12..14) { "اختلاف ساعت سرور باید بین ‎-12 و ‎+14 باشد." }
        return initial.copy(
            hasCompletedOnboarding = completed,
            timezoneId = timezone,
            localeTag = locale,
            unitsSystem = units,
            primarySymbol = symbol,
            brokerUtcOffsetHours = brokerOffset,
            enabledModules = initial.enabledModules.toMutableSet().apply {
                if (planner) add("planner") else remove("planner")
                if (sleep) add("sleep") else remove("sleep")
                if (trading) add("trading") else remove("trading")
            },
        )
    }

    fun finish(settings: AppSettings, finishedProfile: OnboardingProfile) {
        onProfileSaved?.invoke(settings, finishedProfile)
        onComplete(settings)
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        Text("به ژورنال تریدر خوش آمدید", style = MaterialTheme.typography.headlineMedium)
        Text(
            "راه‌اندازی مرحله‌ای و قابل ادامه؛ تنظیمات و دسترسی‌ها بعداً هم قابل تغییر هستند.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            stepTitles.forEachIndexed { index, _ ->
                FilterChip(
                    selected = step == index,
                    onClick = { if (index <= profile.lastCompletedStep || index == step) step = index },
                    enabled = index <= profile.lastCompletedStep || index == step,
                    label = { Text((index + 1).toString()) },
                    modifier = Modifier.testTag("onboarding_step_$index"),
                )
            }
            Text((step + 1).toString() + " از " + stepTitles.size, style = MaterialTheme.typography.bodySmall)
        }
        Text(stepTitles[step], style = MaterialTheme.typography.titleLarge)

        when (step) {
            0 -> {
                Text("برنامه‌ریزی زندگی، خواب و عادت‌ها، تمرین و ژورنال معاملات در یک فضای محلی و آفلاین کنار هم قرار می‌گیرند.")
                listOf(
                    "برنامه روزانه و یادآورهای محلی",
                    "ژورنال دستی و مرور رفتار معاملاتی",
                    "ورود اختیاری اعلان‌های MT5 فقط برای بررسی و تأیید شما",
                    "تنظیمات فارسی/انگلیسی و پشتیبان‌گیری محلی",
                ).forEach { feature ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(feature, modifier = Modifier.padding(TraderSpacing.md))
                    }
                }
                Text("هیچ حساب کاربری یا اتصال ابری برای استفاده از هسته برنامه لازم نیست.")
            }
            1 -> {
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
                OutlinedTextField(
                    value = brokerOffsetText,
                    onValueChange = { brokerOffsetText = it.filterIndexed { index, c -> c.isDigit() || (index == 0 && (c == '+' || c == '-')) }.take(4) },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_broker_utc_offset"),
                    label = { Text("اختلاف ساعت سرور/چارت با UTC") },
                    supportingText = { Text("مثلاً +2 برای GMT+2؛ پنجره‌های معاملاتی با این ساعت ثبت می‌شوند.") },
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
            }
            2 -> {
                Text("زمان‌ها بر اساس منطقه زمانی انتخاب‌شده ذخیره می‌شوند؛ برای بیداری پس از نیمه‌شب، زمان خواب را جدا وارد کنید.")
                OutlinedTextField(
                    value = wakeText,
                    onValueChange = { wakeText = it.filter { c -> c.isDigit() || c == ':' }.take(5) },
                    label = { Text("ساعت بیداری (HH:mm)") },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_wake_time"),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = sleepText,
                    onValueChange = { sleepText = it.filter { c -> c.isDigit() || c == ':' }.take(5) },
                    label = { Text("ساعت خواب (HH:mm)") },
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_sleep_time"),
                    singleLine = true,
                )
                SettingSwitch(
                    label = "تمرین ورزشی در برنامه روزانه",
                    checked = profile.trainingEnabled,
                    switchTag = "onboarding_training_enabled",
                    onCheckedChange = { profile = profile.copy(trainingEnabled = it) },
                )
                Text("روزهای تمرین", style = MaterialTheme.typography.titleSmall)
                val weekdays = listOf(5 to "ش", 6 to "ی", 0 to "د", 1 to "س", 2 to "چ", 3 to "پ", 4 to "ج")
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    weekdays.forEach { (bit, label) ->
                        val selected = profile.trainingDaysMask and (1 shl bit) != 0
                        FilterChip(
                            selected = selected,
                            onClick = {
                                val updated = if (selected) profile.trainingDaysMask and (1 shl bit).inv()
                                else profile.trainingDaysMask or (1 shl bit)
                                profile = profile.copy(trainingDaysMask = updated)
                            },
                            label = { Text(label) },
                        )
                    }
                }
                ChoiceRow("مدت تمرین", profile.trainingDurationMinutes.toString(), listOf(
                    "20" to "۲۰ دقیقه", "30" to "۳۰ دقیقه", "40" to "۴۰ دقیقه", "60" to "۶۰ دقیقه",
                )) { profile = profile.copy(trainingDurationMinutes = it.toInt()) }
                ChoiceRow("محل تمرین", profile.trainingLocation, listOf(
                    "home" to "خانه", "gym" to "باشگاه", "outdoor" to "فضای باز",
                )) { profile = profile.copy(trainingLocation = it) }
            }
            3 -> {
                Text("پنجره‌ها با ساعت سرور/چارت معاملاتی شما ثبت می‌شوند. زمان‌ها را با قالب ۲۴ ساعته HH:mm وارد کنید.")
                profile.tradingWindows.forEach { window ->
                    val times = windowTimes[window.id] ?: (formatClock(window.startMinuteOfDay) to formatClock(window.endMinuteOfDay))
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            SettingSwitch(
                                label = window.name,
                                checked = window.enabled,
                                onCheckedChange = { enabled ->
                                    profile = profile.copy(tradingWindows = profile.tradingWindows.map {
                                        if (it.id == window.id) it.copy(enabled = enabled) else it
                                    })
                                },
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                                OutlinedTextField(
                                    value = times.first,
                                    onValueChange = { value -> windowTimes = windowTimes + (window.id to (value.filter { c -> c.isDigit() || c == ':' }.take(5) to times.second)) },
                                    label = { Text("شروع") },
                                    modifier = Modifier.weight(1f).testTag("onboarding_window_start_" + window.id),
                                    singleLine = true,
                                )
                                OutlinedTextField(
                                    value = times.second,
                                    onValueChange = { value -> windowTimes = windowTimes + (window.id to (times.first to value.filter { c -> c.isDigit() || c == ':' }.take(5))) },
                                    label = { Text("پایان") },
                                    modifier = Modifier.weight(1f).testTag("onboarding_window_end_" + window.id),
                                    singleLine = true,
                                )
                            }
                        }
                    }
                }
            }
            4 -> {
                Text("قالب فقط برنامه پیشنهادی می‌سازد؛ پیش از اعمال، فعالیت‌ها و تعارض‌ها در صفحه پیش‌نمایش بررسی می‌شوند.")
                templateChoices.forEach { (id, details) ->
                    Card(modifier = Modifier.fillMaxWidth().testTag("onboarding_template_" + id)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.md),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                                Text(details.first, style = MaterialTheme.typography.titleMedium)
                                Text(details.second, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Checkbox(
                                checked = profile.selectedPlannerTemplateId == id,
                                onCheckedChange = { profile = profile.copy(selectedPlannerTemplateId = id) },
                                modifier = Modifier.testTag("onboarding_template_checkbox_" + id),
                            )
                        }
                    }
                }
                if (profile.trainingEnabled) {
                    Text("تمرین " + profile.trainingDurationMinutes + " دقیقه‌ای و روزهای انتخاب‌شده در برنامه شخصی شما لحاظ می‌شوند.")
                }
                Text("پس از پایان، برنامه تولیدشده ابتدا در پیش‌نمایش نمایش داده می‌شود؛ هیچ فعالیتی بدون تأیید اعمال نمی‌شود.")
            }
        }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("onboarding_error")) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step -= 1; error = null },
                    modifier = Modifier.testTag("onboarding_back"),
                ) { Text("بازگشت") }
            } else {
                TextButton(onClick = {
                    val defaults = profile.copy(welcomeTourCompleted = true, lastCompletedStep = 0)
                    onSaveProgress?.invoke(defaults)
                    finish(initial.copy(hasCompletedOnboarding = true), defaults)
                }, modifier = Modifier.testTag("onboarding_skip")) { Text("رد کردن و استفاده از پیش‌فرض‌ها") }
            }
            Button(
                onClick = {
                    error = null
                    try {
                        var nextProfile = profile
                        if (step == 2) {
                            val wake = parseClock(wakeText) ?: throw IllegalArgumentException("ساعت بیداری باید در قالب HH:mm باشد.")
                            val sleepMinute = parseClock(sleepText) ?: throw IllegalArgumentException("ساعت خواب باید در قالب HH:mm باشد.")
                            nextProfile = nextProfile.copy(wakeMinuteOfDay = wake, sleepMinuteOfDay = sleepMinute)
                        }
                        if (step == 3) {
                            val windows = profile.tradingWindows.map { window ->
                                val times = windowTimes[window.id] ?: (formatClock(window.startMinuteOfDay) to formatClock(window.endMinuteOfDay))
                                val startMinute = parseClock(times.first) ?: throw IllegalArgumentException("ساعت شروع " + window.name + " معتبر نیست.")
                                val endMinute = parseClock(times.second, allowEndOfDay = true) ?: throw IllegalArgumentException("ساعت پایان " + window.name + " معتبر نیست.")
                                require(endMinute > startMinute) { "ساعت پایان " + window.name + " باید بعد از شروع باشد." }
                                window.copy(startMinuteOfDay = startMinute, endMinuteOfDay = endMinute)
                            }
                            nextProfile = nextProfile.copy(tradingWindows = windows)
                        }
                        if (step == 1) {
                            val draftSettings = currentSettings(completed = false)
                            onSaveSettingsDraft?.invoke(draftSettings)
                        }
                        if (step < 4) {
                            nextProfile = nextProfile.copy(
                                lastCompletedStep = step + 1,
                                welcomeTourCompleted = nextProfile.welcomeTourCompleted || step == 0,
                            )
                            profile = nextProfile
                            onSaveProgress?.invoke(nextProfile)
                            step += 1
                        } else {
                            val settings = currentSettings(completed = true)
                            nextProfile = nextProfile.copy(lastCompletedStep = 4, welcomeTourCompleted = true)
                            onSaveProgress?.invoke(nextProfile)
                            finish(settings, nextProfile)
                        }
                    } catch (cause: IllegalArgumentException) {
                        error = cause.message ?: "اطلاعات واردشده معتبر نیست."
                    } catch (cause: IllegalStateException) {
                        error = cause.message ?: "اطلاعات واردشده معتبر نیست."
                    }
                },
                modifier = Modifier.testTag(if (step == 4) "onboarding_save" else "onboarding_next"),
            ) { Text(if (step == 4) "ذخیره و شروع" else "ادامه") }
        }
    }
}

private fun formatClock(minutes: Int): String = "%02d:%02d".format(minutes / 60, minutes % 60)

private fun parseClock(value: String, allowEndOfDay: Boolean = false): Int? {
    val match = Regex("^(\\d{1,2}):(\\d{2})$").matchEntire(value.trim()) ?: return null
    val hour = match.groupValues[1].toIntOrNull() ?: return null
    val minute = match.groupValues[2].toIntOrNull() ?: return null
    if (minute !in 0..59 || hour !in 0..(if (allowEndOfDay) 24 else 23)) return null
    if (hour == 24 && minute != 0) return null
    return hour * 60 + minute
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
    onResetTemplates: (() -> Unit)? = null,
    onResetUserData: (() -> Unit)? = null,
    onResetProfile: (() -> Unit)? = null,
    onResetPreferences: (() -> Unit)? = null,
    onEditRoutine: (() -> Unit)? = null,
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
    var resetTarget by remember { mutableStateOf<String?>(null) }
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
    val showResets = settingsSearchMatches(searchQuery, "reset", "reset preferences", "بازنشانی", "پاک‌سازی داده")
    val showRoutineSettings = settingsSearchMatches(searchQuery, "routine", "schedule", "روتین", "برنامه روزانه", "بیداری", "خواب", "تمرین", "پنجره معاملاتی")
    val hasSearchResults = showBackup || showTimezone || showLocale || showUnits || showTheme ||
        showSymbol || showBrokerOffset || showModules || showNotifications || showMt5Consent ||
        showPermissionCenter || showResets || showRoutineSettings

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
        if (showRoutineSettings && onEditRoutine != null) {
            Card(modifier = Modifier.fillMaxWidth().testTag("settings_routine_section")) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                ) {
                    Text("پروفایل و روتین", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "زمان بیداری و خواب، روزهای تمرین و پنجره‌های معاملاتی را ویرایش کنید.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = onEditRoutine,
                        modifier = Modifier.fillMaxWidth().testTag("settings_edit_routine"),
                    ) { Text("ویرایش پروفایل و روتین") }
                }
            }
        }
        if (showResets) {
            Card(modifier = Modifier.fillMaxWidth().testTag("settings_reset_section")) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                ) {
                    Text("بازنشانی مستقل", style = MaterialTheme.typography.titleMedium)
                    Text("هر عملیات جداگانه تأیید می‌شود و روی دو دسته دیگر اثر نمی‌گذارد.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(
                        onClick = { resetTarget = "preferences" },
                        modifier = Modifier.fillMaxWidth().testTag("settings_reset_preferences"),
                    ) { Text("بازنشانی ترجیحات و تنظیمات") }
                    if (onResetTemplates != null) {
                        OutlinedButton(
                            onClick = { resetTarget = "templates" },
                            modifier = Modifier.fillMaxWidth().testTag("settings_reset_templates"),
                        ) { Text("حذف قالب‌های کاربر") }
                    }
                    if (onResetUserData != null) {
                        OutlinedButton(
                            onClick = { resetTarget = "data" },
                            modifier = Modifier.fillMaxWidth().testTag("settings_reset_user_data"),
                        ) { Text("پاک‌کردن داده‌های ثبت‌شده") }
                    }
                }
            }
        }
        if (resetTarget != null) {
            val target = resetTarget
            val title = when (target) {
                "preferences" -> "بازنشانی ترجیحات؟"
                "templates" -> "حذف قالب‌های کاربر؟"
                else -> "پاک‌کردن داده‌های ثبت‌شده؟"
            }
            val description = when (target) {
                "preferences" -> "فقط زبان، منطقه زمانی، پوسته، نماد و ترجیحات ماژول‌ها به پیش‌فرض برمی‌گردند. ژورنال، برنامه، قالب‌ها و پشتیبان‌ها دست‌نخورده می‌مانند."
                "templates" -> "فقط قالب‌های ساخته‌شده توسط کاربر حذف می‌شوند. قالب‌های داخلی و برنامه‌ها/معاملات موجود باقی می‌مانند."
                else -> "سوابق برنامه، ژورنال، عادت‌ها و داده‌های شخصی حذف می‌شوند؛ تنظیمات و قالب‌ها باقی می‌مانند. پیش از تأیید، پشتیبان بگیرید."
            }
            AlertDialog(
                onDismissRequest = { resetTarget = null },
                title = { Text(title) },
                text = { Text(description) },
                confirmButton = {
                    Button(onClick = {
                        when (target) {
                            "preferences" -> {
                                if (onResetPreferences != null) {
                                    onResetPreferences()
                                } else {
                                    onSave(AppSettings(hasCompletedOnboarding = true))
                                    onResetProfile?.invoke()
                                }
                            }
                            "templates" -> onResetTemplates?.invoke()
                            "data" -> onResetUserData?.invoke()
                        }
                        resetTarget = null
                    }, modifier = Modifier.testTag("settings_reset_confirm")) { Text("تأیید بازنشانی") }
                },
                dismissButton = {
                    TextButton(onClick = { resetTarget = null }) { Text("انصراف") }
                },
            )
        }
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
            OutlinedButton(
                onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            .setData(Uri.parse("package:${context.packageName}")),
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("permission_app_details"),
            ) { Text("مدیریت مجوزها و لغو دسترسی در تنظیمات Android") }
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
