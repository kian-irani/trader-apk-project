package ir.trader.journal.ui.reports

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderLoadingState
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.TradeAnalytics
import ir.trader.journal.domain.trading.TradeReportingWindow
import ir.trader.journal.domain.trading.MINIMUM_SAMPLE_SIZE_FOR_REPORTS
import ir.trader.journal.ui.trading.formatTradePercent
import ir.trader.journal.ui.trading.formatTradePrice
import ir.trader.journal.ui.trading.formatTradeRatio
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

private enum class ReportPeriod(val label: String, val days: Long?) {
    WEEK("۷ روز", 7L),
    MONTH("۳۰ روز", 30L),
    ALL("همه", null),
}

@Composable
fun TradingReportsScreen(
    trades: List<TradeRecord>,
    timezoneId: String,
    isLoading: Boolean,
    nowEpochMillis: Long = System.currentTimeMillis(),
) {
    var period by remember { mutableStateOf(ReportPeriod.MONTH) }
    val zone = remember(timezoneId) { ZoneId.of(timezoneId) }
    val cutoff = TradeReportingWindow.startEpochMillis(nowEpochMillis, period.days, zone)
    val scopedTrades = trades.filter { (it.closedAtEpochMillis ?: it.openedAtEpochMillis) >= cutoff }
    val analyticsGroups = remember(scopedTrades) { TradeAnalytics.groupByAccountAndCurrency(scopedTrades) }
    val firstDay = remember(cutoff, zone) {
        if (cutoff == 0L) "تمام سوابق ثبت‌شده" else Instant.ofEpochMilli(cutoff).atZone(zone).toLocalDate().toString()
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth().padding(horizontal = TraderSpacing.lg, vertical = TraderSpacing.md).testTag("trading_reports_list"),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                TraderSectionHeader(
                    title = "گزارش عملکرد معاملات",
                    subtitle = "هر حساب و ارز در گروه مستقل گزارش می‌شود؛ حساب یا ارز نامشخص جدا می‌ماند و هیچ تبدیل یا جمع بین‌ارزی انجام نمی‌شود.",
                    modifier = Modifier.testTag("trading_reports_header"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    ReportPeriod.entries.forEach { option ->
                        FilterChip(
                            selected = period == option,
                            onClick = { period = option },
                            label = { Text(option.label) },
                        )
                    }
                }
                Text("شروع بازه: $firstDay", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (isLoading) {
            item { TraderLoadingState("در حال بارگذاری معاملات…", testTag = "trading_reports_loading") }
        } else if (scopedTrades.isEmpty()) {
            item {
                TraderEmptyState(
                    "داده‌ای برای این بازه وجود ندارد",
                    "ابتدا معاملات را در بخش ترید ثبت کنید.",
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
                    Text("نمای کلی بازه", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        MetricCard(
                            "معاملات بسته",
                            closedCount.toString(),
                            Modifier.weight(1f),
                            valueTag = "report_overview_closed",
                        )
                        MetricCard(
                            "نتیجه معتبر",
                            scoredCount.toString(),
                            Modifier.weight(1f),
                            valueTag = "report_overview_scored",
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        MetricCard(
                            "تعداد برد",
                            winCount.toString(),
                            Modifier.weight(1f),
                            valueTag = "report_overview_wins",
                        )
                        MetricCard(
                            "نرخ برد",
                            winRate?.let { "${formatTradePercent(it)}%" } ?: "—",
                            Modifier.weight(1f),
                            valueTag = "report_overview_win_rate",
                        )
                    }
                    Text(
                        "نمای کلی فقط تعدادها و نرخ برد را تجمیع می‌کند؛ سود/زیان مالی همچنان برای هر حساب و ارز جداست.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(analyticsGroups, key = { it.trades.first().id }) { group ->
                val summary = group.summary
                val currencyLabel = group.profitCurrencyCode ?: "ارز نامشخص"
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
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
                    Card {
                        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                            Text(
                                "حساب: ${group.accountAlias ?: "مشخص‌نشده"}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text("ارز سود/زیان: $currencyLabel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        MetricCard(
                            "خالص سود/زیان",
                            if (summary.scoredTradeCount == 0) "—" else "${formatTradePrice(summary.netProfit)} $currencyLabel",
                            Modifier.weight(1f),
                            valueTag = "report_net_${group.trades.first().id}",
                        )
                        MetricCard(
                            "نرخ برد",
                            summary.winRatePercent?.let { "${formatTradePercent(it)}%" } ?: "—",
                            Modifier.weight(1f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                        MetricCard("ضریب سود", summary.profitFactor?.let(::formatTradeRatio) ?: "—", Modifier.weight(1f))
                        MetricCard(
                            "امید ریاضی",
                            summary.expectancyPerTrade?.let { "${formatTradePrice(it)} $currencyLabel" } ?: "—",
                            Modifier.weight(1f),
                        )
                    }
                    Card {
                        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                            Text("کیفیت نمونه", style = MaterialTheme.typography.titleMedium)
                            Text("باز: ${summary.openTradeCount}  •  بسته: ${summary.closedTradeCount}  •  دارای نتیجه: ${summary.scoredTradeCount}")
                            Text("برد: ${summary.wins}  •  باخت: ${summary.losses}  •  سربه‌سر: ${summary.breakeven}")
                            Text("معاملات بسته بدون P/L: ${summary.unscoredClosedTradeCount}")
                            Text(stringResource(R.string.report_risk_sample_count, summary.riskScoredTradeCount))
                            Text("نتیجهٔ ثبت‌شده بدون کد ارز: ${summary.unknownCurrencyTradeCount}")
                            Text("سهم برد از معاملات دارای نتیجه: ${summary.winRatePercent?.let { formatTradePercent(it) + "%" } ?: "—"}")
                            Text(
                            "سود ناخالص: ${summary.scoredTradeCount.takeIf { it > 0 }?.let { formatTradePrice(summary.grossProfit) } ?: "—"} $currencyLabel" +
                                "  •  زیان ناخالص: ${summary.scoredTradeCount.takeIf { it > 0 }?.let { formatTradePrice(summary.grossLoss) } ?: "—"} $currencyLabel",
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
                            Text("ریسک و بازده", style = MaterialTheme.typography.titleMedium)
                            ReportValue(
                                "حداکثر افت سرمایه مطلق",
                                summary.scoredTradeCount.takeIf { it > 0 }?.let { "${formatTradePrice(summary.maximumDrawdown)} $currencyLabel" } ?: "—",
                            )
                            ReportValue(
                                stringResource(R.string.report_maximum_drawdown_r),
                                summary.maximumDrawdownR?.let { "${formatTradeRatio(it)}R" } ?: "—",
                                modifier = Modifier.testTag("report_maximum_drawdown_r"),
                            )
                            ReportValue(
                                stringResource(R.string.report_maximum_loss_streak),
                                summary.maximumConsecutiveLosses?.toString() ?: "—",
                                modifier = Modifier.testTag("report_maximum_loss_streak"),
                            )
                            ReportValue("میانگین R تحقق‌یافته", summary.averageRealizedR?.let(::formatTradeRatio) ?: "—")
                            ReportValue("میانگین معامله برنده", summary.averageWin?.let { "${formatTradePrice(it)} $currencyLabel" } ?: "—")
                            ReportValue("میانگین معامله بازنده", summary.averageLoss?.let { "${formatTradePrice(it)} $currencyLabel" } ?: "—")
                            ReportValue("بهترین معامله", summary.bestTradeProfitLoss?.let { "${formatTradePrice(it)} $currencyLabel" } ?: "—")
                            ReportValue("ضعیف‌ترین معامله", summary.worstTradeProfitLoss?.let { "${formatTradePrice(it)} $currencyLabel" } ?: "—")
                        }
                    }
                    if (symbolRows.isNotEmpty()) {
                        Card {
                            Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                                Text("عملکرد بر اساس نماد", style = MaterialTheme.typography.titleMedium)
                                symbolRows.forEach { (symbol, pnl) ->
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(symbol, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${formatTradePrice(pnl)} $currencyLabel",
                                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                            color = if (pnl >= 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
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
                                        Text(
                                            "${formatTradePrice(pnl)} $currencyLabel",
                                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                            color = if (pnl >= 0.0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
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
) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(TraderSpacing.lg), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                modifier = valueTag?.let { Modifier.testTag(it) } ?: Modifier,
                style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Ltr),
            )
        }
    }
}

@Composable
private fun ReportValue(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr))
    }
}
