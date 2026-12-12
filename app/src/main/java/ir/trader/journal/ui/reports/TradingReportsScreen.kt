package ir.trader.journal.ui.reports

import ir.trader.journal.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderLoadingState
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.components.v2.TraderPnlText
import ir.trader.journal.ui.components.v2.TraderSparkline
import ir.trader.journal.ui.components.v2.TraderStatTile
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.presentation.PnlTone
import ir.trader.journal.domain.presentation.TraderPresentation
import ir.trader.journal.domain.trading.TradeAnalytics
import ir.trader.journal.domain.trading.TradeReportingWindow
import ir.trader.journal.domain.trading.MINIMUM_SAMPLE_SIZE_FOR_REPORTS
import ir.trader.journal.domain.trading.TradeTimeAnalytics
import ir.trader.journal.ui.trading.formatTradePercent
import ir.trader.journal.ui.trading.formatTradePrice
import ir.trader.journal.ui.trading.formatTradeRatio
import ir.trader.journal.ui.util.DateFormatter
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

private enum class ReportPeriod(val labelRes: Int, val days: Long?) {
    WEEK(R.string.report_period_week, 7L),
    MONTH(R.string.report_period_month, 30L),
    ALL(R.string.report_period_all, null),
}

@Composable
fun TradingReportsScreen(
    trades: List<TradeRecord>,
    timezoneId: String,
    isLoading: Boolean,
    nowEpochMillis: Long = System.currentTimeMillis(),
    localeTag: String = "fa-IR",
) {
    var period by remember { mutableStateOf(ReportPeriod.MONTH) }
    val zone = remember(timezoneId) { ZoneId.of(timezoneId) }
    val cutoff = TradeReportingWindow.startEpochMillis(nowEpochMillis, period.days, zone)
    val scopedTrades = trades.filter { (it.closedAtEpochMillis ?: it.openedAtEpochMillis) >= cutoff }
    val analyticsGroups = remember(scopedTrades) { TradeAnalytics.groupByAccountAndCurrency(scopedTrades) }
    val firstDayDate = remember(cutoff, zone, localeTag) {
        cutoff.takeIf { it != 0L }?.let {
            DateFormatter.formatDate(Instant.ofEpochMilli(it).atZone(zone).toLocalDate(), localeTag)
        }
    }
    val firstDay = firstDayDate ?: stringResource(R.string.report_all_history)

    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = TraderSpacing.lg, vertical = TraderSpacing.md).testTag("trading_reports_list"),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                TraderSectionHeader(
                    title = stringResource(R.string.report_trading_title),
                    subtitle = stringResource(R.string.report_trading_subtitle),
                    modifier = Modifier.testTag("trading_reports_header"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    ReportPeriod.entries.forEach { option ->
                        FilterChip(
                            selected = period == option,
                            onClick = { period = option },
                            label = { Text(stringResource(option.labelRes)) },
                        )
                    }
                }
                Text(stringResource(R.string.report_range_start, firstDay), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (isLoading) {
            item { TraderLoadingState(stringResource(R.string.report_loading_trades), testTag = "trading_reports_loading") }
        } else if (scopedTrades.isEmpty()) {
            item {
                TraderEmptyState(
                    stringResource(R.string.report_no_data_title),
                    stringResource(R.string.report_no_data_description),
                    Modifier.testTag("trading_reports_empty"),
                )
            }
        } else {
            item {
                val closedCount = scopedTrades.count { it.closedAtEpochMillis != null || it.exitPrice != null }
                val scoredCount = analyticsGroups.sumOf { it.summary.scoredTradeCount }
                val winCount = analyticsGroups.sumOf { it.summary.wins }
                val winRate = if (scoredCount == 0) null else winCount * 100.0 / scoredCount
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    Text(stringResource(R.string.report_overview_title), style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        MetricCard(
                            stringResource(R.string.report_closed_trades),
                            closedCount.toString(),
                            Modifier.weight(1f),
                            valueTag = "report_overview_closed",
                        )
                        MetricCard(
                            stringResource(R.string.report_valid_results),
                            scoredCount.toString(),
                            Modifier.weight(1f),
                            valueTag = "report_overview_scored",
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        MetricCard(
                            stringResource(R.string.report_win_count),
                            winCount.toString(),
                            Modifier.weight(1f),
                            valueTag = "report_overview_wins",
                        )
                        MetricCard(
                            stringResource(R.string.report_win_rate),
                            winRate?.let { "${formatTradePercent(it)}%" } ?: "—",
                            Modifier.weight(1f),
                            valueTag = "report_overview_win_rate",
                        )
                    }
                    Text(
                        stringResource(R.string.report_overview_explainer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(analyticsGroups, key = { it.trades.first().id }) { group ->
                val summary = group.summary
                val currencyLabel = group.profitCurrencyCode ?: stringResource(R.string.report_currency_unknown)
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
                                stringResource(R.string.report_account_label, group.accountAlias ?: stringResource(R.string.report_account_unknown)),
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
                                    group.accountAlias ?: stringResource(R.string.report_account_unknown),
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
        }
    }
}

@Composable
private fun weekdayLabel(day: DayOfWeek): String = stringResource(when (day) {
    DayOfWeek.SATURDAY -> R.string.report_weekday_saturday
    DayOfWeek.SUNDAY -> R.string.report_weekday_sunday
    DayOfWeek.MONDAY -> R.string.report_weekday_monday
    DayOfWeek.TUESDAY -> R.string.report_weekday_tuesday
    DayOfWeek.WEDNESDAY -> R.string.report_weekday_wednesday
    DayOfWeek.THURSDAY -> R.string.report_weekday_thursday
    DayOfWeek.FRIDAY -> R.string.report_weekday_friday
})

@Composable
private fun TradeHeatmapGrid(cells: List<ir.trader.journal.domain.trading.TradeTimeBucket>) {
    val days = listOf(
        DayOfWeek.SATURDAY,
        DayOfWeek.SUNDAY,
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY,
    )
    val maxTradeCount = cells.maxOfOrNull { it.tradeCount }?.coerceAtLeast(1) ?: 1
    val scrollState = rememberScrollState()

    // Keep the 00→23 axis stable in Persian RTL layouts; the outer report remains RTL-aware.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .horizontalScroll(scrollState)
                .testTag("report_heatmap_grid"),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.report_heatmap_day_axis),
                    modifier = Modifier.width(56.dp),
                    style = MaterialTheme.typography.labelSmall,
                )
                (0..23).forEach { hour ->
                    Text(
                        hour.toString().padStart(2, '0'),
                        modifier = Modifier.width(28.dp).testTag("report_heatmap_hour_${hour}"),
                        style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr),
                        textAlign = TextAlign.Center,
                    )
                }
            }
            days.forEach { day ->
                val dayCells = cells.filter { it.dayOfWeek == day }.sortedBy { it.hour }
                Row(
                    modifier = Modifier.testTag("report_heatmap_row_${day.name.lowercase(Locale.ROOT)}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        weekdayLabel(day),
                        modifier = Modifier.width(56.dp),
                        style = MaterialTheme.typography.labelSmall,
                    )
                    dayCells.forEach { cell ->
                        val pnlLabel = cell.netProfitLoss?.let {
                            "${formatTradePrice(it)} ${cell.profitCurrencyCode.orEmpty()}"
                        } ?: stringResource(R.string.report_heatmap_pnl_unavailable)
                        val baseDescription = stringResource(
                            R.string.report_heat_cell_accessibility,
                            weekdayLabel(day),
                            cell.hour,
                            cell.tradeCount,
                            cell.scoredCount,
                            pnlLabel,
                        )
                        val description = if (cell.shouldWarnSmallSample) {
                            "$baseDescription. ${stringResource(R.string.report_time_small_sample_warning, MINIMUM_SAMPLE_SIZE_FOR_REPORTS)}"
                        } else {
                            baseDescription
                        }
                        val fill = if (cell.isEmpty) {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        } else {
                            val intensity = 0.14f + 0.42f * cell.tradeCount.toFloat() / maxTradeCount
                            MaterialTheme.colorScheme.primary.copy(alpha = intensity)
                        }
                        val warningBorder = if (cell.shouldWarnSmallSample) {
                            Modifier.border(1.dp, MaterialTheme.colorScheme.tertiary, RoundedCornerShape(4.dp))
                        } else {
                            Modifier
                        }
                        Box(
                            modifier = Modifier.padding(end = 2.dp)
                                .size(26.dp, 32.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(fill)
                                .then(warningBorder)
                                .testTag("report_heatmap_cell"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                cell.tradeCount.takeIf { it > 0 }?.toString() ?: "·",
                                modifier = Modifier.testTag(
                                    "report_heat_${day.name.lowercase(Locale.ROOT)}_${cell.hour}",
                                ).semantics { contentDescription = description },
                                style = MaterialTheme.typography.labelSmall.copy(textDirection = TextDirection.Ltr),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueTag: String? = null,
    tone: PnlTone = PnlTone.FLAT,
) {
    TraderStatTile(
        label = label,
        value = value,
        modifier = modifier.then(valueTag?.let { Modifier.testTag(it) } ?: Modifier),
        tone = tone,
    )
}

@Composable
private fun ReportValue(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr))
    }
}
