package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.trading.TradeNotesCodec
import ir.trader.journal.domain.trading.TradeRiskCalculator

@Composable
internal fun TradeListSection(
    allTrades: List<TradeRecord>,
    visibleTrades: List<TradeRecord>,
    setups: List<TradeSetup>,
    isLoading: Boolean,
    onEditTrade: (TradeRecord) -> Unit,
    onDeleteTrade: (TradeRecord) -> Unit,
) {
            TraderStateHost(
                state = when {
                    isLoading -> TraderScreenState.Loading("در حال بارگذاری معاملات…", "trading_loading")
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
    LazyColumn(modifier = Modifier.heightIn(max = 480.dp).testTag("trade_list"), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                items(filteredTrades, key = { it.id }) { trade ->
                    val metrics = TradeRiskCalculator.calculate(trade)
                    Card(modifier = Modifier.testTag("trade_card_" + trade.id)) {
                        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            Text("${trade.symbol} • ${if (trade.direction == TradeDirection.BUY) "خرید" else "فروش"}",
                                style = MaterialTheme.typography.titleMedium)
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
                            Text("ریسک قیمتی: ${metrics.stopDistance?.let { formatTradePrice(it) } ?: "نامشخص"}  |  نسبت سود به ریسک: ${metrics.rewardToRisk?.let { formatTradeRatio(it) } ?: "—"}")
                            if (trade.exitPrice != null) Text("خروج: ${formatTradePrice(trade.exitPrice)}  |  نتیجه: ${trade.profitLoss?.let(::formatTradePrice) ?: "ثبت نشده"} ${trade.profitCurrencyCode ?: "ارز نامشخص"}  |  R: ${metrics.realizedR?.let(::formatTradeRatio) ?: "—"}")
                            val (plainNotes, checklist) = TradeNotesCodec.decode(trade.notes)
                            Text("چک‌لیست: ${listOf(checklist.sessionTime, checklist.keyLevel, checklist.marketStructure, checklist.trigger, checklist.stopLoss, checklist.takeProfit).count { it }}/6")
                            if (plainNotes.isNotBlank()) Text(plainNotes, style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                                TextButton(onClick = { onEditTrade(trade) }) { Text("ویرایش") }
                                TextButton(onClick = { onDeleteTrade(trade) }) { Text("حذف") }
                            }
                        }
                    }
                }
            }
            }
        }
}
