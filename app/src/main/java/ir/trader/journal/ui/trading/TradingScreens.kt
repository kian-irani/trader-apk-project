package ir.trader.journal.ui.trading

import java.io.File
import ir.trader.journal.domain.model.TradeAttachment
import ir.trader.journal.domain.model.TradeAttachmentImportResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.produceState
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
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.trading.TradeAnalytics
import ir.trader.journal.domain.trading.TradeSetupAnalytics
import kotlinx.coroutines.flow.collect
import ir.trader.journal.domain.trading.ManualMarkError
import ir.trader.journal.domain.trading.ManualMarkResult
import ir.trader.journal.domain.trading.TradeEdit
import ir.trader.journal.domain.trading.TradeEditError
import ir.trader.journal.domain.trading.TradeEditRecord
import ir.trader.journal.domain.trading.TradeEditResult
import ir.trader.journal.domain.trading.TradeEditWarning


@Composable
fun TradingScreen(
    trades: List<TradeRecord>,
    primarySymbol: String,
    isLoading: Boolean,
    onSaveTrade: (TradeRecord) -> Unit,
    onDeleteTrade: (String) -> Unit,
    observeTradeEditHistory: (String) -> Flow<List<TradeEditRecord>> = { emptyFlow() },
    onEditClosedTrade: suspend (String, TradeEdit) -> TradeEditResult = { _, _ ->
        TradeEditResult.Rejected(listOf(TradeEditError.InvalidRecord("Trade edit repository is unavailable")))
    },
    onSetManualMark: suspend (String, Double?) -> ManualMarkResult = { _, _ ->
        ManualMarkResult.Rejected(ManualMarkError.INVALID_PRICE)
    },
    pendingNotifications: List<Mt5PendingNotification> = emptyList(),
    recentReviewedNotifications: List<Mt5PendingNotification> = emptyList(),
    onReviewNotification: (String) -> Unit = {},
    onDiscardNotification: (String) -> Unit = {},
    onEditNotification: (String, Mt5NotificationEvent) -> Unit = { _, _ -> },
    onImportAsOpenTrade: (String) -> Unit = {},
    onImportAsCloseTrade: (String, String) -> Unit = { _, _ -> },
    onUndoAutoApply: (String) -> Unit = {},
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
    observeTradeAttachments: (String) -> Flow<List<TradeAttachment>> = { emptyFlow() },
    resolveTradeAttachmentFile: (String) -> File? = { null },
    onAddTradeAttachments: suspend (String, List<Uri>) -> TradeAttachmentImportResult = { _, _ ->
        TradeAttachmentImportResult(importedCount = 0, skippedCount = 0)
    },
    onDeleteTradeAttachment: suspend (String) -> Unit = {},
) {
    var editing by remember { mutableStateOf<TradeRecord?>(null) }
    var tradeEditSaving by remember { mutableStateOf(false) }
    var tradeEditSaved by remember { mutableStateOf(false) }
    var tradeEditFeedback by remember { mutableStateOf<String?>(null) }
    var tradeEditFeedbackIsError by remember { mutableStateOf(false) }
    var manualMarkTarget by remember { mutableStateOf<TradeRecord?>(null) }
    var manualMarkSaving by remember { mutableStateOf(false) }
    var manualMarkSaved by remember { mutableStateOf(false) }
    var manualMarkFeedback by remember { mutableStateOf<String?>(null) }
    var manualMarkFeedbackIsError by remember { mutableStateOf(false) }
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
    val tradeEditHistory = produceState(
        initialValue = emptyList<TradeEditRecord>(),
        key1 = editing?.id,
    ) {
        val selectedTradeId = editing?.id ?: return@produceState
        observeTradeEditHistory(selectedTradeId).collect { value = it }
    }.value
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
        TradeSummarySection(closed = closed, openTradeCount = trades.size - closed.size, groups = closedGroups)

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
            onUndoAutoApply = onUndoAutoApply,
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
            onEdit = {
                editing = it
                tradeEditSaving = false
                tradeEditSaved = false
                tradeEditFeedback = null
                tradeEditFeedbackIsError = false
                showEditor = true
            },
            onDelete = { deleteTarget = it },
            onManualMark = {
                manualMarkTarget = it
                manualMarkSaving = false
                manualMarkSaved = false
                manualMarkFeedback = null
                manualMarkFeedbackIsError = false
            },
            localeTag = localeTag,
            timezoneId = timezoneId,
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
        localeTag = localeTag,
        timezoneId = timezoneId,
        tradeEditHistory = tradeEditHistory,
        tradeEditSaving = tradeEditSaving,
        tradeEditSaved = tradeEditSaved,
        tradeEditFeedback = tradeEditFeedback,
        tradeEditFeedbackIsError = tradeEditFeedbackIsError,
        manualMarkTarget = manualMarkTarget,
        manualMarkSaving = manualMarkSaving,
        manualMarkSaved = manualMarkSaved,
        manualMarkFeedback = manualMarkFeedback,
        manualMarkFeedbackIsError = manualMarkFeedbackIsError,
        setupEditorVisible = setupEditorVisible,
        editingSetup = editingSetup,
        archiveSetupTarget = archiveSetupTarget,
        deleteTarget = deleteTarget,
        onDismissEditingNotification = { editingNotification = null },
        onSaveEditingNotification = { notification, event ->
            onEditNotification(notification.id, event)
            editingNotification = null
        },
        onDismissTradeEditor = {
            showEditor = false
            editing = null
            tradeEditSaved = false
            tradeEditFeedback = null
        },
        onSaveTrade = {
            onSaveTrade(it)
            showEditor = false
            editing = null
        },
        onSaveClosedTrade = { edit ->
            val targetTradeId = editing?.id
            if (targetTradeId != null && !tradeEditSaving && !tradeEditSaved) {
                coroutineScope.launch {
                    tradeEditSaving = true
                    tradeEditFeedback = null
                    runCatching { onEditClosedTrade(targetTradeId, edit) }
                        .onSuccess { result ->
                            when (result) {
                                is TradeEditResult.Applied -> {
                                    tradeEditSaved = true
                                    tradeEditFeedbackIsError = false
                                    tradeEditFeedback = context.getString(
                                        if (TradeEditWarning.PROFIT_LOSS_NOT_RECALCULATED in result.warnings) {
                                            R.string.trade_closed_edit_saved_pnl_warning
                                        } else {
                                            R.string.trade_closed_edit_saved
                                        },
                                    )
                                }
                                TradeEditResult.NoChange -> {
                                    tradeEditFeedbackIsError = false
                                    tradeEditFeedback = context.getString(R.string.trade_closed_edit_no_change)
                                }
                                is TradeEditResult.Rejected -> {
                                    tradeEditFeedbackIsError = true
                                    tradeEditFeedback = context.getString(
                                        when (result.errors.firstOrNull()) {
                                            TradeEditError.NotFound -> R.string.trade_closed_edit_not_found
                                            TradeEditError.NotClosed,
                                            TradeEditError.CannotReopen,
                                            TradeEditError.CannotClearExitPrice -> R.string.trade_closed_edit_invalid
                                            TradeEditError.ReasonTooLong -> R.string.trade_closed_edit_reason_too_long
                                            else -> R.string.trade_closed_edit_failed
                                        },
                                    )
                                }
                            }
                        }
                        .onFailure {
                            tradeEditFeedbackIsError = true
                            tradeEditFeedback = context.getString(R.string.trade_closed_edit_failed)
                        }
                    tradeEditSaving = false
                }
            }
        },
        onSaveManualMark = { price ->
            val targetTradeId = manualMarkTarget?.id
            if (targetTradeId != null && !manualMarkSaving && !manualMarkSaved) {
                coroutineScope.launch {
                    manualMarkSaving = true
                    manualMarkFeedback = null
                    runCatching { onSetManualMark(targetTradeId, price) }
                        .onSuccess { result ->
                            when (result) {
                                is ManualMarkResult.Applied -> {
                                    manualMarkTarget = result.trade
                                    manualMarkSaved = true
                                    manualMarkFeedbackIsError = false
                                    manualMarkFeedback = context.getString(
                                        if (price == null) R.string.trade_manual_mark_cleared else R.string.trade_manual_mark_saved,
                                    )
                                }
                                is ManualMarkResult.Rejected -> {
                                    manualMarkFeedbackIsError = true
                                    manualMarkFeedback = context.getString(
                                        when (result.error) {
                                            ManualMarkError.TRADE_NOT_FOUND -> R.string.trade_manual_mark_not_found
                                            ManualMarkError.TRADE_CLOSED -> R.string.trade_manual_mark_closed
                                            ManualMarkError.INVALID_PRICE -> R.string.trade_manual_mark_invalid
                                            ManualMarkError.NO_VALID_RISK -> R.string.trade_manual_mark_no_risk
                                        },
                                    )
                                }
                            }
                        }
                        .onFailure {
                            manualMarkFeedbackIsError = true
                            manualMarkFeedback = context.getString(R.string.trade_manual_mark_failed)
                        }
                    manualMarkSaving = false
                }
            }
        },
        onDismissManualMark = {
            manualMarkTarget = null
            manualMarkSaved = false
            manualMarkFeedback = null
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
    reviewTarget?.let { trade ->
        TradeReviewSheet(
            trade = trade,
            setups = setups,
            onDismiss = { reviewTarget = null },
            onSave = onSaveReview,
            observeAttachments = observeTradeAttachments,
            resolveAttachmentFile = resolveTradeAttachmentFile,
            onAddAttachments = onAddTradeAttachments,
            onDeleteAttachment = onDeleteTradeAttachment,
        )
    }
}
