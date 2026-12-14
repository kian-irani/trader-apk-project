package ir.trader.journal.ui.components.v2

import android.database.ContentObserver
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import ir.trader.journal.ui.theme.LocalReduceMotionEnabled
import ir.trader.journal.domain.presentation.PnlTone
import ir.trader.journal.domain.presentation.SemanticPalette

/** Profit / loss / warning roles for both light and dark themes; every pair is covered by a WCAG AA unit test. */
@Immutable
data class TraderSemanticColors(
    val profit: Color,
    val loss: Color,
    val warning: Color,
    val profitContainer: Color,
    val onProfitContainer: Color,
    val lossContainer: Color,
    val onLossContainer: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
) {
    fun contentFor(tone: PnlTone, neutral: Color): Color = when (tone) {
        PnlTone.PROFIT -> profit
        PnlTone.LOSS -> loss
        PnlTone.FLAT, PnlTone.UNKNOWN -> neutral
    }
}

private val LightSemantic = TraderSemanticColors(
    profit = Color(SemanticPalette.LIGHT_PROFIT),
    loss = Color(SemanticPalette.LIGHT_LOSS),
    warning = Color(SemanticPalette.LIGHT_WARNING),
    profitContainer = Color(SemanticPalette.LIGHT_PROFIT_CONTAINER),
    onProfitContainer = Color(SemanticPalette.LIGHT_ON_PROFIT_CONTAINER),
    lossContainer = Color(SemanticPalette.LIGHT_LOSS_CONTAINER),
    onLossContainer = Color(SemanticPalette.LIGHT_ON_LOSS_CONTAINER),
    warningContainer = Color(SemanticPalette.LIGHT_WARNING_CONTAINER),
    onWarningContainer = Color(SemanticPalette.LIGHT_ON_WARNING_CONTAINER),
)

private val DarkSemantic = TraderSemanticColors(
    profit = Color(SemanticPalette.DARK_PROFIT),
    loss = Color(SemanticPalette.DARK_LOSS),
    warning = Color(SemanticPalette.DARK_WARNING),
    profitContainer = Color(SemanticPalette.DARK_PROFIT_CONTAINER),
    onProfitContainer = Color(SemanticPalette.DARK_ON_PROFIT_CONTAINER),
    lossContainer = Color(SemanticPalette.DARK_LOSS_CONTAINER),
    onLossContainer = Color(SemanticPalette.DARK_ON_LOSS_CONTAINER),
    warningContainer = Color(SemanticPalette.DARK_WARNING_CONTAINER),
    onWarningContainer = Color(SemanticPalette.DARK_ON_WARNING_CONTAINER),
)

/** Picks the palette from the active Material scheme, so it follows Light, Dark and AMOLED without touching Theme.kt. */
@Composable
@ReadOnlyComposable
fun traderSemanticColors(): TraderSemanticColors =
    if (MaterialTheme.colorScheme.background.luminance() < 0.5f) DarkSemantic else LightSemantic

/** Combines the persisted in-app preference with Android's global animator-duration scale. */
internal fun shouldReduceMotion(
    userPreference: Boolean,
    systemAnimatorDurationScale: Float,
): Boolean = userPreference || systemAnimatorDurationScale <= 0f

private fun readSystemAnimatorDurationScale(context: android.content.Context): Float =
    runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
    }.getOrDefault(1f)

/** Observe Android's animation-scale setting so an in-app UI reacts without a process restart. */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current.applicationContext
    val userPreference = LocalReduceMotionEnabled.current
    var animatorDurationScale by remember(context) {
        mutableStateOf(readSystemAnimatorDurationScale(context))
    }

    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                animatorDurationScale = readSystemAnimatorDurationScale(context)
            }

            override fun onChange(selfChange: Boolean, uri: Uri?) {
                animatorDurationScale = readSystemAnimatorDurationScale(context)
            }
        }
        val settingUri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        context.contentResolver.registerContentObserver(settingUri, false, observer)
        animatorDurationScale = readSystemAnimatorDurationScale(context)
        onDispose {
            context.contentResolver.unregisterContentObserver(observer)
        }
    }

    return shouldReduceMotion(userPreference, animatorDurationScale)
}
