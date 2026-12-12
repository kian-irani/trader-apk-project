package ir.trader.journal.ui.trading

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.model.TradeFilterCriteria
import ir.trader.journal.domain.trading.TradeExportFormat
import ir.trader.journal.domain.trading.TradeExportFormatter
import ir.trader.journal.domain.trading.TradeFilterEngine
import ir.trader.journal.domain.sessions.MarketSessionClock
import ir.trader.journal.ui.planner.JalaliDatePickerDialog
import ir.trader.journal.ui.util.DateFormatter
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.horizontalScroll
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
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5JournalChangePreview
import ir.trader.journal.domain.trading.Mt5JournalChangePreviewBuilder
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5TradeSide
import ir.trader.journal.domain.trading.filterMt5CloseCandidates
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeMistakeTag
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.model.TradeSetupRule
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.domain.trading.TradeChecklist
import ir.trader.journal.domain.trading.TradeNotesCodec
import ir.trader.journal.domain.trading.TradeRiskCalculator
import ir.trader.journal.domain.trading.TradeAnalytics
import ir.trader.journal.domain.trading.TradeSetupAnalytics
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
    setups: List<TradeSetup> = emptyList(),
    onSaveSetup: (TradeSetup) -> Unit = {},
    onArchiveSetup: (String) -> Unit = {},
    localeTag: String = "fa-IR",
    timezoneId: String = "Asia/Tehran",
    savedFilters: List<SavedTradeFilter> = emptyList(),
    onSaveFilter: suspend (SavedTradeFilter) -> Unit = {},
    onDeleteFilter: suspend (String) -> Unit = {},
    riskEvaluations: List<ir.trader.journal.domain.trading.RuleEvaluation> = emptyList(),
) {
    var editing by remember { mutableStateOf<TradeRecord?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<TradeRecord?>(null) }
    var editingNotification by remember { mutableStateOf<Mt5PendingNotification?>(null) }
    var importOpenTarget by remember { mutableStateOf<Mt5PendingNotification?>(null) }
    var importCloseTarget by remember { mutableStateOf<Mt5PendingNotification?>(null) }
    var showClearHistoryConfirmation by remember { mutableStateOf(false) }
    var setupEditorVisible by remember { mutableStateOf(false) }
    var editingSetup by remember { mutableStateOf<TradeSetup?>(null) }
    var archiveSetupTarget by remember { mutableStateOf<TradeSetup?>(null) }
    var filterCriteria by remember { mutableStateOf(TradeFilterCriteria()) }
    var selectedSavedFilterId by remember { mutableStateOf<String?>(null) }
    var showSaveFilterDialog by remember { mutableStateOf(false) }
    var savedFilterName by remember { mutableStateOf("") }
    var showExportPreview by remember { mutableStateOf(false) }
    var exportFormat by remember { mutableStateOf(TradeExportFormat.CSV) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportFailure by remember { mutableStateOf<String?>(null) }
    var filterFailure by remember { mutableStateOf<String?>(null) }
    var pendingExport by remember { mutableStateOf<ByteArray?>(null) }
    var exportBusy by remember { mutableStateOf(false) }
    var datePickerTarget by remember { mutableStateOf<TradeDateTarget?>(null) }
    var pickerInitialDate by remember { mutableStateOf(LocalDate.now()) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val activeSetups = setups.filterNot { it.isArchived }
    val setupSummaries = TradeSetupAnalytics.summarize(trades, setups)
    val closed = trades.filter { it.closedAtEpochMillis != null || it.exitPrice != null }
    val closedGroups = TradeAnalytics.groupByAccountAndCurrency(closed)
    val filteredTrades = remember(trades, setups, filterCriteria, timezoneId) {
        TradeFilterEngine.filter(trades, setups, filterCriteria, timezoneId)
    }

    val createExportDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/*"),
    ) { uri: Uri? ->
        val payload = pendingExport
        pendingExport = null
        if (uri == null || payload == null) {
            payload?.fill(0)
        } else {
            coroutineScope.launch {
                exportBusy = true
                try {
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri, "wt")
                            ?: throw IOException("Unable to open the selected export destination.")
                        output.use { it.write(payload) }
                    }
                    exportStatus = context.getString(R.string.trade_filter_export_saved)
                    exportFailure = null
                } catch (_: Exception) {
                    exportFailure = context.getString(R.string.trade_filter_export_failed)
                    exportStatus = null
                } finally {
                    payload.fill(0)
                    exportBusy = false
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            pendingExport?.fill(0)
            pendingExport = null
        }
    }

    Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
        TraderSectionHeader(
            title = "برنامه‌ریزی و ژورنال معاملات",
            subtitle = "ثبت دستی و محلی؛ هیچ سفارش یا پوزیشنی از این صفحه ارسال یا تغییر داده نمی‌شود.",
        )
        TradeRiskBanner(riskEvaluations)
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

        TradeSetupsSection(
            activeSetups = activeSetups,
            setupSummaries = setupSummaries,
            onAdd = { editingSetup = null; setupEditorVisible = true },
            onEdit = { editingSetup = it; setupEditorVisible = true },
            onArchive = { archiveSetupTarget = it },
        )
        Mt5InboxSection(
            pendingNotifications = pendingNotifications,
            recentReviewedNotifications = recentReviewedNotifications,
            captureWarning = mt5CaptureWarning,
            onDismissWarning = onDismissMt5CaptureWarning,
            onEdit = { editingNotification = it },
            onImportOpen = { importOpenTarget = it },
            onImportClose = { importCloseTarget = it },
            onReview = onReviewNotification,
            onDiscard = onDiscardNotification,
            onClearReviewedHistory = { showClearHistoryConfirmation = true },
        )
        TradeFilterPanel(
            tradesCount = trades.size,
            filteredTradesCount = filteredTrades.size,
            activeSetups = activeSetups,
            filterCriteria = filterCriteria,
            selectedSavedFilterId = selectedSavedFilterId,
            savedFilters = savedFilters,
            timezoneId = timezoneId,
            localeTag = localeTag,
            filterFailure = filterFailure,
            exportStatus = exportStatus,
            exportFailure = exportFailure,
            exportBusy = exportBusy,
            onCriteriaChange = {
                filterCriteria = it
                selectedSavedFilterId = null
                filterFailure = null
            },
            onPickFromDate = {
                pickerInitialDate = filterCriteria.fromEpochDay?.let(LocalDate::ofEpochDay) ?: LocalDate.now(ZoneId.of(timezoneId))
                datePickerTarget = TradeDateTarget.FROM
            },
            onPickToDate = {
                pickerInitialDate = filterCriteria.toEpochDay?.let(LocalDate::ofEpochDay) ?: LocalDate.now(ZoneId.of(timezoneId))
                datePickerTarget = TradeDateTarget.TO
            },
            onClear = { filterCriteria = TradeFilterCriteria(); selectedSavedFilterId = null },
            onSave = { savedFilterName = ""; showSaveFilterDialog = true },
            onExport = { exportFailure = null; showExportPreview = true },
            onApplySavedFilter = { filterCriteria = it.criteria; selectedSavedFilterId = it.id; filterFailure = null },
            onDeleteSavedFilter = { saved ->
                coroutineScope.launch {
                    runCatching { onDeleteFilter(saved.id) }
                        .onSuccess {
                            filterFailure = null
                            if (selectedSavedFilterId == saved.id) {
                                selectedSavedFilterId = null
                                filterCriteria = TradeFilterCriteria()
                            }
                        }
                        .onFailure { filterFailure = context.getString(R.string.trade_filter_save_failed) }
                }
            },
        )
        TradeHistorySection(
            isLoading = isLoading,
            trades = trades,
            filteredTrades = filteredTrades,
            setups = setups,
            onEdit = { editing = it; showEditor = true },
            onDelete = { deleteTarget = it },
        )
    if (showSaveFilterDialog) {
        AlertDialog(
            onDismissRequest = { showSaveFilterDialog = false },
            title = { Text(stringResource(R.string.trade_filter_save_title)) },
            text = {
                OutlinedTextField(
                    value = savedFilterName,
                    onValueChange = { savedFilterName = it.take(40) },
                    modifier = Modifier.fillMaxWidth().testTag("trade_filter_name"),
                    label = { Text(stringResource(R.string.trade_filter_name_label)) },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = savedFilterName.isNotBlank(),
                    onClick = {
                        val saved = runCatching {
                            SavedTradeFilter(name = savedFilterName.trim(), criteria = filterCriteria)
                        }.getOrNull()
                        if (saved != null) {
                            coroutineScope.launch {
                                runCatching { onSaveFilter(saved) }
                                    .onSuccess {
                                        filterFailure = null
                                        selectedSavedFilterId = saved.id
                                        showSaveFilterDialog = false
                                    }
                                    .onFailure { filterFailure = context.getString(R.string.trade_filter_save_failed) }
                            }
                        }
                    },
                    modifier = Modifier.testTag("trade_filter_confirm_save"),
                ) { Text(stringResource(R.string.trade_filter_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveFilterDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showExportPreview) {
        AlertDialog(
            onDismissRequest = { showExportPreview = false },
            modifier = Modifier.testTag("trade_filter_export_preview"),
            title = { Text(stringResource(R.string.trade_filter_export_preview_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    Text(stringResource(R.string.trade_filter_export_preview_count, filteredTrades.size))
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        FilterChip(
                            selected = exportFormat == TradeExportFormat.CSV,
                            onClick = { exportFormat = TradeExportFormat.CSV },
                            label = { Text(stringResource(R.string.trade_filter_export_csv)) },
                        )
                        FilterChip(
                            selected = exportFormat == TradeExportFormat.MARKDOWN,
                            onClick = { exportFormat = TradeExportFormat.MARKDOWN },
                            label = { Text(stringResource(R.string.trade_filter_export_markdown)) },
                        )
                    }
                    Text(stringResource(R.string.trade_filter_export_included), style = MaterialTheme.typography.labelLarge)
                    Text(stringResource(R.string.trade_filter_export_included_fields), style = MaterialTheme.typography.bodySmall)
                    Text(
                        stringResource(R.string.trade_filter_export_excluded),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.testTag("trade_filter_export_excluded"),
                    )
                    Text(stringResource(R.string.trade_filter_export_excluded_fields), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.trade_filter_export_local_only), style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !exportBusy && filteredTrades.isNotEmpty(),
                    onClick = {
                        val text = TradeExportFormatter.format(
                            trades = filteredTrades,
                            setups = setups,
                            timezoneId = timezoneId,
                            localeTag = localeTag,
                            format = exportFormat,
                        )
                        pendingExport?.fill(0)
                        pendingExport = text.toByteArray(StandardCharsets.UTF_8)
                        showExportPreview = false
                        createExportDocument.launch(
                            "trades-" + LocalDate.now(ZoneId.of(timezoneId)) + "." + exportFormat.extension,
                        )
                    },
                    modifier = Modifier.testTag("trade_filter_export_confirm"),
                ) { Text(stringResource(R.string.trade_filter_export_save_file)) }
            },
            dismissButton = {
                TextButton(onClick = { showExportPreview = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    datePickerTarget?.let { target ->
        TradeFilterDatePickerDialog(
            selectedDate = pickerInitialDate,
            localeTag = localeTag,
            onDismiss = { datePickerTarget = null },
            onDateSelected = { selected ->
                val selectedEpochDay = selected.toEpochDay()
                filterCriteria = when (target) {
                    TradeDateTarget.FROM -> filterCriteria.copy(
                        fromEpochDay = selectedEpochDay,
                        toEpochDay = filterCriteria.toEpochDay?.takeIf { it >= selectedEpochDay },
                    )
                    TradeDateTarget.TO -> filterCriteria.copy(
                        toEpochDay = selectedEpochDay,
                        fromEpochDay = filterCriteria.fromEpochDay?.takeIf { it <= selectedEpochDay },
                    )
                }
                selectedSavedFilterId = null
                datePickerTarget = null
            },
        )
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
            setups = setups,
            onDismiss = { showEditor = false },
            onSave = { onSaveTrade(it); showEditor = false },
        )
    }
    if (setupEditorVisible) {
        TradeSetupEditorDialog(
            initial = editingSetup,
            onDismiss = { setupEditorVisible = false },
            onSave = { setup ->
                onSaveSetup(setup)
                setupEditorVisible = false
                editingSetup = null
            },
        )
    }
    archiveSetupTarget?.let { setup ->
        AlertDialog(
            onDismissRequest = { archiveSetupTarget = null },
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
            dismissButton = { TextButton(onClick = { archiveSetupTarget = null }) { Text(stringResource(R.string.cancel)) } },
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

