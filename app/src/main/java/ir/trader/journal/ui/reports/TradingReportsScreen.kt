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
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.v2.TraderPnlText
import ir.trader.journal.ui.components.v2.TraderSparkline
import ir.trader.journal.ui.components.v2.TraderStatTile
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountProfile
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
    loadError: String? = null,
    onRetry: (() -> Unit)? = null,
    accountProfiles: List<TradingAccountProfile> = emptyList(),
) {
    var period by remember { mutableStateOf(ReportPeriod.MONTH) }
    val zone = remember(timezoneId) { ZoneId.of(timezoneId) }
    val cutoff = TradeReportingWindow.startEpochMillis(nowEpochMillis, period.days, zone)
    val scopedTrades = trades.filter { (it.closedAtEpochMillis ?: it.openedAtEpochMillis) >= cutoff }
    val analyticsGroups = remember(scopedTrades) { TradeAnalytics.groupByAccountAndCurrency(scopedTrades) }
    val accountProfileNames = remember(accountProfiles) { accountProfiles.associate { it.id to it.name } }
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
        } else if (loadError != null) {
            item {
                TraderStateHost(
                    state = TraderScreenState.Error(
                        message = loadError,
                        onRetry = onRetry,
                        testTag = "trading_reports_error",
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {}
            }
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
                ReportAccountGroup(
                    group = group,
                    zone = zone,
                    timezoneId = timezoneId,
                    accountProfileName = group.accountProfileId?.let(accountProfileNames::get),
                )
            }
        }
    }
}
