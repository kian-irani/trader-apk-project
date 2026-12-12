package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5TradeSide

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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("اصلاح اعلان MT5") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()).testTag("trade_form_scroll"), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                OutlinedTextField(symbol, { symbol = it.uppercase().take(16); error = null }, label = { Text("نماد") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    FilterChip(selected = side == Mt5TradeSide.BUY, onClick = { side = Mt5TradeSide.BUY }, label = { Text("خرید") })
                    FilterChip(selected = side == Mt5TradeSide.SELL, onClick = { side = Mt5TradeSide.SELL }, label = { Text("فروش") })
                }
                OutlinedTextField(volume, { volume = it; error = null }, label = { Text("حجم") }, singleLine = true)
                OutlinedTextField(price, { price = it; error = null }, label = { Text("قیمت") }, singleLine = true)
                OutlinedTextField(stopLoss, { stopLoss = it; error = null }, label = { Text("حد ضرر") }, singleLine = true)
                OutlinedTextField(takeProfit, { takeProfit = it; error = null }, label = { Text("حد سود") }, singleLine = true)
                OutlinedTextField(profit, { profit = it; error = null }, label = { Text("سود/زیان (اختیاری)") }, singleLine = true)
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
                    require(symbol.matches(Regex("[A-Z0-9._-]{1,16}"))) { "نماد معتبر نیست." }
                    require(parsedVolume != null && parsedVolume.isFinite() && parsedVolume > 0.0) { "حجم معتبر نیست." }
                    require(price.isBlank() || (parsedPrice != null && parsedPrice.isFinite() && parsedPrice > 0.0)) { "قیمت معتبر نیست." }
                    require(initial.eventKind != Mt5EventKind.DEAL || parsedPrice != null) { "برای Deal قیمت معتبر لازم است." }
                    require(stopLoss.isBlank() || (parsedSl != null && parsedSl.isFinite() && parsedSl > 0.0)) { "حد ضرر معتبر نیست." }
                    require(takeProfit.isBlank() || (parsedTp != null && parsedTp.isFinite() && parsedTp > 0.0)) { "حد سود معتبر نیست." }
                    require(profit.isBlank() || (parsedProfit != null && parsedProfit.isFinite())) { "سود/زیان معتبر نیست." }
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
                    error = failure.message ?: "اطلاعات اعلان معتبر نیست."
                }
            }) { Text("ذخیره اصلاحات") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف") } },
    )
}
