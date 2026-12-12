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
        ClosedTradeSummarySection(closed)

        TradeSetupsSection(
            trades = trades,
            setups = setups,
            onAddSetup = { editingSetup = null; setupEditorVisible = true },
            onEditSetup = { editingSetup = it; setupEditorVisible = true },
            onArchiveSetup = { archiveSetupTarget = it },
        )

        Mt5NotificationInboxSection(
            pendingNotifications = pendingNotifications,
            recentReviewedNotifications = recentReviewedNotifications,
            mt5CaptureWarning = mt5CaptureWarning,
            onDismissMt5CaptureWarning = onDismissMt5CaptureWarning,
            onEditNotification = { editingNotification = it },
            onImportAsOpenTrade = { importOpenTarget = it },
            onImportAsCloseTrade = { importCloseTarget = it },
            onReviewNotification = onReviewNotification,
            onDiscardNotification = onDiscardNotification,
            onClearReviewedHistory = { showClearHistoryConfirmation = true },
        )

        TradeFiltersSection(
            trades = trades,
            filteredTrades = filteredTrades,
            activeSetups = activeSetups,
            savedFilters = savedFilters,
            filterCriteria = filterCriteria,
            timezoneId = timezoneId,
            localeTag = localeTag,
            selectedSavedFilterId = selectedSavedFilterId,
            filterFailure = filterFailure,
            exportStatus = exportStatus,
            exportFailure = exportFailure,
            exportBusy = exportBusy,
            onCriteriaChange = { filterCriteria = it; selectedSavedFilterId = null },
            onSelectedSavedFilterChange = { selectedSavedFilterId = it },
            onPickDate = { target, initialDate ->
                pickerInitialDate = initialDate
                datePickerTarget = target
            },
            onSaveFilterRequested = { savedFilterName = ""; showSaveFilterDialog = true },
            onExportRequested = { exportFailure = null; showExportPreview = true },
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
            onClearFilterFailure = { filterFailure = null },
        )
        TradeListSection(
            allTrades = trades,
            visibleTrades = filteredTrades,
            setups = setups,
            isLoading = isLoading,
            onEditTrade = { editing = it; showEditor = true },
            onDeleteTrade = { deleteTarget = it },
        )
        TradeFilterDialogs(
            showSaveFilterDialog = showSaveFilterDialog,
            savedFilterName = savedFilterName,
            filterCriteria = filterCriteria,
            onSavedFilterNameChange = { savedFilterName = it },
            onSaveFilter = { saved ->
                coroutineScope.launch {
                    runCatching { onSaveFilter(saved) }
                        .onSuccess {
                            filterFailure = null
                            selectedSavedFilterId = saved.id
                            showSaveFilterDialog = false
                        }
                        .onFailure { filterFailure = context.getString(R.string.trade_filter_save_failed) }
                }
            },
            onDismissSaveFilter = { showSaveFilterDialog = false },
            showExportPreview = showExportPreview,
            filteredTrades = filteredTrades,
            setups = setups,
            timezoneId = timezoneId,
            localeTag = localeTag,
            exportBusy = exportBusy,
            exportFormat = exportFormat,
            onExportFormatChange = { exportFormat = it },
            onSaveExport = { format ->
                val text = TradeExportFormatter.format(trades=filteredTrades,setups=setups,timezoneId=timezoneId,localeTag=localeTag,format=format)
                pendingExport?.fill(0)
                pendingExport = text.toByteArray(StandardCharsets.UTF_8)
                showExportPreview = false
                createExportDocument.launch("trades-" + LocalDate.now(ZoneId.of(timezoneId)) + "." + format.extension)
            },
            onDismissExport = { showExportPreview = false },
            datePickerTarget = datePickerTarget,
            pickerInitialDate = pickerInitialDate,
            onDismissDatePicker = { datePickerTarget = null },
            onDateSelected = { target, selected ->
                val day = selected.toEpochDay()
                filterCriteria = when(target) {
                    TradeDateTarget.FROM -> filterCriteria.copy(fromEpochDay=day,toEpochDay=filterCriteria.toEpochDay?.takeIf{it>=day})
                    TradeDateTarget.TO -> filterCriteria.copy(toEpochDay=day,fromEpochDay=filterCriteria.fromEpochDay?.takeIf{it<=day})
                }
                selectedSavedFilterId = null
                datePickerTarget = null
            },
        )
        TradingActionDialogs(
            showClearHistoryConfirmation = showClearHistoryConfirmation,
            onDismissClearHistory = { showClearHistoryConfirmation = false },
            onConfirmClearHistory = { onClearReviewedHistory(); showClearHistoryConfirmation = false },
            importOpenTarget = importOpenTarget,
            onDismissImportOpen = { importOpenTarget = null },
            onImportOpenTrade = onImportAsOpenTrade,
            importCloseTarget = importCloseTarget,
            trades = trades,
            onDismissImportClose = { importCloseTarget = null },
            onImportCloseTrade = onImportAsCloseTrade,
            editingNotification = editingNotification,
            onDismissEditingNotification = { editingNotification = null },
            onEditNotification = onEditNotification,
            showEditor = showEditor,
            editing = editing,
            primarySymbol = primarySymbol,
            setups = setups,
            onDismissEditor = { showEditor = false },
            onSaveTrade = { onSaveTrade(it); showEditor = false },
            setupEditorVisible = setupEditorVisible,
            editingSetup = editingSetup,
            onDismissSetupEditor = { setupEditorVisible = false; editingSetup = null },
            onSaveSetup = { onSaveSetup(it); setupEditorVisible = false; editingSetup = null },
            archiveSetupTarget = archiveSetupTarget,
            onDismissArchiveSetup = { archiveSetupTarget = null },
            onArchiveSetup = onArchiveSetup,
            deleteTarget = deleteTarget,
            onDismissDeleteTrade = { deleteTarget = null },
            onDeleteTrade = onDeleteTrade,
        )

}


