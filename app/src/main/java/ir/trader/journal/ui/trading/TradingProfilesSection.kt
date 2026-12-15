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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import ir.trader.journal.R
import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradingProfileProvenance
import ir.trader.journal.domain.model.TradingProfileValidator
import ir.trader.journal.ui.theme.TraderSpacing
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
internal fun TradingProfilesSection(
    accounts: List<TradingAccountProfile>?,
    instruments: List<TradingInstrumentProfile>?,
    onSaveAccount: suspend (TradingAccountProfile) -> Unit,
    onArchiveAccount: suspend (String) -> Boolean,
    onSaveInstrument: suspend (TradingInstrumentProfile) -> Unit,
    onArchiveInstrument: suspend (String) -> Boolean,
) {
    var accountEditorVisible by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<TradingAccountProfile?>(null) }
    var instrumentEditorVisible by remember { mutableStateOf(false) }
    var editingInstrument by remember { mutableStateOf<TradingInstrumentProfile?>(null) }
    var archiveTarget by remember { mutableStateOf<ProfileArchiveTarget?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var operationFailed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val saveFailure = stringResource(R.string.trading_profile_save_failed)
    val archiveFailure = stringResource(R.string.trading_profile_archive_failed)

    fun submitAccount(profile: TradingAccountProfile) {
        scope.launch {
            isSaving = true
            operationFailed = false
            try {
                onSaveAccount(profile)
                accountEditorVisible = false
            } catch (_: Exception) {
                operationFailed = true
            } finally {
                isSaving = false
            }
        }
    }

    fun submitInstrument(profile: TradingInstrumentProfile) {
        scope.launch {
            isSaving = true
            operationFailed = false
            try {
                onSaveInstrument(profile)
                instrumentEditorVisible = false
            } catch (_: Exception) {
                operationFailed = true
            } finally {
                isSaving = false
            }
        }
    }

    Card(Modifier.fillMaxWidth().testTag("trading_profiles_section")) {
        Column(
            Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
        ) {
            Text(stringResource(R.string.trading_profiles_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.trading_profiles_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (accounts == null || instruments == null) {
                Text(stringResource(R.string.trading_profiles_loading), modifier = Modifier.testTag("trading_profiles_loading"))
            } else {
                val activeAccounts = accounts.filterNot { it.isArchived }
                val activeInstruments = instruments.filterNot { it.isArchived }
                Text(stringResource(R.string.trading_profiles_accounts_title), style = MaterialTheme.typography.titleSmall)
                activeAccounts.forEach { profile ->
                    ProfileSummaryRow(
                        title = profile.name,
                        detail = profile.currencyCode,
                        confirmed = profile.isConfirmed,
                        editTag = "trading_profile_edit_account_${profile.id}",
                        archiveTag = "trading_profile_archive_account_${profile.id}",
                        onEdit = {
                            editingAccount = profile
                            accountEditorVisible = true
                            operationFailed = false
                        },
                        onArchive = {
                            archiveTarget = ProfileArchiveTarget(profile.id, profile.name, isAccount = true)
                            operationFailed = false
                        },
                    )
                }
                if (activeAccounts.isEmpty()) {
                    Text(stringResource(R.string.trading_profiles_no_accounts), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(
                    onClick = {
                        editingAccount = null
                        operationFailed = false
                        accountEditorVisible = true
                    },
                    modifier = Modifier.testTag("trading_profiles_add_account"),
                ) { Text(stringResource(R.string.trading_profiles_add_account)) }

                Text(stringResource(R.string.trading_profiles_instruments_title), style = MaterialTheme.typography.titleSmall)
                activeInstruments.forEach { profile ->
                    ProfileSummaryRow(
                        title = profile.symbol,
                        detail = profile.tickValueCurrencyCode.orEmpty(),
                        confirmed = profile.isConfirmed,
                        editTag = "trading_profile_edit_instrument_${profile.id}",
                        archiveTag = "trading_profile_archive_instrument_${profile.id}",
                        onEdit = {
                            editingInstrument = profile
                            instrumentEditorVisible = true
                            operationFailed = false
                        },
                        onArchive = {
                            archiveTarget = ProfileArchiveTarget(profile.id, profile.symbol, isAccount = false)
                            operationFailed = false
                        },
                    )
                }
                if (activeInstruments.isEmpty()) {
                    Text(stringResource(R.string.trading_profiles_no_instruments), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(
                    onClick = {
                        editingInstrument = null
                        operationFailed = false
                        instrumentEditorVisible = true
                    },
                    modifier = Modifier.testTag("trading_profiles_add_instrument"),
                ) { Text(stringResource(R.string.trading_profiles_add_instrument)) }
            }

            if (operationFailed) {
                Text(
                    if (archiveTarget == null) saveFailure else archiveFailure,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("trading_profiles_operation_error"),
                )
            }
        }
    }

    if (accountEditorVisible) {
        AccountProfileDialog(
            initial = editingAccount,
            isSaving = isSaving,
            saveFailed = operationFailed,
            onDismiss = { if (!isSaving) accountEditorVisible = false },
            onSave = ::submitAccount,
        )
    }
    if (instrumentEditorVisible) {
        InstrumentProfileDialog(
            initial = editingInstrument,
            isSaving = isSaving,
            saveFailed = operationFailed,
            onDismiss = { if (!isSaving) instrumentEditorVisible = false },
            onSave = ::submitInstrument,
        )
    }
    archiveTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { if (!isSaving) archiveTarget = null },
            title = { Text(stringResource(R.string.trading_profile_archive_title)) },
            text = { Text(stringResource(R.string.trading_profile_archive_message, target.label)) },
            confirmButton = {
                TextButton(
                    enabled = !isSaving,
                    onClick = {
                        scope.launch {
                            isSaving = true
                            operationFailed = false
                            val archived = runCatching {
                                if (target.isAccount) onArchiveAccount(target.id) else onArchiveInstrument(target.id)
                            }.getOrDefault(false)
                            operationFailed = !archived
                            if (archived) archiveTarget = null
                            isSaving = false
                        }
                    },
                    modifier = Modifier.testTag("trading_profile_confirm_archive"),
                ) { Text(stringResource(R.string.trading_profile_archive_action)) }
            },
            dismissButton = {
                TextButton(onClick = { archiveTarget = null }, enabled = !isSaving) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun ProfileSummaryRow(
    title: String,
    detail: String,
    confirmed: Boolean,
    editTag: String,
    archiveTag: String,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(TraderSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    stringResource(if (confirmed) R.string.trading_profile_confirmed else R.string.trading_profile_draft),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (confirmed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onEdit, modifier = Modifier.testTag(editTag)) {
                Text(stringResource(R.string.trading_profile_edit))
            }
            TextButton(onClick = onArchive, modifier = Modifier.testTag(archiveTag)) {
                Text(stringResource(R.string.trading_profile_archive_action))
            }
        }
    }
}

private data class ProfileArchiveTarget(val id: String, val label: String, val isAccount: Boolean)

@Composable
private fun AccountProfileDialog(
    initial: TradingAccountProfile?,
    isSaving: Boolean,
    saveFailed: Boolean,
    onDismiss: () -> Unit,
    onSave: (TradingAccountProfile) -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var currency by remember(initial) { mutableStateOf(initial?.currencyCode ?: "") }
    var balance by remember(initial) { mutableStateOf(initial?.balance?.toString().orEmpty()) }
    var equity by remember(initial) { mutableStateOf(initial?.equity?.toString().orEmpty()) }
    var riskBasis by remember(initial) { mutableStateOf(initial?.riskBasis) }
    var riskPercent by remember(initial) { mutableStateOf(initial?.riskPercent?.toString().orEmpty()) }
    var validationFailed by remember(initial) { mutableStateOf(false) }
    val validationMessage = stringResource(R.string.trading_profile_validation_error)
    val numericStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr)

    fun submit(confirm: Boolean) {
        validationFailed = false
        val now = System.currentTimeMillis()
        val created = initial?.createdAtEpochMillis ?: now
        val updated = maxOf(now, initial?.updatedAtEpochMillis ?: created)
        val candidate = runCatching {
            TradingAccountProfile(
                id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                name = name.trim(),
                currencyCode = currency.trim().uppercase(Locale.ROOT),
                balance = balance.optionalProfileNumber(),
                equity = equity.optionalProfileNumber(),
                riskBasis = riskBasis,
                riskPercent = riskPercent.optionalProfileNumber(),
                provenance = TradingProfileProvenance.USER_ENTERED,
                confirmedAtEpochMillis = if (confirm) updated else null,
                createdAtEpochMillis = created,
                updatedAtEpochMillis = updated,
            )
        }.getOrElse {
            validationFailed = true
            return
        }
        if (confirm && TradingProfileValidator.account(candidate) != null) {
            validationFailed = true
            return
        }
        onSave(candidate)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.trading_profile_add_account_title else R.string.trading_profile_edit_account_title)) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                OutlinedTextField(name, { name = it.take(64) }, label = { Text(stringResource(R.string.trading_profile_account_name)) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("trading_profile_account_name"))
                OutlinedTextField(currency, { currency = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT) }, label = { Text(stringResource(R.string.trading_profile_currency_code)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_account_currency"))
                OutlinedTextField(balance, { balance = it }, label = { Text(stringResource(R.string.trading_profile_balance)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_account_balance"))
                OutlinedTextField(equity, { equity = it }, label = { Text(stringResource(R.string.trading_profile_equity)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_account_equity"))
                Text(stringResource(R.string.trading_profile_risk_basis), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    FilterChip(selected = riskBasis == AccountRiskBasis.BALANCE, onClick = { riskBasis = AccountRiskBasis.BALANCE }, label = { Text(stringResource(R.string.trading_profile_risk_basis_balance)) }, modifier = Modifier.testTag("trading_profile_risk_basis_balance"))
                    FilterChip(selected = riskBasis == AccountRiskBasis.EQUITY, onClick = { riskBasis = AccountRiskBasis.EQUITY }, label = { Text(stringResource(R.string.trading_profile_risk_basis_equity)) }, modifier = Modifier.testTag("trading_profile_risk_basis_equity"))
                }
                OutlinedTextField(riskPercent, { riskPercent = it }, label = { Text(stringResource(R.string.trading_profile_risk_percent)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_account_risk_percent"))
                if (validationFailed || saveFailed) {
                    Text(validationMessage, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("trading_profile_validation_error"))
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                TextButton(enabled = !isSaving, onClick = { submit(false) }, modifier = Modifier.testTag("trading_profile_save_draft")) {
                    Text(stringResource(R.string.trading_profile_save_draft))
                }
                Button(enabled = !isSaving, onClick = { submit(true) }, modifier = Modifier.testTag("trading_profile_confirm")) {
                    Text(stringResource(R.string.trading_profile_confirm))
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSaving) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun InstrumentProfileDialog(
    initial: TradingInstrumentProfile?,
    isSaving: Boolean,
    saveFailed: Boolean,
    onDismiss: () -> Unit,
    onSave: (TradingInstrumentProfile) -> Unit,
) {
    var symbol by remember(initial) { mutableStateOf(initial?.symbol.orEmpty()) }
    var contractSize by remember(initial) { mutableStateOf(initial?.contractSize?.toString().orEmpty()) }
    var tickSize by remember(initial) { mutableStateOf(initial?.tickSize?.toString().orEmpty()) }
    var tickValue by remember(initial) { mutableStateOf(initial?.tickValuePerLot?.toString().orEmpty()) }
    var tickCurrency by remember(initial) { mutableStateOf(initial?.tickValueCurrencyCode.orEmpty()) }
    var minimumVolume by remember(initial) { mutableStateOf(initial?.minimumVolume?.toString().orEmpty()) }
    var maximumVolume by remember(initial) { mutableStateOf(initial?.maximumVolume?.toString().orEmpty()) }
    var volumeStep by remember(initial) { mutableStateOf(initial?.volumeStep?.toString().orEmpty()) }
    var validationFailed by remember(initial) { mutableStateOf(false) }
    val validationMessage = stringResource(R.string.trading_profile_validation_error)
    val numericStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr)

    fun submit(confirm: Boolean) {
        validationFailed = false
        val now = System.currentTimeMillis()
        val created = initial?.createdAtEpochMillis ?: now
        val updated = maxOf(now, initial?.updatedAtEpochMillis ?: created)
        val candidate = runCatching {
            TradingInstrumentProfile(
                id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                symbol = symbol.trim().uppercase(Locale.ROOT),
                contractSize = contractSize.optionalProfileNumber(),
                tickSize = tickSize.optionalProfileNumber(),
                tickValuePerLot = tickValue.optionalProfileNumber(),
                tickValueCurrencyCode = tickCurrency.trim().uppercase(Locale.ROOT).takeIf(String::isNotBlank),
                minimumVolume = minimumVolume.optionalProfileNumber(),
                maximumVolume = maximumVolume.optionalProfileNumber(),
                volumeStep = volumeStep.optionalProfileNumber(),
                provenance = TradingProfileProvenance.USER_ENTERED,
                confirmedAtEpochMillis = if (confirm) updated else null,
                createdAtEpochMillis = created,
                updatedAtEpochMillis = updated,
            )
        }.getOrElse {
            validationFailed = true
            return
        }
        if (confirm && TradingProfileValidator.instrument(candidate) != null) {
            validationFailed = true
            return
        }
        onSave(candidate)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.trading_profile_add_instrument_title else R.string.trading_profile_edit_instrument_title)) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                OutlinedTextField(symbol, { symbol = it.filter { c -> c.isLetterOrDigit() || c in "._-" }.take(16).uppercase(Locale.ROOT) }, label = { Text(stringResource(R.string.trading_profile_symbol)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_instrument_symbol"))
                OutlinedTextField(contractSize, { contractSize = it }, label = { Text(stringResource(R.string.trading_profile_contract_size)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_contract_size"))
                OutlinedTextField(tickSize, { tickSize = it }, label = { Text(stringResource(R.string.trading_profile_tick_size)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_tick_size"))
                OutlinedTextField(tickValue, { tickValue = it }, label = { Text(stringResource(R.string.trading_profile_tick_value)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_tick_value"))
                OutlinedTextField(tickCurrency, { tickCurrency = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT) }, label = { Text(stringResource(R.string.trading_profile_tick_currency)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_tick_currency"))
                OutlinedTextField(minimumVolume, { minimumVolume = it }, label = { Text(stringResource(R.string.trading_profile_minimum_volume)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_minimum_volume"))
                OutlinedTextField(maximumVolume, { maximumVolume = it }, label = { Text(stringResource(R.string.trading_profile_maximum_volume)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_maximum_volume"))
                OutlinedTextField(volumeStep, { volumeStep = it }, label = { Text(stringResource(R.string.trading_profile_volume_step)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = numericStyle, modifier = Modifier.fillMaxWidth().testTag("trading_profile_volume_step"))
                if (validationFailed || saveFailed) {
                    Text(validationMessage, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("trading_profile_validation_error"))
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                TextButton(enabled = !isSaving, onClick = { submit(false) }, modifier = Modifier.testTag("trading_profile_save_draft")) {
                    Text(stringResource(R.string.trading_profile_save_draft))
                }
                Button(enabled = !isSaving, onClick = { submit(true) }, modifier = Modifier.testTag("trading_profile_confirm")) {
                    Text(stringResource(R.string.trading_profile_confirm))
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !isSaving) { Text(stringResource(R.string.cancel)) } },
    )
}

private fun String.optionalProfileNumber(): Double? {
    val value = trim()
    if (value.isEmpty()) return null
    return value.toDoubleOrNull() ?: throw IllegalArgumentException("Invalid numeric profile field")
}
