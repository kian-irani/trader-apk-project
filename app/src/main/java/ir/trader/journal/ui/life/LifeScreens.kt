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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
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
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.components.TraderErrorState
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
import java.time.LocalDate
import java.time.ZoneId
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
