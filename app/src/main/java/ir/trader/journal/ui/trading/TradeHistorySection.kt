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
internal fun TradeHistorySection(
    isLoading: Boolean,
    trades: List<TradeRecord>,
    filteredTrades: List<TradeRecord>,
    setups: List<TradeSetup>,
    onReview: (TradeRecord) -> Unit,
    loadError: String? = null,
    onRetry: (() -> Unit)? = null,
    onEdit: (TradeRecord) -> Unit,
    onDelete: (TradeRecord) -> Unit,
    onManualMark: (TradeRecord) -> Unit = {},
    localeTag: String = "fa-IR",
    timezoneId: String = "Asia/Tehran",
) {
    val openTrades = filteredTrades.filterNot { it.closedAtEpochMillis != null || it.exitPrice != null }
    val closedTrades = filteredTrades.filter { it.closedAtEpochMillis != null || it.exitPrice != null }

    TraderStateHost(
        state = when {
            isLoading -> TraderScreenState.Loading(stringResource(R.string.trade_history_loading), "trading_loading")
            loadError != null -> TraderScreenState.Error(loadError, onRetry, "trading_error")
            trades.isEmpty() -> TraderScreenState.Empty(
                stringResource(R.string.trade_history_empty_title),
                stringResource(R.string.trade_history_empty_description),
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
            if (openTrades.isNotEmpty()) {
                item(key = "open-trades-header") {
                    TradeHistoryGroupHeader(
                        title = stringResource(R.string.trade_open_section, openTrades.size),
                        testTag = "trade_open_section",
                    )
                }
                items(openTrades, key = { "open-${it.id}" }) { trade ->
                    TradeHistoryCard(trade, setups, onReview, onEdit, onDelete, onManualMark, localeTag, timezoneId)
                }
            }
            if (closedTrades.isNotEmpty()) {
                item(key = "closed-trades-header") {
                    TradeHistoryGroupHeader(
                        title = stringResource(R.string.trade_closed_section, closedTrades.size),
                        testTag = "trade_closed_section",
                    )
                }
                items(closedTrades, key = { "closed-${it.id}" }) { trade ->
                    TradeHistoryCard(trade, setups, onReview, onEdit, onDelete, onManualMark, localeTag, timezoneId)
                }
            }
        }
    }
}

@Composable
private fun TradeHistoryGroupHeader(
    title: String,
    testTag: String,
) {
    Card(modifier = Modifier.fillMaxWidth().testTag(testTag)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = TraderSpacing.lg, vertical = TraderSpacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun TradeHistoryCard(
    trade: TradeRecord,
    setups: List<TradeSetup>,
    onReview: (TradeRecord) -> Unit,
    onEdit: (TradeRecord) -> Unit,
    onDelete: (TradeRecord) -> Unit,
    onManualMark: (TradeRecord) -> Unit,
    localeTag: String,
    timezoneId: String,
) {
    val isClosed = trade.closedAtEpochMillis != null || trade.exitPrice != null
    val metrics = TradeRiskCalculator.calculate(trade)
    val direction = stringResource(
        if (trade.direction == TradeDirection.BUY) R.string.trade_direction_buy else R.string.trade_direction_sell,
    )
    Card(modifier = Modifier.testTag("trade_card_" + trade.id)) {
        Column(
            Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Text(
                    "${trade.symbol} • $direction",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    stringResource(if (isClosed) R.string.trade_status_closed else R.string.trade_status_open),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isClosed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("trade_status_${trade.id}"),
                )
            }
            trade.accountAlias?.let {
                Text(stringResource(R.string.trade_account_label, it), style = MaterialTheme.typography.bodySmall)
            }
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
                Text(stringResource(R.string.trade_mistake_tags_count, trade.mistakeTags.size), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                stringResource(
                    R.string.trade_price_row,
                    formatTradePrice(trade.entryPrice),
                    trade.stopLoss?.let(::formatTradePrice) ?: "—",
                    trade.takeProfit?.let(::formatTradePrice) ?: "—",
                ),
            )
            Text(
                stringResource(
                    R.string.trade_risk_row,
                    metrics.stopDistance?.let { formatTradePrice(it) } ?: stringResource(R.string.trade_unknown_value),
                    metrics.rewardToRisk?.let(::formatTradeRatio) ?: "—",
                ),
            )
            if (trade.exitPrice != null) {
                Text(stringResource(R.string.trade_exit_label, formatTradePrice(trade.exitPrice)))
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TraderPnlText(
                        text = TraderPresentation.formatSigned(
                            trade.profitLoss,
                            suffix = " ${trade.profitCurrencyCode ?: stringResource(R.string.report_currency_unknown)}",
                        ),
                        tone = TraderPresentation.pnlTone(trade.profitLoss),
                    )
                    Text(
                        stringResource(
                            R.string.trade_realized_r_label,
                            metrics.realizedR?.let { TraderPresentation.formatSigned(it, suffix = "R") } ?: "—",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            if (!isClosed && trade.manualMarkPrice != null) {
                metrics.floatingR?.let {
                    Text(
                        stringResource(R.string.trade_floating_r_label, formatTradeRatio(it)),
                        modifier = Modifier.testTag("trade_floating_r_${trade.id}"),
                    )
                }
                trade.manualMarkAtEpochMillis?.let {
                    Text(
                        stringResource(
                            R.string.trade_manual_mark_time,
                            formatTradeHistoryTimestamp(it, localeTag, timezoneId),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            val (plainNotes, checklist) = TradeNotesCodec.decode(trade.notes)
            Text(
                stringResource(
                    R.string.trade_checklist_count,
                    listOf(checklist.sessionTime, checklist.keyLevel, checklist.marketStructure, checklist.trigger, checklist.stopLoss, checklist.takeProfit).count { it },
                ),
            )
            if (plainNotes.isNotBlank()) Text(plainNotes, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                TextButton(
                    onClick = { onReview(trade) },
                    modifier = Modifier.testTag("trade_review_${trade.id}"),
                ) { Text(stringResource(R.string.v2_review_title)) }
                TextButton(onClick = { onEdit(trade) }, modifier = Modifier.testTag("trade_edit_${trade.id}")) {
                    Text(stringResource(R.string.trade_edit_action))
                }
                if (!isClosed) {
                    TextButton(
                        onClick = { onManualMark(trade) },
                        modifier = Modifier.testTag("trade_manual_mark_action_${trade.id}"),
                    ) { Text(stringResource(R.string.trade_manual_mark_action)) }
                }
                TextButton(onClick = { onDelete(trade) }, modifier = Modifier.testTag("trade_delete_${trade.id}")) {
                    Text(stringResource(R.string.trade_delete_action))
                }
            }
        }
    }
}

private fun formatTradeHistoryTimestamp(epochMillis: Long, localeTag: String, timezoneId: String): String =
    runCatching {
        java.time.format.DateTimeFormatter.ofLocalizedDateTime(java.time.format.FormatStyle.SHORT)
            .withLocale(java.util.Locale.forLanguageTag(localeTag))
            .withZone(java.time.ZoneId.of(timezoneId))
            .format(java.time.Instant.ofEpochMilli(epochMillis))
    }.getOrElse { epochMillis.toString() }
