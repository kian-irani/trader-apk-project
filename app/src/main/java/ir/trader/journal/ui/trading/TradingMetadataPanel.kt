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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import ir.trader.journal.R
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.domain.model.InstrumentMetadata
import ir.trader.journal.domain.model.SizingCapitalBasis
import ir.trader.journal.domain.model.TradingAccountMetadata
import ir.trader.journal.ui.theme.TraderSpacing
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.launch

@Composable
fun TradingMetadataPanel(
    accounts: List<TradingAccountMetadata>,
    instruments: List<InstrumentMetadata>,
    onSaveAccount: suspend (TradingAccountMetadata) -> Unit,
    onDeleteAccount: suspend (String) -> Unit,
    onSaveInstrument: suspend (InstrumentMetadata) -> Unit,
    onDeleteInstrument: suspend (String) -> Unit,
) {
    var showAccountEditor by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<TradingAccountMetadata?>(null) }
    var showInstrumentEditor by remember { mutableStateOf(false) }
    var editingInstrument by remember { mutableStateOf<InstrumentMetadata?>(null) }
    var deleteAccountTarget by remember { mutableStateOf<TradingAccountMetadata?>(null) }
    var deleteInstrumentTarget by remember { mutableStateOf<InstrumentMetadata?>(null) }
    val scope = rememberCoroutineScope()

    Card(modifier = Modifier.fillMaxWidth().testTag("trading_metadata_panel")) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Text(stringResource(R.string.trading_metadata_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.trading_metadata_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                Button(
                    onClick = { editingAccount = null; showAccountEditor = true },
                    modifier = Modifier.weight(1f).testTag("trading_metadata_add_account"),
                ) { Text(stringResource(R.string.trading_metadata_add_account)) }
                Button(
                    onClick = { editingInstrument = null; showInstrumentEditor = true },
                    modifier = Modifier.weight(1f).testTag("trading_metadata_add_instrument"),
                ) { Text(stringResource(R.string.trading_metadata_add_instrument)) }
            }

            Text(
                stringResource(R.string.trading_metadata_accounts_count, accounts.size),
                style = MaterialTheme.typography.labelLarge,
            )
            if (accounts.isEmpty()) {
                Text(
                    stringResource(R.string.trading_metadata_no_accounts),
                    modifier = Modifier.testTag("trading_metadata_accounts_empty"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                accounts.forEach { account ->
                    Column(
                        Modifier.fillMaxWidth().testTag("trading_metadata_account_${account.id}"),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        Text(
                            "${account.accountAlias} • ${account.currencyCode ?: "—"}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            stringResource(R.string.trading_metadata_source_value, account.sourceLabel),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            TextButton(
                                onClick = { editingAccount = account; showAccountEditor = true },
                                modifier = Modifier.testTag("trading_metadata_edit_account_${account.id}"),
                            ) { Text(stringResource(R.string.trading_metadata_edit)) }
                            TextButton(
                                onClick = { deleteAccountTarget = account },
                                modifier = Modifier.testTag("trading_metadata_delete_account_${account.id}"),
                            ) { Text(stringResource(R.string.trading_metadata_delete)) }
                        }
                    }
                }
            }

            Text(
                stringResource(R.string.trading_metadata_instruments_count, instruments.size),
                style = MaterialTheme.typography.labelLarge,
            )
            if (instruments.isEmpty()) {
                Text(
                    stringResource(R.string.trading_metadata_no_instruments),
                    modifier = Modifier.testTag("trading_metadata_instruments_empty"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                instruments.forEach { instrument ->
                    Column(
                        Modifier.fillMaxWidth().testTag("trading_metadata_instrument_${instrument.symbol}"),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        Text(instrument.symbol, style = MaterialTheme.typography.titleSmall)
                        Text(
                            stringResource(R.string.trading_metadata_source_value, instrument.sourceLabel),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            TextButton(
                                onClick = { editingInstrument = instrument; showInstrumentEditor = true },
                                modifier = Modifier.testTag("trading_metadata_edit_instrument_${instrument.symbol}"),
                            ) { Text(stringResource(R.string.trading_metadata_edit)) }
                            TextButton(
                                onClick = { deleteInstrumentTarget = instrument },
                                modifier = Modifier.testTag("trading_metadata_delete_instrument_${instrument.symbol}"),
                            ) { Text(stringResource(R.string.trading_metadata_delete)) }
                        }
                    }
                }
            }
        }
    }

    if (showAccountEditor) {
        AccountMetadataEditorDialog(
            initial = editingAccount,
            onDismiss = { showAccountEditor = false },
            onSave = onSaveAccount,
        )
    }
    if (showInstrumentEditor) {
        InstrumentMetadataEditorDialog(
            initial = editingInstrument,
            onDismiss = { showInstrumentEditor = false },
            onSave = onSaveInstrument,
        )
    }
    deleteAccountTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteAccountTarget = null },
            title = { Text(stringResource(R.string.trading_metadata_delete_account_title)) },
            text = { Text(stringResource(R.string.trading_metadata_delete_account_message, target.accountAlias)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch { runCatching { onDeleteAccount(target.accountAlias) } }
                        deleteAccountTarget = null
                    },
                    modifier = Modifier.testTag("trading_metadata_confirm_delete_account"),
                ) { Text(stringResource(R.string.trading_metadata_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteAccountTarget = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
    deleteInstrumentTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteInstrumentTarget = null },
            title = { Text(stringResource(R.string.trading_metadata_delete_instrument_title)) },
            text = { Text(stringResource(R.string.trading_metadata_delete_instrument_message, target.symbol)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch { runCatching { onDeleteInstrument(target.symbol) } }
                        deleteInstrumentTarget = null
                    },
                    modifier = Modifier.testTag("trading_metadata_confirm_delete_instrument"),
                ) { Text(stringResource(R.string.trading_metadata_delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteInstrumentTarget = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun AccountMetadataEditorDialog(
    initial: TradingAccountMetadata?,
    onDismiss: () -> Unit,
    onSave: suspend (TradingAccountMetadata) -> Unit,
) {
    var alias by remember(initial) { mutableStateOf(initial?.accountAlias.orEmpty()) }
    var currency by remember(initial) { mutableStateOf(initial?.currencyCode.orEmpty()) }
    var balance by remember(initial) { mutableStateOf(initial?.balance?.let(::displayMetadataNumber).orEmpty()) }
    var equity by remember(initial) { mutableStateOf(initial?.equity?.let(::displayMetadataNumber).orEmpty()) }
    var basis by remember(initial) { mutableStateOf(initial?.sizingCapitalBasis) }
    var riskPercent by remember(initial) { mutableStateOf(initial?.riskPercent?.let(::displayMetadataNumber).orEmpty()) }
    var source by remember(initial) { mutableStateOf(initial?.sourceLabel.orEmpty()) }
    var sourceConfirmed by remember(initial) { mutableStateOf(false) }
    var error by remember(initial) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val confirmationRequired = stringResource(R.string.trading_metadata_confirmation_required)
    val invalidCurrency = stringResource(R.string.trading_metadata_invalid_currency)
    val invalidValues = stringResource(R.string.trading_metadata_invalid_values)
    val saveFailed = stringResource(R.string.trading_metadata_save_failed)
    var saving by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("trading_account_metadata_editor"),
        title = { Text(stringResource(if (initial == null) R.string.trading_metadata_account_new else R.string.trading_metadata_account_edit)) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                OutlinedTextField(
                    value = alias,
                    onValueChange = { alias = it.take(64); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("trading_account_alias"),
                    label = { Text(stringResource(R.string.trading_metadata_account_alias)) },
                    supportingText = { Text(stringResource(R.string.trading_metadata_account_alias_help)) },
                    singleLine = true,
                    enabled = initial == null,
                )
                OutlinedTextField(
                    value = currency,
                    onValueChange = { currency = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("trading_account_currency"),
                    label = { Text(stringResource(R.string.trading_metadata_currency)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = balance,
                    onValueChange = { balance = it.take(24); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("trading_account_balance"),
                    label = { Text(stringResource(R.string.trading_metadata_balance)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = equity,
                    onValueChange = { equity = it.take(24); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("trading_account_equity"),
                    label = { Text(stringResource(R.string.trading_metadata_equity)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    singleLine = true,
                )
                Text(stringResource(R.string.trading_metadata_sizing_base), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    FilterChip(
                        selected = basis == null,
                        onClick = { basis = null; error = null },
                        label = { Text(stringResource(R.string.trading_metadata_not_selected)) },
                    )
                    FilterChip(
                        selected = basis == SizingCapitalBasis.BALANCE,
                        onClick = { basis = SizingCapitalBasis.BALANCE; error = null },
                        label = { Text(stringResource(R.string.trading_metadata_use_balance)) },
                        modifier = Modifier.testTag("trading_account_basis_balance"),
                    )
                    FilterChip(
                        selected = basis == SizingCapitalBasis.EQUITY,
                        onClick = { basis = SizingCapitalBasis.EQUITY; error = null },
                        label = { Text(stringResource(R.string.trading_metadata_use_equity)) },
                        modifier = Modifier.testTag("trading_account_basis_equity"),
                    )
                }
                OutlinedTextField(
                    value = riskPercent,
                    onValueChange = { riskPercent = it.take(12); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("trading_account_risk_percent"),
                    label = { Text(stringResource(R.string.trading_metadata_risk_percent)) },
                    supportingText = { Text(stringResource(R.string.trading_metadata_risk_percent_help)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it.take(120); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("trading_account_source"),
                    label = { Text(stringResource(R.string.trading_metadata_source)) },
                    supportingText = { Text(stringResource(R.string.trading_metadata_source_help)) },
                    minLines = 2,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = sourceConfirmed,
                        onCheckedChange = { sourceConfirmed = it; error = null },
                        modifier = Modifier.testTag("trading_account_source_confirmation"),
                    )
                    Text(stringResource(R.string.trading_metadata_confirm_source))
                }
                Text(
                    stringResource(R.string.trading_metadata_manual_only_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("trading_account_error")) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = {
                    try {
                        require(sourceConfirmed) { "confirm" }
                        val normalizedCurrency = TradingAccountMetadata.normalizeCurrency(currency)
                        require(currency.isBlank() || normalizedCurrency != null) { "currency" }
                        val now = System.currentTimeMillis()
                        val account = TradingAccountMetadata(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            accountAlias = alias.trim().replace(Regex("\\s+"), " "),
                            currencyCode = normalizedCurrency,
                            balance = parseOptionalMetadataNumber(balance),
                            equity = parseOptionalMetadataNumber(equity),
                            sizingCapitalBasis = basis,
                            riskPercent = parseOptionalMetadataNumber(riskPercent),
                            sourceLabel = source.trim(),
                            confirmedAtEpochMillis = now,
                            updatedAtEpochMillis = maxOf(now, initial?.confirmedAtEpochMillis ?: now),
                        )
                        scope.launch {
                            saving = true
                            runCatching { onSave(account) }
                                .onSuccess { onDismiss() }
                                .onFailure { error = saveFailed }
                            saving = false
                        }
                    } catch (failure: IllegalArgumentException) {
                        error = when (failure.message) {
                            "confirm" -> confirmationRequired
                            "currency" -> invalidCurrency
                            else -> invalidValues
                        }
                    }
                },
                modifier = Modifier.testTag("trading_account_save"),
            ) { Text(stringResource(R.string.trading_metadata_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun InstrumentMetadataEditorDialog(
    initial: InstrumentMetadata?,
    onDismiss: () -> Unit,
    onSave: suspend (InstrumentMetadata) -> Unit,
) {
    var symbol by remember(initial) { mutableStateOf(initial?.symbol.orEmpty()) }
    var contractSize by remember(initial) { mutableStateOf(initial?.contractSize?.let(::displayMetadataNumber).orEmpty()) }
    var tickSize by remember(initial) { mutableStateOf(initial?.tickSize?.let(::displayMetadataNumber).orEmpty()) }
    var tickValue by remember(initial) { mutableStateOf(initial?.tickValuePerLot?.let(::displayMetadataNumber).orEmpty()) }
    var tickCurrency by remember(initial) { mutableStateOf(initial?.tickValueCurrencyCode.orEmpty()) }
    var lotStep by remember(initial) { mutableStateOf(initial?.lotStep?.let(::displayMetadataNumber).orEmpty()) }
    var minimumLot by remember(initial) { mutableStateOf(initial?.minimumLot?.let(::displayMetadataNumber).orEmpty()) }
    var maximumLot by remember(initial) { mutableStateOf(initial?.maximumLot?.let(::displayMetadataNumber).orEmpty()) }
    var source by remember(initial) { mutableStateOf(initial?.sourceLabel.orEmpty()) }
    var sourceConfirmed by remember(initial) { mutableStateOf(false) }
    var error by remember(initial) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val confirmationRequired = stringResource(R.string.trading_metadata_confirmation_required)
    val invalidCurrency = stringResource(R.string.trading_metadata_invalid_currency)
    val invalidValues = stringResource(R.string.trading_metadata_invalid_values)
    val saveFailed = stringResource(R.string.trading_metadata_save_failed)
    var saving by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("trading_instrument_metadata_editor"),
        title = { Text(stringResource(if (initial == null) R.string.trading_metadata_instrument_new else R.string.trading_metadata_instrument_edit)) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                OutlinedTextField(
                    value = symbol,
                    onValueChange = { symbol = it.uppercase(Locale.ROOT).filter { ch -> ch.isLetterOrDigit() || ch in "._-" }.take(16); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("trading_instrument_symbol"),
                    label = { Text(stringResource(R.string.trading_metadata_symbol)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    singleLine = true,
                    enabled = initial == null,
                )
                MetadataNumberField("trading_instrument_contract_size", stringResource(R.string.trading_metadata_contract_size), contractSize, { contractSize = it; error = null })
                MetadataNumberField("trading_instrument_tick_size", stringResource(R.string.trading_metadata_tick_size), tickSize, { tickSize = it; error = null })
                MetadataNumberField("trading_instrument_tick_value", stringResource(R.string.trading_metadata_tick_value), tickValue, { tickValue = it; error = null })
                OutlinedTextField(
                    value = tickCurrency,
                    onValueChange = { tickCurrency = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("trading_instrument_tick_currency"),
                    label = { Text(stringResource(R.string.trading_metadata_tick_currency)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    singleLine = true,
                )
                MetadataNumberField("trading_instrument_lot_step", stringResource(R.string.trading_metadata_lot_step), lotStep, { lotStep = it; error = null })
                MetadataNumberField("trading_instrument_minimum_lot", stringResource(R.string.trading_metadata_minimum_lot), minimumLot, { minimumLot = it; error = null })
                MetadataNumberField("trading_instrument_maximum_lot", stringResource(R.string.trading_metadata_maximum_lot), maximumLot, { maximumLot = it; error = null })
                OutlinedTextField(
                    value = source,
                    onValueChange = { source = it.take(120); error = null },
                    modifier = Modifier.fillMaxWidth().testTag("trading_instrument_source"),
                    label = { Text(stringResource(R.string.trading_metadata_source)) },
                    supportingText = { Text(stringResource(R.string.trading_metadata_source_help)) },
                    minLines = 2,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = sourceConfirmed,
                        onCheckedChange = { sourceConfirmed = it; error = null },
                        modifier = Modifier.testTag("trading_instrument_source_confirmation"),
                    )
                    Text(stringResource(R.string.trading_metadata_confirm_source))
                }
                Text(
                    stringResource(R.string.trading_metadata_manual_only_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("trading_instrument_error")) }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !saving,
                onClick = {
                    try {
                        require(sourceConfirmed) { "confirm" }
                        val normalizedCurrency = TradingAccountMetadata.normalizeCurrency(tickCurrency)
                        require(tickCurrency.isBlank() || normalizedCurrency != null) { "currency" }
                        val now = System.currentTimeMillis()
                        val instrument = InstrumentMetadata(
                            symbol = symbol.trim().uppercase(Locale.ROOT),
                            contractSize = parseOptionalMetadataNumber(contractSize),
                            tickSize = parseOptionalMetadataNumber(tickSize),
                            tickValuePerLot = parseOptionalMetadataNumber(tickValue),
                            tickValueCurrencyCode = normalizedCurrency,
                            lotStep = parseOptionalMetadataNumber(lotStep),
                            minimumLot = parseOptionalMetadataNumber(minimumLot),
                            maximumLot = parseOptionalMetadataNumber(maximumLot),
                            sourceLabel = source.trim(),
                            confirmedAtEpochMillis = now,
                            updatedAtEpochMillis = maxOf(now, initial?.confirmedAtEpochMillis ?: now),
                        )
                        scope.launch {
                            saving = true
                            runCatching { onSave(instrument) }
                                .onSuccess { onDismiss() }
                                .onFailure { error = saveFailed }
                            saving = false
                        }
                    } catch (failure: IllegalArgumentException) {
                        error = when (failure.message) {
                            "confirm" -> confirmationRequired
                            "currency" -> invalidCurrency
                            else -> invalidValues
                        }
                    }
                },
                modifier = Modifier.testTag("trading_instrument_save"),
            ) { Text(stringResource(R.string.trading_metadata_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun MetadataNumberField(
    tag: String,
    label: String,
    value: String,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.take(24)) },
        modifier = Modifier.fillMaxWidth().testTag(tag),
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
        singleLine = true,
    )
}

private fun parseOptionalMetadataNumber(value: String): Double? {
    if (value.isBlank()) return null
    val normalized = PersianDigits.toAscii(value.trim())
        .replace('٫', '.')
        .replace("٬", "")
        .replace(',', '.')
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
        ?: throw IllegalArgumentException("Invalid positive number")
}

private fun displayMetadataNumber(value: Double): String =
    value.toBigDecimal().stripTrailingZeros().toPlainString()
