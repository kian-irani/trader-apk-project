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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import ir.trader.journal.domain.presentation.PnlTone
import ir.trader.journal.domain.presentation.TraderPresentation
import ir.trader.journal.ui.components.v2.TraderStatTile
import ir.trader.journal.ui.components.v2.traderSemanticColors
import java.time.DayOfWeek

@Composable
internal fun weekdayLabel(day: DayOfWeek): String = stringResource(when (day) {
    DayOfWeek.SATURDAY -> R.string.report_weekday_saturday
    DayOfWeek.SUNDAY -> R.string.report_weekday_sunday
    DayOfWeek.MONDAY -> R.string.report_weekday_monday
    DayOfWeek.TUESDAY -> R.string.report_weekday_tuesday
    DayOfWeek.WEDNESDAY -> R.string.report_weekday_wednesday
    DayOfWeek.THURSDAY -> R.string.report_weekday_thursday
    DayOfWeek.FRIDAY -> R.string.report_weekday_friday
})

@Composable
internal fun TradeHeatmapGrid(cells: List<ir.trader.journal.domain.trading.TradeTimeBucket>) {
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
internal fun MetricCard(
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
internal fun ReportValue(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr))
    }
}

