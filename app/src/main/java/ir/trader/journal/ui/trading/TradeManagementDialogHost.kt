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
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.TradeEdit
import ir.trader.journal.domain.trading.TradeEditRecord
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
    localeTag: String,
    timezoneId: String,
    tradeEditHistory: List<TradeEditRecord>,
    tradeEditSaving: Boolean,
    tradeEditSaved: Boolean,
    tradeEditFeedback: String?,
    tradeEditFeedbackIsError: Boolean,
    manualMarkTarget: TradeRecord?,
    manualMarkSaving: Boolean,
    manualMarkSaved: Boolean,
    manualMarkFeedback: String?,
    manualMarkFeedbackIsError: Boolean,
    setupEditorVisible: Boolean,
    editingSetup: TradeSetup?,
    archiveSetupTarget: TradeSetup?,
    deleteTarget: TradeRecord?,
    onDismissEditingNotification: () -> Unit,
    onSaveEditingNotification: (Mt5PendingNotification, Mt5NotificationEvent) -> Unit,
    onDismissTradeEditor: () -> Unit,
    onSaveTrade: (TradeRecord) -> Unit,
    onSaveClosedTrade: (TradeEdit) -> Unit,
    onSaveManualMark: (Double?) -> Unit,
    onDismissManualMark: () -> Unit,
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
        val selected = editingTrade
        if (selected != null && (selected.closedAtEpochMillis != null || selected.exitPrice != null)) {
            TradeClosedEditDialog(
                trade = selected,
                history = tradeEditHistory,
                localeTag = localeTag,
                timezoneId = timezoneId,
                isSaving = tradeEditSaving,
                saved = tradeEditSaved,
                feedback = tradeEditFeedback,
                feedbackIsError = tradeEditFeedbackIsError,
                onDismiss = onDismissTradeEditor,
                onSave = onSaveClosedTrade,
            )
        } else {
            TradeEditorDialog(
                initial = selected,
                defaultSymbol = defaultSymbol,
                setups = setups,
                onDismiss = onDismissTradeEditor,
                onSave = onSaveTrade,
            )
        }
    }
    manualMarkTarget?.let { trade ->
        TradeManualMarkDialog(
            trade = trade,
            localeTag = localeTag,
            timezoneId = timezoneId,
            isSaving = manualMarkSaving,
            saved = manualMarkSaved,
            feedback = manualMarkFeedback,
            feedbackIsError = manualMarkFeedbackIsError,
            onDismiss = onDismissManualMark,
            onSave = onSaveManualMark,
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
            title = { Text("حذف معامله؟") },
            text = { Text("این رکورد از ژورنال محلی حذف می‌شود.") },
            confirmButton = {
                TextButton(onClick = { onConfirmDelete(trade) }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = onDismissDelete) { Text("انصراف") } },
        )
    }
}
