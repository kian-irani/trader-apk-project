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
internal fun Mt5InboxEditDialog(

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
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.mt5_edit_dialog_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()).testTag("trade_form_scroll"), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(symbol, { symbol = it.uppercase().take(16); error = null }, label = { Text(stringResource(R.string.mt5_symbol_label)) }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    FilterChip(selected = side == Mt5TradeSide.BUY, onClick = { side = Mt5TradeSide.BUY }, label = { Text(stringResource(R.string.mt5_side_buy)) })
                    FilterChip(selected = side == Mt5TradeSide.SELL, onClick = { side = Mt5TradeSide.SELL }, label = { Text(stringResource(R.string.mt5_side_sell)) })
                }
                OutlinedTextField(volume, { volume = it; error = null }, label = { Text(stringResource(R.string.mt5_volume_label)) }, singleLine = true)
                OutlinedTextField(price, { price = it; error = null }, label = { Text(stringResource(R.string.mt5_price_label)) }, singleLine = true)
                OutlinedTextField(stopLoss, { stopLoss = it; error = null }, label = { Text(stringResource(R.string.mt5_stop_loss_label)) }, singleLine = true)
                OutlinedTextField(takeProfit, { takeProfit = it; error = null }, label = { Text(stringResource(R.string.mt5_take_profit_label)) }, singleLine = true)
                OutlinedTextField(profit, { profit = it; error = null }, label = { Text(stringResource(R.string.mt5_profit_loss_optional_label)) }, singleLine = true)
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
                    require(symbol.matches(Regex("[A-Z0-9._-]{1,16}"))) { context.getString(R.string.mt5_invalid_symbol) }
                    require(parsedVolume != null && parsedVolume.isFinite() && parsedVolume > 0.0) { context.getString(R.string.mt5_invalid_volume) }
                    require(price.isBlank() || (parsedPrice != null && parsedPrice.isFinite() && parsedPrice > 0.0)) { context.getString(R.string.mt5_invalid_price) }
                    require(initial.eventKind != Mt5EventKind.DEAL || parsedPrice != null) { context.getString(R.string.mt5_deal_price_required) }
                    require(stopLoss.isBlank() || (parsedSl != null && parsedSl.isFinite() && parsedSl > 0.0)) { context.getString(R.string.mt5_invalid_stop_loss) }
                    require(takeProfit.isBlank() || (parsedTp != null && parsedTp.isFinite() && parsedTp > 0.0)) { context.getString(R.string.mt5_invalid_take_profit) }
                    require(profit.isBlank() || (parsedProfit != null && parsedProfit.isFinite())) { context.getString(R.string.mt5_invalid_profit_loss) }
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
                    error = failure.message ?: context.getString(R.string.mt5_invalid_notification)
                }
            }) { Text(stringResource(R.string.mt5_save_corrections)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.mt5_cancel)) } },
    )
}
