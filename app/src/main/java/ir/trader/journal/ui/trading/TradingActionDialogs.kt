package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.trading.Mt5JournalChangePreview
import ir.trader.journal.domain.trading.Mt5JournalChangePreviewBuilder
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5TradeSide
import ir.trader.journal.domain.trading.filterMt5CloseCandidates
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup

@Composable
internal fun TradingActionDialogs(
    showClearHistoryConfirmation: Boolean,
    onDismissClearHistory: () -> Unit,
    onConfirmClearHistory: () -> Unit,
    importOpenTarget: Mt5PendingNotification?,
    onDismissImportOpen: () -> Unit,
    onImportOpenTrade: (String) -> Unit,
    importCloseTarget: Mt5PendingNotification?,
    trades: List<TradeRecord>,
    onDismissImportClose: () -> Unit,
    onImportCloseTrade: (String, String) -> Unit,
    editingNotification: Mt5PendingNotification?,
    onDismissEditingNotification: () -> Unit,
    onEditNotification: (String, Mt5NotificationEvent) -> Unit,
    showEditor: Boolean,
    editing: TradeRecord?,
    primarySymbol: String,
    setups: List<TradeSetup>,
    onDismissEditor: () -> Unit,
    onSaveTrade: (TradeRecord) -> Unit,
    setupEditorVisible: Boolean,
    editingSetup: TradeSetup?,
    onDismissSetupEditor: () -> Unit,
    onSaveSetup: (TradeSetup) -> Unit,
    archiveSetupTarget: TradeSetup?,
    onDismissArchiveSetup: () -> Unit,
    onArchiveSetup: (String) -> Unit,
    deleteTarget: TradeRecord?,
    onDismissDeleteTrade: () -> Unit,
    onDeleteTrade: (String) -> Unit,
) {
        if (showClearHistoryConfirmation) {
            AlertDialog(
                onDismissRequest = onDismissClearHistory,
                title = { Text("پاک‌سازی تاریخچه اعلان‌ها") },
                text = { Text("فقط رویدادهای بررسی‌شده حذف می‌شوند؛ اعلان‌های در انتظار بررسی باقی می‌مانند.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onClearReviewedHistory()
                            showClearHistoryConfirmation = false
                        },
                        modifier = Modifier.testTag("mt5_confirm_clear_reviewed_history"),
                    ) { Text("پاک‌سازی") }
                },
                dismissButton = {
                    TextButton(onClick = onDismissClearHistory) {
                        Text("انصراف")
                    }
                },
            )
        }
        importOpenTarget?.let { notification ->
            AlertDialog(
                onDismissRequest = onDismissImportOpen,
                title = { Text("ثبت به‌عنوان معامله باز") },
                text = {
                    Text(
                        "${notification.symbol} • ${if (notification.side == Mt5TradeSide.BUY) "خرید" else "فروش"}\n" +
                            "قیمت ورود: ${notification.price?.let(::formatTradePrice) ?: "بدون قیمت"}\n" +
                            "حجم: ${formatTradePrice(notification.volume)}\n" +
                            "این رویداد با تأیید شما به‌عنوان معامله جدید ثبت می‌شود.",
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        onImportOpenTrade(notification.id)
                        importOpenTarget = null
                    }) { Text("تأیید و ثبت") }
                },
                dismissButton = { TextButton(onClick = onDismissImportOpen) { Text("انصراف") } },
            )
        }
        importCloseTarget?.let { notification ->
            val candidates = filterMt5CloseCandidates(notification, trades)
            var selectedTradeId by remember(notification) { mutableStateOf<String?>(null) }
            AlertDialog(
                onDismissRequest = onDismissImportClose,
                title = { Text("ثبت خروج روی معامله موجود") },
                text = {
                    Column(
                        modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                    ) {
                        Text("رویداد ${notification.symbol} با قیمت ${notification.price?.let(::formatTradePrice) ?: "ثبت‌نشده"}")
                        Text(
                            "حساب MT5: ${notification.accountTicket} • تیکت مرجع: ${notification.referenceTicket}",
                        )
                        Text("معاملات متصل به حساب دیگر نمایش داده نمی‌شوند؛ معاملات دستی/قدیمی بدون پیوند حساب فقط با انتخاب صریح شما قابل بررسی‌اند.")
                        if (candidates.isEmpty()) {
                            Text("معامله باز سازگار با نماد، حساب، زمان و حجم کامل پیدا نشد. رویداد را در صف نگه دارید یا اطلاعات معامله را بررسی کنید.")
                        } else {
                            Text("معامله‌ای را که این اعلان می‌بندد انتخاب کنید:")
                            candidates.forEach { trade ->
                                Row(
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                ) {
                                    RadioButton(
                                        selected = selectedTradeId == trade.id,
                                        onClick = { selectedTradeId = trade.id },
                                        modifier = Modifier.testTag("mt5_close_candidate_" + trade.id),
                                    )
                                    val accountLabel = trade.mt5AccountTicket?.let {
                                        "حساب MT5 ••••${it.takeLast(4)}"
                                    } ?: "معامله دستی/قدیمی؛ حساب MT5 پیوند نشده"
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            "${if (trade.direction == TradeDirection.BUY) "خرید" else "فروش"} • ورود ${formatTradePrice(trade.entryPrice)} • حجم ${trade.volume?.let(::formatTradePrice) ?: "—"}",
                                        )
                                        Text(
                                            "حساب ژورنال: ${trade.accountAlias?.takeIf(String::isNotBlank) ?: "مشخص‌نشده"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Text(
                                            accountLabel,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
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
                            selectedTradeId?.let { onImportCloseTrade(notification.id, it) }
                            importCloseTarget = null
                        },
                    ) { Text("تأیید خروج") }
                },
                dismissButton = { TextButton(onClick = onDismissImportClose) { Text("انصراف") } },
            )
        }
        editingNotification?.let { notification ->
            Mt5InboxEditDialog(
                initial = notification,
                onDismiss = onDismissEditingNotification,
                onSave = { event ->
                    onEditNotification(notification.id, event)
                },
            )
        }
        if (showEditor) {
            TradeEditorDialog(
                initial = editing,
                defaultSymbol = primarySymbol,
                setups = setups,
                onDismiss = onDismissEditor,
                onSave = onSaveTrade,
            )
        }
        if (setupEditorVisible) {
            TradeSetupEditorDialog(
                initial = editingSetup,
                onDismiss = onDismissSetupEditor,
                onSave = { setup ->
                    onSaveSetup(setup)
                    setupEditorVisible = false
                    editingSetup = null
                },
            )
        }
        archiveSetupTarget?.let { setup ->
            AlertDialog(
                onDismissRequest = onDismissArchiveSetup,
                title = { Text(stringResource(R.string.trade_setup_archive_title)) },
                text = { Text(stringResource(R.string.trade_setup_archive_message, setup.name)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onArchiveSetup(setup.id)
                            archiveSetupTarget = null
                        },
                        modifier = Modifier.testTag("trade_setup_confirm_archive"),
                    ) { Text(stringResource(R.string.trade_setup_archive)) }
                },
                dismissButton = { TextButton(onClick = onDismissArchiveSetup) { Text(stringResource(R.string.cancel)) } },
            )
        }
        deleteTarget?.let { trade ->
            AlertDialog(
                onDismissRequest = onDismissDeleteTrade,
                title = { Text("حذف معامله؟") },
                text = { Text("این رکورد از ژورنال محلی حذف می‌شود.") },
                confirmButton = { TextButton(onClick = { onDeleteTrade(trade.id); onDismissDeleteTrade() }) { Text("حذف") } },
                dismissButton = { TextButton(onClick = onDismissDeleteTrade) { Text("انصراف") } },
            )
        }
}
