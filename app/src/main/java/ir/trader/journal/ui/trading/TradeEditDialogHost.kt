package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import ir.trader.journal.R
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.FieldPatch
import ir.trader.journal.domain.trading.ManualMarkError
import ir.trader.journal.domain.trading.ManualMarkResult
import ir.trader.journal.domain.trading.TradeChecklist
import ir.trader.journal.domain.trading.TradeEdit
import ir.trader.journal.domain.trading.TradeEditError
import ir.trader.journal.domain.trading.TradeEditRecord
import ir.trader.journal.domain.trading.TradeEditResult
import ir.trader.journal.domain.trading.TradeEditWarning
import ir.trader.journal.domain.trading.TradeNotesCodec
import ir.trader.journal.domain.trading.TradeRiskCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.Currency
import java.util.Locale

@Composable
internal fun TradeEditDialogHost(
    target: TradeEditDialogHostTarget?,
    observeEditHistory: (String) -> Flow<List<TradeEditRecord>>,
    localeTag: String,
    timezoneId: String,
    onDismiss: () -> Unit,
    onEditClosedTrade: suspend (String, TradeEdit) -> TradeEditResult,
    onSetManualMark: suspend (String, Double?) -> ManualMarkResult,
) {
    when (target) {
        is TradeEditDialogHostTarget.ClosedTradeEditor -> TradeClosedEditDialogHost(
            trade = target.trade,
            observeEditHistory = observeEditHistory,
            localeTag = localeTag,
            timezoneId = timezoneId,
            onDismiss = onDismiss,
            onSave = onEditClosedTrade,
        )
        is TradeEditDialogHostTarget.ManualMarkEditor -> TradeManualMarkDialogHost(
            trade = target.trade,
            localeTag = localeTag,
            timezoneId = timezoneId,
            onDismiss = onDismiss,
            onSave = onSetManualMark,
        )
        null -> Unit
    }
}

@Composable
private fun TradeClosedEditDialogHost(
    trade: TradeRecord,
    observeEditHistory: (String) -> Flow<List<TradeEditRecord>>,
    localeTag: String,
    timezoneId: String,
    onDismiss: () -> Unit,
    onSave: suspend (String, TradeEdit) -> TradeEditResult,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val historyFlow = remember(trade.id) { observeEditHistory(trade.id) }
    val history by historyFlow.collectAsState(initial = emptyList())

    var entry by remember(trade.id) { mutableStateOf(trade.entryPrice.toString()) }
    var stop by remember(trade.id) { mutableStateOf(trade.stopLoss?.toString().orEmpty()) }
    var initialStop by remember(trade.id) { mutableStateOf(trade.initialStopLoss?.toString().orEmpty()) }
    var target by remember(trade.id) { mutableStateOf(trade.takeProfit?.toString().orEmpty()) }
    var exit by remember(trade.id) { mutableStateOf(trade.exitPrice?.toString().orEmpty()) }
    var volume by remember(trade.id) { mutableStateOf(trade.volume?.toString().orEmpty()) }
    var profitLoss by remember(trade.id) { mutableStateOf(trade.profitLoss?.toString().orEmpty()) }
    var currency by remember(trade.id) { mutableStateOf(trade.profitCurrencyCode.orEmpty()) }
    val decodedNotes = remember(trade.id) { TradeNotesCodec.decode(trade.notes) }
    var notes by remember(trade.id) { mutableStateOf(decodedNotes.first) }
    var reason by remember(trade.id) { mutableStateOf("") }
    var isSaving by remember(trade.id) { mutableStateOf(false) }
    var saved by remember(trade.id) { mutableStateOf(false) }
    var validationError by remember(trade.id) { mutableStateOf<String?>(null) }
    var feedback by remember(trade.id) { mutableStateOf<String?>(null) }
    var feedbackIsError by remember(trade.id) { mutableStateOf(false) }

    val entryValue = parseTradeNumber(entry)
    val stopValue = parseOptionalTradeNumber(stop)
    val initialStopValue = parseOptionalTradeNumber(initialStop)
    val targetValue = parseOptionalTradeNumber(target)
    val exitValue = parseOptionalTradeNumber(exit)
    val volumeValue = parseOptionalTradeNumber(volume)
    val profitLossValue = parseOptionalTradeNumber(profitLoss)
    val normalizedCurrency = currency.trim().uppercase(Locale.ROOT).takeIf(String::isNotBlank)
    val currencyValid = normalizedCurrency == null ||
        runCatching { Currency.getInstance(normalizedCurrency) }.isSuccess
    val pnlDependencyChanged =
        (entryValue != null && entryValue != trade.entryPrice) ||
            exitValue != trade.exitPrice || volumeValue != trade.volume
    val showPnlWarning = pnlDependencyChanged && profitLossValue == trade.profitLoss

    fun save() {
        if (saved) {
            onDismiss()
            return
        }
        val parsedEntry = entryValue
        if (parsedEntry == null || !parsedEntry.isFinite() || parsedEntry <= 0.0 ||
            !validOptionalPrice(stop, stopValue) ||
            !validOptionalPrice(initialStop, initialStopValue) ||
            !validOptionalPrice(target, targetValue) ||
            !validOptionalPrice(exit, exitValue) ||
            (trade.exitPrice != null && exitValue == null) ||
            !validOptionalPrice(volume, volumeValue) ||
            !validOptionalFinite(profitLoss, profitLossValue) ||
            !currencyValid || reason.trim().length > TradeEditRecord.MAX_REASON
        ) {
            validationError = context.getString(R.string.trade_closed_edit_invalid)
            return
        }

        val notesPatch: FieldPatch<String?> = if (notes == decodedNotes.first) {
            FieldPatch.Keep
        } else {
            val nextNotes = if (notes.isBlank() && decodedNotes.second == TradeChecklist()) {
                null
            } else {
                TradeNotesCodec.encode(notes, decodedNotes.second)
            }
            FieldPatch.Set(nextNotes)
        }
        val edit = TradeEdit(
            entryPrice = if (parsedEntry == trade.entryPrice) FieldPatch.Keep else FieldPatch.Set(parsedEntry),
            stopLoss = nullablePatch(stopValue, trade.stopLoss),
            initialStopLoss = nullablePatch(initialStopValue, trade.initialStopLoss),
            takeProfit = nullablePatch(targetValue, trade.takeProfit),
            exitPrice = nullablePatch(exitValue, trade.exitPrice),
            volume = nullablePatch(volumeValue, trade.volume),
            profitLoss = nullablePatch(profitLossValue, trade.profitLoss),
            profitCurrencyCode = if (normalizedCurrency == trade.profitCurrencyCode) FieldPatch.Keep
                else FieldPatch.Set(normalizedCurrency),
            notes = notesPatch,
            reason = reason.trim().takeIf(String::isNotEmpty),
        )

        isSaving = true
        validationError = null
        feedback = null
        scope.launch {
            val result = runCatching { onSave(trade.id, edit) }
            isSaving = false
            result.onFailure {
                feedback = context.getString(R.string.trade_closed_edit_failed)
                feedbackIsError = true
            }.onSuccess { outcome ->
                when (outcome) {
                    is TradeEditResult.Applied -> {
                        saved = true
                        val warning = TradeEditWarning.PROFIT_LOSS_NOT_RECALCULATED in outcome.warnings
                        feedback = context.getString(
                            if (warning) R.string.trade_closed_edit_saved_pnl_warning
                            else R.string.trade_closed_edit_saved,
                        )
                        feedbackIsError = false
                    }
                    TradeEditResult.NoChange -> {
                        feedback = context.getString(R.string.trade_closed_edit_no_change)
                        feedbackIsError = false
                    }
                    is TradeEditResult.Rejected -> {
                        val message = when {
                            TradeEditError.NotFound in outcome.errors -> R.string.trade_closed_edit_not_found
                            TradeEditError.ReasonTooLong in outcome.errors -> R.string.trade_closed_edit_reason_too_long
                            else -> R.string.trade_closed_edit_failed
                        }
                        feedback = context.getString(message)
                        feedbackIsError = true
                    }
                }
            }
        }
    }

    Dialog(onDismissRequest = { if (!isSaving) onDismiss() }) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
        ) {
            Column(Modifier.padding(24.dp)) {
                TradeClosedEditDialogContent(
                    state = TradeClosedEditDialogContentState(
                        trade = trade, history = history, localeTag = localeTag, timezoneId = timezoneId,
                        entry = entry, stop = stop, initialStop = initialStop, target = target, exit = exit,
                        volume = volume, profitLoss = profitLoss, currency = currency, notes = notes, reason = reason,
                        isSaving = isSaving, saved = saved, validationError = validationError, feedback = feedback,
                        feedbackIsError = feedbackIsError, showProfitLossWarning = showPnlWarning,
                    ),
                    callbacks = TradeClosedEditDialogCallbacks(
                        onEntryChange = { entry = it; validationError = null },
                        onStopChange = { stop = it; validationError = null },
                        onInitialStopChange = { initialStop = it; validationError = null },
                        onTargetChange = { target = it; validationError = null },
                        onExitChange = { exit = it; validationError = null },
                        onVolumeChange = { volume = it; validationError = null },
                        onProfitLossChange = { profitLoss = it; validationError = null },
                        onCurrencyChange = { currency = it.filter(Char::isLetter).take(3).uppercase(Locale.ROOT); validationError = null },
                        onNotesChange = { notes = it; validationError = null },
                        onReasonChange = { reason = it.take(TradeEditRecord.MAX_REASON + 1); validationError = null },
                        onSave = ::save,
                        onDismiss = onDismiss,
                    ),
                )
            }
        }
    }
}

@Composable
private fun TradeManualMarkDialogHost(
    trade: TradeRecord,
    localeTag: String,
    timezoneId: String,
    onDismiss: () -> Unit,
    onSave: suspend (String, Double?) -> ManualMarkResult,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var price by remember(trade.id) { mutableStateOf(trade.manualMarkPrice?.toString().orEmpty()) }
    var isSaving by remember(trade.id) { mutableStateOf(false) }
    var saved by remember(trade.id) { mutableStateOf(false) }
    var validationError by remember(trade.id) { mutableStateOf<String?>(null) }
    var feedback by remember(trade.id) { mutableStateOf<String?>(null) }
    var feedbackIsError by remember(trade.id) { mutableStateOf(false) }

    val parsed = parseTradeNumber(price)
    val riskAvailable = TradeRiskCalculator.calculate(trade).stopDistance != null
    val previewFloatingR = parsed?.takeIf { it.isFinite() && it > 0.0 }?.let {
        TradeRiskCalculator.calculate(
            trade.copy(manualMarkPrice = it, manualMarkAtEpochMillis = trade.manualMarkAtEpochMillis ?: 1L),
        ).floatingR
    }
    val currentRLabel = previewFloatingR?.let {
        context.getString(R.string.trade_manual_mark_current_r, formatTradeRatio(it))
    }

    fun save(nextPrice: Double?) {
        if (saved) {
            onDismiss()
            return
        }
        if (nextPrice != null && (!riskAvailable || !nextPrice.isFinite() || nextPrice <= 0.0)) {
            validationError = context.getString(
                if (!riskAvailable) R.string.trade_manual_mark_no_risk else R.string.trade_manual_mark_invalid,
            )
            return
        }
        isSaving = true
        validationError = null
        feedback = null
        scope.launch {
            val result = runCatching { onSave(trade.id, nextPrice) }
            isSaving = false
            result.onFailure {
                feedback = context.getString(R.string.trade_manual_mark_failed)
                feedbackIsError = true
            }.onSuccess { outcome ->
                when (outcome) {
                    is ManualMarkResult.Applied -> {
                        saved = true
                        feedback = context.getString(
                            if (nextPrice == null) R.string.trade_manual_mark_cleared else R.string.trade_manual_mark_saved,
                        )
                        feedbackIsError = false
                    }
                    is ManualMarkResult.Rejected -> {
                        val message = when (outcome.error) {
                            ManualMarkError.TRADE_NOT_FOUND -> R.string.trade_manual_mark_not_found
                            ManualMarkError.TRADE_CLOSED -> R.string.trade_manual_mark_closed
                            ManualMarkError.INVALID_PRICE -> R.string.trade_manual_mark_invalid
                            ManualMarkError.NO_VALID_RISK -> R.string.trade_manual_mark_no_risk
                        }
                        feedback = context.getString(message)
                        feedbackIsError = true
                    }
                }
            }
        }
    }

    Dialog(onDismissRequest = { if (!isSaving) onDismiss() }) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
        ) {
            Column(Modifier.padding(24.dp)) {
                TradeManualMarkDialogContent(
                    state = TradeManualMarkDialogContentState(
                        trade = trade, price = price, localeTag = localeTag, timezoneId = timezoneId,
                        riskAvailable = riskAvailable, currentFloatingRLabel = currentRLabel,
                        isSaving = isSaving, saved = saved, canSave = parsed != null && parsed.isFinite() && parsed > 0.0,
                        validationError = validationError, feedback = feedback, feedbackIsError = feedbackIsError,
                    ),
                    callbacks = TradeManualMarkDialogCallbacks(
                        onPriceChange = { price = it; validationError = null },
                        onSave = { if (saved) onDismiss() else save(parsed) },
                        onClear = { save(null) },
                        onDismiss = onDismiss,
                    ),
                )
            }
        }
    }
}

private fun parseTradeNumber(raw: String): Double? =
    PersianDigits.toAscii(raw.trim())
        .replace('\u066B', '.').toDoubleOrNull()
private fun parseOptionalTradeNumber(raw: String): Double? =
    raw.takeIf(String::isNotBlank)?.let(::parseTradeNumber)
private fun validOptionalPrice(raw: String, value: Double?): Boolean =
    raw.isBlank() || value != null && value.isFinite() && value > 0.0
private fun validOptionalFinite(raw: String, value: Double?): Boolean =
    raw.isBlank() || value != null && value.isFinite()
private fun nullablePatch(value: Double?, current: Double?): FieldPatch<Double?> =
    if (value == current) FieldPatch.Keep else FieldPatch.Set(value)
