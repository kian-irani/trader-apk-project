package ir.trader.journal.ui.components.v2

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ir.trader.journal.R
import ir.trader.journal.domain.presentation.TraderPresentation
import ir.trader.journal.ui.theme.TraderMotion
import ir.trader.journal.ui.theme.TraderSpacing

/**
 * Today/dashboard hero: gradient surface, big headline and an animated progress ring.
 * Text uses onPrimary on the primary-to-secondary gradient (AA in light, dark and AMOLED).
 */
@Composable
fun TraderHeroCard(
    title: String,
    headline: String,
    progressPercent: Int,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    showProgress: Boolean = true,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val reduced = rememberReducedMotion()
    val percent = TraderPresentation.clampPercent(progressPercent)
    val animated by animateFloatAsState(
        targetValue = percent / 100f,
        animationSpec = if (reduced) snap<Float>() else TraderMotion.standardTween<Float>(),
        label = "hero_progress",
    )
    val progressDescription = stringResource(R.string.daily_progress_description, percent)
    val ink = scheme.onPrimary
    val track = ink.copy(alpha = 0.25f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(scheme.primary, scheme.secondary)))
            .padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
            ) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = ink)
                Text(headline, style = MaterialTheme.typography.headlineMedium, color = ink)
                supporting?.takeIf(String::isNotBlank)?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = ink)
                }
            }
            if (showProgress) {
                Box(
                    modifier = Modifier.size(84.dp).semantics(mergeDescendants = true) {
                        contentDescription = progressDescription
                        progressBarRangeInfo = ProgressBarRangeInfo(percent / 100f, 0f..1f)
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 8.dp.toPx()
                        val inset = strokeWidth / 2f
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(inset, inset)
                        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        drawArc(
                            color = track,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = stroke,
                        )
                        drawArc(
                            color = ink,
                            startAngle = -90f,
                            sweepAngle = 360f * animated,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = stroke,
                        )
                    }
                    Text("$percent%", style = MaterialTheme.typography.titleMedium, color = ink)
                }
            }
        }
        content()
    }
}
