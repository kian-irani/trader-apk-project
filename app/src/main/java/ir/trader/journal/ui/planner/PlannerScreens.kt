package ir.trader.journal.ui.planner

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.trader.journal.domain.model.*
import ir.trader.journal.domain.repository.PlannerRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val dateFormatter = DateTimeFormatter.ofPattern("EEEE، d MMMM", Locale.forLanguageTag("fa-IR"))

internal fun tasksScheduledFor(tasks: List<PlannerTask>, date: LocalDate): List<PlannerTask> {
    val bit = 1 shl (date.dayOfWeek.value - 1)
    return tasks.filter { it.isEnabled && (it.scheduledDateEpochDay == date.toEpochDay() ||
        (it.scheduledDateEpochDay == null && (it.repeatDaysMask and bit) != 0)) }
        .sortedWith(compareByDescending<PlannerTask> { it.priority }.thenBy { it.startMinuteOfDay ?: Int.MAX_VALUE })
}

internal fun nextTaskState(state: DailyTaskState): DailyTaskState =
    if (state == DailyTaskState.DONE) DailyTaskState.PLANNED else DailyTaskState.DONE

@Composable
fun TodayDashboard(repository: PlannerRepository, timezoneId: String, scope: CoroutineScope) {
    val zone = remember(timezoneId) { runCatching { ZoneId.of(timezoneId) }.getOrDefault(ZoneId.of("Asia/Tehran")) }
    var date by remember(zone) { mutableStateOf(LocalDate.now(zone)) }
    val tasks by repository.observeTasks().collectAsState(initial = emptyList())
    val statuses by repository.observeStatuses(date.toEpochDay()).collectAsState(initial = emptyList())
    val dayTasks = remember(tasks, date) { tasksScheduledFor(tasks, date) }
    val statusMap = remember(statuses) { statuses.associateBy { it.taskId } }
    val done = dayTasks.count { statusMap[it.id]?.state == DailyTaskState.DONE }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("داشبورد امروز", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("برنامه و پیشرفت روزانه", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        DateSelector(date, LocalDate.now(zone)) { date = it }
        Spacer(Modifier.height(12.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("پیشرفت روز", style = MaterialTheme.typography.titleMedium)
                Text(done.toString() + " از " + dayTasks.size + " کار انجام‌شده", style = MaterialTheme.typography.headlineSmall)
            }
        }
        Spacer(Modifier.height(12.dp))
        if (dayTasks.isEmpty()) EmptyState("برای این روز برنامه‌ای ثبت نشده است.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(dayTasks, key = { it.id }) { task ->
                TaskRow(task, statusMap[task.id]?.state ?: DailyTaskState.PLANNED, { state ->
                    scope.launch { repository.saveStatus(DailyTaskStatus(task.id, date.toEpochDay(), state)) }
                }, null)
            }
        }
    }
}

@Composable
fun PlannerScreen(repository: PlannerRepository, scope: CoroutineScope, timezoneId: String) {
    val tasks by repository.observeTasks().collectAsState(initial = emptyList())
    var title by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    val zone = remember(timezoneId) { runCatching { ZoneId.of(timezoneId) }.getOrDefault(ZoneId.of("Asia/Tehran")) }
    var date by remember(zone) { mutableStateOf(LocalDate.now(zone)) }
    val statuses by repository.observeStatuses(date.toEpochDay()).collectAsState(initial = emptyList())
    val statusMap = remember(statuses) { statuses.associateBy { it.taskId } }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("برنامه‌ریز", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("برنامه‌های روزانه را ثبت و مدیریت کن.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        DateSelector(date, LocalDate.now(zone)) { date = it }
        OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("عنوان کار جدید") }, singleLine = true)
        Button(
            onClick = {
                val value = title.trim()
                if (value.isNotEmpty()) scope.launch {
                    val existing = tasks.firstOrNull { it.id == editingId }
                    if (existing == null) {
                        repository.saveTask(PlannerTask(title = value, category = "planner", scheduledDateEpochDay = date.toEpochDay()))
                    } else {
                        repository.saveTask(existing.copy(title = value, updatedAtEpochMillis = maxOf(System.currentTimeMillis(), existing.createdAtEpochMillis)))
                    }
                    title = ""
                    editingId = null
                }
            },
            enabled = title.isNotBlank(), modifier = Modifier.fillMaxWidth(),
        ) { Text(if (editingId == null) "افزودن به برنامه" else "ذخیره تغییرات") }
        Spacer(Modifier.height(12.dp))
        Text("همه برنامه‌ها (" + tasks.count { it.category == "planner" } + ")", style = MaterialTheme.typography.titleLarge)
        val plannerTasks = tasksScheduledFor(tasks.filter { it.category == "planner" }, date)
        if (plannerTasks.isEmpty()) EmptyState("هنوز کاری ثبت نکرده‌ای.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(plannerTasks, key = { it.id }) { task ->
                TaskRow(task, statusMap[task.id]?.state ?: DailyTaskState.PLANNED, { state ->
                    scope.launch { repository.saveStatus(DailyTaskStatus(task.id, date.toEpochDay(), state)) }
                }, { scope.launch { repository.deleteTask(task.id) } }, { editingId = task.id; title = task.title })
            }
        }
    }
}

@Composable
fun ChecklistScreen(repository: PlannerRepository, scope: CoroutineScope, timezoneId: String) {
    val tasks by repository.observeTasks().collectAsState(initial = emptyList())
    val checklist = remember(tasks) { tasks.filter { it.category == "checklist" && it.isEnabled } }
    var title by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    val zone = remember(timezoneId) { runCatching { ZoneId.of(timezoneId) }.getOrDefault(ZoneId.of("Asia/Tehran")) }
    var date by remember(zone) { mutableStateOf(LocalDate.now(zone)) }
    val statuses by repository.observeStatuses(date.toEpochDay()).collectAsState(initial = emptyList())
    val statusMap = remember(statuses) { statuses.associateBy { it.taskId } }
    val done = checklist.count { statusMap[it.id]?.state == DailyTaskState.DONE }
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("چک‌لیست روزانه", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(done.toString() + " از " + checklist.size + " مورد انجام شده", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        DateSelector(date, LocalDate.now(zone)) { date = it }
        OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("مورد جدید چک‌لیست") }, singleLine = true)
        Button(
            onClick = {
                val value = title.trim()
                if (value.isNotEmpty()) scope.launch {
                    val existing = tasks.firstOrNull { it.id == editingId }
                    if (existing == null) {
                        repository.saveTask(PlannerTask(title = value, category = "checklist", repeatDaysMask = 127))
                    } else {
                        repository.saveTask(existing.copy(title = value, updatedAtEpochMillis = maxOf(System.currentTimeMillis(), existing.createdAtEpochMillis)))
                    }
                    title = ""
                    editingId = null
                }
            },
            enabled = title.isNotBlank(), modifier = Modifier.fillMaxWidth(),
         ) { Text(if (editingId == null) "افزودن مورد" else "ذخیره تغییرات") }
        Spacer(Modifier.height(12.dp))
        if (checklist.isEmpty()) EmptyState("چک‌لیست خالی است؛ اولین مورد را اضافه کن.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(checklist, key = { it.id }) { task ->
                TaskRow(task, statusMap[task.id]?.state ?: DailyTaskState.PLANNED, { state ->
                    scope.launch { repository.saveStatus(DailyTaskStatus(task.id, date.toEpochDay(), state)) }
                }, { scope.launch { repository.deleteTask(task.id) } }, { editingId = task.id; title = task.title })
            }
        }
    }
}

@Composable
private fun DateSelector(date: LocalDate, today: LocalDate, onChange: (LocalDate) -> Unit) {
    val weekStart = date.minusDays((date.dayOfWeek.value - 1).toLong())
    Card(shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(6.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onChange(date.minusWeeks(1)) }) { Text("هفته قبل") }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(date.format(dateFormatter), fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = { onChange(today) }) { Text("امروز") }
                }
                TextButton(onClick = { onChange(date.plusWeeks(1)) }) { Text("هفته بعد") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                (0..6).forEach { offset ->
                    val day = weekStart.plusDays(offset.toLong())
                    Column(
                        modifier = Modifier.weight(1f).clickable { onChange(day) }.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("fa-IR")))
                        Text(day.dayOfMonth.toString(), fontWeight = if (day == date) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskRow(task: PlannerTask, state: DailyTaskState, onToggle: (DailyTaskState) -> Unit, onDelete: (() -> Unit)?, onEdit: (() -> Unit)? = null) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(state == DailyTaskState.DONE, { onToggle(nextTaskState(state)) })
            Text(task.title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            if (onEdit != null) TextButton(onClick = onEdit) { Text("ویرایش") }
            if (onDelete != null) TextButton(onClick = onDelete) { Text("حذف") }
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Card(Modifier.fillMaxWidth()) { Text(message, Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
}
