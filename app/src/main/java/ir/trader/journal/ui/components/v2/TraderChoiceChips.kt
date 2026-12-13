package ir.trader.journal.ui.components.v2

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import ir.trader.journal.ui.theme.TraderSpacing

@Immutable
data class TraderChoice(val id: String, val label: String)

/**
 * Tap-to-choose chips: the no-typing input for tags, setups, scales and presets.
 * The caller decides single or multi select in [onToggle] (see [toggleSingle] and [toggleMulti]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TraderChoiceChips(
    choices: List<TraderChoice>,
    selectedIds: Set<String>,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
    ) {
        choices.forEach { choice ->
            FilterChip(
                selected = choice.id in selectedIds,
                onClick = { onToggle(choice.id) },
                label = { Text(choice.label) },
                modifier = Modifier.testTag("trader_choice_${choice.id}"),
            )
        }
    }
}

/** Tapping the selected id clears the selection (returns null); tapping another id selects it. */
fun toggleSingle(current: String?, tapped: String): String? = if (current == tapped) null else tapped

fun toggleMulti(current: Set<String>, tapped: String): Set<String> =
    if (tapped in current) current - tapped else current + tapped
