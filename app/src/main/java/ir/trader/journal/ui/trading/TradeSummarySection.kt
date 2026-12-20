package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.presentation.PnlTone
import ir.trader.journal.domain.presentation.TraderPresentation
import ir.trader.journal.domain.trading.TradeAnalyticsGroup
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.components.v2.TraderStatTile
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.trading.formatTradePercent
import ir.trader.journal.ui.trading.formatTradeRatio

internal fun useTradingExpandedStatGrid(screenWidthDp: Int): Boolean = screenWidthDp >= 600

@Composable
internal fun TradeSummarySection(
    closed: List<TradeRecord>,
    openTradeCount: Int,
    groups: List<TradeAnalyticsGroup>,
) {
    val scoredCount = groups.sumOf { it.summary.scoredTradeCount }
    val winCount = groups.sumOf { it.summary.wins }
    val overallWinRate = if (scoredCount == 0) null else winCount * 100.0 / scoredCount
    val knownCurrencyCount = closed.count { it.profitLoss != null && it.profitCurrencyCode != null }
    val unknownCurrencyCount = closed.count { it.profitLoss != null && it.profitCurrencyCode == null }
    val useExpandedStatGrid = useTradingExpandedStatGrid(LocalConfiguration.current.screenWidthDp)

    Card {
        Column(
            Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
        ) {
            Text(stringResource(R.string.v2_trade_summary_title), style = MaterialTheme.typography.titleMedium)
            if (useExpandedStatGrid) {
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TraderStatTile(
                        label = stringResource(R.string.trade_metric_open),
                        value = openTradeCount.toString(),
                        tone = PnlTone.FLAT,
                        modifier = Modifier.weight(1f).testTag("trade_metric_open"),
                    )
                    TraderStatTile(
                        label = stringResource(R.string.v2_trade_metric_closed),
                        value = closed.size.toString(),
                        tone = PnlTone.FLAT,
                        modifier = Modifier.weight(1f).testTag("trade_metric_closed"),
                    )
                    TraderStatTile(
                        label = stringResource(R.string.v2_trade_metric_scored),
                        value = scoredCount.toString(),
                        tone = PnlTone.FLAT,
                        modifier = Modifier.weight(1f).testTag("trade_metric_scored"),
                    )
                    TraderStatTile(
                        label = stringResource(R.string.v2_trade_metric_wins),
                        value = winCount.toString(),
                        tone = PnlTone.FLAT,
                        modifier = Modifier.weight(1f).testTag("trade_metric_wins"),
                    )
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TraderStatTile(
                        label = stringResource(R.string.trade_metric_open),
                        value = openTradeCount.toString(),
                        tone = PnlTone.FLAT,
                        modifier = Modifier.weight(1f).testTag("trade_metric_open"),
                    )
                    TraderStatTile(
                        label = stringResource(R.string.v2_trade_metric_closed),
                        value = closed.size.toString(),
                        tone = PnlTone.FLAT,
                        modifier = Modifier.weight(1f).testTag("trade_metric_closed"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TraderStatTile(
                        label = stringResource(R.string.v2_trade_metric_scored),
                        value = scoredCount.toString(),
                        tone = PnlTone.FLAT,
                        modifier = Modifier.weight(1f).testTag("trade_metric_scored"),
                    )
                    TraderStatTile(
                        label = stringResource(R.string.v2_trade_metric_wins),
                        value = winCount.toString(),
                        tone = PnlTone.FLAT,
                        modifier = Modifier.weight(1f).testTag("trade_metric_wins"),
                    )
                }
            }
            TraderStatTile(
                label = stringResource(R.string.v2_trade_metric_win_rate),
                value = overallWinRate?.let { formatTradePercent(it) + "%" } ?: "—",
                tone = PnlTone.FLAT,
                modifier = Modifier.fillMaxWidth().testTag("trade_metric_win_rate"),
            )
            Text(
                stringResource(R.string.v2_trade_currency_coverage, knownCurrencyCount, unknownCurrencyCount),
                style = MaterialTheme.typography.bodySmall,
            )
            if (groups.isEmpty()) {
                TraderEmptyState(
                    title = stringResource(R.string.v2_trade_empty_results_title),
                    message = stringResource(R.string.v2_trade_empty_results_body),
                    modifier = Modifier.testTag("trading_results_empty"),
                )
            } else {
                groups.forEach { group ->
                    val currency = group.profitCurrencyCode
                        ?: stringResource(R.string.report_currency_unknown)
                    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        Text(
                            stringResource(
                                R.string.v2_trade_account_currency,
                                group.accountAlias ?: stringResource(R.string.report_account_unknown),
                                currency,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            TraderStatTile(
                                label = stringResource(R.string.trade_metric_average_r),
                                value = group.summary.averageRealizedR?.let { formatTradeRatio(it) + "R" } ?: "—",
                                tone = PnlTone.FLAT,
                                modifier = Modifier.weight(1f).testTag("trade_group_average_r_${group.trades.first().id}"),
                            )
                            TraderStatTile(
                                label = stringResource(R.string.trade_metric_max_drawdown_r),
                                value = group.summary.maximumDrawdownR?.let { formatTradeRatio(it) + "R" } ?: "—",
                                tone = PnlTone.FLAT,
                                modifier = Modifier.weight(1f).testTag("trade_group_max_drawdown_r_${group.trades.first().id}"),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            TraderStatTile(
                                label = stringResource(R.string.v2_trade_net_result),
                                value = group.summary.netProfit
                                    .takeIf { group.summary.scoredTradeCount > 0 }
                                    ?.let { TraderPresentation.formatSigned(it, suffix = " $currency") }
                                    ?: "—",
                                tone = TraderPresentation.pnlTone(
                                    group.summary.netProfit.takeIf { group.summary.scoredTradeCount > 0 },
                                ),
                                modifier = Modifier.weight(1f).testTag("trade_group_net_${group.trades.first().id}"),
                            )
                            TraderStatTile(
                                label = stringResource(R.string.v2_trade_metric_win_rate),
                                value = group.summary.winRatePercent?.let { formatTradePercent(it) + "%" } ?: "—",
                                tone = PnlTone.FLAT,
                                modifier = Modifier.weight(1f).testTag("trade_group_win_rate_${group.trades.first().id}"),
                            )
                        }
                    }
                }
            }
            Text(
                stringResource(R.string.v2_trade_currency_isolation_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
