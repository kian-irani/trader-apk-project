package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import ir.trader.journal.R
import ir.trader.journal.domain.model.InstrumentMetadata
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountMetadata
import ir.trader.journal.domain.trading.PositionSizeCalculator
import ir.trader.journal.domain.trading.PositionSizeEstimate
import ir.trader.journal.domain.trading.PositionSizeUnavailableReason
import ir.trader.journal.ui.theme.TraderSpacing
import java.math.BigDecimal

@Composable
fun TradePositionSizePreview(
    trade: TradeRecord,
    accounts: List<TradingAccountMetadata>,
    instruments: List<InstrumentMetadata>,
    nowEpochMillis: Long,
) {
    val estimate = remember(trade, accounts, instruments, nowEpochMillis) {
        val account = accounts.singleOrNull { candidate ->
            trade.accountAlias?.let(TradingAccountMetadata::normalizeAccountAlias) == candidate.normalizedAccountAlias
        }
        val instrument = instruments.singleOrNull { it.symbol == trade.symbol }
        PositionSizeCalculator.calculate(trade, account, instrument, nowEpochMillis)
    }
    Column(
        modifier = Modifier.fillMaxWidth().testTag("trade_position_size_${trade.id}"),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
    ) {
        Text(stringResource(R.string.position_size_preview_title), style = MaterialTheme.typography.labelLarge)
        when (estimate) {
            is PositionSizeEstimate.Unavailable -> Text(
                unavailableMessage(estimate.reason),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("trade_position_size_unavailable_${trade.id}"),
            )
            is PositionSizeEstimate.Available -> {
                Text(
                    stringResource(
                        R.string.position_size_preview_value,
                        formatSizeNumber(estimate.lots),
                        formatSizeNumber(estimate.estimatedStopLossAmount),
                        estimate.currencyCode,
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.testTag("trade_position_size_value_${trade.id}"),
                )
                Text(
                    stringResource(
                        R.string.position_size_preview_budget,
                        formatSizeNumber(estimate.capitalAmount),
                        formatSizeNumber(estimate.riskAmount),
                        formatSizeNumber(estimate.stopTicks),
                        estimate.currencyCode,
                    ),
                    style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (estimate.wasCappedAtMaximum) {
                    Text(
                        stringResource(R.string.position_size_capped_maximum),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.testTag("trade_position_size_capped_${trade.id}"),
                    )
                }
            }
        }
        Text(
            stringResource(R.string.position_size_advisory_disclaimer),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun unavailableMessage(reason: PositionSizeUnavailableReason): String = when (reason) {
    PositionSizeUnavailableReason.ACCOUNT_LABEL_MISSING -> stringResource(R.string.position_size_account_label_missing)
    PositionSizeUnavailableReason.ACCOUNT_METADATA_MISSING -> stringResource(R.string.position_size_account_metadata_missing)
    PositionSizeUnavailableReason.ACCOUNT_METADATA_UNCONFIRMED -> stringResource(R.string.position_size_metadata_unconfirmed)
    PositionSizeUnavailableReason.ACCOUNT_CURRENCY_MISSING -> stringResource(R.string.position_size_account_currency_missing)
    PositionSizeUnavailableReason.CAPITAL_BASIS_NOT_SELECTED -> stringResource(R.string.position_size_capital_basis_missing)
    PositionSizeUnavailableReason.CAPITAL_AMOUNT_MISSING -> stringResource(R.string.position_size_capital_amount_missing)
    PositionSizeUnavailableReason.RISK_PERCENT_MISSING -> stringResource(R.string.position_size_risk_percent_missing)
    PositionSizeUnavailableReason.INSTRUMENT_METADATA_MISSING -> stringResource(R.string.position_size_instrument_metadata_missing)
    PositionSizeUnavailableReason.INSTRUMENT_METADATA_UNCONFIRMED -> stringResource(R.string.position_size_metadata_unconfirmed)
    PositionSizeUnavailableReason.INSTRUMENT_SPECIFICATION_INCOMPLETE -> stringResource(R.string.position_size_instrument_metadata_incomplete)
    PositionSizeUnavailableReason.CURRENCY_MISMATCH -> stringResource(R.string.position_size_currency_mismatch)
    PositionSizeUnavailableReason.STOP_LOSS_MISSING -> stringResource(R.string.position_size_stop_loss_missing)
    PositionSizeUnavailableReason.INVALID_STOP_DISTANCE -> stringResource(R.string.position_size_stop_distance_invalid)
    PositionSizeUnavailableReason.STOP_DISTANCE_NOT_TICK_MULTIPLE -> stringResource(R.string.position_size_stop_tick_mismatch)
    PositionSizeUnavailableReason.INVALID_MONETARY_RESULT -> stringResource(R.string.position_size_calculation_invalid)
    PositionSizeUnavailableReason.BELOW_MINIMUM_LOT -> stringResource(R.string.position_size_below_minimum_lot)
}

private fun formatSizeNumber(value: Double): String =
    BigDecimal.valueOf(value).stripTrailingZeros().toPlainString()
