package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5TradeSide

@Composable
internal fun Mt5NotificationInboxSection(
    pendingNotifications: List<Mt5PendingNotification>,
    recentReviewedNotifications: List<Mt5PendingNotification>,
    mt5CaptureWarning: Mt5CaptureWarning?,
    onDismissMt5CaptureWarning: () -> Unit,
    onEditNotification: (Mt5PendingNotification) -> Unit,
    onImportAsOpenTrade: (Mt5PendingNotification) -> Unit,
    onImportAsCloseTrade: (Mt5PendingNotification) -> Unit,
    onReviewNotification: (String) -> Unit,
    onDiscardNotification: (String) -> Unit,
    onClearReviewedHistory: () -> Unit,
) {
            Card {
                Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    Text("اعلان‌های معاملاتی MT5", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "رویدادهای دریافت‌شده تا زمان تأیید شما در این صف می‌مانند؛ هیچ موردی خودکار به معامله نهایی تبدیل نمی‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    mt5CaptureWarning?.let { warning ->
                        Text(
                            text = stringResource(
                                id = when (warning) {
                                    Mt5CaptureWarning.QUEUE_FULL -> R.string.mt5_capture_warning_queue_full
                                    Mt5CaptureWarning.STORAGE_ERROR -> R.string.mt5_capture_warning_storage_error
                                },
                            ),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.testTag("mt5_capture_warning"),
                        )
                        TextButton(
                            onClick = onDismissMt5CaptureWarning,
                            modifier = Modifier.testTag("mt5_capture_warning_dismiss"),
                        ) {
                            Text(stringResource(R.string.mt5_capture_warning_dismiss))
                        }
                    }
                    Text("در انتظار بررسی: ${pendingNotifications.size}")
                    if (pendingNotifications.isEmpty()) {
                        TraderEmptyState(
                            "اعلان معاملاتی جدیدی در صف نیست.",
                            "اعلان‌های پشتیبانی‌شده فقط پس از رضایت و دسترسی Android دریافت می‌شوند و تا تأیید شما معامله‌ای ساخته نمی‌شود.",
                            Modifier.testTag("mt5_inbox_empty"),
                        )
                    }
                    pendingNotifications.forEach { event ->
                        Card {
                            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                                Text(
                                    "${event.symbol} • ${if (event.side == Mt5TradeSide.BUY) "خرید" else "فروش"} • ${event.eventKind.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text("حجم: ${formatTradePrice(event.volume)}  |  قیمت: ${event.price?.let(::formatTradePrice) ?: "—"}")
                                Text("SL: ${event.stopLoss?.let(::formatTradePrice) ?: "—"}  |  TP: ${event.takeProfit?.let(::formatTradePrice) ?: "—"}")
                                event.profit?.let { Text("سود/زیان اعلان: ${formatTradePrice(it)} ${event.profitCurrency.orEmpty()}") }
                                Text("Ticket: ${event.referenceTicket}", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                                    TextButton(onClick = { onEditNotification(event) }) { Text("اصلاح اطلاعات") }
                                    if (event.eventKind == Mt5EventKind.DEAL) {
                                        TextButton(onClick = { onImportAsOpenTrade(event) }) { Text("ثبت معامله باز") }
                                        TextButton(onClick = { onImportAsCloseTrade(event) }) { Text("ثبت خروج") }
                                    }
                                    TextButton(onClick = { onReviewNotification(event.id) }) { Text("بررسی شد") }
                                    TextButton(onClick = { onDiscardNotification(event.id) }) { Text("حذف") }
                                }
                            }
                        }
                    }
                }
            }
            if (recentReviewedNotifications.isNotEmpty()) {
                Card {
                    Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        ) {
                            Text("تاریخچه اعلان‌های بررسی‌شده", style = MaterialTheme.typography.titleMedium)
                            TextButton(
                                onClick = { onClearReviewedHistory() },
                                modifier = Modifier.testTag("mt5_clear_reviewed_history"),
                            ) {
                                Text("پاک‌سازی تاریخچه")
                            }
                        }
                        recentReviewedNotifications.forEach { event ->
                            Text(
                                "${event.symbol} • ${if (event.side == Mt5TradeSide.BUY) "خرید" else "فروش"} • Ticket ${event.referenceTicket} • ${event.eventKind.name}",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
}
