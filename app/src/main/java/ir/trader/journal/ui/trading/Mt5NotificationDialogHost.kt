package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.trader.journal.R
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.Mt5JournalChangePreview
import ir.trader.journal.domain.trading.Mt5JournalChangePreviewBuilder
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5TradeSide
import ir.trader.journal.domain.trading.filterMt5CloseCandidates
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.trading.formatTradePrice

@Composable
internal fun Mt5NotificationDialogHost(
    showClearHistoryConfirmation: Boolean,
    importOpenTarget: Mt5PendingNotification?,
    importCloseTarget: Mt5PendingNotification?,
    trades: List<TradeRecord>,
    onDismissClearHistory: () -> Unit,
    onConfirmClearHistory: () -> Unit,
    onDismissImportOpen: () -> Unit,
    onConfirmImportOpen: (Mt5PendingNotification) -> Unit,
    onDismissImportClose: () -> Unit,
    onConfirmImportClose: (Mt5PendingNotification, String) -> Unit,
) {
    if (showClearHistoryConfirmation) {
        AlertDialog(
            onDismissRequest = onDismissClearHistory,
            title = { Text(stringResource(R.string.mt5_clear_history_title)) },
            text = { Text(stringResource(R.string.mt5_clear_history_warning)) },
            confirmButton = {
                TextButton(
                    onClick = onConfirmClearHistory,
                    modifier = Modifier.testTag("mt5_confirm_clear_reviewed_history"),
                ) { Text(stringResource(R.string.mt5_clear_history_action)) }
            },
            dismissButton = {
                TextButton(onClick = onDismissClearHistory) { Text(stringResource(R.string.mt5_cancel)) }
            },
        )
    }
    importOpenTarget?.let { notification ->
        AlertDialog(
            onDismissRequest = onDismissImportOpen,
            title = { Text(stringResource(R.string.mt5_import_open_title)) },
            text = {
                Text(
                    stringResource(R.string.mt5_import_open_details, notification.symbol, stringResource(if (notification.side == Mt5TradeSide.BUY) R.string.mt5_side_buy else R.string.mt5_side_sell), notification.price?.let(::formatTradePrice) ?: stringResource(R.string.mt5_no_price), formatTradePrice(notification.volume)),
                )
            },
            confirmButton = {
                TextButton(onClick = { onConfirmImportOpen(notification) }) { Text(stringResource(R.string.mt5_confirm_import)) }
            },
            dismissButton = { TextButton(onClick = onDismissImportOpen) { Text(stringResource(R.string.mt5_cancel)) } },
        )
    }
    importCloseTarget?.let { notification ->
        val candidates = filterMt5CloseCandidates(notification, trades)
        var selectedTradeId by remember(notification) { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = onDismissImportClose,
            title = { Text(stringResource(R.string.mt5_import_close_title)) },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                ) {
                    Text(stringResource(R.string.mt5_import_close_event, notification.symbol, notification.price?.let(::formatTradePrice) ?: stringResource(R.string.mt5_not_recorded)))
                    Text(stringResource(R.string.mt5_account_reference, notification.accountTicket, notification.referenceTicket))
                    Text(stringResource(R.string.mt5_account_scope_warning))
                    if (candidates.isEmpty()) {
                        Text(stringResource(R.string.mt5_no_close_candidate))
                    } else {
                        Text(stringResource(R.string.mt5_choose_close_candidate))
                        candidates.forEach { trade ->
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                RadioButton(
                                    selected = selectedTradeId == trade.id,
                                    onClick = { selectedTradeId = trade.id },
                                    modifier = Modifier.testTag("mt5_close_candidate_" + trade.id),
                                )
                                val accountLabel = trade.mt5AccountTicket?.let {
                                    stringResource(R.string.mt5_masked_account, it.takeLast(4))
                                } ?: stringResource(R.string.mt5_unlinked_trade)
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        stringResource(R.string.mt5_close_candidate_details, stringResource(if (trade.direction == TradeDirection.BUY) R.string.mt5_side_buy else R.string.mt5_side_sell), formatTradePrice(trade.entryPrice), trade.volume?.let(::formatTradePrice) ?: "—"),
                                    )
                                    Text(
                                        stringResource(R.string.mt5_journal_account, trade.accountAlias?.takeIf(String::isNotBlank) ?: stringResource(R.string.mt5_unknown_account)),
                                    )
                                    Text(accountLabel)
                                }
                            }
                        }
                    }
                    candidates.firstOrNull { it.id == selectedTradeId }?.let { selected ->
                        (Mt5JournalChangePreviewBuilder.build(selected, notification) as? Mt5JournalChangePreview.Ready)
                            ?.let { preview -> Mt5ChangePreviewCard(preview) }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = selectedTradeId != null && candidates.isNotEmpty(),
                    onClick = {
                        selectedTradeId?.let { onConfirmImportClose(notification, it) }
                    },
                ) { Text(stringResource(R.string.mt5_confirm_exit)) }
            },
            dismissButton = { TextButton(onClick = onDismissImportClose) { Text(stringResource(R.string.mt5_cancel)) } },
        )
    }
}
