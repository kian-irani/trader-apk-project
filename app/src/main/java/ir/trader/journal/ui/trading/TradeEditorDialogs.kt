package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.input.KeyboardType
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeMistakeTag
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradingProfileValidator
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.domain.trading.TradeNotesCodec
import ir.trader.journal.domain.trading.OfflinePositionSizer
import ir.trader.journal.domain.trading.OfflinePositionSizingResult
import java.math.BigDecimal
import java.util.Currency
import java.util.Locale


@Composable
internal fun TradeEditorDialog(
    initial: TradeRecord?,
    defaultSymbol: String,
    setups: List<TradeSetup>,
    accountProfiles: List<TradingAccountProfile> = emptyList(),
    instrumentProfiles: List<TradingInstrumentProfile> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (TradeRecord) -> Unit,
) {
    var symbol by remember(initial) { mutableStateOf(initial?.symbol ?: defaultSymbol) }
    var direction by remember(initial) { mutableStateOf(initial?.direction ?: TradeDirection.BUY) }
    var entry by remember(initial) { mutableStateOf(initial?.entryPrice?.toString().orEmpty()) }
    var stop by remember(initial) { mutableStateOf(initial?.stopLoss?.toString().orEmpty()) }
    var target by remember(initial) { mutableStateOf(initial?.takeProfit?.toString().orEmpty()) }
    var exit by remember(initial) { mutableStateOf(initial?.exitPrice?.toString().orEmpty()) }
    var volume by remember(initial) { mutableStateOf(initial?.volume?.toString().orEmpty()) }
    var pnl by remember(initial) { mutableStateOf(initial?.profitLoss?.toString().orEmpty()) }
    var accountAlias by remember(initial) { mutableStateOf(initial?.accountAlias.orEmpty()) }
    var profitCurrencyCode by remember(initial) { mutableStateOf(initial?.profitCurrencyCode.orEmpty()) }
    var selectedAccountProfileId by remember(initial) { mutableStateOf(initial?.accountProfileId) }
    var selectedInstrumentProfileId by remember(initial) { mutableStateOf(initial?.instrumentProfileId) }
    val decoded = remember(initial) { TradeNotesCodec.decode(initial?.notes) }
    var notes by remember(initial) { mutableStateOf(decoded.first) }
    var checklist by remember(initial) { mutableStateOf(decoded.second) }
    var selectedSetupId by remember(initial) { mutableStateOf(initial?.setupId?.takeIf { id -> setups.any { it.id == id } }) }
    var setupChecklist by remember(initial) { mutableStateOf(initial?.setupChecklist.orEmpty()) }
    var emotionBefore by remember(initial) { mutableStateOf(initial?.emotionBefore) }
    var emotionAfter by remember(initial) { mutableStateOf(initial?.emotionAfter) }
    var selectedMistakeTags by remember(initial) { mutableStateOf(initial?.mistakeTags?.toSet().orEmpty()) }
    var planAdherence by remember(initial) { mutableStateOf(initial?.planAdherence) }
    val selectedSetup = setups.firstOrNull { it.id == selectedSetupId }
    val selectableSetups = setups.filter { !it.isArchived || it.id == initial?.setupId }
    var error by remember { mutableStateOf<String?>(null) }
    val invalidSymbolError = stringResource(R.string.trade_editor_invalid_symbol)
    val invalidEntryPriceError = stringResource(R.string.trade_editor_invalid_entry_price)
    val invalidStopLossError = stringResource(R.string.trade_editor_invalid_stop_loss)
    val invalidTakeProfitError = stringResource(R.string.trade_editor_invalid_take_profit)
    val invalidExitPriceError = stringResource(R.string.trade_editor_invalid_exit_price)
    val invalidVolumeError = stringResource(R.string.trade_editor_invalid_volume)
    val pnlExitRequiredError = stringResource(R.string.trade_editor_exit_required_for_pnl)
    val accountAliasTooLongError = stringResource(R.string.trade_editor_account_alias_too_long)
    val invalidCurrencyError = stringResource(R.string.trade_editor_invalid_currency)
    val buyStopLossError = stringResource(R.string.trade_validation_buy_stop_loss)
    val buyTakeProfitError = stringResource(R.string.trade_validation_buy_take_profit)
    val sellStopLossError = stringResource(R.string.trade_validation_sell_stop_loss)
    val sellTakeProfitError = stringResource(R.string.trade_validation_sell_take_profit)
    val genericTradeValidationError = stringResource(R.string.trade_validation_generic)
    val profileLinkInvalidError = stringResource(R.string.trade_profile_link_invalid)
    val profileSymbolMismatchError = stringResource(R.string.trade_profile_symbol_mismatch)
    val profileCurrencyMismatchError = stringResource(R.string.trade_profile_currency_mismatch)
    val selectedAccountProfile = accountProfiles.firstOrNull { it.id == selectedAccountProfileId }
    val selectedInstrumentProfile = instrumentProfiles.firstOrNull { it.id == selectedInstrumentProfileId }
    val selectableAccountProfiles = accountProfiles.filter { TradingProfileValidator.account(it) == null }
    val selectableInstrumentProfiles = instrumentProfiles.filter { TradingProfileValidator.instrument(it) == null }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.trade_editor_new_title else R.string.trade_editor_edit_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(symbol, { symbol = it.uppercase().filter { c -> c.isLetterOrDigit() || c in "._-" }.take(16) },
                    label = { Text(stringResource(R.string.mt5_symbol_label)) }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("trade_symbol"))
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    FilterChip(selected = direction == TradeDirection.BUY, onClick = { direction = TradeDirection.BUY }, label = { Text(stringResource(R.string.trade_direction_buy)) }, modifier = Modifier.testTag("trade_direction_buy"))
                    FilterChip(selected = direction == TradeDirection.SELL, onClick = { direction = TradeDirection.SELL }, label = { Text(stringResource(R.string.trade_direction_sell)) }, modifier = Modifier.testTag("trade_direction_sell"))
                }
                OutlinedTextField(entry, { entry = it }, label = { Text(stringResource(R.string.trade_editor_entry_price)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_entry_price"))
                OutlinedTextField(stop, { stop = it }, label = { Text(stringResource(R.string.trade_editor_stop_loss_optional)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_stop_loss"))
                OutlinedTextField(target, { target = it }, label = { Text(stringResource(R.string.trade_editor_take_profit_optional)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_take_profit"))
                OutlinedTextField(exit, { exit = it }, label = { Text(stringResource(R.string.trade_editor_exit_price_empty_open)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(volume, { volume = it }, label = { Text(stringResource(R.string.trade_editor_volume_optional)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(pnl, { pnl = it }, label = { Text(stringResource(R.string.trade_editor_profit_loss_optional)) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_profit_loss"))
                OutlinedTextField(
                    accountAlias,
                    { accountAlias = it.take(64) },
                    label = { Text(stringResource(R.string.trade_editor_account_alias_optional)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("trade_account_alias"),
                )
                OutlinedTextField(
                    profitCurrencyCode,
                    { profitCurrencyCode = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT) },
                    label = { Text(stringResource(R.string.trade_editor_currency_label)) },
                    supportingText = { Text(stringResource(R.string.trade_editor_currency_help)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_profit_currency"),
                )

                Text(stringResource(R.string.trade_profile_account_title), style = MaterialTheme.typography.titleSmall)
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    FilterChip(
                        selected = selectedAccountProfileId == null,
                        onClick = { selectedAccountProfileId = null },
                        label = { Text(stringResource(R.string.trade_profile_none)) },
                        modifier = Modifier.testTag("trade_profile_account_none"),
                    )
                    selectableAccountProfiles.forEach { profile ->
                        FilterChip(
                            selected = selectedAccountProfileId == profile.id,
                            onClick = { selectedAccountProfileId = profile.id },
                            label = { Text(stringResource(R.string.trade_editor_profile_label, profile.name, profile.currencyCode)) },
                            modifier = Modifier.testTag("trade_profile_account_${profile.id}"),
                        )
                    }
                    if (selectableAccountProfiles.isEmpty()) {
                        Text(
                            stringResource(R.string.trade_profile_no_eligible_accounts),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("trade_profile_no_eligible_accounts"),
                        )
                    }
                    if (selectedAccountProfileId != null &&
                        (selectedAccountProfile == null || TradingProfileValidator.account(selectedAccountProfile) != null)
                    ) {
                        Text(
                            stringResource(
                                R.string.trade_profile_current_link_unavailable,
                                selectedAccountProfile?.name ?: stringResource(R.string.trade_profile_existing_account),
                            ),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("trade_profile_historical_account"),
                        )
                    }
                }

                Text(stringResource(R.string.trade_profile_instrument_title), style = MaterialTheme.typography.titleSmall)
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    FilterChip(
                        selected = selectedInstrumentProfileId == null,
                        onClick = { selectedInstrumentProfileId = null },
                        label = { Text(stringResource(R.string.trade_profile_none)) },
                        modifier = Modifier.testTag("trade_profile_instrument_none"),
                    )
                    selectableInstrumentProfiles.forEach { profile ->
                        FilterChip(
                            selected = selectedInstrumentProfileId == profile.id,
                            onClick = { selectedInstrumentProfileId = profile.id },
                            label = { Text(profile.symbol) },
                            modifier = Modifier.testTag("trade_profile_instrument_${profile.id}"),
                        )
                    }
                    if (selectableInstrumentProfiles.isEmpty()) {
                        Text(
                            stringResource(R.string.trade_profile_no_eligible_instruments),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("trade_profile_no_eligible_instruments"),
                        )
                    }
                    if (selectedInstrumentProfileId != null &&
                        (selectedInstrumentProfile == null || TradingProfileValidator.instrument(selectedInstrumentProfile) != null)
                    ) {
                        Text(
                            stringResource(
                                R.string.trade_profile_current_link_unavailable,
                                selectedInstrumentProfile?.symbol ?: stringResource(R.string.trade_profile_existing_instrument),
                            ),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("trade_profile_historical_instrument"),
                        )
                    }
                }

                Text(stringResource(R.string.trade_sizing_preview_title), style = MaterialTheme.typography.titleSmall)
                when {
                    selectedAccountProfileId == null || selectedInstrumentProfileId == null -> {
                        Text(
                            stringResource(R.string.trade_sizing_profiles_required),
                            modifier = Modifier.testTag("trade_sizing_profiles_required"),
                        )
                    }
                    selectedAccountProfile == null ||
                        TradingProfileValidator.account(selectedAccountProfile) != null ||
                        selectedInstrumentProfile == null ||
                        TradingProfileValidator.instrument(selectedInstrumentProfile) != null -> {
                        Text(
                            stringResource(R.string.trade_sizing_profile_unavailable),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("trade_sizing_preview_unavailable"),
                        )
                    }
                    selectedInstrumentProfile.symbol != symbol -> {
                        Text(
                            stringResource(R.string.trade_profile_symbol_mismatch),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("trade_sizing_symbol_mismatch"),
                        )
                    }
                    selectedAccountProfile.currencyCode != selectedInstrumentProfile.tickValueCurrencyCode -> {
                        Text(
                            stringResource(R.string.trade_profile_currency_mismatch),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("trade_sizing_currency_mismatch"),
                        )
                    }
                    entry.toDoubleOrNull()?.let { it.isFinite() && it > 0.0 } != true ||
                        stop.toDoubleOrNull()?.let { it.isFinite() && it > 0.0 } != true -> {
                        Text(
                            stringResource(R.string.trade_sizing_prices_required),
                            modifier = Modifier.testTag("trade_sizing_prices_required"),
                        )
                    }
                    else -> {
                        when (
                            val sizing = OfflinePositionSizer.calculate(
                                account = selectedAccountProfile,
                                instrument = selectedInstrumentProfile,
                                direction = direction,
                                entryPrice = requireNotNull(entry.toDoubleOrNull()),
                                stopLoss = requireNotNull(stop.toDoubleOrNull()),
                            )
                        ) {
                            is OfflinePositionSizingResult.Available -> {
                                Text(
                                    stringResource(
                                        R.string.trade_sizing_preview_available,
                                        formatSizingNumber(sizing.volume),
                                        formatSizingNumber(sizing.riskAtStop),
                                        sizing.currencyCode,
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("trade_sizing_preview_available"),
                                )
                            }
                            is OfflinePositionSizingResult.Unavailable -> {
                                Text(
                                    stringResource(R.string.trade_sizing_preview_unavailable),
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.testTag("trade_sizing_preview_unavailable"),
                                )
                            }
                        }
                    }
                }
                Text(
                    stringResource(R.string.trade_sizing_advisory_only),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Text(stringResource(R.string.trade_setup_select_title), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    FilterChip(
                        selected = selectedSetupId == null,
                        onClick = { selectedSetupId = null; setupChecklist = emptyMap() },
                        label = { Text(stringResource(R.string.trade_setup_none)) },
                        modifier = Modifier.testTag("trade_setup_select_none"),
                    )
                    selectableSetups.forEach { setup ->
                        FilterChip(
                            selected = selectedSetupId == setup.id,
                            onClick = {
                                selectedSetupId = setup.id
                                setupChecklist = setup.rules.associate { rule ->
                                    rule.id to (setupChecklist[rule.id] ?: false)
                                }
                            },
                            label = { Text(setup.name) },
                            modifier = Modifier.testTag("trade_setup_select_${setup.id}"),
                        )
                    }
                }
                if (selectedSetup != null) {
                    Text(stringResource(R.string.trade_setup_rules_title), style = MaterialTheme.typography.labelLarge)
                    selectedSetup.rules.forEach { rule ->
                        ChecklistRow(
                            rule.title,
                            setupChecklist[rule.id] == true,
                            Modifier.testTag("trade_setup_rule_${rule.id}"),
                        ) { checked ->
                            setupChecklist = setupChecklist + (rule.id to checked)
                        }
                    }
                    if (selectedSetup.rules.isNotEmpty() && selectedSetup.rules.any { setupChecklist[it.id] != true }) {
                        Text(
                            stringResource(R.string.trade_setup_checklist_incomplete),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("trade_setup_soft_warning"),
                        )
                    }
                }
                EmotionRatingRow(
                    title = stringResource(R.string.trade_emotion_before),
                    selected = emotionBefore,
                    testTag = "trade_emotion_before",
                    onSelected = { emotionBefore = it },
                )
                EmotionRatingRow(
                    title = stringResource(R.string.trade_emotion_after),
                    selected = emotionAfter,
                    testTag = "trade_emotion_after",
                    onSelected = { emotionAfter = it },
                )
                Text(stringResource(R.string.trade_plan_adherence_title), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    FilterChip(
                        selected = planAdherence == null,
                        onClick = { planAdherence = null },
                        label = { Text(stringResource(R.string.trade_optional_not_set)) },
                        modifier = Modifier.testTag("trade_plan_adherence_unknown"),
                    )
                    FilterChip(
                        selected = planAdherence == true,
                        onClick = { planAdherence = true },
                        label = { Text(stringResource(R.string.trade_plan_followed)) },
                        modifier = Modifier.testTag("trade_plan_adherence_yes"),
                    )
                    FilterChip(
                        selected = planAdherence == false,
                        onClick = { planAdherence = false },
                        label = { Text(stringResource(R.string.trade_plan_not_followed)) },
                        modifier = Modifier.testTag("trade_plan_adherence_no"),
                    )
                }
                Text(stringResource(R.string.trade_mistake_tags_title), style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    TradeMistakeTag.entries.chunked(2).forEach { rowTags ->
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            rowTags.forEach { tag ->
                                FilterChip(
                                    selected = tag.name in selectedMistakeTags,
                                    onClick = {
                                        selectedMistakeTags = if (tag.name in selectedMistakeTags) {
                                            selectedMistakeTags - tag.name
                                        } else {
                                            selectedMistakeTags + tag.name
                                        }
                                    },
                                    label = { Text(stringResource(mistakeTagResource(tag.name))) },
                                    modifier = Modifier.testTag("trade_mistake_${tag.name}"),
                                )
                            }
                        }
                    }
                }
                Text(stringResource(R.string.trade_editor_pre_entry_checklist), style = MaterialTheme.typography.titleSmall)
                ChecklistRow(stringResource(R.string.trade_editor_checklist_session_time), checklist.sessionTime) { checklist = checklist.copy(sessionTime = it) }
                ChecklistRow(stringResource(R.string.trade_editor_checklist_key_level), checklist.keyLevel) { checklist = checklist.copy(keyLevel = it) }
                ChecklistRow(stringResource(R.string.trade_editor_checklist_market_structure), checklist.marketStructure) { checklist = checklist.copy(marketStructure = it) }
                ChecklistRow(stringResource(R.string.trade_editor_checklist_entry_trigger), checklist.trigger) { checklist = checklist.copy(trigger = it) }
                ChecklistRow(stringResource(R.string.trade_editor_checklist_stop_loss), checklist.stopLoss) { checklist = checklist.copy(stopLoss = it) }
                ChecklistRow(stringResource(R.string.trade_editor_checklist_risk_reward_target), checklist.takeProfit) { checklist = checklist.copy(takeProfit = it) }
                OutlinedTextField(notes, { notes = it }, label = { Text(stringResource(R.string.trade_editor_notes_label)) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = entry.toDoubleOrNull()
                val sl = stop.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val tp = target.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val ex = exit.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val vol = volume.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val result = pnl.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                try {
                    require(symbol.matches(Regex("[A-Z0-9._-]{1,16}"))) { invalidSymbolError }
                    require(e != null && e.isFinite() && e > 0.0) { invalidEntryPriceError }
                    require(stop.isBlank() || (sl != null && sl.isFinite() && sl > 0.0)) { invalidStopLossError }
                    require(target.isBlank() || (tp != null && tp.isFinite() && tp > 0.0)) { invalidTakeProfitError }
                    require(exit.isBlank() || (ex != null && ex.isFinite() && ex > 0.0)) { invalidExitPriceError }
                    require(volume.isBlank() || (vol != null && vol.isFinite() && vol > 0.0)) { invalidVolumeError }
                    require(pnl.isBlank() || (result != null && result.isFinite() && ex != null)) { pnlExitRequiredError }
                    val normalizedAlias = accountAlias.trim().replace(Regex("\\s+"), " ").takeIf(String::isNotBlank)
                    val normalizedCurrency = profitCurrencyCode.trim().uppercase(Locale.ROOT).takeIf(String::isNotBlank)
                    require(normalizedAlias == null || normalizedAlias.length <= 64) { accountAliasTooLongError }
                    require(normalizedCurrency == null || runCatching { Currency.getInstance(normalizedCurrency) }.isSuccess) {
                        invalidCurrencyError
                    }
                    if (selectedAccountProfileId != null && selectedAccountProfileId != initial?.accountProfileId) {
                        require(selectedAccountProfile != null && TradingProfileValidator.account(selectedAccountProfile) == null) {
                            profileLinkInvalidError
                        }
                    }
                    if (selectedInstrumentProfileId != null && selectedInstrumentProfileId != initial?.instrumentProfileId) {
                        require(selectedInstrumentProfile != null && TradingProfileValidator.instrument(selectedInstrumentProfile) == null) {
                            profileLinkInvalidError
                        }
                    }
                    require(selectedInstrumentProfile == null || selectedInstrumentProfile.symbol == symbol) {
                        profileSymbolMismatchError
                    }
                    require(selectedAccountProfile == null || selectedInstrumentProfile == null ||
                        selectedAccountProfile.currencyCode == selectedInstrumentProfile.tickValueCurrencyCode
                    ) { profileCurrencyMismatchError }
                    require(selectedAccountProfile == null || normalizedCurrency == null ||
                        selectedAccountProfile.currencyCode == normalizedCurrency
                    ) { profileCurrencyMismatchError }
                    val opened = initial?.openedAtEpochMillis ?: System.currentTimeMillis()
                    val encodedNotes = TradeNotesCodec.encode(notes, checklist)
                    onSave(TradeRecord(
                        id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                        symbol = symbol, direction = direction, entryPrice = e!!, stopLoss = sl, takeProfit = tp,
                        exitPrice = ex, volume = vol, openedAtEpochMillis = opened,
                        closedAtEpochMillis = if (ex == null) null else maxOf(initial?.closedAtEpochMillis ?: System.currentTimeMillis(), opened),
                        profitLoss = result, notes = encodedNotes,
                        accountAlias = normalizedAlias, profitCurrencyCode = normalizedCurrency,
                        mt5AccountTicket = initial?.mt5AccountTicket,
                        accountProfileId = selectedAccountProfileId,
                        instrumentProfileId = selectedInstrumentProfileId,
                        setupId = selectedSetupId,
                        setupRuleTitles = selectedSetup?.rules?.associate { it.id to it.title }.orEmpty(),
                        setupChecklist = setupChecklist,
                        emotionBefore = emotionBefore,
                        emotionAfter = emotionAfter,
                        mistakeTags = selectedMistakeTags.toList().sorted(),
                        planAdherence = planAdherence,
                        createdAtEpochMillis = initial?.createdAtEpochMillis ?: System.currentTimeMillis(),
                        updatedAtEpochMillis = System.currentTimeMillis(),
                    ))
                } catch (failure: IllegalArgumentException) {
                    error = when (failure.message) {
                        "Buy stop loss must be below entry price" -> buyStopLossError
                        "Buy take profit must be above entry price" -> buyTakeProfitError
                        "Sell stop loss must be above entry price" -> sellStopLossError
                        "Sell take profit must be below entry price" -> sellTakeProfitError
                        profileLinkInvalidError -> profileLinkInvalidError
                        profileSymbolMismatchError -> profileSymbolMismatchError
                        profileCurrencyMismatchError -> profileCurrencyMismatchError
                        else -> failure.message ?: genericTradeValidationError
                    }
                }
            }, modifier = Modifier.testTag("trade_save")) { Text(stringResource(R.string.trade_editor_save_button)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun EmotionRatingRow(
    title: String,
    selected: Int?,
    testTag: String,
    onSelected: (Int?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
        Text(title, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
            FilterChip(
                selected = selected == null,
                onClick = { onSelected(null) },
                label = { Text(stringResource(R.string.trade_optional_not_set)) },
                modifier = Modifier.testTag("${testTag}_none"),
            )
            (1..5).forEach { rating ->
                FilterChip(
                    selected = selected == rating,
                    onClick = { onSelected(rating) },
                    label = { Text(PersianDigits.toPersian(rating.toString())) },
                    modifier = Modifier.testTag("${testTag}_$rating"),
                )
            }
        }
    }
}

@Composable
private fun ChecklistRow(
    label: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onChecked: (Boolean) -> Unit,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
        Checkbox(checked = checked, onCheckedChange = onChecked)
        Text(label, modifier = Modifier.padding(top = TraderSpacing.md), style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatSizingNumber(value: Double): String =
    PersianDigits.toPersian(BigDecimal.valueOf(value).stripTrailingZeros().toPlainString())
