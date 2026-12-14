package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import ir.trader.journal.R
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradingProfileValidator
import ir.trader.journal.domain.trading.OfflinePositionSizer
import ir.trader.journal.domain.trading.OfflinePositionSizingResult
import ir.trader.journal.ui.theme.TraderSpacing
import java.util.Currency
import java.util.Locale
import java.util.UUID

@Composable
internal fun TradingProfilesSection(
    trades: List<TradeRecord>,
    accounts: List<TradingAccountProfile>,
    instruments: List<TradingInstrumentProfile>,
    onSaveAccount: (TradingAccountProfile) -> Unit,
    onArchiveAccount: (String) -> Unit,
    onSaveInstrument: (TradingInstrumentProfile) -> Unit,
    onArchiveInstrument: (String) -> Unit,
) {
    var editingAccount by remember { mutableStateOf<TradingAccountProfile?>(null) }
    var editingInstrument by remember { mutableStateOf<TradingInstrumentProfile?>(null) }
    var accountDialogVisible by remember { mutableStateOf(false) }
    var instrumentDialogVisible by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth().testTag("trading_profiles_section")) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Text(stringResource(R.string.trading_profiles_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.trading_profiles_summary), style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                TextButton(
                    onClick = { editingAccount = null; accountDialogVisible = true },
                    modifier = Modifier.testTag("trading_profile_add_account"),
                ) { Text(stringResource(R.string.trading_profile_add_account)) }
                TextButton(
                    onClick = { editingInstrument = null; instrumentDialogVisible = true },
                    modifier = Modifier.testTag("trading_profile_add_instrument"),
                ) { Text(stringResource(R.string.trading_profile_add_instrument)) }
            }
            Text(stringResource(R.string.trading_profile_accounts_title), style = MaterialTheme.typography.titleSmall)
            if (accounts.isEmpty()) {
                Text(stringResource(R.string.trading_profiles_empty_accounts), style = MaterialTheme.typography.bodySmall)
            } else {
                accounts.forEach { profile ->
                    Column(
                        modifier = Modifier.fillMaxWidth().testTag("trading_account_profile_${profile.id}"),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        Text("${profile.name} · ${profile.currencyCode}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            stringResource(
                                if (profile.isArchived) R.string.trading_profile_archived
                                else if (profile.isConfirmed) R.string.trading_profile_confirmed
                                else R.string.trading_profile_draft,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (profile.isConfirmed && !profile.isArchived) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            stringResource(
                                R.string.trading_profile_account_values,
                                profile.balance?.let(::formatProfileNumber) ?: "—",
                                profile.equity?.let(::formatProfileNumber) ?: "—",
                                profile.riskPercent?.let(::formatProfileNumber) ?: "—",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            if (!profile.isArchived) {
                                TextButton(onClick = { editingAccount = profile; accountDialogVisible = true }) {
                                    Text(stringResource(R.string.trade_edit_action))
                                }
                                TextButton(
                                    onClick = { onArchiveAccount(profile.id) },
                                    modifier = Modifier.testTag("trading_account_archive_${profile.id}"),
                                ) { Text(stringResource(R.string.trading_profile_archive)) }
                            }
                        }
                    }
                }
            }
            Text(stringResource(R.string.trading_profile_instruments_title), style = MaterialTheme.typography.titleSmall)
            if (instruments.isEmpty()) {
                Text(stringResource(R.string.trading_profiles_empty_instruments), style = MaterialTheme.typography.bodySmall)
            } else {
                instruments.forEach { profile ->
                    Column(
                        modifier = Modifier.fillMaxWidth().testTag("trading_instrument_profile_${profile.id}"),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        Text(profile.symbol, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            stringResource(
                                if (profile.isArchived) R.string.trading_profile_archived
                                else if (profile.isConfirmed) R.string.trading_profile_confirmed
                                else R.string.trading_profile_draft,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (profile.isConfirmed && !profile.isArchived) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            stringResource(
                                R.string.trading_profile_instrument_values,
                                profile.tickSize?.let(::formatProfileNumber) ?: "—",
                                profile.tickValuePerLot?.let(::formatProfileNumber) ?: "—",
                                profile.tickValueCurrencyCode ?: "—",
                                profile.volumeStep?.let(::formatProfileNumber) ?: "—",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (!profile.isArchived) {
                            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                                TextButton(onClick = { editingInstrument = profile; instrumentDialogVisible = true }) {
                                    Text(stringResource(R.string.trade_edit_action))
                                }
                                TextButton(
                                    onClick = { onArchiveInstrument(profile.id) },
                                    modifier = Modifier.testTag("trading_instrument_archive_${profile.id}"),
                                ) { Text(stringResource(R.string.trading_profile_archive)) }
                            }
                        }
                    }
                }
            }
            val accountById = accounts.associateBy { it.id }
            val instrumentById = instruments.associateBy { it.id }
            val linkedOpenTrades = trades.filter {
                it.closedAtEpochMillis == null && it.exitPrice == null &&
                    it.accountProfileId != null && it.instrumentProfileId != null
            }
            if (linkedOpenTrades.isNotEmpty()) {
                Text(stringResource(R.string.trading_profile_sizing_title), style = MaterialTheme.typography.titleSmall)
                linkedOpenTrades.forEach { trade ->
                    val account = accountById[trade.accountProfileId]
                    val instrument = instrumentById[trade.instrumentProfileId]
                    val result = if (account != null && instrument != null) {
                        OfflinePositionSizer.calculate(
                            account = account,
                            instrument = instrument,
                            direction = trade.direction,
                            entryPrice = trade.entryPrice,
                            stopLoss = trade.stopLoss,
                        )
                    } else {
                        OfflinePositionSizingResult.Unavailable(
                            ir.trader.journal.domain.trading.PositionSizingUnavailableReason.ACCOUNT_PROFILE_INVALID,
                        )
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().testTag("trading_size_${trade.id}"),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        Text(trade.symbol, style = MaterialTheme.typography.labelLarge)
                        when (result) {
                            is OfflinePositionSizingResult.Available -> Text(
                                stringResource(
                                    R.string.trading_profile_sizing_result,
                                    formatProfileNumber(result.volume),
                                    formatProfileNumber(result.riskAmount),
                                    result.currencyCode,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            is OfflinePositionSizingResult.Unavailable -> Text(
                                stringResource(R.string.trading_profile_sizing_unavailable),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }

    if (accountDialogVisible) {
        TradingAccountProfileDialog(
            initial = editingAccount,
            onDismiss = { accountDialogVisible = false; editingAccount = null },
            onSave = { profile ->
                onSaveAccount(profile)
                accountDialogVisible = false
                editingAccount = null
            },
        )
    }
    if (instrumentDialogVisible) {
        TradingInstrumentProfileDialog(
            initial = editingInstrument,
            onDismiss = { instrumentDialogVisible = false; editingInstrument = null },
            onSave = { profile ->
                onSaveInstrument(profile)
                instrumentDialogVisible = false
                editingInstrument = null
            },
        )
    }
}

@Composable
private fun TradingAccountProfileDialog(
    initial: TradingAccountProfile?,
    onDismiss: () -> Unit,
    onSave: (TradingAccountProfile) -> Unit,
) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var currency by remember(initial?.id) { mutableStateOf(initial?.currencyCode ?: "USD") }
    var balance by remember(initial?.id) { mutableStateOf(initial?.balance?.toString().orEmpty()) }
    var equity by remember(initial?.id) { mutableStateOf(initial?.equity?.toString().orEmpty()) }
    var basis by remember(initial?.id) { mutableStateOf(initial?.riskBasis) }
    var riskPercent by remember(initial?.id) { mutableStateOf(initial?.riskPercent?.toString().orEmpty()) }
    val normalizedCurrency = currency.trim().uppercase(Locale.ROOT)
    val balanceValue = parseProfileNumber(balance)
    val equityValue = parseProfileNumber(equity)
    val riskValue = parseProfileNumber(riskPercent)
    val currencyValid = runCatching { Currency.getInstance(normalizedCurrency) }.isSuccess
    val selectedCapital = when (basis) {
        AccountRiskBasis.BALANCE -> balanceValue
        AccountRiskBasis.EQUITY -> equityValue
        else -> null
    }
    val canConfirm = name.trim().isNotEmpty() && currencyValid &&
        selectedCapital != null && selectedCapital.isFinite() && selectedCapital > 0.0 &&
        riskValue != null && riskValue.isFinite() && riskValue in 0.01..100.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.trading_profile_account_editor_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                OutlinedTextField(name, { name = it.take(64) }, label = { Text(stringResource(R.string.trading_profile_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("trading_account_name"))
                OutlinedTextField(currency, { currency = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT) }, label = { Text(stringResource(R.string.trading_profile_currency)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trading_account_currency"))
                OutlinedTextField(balance, { balance = it }, label = { Text(stringResource(R.string.trading_profile_balance)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trading_account_balance"))
                OutlinedTextField(equity, { equity = it }, label = { Text(stringResource(R.string.trading_profile_equity)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trading_account_equity"))
                Text(stringResource(R.string.trading_profile_risk_basis), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    FilterChip(selected = basis == AccountRiskBasis.BALANCE, onClick = { basis = AccountRiskBasis.BALANCE }, label = { Text(stringResource(R.string.trading_profile_balance)) }, modifier = Modifier.testTag("trading_risk_basis_balance"))
                    FilterChip(selected = basis == AccountRiskBasis.EQUITY, onClick = { basis = AccountRiskBasis.EQUITY }, label = { Text(stringResource(R.string.trading_profile_equity)) }, modifier = Modifier.testTag("trading_risk_basis_equity"))
                }
                OutlinedTextField(riskPercent, { riskPercent = it }, label = { Text(stringResource(R.string.trading_profile_risk_percent)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trading_account_risk_percent"))
                Text(stringResource(R.string.trading_profile_manual_entry_notice), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                TextButton(
                    onClick = {
                        val now = System.currentTimeMillis()
                        runCatching {
                            TradingAccountProfile(
                                id = initial?.id ?: UUID.randomUUID().toString(),
                                name = name.trim(),
                                currencyCode = normalizedCurrency,
                                balance = balanceValue,
                                equity = equityValue,
                                riskBasis = basis,
                                riskPercent = riskValue,
                                confirmedAtEpochMillis = null,
                                archivedAtEpochMillis = null,
                                createdAtEpochMillis = initial?.createdAtEpochMillis ?: now,
                                updatedAtEpochMillis = maxOf(now, initial?.updatedAtEpochMillis ?: now),
                            )
                        }.onSuccess(onSave)
                    },
                    enabled = name.trim().isNotEmpty() && currencyValid,
                ) { Text(stringResource(R.string.trading_profile_save_draft)) }
                TextButton(
                    onClick = {
                        val now = System.currentTimeMillis()
                        runCatching {
                            TradingAccountProfile(
                                id = initial?.id ?: UUID.randomUUID().toString(),
                                name = name.trim(),
                                currencyCode = normalizedCurrency,
                                balance = balanceValue,
                                equity = equityValue,
                                riskBasis = basis,
                                riskPercent = riskValue,
                                confirmedAtEpochMillis = now,
                                archivedAtEpochMillis = null,
                                createdAtEpochMillis = initial?.createdAtEpochMillis ?: now,
                                updatedAtEpochMillis = maxOf(now, initial?.updatedAtEpochMillis ?: now),
                            )
                        }.onSuccess(onSave)
                    },
                    enabled = canConfirm,
                    modifier = Modifier.testTag("trading_account_confirm"),
                ) { Text(stringResource(R.string.trading_profile_confirm)) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun TradingInstrumentProfileDialog(
    initial: TradingInstrumentProfile?,
    onDismiss: () -> Unit,
    onSave: (TradingInstrumentProfile) -> Unit,
) {
    var symbol by remember(initial?.id) { mutableStateOf(initial?.symbol.orEmpty()) }
    var contractSize by remember(initial?.id) { mutableStateOf(initial?.contractSize?.toString().orEmpty()) }
    var tickSize by remember(initial?.id) { mutableStateOf(initial?.tickSize?.toString().orEmpty()) }
    var tickValue by remember(initial?.id) { mutableStateOf(initial?.tickValuePerLot?.toString().orEmpty()) }
    var tickCurrency by remember(initial?.id) { mutableStateOf(initial?.tickValueCurrencyCode ?: "USD") }
    var minimum by remember(initial?.id) { mutableStateOf(initial?.minimumVolume?.toString().orEmpty()) }
    var maximum by remember(initial?.id) { mutableStateOf(initial?.maximumVolume?.toString().orEmpty()) }
    var step by remember(initial?.id) { mutableStateOf(initial?.volumeStep?.toString().orEmpty()) }
    val normalizedSymbol = symbol.trim().uppercase(Locale.ROOT)
    val normalizedCurrency = tickCurrency.trim().uppercase(Locale.ROOT)
    val contract = parseProfileNumber(contractSize)
    val tick = parseProfileNumber(tickSize)
    val value = parseProfileNumber(tickValue)
    val min = parseProfileNumber(minimum)
    val max = parseProfileNumber(maximum)
    val volumeStep = parseProfileNumber(step)
    val currencyValid = runCatching { Currency.getInstance(normalizedCurrency) }.isSuccess
    val canConfirm = normalizedSymbol.matches(Regex("[A-Z0-9._-]{1,16}")) &&
        listOf(contract, tick, value, min, max, volumeStep).all { it != null && it.isFinite() && it > 0.0 } &&
        currencyValid && min!! <= max!!

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.trading_profile_instrument_editor_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                OutlinedTextField(symbol, { symbol = it.uppercase(Locale.ROOT).filter { c -> c.isLetterOrDigit() || c in "._-" }.take(16) }, label = { Text(stringResource(R.string.trading_profile_symbol)) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("trading_instrument_symbol"))
                OutlinedTextField(contractSize, { contractSize = it }, label = { Text(stringResource(R.string.trading_profile_contract_size)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(tickSize, { tickSize = it }, label = { Text(stringResource(R.string.trading_profile_tick_size)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(tickValue, { tickValue = it }, label = { Text(stringResource(R.string.trading_profile_tick_value)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(tickCurrency, { tickCurrency = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT) }, label = { Text(stringResource(R.string.trading_profile_tick_currency)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(minimum, { minimum = it }, label = { Text(stringResource(R.string.trading_profile_min_volume)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(maximum, { maximum = it }, label = { Text(stringResource(R.string.trading_profile_max_volume)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(step, { step = it }, label = { Text(stringResource(R.string.trading_profile_volume_step)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                Text(stringResource(R.string.trading_profile_manual_entry_notice), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                TextButton(
                    onClick = {
                        val now = System.currentTimeMillis()
                        runCatching {
                            TradingInstrumentProfile(
                                id = initial?.id ?: UUID.randomUUID().toString(),
                                symbol = normalizedSymbol,
                                contractSize = contract,
                                tickSize = tick,
                                tickValuePerLot = value,
                                tickValueCurrencyCode = normalizedCurrency,
                                minimumVolume = min,
                                maximumVolume = max,
                                volumeStep = volumeStep,
                                confirmedAtEpochMillis = null,
                                archivedAtEpochMillis = null,
                                createdAtEpochMillis = initial?.createdAtEpochMillis ?: now,
                                updatedAtEpochMillis = maxOf(now, initial?.updatedAtEpochMillis ?: now),
                            )
                        }.onSuccess(onSave)
                    },
                    enabled = normalizedSymbol.matches(Regex("[A-Z0-9._-]{1,16}")) && currencyValid,
                ) { Text(stringResource(R.string.trading_profile_save_draft)) }
                TextButton(
                    onClick = {
                        val now = System.currentTimeMillis()
                        runCatching {
                            TradingInstrumentProfile(
                                id = initial?.id ?: UUID.randomUUID().toString(),
                                symbol = normalizedSymbol,
                                contractSize = contract,
                                tickSize = tick,
                                tickValuePerLot = value,
                                tickValueCurrencyCode = normalizedCurrency,
                                minimumVolume = min,
                                maximumVolume = max,
                                volumeStep = volumeStep,
                                confirmedAtEpochMillis = now,
                                archivedAtEpochMillis = null,
                                createdAtEpochMillis = initial?.createdAtEpochMillis ?: now,
                                updatedAtEpochMillis = maxOf(now, initial?.updatedAtEpochMillis ?: now),
                            )
                        }.onSuccess(onSave)
                    },
                    enabled = canConfirm,
                    modifier = Modifier.testTag("trading_instrument_confirm"),
                ) { Text(stringResource(R.string.trading_profile_confirm)) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

private fun parseProfileNumber(raw: String): Double? =
    raw.takeIf(String::isNotBlank)?.let { PersianDigits.toAscii(it.trim()).replace('\u066B', '.').toDoubleOrNull() }

private fun formatProfileNumber(value: Double): String = String.format(Locale.ROOT, "%.2f", value).trimEnd('0').trimEnd('.')
