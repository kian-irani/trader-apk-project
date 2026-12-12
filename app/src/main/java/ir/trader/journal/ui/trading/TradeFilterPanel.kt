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
import ir.trader.journal.domain.presentation.PnlTone
import ir.trader.journal.domain.presentation.TraderPresentation
import ir.trader.journal.domain.trading.TradeSetupSummary
import ir.trader.journal.ui.components.v2.TraderPnlText
import ir.trader.journal.ui.components.v2.TraderStatTile
import ir.trader.journal.ui.trading.formatTradePrice
import ir.trader.journal.ui.trading.formatTradeRatio
import ir.trader.journal.ui.trading.formatTradePercent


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
