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
    localeTag: String = "fa-IR",
    timezoneId: String = "Asia/Tehran",
    onViewEditHistory: (TradeRecord) -> Unit = {},
) {
    TraderStateHost(
        state = when {
            isLoading -> TraderScreenState.Loading("در حال بارگذاری معاملات…", "trading_loading")
            loadError != null -> TraderScreenState.Error(loadError, onRetry, "trading_error")
            trades.isEmpty() -> TraderScreenState.Empty(
                "هنوز معامله‌ای ثبت نشده است.",
                "پس از بررسی و ثبت دستی یک معامله، تاریخچه و گزارش آن در همین صفحه نمایش داده می‌شود.",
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
            items(filteredTrades, key = { it.id }) { trade ->
                val metrics = TradeRiskCalculator.calculate(trade)
                Card(modifier = Modifier.testTag("trade_card_" + trade.id)) {
                    Column(
                        Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                    ) {
                        Text(
                            "${trade.symbol} • ${if (trade.direction == TradeDirection.BUY) "خرید" else "فروش"}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        trade.accountAlias?.let { Text("حساب: $it", style = MaterialTheme.typography.bodySmall) }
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
                            Text(
                                stringResource(R.string.trade_mistake_tags_count, trade.mistakeTags.size),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Text("ورود: ${formatTradePrice(trade.entryPrice)}  |  حد ضرر: ${trade.stopLoss?.let(::formatTradePrice) ?: "—"}  |  هدف: ${trade.takeProfit?.let(::formatTradePrice) ?: "—"}")
                        Text("ریسک قیمتی: ${metrics.stopDistance?.let { formatTradePrice(it) } ?: "نامشخص"}  |  نسبت سود به ریسک: ${metrics.rewardToRisk?.let(::formatTradeRatio) ?: "—"}")
                        trade.manualCurrentPrice?.let { manualPrice ->
                            Text(
                                stringResource(R.string.v2_trade_manual_mark_display, formatTradePrice(manualPrice)),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.testTag("trade_manual_mark_${trade.id}"),
                            )
                            trade.manualCurrentPriceUpdatedAtEpochMillis?.let { recordedAt ->
                                Text(
                                    stringResource(
                                        R.string.v2_trade_manual_mark_time,
                                        DateFormatter.dateTime(recordedAt, timezoneId, localeTag),
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            metrics.floatingR?.let { floating ->
                                Text(
                                    stringResource(R.string.v2_trade_floating_r, TraderPresentation.formatSigned(floating, suffix = "R")),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.testTag("trade_floating_r_${trade.id}"),
                                )
                            }
                        }
                        if (trade.exitPrice != null) {
                            Text("خروج: ${formatTradePrice(trade.exitPrice)}")
                            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                                TraderPnlText(
                                    text = TraderPresentation.formatSigned(
                                        trade.profitLoss,
                                        suffix = " ${trade.profitCurrencyCode ?: stringResource(R.string.report_currency_unknown)}",
                                    ),
                                    tone = TraderPresentation.pnlTone(trade.profitLoss),
                                )
                                Text(
                                    "R: ${metrics.realizedR?.let { TraderPresentation.formatSigned(it, suffix = "R") } ?: "—"}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                        val (plainNotes, checklist) = TradeNotesCodec.decode(trade.notes)
                        Text("چک‌لیست: ${listOf(checklist.sessionTime, checklist.keyLevel, checklist.marketStructure, checklist.trigger, checklist.stopLoss, checklist.takeProfit).count { it }}/6")
                        if (plainNotes.isNotBlank()) Text(plainNotes, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            TextButton(
                                onClick = { onReview(trade) },
                                modifier = Modifier.testTag("trade_review_${trade.id}"),
                            ) { Text(stringResource(R.string.v2_review_title)) }
                            TextButton(onClick = { onEdit(trade) }, modifier = Modifier.testTag("trade_edit_${trade.id}")) { Text("ویرایش") }
                            if (trade.closedAtEpochMillis != null || trade.exitPrice != null) {
                                TextButton(
                                    onClick = { onViewEditHistory(trade) },
                                    modifier = Modifier.testTag("trade_edit_history_${trade.id}"),
                                ) { Text(stringResource(R.string.v2_trade_edit_history_button)) }
                            }
                            TextButton(onClick = { onDelete(trade) }) { Text("حذف") }
                        }
                    }
                }
            }
        }
    }
}
