package ir.trader.journal.ui.trading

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
import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.model.TradeFilterCriteria
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.trading.TradeExportFormat
import ir.trader.journal.ui.theme.TraderSpacing
import java.time.LocalDate

@Composable
internal fun TradeFilterDialogHost(
    showSaveFilterDialog: Boolean,
    savedFilterName: String,
    onSavedFilterNameChange: (String) -> Unit,
    onDismissSaveFilter: () -> Unit,
    onConfirmSaveFilter: () -> Unit,
    showExportPreview: Boolean,
    filteredTradesCount: Int,
    exportBusy: Boolean,
    exportFormat: TradeExportFormat,
    onExportFormatChange: (TradeExportFormat) -> Unit,
    onDismissExport: () -> Unit,
    onConfirmExport: () -> Unit,
    datePickerTarget: TradeDateTarget?,
    pickerInitialDate: LocalDate,
    localeTag: String,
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
                    onValueChange = onSavedFilterNameChange,
                    modifier = Modifier.fillMaxWidth().testTag("trade_filter_name"),
                    label = { Text(stringResource(R.string.trade_filter_name_label)) },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = savedFilterName.isNotBlank(),
                    onClick = onConfirmSaveFilter,
                    modifier = Modifier.testTag("trade_filter_confirm_save"),
                ) { Text(stringResource(R.string.trade_filter_save)) }
            },
            dismissButton = {
                TextButton(onClick = onDismissSaveFilter) { Text(stringResource(R.string.cancel)) }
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
                    Text(stringResource(R.string.trade_filter_export_preview_count, filteredTradesCount))
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        FilterChip(
                            selected = exportFormat == TradeExportFormat.CSV,
                            onClick = { onExportFormatChange(TradeExportFormat.CSV) },
                            label = { Text(stringResource(R.string.trade_filter_export_csv)) },
                        )
                        FilterChip(
                            selected = exportFormat == TradeExportFormat.MARKDOWN,
                            onClick = { onExportFormatChange(TradeExportFormat.MARKDOWN) },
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
                    enabled = !exportBusy && filteredTradesCount > 0,
                    onClick = onConfirmExport,
                    modifier = Modifier.testTag("trade_filter_export_confirm"),
                ) { Text(stringResource(R.string.trade_filter_export_save_file)) }
            },
            dismissButton = {
                TextButton(onClick = onDismissExport) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    datePickerTarget?.let { target ->
        TradeFilterDatePickerDialog(
            selectedDate = pickerInitialDate,
            localeTag = localeTag,
            onDismiss = onDismissDatePicker,
            onDateSelected = { selected -> onDateSelected(target, selected) },
        )
    }
}
