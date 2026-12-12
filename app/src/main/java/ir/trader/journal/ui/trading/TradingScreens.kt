package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.RadioButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderLoadingState
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5TradeSide
import ir.trader.journal.domain.trading.filterMt5CloseCandidates
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.TradeChecklist
import ir.trader.journal.domain.trading.TradeNotesCodec
import ir.trader.journal.domain.trading.TradeRiskCalculator
import ir.trader.journal.domain.trading.TradeAnalytics
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import java.time.Instant
import java.util.Currency
import java.util.Locale


@Composable
private fun TradeSummaryMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.heightIn(min = 76.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.md),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun TradingScreen(
    trades: List<TradeRecord>,
    primarySymbol: String,
    isLoading: Boolean,
    onSaveTrade: (TradeRecord) -> Unit,
    onDeleteTrade: (String) -> Unit,
    pendingNotifications: List<Mt5PendingNotification> = emptyList(),
    recentReviewedNotifications: List<Mt5PendingNotification> = emptyList(),
    onReviewNotification: (String) -> Unit = {},
    onDiscardNotification: (String) -> Unit = {},
    onEditNotification: (String, Mt5NotificationEvent) -> Unit = { _, _ -> },
    onImportAsOpenTrade: (String) -> Unit = {},
    onImportAsCloseTrade: (String, String) -> Unit = { _, _ -> },
    onClearReviewedHistory: () -> Unit = {},
    mt5CaptureWarning: Mt5CaptureWarning? = null,
    onDismissMt5CaptureWarning: () -> Unit = {},
    showSessionClock: Boolean = false,
    brokerUtcOffsetHours: Int? = null,
) {
    var editing by remember { mutableStateOf<TradeRecord?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<TradeRecord?>(null) }
    var editingNotification by remember { mutableStateOf<Mt5PendingNotification?>(null) }
    var importOpenTarget by remember { mutableStateOf<Mt5PendingNotification?>(null) }
    var importCloseTarget by remember { mutableStateOf<Mt5PendingNotification?>(null) }
    var showClearHistoryConfirmation by remember { mutableStateOf(false) }
    val closed = trades.filter { it.closedAtEpochMillis != null || it.exitPrice != null }
    val closedGroups = TradeAnalytics.groupByAccountAndCurrency(closed)

    Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
        TraderSectionHeader(
            title = "برنامه‌ریزی و ژورنال معاملات",
            subtitle = "ثبت دستی و محلی؛ هیچ سفارش یا پوزیشنی از این صفحه ارسال یا تغییر داده نمی‌شود.",
        )
        if (showSessionClock) {
            val sessionNow by produceState(initialValue = Instant.now()) {
                while (true) {
                    delay(30_000L)
                    value = Instant.now()
                }
            }
            SessionClockCard(
                now = sessionNow,
                serverUtcOffsetMinutes = brokerUtcOffsetHours?.times(60),
            )
        }
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
                Text("خلاصه معاملات بسته‌شده", style = MaterialTheme.typography.titleMedium)
                val scoredCount = closedGroups.sumOf { it.summary.scoredTradeCount }
                val winCount = closedGroups.sumOf { it.summary.wins }
                val overallWinRate = if (scoredCount == 0) null else winCount * 100.0 / scoredCount
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TradeSummaryMetricCard(
                        label = "معاملات بسته",
                        value = closed.size.toString(),
                        modifier = Modifier.weight(1f).testTag("trade_metric_closed"),
                    )
                    TradeSummaryMetricCard(
                        label = "نتیجه معتبر",
                        value = scoredCount.toString(),
                        modifier = Modifier.weight(1f).testTag("trade_metric_scored"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TradeSummaryMetricCard(
                        label = "تعداد برد",
                        value = winCount.toString(),
                        modifier = Modifier.weight(1f).testTag("trade_metric_wins"),
                    )
                    TradeSummaryMetricCard(
                        label = "نرخ برد",
                        value = overallWinRate?.let { formatTradePercent(it) + "%" } ?: "—",
                        modifier = Modifier.weight(1f).testTag("trade_metric_win_rate"),
                    )
                }
                Text("دارای ارز معتبر: ${closed.count { it.profitLoss != null && it.profitCurrencyCode != null }}  |  P/L بدون ارز: ${closed.count { it.profitLoss != null && it.profitCurrencyCode == null }}", style = MaterialTheme.typography.bodySmall)
                if (closedGroups.isEmpty()) {
                    TraderEmptyState(
                        "هنوز نتیجهٔ مالی ثبت نشده است.",
                        "پس از ثبت خروج و مقدار سود یا زیان همراه با ارز معتبر، خلاصه عملکرد اینجا نمایش داده می‌شود.",
                        Modifier.testTag("trading_results_empty"),
                    )
                } else {
                    closedGroups.forEach { group ->
                        Text(
                            "حساب: ${group.accountAlias ?: "مشخص‌نشده"}  •  ارز: ${group.profitCurrencyCode ?: "نامشخص"}",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Text(
                            "خالص: ${if (group.summary.scoredTradeCount == 0) "—" else formatTradePrice(group.summary.netProfit)}  •  برد: ${group.summary.wins}  •  نرخ برد: ${group.summary.winRatePercent?.let { formatTradePercent(it) + "%" } ?: "—"}",
                        )
                    }
                }
                Text(
                    "سود/زیان فقط در همان حساب و ارز جمع می‌شود؛ مقادیر با ارز نامشخص در گروه جدا می‌مانند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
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
                                TextButton(onClick = { editingNotification = event }) { Text("اصلاح اطلاعات") }
                                if (event.eventKind == Mt5EventKind.DEAL) {
                                    TextButton(onClick = { importOpenTarget = event }) { Text("ثبت معامله باز") }
                                    TextButton(onClick = { importCloseTarget = event }) { Text("ثبت خروج") }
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
                            onClick = { showClearHistoryConfirmation = true },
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
        Button(onClick = { editing = null; showEditor = true }, modifier = Modifier.fillMaxWidth().testTag("trade_add")) {
            Text("ثبت معامله")
        }
        if (isLoading) TraderLoadingState("در حال بارگذاری معاملات…", testTag = "trading_loading")
        else if (trades.isEmpty()) TraderEmptyState(
            title = "هنوز معامله‌ای ثبت نشده است.",
            message = "پس از بررسی و ثبت دستی یک معامله، تاریخچه و گزارش آن در همین صفحه نمایش داده می‌شود.",
            modifier = Modifier.testTag("trading_empty_state"),
        )
        else LazyColumn(modifier = Modifier.heightIn(max = 480.dp).testTag("trade_list"), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            items(trades, key = { it.id }) { trade ->
                val metrics = TradeRiskCalculator.calculate(trade)
                Card {
                    Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        Text("${trade.symbol} • ${if (trade.direction == TradeDirection.BUY) "خرید" else "فروش"}",
                            style = MaterialTheme.typography.titleMedium)
                        trade.accountAlias?.let { Text("حساب: $it", style = MaterialTheme.typography.bodySmall) }
                        Text("ورود: ${formatTradePrice(trade.entryPrice)}  |  حد ضرر: ${trade.stopLoss?.let(::formatTradePrice) ?: "—"}  |  هدف: ${trade.takeProfit?.let(::formatTradePrice) ?: "—"}")
                        Text("ریسک قیمتی: ${metrics.stopDistance?.let { formatTradePrice(it) } ?: "نامشخص"}  |  نسبت سود به ریسک: ${metrics.rewardToRisk?.let { formatTradeRatio(it) } ?: "—"}")
                        if (trade.exitPrice != null) Text("خروج: ${formatTradePrice(trade.exitPrice)}  |  نتیجه: ${trade.profitLoss?.let(::formatTradePrice) ?: "ثبت نشده"} ${trade.profitCurrencyCode ?: "ارز نامشخص"}  |  R: ${metrics.realizedR?.let(::formatTradeRatio) ?: "—"}")
                        val (plainNotes, checklist) = TradeNotesCodec.decode(trade.notes)
                        Text("چک‌لیست: ${listOf(checklist.sessionTime, checklist.keyLevel, checklist.marketStructure, checklist.trigger, checklist.stopLoss, checklist.takeProfit).count { it }}/6")
                        if (plainNotes.isNotBlank()) Text(plainNotes, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            TextButton(onClick = { editing = trade; showEditor = true }) { Text("ویرایش") }
                            TextButton(onClick = { deleteTarget = trade }) { Text("حذف") }
                        }
                    }
                }
            }
        }
    }
    if (showClearHistoryConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearHistoryConfirmation = false },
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
                TextButton(onClick = { showClearHistoryConfirmation = false }) {
                    Text("انصراف")
                }
            },
        )
    }
    importOpenTarget?.let { notification ->
        AlertDialog(
            onDismissRequest = { importOpenTarget = null },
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
                    onImportAsOpenTrade(notification.id)
                    importOpenTarget = null
                }) { Text("تأیید و ثبت") }
            },
            dismissButton = { TextButton(onClick = { importOpenTarget = null }) { Text("انصراف") } },
        )
    }
    importCloseTarget?.let { notification ->
        val candidates = filterMt5CloseCandidates(notification, trades)
        var selectedTradeId by remember(notification) { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { importCloseTarget = null },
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
                }
            },
            confirmButton = {
                TextButton(
                    enabled = selectedTradeId != null && candidates.isNotEmpty(),
                    onClick = {
                        selectedTradeId?.let { onImportAsCloseTrade(notification.id, it) }
                        importCloseTarget = null
                    },
                ) { Text("تأیید خروج") }
            },
            dismissButton = { TextButton(onClick = { importCloseTarget = null }) { Text("انصراف") } },
        )
    }
    editingNotification?.let { notification ->
        Mt5InboxEditDialog(
            initial = notification,
            onDismiss = { editingNotification = null },
            onSave = { event ->
                onEditNotification(notification.id, event)
                editingNotification = null
            },
        )
    }
    if (showEditor) {
        TradeEditorDialog(
            initial = editing,
            defaultSymbol = primarySymbol,
            onDismiss = { showEditor = false },
            onSave = { onSaveTrade(it); showEditor = false },
        )
    }
    deleteTarget?.let { trade ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("حذف معامله؟") },
            text = { Text("این رکورد از ژورنال محلی حذف می‌شود.") },
            confirmButton = { TextButton(onClick = { onDeleteTrade(trade.id); deleteTarget = null }) { Text("حذف") } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("انصراف") } },
        )
    }
}


@Composable
private fun Mt5InboxEditDialog(
    initial: Mt5PendingNotification,
    onDismiss: () -> Unit,
    onSave: (Mt5NotificationEvent) -> Unit,
) {
    var symbol by remember(initial) { mutableStateOf(initial.symbol) }
    var side by remember(initial) { mutableStateOf(initial.side) }
    var volume by remember(initial) { mutableStateOf(initial.volume.toString()) }
    var price by remember(initial) { mutableStateOf(initial.price?.toString().orEmpty()) }
    var stopLoss by remember(initial) { mutableStateOf(initial.stopLoss?.toString().orEmpty()) }
    var takeProfit by remember(initial) { mutableStateOf(initial.takeProfit?.toString().orEmpty()) }
    var profit by remember(initial) { mutableStateOf(initial.profit?.toString().orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اصلاح اعلان MT5") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()).testTag("trade_form_scroll"), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(symbol, { symbol = it.uppercase().take(16); error = null }, label = { Text("نماد") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    FilterChip(selected = side == Mt5TradeSide.BUY, onClick = { side = Mt5TradeSide.BUY }, label = { Text("خرید") })
                    FilterChip(selected = side == Mt5TradeSide.SELL, onClick = { side = Mt5TradeSide.SELL }, label = { Text("فروش") })
                }
                OutlinedTextField(volume, { volume = it; error = null }, label = { Text("حجم") }, singleLine = true)
                OutlinedTextField(price, { price = it; error = null }, label = { Text("قیمت") }, singleLine = true)
                OutlinedTextField(stopLoss, { stopLoss = it; error = null }, label = { Text("حد ضرر") }, singleLine = true)
                OutlinedTextField(takeProfit, { takeProfit = it; error = null }, label = { Text("حد سود") }, singleLine = true)
                OutlinedTextField(profit, { profit = it; error = null }, label = { Text("سود/زیان (اختیاری)") }, singleLine = true)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                try {
                    val parsedVolume = volume.toDoubleOrNull()
                    val parsedPrice = price.takeIf(String::isNotBlank)?.toDoubleOrNull()
                    val parsedSl = stopLoss.takeIf(String::isNotBlank)?.toDoubleOrNull()
                    val parsedTp = takeProfit.takeIf(String::isNotBlank)?.toDoubleOrNull()
                    val parsedProfit = profit.takeIf(String::isNotBlank)?.toDoubleOrNull()
                    require(symbol.matches(Regex("[A-Z0-9._-]{1,16}"))) { "نماد معتبر نیست." }
                    require(parsedVolume != null && parsedVolume.isFinite() && parsedVolume > 0.0) { "حجم معتبر نیست." }
                    require(price.isBlank() || (parsedPrice != null && parsedPrice.isFinite() && parsedPrice > 0.0)) { "قیمت معتبر نیست." }
                    require(initial.eventKind != Mt5EventKind.DEAL || parsedPrice != null) { "برای Deal قیمت معتبر لازم است." }
                    require(stopLoss.isBlank() || (parsedSl != null && parsedSl.isFinite() && parsedSl > 0.0)) { "حد ضرر معتبر نیست." }
                    require(takeProfit.isBlank() || (parsedTp != null && parsedTp.isFinite() && parsedTp > 0.0)) { "حد سود معتبر نیست." }
                    require(profit.isBlank() || (parsedProfit != null && parsedProfit.isFinite())) { "سود/زیان معتبر نیست." }
                    onSave(
                        Mt5NotificationEvent(
                            accountTicket = initial.accountTicket,
                            eventKind = initial.eventKind,
                            referenceTicket = initial.referenceTicket,
                            side = side,
                            volume = parsedVolume!!,
                            symbol = symbol,
                            price = parsedPrice,
                            stopLoss = parsedSl,
                            takeProfit = parsedTp,
                            profit = parsedProfit,
                            profitCurrency = initial.profitCurrency,
                            postedAtEpochMillis = initial.postedAtEpochMillis,
                        ),
                    )
                } catch (failure: IllegalArgumentException) {
                    error = failure.message ?: "اطلاعات اعلان معتبر نیست."
                }
            }) { Text("ذخیره اصلاحات") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}

@Composable
private fun TradeEditorDialog(
    initial: TradeRecord?,
    defaultSymbol: String,
    onDismiss: () -> Unit,
    onSave: (TradeRecord) -> Unit,
) {
    var symbol by remember(initial) { mutableStateOf(initial?.symbol ?: defaultSymbol) }
    var direction by remember(initial) { mutableStateOf(initial?.direction ?: TradeDirection.BUY) }
    var entry by remember(initial) { mutableStateOf(initial?.entryPrice?.toString().orEmpty()) }
    var stop by remember(initial) { mutableStateOf(initial?.stopLoss?.toString().orEmpty()) }
    var target by remember(initial) { mutableStateOf(initial?.takeProfit?.toString().orEmpty()) }
    var exit by remember(initial) { mutableStateOf(initial?.exitPrice?.toString().orEmpty()) }
    var volume by remember(initial) { mutableStateOf(initial?.volume?.toString().orEmpty()) }
    var pnl by remember(initial) { mutableStateOf(initial?.profitLoss?.toString().orEmpty()) }
    var accountAlias by remember(initial) { mutableStateOf(initial?.accountAlias.orEmpty()) }
    var profitCurrencyCode by remember(initial) { mutableStateOf(initial?.profitCurrencyCode.orEmpty()) }
    val decoded = remember(initial) { TradeNotesCodec.decode(initial?.notes) }
    var notes by remember(initial) { mutableStateOf(decoded.first) }
    var checklist by remember(initial) { mutableStateOf(decoded.second) }
    var error by remember { mutableStateOf<String?>(null) }
    val buyStopLossError = stringResource(R.string.trade_validation_buy_stop_loss)
    val buyTakeProfitError = stringResource(R.string.trade_validation_buy_take_profit)
    val sellStopLossError = stringResource(R.string.trade_validation_sell_stop_loss)
    val sellTakeProfitError = stringResource(R.string.trade_validation_sell_take_profit)
    val genericTradeValidationError = stringResource(R.string.trade_validation_generic)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "ثبت معامله" else "ویرایش معامله") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(symbol, { symbol = it.uppercase().filter { c -> c.isLetterOrDigit() || c in "._-" }.take(16) },
                    label = { Text("نماد") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("trade_symbol"))
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    FilterChip(selected = direction == TradeDirection.BUY, onClick = { direction = TradeDirection.BUY }, label = { Text("خرید") }, modifier = Modifier.testTag("trade_direction_buy"))
                    FilterChip(selected = direction == TradeDirection.SELL, onClick = { direction = TradeDirection.SELL }, label = { Text("فروش") }, modifier = Modifier.testTag("trade_direction_sell"))
                }
                OutlinedTextField(entry, { entry = it }, label = { Text("قیمت ورود") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_entry_price"))
                OutlinedTextField(stop, { stop = it }, label = { Text("حد ضرر (اختیاری)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_stop_loss"))
                OutlinedTextField(target, { target = it }, label = { Text("حد سود (اختیاری)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_take_profit"))
                OutlinedTextField(exit, { exit = it }, label = { Text("قیمت خروج؛ خالی = باز") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(volume, { volume = it }, label = { Text("حجم (اختیاری)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(pnl, { pnl = it }, label = { Text("سود/زیان پولی (اختیاری)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr), modifier = Modifier.fillMaxWidth().testTag("trade_profit_loss"))
                OutlinedTextField(
                    accountAlias,
                    { accountAlias = it.take(64) },
                    label = { Text("نام حساب (اختیاری)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("trade_account_alias"),
                )
                OutlinedTextField(
                    profitCurrencyCode,
                    { profitCurrencyCode = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT) },
                    label = { Text("ارز سود/زیان (کد ISO 4217)") },
                    supportingText = { Text("مثال: USD یا EUR؛ خالی یعنی ارز نامشخص") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    modifier = Modifier.fillMaxWidth().testTag("trade_profit_currency"),
                )
                Text("چک‌لیست پیش از ورود", style = MaterialTheme.typography.titleSmall)
                ChecklistRow("زمان مجاز سشن", checklist.sessionTime) { checklist = checklist.copy(sessionTime = it) }
                ChecklistRow("سطح کلیدی", checklist.keyLevel) { checklist = checklist.copy(keyLevel = it) }
                ChecklistRow("ساختار بازار", checklist.marketStructure) { checklist = checklist.copy(marketStructure = it) }
                ChecklistRow("تریگر ورود", checklist.trigger) { checklist = checklist.copy(trigger = it) }
                ChecklistRow("حد ضرر مشخص", checklist.stopLoss) { checklist = checklist.copy(stopLoss = it) }
                ChecklistRow("هدف/نسبت سود به ریسک", checklist.takeProfit) { checklist = checklist.copy(takeProfit = it) }
                OutlinedTextField(notes, { notes = it }, label = { Text("یادداشت و دلیل معامله") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val e = entry.toDoubleOrNull()
                val sl = stop.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val tp = target.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val ex = exit.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val vol = volume.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                val result = pnl.takeIf { it.isNotBlank() }?.toDoubleOrNull()
                try {
                    require(symbol.matches(Regex("[A-Z0-9._-]{1,16}"))) { "نماد معتبر نیست." }
                    require(e != null && e.isFinite() && e > 0.0) { "قیمت ورود معتبر نیست." }
                    require(stop.isBlank() || (sl != null && sl.isFinite() && sl > 0.0)) { "حد ضرر معتبر نیست." }
                    require(target.isBlank() || (tp != null && tp.isFinite() && tp > 0.0)) { "حد سود معتبر نیست." }
                    require(exit.isBlank() || (ex != null && ex.isFinite() && ex > 0.0)) { "قیمت خروج معتبر نیست." }
                    require(volume.isBlank() || (vol != null && vol.isFinite() && vol > 0.0)) { "حجم معتبر نیست." }
                    require(pnl.isBlank() || (result != null && result.isFinite() && ex != null)) { "برای ثبت سود/زیان، قیمت خروج را هم وارد کنید." }
                    val normalizedAlias = accountAlias.trim().replace(Regex("\\s+"), " ").takeIf(String::isNotBlank)
                    val normalizedCurrency = profitCurrencyCode.trim().uppercase(Locale.ROOT).takeIf(String::isNotBlank)
                    require(normalizedAlias == null || normalizedAlias.length <= 64) { "نام حساب بیش از حد طولانی است." }
                    require(normalizedCurrency == null || runCatching { Currency.getInstance(normalizedCurrency) }.isSuccess) {
                        "کد ارز معتبر ISO 4217 وارد کنید."
                    }
                    val opened = initial?.openedAtEpochMillis ?: System.currentTimeMillis()
                    val encodedNotes = TradeNotesCodec.encode(notes, checklist)
                    onSave(TradeRecord(
                        id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                        symbol = symbol, direction = direction, entryPrice = e!!, stopLoss = sl, takeProfit = tp,
                        exitPrice = ex, volume = vol, openedAtEpochMillis = opened,
                        closedAtEpochMillis = if (ex == null) null else maxOf(initial?.closedAtEpochMillis ?: System.currentTimeMillis(), opened),
                        profitLoss = result, notes = encodedNotes,
                        accountAlias = normalizedAlias, profitCurrencyCode = normalizedCurrency,
                        mt5AccountTicket = initial?.mt5AccountTicket,
                        createdAtEpochMillis = initial?.createdAtEpochMillis ?: System.currentTimeMillis(),
                        updatedAtEpochMillis = System.currentTimeMillis(),
                    ))
                } catch (failure: IllegalArgumentException) {
                    error = when (failure.message) {
                        "Buy stop loss must be below entry price" -> buyStopLossError
                        "Buy take profit must be above entry price" -> buyTakeProfitError
                        "Sell stop loss must be above entry price" -> sellStopLossError
                        "Sell take profit must be below entry price" -> sellTakeProfitError
                        else -> failure.message ?: genericTradeValidationError
                    }
                }
            }, modifier = Modifier.testTag("trade_save")) { Text("ذخیره") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}

@Composable
private fun ChecklistRow(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
        Checkbox(checked = checked, onCheckedChange = onChecked)
        Text(label, modifier = Modifier.padding(top = TraderSpacing.md), style = MaterialTheme.typography.bodyMedium)
    }
}
