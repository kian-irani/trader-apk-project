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
import ir.trader.journal.domain.model.TradingAccountMetadata
import ir.trader.journal.domain.model.InstrumentMetadata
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
    accounts: List<TradingAccountMetadata> = emptyList(),
    instruments: List<InstrumentMetadata> = emptyList(),
    onSaveAccountMetadata: suspend (TradingAccountMetadata) -> Unit = {},
    onDeleteAccountMetadata: suspend (String) -> Unit = {},
    onSaveInstrumentMetadata: suspend (InstrumentMetadata) -> Unit = {},
    onDeleteInstrumentMetadata: suspend (String) -> Unit = {},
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
        TradingMetadataPanel(
            accounts = accounts,
            instruments = instruments,
            onSaveAccount = onSaveAccountMetadata,
            onDeleteAccount = onDeleteAccountMetadata,
            onSaveInstrument = onSaveInstrumentMetadata,
            onDeleteInstrument = onDeleteInstrumentMetadata,
        )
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
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                Text(stringResource(R.string.trade_setups_title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.trade_setups_description), style = MaterialTheme.typography.bodySmall)
                Button(
                    onClick = { editingSetup = null; setupEditorVisible = true },
                    modifier = Modifier.fillMaxWidth().testTag("trade_setup_add"),
                ) { Text(stringResource(R.string.trade_setup_add)) }
                if (activeSetups.isEmpty()) {
                    Text(stringResource(R.string.trade_setups_empty), style = MaterialTheme.typography.bodySmall)
                } else {
                    activeSetups.forEach { setup ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(setup.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    stringResource(R.string.trade_setup_rule_count, setup.rules.size),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(
                                onClick = { editingSetup = setup; setupEditorVisible = true },
                                modifier = Modifier.testTag("trade_setup_edit_${setup.id}"),
                            ) { Text(stringResource(R.string.trade_setup_edit)) }
                            TextButton(
                                onClick = { archiveSetupTarget = setup },
                                modifier = Modifier.testTag("trade_setup_archive_${setup.id}"),
                            ) { Text(stringResource(R.string.trade_setup_archive)) }
                        }
                    }
                }
                val measuredSummaries = setupSummaries.filter {
                    it.closedTradeCount > 0 || it.incompleteChecklistTradeCount > 0
                }
                if (measuredSummaries.isNotEmpty()) {
                    Text(stringResource(R.string.trade_setup_performance_title), style = MaterialTheme.typography.titleSmall)
                    measuredSummaries.forEach { summary ->
                        Column(Modifier.fillMaxWidth().testTag("trade_setup_summary_${summary.setupId}")) {
                            Text(summary.setupName, style = MaterialTheme.typography.labelLarge)
                            Text(
                                stringResource(
                                    R.string.trade_setup_performance,
                                    summary.closedTradeCount,
                                    summary.scoredTradeCount,
                                    summary.winRatePercent?.let { formatTradePercent(it) + "%" } ?: "—",
                                    summary.averageRealizedR?.let(::formatTradeRatio) ?: "—",
                                    summary.incompleteChecklistTradeCount,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Text(
                        stringResource(R.string.trade_setup_performance_disclaimer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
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
        Card(modifier = Modifier.fillMaxWidth().testTag("trade_filter_panel")) {
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                Text(stringResource(R.string.trade_filter_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.trade_filter_date_basis),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = filterCriteria.query,
                    onValueChange = {
                        filterCriteria = filterCriteria.copy(query = it.take(120))
                        selectedSavedFilterId = null
                        filterFailure = null
                    },
                    modifier = Modifier.fillMaxWidth().testTag("trade_filter_search"),
                    label = { Text(stringResource(R.string.trade_filter_search_label)) },
                    singleLine = true,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(
                        value = filterCriteria.symbol,
                        onValueChange = {
                            filterCriteria = filterCriteria.copy(symbol = it.take(32).uppercase(Locale.ROOT))
                            selectedSavedFilterId = null
                        },
                        modifier = Modifier.weight(1f).testTag("trade_filter_symbol"),
                        label = { Text(stringResource(R.string.trade_filter_symbol_label)) },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = filterCriteria.accountAlias,
                        onValueChange = {
                            filterCriteria = filterCriteria.copy(accountAlias = it.take(64))
                            selectedSavedFilterId = null
                        },
                        modifier = Modifier.weight(1f).testTag("trade_filter_account"),
                        label = { Text(stringResource(R.string.trade_filter_account_label)) },
                        singleLine = true,
                    )
                }
                Text(stringResource(R.string.trade_filter_setup_label), style = MaterialTheme.typography.labelLarge)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                ) {
                    FilterChip(
                        selected = filterCriteria.setupId == null,
                        onClick = {
                            filterCriteria = filterCriteria.copy(setupId = null)
                            selectedSavedFilterId = null
                        },
                        label = { Text(stringResource(R.string.trade_filter_any_setup)) },
                    )
                    activeSetups.forEach { setup ->
                        FilterChip(
                            selected = filterCriteria.setupId == setup.id,
                            onClick = {
                                filterCriteria = filterCriteria.copy(setupId = setup.id)
                                selectedSavedFilterId = null
                            },
                            label = { Text(setup.name) },
                            modifier = Modifier.testTag("trade_filter_setup_" + setup.id),
                        )
                    }
                }
                Text(stringResource(R.string.trade_filter_session_label), style = MaterialTheme.typography.labelLarge)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                ) {
                    FilterChip(
                        selected = filterCriteria.sessionId == null,
                        onClick = {
                            filterCriteria = filterCriteria.copy(sessionId = null)
                            selectedSavedFilterId = null
                        },
                        label = { Text(stringResource(R.string.trade_filter_any_session)) },
                    )
                    MarketSessionClock.defaultSessions.forEach { session ->
                        val label = when (session.id) {
                            "london" -> R.string.trade_filter_london
                            "new_york" -> R.string.trade_filter_new_york
                            else -> R.string.trade_filter_tokyo
                        }
                        FilterChip(
                            selected = filterCriteria.sessionId == session.id,
                            onClick = {
                                filterCriteria = filterCriteria.copy(sessionId = session.id)
                                selectedSavedFilterId = null
                            },
                            label = { Text(stringResource(label)) },
                            modifier = Modifier.testTag("trade_filter_session_" + session.id),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    TextButton(
                        onClick = {
                            pickerInitialDate = filterCriteria.fromEpochDay?.let(LocalDate::ofEpochDay) ?: LocalDate.now(ZoneId.of(timezoneId))
                            datePickerTarget = TradeDateTarget.FROM
                        },
                        modifier = Modifier.weight(1f).testTag("trade_filter_from_date"),
                    ) {
                        Text(
                            stringResource(
                                R.string.trade_filter_from_date_value,
                                filterCriteria.fromEpochDay?.let { DateFormatter.formatDate(LocalDate.ofEpochDay(it), localeTag) }
                                    ?: stringResource(R.string.trade_filter_any_date),
                            ),
                        )
                    }
                    TextButton(
                        onClick = {
                            pickerInitialDate = filterCriteria.toEpochDay?.let(LocalDate::ofEpochDay) ?: LocalDate.now(ZoneId.of(timezoneId))
                            datePickerTarget = TradeDateTarget.TO
                        },
                        modifier = Modifier.weight(1f).testTag("trade_filter_to_date"),
                    ) {
                        Text(
                            stringResource(
                                R.string.trade_filter_to_date_value,
                                filterCriteria.toEpochDay?.let { DateFormatter.formatDate(LocalDate.ofEpochDay(it), localeTag) }
                                    ?: stringResource(R.string.trade_filter_any_date),
                            ),
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TextButton(
                        onClick = {
                            filterCriteria = TradeFilterCriteria()
                            selectedSavedFilterId = null
                        },
                        modifier = Modifier.testTag("trade_filter_clear"),
                    ) { Text(stringResource(R.string.trade_filter_clear)) }
                    TextButton(
                        onClick = { savedFilterName = ""; showSaveFilterDialog = true },
                        enabled = !filterCriteria.isEmpty && savedFilters.size < 20,
                        modifier = Modifier.testTag("trade_filter_save"),
                    ) { Text(stringResource(R.string.trade_filter_save)) }
                    TextButton(
                        onClick = { exportFailure = null; showExportPreview = true },
                        enabled = filteredTrades.isNotEmpty() && !exportBusy,
                        modifier = Modifier.testTag("trade_filter_export"),
                    ) { Text(stringResource(R.string.trade_filter_export)) }
                }
                Text(
                    stringResource(R.string.trade_filter_results_count, filteredTrades.size, trades.size),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.testTag("trade_filter_results_count"),
                )
                if (savedFilters.isNotEmpty()) {
                    Text(stringResource(R.string.trade_filter_saved_title), style = MaterialTheme.typography.labelLarge)
                    Text(
                        stringResource(R.string.trade_filter_saved_local_only),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        savedFilters.forEach { saved ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                            ) {
                                FilterChip(
                                    selected = selectedSavedFilterId == saved.id,
                                    onClick = {
                                        filterCriteria = saved.criteria
                                        selectedSavedFilterId = saved.id
                                    },
                                    label = { Text(saved.name) },
                                    modifier = Modifier.weight(1f).testTag("trade_saved_filter_" + saved.id),
                                )
                                TextButton(
                                    onClick = {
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
                                    modifier = Modifier.testTag("trade_saved_filter_remove_" + saved.id),
                                ) { Text(stringResource(R.string.trade_filter_remove)) }
                            }
                        }
                    }
                }
                filterFailure?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("trade_filter_error")) }
                exportStatus?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("trade_filter_export_success")) }
                exportFailure?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("trade_filter_export_error")) }
            }
        }
        TraderStateHost(
            state = when {
                isLoading -> TraderScreenState.Loading("در حال بارگذاری معاملات…", "trading_loading")
                trades.isEmpty() -> TraderScreenState.Empty(
                    "هنوز معامله‌ای ثبت نشده است.",
                    "پس از بررسی و ثبت دستی یک معامله، تاریخچه و گزارش آن در همین صفحه نمایش داده می‌شود.",
                    "trading_empty_state",
                )
                filteredTrades.isEmpty() -> TraderScreenState.NoData(
                    stringResource(R.string.trade_filter_no_results),
                    stringResource(R.string.trade_filter_no_results_message),
                    "trade_filter_no_results",
                )
                else -> TraderScreenState.Success
            },
        ) {
LazyColumn(modifier = Modifier.heightIn(max = 480.dp).testTag("trade_list"), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            items(filteredTrades, key = { it.id }) { trade ->
                val metrics = TradeRiskCalculator.calculate(trade)
                Card(modifier = Modifier.testTag("trade_card_" + trade.id)) {
                    Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        Text("${trade.symbol} • ${if (trade.direction == TradeDirection.BUY) "خرید" else "فروش"}",
                            style = MaterialTheme.typography.titleMedium)
                        trade.accountAlias?.let { Text("حساب: $it", style = MaterialTheme.typography.bodySmall) }
                        setups.firstOrNull { it.id == trade.setupId }?.let { setup ->
                            Text(stringResource(R.string.trade_setup_trade_label, setup.name), style = MaterialTheme.typography.bodySmall)
                            val ruleCount = trade.setupRuleTitles.size
                            val completedRules = trade.setupChecklist.values.count { it }
                            Text(
                                stringResource(R.string.trade_setup_checklist_progress, completedRules, ruleCount),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            if (ruleCount > 0 && completedRules < ruleCount) {
                                Text(
                                    stringResource(R.string.trade_setup_checklist_incomplete),
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                        trade.emotionBefore?.let { Text(stringResource(R.string.trade_emotion_before_value, it), style = MaterialTheme.typography.bodySmall) }
                        trade.emotionAfter?.let { Text(stringResource(R.string.trade_emotion_after_value, it), style = MaterialTheme.typography.bodySmall) }
                        trade.planAdherence?.let { adhered ->
                            Text(stringResource(if (adhered) R.string.trade_plan_followed else R.string.trade_plan_not_followed), style = MaterialTheme.typography.bodySmall)
                        }
                        if (trade.mistakeTags.isNotEmpty()) {
                            Text(
                                stringResource(R.string.trade_mistake_tags_count, trade.mistakeTags.size),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Text("ورود: ${formatTradePrice(trade.entryPrice)}  |  حد ضرر: ${trade.stopLoss?.let(::formatTradePrice) ?: "—"}  |  هدف: ${trade.takeProfit?.let(::formatTradePrice) ?: "—"}")
                        Text("ریسک قیمتی: ${metrics.stopDistance?.let { formatTradePrice(it) } ?: "نامشخص"}  |  نسبت سود به ریسک: ${metrics.rewardToRisk?.let { formatTradeRatio(it) } ?: "—"}")
                        if (trade.exitPrice != null) Text("خروج: ${formatTradePrice(trade.exitPrice)}  |  نتیجه: ${trade.profitLoss?.let(::formatTradePrice) ?: "ثبت نشده"} ${trade.profitCurrencyCode ?: "ارز نامشخص"}  |  R: ${metrics.realizedR?.let(::formatTradeRatio) ?: "—"}")
                        TradePositionSizePreview(
                            trade = trade,
                            accounts = accounts,
                            instruments = instruments,
                            nowEpochMillis = System.currentTimeMillis(),
                        )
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
    }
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

private enum class TradeDateTarget { FROM, TO }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TradeFilterDatePickerDialog(
    selectedDate: LocalDate,
    localeTag: String,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
) {
    if (DateFormatter.isPersianLocale(localeTag)) {
        JalaliDatePickerDialog(
            selectedDate = selectedDate,
            onDismiss = onDismiss,
            onDateSelected = onDateSelected,
        )
    } else {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedDateMillis != null,
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onDateSelected(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                        }
                    },
                ) { Text(stringResource(R.string.trade_filter_date_apply)) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
            },
        ) {
            DatePicker(state = pickerState)
        }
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
    setups: List<TradeSetup>,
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
    var selectedSetupId by remember(initial) { mutableStateOf(initial?.setupId?.takeIf { id -> setups.any { it.id == id } }) }
    var setupChecklist by remember(initial) { mutableStateOf(initial?.setupChecklist.orEmpty()) }
    var emotionBefore by remember(initial) { mutableStateOf(initial?.emotionBefore) }
    var emotionAfter by remember(initial) { mutableStateOf(initial?.emotionAfter) }
    var selectedMistakeTags by remember(initial) { mutableStateOf(initial?.mistakeTags?.toSet().orEmpty()) }
    var planAdherence by remember(initial) { mutableStateOf(initial?.planAdherence) }
    val selectedSetup = setups.firstOrNull { it.id == selectedSetupId }
    val selectableSetups = setups.filter { !it.isArchived || it.id == initial?.setupId }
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

                Text(stringResource(R.string.trade_setup_select_title), style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    FilterChip(
                        selected = selectedSetupId == null,
                        onClick = { selectedSetupId = null; setupChecklist = emptyMap() },
                        label = { Text(stringResource(R.string.trade_setup_none)) },
                        modifier = Modifier.testTag("trade_setup_select_none"),
                    )
                    selectableSetups.forEach { setup ->
                        FilterChip(
                            selected = selectedSetupId == setup.id,
                            onClick = {
                                selectedSetupId = setup.id
                                setupChecklist = setup.rules.associate { rule ->
                                    rule.id to (setupChecklist[rule.id] ?: false)
                                }
                            },
                            label = { Text(setup.name) },
                            modifier = Modifier.testTag("trade_setup_select_${setup.id}"),
                        )
                    }
                }
                if (selectedSetup != null) {
                    Text(stringResource(R.string.trade_setup_rules_title), style = MaterialTheme.typography.labelLarge)
                    selectedSetup.rules.forEach { rule ->
                        ChecklistRow(
                            rule.title,
                            setupChecklist[rule.id] == true,
                            Modifier.testTag("trade_setup_rule_${rule.id}"),
                        ) { checked ->
                            setupChecklist = setupChecklist + (rule.id to checked)
                        }
                    }
                    if (selectedSetup.rules.isNotEmpty() && selectedSetup.rules.any { setupChecklist[it.id] != true }) {
                        Text(
                            stringResource(R.string.trade_setup_checklist_incomplete),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.testTag("trade_setup_soft_warning"),
                        )
                    }
                }
                EmotionRatingRow(
                    title = stringResource(R.string.trade_emotion_before),
                    selected = emotionBefore,
                    testTag = "trade_emotion_before",
                    onSelected = { emotionBefore = it },
                )
                EmotionRatingRow(
                    title = stringResource(R.string.trade_emotion_after),
                    selected = emotionAfter,
                    testTag = "trade_emotion_after",
                    onSelected = { emotionAfter = it },
                )
                Text(stringResource(R.string.trade_plan_adherence_title), style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    FilterChip(
                        selected = planAdherence == null,
                        onClick = { planAdherence = null },
                        label = { Text(stringResource(R.string.trade_optional_not_set)) },
                        modifier = Modifier.testTag("trade_plan_adherence_unknown"),
                    )
                    FilterChip(
                        selected = planAdherence == true,
                        onClick = { planAdherence = true },
                        label = { Text(stringResource(R.string.trade_plan_followed)) },
                        modifier = Modifier.testTag("trade_plan_adherence_yes"),
                    )
                    FilterChip(
                        selected = planAdherence == false,
                        onClick = { planAdherence = false },
                        label = { Text(stringResource(R.string.trade_plan_not_followed)) },
                        modifier = Modifier.testTag("trade_plan_adherence_no"),
                    )
                }
                Text(stringResource(R.string.trade_mistake_tags_title), style = MaterialTheme.typography.labelLarge)
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                    TradeMistakeTag.entries.chunked(2).forEach { rowTags ->
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            rowTags.forEach { tag ->
                                FilterChip(
                                    selected = tag.name in selectedMistakeTags,
                                    onClick = {
                                        selectedMistakeTags = if (tag.name in selectedMistakeTags) {
                                            selectedMistakeTags - tag.name
                                        } else {
                                            selectedMistakeTags + tag.name
                                        }
                                    },
                                    label = { Text(stringResource(mistakeTagResource(tag.name))) },
                                    modifier = Modifier.testTag("trade_mistake_${tag.name}"),
                                )
                            }
                        }
                    }
                }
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
                        setupId = selectedSetupId,
                        setupRuleTitles = selectedSetup?.rules?.associate { it.id to it.title }.orEmpty(),
                        setupChecklist = setupChecklist,
                        emotionBefore = emotionBefore,
                        emotionAfter = emotionAfter,
                        mistakeTags = selectedMistakeTags.toList().sorted(),
                        planAdherence = planAdherence,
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
private fun TradeSetupEditorDialog(
    initial: TradeSetup?,
    onDismiss: () -> Unit,
    onSave: (TradeSetup) -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }
    var rulesText by remember(initial) { mutableStateOf(initial?.rules?.joinToString("\n") { it.title }.orEmpty()) }
    var error by remember(initial) { mutableStateOf<String?>(null) }
    val invalidSetupMessage = stringResource(R.string.trade_setup_invalid)
    val setupNameRequiredMessage = stringResource(R.string.trade_setup_name_required)
    val setupRuleLimitMessage = stringResource(R.string.trade_setup_rule_limit)
    val setupRuleDuplicateMessage = stringResource(R.string.trade_setup_rule_duplicate)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (initial == null) R.string.trade_setup_create_title else R.string.trade_setup_edit_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(
                    name,
                    { name = it.take(64); error = null },
                    label = { Text(stringResource(R.string.trade_setup_name)) },
                    singleLine = true,
                    modifier = Modifier.testTag("trade_setup_name"),
                )
                OutlinedTextField(
                    description,
                    { description = it.take(500); error = null },
                    label = { Text(stringResource(R.string.trade_setup_description_field)) },
                    minLines = 2,
                )
                OutlinedTextField(
                    rulesText,
                    { rulesText = it; error = null },
                    label = { Text(stringResource(R.string.trade_setup_rules_field)) },
                    supportingText = { Text(stringResource(R.string.trade_setup_rules_help)) },
                    minLines = 4,
                    modifier = Modifier.testTag("trade_setup_rules"),
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    try {
                        val normalizedName = name.trim()
                        val rules = rulesText.lines().map(String::trim).filter(String::isNotEmpty)
                        require(normalizedName.isNotBlank()) { setupNameRequiredMessage }
                        require(rules.size <= 12) { setupRuleLimitMessage }
                        require(rules.distinct().size == rules.size) { setupRuleDuplicateMessage }
                        val oldRules = initial?.rules.orEmpty()
                        val now = System.currentTimeMillis()
                        onSave(
                            TradeSetup(
                                id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                                name = normalizedName,
                                description = description.trim().ifBlank { null },
                                rules = rules.mapIndexed { index, title ->
                                    oldRules.getOrNull(index)?.copy(title = title) ?: TradeSetupRule(title = title)
                                },
                                isArchived = false,
                                createdAtEpochMillis = initial?.createdAtEpochMillis ?: now,
                                updatedAtEpochMillis = maxOf(now, initial?.createdAtEpochMillis ?: now),
                            ),
                        )
                    } catch (failure: IllegalArgumentException) {
                        error = failure.message ?: invalidSetupMessage
                    }
                },
                modifier = Modifier.testTag("trade_setup_save"),
            ) { Text(stringResource(R.string.trade_setup_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
private fun EmotionRatingRow(
    title: String,
    selected: Int?,
    testTag: String,
    onSelected: (Int?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
        Text(title, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
            FilterChip(
                selected = selected == null,
                onClick = { onSelected(null) },
                label = { Text(stringResource(R.string.trade_optional_not_set)) },
                modifier = Modifier.testTag("${testTag}_none"),
            )
            (1..5).forEach { rating ->
                FilterChip(
                    selected = selected == rating,
                    onClick = { onSelected(rating) },
                    label = { Text(PersianDigits.toPersian(rating.toString())) },
                    modifier = Modifier.testTag("${testTag}_$rating"),
                )
            }
        }
    }
}

private fun mistakeTagResource(tag: String): Int = when (tag) {
    TradeMistakeTag.FOMO.name -> R.string.trade_mistake_fomo
    TradeMistakeTag.REVENGE.name -> R.string.trade_mistake_revenge
    TradeMistakeTag.EARLY_ENTRY.name -> R.string.trade_mistake_early_entry
    TradeMistakeTag.LATE_ENTRY.name -> R.string.trade_mistake_late_entry
    TradeMistakeTag.EARLY_EXIT.name -> R.string.trade_mistake_early_exit
    TradeMistakeTag.MOVED_STOP.name -> R.string.trade_mistake_moved_stop
    TradeMistakeTag.OVERRISK.name -> R.string.trade_mistake_overrisk
    TradeMistakeTag.IGNORED_SETUP.name -> R.string.trade_mistake_ignored_setup
    TradeMistakeTag.OVERTRADING.name -> R.string.trade_mistake_overtrading
    else -> R.string.trade_mistake_no_plan
}

@Composable
private fun ChecklistRow(
    label: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onChecked: (Boolean) -> Unit,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
        Checkbox(checked = checked, onCheckedChange = onChecked)
        Text(label, modifier = Modifier.padding(top = TraderSpacing.md), style = MaterialTheme.typography.bodyMedium)
    }
}
