package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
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
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.trading.TradeAnalytics
import ir.trader.journal.domain.trading.TradeSetupAnalytics

@Composable
private fun TradeSummaryMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.heightIn(min = 76.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.md),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
internal fun ClosedTradeSummarySection(closed: List<TradeRecord>) {
    val closedGroups = TradeAnalytics.groupByAccountAndCurrency(closed)
            Card {
                Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
                    Text("خلاصه معاملات بسته‌شده", style = MaterialTheme.typography.titleMedium)
                    val scoredCount = closedGroups.sumOf { it.summary.scoredTradeCount }
                    val winCount = closedGroups.sumOf { it.summary.wins }
                    val overallWinRate = if (scoredCount == 0) null else winCount * 100.0 / scoredCount
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        TradeSummaryMetricCard(
                            label = "معاملات بسته",
                            value = closed.size.toString(),
                            modifier = Modifier.weight(1f).testTag("trade_metric_closed"),
                        )
                        TradeSummaryMetricCard(
                            label = "نتیجه معتبر",
                            value = scoredCount.toString(),
                            modifier = Modifier.weight(1f).testTag("trade_metric_scored"),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        TradeSummaryMetricCard(
                            label = "تعداد برد",
                            value = winCount.toString(),
                            modifier = Modifier.weight(1f).testTag("trade_metric_wins"),
                        )
                        TradeSummaryMetricCard(
                            label = "نرخ برد",
                            value = overallWinRate?.let { formatTradePercent(it) + "%" } ?: "—",
                            modifier = Modifier.weight(1f).testTag("trade_metric_win_rate"),
                        )
                    }
                    Text("دارای ارز معتبر: ${closed.count { it.profitLoss != null && it.profitCurrencyCode != null }}  |  P/L بدون ارز: ${closed.count { it.profitLoss != null && it.profitCurrencyCode == null }}", style = MaterialTheme.typography.bodySmall)
                    if (closedGroups.isEmpty()) {
                        TraderEmptyState(
                            "هنوز نتیجهٔ مالی ثبت نشده است.",
                            "پس از ثبت خروج و مقدار سود یا زیان همراه با ارز معتبر، خلاصه عملکرد اینجا نمایش داده می‌شود.",
                            Modifier.testTag("trading_results_empty"),
                        )
                    } else {
                        closedGroups.forEach { group ->
                            Text(
                                "حساب: ${group.accountAlias ?: "مشخص‌نشده"}  •  ارز: ${group.profitCurrencyCode ?: "نامشخص"}",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                "خالص: ${if (group.summary.scoredTradeCount == 0) "—" else formatTradePrice(group.summary.netProfit)}  •  برد: ${group.summary.wins}  •  نرخ برد: ${group.summary.winRatePercent?.let { formatTradePercent(it) + "%" } ?: "—"}",
                            )
                        }
                    }
                    Text(
                        "سود/زیان فقط در همان حساب و ارز جمع می‌شود؛ مقادیر با ارز نامشخص در گروه جدا می‌مانند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
}

@Composable
internal fun TradeSetupsSection(
    trades: List<TradeRecord>,
    setups: List<TradeSetup>,
    onAddSetup: () -> Unit,
    onEditSetup: (TradeSetup) -> Unit,
    onArchiveSetup: (TradeSetup) -> Unit,
) {
    val activeSetups = setups.filterNot { it.isArchived }
    val setupSummaries = TradeSetupAnalytics.summarize(trades, setups)
            Card {
                Column(
                    Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                ) {
                    Text(stringResource(R.string.trade_setups_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.trade_setups_description), style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = onAddSetup,
                        modifier = Modifier.fillMaxWidth().testTag("trade_setup_add"),
                    ) { Text(stringResource(R.string.trade_setup_add)) }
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
                                TextButton(
                                    onClick = { onEditSetup(setup) },
                                    modifier = Modifier.testTag("trade_setup_edit_${setup.id}"),
                                ) { Text(stringResource(R.string.trade_setup_edit)) }
                                TextButton(
                                    onClick = { onArchiveSetup(setup) },
                                    modifier = Modifier.testTag("trade_setup_archive_${setup.id}"),
                                ) { Text(stringResource(R.string.trade_setup_archive)) }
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
                                        summary.averageRealizedR?.let(::formatTradeRatio) ?: "—",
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

