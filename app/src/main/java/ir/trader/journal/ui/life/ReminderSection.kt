package ir.trader.journal.ui.life

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.util.currentLocaleTag
import java.time.LocalTime

@Composable
internal fun ReminderSection(
    reminders: List<Reminder>,
    notificationsGranted: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onSave: (Reminder) -> Unit,
    onDelete: (String) -> Unit,
) {
    val localeTag = currentLocaleTag()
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
                Text(DateFormatter.formatTime(LocalTime.of(reminder.hour, reminder.minute), localeTag))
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
