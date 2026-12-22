package ir.trader.journal.ui.wellness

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.domain.presentation.formatReportNumber
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.NutritionEntry
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.util.currentLocaleTag
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
internal fun HydrationSection(
    entries: List<HydrationEntry>,
    today: LocalDate,
    zone: ZoneId,
    onSave: (HydrationEntry) -> Unit,
    onDelete: (String) -> Unit,
) {
    val invalidHydrationAmount = stringResource(R.string.hydration_amount_invalid)
    val localeTag = currentLocaleTag()

    var amount by remember { mutableStateOf("250") }
    var error by remember { mutableStateOf<String?>(null) }
    var editingEntry by remember { mutableStateOf<HydrationEntry?>(null) }
    var editingAmount by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<HydrationEntry?>(null) }
    val todayEntries = entries.filter {
        Instant.ofEpochMilli(it.consumedAtEpochMillis).atZone(zone).toLocalDate() == today
    }
    Text(stringResource(R.string.hydration_title), style = MaterialTheme.typography.titleLarge)
    Text(stringResource(R.string.hydration_today_total, formatReportNumber(todayEntries.sumOf { it.amountMl }, localeTag)))
    if (todayEntries.isEmpty()) TraderEmptyState(
        stringResource(R.string.hydration_empty_title),
        stringResource(R.string.hydration_empty_description),
        Modifier.testTag("hydration_empty"),
    )
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
        listOf(250, 500, 750).forEach { value ->
            FilterChip(
                selected = amount == value.toString(),
                onClick = { amount = value.toString() },
                modifier = Modifier.testTag("hydration_preset_$value"),
                label = { Text(stringResource(R.string.hydration_preset_amount, formatReportNumber(value, localeTag))) },
            )
        }
    }
    OutlinedTextField(amount, { amount = PersianDigits.toAscii(it).filter(Char::isDigit).take(5) }, label = { Text(stringResource(R.string.hydration_amount_label)) }, modifier = Modifier.fillMaxWidth().testTag("hydration_amount"))
    Button(
        onClick = {
            val millilitres = amount.toIntOrNull()
            if (millilitres == null || millilitres !in 1..10_000) {
                error = invalidHydrationAmount
            } else {
                onSave(HydrationEntry(consumedAtEpochMillis = System.currentTimeMillis(), amountMl = millilitres))
                error = null
            }
        },
        modifier = Modifier.fillMaxWidth().testTag("hydration_save"),
    ) { Text(stringResource(R.string.hydration_save_amount)) }
    entries.forEach { entry ->
        Card {
            Row(Modifier.fillMaxWidth().padding(TraderSpacing.md), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(stringResource(R.string.hydration_entry_amount, formatReportNumber(entry.amountMl, localeTag)), style = MaterialTheme.typography.titleMedium)
                    Text(DateFormatter.dateTime(entry.consumedAtEpochMillis, zone.id, localeTag), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row {
                    TextButton(onClick = { editingEntry = entry; editingAmount = entry.amountMl.toString(); error = null }, modifier = Modifier.testTag("hydration_edit")) { Text(stringResource(R.string.common_edit)) }
                    TextButton(onClick = { pendingDelete = entry }, modifier = Modifier.testTag("hydration_delete")) { Text(stringResource(R.string.common_delete)) }
                }
            }
        }
    }
    editingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text(stringResource(R.string.hydration_edit_title)) },
            text = {
                OutlinedTextField(editingAmount, { editingAmount = PersianDigits.toAscii(it).filter(Char::isDigit).take(5) },
                    label = { Text(stringResource(R.string.hydration_amount_label)) }, modifier = Modifier.testTag("hydration_edit_amount"))
            },
            confirmButton = {
                Button(onClick = {
                    val millilitres = editingAmount.toIntOrNull()
                    if (millilitres == null || millilitres !in 1..10_000) error = invalidHydrationAmount
                    else { onSave(entry.copy(amountMl = millilitres)); editingEntry = null; error = null }
                }, modifier = Modifier.testTag("hydration_edit_save")) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { editingEntry = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.hydration_delete_title)) },
            text = { Text(stringResource(R.string.hydration_delete_confirmation, formatReportNumber(entry.amountMl, localeTag))) },
            confirmButton = { Button(onClick = { onDelete(entry.id); pendingDelete = null }, modifier = Modifier.testTag("hydration_confirm_delete")) { Text(stringResource(R.string.common_delete)) } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }, modifier = Modifier.testTag("hydration_cancel_delete")) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
internal fun NutritionSection(
    entries: List<NutritionEntry>,
    zone: ZoneId,
    onSave: (NutritionEntry) -> Unit,
    onDelete: (String) -> Unit,
) {
    val invalidNutrition = stringResource(R.string.nutrition_invalid)
    val localeTag = currentLocaleTag()

    var showEditor by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<NutritionEntry?>(null) }
    var pendingDelete by remember { mutableStateOf<NutritionEntry?>(null) }
    val defaultMealType = stringResource(R.string.nutrition_default_meal_type)
    var mealType by remember(defaultMealType) { mutableStateOf(defaultMealType) }
    var description by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun openEditor(entry: NutritionEntry?) {
        editingEntry = entry
        mealType = entry?.mealType ?: defaultMealType
        description = entry?.description.orEmpty()
        calories = entry?.caloriesKcal?.toString().orEmpty()
        protein = entry?.proteinGrams?.toString().orEmpty()
        carbs = entry?.carbohydratesGrams?.toString().orEmpty()
        fat = entry?.fatGrams?.toString().orEmpty()
        error = null
        showEditor = true
    }

    Text(stringResource(R.string.nutrition_title), style = MaterialTheme.typography.titleLarge)
    Text(stringResource(R.string.nutrition_disclaimer), color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (entries.isEmpty()) TraderEmptyState(
        stringResource(R.string.nutrition_empty_title),
        stringResource(R.string.nutrition_empty_description),
        Modifier.testTag("nutrition_empty"),
    )
    Button(onClick = { openEditor(null) }, modifier = Modifier.fillMaxWidth().testTag("nutrition_add")) {
        Text(stringResource(R.string.nutrition_add_meal))
    }
    entries.forEach { entry ->
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(entry.description, style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(
                        R.string.nutrition_meal_type_with_time,
                        entry.mealType,
                        DateFormatter.dateTime(entry.consumedAtEpochMillis, zone.id, localeTag),
                    ),
                )
                entry.caloriesKcal?.let { Text(stringResource(R.string.nutrition_energy_recorded, formatReportNumber(it, localeTag))) }
                Row {
                    TextButton(onClick = { openEditor(entry) }, modifier = Modifier.testTag("nutrition_edit")) { Text(stringResource(R.string.common_edit)) }
                    TextButton(onClick = { pendingDelete = entry }, modifier = Modifier.testTag("nutrition_delete")) { Text(stringResource(R.string.common_delete)) }
                }
            }
        }
    }
    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(stringResource(if (editingEntry == null) R.string.nutrition_new_meal_title else R.string.nutrition_edit_meal_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(mealType, { mealType = it }, label = { Text(stringResource(R.string.nutrition_meal_type_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, { description = it; error = null }, label = { Text(stringResource(R.string.nutrition_food_description_label)) }, modifier = Modifier.fillMaxWidth().testTag("nutrition_description"))
                    OutlinedTextField(calories, { calories = PersianDigits.toAscii(it).replace('٫', '.').filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text(stringResource(R.string.nutrition_calories_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(protein, { protein = PersianDigits.toAscii(it).replace('٫', '.').filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text(stringResource(R.string.nutrition_protein_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(carbs, { carbs = PersianDigits.toAscii(it).replace('٫', '.').filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text(stringResource(R.string.nutrition_carbs_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(fat, { fat = PersianDigits.toAscii(it).replace('٫', '.').filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text(stringResource(R.string.nutrition_fat_label)) }, modifier = Modifier.fillMaxWidth())
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val c = calories.toDoubleOrNull()
                    val p = protein.toDoubleOrNull()
                    val cb = carbs.toDoubleOrNull()
                    val f = fat.toDoubleOrNull()
                    val invalid = listOf(calories to c, protein to p, carbs to cb, fat to f)
                        .any { (raw, parsed) -> raw.isNotBlank() && (parsed == null || !parsed.isFinite() || parsed < 0.0) }
                    if (description.isBlank() || invalid) {
                        error = invalidNutrition
                    } else {
                        val existing = editingEntry
                        val updated = if (existing == null) {
                            NutritionEntry(
                                consumedAtEpochMillis = System.currentTimeMillis(),
                                mealType = mealType.trim().ifBlank { defaultMealType },
                                description = description.trim(),
                                caloriesKcal = c,
                                proteinGrams = p,
                                carbohydratesGrams = cb,
                                fatGrams = f,
                            )
                        } else {
                            existing.copy(
                                mealType = mealType.trim().ifBlank { defaultMealType },
                                description = description.trim(),
                                caloriesKcal = c,
                                proteinGrams = p,
                                carbohydratesGrams = cb,
                                fatGrams = f,
                            )
                        }
                        onSave(updated)
                        error = null
                        showEditor = false
                    }
                }, modifier = Modifier.testTag("nutrition_save")) { Text(stringResource(R.string.nutrition_save_meal)) }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.nutrition_delete_title)) },
            text = { Text(stringResource(R.string.nutrition_delete_confirmation, entry.description)) },
            confirmButton = { Button(onClick = { onDelete(entry.id); pendingDelete = null }, modifier = Modifier.testTag("nutrition_confirm_delete")) { Text(stringResource(R.string.common_delete)) } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }, modifier = Modifier.testTag("nutrition_cancel_delete")) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
