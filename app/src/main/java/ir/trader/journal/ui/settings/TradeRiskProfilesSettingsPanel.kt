package ir.trader.journal.ui.settings

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import ir.trader.journal.R
import ir.trader.journal.domain.model.PropFirmRiskProfile
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.ui.theme.TraderSpacing
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.launch

@Composable
fun TradeRiskProfilesSettingsPanel(
    profiles: List<PropFirmRiskProfile>,
    onSave: suspend (PropFirmRiskProfile) -> Unit,
    onDelete: suspend (String) -> Unit,
) {
    var selectedProfileId by rememberSaveable { mutableStateOf<String?>(null) }
    var creatingNew by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    var sourceLabel by rememberSaveable { mutableStateOf("") }
    var currency by rememberSaveable { mutableStateOf("") }
    var accountAlias by rememberSaveable { mutableStateOf("") }
    var dailyLoss by rememberSaveable { mutableStateOf("") }
    var weeklyLoss by rememberSaveable { mutableStateOf("") }
    var dailyDrawdown by rememberSaveable { mutableStateOf("") }
    var totalDrawdown by rememberSaveable { mutableStateOf("") }
    var maxTrades by rememberSaveable { mutableStateOf("") }
    var cooldown by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var notice by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val selectedProfile = profiles.firstOrNull { it.id == selectedProfileId }

    fun clearEditor() {
        selectedProfileId = null
        creatingNew = true
        name = ""
        sourceLabel = ""
        currency = ""
        accountAlias = ""
        dailyLoss = ""
        weeklyLoss = ""
        dailyDrawdown = ""
        totalDrawdown = ""
        maxTrades = ""
        cooldown = ""
        error = null
        notice = null
    }

    fun loadProfile(profile: PropFirmRiskProfile) {
        selectedProfileId = profile.id
        creatingNew = false
        name = profile.name
        sourceLabel = profile.sourceLabel
        currency = profile.currencyCode.orEmpty()
        accountAlias = profile.accountAlias.orEmpty()
        dailyLoss = profile.dailyLossLimit?.let(::displayNumber).orEmpty()
        weeklyLoss = profile.weeklyLossLimit?.let(::displayNumber).orEmpty()
        dailyDrawdown = profile.dailyDrawdownLimit?.let(::displayNumber).orEmpty()
        totalDrawdown = profile.totalDrawdownLimit?.let(::displayNumber).orEmpty()
        maxTrades = profile.maxTradesPerDay?.toString().orEmpty()
        cooldown = profile.cooldownMinutes?.toString().orEmpty()
        error = null
        notice = null
    }

    LaunchedEffect(profiles) {
        if (selectedProfileId == null && !creatingNew && profiles.isNotEmpty()) {
            loadProfile(profiles.first())
        } else if (selectedProfileId != null && selectedProfile == null && !creatingNew) {
            clearEditor()
        }
    }

    Card(modifier = Modifier.fillMaxWidth().testTag("risk_profiles_settings_panel")) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Text(stringResource(R.string.risk_profiles_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.risk_profiles_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (profiles.isEmpty()) {
                Text(
                    stringResource(R.string.risk_profile_none),
                    modifier = Modifier.testTag("risk_profiles_empty"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(stringResource(R.string.risk_profile_select), style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                ) {
                    profiles.forEach { profile ->
                        FilterChip(
                            selected = selectedProfileId == profile.id,
                            onClick = { loadProfile(profile) },
                            label = { Text(profile.name) },
                            modifier = Modifier.testTag("risk_profile_select_${profile.id}"),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(40); error = null; notice = null },
                modifier = Modifier.fillMaxWidth().testTag("risk_profile_name"),
                label = { Text(stringResource(R.string.risk_profile_name_label)) },
                singleLine = true,
            )
            OutlinedTextField(
                value = sourceLabel,
                onValueChange = { sourceLabel = it.take(80); error = null; notice = null },
                modifier = Modifier.fillMaxWidth().testTag("risk_profile_source"),
                label = { Text(stringResource(R.string.risk_profile_source_label)) },
                singleLine = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(
                    value = currency,
                    onValueChange = { currency = it.uppercase(Locale.ROOT).filter(Char::isLetter).take(3); error = null },
                    modifier = Modifier.weight(1f).testTag("risk_profile_currency"),
                    label = { Text(stringResource(R.string.risk_profile_currency_label)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = accountAlias,
                    onValueChange = { accountAlias = it.take(64); error = null },
                    modifier = Modifier.weight(1.4f).testTag("risk_profile_account"),
                    label = { Text(stringResource(R.string.risk_profile_account_label)) },
                    singleLine = true,
                )
            }
            OutlinedTextField(
                value = dailyLoss,
                onValueChange = { dailyLoss = it.take(20); error = null },
                modifier = Modifier.fillMaxWidth().testTag("risk_profile_daily_loss"),
                label = { Text(stringResource(R.string.risk_profile_daily_loss_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            OutlinedTextField(
                value = weeklyLoss,
                onValueChange = { weeklyLoss = it.take(20); error = null },
                modifier = Modifier.fillMaxWidth().testTag("risk_profile_weekly_loss"),
                label = { Text(stringResource(R.string.risk_profile_weekly_loss_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            OutlinedTextField(
                value = dailyDrawdown,
                onValueChange = { dailyDrawdown = it.take(20); error = null },
                modifier = Modifier.fillMaxWidth().testTag("risk_profile_daily_drawdown"),
                label = { Text(stringResource(R.string.risk_profile_daily_drawdown_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            OutlinedTextField(
                value = totalDrawdown,
                onValueChange = { totalDrawdown = it.take(20); error = null },
                modifier = Modifier.fillMaxWidth().testTag("risk_profile_total_drawdown"),
                label = { Text(stringResource(R.string.risk_profile_total_drawdown_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(
                    value = maxTrades,
                    onValueChange = { maxTrades = it.filter(Char::isDigit).take(4); error = null },
                    modifier = Modifier.weight(1f).testTag("risk_profile_max_trades"),
                    label = { Text(stringResource(R.string.risk_profile_max_trades_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = cooldown,
                    onValueChange = { cooldown = it.filter(Char::isDigit).take(5); error = null },
                    modifier = Modifier.weight(1f).testTag("risk_profile_cooldown"),
                    label = { Text(stringResource(R.string.risk_profile_cooldown_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            }
            Text(
                stringResource(R.string.risk_profile_field_help),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(R.string.risk_profile_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                stringResource(R.string.risk_profile_backup_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("risk_profile_backup_note"),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                Button(
                    enabled = name.isNotBlank() && sourceLabel.isNotBlank(),
                    onClick = {
                        val profile = runCatching {
                            val normalizedCurrency = PropFirmRiskProfile.normalizeCurrency(currency)
                            require(currency.isBlank() || normalizedCurrency != null)
                            PropFirmRiskProfile(
                                id = selectedProfileId ?: UUID.randomUUID().toString(),
                                name = name.trim(),
                                sourceLabel = sourceLabel.trim(),
                                currencyCode = normalizedCurrency,
                                accountAlias = accountAlias.trim().takeIf(String::isNotEmpty),
                                dailyLossLimit = parseOptionalAmount(dailyLoss),
                                weeklyLossLimit = parseOptionalAmount(weeklyLoss),
                                dailyDrawdownLimit = parseOptionalAmount(dailyDrawdown),
                                totalDrawdownLimit = parseOptionalAmount(totalDrawdown),
                                maxTradesPerDay = parseOptionalInteger(maxTrades),
                                cooldownMinutes = parseOptionalInteger(cooldown),
                                updatedAtEpochMillis = System.currentTimeMillis(),
                            )
                        }.getOrNull()
                        if (profile == null) {
                            error = "invalid"
                            notice = null
                        } else {
                            scope.launch {
                                runCatching { onSave(profile) }
                                    .onSuccess {
                                        selectedProfileId = profile.id
                                        creatingNew = false
                                        error = null
                                        notice = "saved"
                                    }
                                    .onFailure {
                                        error = "save"
                                        notice = null
                                    }
                            }
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("risk_profile_save"),
                ) { Text(stringResource(R.string.risk_profile_save)) }
                TextButton(
                    onClick = { clearEditor() },
                    enabled = profiles.size < PropFirmRiskProfile.MAX_PROFILES,
                    modifier = Modifier.testTag("risk_profile_new"),
                ) { Text(stringResource(R.string.risk_profile_new)) }
                TextButton(
                    onClick = {
                        val id = selectedProfileId ?: return@TextButton
                        scope.launch {
                            runCatching { onDelete(id) }
                                .onSuccess {
                                    clearEditor()
                                    notice = "deleted"
                                }
                                .onFailure {
                                    error = "delete"
                                    notice = null
                                }
                        }
                    },
                    enabled = selectedProfileId != null,
                    modifier = Modifier.testTag("risk_profile_delete"),
                ) { Text(stringResource(R.string.risk_profile_delete)) }
            }

            when (error) {
                "invalid" -> Text(
                    stringResource(R.string.risk_profile_save_error),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("risk_profile_validation_error"),
                )
                "save" -> Text(stringResource(R.string.risk_profile_save_error), color = MaterialTheme.colorScheme.error)
                "delete" -> Text(stringResource(R.string.risk_profile_delete_error), color = MaterialTheme.colorScheme.error)
            }
            when (notice) {
                "saved" -> Text(
                    stringResource(R.string.risk_profile_saved),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("risk_profile_saved"),
                )
                "deleted" -> Text(stringResource(R.string.risk_profile_deleted), color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

private fun parseOptionalAmount(value: String): Double? {
    if (value.isBlank()) return null
    val normalized = PersianDigits.toAscii(value.trim())
        .replace('٫', '.')
        .replace("٬", "")
        .replace(',', '.')
    val parsed = normalized.toDoubleOrNull()
        ?: throw IllegalArgumentException("Invalid amount")
    require(parsed.isFinite() && parsed > 0.0 && parsed <= PropFirmRiskProfile.MAX_MONETARY_THRESHOLD)
    return parsed
}

private fun parseOptionalInteger(value: String): Int? {
    if (value.isBlank()) return null
    val normalized = PersianDigits.toAscii(value.trim()).replace("٬", "").replace(",", "")
    val parsed = normalized.toIntOrNull() ?: throw IllegalArgumentException("Invalid integer")
    return parsed.takeIf { it > 0 }
        ?.also { require(it <= 10_080) }
        ?: throw IllegalArgumentException("Invalid integer")
}

private fun displayNumber(value: Double): String =
    value.toBigDecimal().stripTrailingZeros().toPlainString()
