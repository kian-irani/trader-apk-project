package ir.trader.journal.ui.life

import android.content.Intent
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
import androidx.compose.ui.unit.dp
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.model.SleepRecord
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.permission.PermissionController
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class LifeTab { SLEEP, HABITS }

@Composable
fun LifeScreen(
    sleepRecords: List<SleepRecord>,
    habits: List<Habit>,
    todayLogs: List<HabitLog>,
    timezoneId: String,
    onSaveSleep: suspend (SleepRecord) -> Unit,
    onDeleteSleep: suspend (String) -> Unit,
    onSaveHabit: suspend (Habit) -> Unit,
    onSaveHabitLog: suspend (HabitLog) -> Unit,
    isLoading: Boolean = false,
) {
    var tab by remember { mutableStateOf(LifeTab.SLEEP) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val zone = remember(timezoneId) { ZoneId.of(timezoneId) }
    val today = remember(zone) { LocalDate.now(zone) }
    val context = LocalContext.current
    val healthStatus = remember {
        runCatching {
            HealthConnectClient.getSdkStatus(context, "com.google.android.apps.healthdata")
        }.getOrDefault(HealthConnectClient.SDK_UNAVAILABLE)
    }
    val healthClient = remember(healthStatus) {
        if (healthStatus == HealthConnectClient.SDK_AVAILABLE) {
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
    val syncSleep: () -> Unit = {
        val client = healthClient
        if (client == null) {
            healthError = "Health Connect در دسترس نیست."
        } else {
            scope.launch {
                try {
                    val end = Instant.now()
                    val start = end.minusSeconds(30L * 24L * 60L * 60L)
                    val response = client.readRecords(
                        ReadRecordsRequest<SleepSessionRecord>(
                            timeRangeFilter = TimeRangeFilter.between(start, end),
                            pageSize = 1000,
                        ),
                    )
                    response.records.forEach { source ->
                        val now = System.currentTimeMillis()
                        onSaveSleep(
                            SleepRecord(
                                id = "health-connect-${source.metadata.id}",
                                bedtimeEpochMillis = source.startTime.toEpochMilli(),
                                wakeTimeEpochMillis = source.endTime.toEpochMilli(),
                                note = source.metadata.dataOrigin.packageName,
                                createdAtEpochMillis = now,
                                updatedAtEpochMillis = now,
                            ),
                        )
                    }
                    healthError = if (response.records.isEmpty()) {
                        "در ۳۰ روز اخیر رکورد خوابی در Health Connect پیدا نشد."
                    } else {
                        "${response.records.size} رکورد خواب همگام‌سازی شد."
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    healthError = "خواندن خواب از Health Connect ناموفق بود. دسترسی را بررسی و دوباره تلاش کنید."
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
            healthError = "اجازه خواندن داده خواب داده نشد."
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("سلامت و عادت‌ها", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = tab == LifeTab.SLEEP, onClick = { tab = LifeTab.SLEEP }, label = { Text("خواب") })
            FilterChip(selected = tab == LifeTab.HABITS, onClick = { tab = LifeTab.HABITS }, label = { Text("عادت‌ها") })
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (isLoading) {
            Text("در حال بارگذاری اطلاعات…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else if (tab == LifeTab.SLEEP) {
            SleepSection(
                records = sleepRecords,
                zone = zone,
                sdkAvailable = healthStatus == HealthConnectClient.SDK_AVAILABLE && healthClient != null,
                permissionGranted = sleepPermissionGranted,
                error = healthError,
                onRequestAccess = { permissionLauncher.launch(setOf(sleepPermission)) },
                onImport = syncSleep,
                onDelete = { id ->
                    scope.launch {
                        try {
                            onDeleteSleep(id)
                            error = null
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: Exception) {
                            error = "حذف رکورد محلی انجام نشد."
                        }
                    }
                },
            )
        } else {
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
                            error = "ذخیره عادت انجام نشد."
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
                            error = "ثبت پیشرفت عادت انجام نشد."
                        }
                    }
                },
            )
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
    onImport: () -> Unit,
    onDelete: (String) -> Unit,
) {
    Text("ثبت خودکار خواب", style = MaterialTheme.typography.titleLarge)
    Text(
        "اطلاعات خواب از برنامه‌های سلامت متصل به Health Connect خوانده می‌شود؛ ثبت دستی خواب در این بخش انجام نمی‌شود.",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    when {
        !sdkAvailable -> Text("Health Connect روی این دستگاه در دسترس نیست. ابتدا آن را نصب یا به‌روزرسانی کنید.")
        !permissionGranted -> Button(onClick = onRequestAccess, modifier = Modifier.fillMaxWidth().testTag("sleep_connect_health")) {
            Text("اتصال به Health Connect و اجازه خواندن خواب")
        }
        else -> Button(onClick = onImport, modifier = Modifier.fillMaxWidth().testTag("sleep_sync_health")) {
            Text("همگام‌سازی خواب‌های ۳۰ روز اخیر")
        }
    }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Text("تاریخچه خواب", style = MaterialTheme.typography.titleLarge)
    if (records.isEmpty()) {
        Text("هنوز داده‌ای از Health Connect وارد نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        records.forEach { record ->
            val start = Instant.ofEpochMilli(record.bedtimeEpochMillis).atZone(zone)
            val end = Instant.ofEpochMilli(record.wakeTimeEpochMillis).atZone(zone)
            Card {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${start.toLocalDate()}  •  ${start.toLocalTime()} تا ${end.toLocalTime()}", style = MaterialTheme.typography.titleMedium)
                    Text("مدت خواب: ${record.durationMinutes / 60} ساعت و ${record.durationMinutes % 60} دقیقه")
                    record.note?.takeIf(String::isNotBlank)?.let { Text(it) }
                    TextButton(onClick = { onDelete(record.id) }) { Text("حذف رکورد محلی") }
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
    var title by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("بار") }
    var target by remember { mutableStateOf("1") }
    var validation by remember { mutableStateOf<String?>(null) }

    Text("عادت‌های من", style = MaterialTheme.typography.titleLarge)
    if (habits.isEmpty()) Text("هنوز عادتی تعریف نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    habits.forEach { habit ->
        val progress = logs.firstOrNull { it.habitId == habit.id }?.value ?: 0.0
        Card {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(habit.title, style = MaterialTheme.typography.titleMedium)
                Text("پیشرفت امروز: ${progress.toString().removeSuffix(".0")} از ${habit.targetValue.toString().removeSuffix(".0")} ${habit.unit}")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        onSaveLog(HabitLog(habit.id, date.toEpochDay(), (progress + 1.0).coerceAtMost(habit.targetValue)))
                    }) { Text("ثبت +۱") }
                    TextButton(onClick = {
                        onSaveHabit(habit.copy(isArchived = !habit.isArchived))
                    }) { Text(if (habit.isArchived) "فعال‌سازی" else "بایگانی") }
                }
            }
        }
    }
    Button(onClick = { showEditor = true }, modifier = Modifier.fillMaxWidth().testTag("habit_add")) {
        Text("افزودن عادت")
    }
    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text("عادت جدید") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it; validation = null }, label = { Text("عنوان عادت") }, modifier = Modifier.fillMaxWidth().testTag("habit_title"))
                    OutlinedTextField(unit, { unit = it }, label = { Text("واحد (مثلاً لیوان، دقیقه، بار)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(target, { target = it.filter { c -> c.isDigit() || c == '.' }.take(8); validation = null }, label = { Text("هدف روزانه") }, modifier = Modifier.fillMaxWidth())
                    validation?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amount = target.toDoubleOrNull()
                    if (title.isBlank() || unit.isBlank() || amount == null || !amount.isFinite() || amount <= 0.0) {
                        validation = "عنوان، واحد و هدف معتبر الزامی است."
                    } else {
                        onSaveHabit(Habit(title = title.trim(), unit = unit.trim(), targetValue = amount))
                        title = ""
                        unit = "بار"
                        target = "1"
                        validation = null
                        showEditor = false
                    }
                }, modifier = Modifier.testTag("habit_save")) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text("انصراف") } },
        )
    }
}
