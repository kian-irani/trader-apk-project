package ir.trader.journal.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.theme.TraderSpacing

enum class TraderStatusTone { NEUTRAL, POSITIVE, ATTENTION, NEGATIVE }

/** Consistent section title and optional supporting copy/action. */
@Composable
fun TraderSectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xxs),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            subtitle?.takeIf(String::isNotBlank)?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        trailingContent?.invoke()
    }
}

/** Metric card with a single, readable TalkBack announcement. */
@Composable
fun TraderMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    announcement: String = stringResource(R.string.trading_accessibility_label_value, label, value),
    valueTextDirection: TextDirection? = null,
) {
    Card(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = announcement
        },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                value,
                style = if (valueTextDirection == null) {
                    MaterialTheme.typography.headlineSmall
                } else {
                    MaterialTheme.typography.headlineSmall.copy(textDirection = valueTextDirection)
                },
                color = MaterialTheme.colorScheme.onSurface,
            )
            supportingText?.takeIf(String::isNotBlank)?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Reusable empty state that does not imply completion or fabricate sample data. */
@Composable
fun TraderEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) { },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Shared, TalkBack-readable loading state for screens backed by local repositories. */
@Composable
fun TraderLoadingState(
    message: String,
    modifier: Modifier = Modifier,
    testTag: String = "trader_loading_state",
) {
    Row(
        modifier = modifier.fillMaxWidth().testTag(testTag).semantics(mergeDescendants = true) {
            contentDescription = message
        }.padding(vertical = TraderSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
        )
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Shared error presentation; it never hides the underlying data or claims a save succeeded. */
@Composable
fun TraderErrorState(
    message: String,
    modifier: Modifier = Modifier,
    testTag: String = "trader_error_state",
) {
    Card(
        modifier = modifier.fillMaxWidth().testTag(testTag).semantics(mergeDescendants = true) {
            liveRegion = LiveRegionMode.Polite
        },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Text(
            message,
            modifier = Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

/** Semantic status chip; callers describe the state, not just its color. */
@Composable
fun TraderStatusChip(
    label: String,
    tone: TraderStatusTone = TraderStatusTone.NEUTRAL,
    modifier: Modifier = Modifier,
) {
    val (container, foreground) = when (tone) {
        TraderStatusTone.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        TraderStatusTone.POSITIVE -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        TraderStatusTone.ATTENTION -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        TraderStatusTone.NEGATIVE -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = label },
        color = container,
        contentColor = foreground,
        shape = RoundedCornerShape(percent = 50),
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = TraderSpacing.md, vertical = TraderSpacing.xs),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
        )
    }
}
