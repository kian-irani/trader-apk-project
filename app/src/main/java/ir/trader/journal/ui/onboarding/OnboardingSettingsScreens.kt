package ir.trader.journal.ui.onboarding

import android.Manifest
import android.content.ComponentName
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import ir.trader.journal.MtListener
import ir.trader.journal.domain.model.AppSettings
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

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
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
        SettingSwitch("برنامه‌ریزی روزانه", planner) { planner = it }
        SettingSwitch("خواب و عادت‌ها", sleep) { sleep = it }
        SettingSwitch("ترید و ژورنال", trading) { trading = it }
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
    }
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSave: (AppSettings) -> Unit,
) {
    var timezone by remember(settings) { mutableStateOf(settings.timezoneId) }
    var locale by remember(settings) { mutableStateOf(settings.localeTag) }
    var units by remember(settings) { mutableStateOf(settings.unitsSystem) }
    var theme by remember(settings) { mutableStateOf(settings.themeMode) }
    var symbol by remember(settings) { mutableStateOf(settings.primarySymbol) }
    var brokerOffset by remember(settings) { mutableStateOf(settings.brokerUtcOffsetHours.toString()) }
    var planner by remember(settings) { mutableStateOf("planner" in settings.enabledModules) }
    var sleep by remember(settings) { mutableStateOf("sleep" in settings.enabledModules) }
    var trading by remember(settings) { mutableStateOf("trading" in settings.enabledModules) }
    var notifications by remember(settings) { mutableStateOf(settings.notificationsEnabled) }
    var journalConsent by remember(settings) { mutableStateOf(settings.autoJournalEnabled) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("تنظیمات برنامه", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(timezone, { timezone = it.trim(); error = null }, modifier = Modifier.fillMaxWidth(), label = { Text("منطقه زمانی") }, supportingText = { Text("مثلاً Asia/Tehran") }, singleLine = true)
        ChoiceRow("زبان", locale, listOf("fa-IR" to "فارسی", "en-US" to "English")) { locale = it }
        ChoiceRow("واحد اندازه‌گیری", units, listOf("metric" to "متریک", "imperial" to "امپریال")) { units = it }
        ChoiceRow("پوسته", theme, listOf("system" to "سیستم", "dark" to "تیره", "light" to "روشن")) { theme = it }
        OutlinedTextField(symbol, { symbol = it.uppercase().filter { c -> c in 'A'..'Z' || c in '0'..'9' || c in "._-" }.take(16) }, modifier = Modifier.fillMaxWidth(), label = { Text("نماد اصلی") }, singleLine = true)
        OutlinedTextField(brokerOffset, { brokerOffset = it.filterIndexed { index, c -> c.isDigit() || (index == 0 && c == '-') }.take(3); error = null }, modifier = Modifier.fillMaxWidth(), label = { Text("اختلاف ساعت سرور بروکر با UTC") }, singleLine = true)
        Text("ماژول‌ها", style = MaterialTheme.typography.titleMedium)
        SettingSwitch("برنامه‌ریزی روزانه", planner) { planner = it }
        SettingSwitch("خواب و عادت‌ها", sleep) { sleep = it }
        SettingSwitch("ترید و ژورنال", trading) { trading = it }
        SettingSwitch("اعلان‌های برنامه", notifications) { notifications = it }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ژورنال خودکار از اعلان‌های MT5", style = MaterialTheme.typography.titleMedium)
                SettingSwitch("ثبت رضایت برای استفاده از اعلان‌های MT5", journalConsent) { journalConsent = it }
                Text(
                    "این انتخاب فقط ترجیح و رضایت شما را ذخیره می‌کند. دریافت اعلان تا زمان تکمیل کنترل صف، بررسی رویدادها و آزمون‌های ایمنی در این نسخه عمداً غیرفعال می‌ماند.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        PermissionCenter(autoJournalConsent = journalConsent)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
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
                            enabledModules = buildSet {
                                if (planner) add("planner")
                                if (sleep) add("sleep")
                                if (trading) add("trading")
                            },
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
private fun PermissionCenter(autoJournalConsent: Boolean) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var notificationGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val requestNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationGranted = it
    }
    fun hasMt5NotificationAccess(): Boolean {
        val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners").orEmpty()
        val expected = ComponentName(context, MtListener::class.java)
        return enabled.split(':').any { ComponentName.unflattenFromString(it) == expected }
    }
    var mt5AccessGranted by remember { mutableStateOf(hasMt5NotificationAccess()) }
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationGranted = Build.VERSION.SDK_INT < 33 ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                mt5AccessGranted = hasMt5NotificationAccess()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            Spacer(Modifier.height(4.dp))
            Text("اتصال فقط‌خواندنی MT5", style = MaterialTheme.typography.titleMedium)
            Text(
                when {
                    !autoJournalConsent -> "رضایت داخل برنامه خاموش است؛ اعلان‌های MT5 خوانده یا ذخیره نمی‌شوند."
                    mt5AccessGranted -> "دسترسی سیستم فعال است. فقط پیام‌های معاملاتی شناخته‌شده MT5 و با رضایت داخل برنامه پردازش می‌شوند."
                    else -> "رضایت داخل برنامه ثبت شده، اما دسترسی سیستم هنوز داده نشده است."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            if (autoJournalConsent && !mt5AccessGranted) {
                Button(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }) {
                    Text("اعطای دسترسی اعلان MT5")
                }
            }
            if (mt5AccessGranted) {
                TextButton(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }) {
                    Text("مدیریت یا لغو دسترسی سیستم")
                }
            }
            Text(
                "این اتصال فقط اعلان‌ها را می‌خواند؛ هیچ سفارش یا پوزیشنی ارسال، بسته یا ویرایش نمی‌شود. برای توقف کامل، رضایت داخل برنامه را خاموش و دسترسی سیستم را نیز لغو کنید.",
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
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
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
private fun SettingSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
