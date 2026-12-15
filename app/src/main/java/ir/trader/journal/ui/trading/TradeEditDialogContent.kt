package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import ir.trader.journal.R
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.TradeEditField
import ir.trader.journal.domain.trading.TradeEditRecord
import ir.trader.journal.ui.theme.TraderSpacing
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/**
 * Immutable presentation state for a closed-trade edit form and its revision history.
 * The dialog host owns this state; this content only renders it and reports user actions.
 */
internal data class TradeClosedEditDialogContentState(
    val trade: TradeRecord,
    val history: List<TradeEditRecord>,
    val localeTag: String,
    val timezoneId: String,
    val entry: String,
    val stop: String,
    val initialStop: String,
    val target: String,
    val exit: String,
    val volume: String,
    val profitLoss: String,
    val currency: String,
    val notes: String,
    val reason: String,
    val isSaving: Boolean,
    val saved: Boolean,
    val validationError: String?,
    val feedback: String?,
    val feedbackIsError: Boolean,
    val showProfitLossWarning: Boolean,
)

internal data class TradeClosedEditDialogCallbacks(
    val onEntryChange: (String) -> Unit,
    val onStopChange: (String) -> Unit,
    val onInitialStopChange: (String) -> Unit,
    val onTargetChange: (String) -> Unit,
    val onExitChange: (String) -> Unit,
    val onVolumeChange: (String) -> Unit,
    val onProfitLossChange: (String) -> Unit,
    val onCurrencyChange: (String) -> Unit,
    val onNotesChange: (String) -> Unit,
    val onReasonChange: (String) -> Unit,
    val onSave: () -> Unit,
    val onDismiss: () -> Unit,
)

/**
 * Stateless closed-trade editor content, including the append-only revision history.
 * It deliberately does not own mutable state or perform persistence.
 */
@Composable
internal fun TradeClosedEditDialogContent(
    state: TradeClosedEditDialogContentState,
    callbacks: TradeClosedEditDialogCallbacks,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth()
            .heightIn(max = 620.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
    ) {
        Text(
            stringResource(R.string.trade_closed_edit_title, state.trade.symbol),
            style = MaterialTheme.typography.titleLarge,
        )
        TradeEditPriceField(
            value = state.entry,
            label = stringResource(R.string.trade_closed_edit_entry),
            tag = "trade_closed_edit_entry",
            onValueChange = callbacks.onEntryChange,
        )
        TradeEditPriceField(
            value = state.stop,
            label = stringResource(R.string.trade_closed_edit_stop),
            tag = "trade_closed_edit_stop",
            onValueChange = callbacks.onStopChange,
        )
        TradeEditPriceField(
            value = state.initialStop,
            label = stringResource(R.string.trade_closed_edit_initial_stop),
            tag = "trade_closed_edit_initial_stop",
            onValueChange = callbacks.onInitialStopChange,
        )
        TradeEditPriceField(
            value = state.target,
            label = stringResource(R.string.trade_closed_edit_target),
            tag = "trade_closed_edit_target",
            onValueChange = callbacks.onTargetChange,
        )
        TradeEditPriceField(
            value = state.exit,
            label = stringResource(R.string.trade_closed_edit_exit),
            tag = "trade_closed_edit_exit",
            onValueChange = callbacks.onExitChange,
        )
        TradeEditPriceField(
            value = state.volume,
            label = stringResource(R.string.trade_closed_edit_volume),
            tag = "trade_closed_edit_volume",
            onValueChange = callbacks.onVolumeChange,
        )
        TradeEditPriceField(
            value = state.profitLoss,
            label = stringResource(R.string.trade_closed_edit_pnl),
            tag = "trade_closed_edit_pnl",
            onValueChange = callbacks.onProfitLossChange,
        )
        OutlinedTextField(
            value = state.currency,
            onValueChange = callbacks.onCurrencyChange,
            label = { Text(stringResource(R.string.trade_closed_edit_currency)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
            textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
            modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_currency"),
        )
        OutlinedTextField(
            value = state.notes,
            onValueChange = callbacks.onNotesChange,
            label = { Text(stringResource(R.string.trade_closed_edit_notes)) },
            minLines = 2,
            modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_notes"),
        )
        OutlinedTextField(
            value = state.reason,
            onValueChange = callbacks.onReasonChange,
            label = { Text(stringResource(R.string.trade_closed_edit_reason)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("trade_closed_edit_reason"),
        )

        if (state.showProfitLossWarning) {
            Text(
                stringResource(R.string.trade_closed_edit_pnl_warning),
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.testTag("trade_closed_edit_pnl_warning"),
            )
        }
        state.validationError?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("trade_closed_edit_validation"),
            )
        }
        state.feedback?.let {
            Text(
                it,
                color = if (state.feedbackIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("trade_closed_edit_feedback"),
            )
        }

        TradeEditRevisionHistory(
            history = state.history,
            localeTag = state.localeTag,
            timezoneId = state.timezoneId,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            TextButton(
                onClick = callbacks.onSave,
                enabled = !state.isSaving,
                modifier = Modifier.testTag("trade_closed_edit_save"),
            ) {
                Text(
                    stringResource(
                        if (state.saved) R.string.trade_edit_done
                        else if (state.isSaving) R.string.trade_edit_saving
                        else R.string.trade_closed_edit_save,
                    ),
                )
            }
            if (!state.saved) {
                TextButton(
                    onClick = callbacks.onDismiss,
                    enabled = !state.isSaving,
                    modifier = Modifier.testTag("trade_closed_edit_cancel"),
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    }
}

/** History-only content can also be rendered by an independent dialog/test host. */
@Composable
internal fun TradeEditRevisionHistory(
    history: List<TradeEditRecord>,
    localeTag: String,
    timezoneId: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().testTag("trade_edit_history_content"),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
    ) {
        Text(stringResource(R.string.trade_closed_edit_history_title), style = MaterialTheme.typography.titleSmall)
        if (history.isEmpty()) {
            Text(
                stringResource(R.string.trade_closed_edit_history_empty),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.testTag("trade_edit_history_empty"),
            )
        } else {
            history.sortedByDescending { it.revision }.forEach { record ->
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .padding(vertical = TraderSpacing.xs)
                        .testTag("trade_edit_history_${record.revision}"),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                ) {
                    Text(
                        stringResource(R.string.trade_closed_edit_history_revision, record.revision),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        stringResource(
                            R.string.trade_closed_edit_history_time,
                            formatTradeEditTimestamp(record.editedAtEpochMillis, localeTag, timezoneId),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    record.reason?.let {
                        Text(
                            stringResource(R.string.trade_closed_edit_history_reason, it),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    record.changes.forEach { change ->
                        Text(
                            stringResource(
                                R.string.trade_closed_edit_history_change,
                                stringResource(tradeEditFieldLabelResource(change.field)),
                                change.before ?: "—",
                                change.after ?: "—",
                            ),
                            style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                        )
                        if (change.derived) {
                            Text(
                                stringResource(R.string.trade_closed_edit_derived),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Immutable state for a manually observed price. The host computes risk eligibility and labels;
 * the content never fetches a quote, changes a trade, or saves data itself.
 */
internal data class TradeManualMarkDialogContentState(
    val trade: TradeRecord,
    val price: String,
    val localeTag: String,
    val timezoneId: String,
    val riskAvailable: Boolean,
    val currentFloatingRLabel: String?,
    val isSaving: Boolean,
    val saved: Boolean,
    val canSave: Boolean,
    val validationError: String?,
    val feedback: String?,
    val feedbackIsError: Boolean,
)

internal data class TradeManualMarkDialogCallbacks(
    val onPriceChange: (String) -> Unit,
    val onSave: () -> Unit,
    val onClear: () -> Unit,
    val onDismiss: () -> Unit,
)

/** Stateless manual-price content; clear is a separate callback and never mutates the trade here. */
@Composable
internal fun TradeManualMarkDialogContent(
    state: TradeManualMarkDialogContentState,
    callbacks: TradeManualMarkDialogCallbacks,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth()
            .heightIn(max = 480.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
    ) {
        Text(
            stringResource(R.string.trade_manual_mark_title, state.trade.symbol),
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            stringResource(R.string.trade_manual_mark_explainer),
            style = MaterialTheme.typography.bodySmall,
        )
        OutlinedTextField(
            value = state.price,
            onValueChange = callbacks.onPriceChange,
            label = { Text(stringResource(R.string.trade_manual_mark_input)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
            modifier = Modifier.fillMaxWidth().testTag("trade_manual_mark_price"),
        )
        if (!state.riskAvailable) {
            Text(
                stringResource(R.string.trade_manual_mark_no_risk),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("trade_manual_mark_no_risk"),
            )
        }
        state.currentFloatingRLabel?.let {
            Text(it, modifier = Modifier.testTag("trade_manual_mark_current_r"))
        }
        state.trade.manualMarkAtEpochMillis?.let { recordedAt ->
            Text(
                stringResource(
                    R.string.trade_manual_mark_time,
                    formatTradeEditTimestamp(recordedAt, state.localeTag, state.timezoneId),
                ),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        state.validationError?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("trade_manual_mark_validation"),
            )
        }
        state.feedback?.let {
            Text(
                it,
                color = if (state.feedbackIsError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("trade_manual_mark_feedback"),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
            TextButton(
                onClick = callbacks.onSave,
                enabled = !state.isSaving && (state.saved || (state.riskAvailable && state.canSave)),
                modifier = Modifier.testTag("trade_manual_mark_save"),
            ) {
                Text(
                    stringResource(
                        if (state.saved) R.string.trade_edit_done
                        else if (state.isSaving) R.string.trade_edit_saving
                        else R.string.trade_manual_mark_save,
                    ),
                )
            }
            TradeManualMarkClearAction(
                visible = state.trade.manualMarkPrice != null && !state.saved,
                enabled = !state.isSaving,
                onClear = callbacks.onClear,
            )
            if (!state.saved) {
                TextButton(
                    onClick = callbacks.onDismiss,
                    enabled = !state.isSaving,
                    modifier = Modifier.testTag("trade_manual_mark_cancel"),
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    }
}

/** A separately testable clear action with state and callback injected by the parent content. */
@Composable
internal fun TradeManualMarkClearAction(
    visible: Boolean,
    enabled: Boolean,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (visible) {
        TextButton(
            onClick = onClear,
            enabled = enabled,
            modifier = modifier.testTag("trade_manual_mark_clear"),
        ) {
            Text(stringResource(R.string.trade_manual_mark_clear))
        }
    }
}

@Composable
private fun TradeEditPriceField(
    value: String,
    label: String,
    tag: String,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
        modifier = Modifier.fillMaxWidth().testTag(tag),
    )
}

internal fun tradeEditFieldLabelResource(field: TradeEditField): Int = when (field) {
    TradeEditField.ENTRY_PRICE -> R.string.trade_edit_field_entry
    TradeEditField.STOP_LOSS -> R.string.trade_edit_field_stop
    TradeEditField.INITIAL_STOP_LOSS -> R.string.trade_edit_field_initial_stop
    TradeEditField.TAKE_PROFIT -> R.string.trade_edit_field_target
    TradeEditField.EXIT_PRICE -> R.string.trade_edit_field_exit
    TradeEditField.VOLUME -> R.string.trade_edit_field_volume
    TradeEditField.OPENED_AT -> R.string.trade_edit_field_opened_at
    TradeEditField.CLOSED_AT -> R.string.trade_edit_field_closed_at
    TradeEditField.PROFIT_LOSS -> R.string.trade_edit_field_pnl
    TradeEditField.PROFIT_CURRENCY -> R.string.trade_edit_field_currency
    TradeEditField.NOTES -> R.string.trade_edit_field_notes
}

internal fun formatTradeEditTimestamp(epochMillis: Long, localeTag: String, timezoneId: String): String =
    runCatching {
        DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT)
            .withLocale(Locale.forLanguageTag(localeTag))
            .withZone(ZoneId.of(timezoneId))
            .format(Instant.ofEpochMilli(epochMillis))
    }.getOrElse { epochMillis.toString() }
