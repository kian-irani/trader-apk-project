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


internal enum class TradeDateTarget { FROM, TO }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TradeFilterDatePickerDialog(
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
