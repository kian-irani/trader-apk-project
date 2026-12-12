package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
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
import ir.trader.journal.R
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.model.TradeSetupRule


@Composable
internal fun TradeSetupEditorDialog(
    initial: TradeSetup?,
    onDismiss: () -> Unit,
    onSave: (TradeSetup) -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var rulesText by remember(initial) { mutableStateOf(initial?.rules?.joinToString("\n") { it.title }.orEmpty()) }
    var error by remember(initial) { mutableStateOf<String?>(null) }
    val invalidSetupMessage = stringResource(R.string.trade_setup_invalid)
    val setupNameRequiredMessage = stringResource(R.string.trade_setup_name_required)
    val setupRuleLimitMessage = stringResource(R.string.trade_setup_rule_limit)
    val setupRuleDuplicateMessage = stringResource(R.string.trade_setup_rule_duplicate)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.trade_setup_create_title else R.string.trade_setup_edit_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(
                    name,
                    { name = it.take(64); error = null },
                    label = { Text(stringResource(R.string.trade_setup_name)) },
                    singleLine = true,
                    modifier = Modifier.testTag("trade_setup_name"),
                )
                OutlinedTextField(
                    description,
                    { description = it.take(500); error = null },
                    label = { Text(stringResource(R.string.trade_setup_description_field)) },
                    minLines = 2,
                )
                OutlinedTextField(
                    rulesText,
                    { rulesText = it; error = null },
                    label = { Text(stringResource(R.string.trade_setup_rules_field)) },
                    supportingText = { Text(stringResource(R.string.trade_setup_rules_help)) },
                    minLines = 4,
                    modifier = Modifier.testTag("trade_setup_rules"),
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    try {
                        val normalizedName = name.trim()
                        val rules = rulesText.lines().map(String::trim).filter(String::isNotEmpty)
                        require(normalizedName.isNotBlank()) { setupNameRequiredMessage }
                        require(rules.size <= 12) { setupRuleLimitMessage }
                        require(rules.distinct().size == rules.size) { setupRuleDuplicateMessage }
                        val oldRules = initial?.rules.orEmpty()
                        val now = System.currentTimeMillis()
                        onSave(
                            TradeSetup(
                                id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                                name = normalizedName,
                                description = description.trim().ifBlank { null },
                                rules = rules.mapIndexed { index, title ->
                                    oldRules.getOrNull(index)?.copy(title = title) ?: TradeSetupRule(title = title)
                                },
                                isArchived = false,
                                createdAtEpochMillis = initial?.createdAtEpochMillis ?: now,
                                updatedAtEpochMillis = maxOf(now, initial?.createdAtEpochMillis ?: now),
                            ),
                        )
                    } catch (failure: IllegalArgumentException) {
                        error = failure.message ?: invalidSetupMessage
                    }
                },
                modifier = Modifier.testTag("trade_setup_save"),
            ) { Text(stringResource(R.string.trade_setup_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
