package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import ir.trader.journal.R
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.FieldPatch
import ir.trader.journal.domain.trading.TradeChecklist
import ir.trader.journal.domain.trading.TradeEdit
import ir.trader.journal.domain.trading.TradeEditField
import ir.trader.journal.domain.trading.TradeEditRecord
import ir.trader.journal.domain.trading.TradeNotesCodec
import ir.trader.journal.domain.trading.TradeRiskCalculator
import ir.trader.journal.ui.theme.TraderSpacing
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Currency
import java.util.Locale

@Composable
internal fun TradeClosedEditDialog(
    trade: TradeRecord,
    history: List<TradeEditRecord>,
    localeTag: String,
    timezoneId: String,
    isSaving: Boolean,
    saved: Boolean,
    feedback: String?,
    feedbackIsError: Boolean,
    onDismiss: () -> Unit,
    onSave: (TradeEdit) -> Unit,
) {
    var entry by remember(trade.id) { mutableStateOf(trade.entryPrice.toString()) }
    var stop by remember(trade.id) { mutableStateOf(trade.stopLoss?.toString().orEmpty()) }
    var initialStop by remember(trade.id) { mutableStateOf(trade.initialStopLoss?.toString().orEmpty()) }
    var target by remember(trade.id) { mutableStateOf(trade.takeProfit?.toString().orEmpty()) }
    var exit by remember(trade.id) { mutableStateOf(trade.exitPrice?.toString().orEmpty()) }
    var volume by remember(trade.id) { mutableStateOf(trade.volume?.toString().orEmpty()) }
    var profitLoss by remember(trade.id) { mutableStateOf(trade.profitLoss?.toString().orEmpty()) }
    var currency by remember(trade.id) { mutableStateOf(trade.profitCurrencyCode.orEmpty()) }
    val decodedNotes = remember(trade.id) { TradeNotesCodec.decode(trade.notes) }
    var notes by remember(trade.id) { mutableStateOf(decodedNotes.first) }
    var reason by remember(trade.id) { mutableStateOf("") }
    var validationError by remember(trade.id) { mutableStateOf<String?>(null) }

    val entryValue = parseTradeNumber(entry)
    val stopValue = parseOptionalTradeNumber(stop)
    val initialStopValue = parseOptionalTradeNumber(initialStop)
    val targetValue = parseOptionalTradeNumber(target)
    val exitValue = parseOptionalTradeNumber(exit)
    val volumeValue = parseOptionalTradeNumber(volume)
    val profitLossValue = parseOptionalTradeNumber(profitLoss)
    val normalizedCurrency = currency.trim().uppercase(Locale.ROOT).takeIf(String::isNotBlank)
    val currencyValid = normalizedCurrency == null ||
        runCatching { Currency.getInstance(normalizedCurrency) }.isSuccess
    val profitLossDependencyChanged =
        (entryValue != null && entryValue != trade.entryPrice) ||
            exitValue != trade.exitPrice ||
            volumeValue != trade.volume
    val profitLossUnchanged = profitLossValue == trade.profitLoss
    val invalidMessage = stringResource(R.string.trade_closed_edit_invalid)

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(stringResource(R.string.trade_closed_edit_title, trade.symbol)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                OutlinedTextField(
                    value = entry,
                    onValueChange = { entry = it; validationError = null },
                    label = { Text(stringResource(R.string.trade_closed_edit_entry)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_entry"),
                )
                OutlinedTextField(
                    value = stop,
                    onValueChange = { stop = it; validationError = null },
                    label = { Text(stringResource(R.string.trade_closed_edit_stop)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_stop"),
                )
                OutlinedTextField(
                    value = initialStop,
                    onValueChange = { initialStop = it; validationError = null },
                    label = { Text(stringResource(R.string.trade_closed_edit_initial_stop)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_initial_stop"),
                )
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it; validationError = null },
                    label = { Text(stringResource(R.string.trade_closed_edit_target)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_target"),
                )
                OutlinedTextField(
                    value = exit,
                    onValueChange = { exit = it; validationError = null },
                    label = { Text(stringResource(R.string.trade_closed_edit_exit)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_exit"),
                )
                OutlinedTextField(
                    value = volume,
                    onValueChange = { volume = it; validationError = null },
                    label = { Text(stringResource(R.string.trade_closed_edit_volume)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_volume"),
                )
                OutlinedTextField(
                    value = profitLoss,
                    onValueChange = { profitLoss = it; validationError = null },
                    label = { Text(stringResource(R.string.trade_closed_edit_pnl)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_pnl"),
                )
                OutlinedTextField(
                    value = currency,
                    onValueChange = { currency = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT); validationError = null },
                    label = { Text(stringResource(R.string.trade_closed_edit_currency)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_currency"),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it; validationError = null },
                    label = { Text(stringResource(R.string.trade_closed_edit_notes)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_notes"),
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(TradeEditRecord.MAX_REASON + 1); validationError = null },
                    label = { Text(stringResource(R.string.trade_closed_edit_reason)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_reason"),
                )
                if (profitLossDependencyChanged && profitLossUnchanged) {
                    Text(
                        stringResource(R.string.trade_closed_edit_pnl_warning),
                        color = MaterialTheme.colorScheme.tertiary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.testTag("trade_closed_edit_pnl_warning"),
                    )
                }
                validationError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("trade_closed_edit_validation"))
                }
                if (feedback != null) {
                    Text(
                        feedback,
                        color = if (feedbackIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("trade_closed_edit_feedback"),
                    )
                }
                Text(stringResource(R.string.trade_closed_edit_history_title), style = MaterialTheme.typography.titleSmall)
                if (history.isEmpty()) {
                    Text(stringResource(R.string.trade_closed_edit_history_empty), style = MaterialTheme.typography.bodySmall)
                } else {
                    history.sortedByDescending { it.revision }.forEach { record ->
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = TraderSpacing.xs).testTag("trade_edit_history_${record.revision}"),
                            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                        ) {
                            Text(
                                stringResource(R.string.trade_closed_edit_history_revision, record.revision),
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                stringResource(
                                    R.string.trade_closed_edit_history_time,
                                    formatTradeEditTimestamp(record.editedAtEpochMillis, localeTag, timezoneId),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            record.reason?.let { Text(stringResource(R.string.trade_closed_edit_history_reason, it), style = MaterialTheme.typography.bodySmall) }
                            record.changes.forEach { change ->
                                val label = stringResource(tradeEditFieldLabel(change.field))
                                val before = change.before ?: "—"
                                val after = change.after ?: "—"
                                Text(
                                    stringResource(R.string.trade_closed_edit_history_change, label, before, after),
                                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                                )
                                if (change.derived) {
                                    Text(stringResource(R.string.trade_closed_edit_derived), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (saved) {
                        onDismiss()
                        return@TextButton
                    }
                    val parsedEntry = entryValue
                    if (parsedEntry == null || !parsedEntry.isFinite() || parsedEntry <= 0.0 ||
                        !validOptionalPrice(stop, stopValue) ||
                        !validOptionalPrice(initialStop, initialStopValue) ||
                        !validOptionalPrice(target, targetValue) ||
                        !validOptionalPrice(exit, exitValue) ||
                        !validOptionalPrice(volume, volumeValue) ||
                        !validOptionalFinite(profitLoss, profitLossValue) ||
                        !currencyValid || reason.trim().length > TradeEditRecord.MAX_REASON
                    ) {
                        validationError = invalidMessage
                        return@TextButton
                    }
                    val notesPatch: FieldPatch<String?> = if (notes == decodedNotes.first) {
                        FieldPatch.Keep
                    } else {
                        val nextNotes = if (notes.isBlank() && decodedNotes.second == TradeChecklist()) {
                            null
                        } else {
                            TradeNotesCodec.encode(notes, decodedNotes.second)
                        }
                        FieldPatch.Set(nextNotes)
                    }
                    onSave(
                        TradeEdit(
                            entryPrice = if (parsedEntry == trade.entryPrice) FieldPatch.Keep else FieldPatch.Set(parsedEntry),
                            stopLoss = nullablePatch(stopValue, trade.stopLoss),
                            initialStopLoss = nullablePatch(initialStopValue, trade.initialStopLoss),
                            takeProfit = nullablePatch(targetValue, trade.takeProfit),
                            exitPrice = nullablePatch(exitValue, trade.exitPrice),
                            volume = nullablePatch(volumeValue, trade.volume),
                            profitLoss = nullablePatch(profitLossValue, trade.profitLoss),
                            profitCurrencyCode = if (normalizedCurrency == trade.profitCurrencyCode) FieldPatch.Keep else FieldPatch.Set(normalizedCurrency),
                            notes = notesPatch,
                            reason = reason.trim().takeIf(String::isNotEmpty),
                        ),
                    )
                },
                enabled = !isSaving,
                modifier = Modifier.testTag("trade_closed_edit_save"),
            ) {
                Text(
                    stringResource(if (saved) R.string.done else if (isSaving) R.string.saving else R.string.trade_closed_edit_save),
                )
            }
        },
        dismissButton = {
            if (!saved) {
                TextButton(onClick = onDismiss, enabled = !isSaving, modifier = Modifier.testTag("trade_closed_edit_cancel")) {
                    Text(stringResource(R.string.cancel))
                }
            }
        },
    )
}

@Composable
internal fun TradeManualMarkDialog(
    trade: TradeRecord,
    localeTag: String,
    timezoneId: String,
    isSaving: Boolean,
    saved: Boolean,
    feedback: String?,
    feedbackIsError: Boolean,
    onDismiss: () -> Unit,
    onSave: (Double?) -> Unit,
) {
    var price by remember(trade.id) { mutableStateOf(trade.manualMarkPrice?.toString().orEmpty()) }
    var validationError by remember(trade.id) { mutableStateOf<String?>(null) }
    val parsed = parseTradeNumber(price)
    val metrics = TradeRiskCalculator.calculate(trade)
    val riskAvailable = metrics.stopDistance != null
    val invalidMessage = stringResource(R.string.trade_manual_mark_invalid)

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(stringResource(R.string.trade_manual_mark_title, trade.symbol)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                Text(stringResource(R.string.trade_manual_mark_explainer), style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it; validationError = null },
                    label = { Text(stringResource(R.string.trade_manual_mark_input)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_manual_mark_price"),
                )
                if (!riskAvailable) {
                    Text(
                        stringResource(R.string.trade_manual_mark_no_risk),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("trade_manual_mark_no_risk"),
                    )
                }
                metrics.floatingR?.let {
                    Text(
                        stringResource(R.string.trade_manual_mark_current_r, formatTradeRatio(it)),
                        modifier = Modifier.testTag("trade_manual_mark_current_r"),
                    )
                }
                trade.manualMarkAtEpochMillis?.let {
                    Text(
                        stringResource(R.string.trade_manual_mark_time, formatTradeEditTimestamp(it, localeTag, timezoneId)),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                validationError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("trade_manual_mark_validation"))
                }
                feedback?.let {
                    Text(
                        it,
                        color = if (feedbackIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("trade_manual_mark_feedback"),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (saved) {
                        onDismiss()
                    } else if (parsed == null || !parsed.isFinite() || parsed <= 0.0) {
                        validationError = invalidMessage
                    } else {
                        onSave(parsed)
                    }
                },
                enabled = !isSaving && (saved || (riskAvailable && parsed != null && parsed.isFinite() && parsed > 0.0)),
                modifier = Modifier.testTag("trade_manual_mark_save"),
            ) {
                Text(stringResource(if (saved) R.string.done else if (isSaving) R.string.saving else R.string.trade_manual_mark_save))
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                if (trade.manualMarkPrice != null && !saved) {
                    TextButton(
                        onClick = { onSave(null) },
                        enabled = !isSaving,
                        modifier = Modifier.testTag("trade_manual_mark_clear"),
                    ) { Text(stringResource(R.string.trade_manual_mark_clear)) }
                }
                if (!saved) {
                    TextButton(onClick = onDismiss, enabled = !isSaving, modifier = Modifier.testTag("trade_manual_mark_cancel")) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            }
        },
    )
}

private fun parseTradeNumber(raw: String): Double? =
    PersianDigits.toAscii(raw.trim()).replace('\u066B', '.').toDoubleOrNull()

private fun parseOptionalTradeNumber(raw: String): Double? =
    raw.takeIf(String::isNotBlank)?.let(::parseTradeNumber)

private fun validOptionalPrice(raw: String, value: Double?): Boolean =
    raw.isBlank() || value != null && value.isFinite() && value > 0.0

private fun validOptionalFinite(raw: String, value: Double?): Boolean =
    raw.isBlank() || value != null && value.isFinite()

private fun nullablePatch(value: Double?, current: Double?): FieldPatch<Double?> =
    if (value == current) FieldPatch.Keep else FieldPatch.Set(value)

private fun tradeEditFieldLabel(field: TradeEditField): Int = when (field) {
    TradeEditField.ENTRY_PRICE -> R.string.trade_edit_field_entry
    TradeEditField.STOP_LOSS -> R.string.trade_edit_field_stop
    TradeEditField.INITIAL_STOP_LOSS -> R.string.trade_edit_field_initial_stop
    TradeEditField.TAKE_PROFIT -> R.string.trade_edit_field_target
    TradeEditField.EXIT_PRICE -> R.string.trade_edit_field_exit
    TradeEditField.VOLUME -> R.string.trade_edit_field_volume
    TradeEditField.OPENED_AT -> R.string.trade_edit_field_opened_at
    TradeEditField.CLOSED_AT -> R.string.trade_edit_field_closed_at
    TradeEditField.PROFIT_LOSS -> R.string.trade_edit_field_pnl
    TradeEditField.PROFIT_CURRENCY -> R.string.trade_edit_field_currency
    TradeEditField.NOTES -> R.string.trade_edit_field_notes
}

private fun formatTradeEditTimestamp(epochMillis: Long, localeTag: String, timezoneId: String): String =
    runCatching {
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)
            .withLocale(Locale.forLanguageTag(localeTag))
            .withZone(ZoneId.of(timezoneId))
            .format(Instant.ofEpochMilli(epochMillis))
    }.getOrElse { epochMillis.toString() }
