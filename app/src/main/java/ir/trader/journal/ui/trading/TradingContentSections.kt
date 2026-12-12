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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.style.TextDirection
import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.model.TradeFilterCriteria
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.presentation.PnlTone
import ir.trader.journal.domain.presentation.TraderPresentation
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5TradeSide
import ir.trader.journal.domain.trading.TradeNotesCodec
import ir.trader.journal.domain.trading.TradeRiskCalculator
import ir.trader.journal.domain.trading.TradeSetupSummary
import ir.trader.journal.domain.sessions.MarketSessionClock
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.v2.TraderPnlText
import ir.trader.journal.ui.components.v2.TraderStatTile
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.trading.formatTradePrice
import ir.trader.journal.ui.trading.formatTradeRatio
import ir.trader.journal.ui.trading.formatTradePercent
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale

@Composable
internal fun TradeSetupsSection(
    activeSetups: List<TradeSetup>,
    setupSummaries: List<TradeSetupSummary>,
    onAdd: () -> Unit,
    onEdit: (TradeSetup) -> Unit,
    onArchive: (TradeSetup) -> Unit,
) {
    Card {
        Column(
            Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Text(stringResource(R.string.trade_setups_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.trade_setups_description), style = MaterialTheme.typography.bodySmall)
            Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().testTag("trade_setup_add")) {
                Text(stringResource(R.string.trade_setup_add))
            }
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
                        TextButton(onClick = { onEdit(setup) }, modifier = Modifier.testTag("trade_setup_edit_${setup.id}")) {
                            Text(stringResource(R.string.trade_setup_edit))
                        }
                        TextButton(onClick = { onArchive(setup) }, modifier = Modifier.testTag("trade_setup_archive_${setup.id}")) {
                            Text(stringResource(R.string.trade_setup_archive))
                        }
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
                                summary.averageRealizedR?.let { TraderPresentation.formatSigned(it, suffix = "R") } ?: "—",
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
}

@Composable
internal fun Mt5InboxSection(
    pendingNotifications: List<Mt5PendingNotification>,
    recentReviewedNotifications: List<Mt5PendingNotification>,
    captureWarning: Mt5CaptureWarning?,
    onDismissWarning: () -> Unit,
    onEdit: (Mt5PendingNotification) -> Unit,
    onImportOpen: (Mt5PendingNotification) -> Unit,
    onImportClose: (Mt5PendingNotification) -> Unit,
    onReview: (String) -> Unit,
    onDiscard: (String) -> Unit,
    onClearReviewedHistory: () -> Unit,
) {
    Card {
        Column(
            Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Text("اعلان‌های معاملاتی MT5", style = MaterialTheme.typography.titleMedium)
            Text(
                "رویدادهای دریافت‌شده تا زمان تأیید شما در این صف می‌مانند؛ هیچ موردی خودکار به معامله نهایی تبدیل نمی‌شود.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            captureWarning?.let { warning ->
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
                TextButton(onClick = onDismissWarning, modifier = Modifier.testTag("mt5_capture_warning_dismiss")) {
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
                    Column(
                        Modifier.fillMaxWidth().padding(TraderSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        Text(
                            "${event.symbol} • ${if (event.side == Mt5TradeSide.BUY) "خرید" else "فروش"} • ${event.eventKind.name}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text("حجم: ${formatTradePrice(event.volume)}  |  قیمت: ${event.price?.let(::formatTradePrice) ?: "—"}")
                        Text("SL: ${event.stopLoss?.let(::formatTradePrice) ?: "—"}  |  TP: ${event.takeProfit?.let(::formatTradePrice) ?: "—"}")
                        event.profit?.let { Text("سود/زیان اعلان: ${formatTradePrice(it)} ${event.profitCurrency.orEmpty()}") }
                        Text("Ticket: ${event.referenceTicket}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            TextButton(onClick = { onEdit(event) }) { Text("اصلاح اطلاعات") }
                            if (event.eventKind == Mt5EventKind.DEAL) {
                                TextButton(onClick = { onImportOpen(event) }) { Text("ثبت معامله باز") }
                                TextButton(onClick = { onImportClose(event) }) { Text("ثبت خروج") }
                            }
                            TextButton(onClick = { onReview(event.id) }) { Text("بررسی شد") }
                            TextButton(onClick = { onDiscard(event.id) }) { Text("حذف") }
                        }
                    }
                }
            }
        }
    }
    if (recentReviewedNotifications.isNotEmpty()) {
        Card {
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Text("تاریخچه اعلان‌های بررسی‌شده", style = MaterialTheme.typography.titleMedium)
                    TextButton(
                        onClick = onClearReviewedHistory,
                        modifier = Modifier.testTag("mt5_clear_reviewed_history"),
                    ) { Text("پاک‌سازی تاریخچه") }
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

@Composable
internal fun TradeFilterPanel(
    tradesCount: Int,
    filteredTradesCount: Int,
    activeSetups: List<TradeSetup>,
    filterCriteria: TradeFilterCriteria,
    selectedSavedFilterId: String?,
    savedFilters: List<SavedTradeFilter>,
    timezoneId: String,
    localeTag: String,
    filterFailure: String?,
    exportStatus: String?,
    exportFailure: String?,
    exportBusy: Boolean,
    onCriteriaChange: (TradeFilterCriteria) -> Unit,
    onPickFromDate: () -> Unit,
    onPickToDate: () -> Unit,
    onClear: () -> Unit,
    onSave: () -> Unit,
    onExport: () -> Unit,
    onApplySavedFilter: (SavedTradeFilter) -> Unit,
    onDeleteSavedFilter: (SavedTradeFilter) -> Unit,
) {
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
                onValueChange = { onCriteriaChange(filterCriteria.copy(query = it.take(120))) },
                modifier = Modifier.fillMaxWidth().testTag("trade_filter_search"),
                label = { Text(stringResource(R.string.trade_filter_search_label)) },
                singleLine = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(
                    value = filterCriteria.symbol,
                    onValueChange = { onCriteriaChange(filterCriteria.copy(symbol = it.take(32).uppercase(Locale.ROOT))) },
                    modifier = Modifier.weight(1f).testTag("trade_filter_symbol"),
                    label = { Text(stringResource(R.string.trade_filter_symbol_label)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = filterCriteria.accountAlias,
                    onValueChange = { onCriteriaChange(filterCriteria.copy(accountAlias = it.take(64))) },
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
                    onClick = { onCriteriaChange(filterCriteria.copy(setupId = null)) },
                    label = { Text(stringResource(R.string.trade_filter_any_setup)) },
                )
                activeSetups.forEach { setup ->
                    FilterChip(
                        selected = filterCriteria.setupId == setup.id,
                        onClick = { onCriteriaChange(filterCriteria.copy(setupId = setup.id)) },
                        label = { Text(setup.name) },
                        modifier = Modifier.testTag("trade_filter_setup_${setup.id}"),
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
                    onClick = { onCriteriaChange(filterCriteria.copy(sessionId = null)) },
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
                        onClick = { onCriteriaChange(filterCriteria.copy(sessionId = session.id)) },
                        label = { Text(stringResource(label)) },
                        modifier = Modifier.testTag("trade_filter_session_" + session.id),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                TextButton(onClick = onPickFromDate, modifier = Modifier.weight(1f).testTag("trade_filter_from_date")) {
                    Text(
                        stringResource(
                            R.string.trade_filter_from_date_value,
                            filterCriteria.fromEpochDay?.let { DateFormatter.formatDate(LocalDate.ofEpochDay(it), localeTag) }
                                ?: stringResource(R.string.trade_filter_any_date),
                        ),
                    )
                }
                TextButton(onClick = onPickToDate, modifier = Modifier.weight(1f).testTag("trade_filter_to_date")) {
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
                TextButton(onClick = onClear, modifier = Modifier.testTag("trade_filter_clear")) {
                    Text(stringResource(R.string.trade_filter_clear))
                }
                TextButton(
                    onClick = onSave,
                    enabled = !filterCriteria.isEmpty && savedFilters.size < 20,
                    modifier = Modifier.testTag("trade_filter_save"),
                ) { Text(stringResource(R.string.trade_filter_save)) }
                TextButton(
                    onClick = onExport,
                    enabled = filteredTradesCount > 0 && !exportBusy,
                    modifier = Modifier.testTag("trade_filter_export"),
                ) { Text(stringResource(R.string.trade_filter_export)) }
            }
            Text(
                stringResource(R.string.trade_filter_results_count, filteredTradesCount, tradesCount),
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
                                onClick = { onApplySavedFilter(saved) },
                                label = { Text(saved.name) },
                                modifier = Modifier.weight(1f).testTag("trade_saved_filter_" + saved.id),
                            )
                            TextButton(
                                onClick = { onDeleteSavedFilter(saved) },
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
}

@Composable
internal fun TradeHistorySection(
    isLoading: Boolean,
    trades: List<TradeRecord>,
    filteredTrades: List<TradeRecord>,
    setups: List<TradeSetup>,
    onEdit: (TradeRecord) -> Unit,
    onDelete: (TradeRecord) -> Unit,
) {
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
        LazyColumn(
            modifier = Modifier.heightIn(max = 480.dp).testTag("trade_list"),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            items(filteredTrades, key = { it.id }) { trade ->
                val metrics = TradeRiskCalculator.calculate(trade)
                Card(modifier = Modifier.testTag("trade_card_" + trade.id)) {
                    Column(
                        Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        Text(
                            "${trade.symbol} • ${if (trade.direction == TradeDirection.BUY) "خرید" else "فروش"}",
                            style = MaterialTheme.typography.titleMedium,
                        )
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
                        Text("ریسک قیمتی: ${metrics.stopDistance?.let { formatTradePrice(it) } ?: "نامشخص"}  |  نسبت سود به ریسک: ${metrics.rewardToRisk?.let(::formatTradeRatio) ?: "—"}")
                        if (trade.exitPrice != null) {
                            Text("خروج: ${formatTradePrice(trade.exitPrice)}")
                            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                                TraderPnlText(
                                    text = TraderPresentation.formatSigned(
                                        trade.profitLoss,
                                        suffix = " ${trade.profitCurrencyCode ?: stringResource(R.string.report_currency_unknown)}",
                                    ),
                                    tone = TraderPresentation.pnlTone(trade.profitLoss),
                                )
                                Text(
                                    "R: ${metrics.realizedR?.let { TraderPresentation.formatSigned(it, suffix = "R") } ?: "—"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                        val (plainNotes, checklist) = TradeNotesCodec.decode(trade.notes)
                        Text("چک‌لیست: ${listOf(checklist.sessionTime, checklist.keyLevel, checklist.marketStructure, checklist.trigger, checklist.stopLoss, checklist.takeProfit).count { it }}/6")
                        if (plainNotes.isNotBlank()) Text(plainNotes, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            TextButton(onClick = { onEdit(trade) }) { Text("ویرایش") }
                            TextButton(onClick = { onDelete(trade) }) { Text("حذف") }
                        }
                    }
                }
            }
        }
    }
}
