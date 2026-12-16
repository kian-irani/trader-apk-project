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
    onUndoAutoApply: (String) -> Unit,
    onReview: (String) -> Unit,
    onDiscard: (String) -> Unit,
    onClearReviewedHistory: () -> Unit,
) {
    Card {
        Column(
            Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Text(stringResource(R.string.mt5_inbox_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.mt5_auto_apply_scope),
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
            Text(stringResource(R.string.mt5_pending_count, pendingNotifications.size))
            if (pendingNotifications.isEmpty()) {
                TraderEmptyState(
                    stringResource(R.string.mt5_inbox_empty_title),
                    stringResource(R.string.mt5_inbox_empty_description),
                    Modifier.testTag("mt5_inbox_empty"),
                )
            }
            pendingNotifications.forEach { event ->
                Card {
                    Column(
                        Modifier.fillMaxWidth().padding(TraderSpacing.md),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        val sideLabel = stringResource(if (event.side == Mt5TradeSide.BUY) R.string.trade_direction_buy else R.string.trade_direction_sell)
                        val eventKindLabel = stringResource(
                            when (event.eventKind) {
                                Mt5EventKind.ORDER -> R.string.mt5_event_order
                                Mt5EventKind.DEAL -> R.string.mt5_event_deal
                                Mt5EventKind.POSITION_MODIFIED -> R.string.mt5_event_position_modified
                            },
                        )
                        Text(
                            stringResource(R.string.mt5_event_header, event.symbol, sideLabel, eventKindLabel),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(stringResource(R.string.mt5_event_volume_price, formatTradePrice(event.volume), event.price?.let(::formatTradePrice) ?: "—"))
                        Text(stringResource(R.string.mt5_event_levels, event.stopLoss?.let(::formatTradePrice) ?: "—", event.takeProfit?.let(::formatTradePrice) ?: "—"))
                        event.profit?.let { Text(stringResource(R.string.mt5_event_profit, formatTradePrice(it), event.profitCurrency.orEmpty())) }
                        Text(stringResource(R.string.mt5_ticket_label, event.referenceTicket), style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            TextButton(onClick = { onEdit(event) }) { Text(stringResource(R.string.mt5_edit_event)) }
                            if (event.eventKind == Mt5EventKind.DEAL) {
                                TextButton(onClick = { onImportOpen(event) }) { Text(stringResource(R.string.mt5_register_open_trade)) }
                                TextButton(onClick = { onImportClose(event) }) { Text(stringResource(R.string.mt5_register_exit)) }
                            }
                            TextButton(onClick = { onReview(event.id) }) { Text(stringResource(R.string.mt5_mark_reviewed)) }
                            TextButton(onClick = { onDiscard(event.id) }) { Text(stringResource(R.string.trade_delete_action)) }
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
                    Text(stringResource(R.string.mt5_reviewed_history_title), style = MaterialTheme.typography.titleMedium)
                    TextButton(
                        onClick = onClearReviewedHistory,
                        modifier = Modifier.testTag("mt5_clear_reviewed_history"),
                    ) { Text(stringResource(R.string.mt5_clear_reviewed_history)) }
                }
                recentReviewedNotifications.forEach { event ->
                    Column(
                        Modifier.fillMaxWidth().testTag("mt5_reviewed_${event.id}"),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        val sideLabel = stringResource(if (event.side == Mt5TradeSide.BUY) R.string.trade_direction_buy else R.string.trade_direction_sell)
                        val eventKindLabel = stringResource(
                            when (event.eventKind) {
                                Mt5EventKind.ORDER -> R.string.mt5_event_order
                                Mt5EventKind.DEAL -> R.string.mt5_event_deal
                                Mt5EventKind.POSITION_MODIFIED -> R.string.mt5_event_position_modified
                            },
                        )
                        Text(
                            stringResource(R.string.mt5_reviewed_event_header, event.symbol, sideLabel, event.referenceTicket, eventKindLabel),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (event.autoAppliedAtEpochMillis != null) {
                            val matchKeyLabel = stringResource(
                                when (event.autoAppliedBy) {
                                    "POSITION_TICKET" -> R.string.mt5_match_position_ticket
                                    "ORDER_TICKET" -> R.string.mt5_match_order_ticket
                                    "DEAL_TICKET" -> R.string.mt5_match_deal_ticket
                                    "RELATED_ORDER_TICKET" -> R.string.mt5_match_related_order_ticket
                                    else -> R.string.mt5_match_unknown
                                },
                            )
                            Text(
                                stringResource(
                                    R.string.mt5_auto_apply_audit,
                                    event.autoAppliedTradeId.orEmpty(),
                                    matchKeyLabel,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            if (event.autoUndoneAtEpochMillis == null) {
                                TextButton(
                                    onClick = { onUndoAutoApply(event.id) },
                                    modifier = Modifier.testTag("mt5_undo_auto_${event.id}"),
                                ) {
                                    Text(stringResource(R.string.mt5_auto_apply_undo))
                                }
                            } else {
                                Text(
                                    stringResource(R.string.mt5_auto_apply_undone),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
