package ir.trader.journal.ui.components.v2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import ir.trader.journal.R
import ir.trader.journal.ui.theme.TraderSpacing

/**
 * Minus / value / plus control so numeric settings (risk percent, minutes, counts) need no keyboard.
 * Use [ir.trader.journal.domain.presentation.TraderPresentation.step] for the arithmetic.
 */
@Composable
fun TraderStepper(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    canDecrement: Boolean = true,
    canIncrement: Boolean = true,
    valueAccessibilityDescription: String? = null,
    stepAccessibilityDescription: String? = null,
) {
    val decrease = stringResource(R.string.v2_stepper_decrease)
    val increase = stringResource(R.string.v2_stepper_increase)
    val accessibilitySeparator = stringResource(R.string.trading_accessibility_separator)
    val defaultValueAnnouncement = stringResource(R.string.trading_accessibility_label_value, label, valueText)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        FilledTonalIconButton(
            onClick = onDecrement,
            enabled = canDecrement,
            modifier = Modifier.size(48.dp).semantics { contentDescription = listOfNotNull(decrease, label, stepAccessibilityDescription).filter { it.isNotBlank() }.joinToString(accessibilitySeparator) },
        ) {
            Text("−", style = MaterialTheme.typography.titleLarge)
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Text(
                valueText,
                modifier = Modifier.semantics { contentDescription = valueAccessibilityDescription ?: defaultValueAnnouncement },
                style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Ltr),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
        FilledTonalIconButton(
            onClick = onIncrement,
            enabled = canIncrement,
            modifier = Modifier.size(48.dp).semantics { contentDescription = listOfNotNull(increase, label, stepAccessibilityDescription).filter { it.isNotBlank() }.joinToString(accessibilitySeparator) },
        ) {
            Text("+", style = MaterialTheme.typography.titleLarge)
        }
    }
}
