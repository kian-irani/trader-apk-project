package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.data.settings.TradeRiskSettings
import ir.trader.journal.domain.trading.RuleEvaluation
import ir.trader.journal.domain.trading.RuleStatus
import ir.trader.journal.domain.trading.TradeRiskRule
import ir.trader.journal.ui.theme.TraderSpacing
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun TradeRiskSettingsEditor(settings: TradeRiskSettings, onSave: suspend (TradeRiskSettings) -> Unit) {
    var daily by remember(settings) { mutableStateOf(settings.dailyLossLimit) }
    var weekly by remember(settings) { mutableStateOf(settings.weeklyLossLimit) }
    var currency by remember(settings) { mutableStateOf(settings.currencyCode) }
    var trades by remember(settings) { mutableStateOf(settings.maxTradesPerDay) }
    var cooldown by remember(settings) { mutableStateOf(settings.cooldownMinutes) }
    var account by remember(settings) { mutableStateOf(settings.accountAlias) }
    var balance by remember(settings) { mutableStateOf(settings.initialBalance) }
    var drawdown by remember(settings) { mutableStateOf(settings.maxDrawdownPercent) }
    var message by remember { mutableStateOf<String?>(null) }
    val invalidMessage = stringResource(R.string.risk_error_invalid)
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    Card(Modifier.fillMaxWidth().testTag("risk_settings_card")) {
        Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            Text(stringResource(R.string.risk_settings_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.risk_settings_disclaimer), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(daily, { daily = it.take(20) }, Modifier.fillMaxWidth().testTag("risk_daily_loss"),
                label = { Text(stringResource(R.string.risk_daily_loss)) }, singleLine = true)
            OutlinedTextField(weekly, { weekly = it.take(20) }, Modifier.fillMaxWidth().testTag("risk_weekly_loss"),
                label = { Text(stringResource(R.string.risk_weekly_loss)) }, singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(currency, { currency = it.take(3).uppercase(Locale.ROOT) }, Modifier.weight(1f).testTag("risk_currency"),
                    label = { Text(stringResource(R.string.risk_currency)) }, singleLine = true)
                OutlinedTextField(account, { account = it.take(64) }, Modifier.weight(2f).testTag("risk_account"),
                    label = { Text(stringResource(R.string.risk_account)) }, singleLine = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(trades, { trades = it.take(5) }, Modifier.weight(1f).testTag("risk_max_trades"),
                    label = { Text(stringResource(R.string.risk_max_trades)) }, singleLine = true)
                OutlinedTextField(cooldown, { cooldown = it.take(5) }, Modifier.weight(1f).testTag("risk_cooldown"),
                    label = { Text(stringResource(R.string.risk_cooldown)) }, singleLine = true)
            }
            Text(stringResource(R.string.risk_prop_profile), style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.testTag("risk_prop_profile"))
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(balance, { balance = it.take(20) }, Modifier.weight(1f).testTag("risk_initial_balance"),
                    label = { Text(stringResource(R.string.risk_initial_balance)) }, singleLine = true)
                OutlinedTextField(drawdown, { drawdown = it.take(6) }, Modifier.weight(1f).testTag("risk_drawdown_percent"),
                    label = { Text(stringResource(R.string.risk_drawdown_percent)) }, singleLine = true)
            }
            message?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("risk_settings_error")) }
            Button(onClick = {
                try {
                    val updated = TradeRiskSettings(daily, currency, trades, cooldown, account, balance, drawdown, weekly)
                    updated.rules()
                    scope.launch {
                        runCatching { onSave(updated) }
                            .onSuccess { message = null }
                            .onFailure { message = invalidMessage }
                    }
                    message = null
                } catch (failure: IllegalArgumentException) {
                    message = invalidMessage
                }
            }, modifier = Modifier.fillMaxWidth().testTag("risk_settings_save")) {
                Text(stringResource(R.string.risk_save))
            }
        }
    }
}

@Composable
fun TradeRiskBanner(evaluations: List<RuleEvaluation>, modifier: Modifier = Modifier) {
    if (evaluations.isEmpty()) return
    val visible = evaluations.filter { it.status != RuleStatus.OK }
    if (visible.isEmpty()) return
    Card(modifier.fillMaxWidth().testTag("trade_risk_banner")) {
        Column(Modifier.padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
            Text(stringResource(R.string.risk_advisory_title), style = MaterialTheme.typography.titleSmall)
            visible.forEachIndexed { index, evaluation ->
                val rule = when (evaluation.rule) {
                    is TradeRiskRule.DailyLossLimit -> stringResource(R.string.risk_rule_daily_loss, ltr(evaluation.observed?.toString() ?: "—"), ltr(evaluation.limit.toString()), ltr(evaluation.rule.currencyCode))
                    is TradeRiskRule.WeeklyLossLimit -> stringResource(R.string.risk_rule_weekly_loss, ltr(evaluation.observed?.toString() ?: "—"), ltr(evaluation.limit.toString()), ltr(evaluation.rule.currencyCode))
                    is TradeRiskRule.MaxTradesPerDay -> stringResource(R.string.risk_rule_max_trades, ltr(evaluation.observed?.toInt()?.toString() ?: "—"), ltr(evaluation.limit.toInt().toString()))
                    is TradeRiskRule.CooldownAfterLoss -> stringResource(R.string.risk_rule_cooldown, ltr(evaluation.observed?.toInt()?.toString() ?: "—"))
                    is TradeRiskRule.InitialBalanceDrawdownLimit -> stringResource(R.string.risk_rule_drawdown, ltr(evaluation.observed?.toString() ?: "—"), ltr(evaluation.limit.toString()), ltr(evaluation.rule.currencyCode))
                }
                val state = when (evaluation.status) {
                    RuleStatus.WARNING -> stringResource(R.string.risk_status_warning)
                    RuleStatus.BREACHED -> stringResource(R.string.risk_status_breached)
                    RuleStatus.UNKNOWN -> stringResource(R.string.risk_status_unknown)
                    RuleStatus.OK -> ""
                }
                Text("$state — $rule", modifier = Modifier.testTag("risk_advisory_$index"))
            }
        }
    }
}

private fun ltr(value: String): String = "\u2066$value\u2069"
