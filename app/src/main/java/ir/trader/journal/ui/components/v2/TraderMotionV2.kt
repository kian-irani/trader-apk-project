package ir.trader.journal.ui.components.v2

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.theme.TraderMotion
import kotlinx.coroutines.delay

internal fun initialEnterProgress(reducedMotion: Boolean): Float = if (reducedMotion) 1f else 0f

internal fun shouldAnimateEnter(reducedMotion: Boolean): Boolean = !reducedMotion

/**
 * Fade-and-rise entrance for list/section items; [index] staggers siblings by 40 ms (max 8 steps).
 * Respects reduced motion: with animations disabled the item is shown immediately.
 */
@Composable
fun Modifier.traderEnter(index: Int = 0): Modifier {
    val reduced = rememberReducedMotion()
    val progress = remember(reduced) { Animatable(initialEnterProgress(reduced)) }
    LaunchedEffect(reduced, index) {
        if (shouldAnimateEnter(reduced)) {
            delay(index.coerceIn(0, 8) * 40L)
            progress.animateTo(1f, TraderMotion.standardTween<Float>())
        }
    }
    return this.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * 16.dp.toPx()
    }
}

/** Loading placeholder block; pulses softly, or stays static with reduced motion. */
@Composable
fun TraderSkeletonBlock(
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
) {
    val reduced = rememberReducedMotion()
    val alpha = if (reduced) {
        0.6f
    } else {
        val transition = rememberInfiniteTransition(label = "skeleton")
        val pulse by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 0.8f,
            animationSpec = infiniteRepeatable(tween(durationMillis = 900), RepeatMode.Reverse),
            label = "skeleton_alpha",
        )
        pulse
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha * 0.3f),
                MaterialTheme.shapes.small,
            ),
    )
}
