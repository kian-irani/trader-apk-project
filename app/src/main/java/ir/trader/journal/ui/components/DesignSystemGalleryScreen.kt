package ir.trader.journal.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.theme.TraderSpacing

/**
 * Internal component gallery used to review the Native design system under Light, Dark and AMOLED
 * themes. It is intentionally not exposed as a production navigation destination.
 */
@Composable
fun DesignSystemGalleryScreen(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.xl),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
        ) {
            Text(stringResource(R.string.design_gallery_title), style = MaterialTheme.typography.headlineLarge)
            Text(
                stringResource(R.string.design_gallery_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
            TraderSectionHeader(
                title = stringResource(R.string.design_gallery_metrics_title),
                subtitle = stringResource(R.string.design_gallery_metrics_subtitle),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
                TraderMetricCard(
                    label = stringResource(R.string.design_gallery_balance_label),
                    value = stringResource(R.string.design_gallery_balance_value),
                    supportingText = stringResource(R.string.design_gallery_sample_caption),
                    modifier = Modifier.weight(1f),
                )
                TraderMetricCard(
                    label = stringResource(R.string.design_gallery_win_rate_label),
                    value = stringResource(R.string.design_gallery_win_rate_value),
                    supportingText = stringResource(R.string.design_gallery_completed_trades),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
            TraderSectionHeader(stringResource(R.string.design_gallery_statuses_title), stringResource(R.string.design_gallery_statuses_subtitle))
            Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                TraderStatusChip(stringResource(R.string.design_gallery_status_active), TraderStatusTone.POSITIVE)
                TraderStatusChip(stringResource(R.string.design_gallery_status_review), TraderStatusTone.ATTENTION)
                TraderStatusChip(stringResource(R.string.design_gallery_status_error), TraderStatusTone.NEGATIVE)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.md)) {
            TraderSectionHeader(stringResource(R.string.design_gallery_empty_title), stringResource(R.string.design_gallery_empty_subtitle))
            TraderEmptyState(
                title = stringResource(R.string.design_gallery_empty_state_title),
                message = stringResource(R.string.design_gallery_empty_state_message),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
            TraderSectionHeader(stringResource(R.string.design_gallery_typography_title))
            Text(stringResource(R.string.design_gallery_typography_headline), style = MaterialTheme.typography.headlineMedium)
            Text(stringResource(R.string.design_gallery_typography_section), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.design_gallery_typography_body), style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(R.string.design_gallery_typography_label), style = MaterialTheme.typography.labelSmall)
        }

        OutlinedButton(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.design_gallery_disabled_button))
        }
    }
}
