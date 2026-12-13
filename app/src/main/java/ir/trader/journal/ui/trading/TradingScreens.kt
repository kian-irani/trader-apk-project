package ir.trader.journal.ui.trading

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.model.TradeFilterCriteria
import ir.trader.journal.domain.trading.TradeExportFormat
import ir.trader.journal.domain.trading.TradeExportFormatter
import ir.trader.journal.domain.trading.TradeFilterEngine
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import ir.trader.journal.R
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeEditHistory
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.trading.TradeAnalytics
import ir.trader.journal.domain.trading.TradeSetupAnalytics


@Composable
fun TradingScreen(
    trades: List<TradeRecord>,
    primarySymbol: String,
    isLoading: Boolean,
    onSaveTrade: (TradeRecord) -> Unit,
    onSaveClosedTrade: suspend (TradeRecord, Long) -> Unit = { trade, _ -> onSaveTrade(trade) },
    onLoadTradeEditHistory: suspend (String) -> List<TradeEditHistory> = { emptyList() },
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
    loadError: String? = null,
    onRetry: (() -> Unit)? = null,
    onSaveReview: suspend (TradeRecord) -> Unit = { onSaveTrade(it) },
) {
    var editing by remember { mutableStateOf<TradeRecord?>(null) }
    var editHistoryTarget by remember { mutableStateOf<TradeRecord?>(null) }
    var editHistory by remember { mutableStateOf<List<TradeEditHistory>>(emptyList()) }
    var editHistoryLoading by remember { mutableStateOf(false) }
    var editHistoryError by remember { mutableStateOf<String?>(null) }
    var reviewTarget by remember { mutableStateOf<TradeRecord?>(null) }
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
    fun loadEditHistory(trade: TradeRecord) {
        editHistoryTarget = trade
        editHistory = emptyList()
        editHistoryError = null
        editHistoryLoading = true
        coroutineScope.launch {
            try {
                editHistory = onLoadTradeEditHistory(trade.id)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                editHistoryError = context.getString(R.string.v2_trade_edit_history_error)
            } finally {
                editHistoryLoading = false
            }
        }
    }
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
        TradingScreenHeader(riskEvaluations = riskEvaluations, showSessionClock = showSessionClock, brokerUtcOffsetHours = brokerUtcOffsetHours)
        TradeSummarySection(closed = closed, groups = closedGroups)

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
            loadError = loadError,
            onRetry = onRetry,
            onReview = { reviewTarget = it },
            onEdit = { editing = it; showEditor = true },
            onDelete = { deleteTarget = it },
            localeTag = localeTag,
            timezoneId = timezoneId,
            onViewEditHistory = ::loadEditHistory,
        )
    }
    TradeFilterDialogHost(
        showSaveFilterDialog = showSaveFilterDialog,
        savedFilterName = savedFilterName,
        onSavedFilterNameChange = { savedFilterName = it.take(40) },
        onDismissSaveFilter = { showSaveFilterDialog = false },
        onConfirmSaveFilter = {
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
        showExportPreview = showExportPreview,
        filteredTradesCount = filteredTrades.size,
        exportBusy = exportBusy,
        exportFormat = exportFormat,
        onExportFormatChange = { exportFormat = it },
        onDismissExport = { showExportPreview = false },
        onConfirmExport = {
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
        datePickerTarget = datePickerTarget,
        pickerInitialDate = pickerInitialDate,
        localeTag = localeTag,
        onDismissDatePicker = { datePickerTarget = null },
        onDateSelected = { target, selected ->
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
    Mt5NotificationDialogHost(
        showClearHistoryConfirmation = showClearHistoryConfirmation,
        importOpenTarget = importOpenTarget,
        importCloseTarget = importCloseTarget,
        trades = trades,
        onDismissClearHistory = { showClearHistoryConfirmation = false },
        onConfirmClearHistory = {
            onClearReviewedHistory()
            showClearHistoryConfirmation = false
        },
        onDismissImportOpen = { importOpenTarget = null },
        onConfirmImportOpen = {
            onImportAsOpenTrade(it.id)
            importOpenTarget = null
        },
        onDismissImportClose = { importCloseTarget = null },
        onConfirmImportClose = { notification, tradeId ->
            onImportAsCloseTrade(notification.id, tradeId)
            importCloseTarget = null
        },
    )
    TradeManagementDialogHost(
        editingNotification = editingNotification,
        tradeEditorVisible = showEditor,
        editingTrade = editing,
        defaultSymbol = primarySymbol,
        setups = setups,
        setupEditorVisible = setupEditorVisible,
        editingSetup = editingSetup,
        archiveSetupTarget = archiveSetupTarget,
        deleteTarget = deleteTarget,
        onDismissEditingNotification = { editingNotification = null },
        onSaveEditingNotification = { notification, event ->
            onEditNotification(notification.id, event)
            editingNotification = null
        },
        onDismissTradeEditor = { showEditor = false },
        onSaveTrade = {
            onSaveTrade(it)
            showEditor = false
        },
        onSaveClosedTrade = { trade, expectedUpdatedAt ->
            onSaveClosedTrade(trade, expectedUpdatedAt)
        },
        onDismissSetupEditor = { setupEditorVisible = false },
        onSaveSetup = {
            onSaveSetup(it)
            setupEditorVisible = false
            editingSetup = null
        },
        onDismissArchive = { archiveSetupTarget = null },
        onConfirmArchive = {
            onArchiveSetup(it.id)
            archiveSetupTarget = null
        },
        onDismissDelete = { deleteTarget = null },
        onConfirmDelete = {
            onDeleteTrade(it.id)
            deleteTarget = null
        },
    )
    editHistoryTarget?.let { trade ->
        TradeEditHistoryDialog(
            trade = trade,
            history = editHistory,
            isLoading = editHistoryLoading,
            error = editHistoryError,
            timezoneId = timezoneId,
            localeTag = localeTag,
            onRetry = { loadEditHistory(trade) },
            onDismiss = {
                editHistoryTarget = null
                editHistory = emptyList()
                editHistoryError = null
            },
        )
    }
    reviewTarget?.let { trade ->
        TradeReviewSheet(
            trade = trade,
            setups = setups,
            onDismiss = { reviewTarget = null },
            onSave = onSaveReview,
        )
    }
}
