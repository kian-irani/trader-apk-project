package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import ir.trader.journal.R
import ir.trader.journal.domain.model.PositionSizingOutcome
import ir.trader.journal.domain.model.PositionSizingUnavailableReason
import ir.trader.journal.domain.model.PositionSizingCalculator
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.ui.theme.TraderSpacing
import java.util.Currency
import java.util.Locale
import java.util.UUID

@Composable
internal fun TradingMetadataSection(
    accounts: List<TradingAccountProfile>,
    instruments: List<TradingInstrumentProfile>,
    onSaveAccount: (TradingAccountProfile) -> Unit,
    onSaveInstrument: (TradingInstrumentProfile) -> Unit,
) {
    var selectedAccountId by remember { mutableStateOf<String?>(null) }
    val selectedAccount = accounts.firstOrNull { it.id == selectedAccountId && !it.isArchived }
    val accountInstruments = instruments.filter { it.accountId == selectedAccountId }
    var selectedInstrumentId by remember(selectedAccountId) { mutableStateOf<String?>(null) }
    val selectedInstrument = accountInstruments.firstOrNull { it.id == selectedInstrumentId }
    var accountEditorOpen by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<TradingAccountProfile?>(null) }
    var instrumentEditorOpen by remember { mutableStateOf(false) }
    var editingInstrument by remember { mutableStateOf<TradingInstrumentProfile?>(null) }
    var entry by remember { mutableStateOf("") }
    var stop by remember { mutableStateOf("") }
    var riskPercent by remember { mutableStateOf("") }
    var direction by remember { mutableStateOf(TradeDirection.BUY) }

    Card {
        Column(
            Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Text(stringResource(R.string.trading_metadata_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.trading_metadata_description), style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                Button(onClick = { editingAccount = null; accountEditorOpen = true }) {
                    Text(stringResource(R.string.trading_metadata_add_account))
                }
                if (selectedAccount != null) {
                    TextButton(onClick = { editingAccount = selectedAccount; accountEditorOpen = true }) {
                        Text(stringResource(R.string.trading_metadata_edit_account))
                    }
                }
            }
            if (accounts.isEmpty()) {
                Text(stringResource(R.string.trading_metadata_no_accounts), style = MaterialTheme.typography.bodySmall)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    accounts.filterNot { it.isArchived }.forEach { account ->
                        FilterChip(
                            selected = selectedAccountId == account.id,
                            onClick = { selectedAccountId = account.id; selectedInstrumentId = null },
                            label = {
                                Text(
                                    account.alias + " · " + (account.currencyCode
                                        ?: stringResource(R.string.report_currency_unknown)),
                                )
                            },
                        )
                    }
                }
            }
            selectedAccount?.let { account ->
                Text(
                    if (account.confirmedAtEpochMillis == null) {
                        stringResource(R.string.trading_metadata_unconfirmed)
                    } else {
                        stringResource(R.string.trading_metadata_confirmed)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    Button(onClick = { editingInstrument = null; instrumentEditorOpen = true }) {
                        Text(stringResource(R.string.trading_metadata_add_instrument))
                    }
                    if (selectedInstrument != null) {
                        TextButton(onClick = { editingInstrument = selectedInstrument; instrumentEditorOpen = true }) {
                            Text(stringResource(R.string.trading_metadata_edit_instrument))
                        }
                    }
                }
                if (accountInstruments.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        accountInstruments.forEach { instrument ->
                            FilterChip(
                                selected = selectedInstrumentId == instrument.id,
                                onClick = { selectedInstrumentId = instrument.id },
                                label = { Text(instrument.symbol) },
                            )
                        }
                    }
                } else {
                    Text(stringResource(R.string.trading_metadata_select_instrument), style = MaterialTheme.typography.bodySmall)
                }
            }

            Text(stringResource(R.string.trading_metadata_sizing_title), style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                FilterChip(
                    selected = direction == TradeDirection.BUY,
                    onClick = { direction = TradeDirection.BUY },
                    label = { Text(stringResource(R.string.trading_metadata_direction_buy)) },
                )
                FilterChip(
                    selected = direction == TradeDirection.SELL,
                    onClick = { direction = TradeDirection.SELL },
                    label = { Text(stringResource(R.string.trading_metadata_direction_sell)) },
                )
            }
            OutlinedTextField(
                value = entry,
                onValueChange = { entry = it },
                label = { Text(stringResource(R.string.trading_metadata_entry)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = stop,
                onValueChange = { stop = it },
                label = { Text(stringResource(R.string.trading_metadata_stop)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = riskPercent,
                onValueChange = { riskPercent = it },
                label = { Text(stringResource(R.string.trading_metadata_risk_percent)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
            )
            val outcome = PositionSizingCalculator.calculate(
                account = selectedAccount,
                instrument = selectedInstrument,
                direction = direction,
                entryPrice = entry.toDoubleOrNull(),
                stopLoss = stop.toDoubleOrNull(),
                riskPercent = riskPercent.toDoubleOrNull() ?: Double.NaN,
            )
            when (outcome) {
                is PositionSizingOutcome.Available -> {
                    Text(
                        stringResource(
                            R.string.trading_metadata_lots,
                            String.format(Locale.US, "%.8f", outcome.lots).trimEnd('0').trimEnd('.'),
                        ),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        stringResource(
                            R.string.trading_metadata_risk_amount,
                            String.format(Locale.US, "%.2f", outcome.riskAmount),
                            String.format(Locale.US, "%.2f", outcome.estimatedRiskAmount),
                            selectedAccount?.currencyCode.orEmpty(),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                is PositionSizingOutcome.Unavailable -> {
                    Text(
                        sizingUnavailableReason(outcome.reason),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (accountEditorOpen) {
        AccountMetadataDialog(
            initial = editingAccount,
            onDismiss = { accountEditorOpen = false; editingAccount = null },
            onSave = {
                onSaveAccount(it)
                selectedAccountId = it.id
                accountEditorOpen = false
                editingAccount = null
            },
        )
    }
    if (instrumentEditorOpen && selectedAccount != null) {
        InstrumentMetadataDialog(
            accountId = selectedAccount.id,
            initial = editingInstrument,
            onDismiss = { instrumentEditorOpen = false; editingInstrument = null },
            onSave = {
                onSaveInstrument(it)
                selectedInstrumentId = it.id
                instrumentEditorOpen = false
                editingInstrument = null
            },
        )
    }
}

@Composable
private fun AccountMetadataDialog(
    initial: TradingAccountProfile?,
    onDismiss: () -> Unit,
    onSave: (TradingAccountProfile) -> Unit,
) {
    var alias by remember(initial) { mutableStateOf(initial?.alias.orEmpty()) }
    var currency by remember(initial) { mutableStateOf(initial?.currencyCode.orEmpty()) }
    var balance by remember(initial) { mutableStateOf(initial?.balance?.toString().orEmpty()) }
    var equity by remember(initial) { mutableStateOf(initial?.equity?.toString().orEmpty()) }
    var confirmed by remember(initial) { mutableStateOf(initial?.confirmedAtEpochMillis != null) }
    var error by remember { mutableStateOf<String?>(null) }
    val invalid = stringResource(R.string.trading_metadata_invalid)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.trading_metadata_add_account else R.string.trading_metadata_edit_account)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(alias, { alias = it.take(64) }, label = { Text(stringResource(R.string.trading_metadata_account_name)) }, singleLine = true)
                OutlinedTextField(currency, { currency = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT) }, label = { Text(stringResource(R.string.trading_metadata_currency)) }, singleLine = true)
                OutlinedTextField(balance, { balance = it }, label = { Text(stringResource(R.string.trading_metadata_balance)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(equity, { equity = it }, label = { Text(stringResource(R.string.trading_metadata_equity)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = confirmed, onCheckedChange = { confirmed = it })
                    Text(stringResource(R.string.trading_metadata_confirm))
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                runCatching {
                    val normalizedAlias = alias.trim()
                    require(normalizedAlias.isNotBlank())
                    val normalizedCurrency = currency.trim().takeIf(String::isNotBlank)
                    require(normalizedCurrency == null || runCatching { Currency.getInstance(normalizedCurrency) }.isSuccess)
                    fun nullablePositive(value: String): Double? {
                        if (value.isBlank()) return null
                        return value.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
                            ?: throw IllegalArgumentException("invalid")
                    }
                    val now = System.currentTimeMillis()
                    TradingAccountProfile(
                        id = initial?.id ?: UUID.randomUUID().toString(),
                        alias = normalizedAlias,
                        currencyCode = normalizedCurrency,
                        balance = nullablePositive(balance),
                        equity = nullablePositive(equity),
                        source = TradingAccountProfile.USER_ENTERED_SOURCE,
                        confirmedAtEpochMillis = if (confirmed) now else null,
                        isArchived = initial?.isArchived ?: false,
                        createdAtEpochMillis = initial?.createdAtEpochMillis ?: now,
                        updatedAtEpochMillis = now,
                    )
                }.onSuccess(onSave).onFailure { error = invalid }
            }) { Text(stringResource(R.string.trading_metadata_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun InstrumentMetadataDialog(
    accountId: String,
    initial: TradingInstrumentProfile?,
    onDismiss: () -> Unit,
    onSave: (TradingInstrumentProfile) -> Unit,
) {
    var symbol by remember(initial) { mutableStateOf(initial?.symbol ?: "") }
    var contractSize by remember(initial) { mutableStateOf(initial?.contractSize?.toString().orEmpty()) }
    var tickSize by remember(initial) { mutableStateOf(initial?.tickSize?.toString().orEmpty()) }
    var tickValue by remember(initial) { mutableStateOf(initial?.tickValue?.toString().orEmpty()) }
    var tickCurrency by remember(initial) { mutableStateOf(initial?.tickValueCurrencyCode.orEmpty()) }
    var lotStep by remember(initial) { mutableStateOf(initial?.lotStep?.toString().orEmpty()) }
    var minimumLot by remember(initial) { mutableStateOf(initial?.minimumLot?.toString().orEmpty()) }
    var maximumLot by remember(initial) { mutableStateOf(initial?.maximumLot?.toString().orEmpty()) }
    var confirmed by remember(initial) { mutableStateOf(initial?.confirmedAtEpochMillis != null) }
    var error by remember { mutableStateOf<String?>(null) }
    val invalid = stringResource(R.string.trading_metadata_invalid)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.trading_metadata_add_instrument else R.string.trading_metadata_edit_instrument)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm), modifier = Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState())) {
                OutlinedTextField(symbol, { symbol = it.filter { char -> char.isLetterOrDigit() || char in "._-" }.uppercase(Locale.ROOT).take(16) }, label = { Text(stringResource(R.string.trading_metadata_symbol)) }, singleLine = true)
                OutlinedTextField(contractSize, { contractSize = it }, label = { Text(stringResource(R.string.trading_metadata_contract_size)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(tickSize, { tickSize = it }, label = { Text(stringResource(R.string.trading_metadata_tick_size)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(tickValue, { tickValue = it }, label = { Text(stringResource(R.string.trading_metadata_tick_value)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(tickCurrency, { tickCurrency = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT) }, label = { Text(stringResource(R.string.trading_metadata_tick_currency)) }, singleLine = true)
                OutlinedTextField(lotStep, { lotStep = it }, label = { Text(stringResource(R.string.trading_metadata_lot_step)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(minimumLot, { minimumLot = it }, label = { Text(stringResource(R.string.trading_metadata_minimum_lot)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(maximumLot, { maximumLot = it }, label = { Text(stringResource(R.string.trading_metadata_maximum_lot)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = confirmed, onCheckedChange = { confirmed = it })
                    Text(stringResource(R.string.trading_metadata_confirm))
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                runCatching {
                    val normalizedSymbol = symbol.trim().uppercase(Locale.ROOT)
                    require(normalizedSymbol.matches(Regex("[A-Z0-9._-]{1,16}")))
                    val normalizedCurrency = tickCurrency.trim().takeIf(String::isNotBlank)
                    require(normalizedCurrency == null || runCatching { Currency.getInstance(normalizedCurrency) }.isSuccess)
                    fun nullablePositive(value: String): Double? {
                        if (value.isBlank()) return null
                        return value.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0.0 }
                            ?: throw IllegalArgumentException("invalid")
                    }
                    val min = nullablePositive(minimumLot)
                    val max = nullablePositive(maximumLot)
                    require(min == null || max == null || min <= max)
                    val now = System.currentTimeMillis()
                    TradingInstrumentProfile(
                        id = initial?.id ?: UUID.randomUUID().toString(),
                        accountId = accountId,
                        symbol = normalizedSymbol,
                        contractSize = nullablePositive(contractSize),
                        tickSize = nullablePositive(tickSize),
                        tickValue = nullablePositive(tickValue),
                        tickValueCurrencyCode = normalizedCurrency,
                        lotStep = nullablePositive(lotStep),
                        minimumLot = min,
                        maximumLot = max,
                        source = TradingAccountProfile.USER_ENTERED_SOURCE,
                        confirmedAtEpochMillis = if (confirmed) now else null,
                        createdAtEpochMillis = initial?.createdAtEpochMillis ?: now,
                        updatedAtEpochMillis = now,
                    )
                }.onSuccess(onSave).onFailure { error = invalid }
            }) { Text(stringResource(R.string.trading_metadata_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun sizingUnavailableReason(reason: PositionSizingUnavailableReason): String =
    stringResource(
        when (reason) {
            PositionSizingUnavailableReason.ACCOUNT_NOT_SELECTED -> R.string.trading_metadata_unavailable_account
            PositionSizingUnavailableReason.INSTRUMENT_NOT_SELECTED -> R.string.trading_metadata_unavailable_instrument
            PositionSizingUnavailableReason.ACCOUNT_INSTRUMENT_MISMATCH -> R.string.trading_metadata_unavailable_mismatch
            PositionSizingUnavailableReason.UNCONFIRMED_METADATA -> R.string.trading_metadata_unavailable_unconfirmed
            PositionSizingUnavailableReason.MISSING_ACCOUNT_CAPITAL -> R.string.trading_metadata_unavailable_capital
            PositionSizingUnavailableReason.MISSING_ACCOUNT_CURRENCY -> R.string.trading_metadata_unavailable_currency
            PositionSizingUnavailableReason.MISSING_INSTRUMENT_METADATA -> R.string.trading_metadata_unavailable_contract
            PositionSizingUnavailableReason.CURRENCY_MISMATCH -> R.string.trading_metadata_unavailable_currency_mismatch
            PositionSizingUnavailableReason.INVALID_RISK_PERCENT -> R.string.trading_metadata_unavailable_risk
            PositionSizingUnavailableReason.INVALID_ENTRY_OR_STOP -> R.string.trading_metadata_unavailable_prices
            PositionSizingUnavailableReason.BELOW_MINIMUM_LOT -> R.string.trading_metadata_unavailable_below_min
            PositionSizingUnavailableReason.ABOVE_MAXIMUM_LOT -> R.string.trading_metadata_unavailable_above_max
        },
    )
