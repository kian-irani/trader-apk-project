package ir.trader.journal.ui.trading

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.ui.trading.TradeEditorDialog
import ir.trader.journal.ui.trading.TradeSetupEditorDialog
import ir.trader.journal.ui.trading.Mt5InboxEditDialog

@Composable
internal fun TradeManagementDialogHost(
    editingNotification: Mt5PendingNotification?,
    tradeEditorVisible: Boolean,
    editingTrade: TradeRecord?,
    defaultSymbol: String,
    setups: List<TradeSetup>,
    accountProfiles: List<TradingAccountProfile> = emptyList(),
    instrumentProfiles: List<TradingInstrumentProfile> = emptyList(),
    setupEditorVisible: Boolean,
    editingSetup: TradeSetup?,
    archiveSetupTarget: TradeSetup?,
    deleteTarget: TradeRecord?,
    onDismissEditingNotification: () -> Unit,
    onSaveEditingNotification: (Mt5PendingNotification, Mt5NotificationEvent) -> Unit,
    onDismissTradeEditor: () -> Unit,
    onSaveTrade: (TradeRecord) -> Unit,
    onDismissSetupEditor: () -> Unit,
    onSaveSetup: (TradeSetup) -> Unit,
    onDismissArchive: () -> Unit,
    onConfirmArchive: (TradeSetup) -> Unit,
    onDismissDelete: () -> Unit,
    onConfirmDelete: (TradeRecord) -> Unit,
) {
    editingNotification?.let { notification ->
        Mt5InboxEditDialog(
            initial = notification,
            onDismiss = onDismissEditingNotification,
            onSave = { onSaveEditingNotification(notification, it) },
        )
    }
    if (tradeEditorVisible) {
        TradeEditorDialog(
            initial = editingTrade,
            defaultSymbol = defaultSymbol,
            setups = setups,
            accountProfiles = accountProfiles,
            instrumentProfiles = instrumentProfiles,
            onDismiss = onDismissTradeEditor,
            onSave = onSaveTrade,
        )
    }
    if (setupEditorVisible) {
        TradeSetupEditorDialog(
            initial = editingSetup,
            onDismiss = onDismissSetupEditor,
            onSave = onSaveSetup,
        )
    }
    archiveSetupTarget?.let { setup ->
        AlertDialog(
            onDismissRequest = onDismissArchive,
            title = { Text(stringResource(R.string.trade_setup_archive_title)) },
            text = { Text(stringResource(R.string.trade_setup_archive_message, setup.name)) },
            confirmButton = {
                TextButton(
                    onClick = { onConfirmArchive(setup) },
                    modifier = Modifier.testTag("trade_setup_confirm_archive"),
                ) { Text(stringResource(R.string.trade_setup_archive)) }
            },
            dismissButton = { TextButton(onClick = onDismissArchive) { Text(stringResource(R.string.cancel)) } },
        )
    }
    deleteTarget?.let { trade ->
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text(stringResource(R.string.trade_management_delete_title)) },
            text = { Text(stringResource(R.string.trade_management_delete_message)) },
            confirmButton = {
                TextButton(onClick = { onConfirmDelete(trade) }) { Text(stringResource(R.string.trade_delete_action)) }
            },
            dismissButton = { TextButton(onClick = onDismissDelete) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
