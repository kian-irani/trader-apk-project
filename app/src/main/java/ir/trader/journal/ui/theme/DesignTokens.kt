package ir.trader.journal.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.dp

/** Spacing values are shared by feature screens and the design-system gallery. */
object TraderSpacing {
    val xxs = 2.dp
    val xs = 4.dp
    val compact = 6.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val xxxl = 32.dp
    val formGap = 10.dp
    val sectionGap = 14.dp
}

/** Standard motion durations and easing; screens should not invent local timing values. */
object TraderMotion {
    const val fastDurationMillis = 120
    const val standardDurationMillis = 220
    const val emphasizedDurationMillis = 360
    const val slowDurationMillis = 480

    val standardEasing = FastOutSlowInEasing
    val enterEasing = LinearOutSlowInEasing

    fun <T> standardTween(): TweenSpec<T> = tween(
        durationMillis = standardDurationMillis,
        easing = standardEasing,
    )

    fun <T> fastTween(): TweenSpec<T> = tween(
        durationMillis = fastDurationMillis,
        easing = enterEasing,
    )
}
