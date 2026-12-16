package ir.trader.journal.ui.components.v2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import ir.trader.journal.domain.presentation.PnlTone
import ir.trader.journal.ui.theme.TraderSpacing

/**
 * Metric tile with a result tone. The tone changes the container, and the value text carries its own sign,
 * so color is never the only signal. Numbers are rendered LTR as the repo's financial-value rule requires.
 */
@Composable
fun TraderStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    tone: PnlTone = PnlTone.FLAT,
    supportingText: String? = null,
    announcement: String = stringResource(R.string.trading_accessibility_label_value, label, value),
) {
    val semantic = traderSemanticColors()
    val scheme = MaterialTheme.colorScheme
    val (container, content) = when (tone) {
        PnlTone.PROFIT -> semantic.profitContainer to semantic.onProfitContainer
        PnlTone.LOSS -> semantic.lossContainer to semantic.onLossContainer
        PnlTone.FLAT, PnlTone.UNKNOWN -> scheme.surface to scheme.onSurface
    }
    val neutral = tone == PnlTone.FLAT || tone == PnlTone.UNKNOWN
    val secondary = if (neutral) scheme.onSurfaceVariant else content
    Card(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = announcement },
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = secondary)
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall.copy(textDirection = TextDirection.Ltr),
                color = content,
            )
            supportingText?.takeIf(String::isNotBlank)?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = secondary)
            }
        }
    }
}

/** Inline result text (P/L, R) colored by tone on a plain surface or background. */
@Composable
fun TraderPnlText(
    text: String,
    tone: PnlTone,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium,
) {
    val color = traderSemanticColors().contentFor(tone, MaterialTheme.colorScheme.onSurfaceVariant)
    Text(
        text = text,
        modifier = modifier,
        color = color,
        style = style.copy(textDirection = TextDirection.Ltr),
    )
}
