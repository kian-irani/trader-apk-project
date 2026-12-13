package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.domain.model.TradeEditHistory
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.presentation.TraderPresentation
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.util.DateFormatter

@Composable
internal fun TradeEditHistoryDialog(
    trade: TradeRecord,
    history: List<TradeEditHistory>,
    isLoading: Boolean,
    error: String?,
    timezoneId: String,
    localeTag: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    val notRecorded = stringResource(R.string.v2_trade_edit_history_empty_value)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.v2_trade_edit_history_title)) },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .testTag("trade_edit_history_content"),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
            ) {
                Text(trade.symbol, style = MaterialTheme.typography.titleMedium)
                when {
                    isLoading -> Text(
                        stringResource(R.string.v2_trade_edit_history_loading),
                        modifier = Modifier.testTag("trade_edit_history_loading"),
                    )
                    error != null -> {
                        Text(
                            error,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("trade_edit_history_error"),
                        )
                        TextButton(onClick = onRetry, modifier = Modifier.testTag("trade_edit_history_retry")) {
                            Text(stringResource(R.string.v2_trade_history_retry))
                        }
                    }
                    history.isEmpty() -> Text(
                        stringResource(R.string.v2_trade_edit_history_empty),
                        modifier = Modifier.testTag("trade_edit_history_empty"),
                    )
                    else -> history.forEach { edit ->
                        Card(
                            Modifier
                                .fillMaxWidth()
                                .testTag("trade_edit_history_revision_${edit.revision}"),
                        ) {
                            Column(
                                Modifier.padding(TraderSpacing.md),
                                verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                            ) {
                                Text(
                                    stringResource(R.string.v2_trade_edit_history_revision, edit.revision),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    stringResource(
                                        R.string.v2_trade_edit_history_edited_at,
                                        DateFormatter.dateTime(edit.editedAtEpochMillis, timezoneId, localeTag),
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                SnapshotBlock(
                                    title = stringResource(R.string.v2_trade_edit_history_before),
                                    trade = edit.before,
                                    emptyValue = notRecorded,
                                )
                                SnapshotBlock(
                                    title = stringResource(R.string.v2_trade_edit_history_after),
                                    trade = edit.after,
                                    emptyValue = notRecorded,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.testTag("trade_edit_history_close")) {
                Text(stringResource(R.string.v2_trade_history_close))
            }
        },
    )
}

@Composable
private fun SnapshotBlock(
    title: String,
    trade: TradeRecord,
    emptyValue: String,
) {
    val currency = trade.profitCurrencyCode ?: stringResource(R.string.report_currency_unknown)
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
        Text(title, style = MaterialTheme.typography.labelLarge)
        Text(stringResource(R.string.v2_trade_edit_history_entry, formatTradePrice(trade.entryPrice)))
        Text(stringResource(R.string.v2_trade_edit_history_stop, trade.stopLoss?.let(::formatTradePrice) ?: emptyValue))
        Text(stringResource(R.string.v2_trade_edit_history_exit, trade.exitPrice?.let(::formatTradePrice) ?: emptyValue))
        Text(
            stringResource(
                R.string.v2_trade_edit_history_pnl,
                TraderPresentation.formatSigned(trade.profitLoss, suffix = " $currency"),
            ),
        )
    }
}
