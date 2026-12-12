package ir.trader.journal.ui.trading

import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.model.TradeFilterCriteria
import ir.trader.journal.domain.trading.TradeExportFormat
import ir.trader.journal.domain.trading.TradeExportFormatter
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup

@Composable
internal fun TradeFilterDialogs(
    showSaveFilterDialog: Boolean,
    savedFilterName: String,
    filterCriteria: TradeFilterCriteria,
    onSavedFilterNameChange: (String) -> Unit,
    onSaveFilter: (SavedTradeFilter) -> Unit,
    onDismissSaveFilter: () -> Unit,
    showExportPreview: Boolean,
    filteredTrades: List<TradeRecord>,
    setups: List<TradeSetup>,
    timezoneId: String,
    localeTag: String,
    exportBusy: Boolean,
    exportFormat: TradeExportFormat,
    onExportFormatChange: (TradeExportFormat) -> Unit,
    onSaveExport: (TradeExportFormat) -> Unit,
    onDismissExport: () -> Unit,
    datePickerTarget: TradeDateTarget?,
    pickerInitialDate: LocalDate,
    onDismissDatePicker: () -> Unit,
    onDateSelected: (TradeDateTarget, LocalDate) -> Unit,
) {
        if (showSaveFilterDialog) {
            AlertDialog(
                onDismissRequest = onDismissSaveFilter,
                title = { Text(stringResource(R.string.trade_filter_save_title)) },
                text = {
                    OutlinedTextField(
                        value = savedFilterName,
                        onValueChange = { onSavedFilterNameChange(it.take(40)) },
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
                    TextButton(onClick = onDismissSaveFilter) {
                        Text(stringResource(R.string.cancel))
                    }
                },
            )
        }
    
        if (showExportPreview) {
            AlertDialog(
                onDismissRequest = onDismissExport,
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
}
