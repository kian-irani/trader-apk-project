package ir.trader.journal.ui.components.v2

import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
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

/** True when the user disabled system animations (animator duration scale 0). Components then snap instead of animate. */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}
