package ir.trader.journal.ui.personal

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.components.TraderMetricCard
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderLoadingState
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.domain.model.CalendarEvent
import ir.trader.journal.domain.model.FinanceKind
import ir.trader.journal.domain.model.FinanceTransaction
import ir.trader.journal.domain.presentation.formatCurrencyMinorAmount
import ir.trader.journal.ui.util.DateFormatter
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Currency
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class PersonalTab { EVENTS, FINANCE }

@Composable
fun PersonalScreen(
    events: List<CalendarEvent>,
    transactions: List<FinanceTransaction>,
    timezoneId: String,
    localeTag: String,
    onSaveEvent: suspend (CalendarEvent) -> Unit,
    onDeleteEvent: suspend (String) -> Unit,
    onSaveTransaction: suspend (FinanceTransaction) -> Unit,
    onDeleteTransaction: suspend (String) -> Unit,
    isLoading: Boolean = false,
) {
    var tab by remember { mutableStateOf(PersonalTab.EVENTS) }
    var editingEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var editingTransaction by remember { mutableStateOf<FinanceTransaction?>(null) }
    var deleteEvent by remember { mutableStateOf<CalendarEvent?>(null) }
    var deleteTransaction by remember { mutableStateOf<FinanceTransaction?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val zone = remember(timezoneId) { ZoneId.of(timezoneId) }
    val today = remember(zone) { LocalDate.now(zone) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        TraderSectionHeader(title = stringResource(R.string.personal_title), subtitle = stringResource(R.string.personal_subtitle))
        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            FilterChip(selected = tab == PersonalTab.EVENTS, onClick = { tab = PersonalTab.EVENTS }, label = { Text(stringResource(R.string.personal_tab_events)) })
            FilterChip(selected = tab == PersonalTab.FINANCE, onClick = { tab = PersonalTab.FINANCE }, label = { Text(stringResource(R.string.personal_tab_finance)) })
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (isLoading) TraderLoadingState(stringResource(R.string.personal_loading), testTag = "personal_loading")
        when (tab) {
            PersonalTab.EVENTS -> {
                TraderSectionHeader(title = stringResource(R.string.personal_events_heading), subtitle = stringResource(R.string.personal_events_subtitle))
                if (!isLoading && events.isEmpty()) TraderEmptyState(title = stringResource(R.string.personal_events_empty_title), message = stringResource(R.string.personal_events_empty_description), modifier = Modifier.testTag("personal_events_empty"))
                events.forEach { event ->
                    Card {
                        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            Text(event.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${DateFormatter.dateTime(event.startsAtEpochMillis, timezoneId, localeTag)} – ${DateFormatter.time(event.endsAtEpochMillis, timezoneId, localeTag)}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            event.location?.takeIf { it.isNotBlank() }?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                                TextButton(onClick = { editingEvent = event; error = null }) { Text(stringResource(R.string.personal_edit)) }
                                TextButton(onClick = { deleteEvent = event }) { Text(stringResource(R.string.personal_delete)) }
                            }
                        }
                    }
                }
                Button(onClick = { editingEvent = CalendarEvent(title = context.getString(R.string.personal_new_event), startsAtEpochMillis = today.atTime(9, 0).atZone(zone).toInstant().toEpochMilli(), endsAtEpochMillis = today.atTime(10, 0).atZone(zone).toInstant().toEpochMilli()); error = null }, modifier = Modifier.fillMaxWidth().testTag("personal_add_event")) {
                    Text(stringResource(R.string.personal_add_event))
                }
            }
            PersonalTab.FINANCE -> {
                TraderSectionHeader(title = stringResource(R.string.personal_finance_heading), subtitle = stringResource(R.string.personal_finance_subtitle))
                val totals = transactions.groupBy { it.currencyCode }
                totals.forEach { (currency, rows) ->
                    val income = rows.filter { it.kind == FinanceKind.INCOME }.sumOf { it.amountMinor }
                    val expense = rows.filter { it.kind == FinanceKind.EXPENSE }.sumOf { it.amountMinor }
                    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        Text(currency, style = MaterialTheme.typography.titleSmall.copy(textDirection = TextDirection.Ltr), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                                TraderMetricCard(
                                    label = stringResource(R.string.personal_income),
                                    value = formatCurrencyMinorAmount(income, currency, localeTag),
                                    valueTextDirection = TextDirection.Ltr,
                                    modifier = Modifier.weight(1f).testTag("personal_income_$currency"),
                                )
                                TraderMetricCard(
                                    label = stringResource(R.string.personal_expense),
                                    value = formatCurrencyMinorAmount(expense, currency, localeTag),
                                    valueTextDirection = TextDirection.Ltr,
                                    modifier = Modifier.weight(1f).testTag("personal_expense_$currency"),
                                )
                            }
                            TraderMetricCard(
                                label = stringResource(R.string.personal_balance),
                                value = formatCurrencyMinorAmount(income - expense, currency, localeTag),
                                    valueTextDirection = TextDirection.Ltr,
                                modifier = Modifier.fillMaxWidth().testTag("personal_balance_$currency"),
                            )
                        }
                    }
                }
                if (!isLoading && transactions.isEmpty()) TraderEmptyState(title = stringResource(R.string.personal_transactions_empty_title), message = stringResource(R.string.personal_transactions_empty_description), modifier = Modifier.testTag("personal_transactions_empty"))
                transactions.forEach { transaction ->
                    Card {
                        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            Text(stringResource(if (transaction.kind == FinanceKind.INCOME) R.string.personal_transaction_income_category else R.string.personal_transaction_expense_category, transaction.category), style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${formatCurrencyMinorAmount(transaction.amountMinor, transaction.currencyCode, localeTag)} ${transaction.currencyCode}",
                                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                            )
                            Text(DateFormatter.formatDate(java.time.Instant.ofEpochMilli(transaction.occurredAtEpochMillis).atZone(zone).toLocalDate(), localeTag), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                                TextButton(onClick = { editingTransaction = transaction; error = null }) { Text(stringResource(R.string.personal_edit)) }
                                TextButton(onClick = { deleteTransaction = transaction }) { Text(stringResource(R.string.personal_delete)) }
                            }
                        }
                    }
                }
                Button(onClick = { editingTransaction = FinanceTransaction(kind = FinanceKind.EXPENSE, amountMinor = 1L, currencyCode = "IRR", category = context.getString(R.string.personal_finance_default_category), occurredAtEpochMillis = System.currentTimeMillis()); error = null }, modifier = Modifier.fillMaxWidth().testTag("personal_add_transaction")) {
                    Text(stringResource(R.string.personal_add_transaction))
                }
            }
        }
    }

    editingEvent?.let { event ->
        EventEditorDialog(event, zone, localeTag, onDismiss = { editingEvent = null }, onSave = { updated ->
            scope.launch {
                try { onSaveEvent(updated); editingEvent = null }
                catch (cancel: CancellationException) { throw cancel }
                catch (failure: Exception) { error = failure.message ?: context.getString(R.string.personal_event_save_failed) }
            }
        })
    }
    editingTransaction?.let { transaction ->
        FinanceEditorDialog(transaction, zone, localeTag, onDismiss = { editingTransaction = null }, onSave = { updated ->
            scope.launch {
                try { onSaveTransaction(updated); editingTransaction = null }
                catch (cancel: CancellationException) { throw cancel }
                catch (failure: Exception) { error = failure.message ?: context.getString(R.string.personal_transaction_save_failed) }
            }
        })
    }
    deleteEvent?.let { event ->
        AlertDialog(
            onDismissRequest = { deleteEvent = null },
            title = { Text(stringResource(R.string.personal_delete_event_title)) },
            text = { Text(stringResource(R.string.personal_delete_event_confirmation, event.title)) },
            confirmButton = { TextButton(onClick = {
                scope.launch {
                    try { onDeleteEvent(event.id); deleteEvent = null }
                    catch (cancel: CancellationException) { throw cancel }
                    catch (failure: Exception) { error = failure.message ?: context.getString(R.string.personal_delete_event_failed); deleteEvent = null }
                }
            }) { Text(stringResource(R.string.personal_delete)) } },
            dismissButton = { TextButton(onClick = { deleteEvent = null }) { Text(stringResource(R.string.personal_cancel)) } },
        )
    }
    deleteTransaction?.let { transaction ->
        AlertDialog(
            onDismissRequest = { deleteTransaction = null },
            title = { Text(stringResource(R.string.personal_delete_transaction_title)) },
            text = { Text(stringResource(R.string.personal_delete_transaction_confirmation)) },
            confirmButton = { TextButton(onClick = {
                scope.launch {
                    try { onDeleteTransaction(transaction.id); deleteTransaction = null }
                    catch (cancel: CancellationException) { throw cancel }
                    catch (failure: Exception) { error = failure.message ?: context.getString(R.string.personal_delete_transaction_failed); deleteTransaction = null }
                }
            }) { Text(stringResource(R.string.personal_delete)) } },
            dismissButton = { TextButton(onClick = { deleteTransaction = null }) { Text(stringResource(R.string.personal_cancel)) } },
        )
    }
}

@Composable
private fun EventEditorDialog(
    event: CalendarEvent,
    zone: ZoneId,
    localeTag: String,
    onDismiss: () -> Unit,
    onSave: (CalendarEvent) -> Unit,
) {
    var title by remember(event.id) { mutableStateOf(event.title) }
    var description by remember(event.id) { mutableStateOf(event.description.orEmpty()) }
    var date by remember(event.id) { mutableStateOf(DateFormatter.formatDate(java.time.Instant.ofEpochMilli(event.startsAtEpochMillis).atZone(zone).toLocalDate(), localeTag)) }
    var start by remember(event.id) { mutableStateOf(DateFormatter.formatTime(java.time.Instant.ofEpochMilli(event.startsAtEpochMillis).atZone(zone).toLocalTime(), localeTag)) }
    var end by remember(event.id) { mutableStateOf(DateFormatter.formatTime(java.time.Instant.ofEpochMilli(event.endsAtEpochMillis).atZone(zone).toLocalTime(), localeTag)) }
    var location by remember(event.id) { mutableStateOf(event.location.orEmpty()) }
    var reminder by remember(event.id) { mutableStateOf(event.reminderMinutesBefore?.toString().orEmpty()) }
    var error by remember(event.id) { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (event.title.isBlank()) R.string.personal_event_editor_new_title else R.string.personal_event_editor_edit_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(title, { title = it }, label = { Text(stringResource(R.string.personal_event_field_title)) }, singleLine = true, modifier = Modifier.testTag("personal_event_title"))
                OutlinedTextField(description, { description = it }, label = { Text(stringResource(R.string.personal_event_field_description)) })
                OutlinedTextField(date, { date = it }, label = { Text(stringResource(R.string.personal_event_field_date)) }, singleLine = true, modifier = Modifier.testTag("personal_event_date"))
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(start, { start = it }, label = { Text(stringResource(R.string.personal_event_field_start)) }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(end, { end = it }, label = { Text(stringResource(R.string.personal_event_field_end)) }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(location, { location = it }, label = { Text(stringResource(R.string.personal_event_field_location)) }, singleLine = true)
                OutlinedTextField(reminder, { reminder = it }, label = { Text(stringResource(R.string.personal_event_field_reminder)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = {
            try {
                require(title.isNotBlank()) { context.getString(R.string.personal_event_validation_title) }
                val day = DateFormatter.parseDate(date)
                val startAt = day.atTime(LocalTime.parse(PersianDigits.toAscii(start))).atZone(zone).toInstant().toEpochMilli()
                val endAt = day.atTime(LocalTime.parse(PersianDigits.toAscii(end))).atZone(zone).toInstant().toEpochMilli()
                require(endAt >= startAt) { context.getString(R.string.personal_event_validation_time_order) }
                val lead = reminder.takeIf { it.isNotBlank() }?.let { PersianDigits.toAscii(it).toInt() }
                require(lead == null || lead in 0..10080) { context.getString(R.string.personal_event_validation_reminder) }
                onSave(event.copy(title = title.trim(), description = description.ifBlank { null }, startsAtEpochMillis = startAt,
                    endsAtEpochMillis = endAt, location = location.ifBlank { null }, reminderMinutesBefore = lead,
                    updatedAtEpochMillis = maxOf(event.updatedAtEpochMillis, System.currentTimeMillis())))
            } catch (failure: Exception) { error = failure.message ?: context.getString(R.string.personal_event_validation_invalid) }
        }, modifier = Modifier.testTag("personal_event_save")) { Text(stringResource(R.string.personal_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.personal_cancel)) } },
    )
}

@Composable
private fun FinanceEditorDialog(
    transaction: FinanceTransaction,
    zone: ZoneId,
    localeTag: String,
    onDismiss: () -> Unit,
    onSave: (FinanceTransaction) -> Unit,
) {
    var kind by remember(transaction.id) { mutableStateOf(transaction.kind) }
    var amount by remember(transaction.id) { mutableStateOf(formatMinorForInput(transaction.amountMinor, transaction.currencyCode)) }
    var currency by remember(transaction.id) { mutableStateOf(transaction.currencyCode) }
    var category by remember(transaction.id) { mutableStateOf(transaction.category) }
    var date by remember(transaction.id) { mutableStateOf(DateFormatter.formatDate(java.time.Instant.ofEpochMilli(transaction.occurredAtEpochMillis).atZone(zone).toLocalDate(), localeTag)) }
    var note by remember(transaction.id) { mutableStateOf(transaction.note.orEmpty()) }
    var error by remember(transaction.id) { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.personal_finance_editor_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    FilterChip(selected = kind == FinanceKind.INCOME, onClick = { kind = FinanceKind.INCOME }, label = { Text(stringResource(R.string.personal_income)) })
                    FilterChip(selected = kind == FinanceKind.EXPENSE, onClick = { kind = FinanceKind.EXPENSE }, label = { Text(stringResource(R.string.personal_expense)) })
                }
                OutlinedTextField(
                    amount,
                    { amount = it },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    label = { Text(stringResource(R.string.personal_finance_field_amount)) },
                    singleLine = true,
                    modifier = Modifier.testTag("personal_finance_amount"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                OutlinedTextField(
                    currency,
                    { currency = it.uppercase(Locale.ROOT) },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    label = { Text(stringResource(R.string.personal_finance_field_currency)) },
                    singleLine = true,
                )
                OutlinedTextField(category, { category = it }, label = { Text(stringResource(R.string.personal_finance_field_category)) }, singleLine = true)
                OutlinedTextField(date, { date = it }, label = { Text(stringResource(R.string.personal_finance_field_date)) }, singleLine = true, modifier = Modifier.testTag("personal_finance_date"))
                OutlinedTextField(note, { note = it }, label = { Text(stringResource(R.string.personal_finance_field_note)) })
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = {
            try {
                val code = currency.trim().uppercase(Locale.ROOT)
                val digits = Currency.getInstance(code).defaultFractionDigits.coerceAtLeast(0)
                val normalizedAmount = PersianDigits.toAscii(amount.trim()).replace(',', '.').replace('٫', '.')
                val minor = BigDecimal(normalizedAmount).movePointRight(digits).longValueExact()
                require(minor > 0L && category.isNotBlank()) { context.getString(R.string.personal_finance_validation_amount_category) }
                val occurred = DateFormatter.parseDate(date).atStartOfDay(zone).toInstant().toEpochMilli()
                onSave(transaction.copy(kind = kind, amountMinor = minor, currencyCode = code, category = category.trim(),
                    occurredAtEpochMillis = occurred, note = note.ifBlank { null },
                    updatedAtEpochMillis = maxOf(transaction.updatedAtEpochMillis, System.currentTimeMillis())))
            } catch (failure: Exception) { error = failure.message ?: context.getString(R.string.personal_finance_validation_invalid) }
        }, modifier = Modifier.testTag("personal_finance_save")) { Text(stringResource(R.string.personal_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.personal_cancel)) } },
    )
}

private fun formatMinorForInput(amountMinor: Long, currencyCode: String): String = try {
    val digits = Currency.getInstance(currencyCode).defaultFractionDigits.coerceAtLeast(0)
    BigDecimal.valueOf(amountMinor, digits).stripTrailingZeros().toPlainString()
} catch (_: Exception) { amountMinor.toString() }
