package ir.trader.journal.ui.life

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.Habit
import ir.trader.journal.domain.model.HabitLog
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.domain.presentation.formatReportNumber
import ir.trader.journal.ui.util.currentLocaleTag
import java.time.LocalDate

@Composable
internal fun HabitSection(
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
    val localeTag = currentLocaleTag()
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
                Text(stringResource(R.string.life_habit_progress, formatReportNumber(progress, localeTag), formatReportNumber(habit.targetValue, localeTag), habit.unit))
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
                    OutlinedTextField(
                        target,
                        { target = it.filter { c -> c.isDigit() || c == '.' || c == '٫' }.take(8); validation = null },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                        label = { Text(stringResource(R.string.life_habit_target_label)) },
                        modifier = Modifier.fillMaxWidth().testTag("habit_target"),
                    )
                    validation?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amount = PersianDigits.toAscii(target.trim()).replace('٫', '.').toDoubleOrNull()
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
