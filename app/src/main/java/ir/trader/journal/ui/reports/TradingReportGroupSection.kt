package ir.trader.journal.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import ir.trader.journal.R
import ir.trader.journal.domain.presentation.TraderPresentation
import ir.trader.journal.domain.trading.MINIMUM_SAMPLE_SIZE_FOR_REPORTS
import ir.trader.journal.domain.trading.TradeAnalytics
import ir.trader.journal.domain.trading.TradeAnalyticsGroup
import ir.trader.journal.domain.trading.TradeTimeAnalytics
import ir.trader.journal.ui.components.v2.TraderPnlText
import ir.trader.journal.ui.components.v2.TraderSparkline
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.trading.formatTradePercent
import ir.trader.journal.ui.trading.formatTradePrice
import ir.trader.journal.ui.trading.formatTradeRatio
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

@Composable
internal fun ReportAccountGroup(
    group: TradeAnalyticsGroup,
    zone: ZoneId,
    timezoneId: String,
    accountProfileName: String? = null,
) {
                val summary = group.summary
                val currencyLabel = group.profitCurrencyCode ?: stringResource(R.string.report_currency_unknown)
                val accountLabel = accountProfileName
                    ?: if (group.accountProfileId != null) {
                        stringResource(R.string.report_account_profile_unavailable)
                    } else {
                        group.accountAlias ?: stringResource(R.string.report_account_unknown)
                    }
                val scoredClosed = group.trades.filter {
                    (it.closedAtEpochMillis != null || it.exitPrice != null) && it.profitLoss != null && it.profitCurrencyCode != null
                }
                val symbolRows = scoredClosed.groupBy { it.symbol }
                    .mapValues { (_, rows) -> rows.sumOf { it.profitLoss ?: 0.0 } }
                    .toList().sortedByDescending { it.second }
                val weekdayRows = scoredClosed.groupBy { trade ->
                    Instant.ofEpochMilli(trade.closedAtEpochMillis ?: trade.openedAtEpochMillis)
                        .atZone(zone).dayOfWeek
                }.mapValues { (_, rows) -> rows.sumOf { it.profitLoss ?: 0.0 } }
                    .toList().sortedBy { (day, _) -> (day.value + 1) % 7 }
                val timeBuckets = remember(group.trades, zone) { TradeTimeAnalytics.heatmap(group.trades, zone) }
                val sessionRows = remember(group.trades) { TradeTimeAnalytics.sessions(group.trades) }
            val cumulativeRealizedR = remember(group.trades) { TradeAnalytics.cumulativeRealizedR(group.trades) }
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
                    Card {
                        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            Text(
                                stringResource(R.string.report_account_label, accountLabel),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(stringResource(R.string.report_currency_label, currencyLabel), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        MetricCard(
                            stringResource(R.string.report_net_pl),
                            if (summary.scoredTradeCount == 0) "—" else TraderPresentation.formatSigned(summary.netProfit, suffix = " $currencyLabel"),
                            Modifier.weight(1f),
                            valueTag = "report_net_${group.trades.first().id}",
                            tone = TraderPresentation.pnlTone(summary.netProfit.takeIf { summary.scoredTradeCount > 0 }),
                        )
                        MetricCard(
                            stringResource(R.string.report_win_rate),
                            summary.winRatePercent?.let { "${formatTradePercent(it)}%" } ?: "—",
                            Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        MetricCard(stringResource(R.string.report_profit_factor), summary.profitFactor?.let(::formatTradeRatio) ?: "—", Modifier.weight(1f))
                        MetricCard(
                            stringResource(R.string.report_expectancy),
                            summary.expectancyPerTrade?.let { TraderPresentation.formatSigned(it, suffix = " $currencyLabel") } ?: "—",
                            Modifier.weight(1f),
                            tone = TraderPresentation.pnlTone(summary.expectancyPerTrade),
                        )
                    }
                    Card {
                        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            Text(stringResource(R.string.report_sample_quality), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.report_sample_counts, summary.openTradeCount, summary.closedTradeCount, summary.scoredTradeCount))
                            Text(stringResource(R.string.report_outcome_counts, summary.wins, summary.losses, summary.breakeven))
                            Text(stringResource(R.string.report_unscored_closed, summary.unscoredClosedTradeCount))
                            Text(stringResource(R.string.report_risk_sample_count, summary.riskScoredTradeCount))
                            Text(stringResource(R.string.report_unknown_currency_count, summary.unknownCurrencyTradeCount))
                            Text(stringResource(R.string.report_win_share, summary.winRatePercent?.let { formatTradePercent(it) + "%" } ?: "—"))
                            Text(
                                stringResource(
                                    R.string.report_gross_profit_loss,
                                    "${summary.grossProfit.takeIf { summary.scoredTradeCount > 0 }?.let { TraderPresentation.formatSigned(it) } ?: "—"} $currencyLabel",
                                    "${summary.grossLoss.takeIf { summary.scoredTradeCount > 0 }?.let { TraderPresentation.formatSigned(-it) } ?: "—"} $currencyLabel",
                                ),
                            )
                            if (summary.shouldWarnSmallSample) {
                                Text(
                                    stringResource(R.string.report_small_sample_warning, MINIMUM_SAMPLE_SIZE_FOR_REPORTS),
                                    modifier = Modifier.testTag("report_small_sample_warning"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Card {
                        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            Text(stringResource(R.string.report_risk_return_title), style = MaterialTheme.typography.titleMedium)
                            ReportValue(
                                stringResource(R.string.report_absolute_drawdown),
                                summary.scoredTradeCount.takeIf { it > 0 }?.let { TraderPresentation.formatSigned(-summary.maximumDrawdown, suffix = " $currencyLabel") } ?: "—",
                            )
                            ReportValue(
                                stringResource(R.string.report_maximum_drawdown_r),
                                summary.maximumDrawdownR?.let { TraderPresentation.formatSigned(-it, suffix = "R") } ?: "—",
                                modifier = Modifier.testTag("report_maximum_drawdown_r"),
                            )
                            ReportValue(
                                stringResource(R.string.report_maximum_loss_streak),
                                summary.maximumConsecutiveLosses?.toString() ?: "—",
                                modifier = Modifier.testTag("report_maximum_loss_streak"),
                            )
                            ReportValue(stringResource(R.string.report_average_realized_r), summary.averageRealizedR?.let { TraderPresentation.formatSigned(it, suffix = "R") } ?: "—")
                            ReportValue(stringResource(R.string.report_average_win), summary.averageWin?.let { TraderPresentation.formatSigned(it, suffix = " $currencyLabel") } ?: "—")
                            ReportValue(stringResource(R.string.report_average_loss), summary.averageLoss?.let { TraderPresentation.formatSigned(it, suffix = " $currencyLabel") } ?: "—")
                            ReportValue(stringResource(R.string.report_best_trade), summary.bestTradeProfitLoss?.let { TraderPresentation.formatSigned(it, suffix = " $currencyLabel") } ?: "—")
                            ReportValue(stringResource(R.string.report_worst_trade), summary.worstTradeProfitLoss?.let { TraderPresentation.formatSigned(it, suffix = " $currencyLabel") } ?: "—")
                        }
                    }
                    Card {
                        Column(
                            Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                        ) {
                            Text(stringResource(R.string.v2_report_r_trend_title), style = MaterialTheme.typography.titleMedium)
                            TraderSparkline(
                                values = cumulativeRealizedR,
                                description = stringResource(
                                    R.string.v2_report_r_trend_description,
                                    accountLabel,
                                    currencyLabel,
                                    cumulativeRealizedR.size,
                                ),
                                emptyMessage = stringResource(R.string.v2_report_r_trend_empty),
                                modifier = Modifier.testTag("report_cumulative_r_sparkline"),
                                tone = TraderPresentation.pnlTone(cumulativeRealizedR.lastOrNull()),
                            )
                        }
                    }
                    if (symbolRows.isNotEmpty()) {
                        Card {
                            Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                                Text(stringResource(R.string.report_symbol_performance), style = MaterialTheme.typography.titleMedium)
                                symbolRows.forEach { (symbol, pnl) ->
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(symbol, style = MaterialTheme.typography.titleSmall)
                                        TraderPnlText(
                                            text = TraderPresentation.formatSigned(pnl, suffix = " $currencyLabel"),
                                            tone = TraderPresentation.pnlTone(pnl),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (weekdayRows.isNotEmpty()) {
                        Card {
                            Column(
                                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                                verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                            ) {
                                Text(stringResource(R.string.report_weekday_breakdown), style = MaterialTheme.typography.titleMedium)
                                weekdayRows.forEach { (day, pnl) ->
                                    val label = when (day) {
                                        DayOfWeek.SATURDAY -> R.string.report_weekday_saturday
                                        DayOfWeek.SUNDAY -> R.string.report_weekday_sunday
                                        DayOfWeek.MONDAY -> R.string.report_weekday_monday
                                        DayOfWeek.TUESDAY -> R.string.report_weekday_tuesday
                                        DayOfWeek.WEDNESDAY -> R.string.report_weekday_wednesday
                                        DayOfWeek.THURSDAY -> R.string.report_weekday_thursday
                                        DayOfWeek.FRIDAY -> R.string.report_weekday_friday
                                    }
                                    Row(
                                        Modifier.fillMaxWidth().testTag("report_weekday_${day.name.lowercase(Locale.ROOT)}"),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(stringResource(label), style = MaterialTheme.typography.titleSmall)
                                        TraderPnlText(
                                            text = TraderPresentation.formatSigned(pnl, suffix = " $currencyLabel"),
                                            tone = TraderPresentation.pnlTone(pnl),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Card {
                        Column(
                            Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                        ) {
                            Text(stringResource(R.string.report_session_breakdown), style = MaterialTheme.typography.titleMedium)
                            Text(
                                stringResource(R.string.report_session_disclaimer),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val populatedSessions = sessionRows.filter { it.tradeCount > 0 }
                            if (populatedSessions.isEmpty()) {
                                Text(
                                    stringResource(R.string.report_session_empty),
                                    modifier = Modifier.testTag("report_session_empty"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                populatedSessions.forEach { row ->
                                    val name = when (row.sessionId) {
                                        "london" -> R.string.session_london
                                        "new_york" -> R.string.session_new_york
                                        else -> R.string.session_tokyo
                                    }
                                    Row(
                                        Modifier.fillMaxWidth().testTag("report_session_${row.sessionId}"),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(stringResource(name), style = MaterialTheme.typography.titleSmall)
                                        TraderPnlText(
                                            text = row.netProfitLoss?.let { TraderPresentation.formatSigned(it, suffix = " ${row.profitCurrencyCode}") } ?: "—",
                                            tone = TraderPresentation.pnlTone(row.netProfitLoss),
                                        )
                                    }
                                    Text(
                                        stringResource(R.string.report_time_sample_count, row.tradeCount, row.scoredCount),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (row.shouldWarnSmallSample) {
                                        Text(
                                            stringResource(R.string.report_time_small_sample_warning, MINIMUM_SAMPLE_SIZE_FOR_REPORTS),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.tertiary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Card {
                        Column(
                            Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
                        ) {
                            Text(stringResource(R.string.report_hour_heatmap), style = MaterialTheme.typography.titleMedium)
                            Text(
                                stringResource(R.string.report_hour_heatmap_disclaimer, timezoneId),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                stringResource(R.string.report_heatmap_count_legend),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (timeBuckets.all { it.isEmpty }) {
                                Text(
                                    stringResource(R.string.report_heatmap_empty),
                                    modifier = Modifier.testTag("report_heatmap_empty"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TradeHeatmapGrid(timeBuckets)
                            if (timeBuckets.any { it.shouldWarnSmallSample }) {
                                Text(
                                    stringResource(R.string.report_heatmap_sample_warning, MINIMUM_SAMPLE_SIZE_FOR_REPORTS - 1),
                                    modifier = Modifier.testTag("report_heatmap_sample_warning"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                    }
                }
            
}
