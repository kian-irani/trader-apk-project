package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.domain.model.PropFirmRiskProfile
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.RuleEvaluation
import ir.trader.journal.domain.trading.RuleStatus
import ir.trader.journal.domain.trading.TradeRiskRule
import ir.trader.journal.domain.trading.TradeRiskRuleEvaluator
import ir.trader.journal.ui.theme.TraderSpacing
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.delay

@Composable
fun TradeRiskBanner(
    trades: List<TradeRecord>,
    profiles: List<PropFirmRiskProfile>,
    timezoneId: String,
    nowEpochMillis: Long,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val zone = remember(timezoneId) { ZoneId.of(timezoneId) }
    val liveNowEpochMillis by produceState(initialValue = nowEpochMillis) {
        while (true) {
            delay(30_000L)
            value = System.currentTimeMillis()
        }
    }
    val evaluations = remember(trades, profiles, zone, liveNowEpochMillis) {
        val now = Instant.ofEpochMilli(liveNowEpochMillis)
        profiles.associateWith { profile ->
            TradeRiskRuleEvaluator.evaluate(profile.toRules(), trades, now, zone)
        }
    }

    Card(modifier = modifier.fillMaxWidth().testTag("trade_risk_banner")) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Text(stringResource(R.string.risk_banner_title), style = MaterialTheme.typography.titleMedium)
            if (isLoading) {
                Text(
                    stringResource(R.string.risk_banner_loading),
                    modifier = Modifier.testTag("trade_risk_loading"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (profiles.isEmpty()) {
                Text(
                    stringResource(R.string.risk_banner_unconfigured),
                    modifier = Modifier.testTag("trade_risk_unconfigured"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                profiles.forEach { profile ->
                    Column(
                        modifier = Modifier.fillMaxWidth().testTag("trade_risk_profile_${profile.id}"),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(profile.name, style = MaterialTheme.typography.titleSmall)
                            profile.currencyCode?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Text(
                            stringResource(R.string.risk_profile_source_display, profile.sourceLabel),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.testTag("trade_risk_source_${profile.id}"),
                        )
                        val profileEvaluations = evaluations[profile].orEmpty()
                        if (profileEvaluations.isEmpty()) {
                            Text(
                                stringResource(R.string.risk_banner_no_rules),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            profileEvaluations.forEachIndexed { index, evaluation ->
                                RiskRuleStatusRow(evaluation, profile.id, index)
                            }
                        }
                    }
                }
            }
            Text(
                stringResource(R.string.risk_profile_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun RiskRuleStatusRow(
    evaluation: RuleEvaluation,
    profileId: String,
    index: Int,
) {
    val ruleLabel = when (evaluation.rule) {
        is TradeRiskRule.DailyLossLimit -> R.string.risk_rule_daily
        is TradeRiskRule.WeeklyLossLimit -> R.string.risk_rule_weekly
        is TradeRiskRule.DailyDrawdownLimit -> R.string.risk_rule_daily_drawdown
        is TradeRiskRule.OverallDrawdownLimit -> R.string.risk_rule_overall
        is TradeRiskRule.MaxTradesPerDay -> R.string.risk_rule_max_trades
        is TradeRiskRule.CooldownAfterLoss -> R.string.risk_rule_cooldown
    }
    val statusLabel = when {
        evaluation.rule is TradeRiskRule.CooldownAfterLoss && evaluation.status == RuleStatus.BREACHED ->
            R.string.risk_status_cooldown
        evaluation.status == RuleStatus.OK -> R.string.risk_status_ok
        evaluation.status == RuleStatus.WARNING -> R.string.risk_status_warning
        evaluation.status == RuleStatus.BREACHED -> R.string.risk_status_breached
        else -> R.string.risk_status_unknown
    }
    val statusColor = when (evaluation.status) {
        RuleStatus.OK -> MaterialTheme.colorScheme.primary
        RuleStatus.WARNING -> MaterialTheme.colorScheme.tertiary
        RuleStatus.BREACHED -> MaterialTheme.colorScheme.error
        RuleStatus.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = Modifier.fillMaxWidth().testTag("trade_risk_rule_${profileId}_$index"),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(ruleLabel), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(statusLabel),
                style = MaterialTheme.typography.labelSmall,
                color = statusColor,
                modifier = Modifier.testTag("trade_risk_status_${profileId}_$index"),
            )
        }
        Text(
            formatRiskMeasurement(evaluation),
            modifier = Modifier.weight(1f).testTag("trade_risk_measurement_${profileId}_$index"),
            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
            color = statusColor,
        )
    }
}

@Composable
private fun formatRiskMeasurement(evaluation: RuleEvaluation): String {
    val observed = evaluation.observed?.let(::displayRiskNumber) ?: "—"
    val limit = displayRiskNumber(evaluation.limit)
    return when (val rule = evaluation.rule) {
        is TradeRiskRule.DailyLossLimit ->
            stringResource(R.string.risk_rule_measurement, stringResource(R.string.risk_value_amount, observed, rule.currencyCode), stringResource(R.string.risk_value_amount, limit, rule.currencyCode))
        is TradeRiskRule.WeeklyLossLimit ->
            stringResource(R.string.risk_rule_measurement, stringResource(R.string.risk_value_amount, observed, rule.currencyCode), stringResource(R.string.risk_value_amount, limit, rule.currencyCode))
        is TradeRiskRule.DailyDrawdownLimit ->
            stringResource(R.string.risk_rule_measurement, stringResource(R.string.risk_value_amount, observed, rule.currencyCode), stringResource(R.string.risk_value_amount, limit, rule.currencyCode))
        is TradeRiskRule.OverallDrawdownLimit ->
            stringResource(R.string.risk_rule_measurement, stringResource(R.string.risk_value_amount, observed, rule.currencyCode), stringResource(R.string.risk_value_amount, limit, rule.currencyCode))
        is TradeRiskRule.MaxTradesPerDay ->
            stringResource(R.string.risk_value_count, observed, limit)
        is TradeRiskRule.CooldownAfterLoss ->
            stringResource(R.string.risk_value_minutes, observed, limit)
    }
}

private fun displayRiskNumber(value: Double): String =
    BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
