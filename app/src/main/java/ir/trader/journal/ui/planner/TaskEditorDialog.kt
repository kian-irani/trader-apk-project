package ir.trader.journal.ui.planner

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.PlannerTask
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.LocalTime
import java.util.UUID

@Composable
internal fun TaskEditorDialog(
    task: PlannerTask?,
    selectedDate: LocalDate,
    onDismiss: () -> Unit,
    onSave: suspend (PlannerTask) -> Unit,
    onDelete: suspend (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var saving by remember(task) { mutableStateOf(false) }
    var confirmDelete by remember(task) { mutableStateOf(false) }
    var operationError by remember(task) { mutableStateOf<String?>(null) }
    var title by remember(task) { mutableStateOf(task?.title.orEmpty()) }
    var description by remember(task) { mutableStateOf(task?.description.orEmpty()) }
    var category by remember(task) { mutableStateOf(task?.category ?: "general") }
    var startTime by remember(task) { mutableStateOf(task?.startMinuteOfDay?.let(::formatMinute).orEmpty()) }
    var duration by remember(task) { mutableStateOf(task?.durationMinutes?.toString().orEmpty()) }
    var priority by remember(task) { mutableStateOf(task?.priority ?: 2) }
    var repeatMask by remember(task) { mutableStateOf(task?.repeatDaysMask ?: 0) }
    var error by remember(task) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "فعالیت جدید" else "ویرایش فعالیت") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; error = null },
                    modifier = Modifier.fillMaxWidth().testTag("planner_title"),
                    label = { Text("عنوان فعالیت") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("توضیحات (اختیاری)") },
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("دسته‌بندی") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { startTime = it; error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("ساعت شروع (مثلاً 09:30)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter(Char::isDigit).take(4); error = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("مدت به دقیقه (اختیاری)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                Text("اولویت", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    (1..5).forEach { value ->
                        FilterChip(
                            selected = priority == value,
                            onClick = { priority = value },
                            label = { Text(value.toString()) },
                        )
                    }
                }
                Text("تکرار هفتگی (اختیاری)", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    listOf("د" to 0, "س" to 1, "چ" to 2, "پ" to 3, "ج" to 4, "ش" to 5, "ی" to 6).forEach { (label, bit) ->
                        val selected = repeatMask and (1 shl bit) != 0
                        FilterChip(
                            selected = selected,
                            onClick = { repeatMask = if (selected) repeatMask and (1 shl bit).inv() else repeatMask or (1 shl bit) },
                            label = { Text(label) },
                        )
                    }
                }
                Text("تاریخ شروع: ${selectedDate}", style = MaterialTheme.typography.bodySmall)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                operationError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (saving) Text("در حال ذخیره…", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                onClick = {
                    val parsedStart = try {
                        if (startTime.isBlank()) null else {
                            val parsed = LocalTime.parse(startTime, DateTimeFormatter.ofPattern("H:mm"))
                            parsed.hour * 60 + parsed.minute
                        }
                    } catch (_: Exception) {
                        error = "ساعت را با قالب 09:30 وارد کنید."
                        return@Button
                    }
                    val parsedDuration = duration.toIntOrNull()
                    if (title.isBlank()) {
                        error = "عنوان فعالیت الزامی است."
                    } else if (duration.isNotBlank() && (parsedDuration == null || parsedDuration !in 1..1440)) {
                        error = "مدت باید بین ۱ تا ۱۴۴۰ دقیقه باشد."
                    } else if (category.isBlank()) {
                        error = "دسته‌بندی الزامی است."
                    } else {
                        val now = System.currentTimeMillis()
                        val created = task?.createdAtEpochMillis ?: now
                        val candidate = runCatching {
                            PlannerTask(
                                id = task?.id ?: UUID.randomUUID().toString(),
                                title = title.trim(),
                                description = description.trim().ifBlank { null },
                                category = category.trim(),
                                scheduledDateEpochDay = task?.scheduledDateEpochDay ?: selectedDate.toEpochDay(),
                                startMinuteOfDay = parsedStart,
                                durationMinutes = parsedDuration,
                                priority = priority,
                                repeatDaysMask = repeatMask,
                                isEnabled = true,
                                createdAtEpochMillis = created,
                                updatedAtEpochMillis = maxOf(now, created),
                            )
                        }.getOrElse {
                            error = "اطلاعات فعالیت معتبر نیست."
                            return@Button
                        }
                        scope.launch {
                            saving = true
                            operationError = null
                            try {
                                onSave(candidate)
                                onDismiss()
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                operationError = "ذخیره فعالیت انجام نشد. اطلاعات را بررسی و دوباره تلاش کنید."
                                saving = false
                            }
                        }
                    }
                },
                modifier = Modifier.testTag("planner_save_task"),
            ) { Text("ذخیره") }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                if (task != null) {
                    TextButton(
                        onClick = { confirmDelete = true },
                        enabled = !saving,
                        modifier = Modifier.testTag("planner_delete_task"),
                    ) { Text("حذف") }
                }
                TextButton(onClick = onDismiss) { Text("انصراف") }
            }
        },
    )

    if (confirmDelete && task != null) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("حذف فعالیت؟") },
            text = { Text("با حذف این فعالیت، وضعیت‌های روزانه ثبت‌شده آن نیز پاک می‌شوند. این کار قابل بازگشت نیست.") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            saving = true
                            try {
                                onDelete(task.id)
                                confirmDelete = false
                                onDismiss()
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                operationError = "حذف فعالیت انجام نشد. دوباره تلاش کنید."
                                saving = false
                                confirmDelete = false
                            }
                        }
                    },
                    modifier = Modifier.testTag("planner_confirm_delete"),
                ) { Text("حذف نهایی") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("انصراف") }
            },
        )
    }
}
