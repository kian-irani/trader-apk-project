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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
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
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.rememberLazyListState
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
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.trading.TradeAnalytics
import ir.trader.journal.domain.trading.TradeSetupAnalytics
import ir.trader.journal.domain.trading.TradeEdit
import ir.trader.journal.domain.trading.TradeEditRecord
import ir.trader.journal.domain.trading.TradeEditResult
import ir.trader.journal.domain.trading.ManualMarkError
import ir.trader.journal.domain.trading.ManualMarkResult


internal fun useTradingExpandedTwoPane(screenWidthDp: Int): Boolean = screenWidthDp >= 840

@Composable
fun TradingScreen(
    trades: List<TradeRecord>,
    primarySymbol: String,
    isLoading: Boolean,
    onSaveTrade: (TradeRecord) -> Unit,
    onDeleteTrade: (String) -> Unit,
    accountProfiles: List<TradingAccountProfile>? = emptyList(),
    instrumentProfiles: List<TradingInstrumentProfile>? = emptyList(),
    onSaveAccountProfile: suspend (TradingAccountProfile) -> Unit = {},
    onArchiveAccountProfile: suspend (String) -> Boolean = { false },
    onSaveInstrumentProfile: suspend (TradingInstrumentProfile) -> Unit = {},
    onArchiveInstrumentProfile: suspend (String) -> Boolean = { false },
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
    observeTradeEditHistory: (String) -> Flow<List<TradeEditRecord>> = { emptyFlow() },
    onEditClosedTrade: suspend (String, TradeEdit) -> TradeEditResult = { _, _ -> TradeEditResult.NoChange },
    onSetManualMark: suspend (String, Double?) -> ManualMarkResult = { _, _ ->
        ManualMarkResult.Rejected(ManualMarkError.NO_VALID_RISK)
    },
) {
    var editing by remember { mutableStateOf<TradeRecord?>(null) }
    var tradeEditHostState by remember { mutableStateOf(TradeEditDialogHostState()) }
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
    val useExpandedTwoPane = useTradingExpandedTwoPane(LocalConfiguration.current.screenWidthDp)
    // Keep pane and history positions above the width branch so resizing preserves navigation within the screen.
    val primaryPaneScrollState = rememberScrollState()
    val historyPaneScrollState = rememberScrollState()
    val tradeHistoryListState = rememberLazyListState()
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

    val primaryPaneContent: @Composable () -> Unit = {
        TradingScreenHeader(riskEvaluations = riskEvaluations, showSessionClock = showSessionClock, brokerUtcOffsetHours = brokerUtcOffsetHours)
        Button(
            onClick = { editing = null; showEditor = true },
            modifier = Modifier.fillMaxWidth().testTag("trade_add"),
        ) {
            Text(stringResource(R.string.trade_editor_new_title))
        }
        TradingProfilesSection(
            accounts = accountProfiles,
            instruments = instrumentProfiles,
            onSaveAccount = onSaveAccountProfile,
            onArchiveAccount = onArchiveAccountProfile,
            onSaveInstrument = onSaveInstrumentProfile,
            onArchiveInstrument = onArchiveInstrumentProfile,
        )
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
    }
    val historyPaneContent: @Composable () -> Unit = {
        TradeHistorySection(
            isLoading = isLoading,
            trades = trades,
            filteredTrades = filteredTrades,
            setups = setups,
            loadError = loadError,
            onRetry = onRetry,
            onReview = { reviewTarget = it },
            onEdit = { trade ->
                if (trade.closedAtEpochMillis != null || trade.exitPrice != null) {
                    showEditor = false
                    tradeEditHostState = tradeEditHostState.showClosedTrade(trade)
                } else {
                    tradeEditHostState = tradeEditHostState.dismiss()
                    editing = trade
                    showEditor = true
                }
            },
            onManualMark = { trade ->
                showEditor = false
                tradeEditHostState = tradeEditHostState.showManualMark(trade)
            },
            onDelete = { deleteTarget = it },
            listState = tradeHistoryListState,
        )
    }

    if (useExpandedTwoPane) {
        Row(
            modifier = Modifier.fillMaxSize().padding(TraderSpacing.lg).testTag("trading_expanded_two_pane"),
            horizontalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
        ) {
            Column(
                modifier = Modifier.weight(1.1f).fillMaxHeight()
                    .verticalScroll(primaryPaneScrollState)
                    .testTag("trading_expanded_primary_pane"),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
            ) {
                primaryPaneContent()
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight()
                    .verticalScroll(historyPaneScrollState)
                    .testTag("trading_expanded_history_pane"),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
            ) {
                historyPaneContent()
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg).verticalScroll(primaryPaneScrollState),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
        ) {
            primaryPaneContent()
            historyPaneContent()
        }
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
        accountProfiles = accountProfiles.orEmpty(),
        instrumentProfiles = instrumentProfiles.orEmpty(),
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
    TradeEditDialogHost(
        target = tradeEditHostState.activeTarget,
        observeEditHistory = observeTradeEditHistory,
        localeTag = localeTag,
        timezoneId = timezoneId,
        onDismiss = { tradeEditHostState = tradeEditHostState.dismiss() },
        onEditClosedTrade = onEditClosedTrade,
        onSetManualMark = onSetManualMark,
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
