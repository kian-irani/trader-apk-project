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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.data.settings.TradeRiskSettings
import ir.trader.journal.domain.presentation.TraderPresentation
import ir.trader.journal.domain.trading.RuleEvaluation
import ir.trader.journal.domain.trading.RuleStatus
import ir.trader.journal.domain.trading.TradeRiskRule
import ir.trader.journal.ui.components.v2.TraderStepper
import ir.trader.journal.ui.theme.TraderSpacing
import java.math.BigDecimal
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

internal object RiskStepperValues {
    const val MIN_INTEGER = 1
    const val MAX_INTEGER = Int.MAX_VALUE
    const val MIN_DRAWDOWN_PERCENT = 0.01
    const val MAX_DRAWDOWN_PERCENT = 100.0
    const val DRAWDOWN_STEP = 0.5

    fun stepInteger(currentText: String, stepSize: Int, direction: Int): String {
        require(stepSize > 0 && direction in -1..1)
        val current = currentText.toIntOrNull()
            ?: return if (direction > 0) MIN_INTEGER.toString() else ""
        if (direction < 0 && current <= MIN_INTEGER) return ""
        val next = TraderPresentation.step(
            current.toDouble(),
            stepSize.toDouble(),
            direction,
            MIN_INTEGER.toDouble(),
            MAX_INTEGER.toDouble(),
            decimals = 0,
        ).toLong().coerceIn(MIN_INTEGER.toLong(), MAX_INTEGER.toLong())
        return next.toString()
    }

    fun stepDrawdownPercent(currentText: String, direction: Int): String {
        require(direction in -1..1)
        val current = currentText.toDoubleOrNull()
            ?: return if (direction > 0) MIN_DRAWDOWN_PERCENT.toString() else ""
        if (direction < 0 && current <= MIN_DRAWDOWN_PERCENT) return ""
        val next = TraderPresentation.step(
            current,
            DRAWDOWN_STEP,
            direction,
            MIN_DRAWDOWN_PERCENT,
            MAX_DRAWDOWN_PERCENT,
            decimals = 2,
        )
        return BigDecimal.valueOf(next).stripTrailingZeros().toPlainString()
    }

    fun canIncreaseInteger(value: String): Boolean =
        value.toIntOrNull()?.let { it < MAX_INTEGER } ?: true

    fun canDecreaseInteger(value: String): Boolean = value.toIntOrNull() != null

    fun canIncreaseDrawdown(value: String): Boolean =
        value.toDoubleOrNull()?.let { it < MAX_DRAWDOWN_PERCENT } ?: true

    fun canDecreaseDrawdown(value: String): Boolean = value.toDoubleOrNull() != null
}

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
    var isSaving by remember(settings) { mutableStateOf(false) }
    var saveError by remember(settings) { mutableStateOf<String?>(null) }
    var saved by remember(settings) { mutableStateOf(false) }
    val invalidMessage = stringResource(R.string.risk_error_invalid)
    val saveFailedMessage = stringResource(R.string.v2_risk_save_failed)
    val savedMessage = stringResource(R.string.v2_risk_saved)
    val savingMessage = stringResource(R.string.v2_risk_saving)
    val scope = rememberCoroutineScope()

    fun onChanged() {
        saveError = null
        saved = false
    }

    Card(Modifier.fillMaxWidth().testTag("risk_settings_card")) {
        Column(Modifier.padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            Text(stringResource(R.string.risk_settings_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.risk_settings_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = daily,
                onValueChange = { daily = it.take(20); onChanged() },
                modifier = Modifier.fillMaxWidth().testTag("risk_daily_loss"),
                label = { Text(stringResource(R.string.risk_daily_loss)) },
                singleLine = true,
                enabled = !isSaving,
            )
            OutlinedTextField(
                value = weekly,
                onValueChange = { weekly = it.take(20); onChanged() },
                modifier = Modifier.fillMaxWidth().testTag("risk_weekly_loss"),
                label = { Text(stringResource(R.string.risk_weekly_loss)) },
                singleLine = true,
                enabled = !isSaving,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(
                    value = currency,
                    onValueChange = { currency = it.take(3).uppercase(Locale.ROOT); onChanged() },
                    modifier = Modifier.weight(1f).testTag("risk_currency"),
                    label = { Text(stringResource(R.string.risk_currency)) },
                    singleLine = true,
                    enabled = !isSaving,
                )
                OutlinedTextField(
                    value = account,
                    onValueChange = { account = it.take(64); onChanged() },
                    modifier = Modifier.weight(2f).testTag("risk_account"),
                    label = { Text(stringResource(R.string.risk_account)) },
                    singleLine = true,
                    enabled = !isSaving,
                )
            }

            val tradesLabel = stringResource(R.string.v2_risk_max_trades_stepper)
            val tradesDisplay = trades.ifBlank { stringResource(R.string.v2_risk_not_configured) }
            val tradesStep = stringResource(R.string.v2_risk_step_trade_count)
            val integerMinimum = RiskStepperValues.MIN_INTEGER.toString()
            val integerMaximum = RiskStepperValues.MAX_INTEGER.toString()
            TraderStepper(
                label = tradesLabel,
                valueText = tradesDisplay,
                modifier = Modifier.testTag("risk_max_trades_stepper"),
                onDecrement = { trades = RiskStepperValues.stepInteger(trades, 1, -1); onChanged() },
                onIncrement = { trades = RiskStepperValues.stepInteger(trades, 1, 1); onChanged() },
                canDecrement = !isSaving && RiskStepperValues.canDecreaseInteger(trades),
                canIncrement = !isSaving && RiskStepperValues.canIncreaseInteger(trades),
                stepAccessibilityDescription = tradesStep,
                valueAccessibilityDescription = stringResource(
                    R.string.v2_stepper_value_description,
                    tradesLabel, tradesDisplay, tradesStep, integerMinimum, integerMaximum,
                ),
            )
            val cooldownLabel = stringResource(R.string.v2_risk_cooldown_stepper)
            val cooldownDisplay = cooldown.ifBlank { stringResource(R.string.v2_risk_not_configured) }
            val cooldownStep = stringResource(R.string.v2_risk_step_cooldown)
            TraderStepper(
                label = cooldownLabel,
                valueText = cooldownDisplay,
                modifier = Modifier.testTag("risk_cooldown_stepper"),
                onDecrement = { cooldown = RiskStepperValues.stepInteger(cooldown, 5, -1); onChanged() },
                onIncrement = { cooldown = RiskStepperValues.stepInteger(cooldown, 5, 1); onChanged() },
                canDecrement = !isSaving && RiskStepperValues.canDecreaseInteger(cooldown),
                canIncrement = !isSaving && RiskStepperValues.canIncreaseInteger(cooldown),
                stepAccessibilityDescription = cooldownStep,
                valueAccessibilityDescription = stringResource(
                    R.string.v2_stepper_value_description,
                    cooldownLabel, cooldownDisplay, cooldownStep, integerMinimum, integerMaximum,
                ),
            )
            Text(
                stringResource(R.string.risk_prop_profile),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.testTag("risk_prop_profile"),
            )
            OutlinedTextField(
                value = balance,
                onValueChange = { balance = it.take(20); onChanged() },
                modifier = Modifier.fillMaxWidth().testTag("risk_initial_balance"),
                label = { Text(stringResource(R.string.risk_initial_balance)) },
                singleLine = true,
                enabled = !isSaving,
            )
            val drawdownLabel = stringResource(R.string.v2_risk_drawdown_stepper)
            val drawdownDisplay = drawdown.ifBlank { stringResource(R.string.v2_risk_not_configured) }
            val drawdownStep = stringResource(R.string.v2_risk_step_drawdown)
            TraderStepper(
                label = drawdownLabel,
                valueText = drawdownDisplay,
                modifier = Modifier.testTag("risk_drawdown_stepper"),
                onDecrement = { drawdown = RiskStepperValues.stepDrawdownPercent(drawdown, -1); onChanged() },
                onIncrement = { drawdown = RiskStepperValues.stepDrawdownPercent(drawdown, 1); onChanged() },
                canDecrement = !isSaving && RiskStepperValues.canDecreaseDrawdown(drawdown),
                canIncrement = !isSaving && RiskStepperValues.canIncreaseDrawdown(drawdown),
                stepAccessibilityDescription = drawdownStep,
                valueAccessibilityDescription = stringResource(
                    R.string.v2_stepper_value_description,
                    drawdownLabel, drawdownDisplay, drawdownStep, "0.01%", "100%",
                ),
            )

            saveError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("risk_settings_error"))
            }
            if (isSaving) {
                Text(savingMessage, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.testTag("risk_settings_saving"))
            } else if (saved) {
                Text(savedMessage, color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("risk_settings_success"))
            }
            Button(
                onClick = {
                    try {
                        val updated = TradeRiskSettings(daily, currency, trades, cooldown, account, balance, drawdown, weekly)
                        updated.rules()
                        isSaving = true
                        saveError = null
                        saved = false
                        scope.launch {
                            try {
                                onSave(updated)
                                saved = true
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                saveError = saveFailedMessage
                            } finally {
                                isSaving = false
                            }
                        }
                    } catch (_: IllegalArgumentException) {
                        saveError = invalidMessage
                        saved = false
                    }
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth().testTag("risk_settings_save"),
            ) {
                Text(stringResource(if (isSaving) R.string.v2_risk_saving else R.string.risk_save))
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
