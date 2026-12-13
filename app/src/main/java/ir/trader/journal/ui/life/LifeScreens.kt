package ir.trader.journal.ui.life

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.components.TraderErrorState
import ir.trader.journal.ui.components.TraderStatusChip
import ir.trader.journal.ui.components.TraderStatusTone
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.model.SleepRecord
import ir.trader.journal.data.health.AndroidHealthConnectSleepPageSource
import ir.trader.journal.data.health.HealthConnectSleepReader
import ir.trader.journal.domain.model.Reminder
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.records.SleepSessionRecord
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class LifeTab { SLEEP, HABITS, REMINDERS }

@Composable
private fun lifeTabTitle(tab: LifeTab): String = when (tab) {
    LifeTab.SLEEP -> stringResource(R.string.life_tab_sleep)
    LifeTab.HABITS -> stringResource(R.string.life_tab_habits)
    LifeTab.REMINDERS -> stringResource(R.string.life_tab_reminders)
}

@Composable
fun LifeScreen(
    sleepRecords: List<SleepRecord>,
    habits: List<Habit>,
    todayLogs: List<HabitLog>,
    reminders: List<Reminder>,
    timezoneId: String,
    onSaveSleep: suspend (SleepRecord) -> Unit,
    onImportSleep: suspend (SleepRecord) -> Boolean = { record -> onSaveSleep(record); true },
    onDeleteSleep: suspend (String) -> Unit,
    onSaveHabit: suspend (Habit) -> Unit,
    onSaveHabitLog: suspend (HabitLog) -> Unit,
    onSaveReminder: suspend (Reminder) -> Unit,
    onDeleteReminder: suspend (String) -> Unit,
    isLoading: Boolean = false,
    enabledModules: Set<String> = AppModuleRegistry.ids,
) {
    val visibleTabs = LifeTab.entries.filter { option ->
        when (option) {
            LifeTab.SLEEP -> "sleep" in enabledModules
            LifeTab.HABITS -> "habits" in enabledModules
            LifeTab.REMINDERS -> "planner" in enabledModules
        }
    }
    var tab by remember(enabledModules) {
        mutableStateOf(visibleTabs.firstOrNull() ?: LifeTab.SLEEP)
    }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val zone = remember(timezoneId) { ZoneId.of(timezoneId) }
    val today = remember(zone) { LocalDate.now(zone) }
    val context = LocalContext.current
    val healthConnectUnavailable = stringResource(R.string.life_health_connect_unavailable)
    val sleepPermissionRevoked = stringResource(R.string.life_sleep_permission_revoked)
    val noRecentSleepRecords = stringResource(R.string.life_no_recent_sleep_records)
    val healthSyncFailed = stringResource(R.string.life_health_sync_failed)
    val sleepPermissionDenied = stringResource(R.string.life_sleep_permission_denied)
    val openHealthSettingsFailed = stringResource(R.string.life_open_health_settings_failed)
    val deleteSleepFailed = stringResource(R.string.life_delete_sleep_failed)
    val saveHabitFailed = stringResource(R.string.life_save_habit_failed)
    val saveHabitLogFailed = stringResource(R.string.life_save_habit_log_failed)
    val saveReminderFailed = stringResource(R.string.life_save_reminder_failed)
    val deleteReminderFailed = stringResource(R.string.life_delete_reminder_failed)
    val screenHeaderTitle = stringResource(R.string.life_header_title)
    val screenHeaderSubtitle = stringResource(R.string.life_header_subtitle)
    val disabledTitle = stringResource(R.string.life_disabled_title)
    val disabledDescription = stringResource(R.string.life_disabled_description)
    val loadingMessage = stringResource(R.string.life_loading)
    var notificationsGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted -> notificationsGranted = granted }
    val sleepModuleEnabled = "sleep" in enabledModules
    val healthStatus = remember(sleepModuleEnabled) {
        if (sleepModuleEnabled) {
            runCatching {
                HealthConnectClient.getSdkStatus(context, "com.google.android.apps.healthdata")
            }.getOrDefault(HealthConnectClient.SDK_UNAVAILABLE)
        } else {
            HealthConnectClient.SDK_UNAVAILABLE
        }
    }
    val healthClient = remember(healthStatus, sleepModuleEnabled) {
        if (sleepModuleEnabled && healthStatus == HealthConnectClient.SDK_AVAILABLE) {
            runCatching { HealthConnectClient.getOrCreate(context) }.getOrNull()
        } else null
    }
    val sleepPermission = remember { HealthPermission.getReadPermission(SleepSessionRecord::class) }
    var sleepPermissionGranted by remember { mutableStateOf(false) }
    var healthError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(healthClient) {
        sleepPermissionGranted = healthClient?.let {
            runCatching { sleepPermission in it.permissionController.getGrantedPermissions() }.getOrDefault(false)
        } ?: false
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        notificationsGranted = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        scope.launch {
            sleepPermissionGranted = healthClient?.let {
                runCatching { sleepPermission in it.permissionController.getGrantedPermissions() }.getOrDefault(false)
            } ?: false
        }
    }
    val syncSleep: () -> Unit = {
        val client = healthClient
        if (client == null) {
            healthError = healthConnectUnavailable
        } else {
            scope.launch {
                try {
                    val currentlyGranted = client.permissionController.getGrantedPermissions()
                    if (sleepPermission !in currentlyGranted) {
                        sleepPermissionGranted = false
                        healthError = sleepPermissionRevoked
                        return@launch
                    }
                    val pageSource = AndroidHealthConnectSleepPageSource(context)
                    check(pageSource.hasReadSleepPermission()) {
                        "Sleep permission has not been granted"
                    }
                    val imported = HealthConnectSleepReader(pageSource).readRecent()
                    var newlyImportedCount = 0
                    imported.forEach { source ->
                        val now = System.currentTimeMillis()
                        val record = SleepRecord(
                            id = "health-connect-${source.sourceRecordId}",
                            bedtimeEpochMillis = source.startTime.toEpochMilli(),
                            wakeTimeEpochMillis = source.endTime.toEpochMilli(),
                            note = source.dataOriginPackageName,
                            createdAtEpochMillis = now,
                            updatedAtEpochMillis = now,
                            sourceRecordId = source.sourceRecordId,
                            sourceProviderPackageName = source.dataOriginPackageName,
                            sourceStartZoneOffsetSeconds = source.startZoneOffsetSeconds,
                            sourceEndZoneOffsetSeconds = source.endZoneOffsetSeconds,
                        )
                        if (onImportSleep(record)) newlyImportedCount++
                    }
                    healthError = if (imported.isEmpty()) {
                        noRecentSleepRecords
                    } else {
                        context.getString(
                            R.string.life_sleep_import_summary,
                            newlyImportedCount,
                            imported.size - newlyImportedCount,
                        )
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    healthError = healthSyncFailed
                }
            }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract(),
    ) { granted ->
        sleepPermissionGranted = sleepPermission in granted
        if (sleepPermissionGranted) {
            healthError = null
            syncSleep()
        } else {
            healthError = sleepPermissionDenied
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        TraderSectionHeader(title = screenHeaderTitle, subtitle = screenHeaderSubtitle, modifier = Modifier.testTag("life_screen_header"))
        if (visibleTabs.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                visibleTabs.forEach { option ->
                    FilterChip(
                        selected = tab == option,
                        onClick = { tab = option },
                        modifier = Modifier.testTag("life_tab_" + option.name.lowercase()),
                        label = { Text(lifeTabTitle(option)) },
                    )
                }
            }
        }
        error?.let { TraderErrorState(it, testTag = "life_error") }
        TraderStateHost(
            state = when {
                visibleTabs.isEmpty() -> TraderScreenState.Disabled(
                    disabledTitle,
                    disabledDescription,
                    "life_disabled_state",
                )
                isLoading -> TraderScreenState.Loading(loadingMessage, "life_loading")
                else -> TraderScreenState.Success
            },
        ) {
            if (tab == LifeTab.SLEEP) {
            SleepSection(
                records = sleepRecords,
                zone = zone,
                sdkAvailable = healthStatus == HealthConnectClient.SDK_AVAILABLE && healthClient != null,
                permissionGranted = sleepPermissionGranted,
                error = healthError,
                onRequestAccess = { permissionLauncher.launch(setOf(sleepPermission)) },
                onOpenSettings = {
                    runCatching { context.startActivity(Intent("androidx.health.ACTION_HEALTH_CONNECT_SETTINGS")) }
                        .onFailure { healthError = openHealthSettingsFailed }
                },
                onImport = syncSleep,
                onDelete = { id ->
                    scope.launch {
                        try {
                            onDeleteSleep(id)
                            error = null
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            error = deleteSleepFailed
                        }
                    }
                },
            )
        } else if (tab == LifeTab.HABITS) {
            HabitSection(
                habits = habits,
                logs = todayLogs,
                date = today,
                onSaveHabit = { habit ->
                    scope.launch {
                        try {
                            onSaveHabit(habit)
                            error = null
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            error = saveHabitFailed
                        }
                    }
                },
                onSaveLog = { log ->
                    scope.launch {
                        try {
                            onSaveHabitLog(log)
                            error = null
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            error = saveHabitLogFailed
                        }
                    }
                },
            )
        } else {
            ReminderSection(
                reminders = reminders,
                notificationsGranted = notificationsGranted,
                onRequestNotificationPermission = {
                    if (Build.VERSION.SDK_INT >= 33) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
                onSave = { reminder ->
                    scope.launch {
                        try {
                            onSaveReminder(reminder)
                            error = null
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            error = saveReminderFailed
                        }
                    }
                },
                onDelete = { id ->
                    scope.launch {
                        try {
                            onDeleteReminder(id)
                            error = null
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            error = deleteReminderFailed
                        }
                    }
                },
            )
            }
        }
    }
}

@Composable
private fun SleepSection(
    records: List<SleepRecord>,
    zone: ZoneId,
    sdkAvailable: Boolean,
    permissionGranted: Boolean,
    error: String?,
    onRequestAccess: () -> Unit,
    onOpenSettings: () -> Unit,
    onImport: () -> Unit,
    onDelete: (String) -> Unit,
) {
    Text(stringResource(R.string.life_sleep_auto_title), style = MaterialTheme.typography.titleLarge)
    Text(
        stringResource(R.string.life_sleep_source_description),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    when {
        !sdkAvailable -> Text(stringResource(R.string.life_health_connect_install_required))
        !permissionGranted -> Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            Button(onClick = onRequestAccess, modifier = Modifier.fillMaxWidth().testTag("sleep_connect_health")) {
                Text(stringResource(R.string.life_connect_health_read_sleep))
            }
            TextButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.life_open_health_settings))
            }
        }
        else -> Button(onClick = onImport, modifier = Modifier.fillMaxWidth().testTag("sleep_sync_health")) {
            Text(stringResource(R.string.life_sync_recent_sleep))
        }
    }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Text(stringResource(R.string.life_sleep_history_title), style = MaterialTheme.typography.titleLarge)
    if (records.isEmpty()) {
        TraderEmptyState(stringResource(R.string.life_sleep_empty_title), stringResource(R.string.life_sleep_empty_description), Modifier.testTag("life_sleep_empty"))
    } else {
        records.forEach { record ->
            val start = Instant.ofEpochMilli(record.bedtimeEpochMillis).atZone(zone)
            val end = Instant.ofEpochMilli(record.wakeTimeEpochMillis).atZone(zone)
            Card {
                Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    Text(stringResource(R.string.life_sleep_time_range, start.toLocalDate().toString(), start.toLocalTime().toString(), end.toLocalTime().toString()), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.life_sleep_duration, record.durationMinutes / 60, record.durationMinutes % 60))
                    record.note?.takeIf(String::isNotBlank)?.let { Text(it) }
                    TextButton(onClick = { onDelete(record.id) }) { Text(stringResource(R.string.life_delete_local_sleep)) }
                }
            }
        }
    }
}

@Composable
private fun HabitSection(
    habits: List<Habit>,
    logs: List<HabitLog>,
    date: LocalDate,
    onSaveHabit: (Habit) -> Unit,
    onSaveLog: (HabitLog) -> Unit,
) {
    var showEditor by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var title by remember { mutableStateOf("") }
    val defaultHabitUnit = stringResource(R.string.life_default_habit_unit)
    val habitValidationMessage = stringResource(R.string.life_habit_validation_error)
    var unit by remember(defaultHabitUnit) { mutableStateOf(defaultHabitUnit) }
    var target by remember { mutableStateOf("1") }
    var validation by remember { mutableStateOf<String?>(null) }

    Text(stringResource(R.string.life_habits_title), style = MaterialTheme.typography.titleLarge)
    if (habits.isEmpty()) TraderEmptyState(stringResource(R.string.life_habits_empty_title), stringResource(R.string.life_habits_empty_description), Modifier.testTag("life_habits_empty"))
    habits.forEach { habit ->
        val progress = logs.firstOrNull { it.habitId == habit.id }?.value ?: 0.0
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                Text(habit.title, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.life_habit_progress, progress.toString().removeSuffix(".0"), habit.targetValue.toString().removeSuffix(".0"), habit.unit))
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TextButton(onClick = {
                        onSaveLog(HabitLog(habit.id, date.toEpochDay(), (progress + 1.0).coerceAtMost(habit.targetValue)))
                    }) { Text(stringResource(R.string.life_habit_add_one)) }
                    TextButton(onClick = {
                        editingHabit = habit
                        title = habit.title
                        unit = habit.unit
                        target = habit.targetValue.toString()
                        showEditor = true
                    }) { Text(stringResource(R.string.common_edit)) }
                    TextButton(onClick = {
                        onSaveHabit(habit.copy(isArchived = !habit.isArchived))
                    }) { Text(stringResource(if (habit.isArchived) R.string.common_enable else R.string.life_habit_archive)) }
                }
            }
        }
    }
    Button(onClick = {
        editingHabit = null
        title = ""
        unit = defaultHabitUnit
        target = "1"
        showEditor = true
    }, modifier = Modifier.fillMaxWidth().testTag("habit_add")) {
        Text(stringResource(R.string.life_habit_add))
    }
    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(stringResource(if (editingHabit == null) R.string.life_habit_new_title else R.string.life_habit_edit_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(title, { title = it; validation = null }, label = { Text(stringResource(R.string.life_habit_title_label)) }, modifier = Modifier.fillMaxWidth().testTag("habit_title"))
                    OutlinedTextField(unit, { unit = it }, label = { Text(stringResource(R.string.life_habit_unit_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(target, { target = it.filter { c -> c.isDigit() || c == '.' }.take(8); validation = null }, label = { Text(stringResource(R.string.life_habit_target_label)) }, modifier = Modifier.fillMaxWidth())
                    validation?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amount = target.toDoubleOrNull()
                    if (title.isBlank() || unit.isBlank() || amount == null || !amount.isFinite() || amount <= 0.0) {
                        validation = habitValidationMessage
                    } else {
                        val now = System.currentTimeMillis()
                        val existing = editingHabit
                        onSaveHabit(
                            Habit(
                                id = existing?.id ?: java.util.UUID.randomUUID().toString(),
                                title = title.trim(),
                                unit = unit.trim(),
                                targetValue = amount,
                                description = existing?.description,
                                frequencyDaysMask = existing?.frequencyDaysMask ?: 127,
                                isArchived = false,
                                createdAtEpochMillis = existing?.createdAtEpochMillis ?: now,
                            ),
                        )
                        editingHabit = null
                        title = ""
                        unit = defaultHabitUnit
                        target = "1"
                        validation = null
                        showEditor = false
                    }
                }, modifier = Modifier.testTag("habit_save")) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun ReminderSection(
    reminders: List<Reminder>,
    notificationsGranted: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onSave: (Reminder) -> Unit,
    onDelete: (String) -> Unit,
) {
    var showEditor by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("08:00") }
    var daysMask by remember { mutableStateOf(127) }
    var validation by remember { mutableStateOf<String?>(null) }
    val reminderValidationMessage = stringResource(R.string.life_reminder_validation_error)
    val days = listOf(
        stringResource(R.string.weekday_monday),
        stringResource(R.string.weekday_tuesday),
        stringResource(R.string.weekday_wednesday),
        stringResource(R.string.weekday_thursday),
        stringResource(R.string.weekday_friday),
        stringResource(R.string.weekday_saturday),
        stringResource(R.string.weekday_sunday),
    )

    Text(stringResource(R.string.life_reminders_title), style = MaterialTheme.typography.titleLarge)
    Text(stringResource(R.string.life_reminders_permission_description), color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (!notificationsGranted) {
        Button(onClick = onRequestNotificationPermission, modifier = Modifier.fillMaxWidth().testTag("reminder_notification_permission")) {
            Text(stringResource(R.string.life_enable_notifications))
        }
    }
    if (reminders.isEmpty()) TraderEmptyState(stringResource(R.string.life_reminders_empty_title), stringResource(R.string.life_reminders_empty_description), Modifier.testTag("life_reminders_empty"))
    reminders.forEach { reminder ->
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                Text(reminder.title, style = MaterialTheme.typography.titleMedium)
                Text("%02d:%02d".format(Locale.ROOT, reminder.hour, reminder.minute))
                reminder.note?.takeIf(String::isNotBlank)?.let { Text(it) }
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TextButton(onClick = {
                        onSave(reminder.copy(isEnabled = !reminder.isEnabled, updatedAtEpochMillis = maxOf(System.currentTimeMillis(), reminder.createdAtEpochMillis)))
                    }) { Text(stringResource(if (reminder.isEnabled) R.string.life_reminder_disable else R.string.life_reminder_enable)) }
                    TextButton(onClick = { onDelete(reminder.id) }) { Text(stringResource(R.string.common_delete)) }
                }
            }
        }
    }
    Button(onClick = { showEditor = true }, modifier = Modifier.fillMaxWidth().testTag("reminder_add")) {
        Text(stringResource(R.string.life_reminder_add))
    }
    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(stringResource(R.string.life_reminder_new_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(title, { title = it; validation = null }, label = { Text(stringResource(R.string.life_reminder_title_label)) }, modifier = Modifier.fillMaxWidth().testTag("reminder_title"))
                    OutlinedTextField(note, { note = it }, label = { Text(stringResource(R.string.life_reminder_note_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(time, { time = it; validation = null }, label = { Text(stringResource(R.string.life_reminder_time_label)) }, modifier = Modifier.fillMaxWidth().testTag("reminder_time"))
                    Text(stringResource(R.string.life_reminder_repeat_days))
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        days.forEachIndexed { index, day ->
                            val bit = 1 shl index
                            FilterChip(
                                selected = (daysMask and bit) != 0,
                                onClick = { daysMask = daysMask xor bit; validation = null },
                                label = { Text(day.take(1)) },
                            )
                        }
                    }
                    validation?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsed = runCatching { LocalTime.parse(time) }.getOrNull()
                    if (title.isBlank() || parsed == null || daysMask == 0) {
                        validation = reminderValidationMessage
                    } else {
                        val now = System.currentTimeMillis()
                        onSave(
                            Reminder(
                                title = title.trim(),
                                note = note.trim().ifBlank { null },
                                hour = parsed.hour,
                                minute = parsed.minute,
                                daysMask = daysMask,
                                createdAtEpochMillis = now,
                                updatedAtEpochMillis = now,
                            ),
                        )
                        title = ""
                        note = ""
                        time = "08:00"
                        daysMask = 127
                        validation = null
                        showEditor = false
                    }
                }, modifier = Modifier.testTag("reminder_save")) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
