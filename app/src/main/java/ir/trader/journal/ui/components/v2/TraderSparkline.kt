package ir.trader.journal.ui.components.v2

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ir.trader.journal.domain.presentation.PnlTone
import ir.trader.journal.domain.presentation.TraderPresentation

/**
 * Minimal trend line (for example cumulative R). With fewer than two finite values it shows [emptyMessage]
 * instead of inventing a curve. [description] must summarise the trend for TalkBack.
 */
@Composable
fun TraderSparkline(
    values: List<Double>,
    description: String,
    emptyMessage: String,
    modifier: Modifier = Modifier,
    tone: PnlTone = PnlTone.FLAT,
) {
    val points = remember(values) { TraderPresentation.normalizeSeries(values) }
    val semantic = traderSemanticColors()
    val lineColor = when (tone) {
        PnlTone.PROFIT -> semantic.profit
        PnlTone.LOSS -> semantic.loss
        PnlTone.FLAT, PnlTone.UNKNOWN -> MaterialTheme.colorScheme.primary
    }
    if (points.isEmpty()) {
        Box(
            modifier = modifier.fillMaxWidth().height(72.dp).semantics(mergeDescendants = true) {
                contentDescription = emptyMessage
            },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                emptyMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        return
    }
    Canvas(
        modifier = modifier.fillMaxWidth().height(72.dp).semantics { contentDescription = description },
    ) {
        val strokeWidth = 2.dp.toPx()
        val pad = strokeWidth * 2f
        val usableHeight = size.height - pad * 2f
        val stepX = size.width / (points.size - 1)
        val line = Path()
        val fill = Path()
        points.forEachIndexed { index, point ->
            val x = index * stepX
            val y = pad + (1f - point) * usableHeight
            if (index == 0) {
                line.moveTo(x, y)
                fill.moveTo(x, size.height)
                fill.lineTo(x, y)
            } else {
                line.lineTo(x, y)
                fill.lineTo(x, y)
            }
        }
        fill.lineTo((points.size - 1) * stepX, size.height)
        fill.close()
        drawPath(
            path = fill,
            brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.25f), Color.Transparent)),
        )
        drawPath(
            path = line,
            color = lineColor,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
