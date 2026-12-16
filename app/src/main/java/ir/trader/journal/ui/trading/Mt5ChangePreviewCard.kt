package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import ir.trader.journal.R
import ir.trader.journal.domain.trading.Mt5FieldChange
import ir.trader.journal.domain.trading.Mt5JournalChangePreview
import ir.trader.journal.domain.trading.Mt5JournalField
import ir.trader.journal.ui.theme.TraderSpacing

object Mt5PreviewTags {
    const val CARD = "mt5_change_preview"
    const val APPROVE = "mt5_change_approve"
    const val REJECT = "mt5_change_reject"
    const val HISTORY_ONLY = "mt5_change_history_only"
}

/** Read-only diff. Approve/reject controls exist only for callers that supply callbacks. */
@Composable
fun Mt5ChangePreviewCard(
    preview: Mt5JournalChangePreview.Ready,
    onApprove: (() -> Unit)? = null,
    onReject: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val canApply = preview.changes.any(Mt5FieldChange::applicable)
    Card(modifier = modifier.fillMaxWidth().testTag(Mt5PreviewTags.CARD)) {
        Column(
            Modifier.fillMaxWidth().padding(TraderSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm),
        ) {
            Text(stringResource(R.string.mt5_preview_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.mt5_preview_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            preview.changes.forEach { change ->
                val label = fieldLabel(change.field)
                val before = change.before ?: "—"
                val after = change.after ?: "—"
                val accessibilityDescription = stringResource(
                    R.string.mt5_preview_change_accessibility,
                    label,
                    before,
                    after,
                )
                Column(
                    Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                        contentDescription = accessibilityDescription
                    },
                    verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs),
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge)
                    Text(
                        before + "  →  " + after,
                        style = TextStyle(textDirection = TextDirection.Ltr),
                    )
                    if (!change.applicable) {
                        Text(
                            stringResource(R.string.mt5_preview_history_only),
                            modifier = Modifier.testTag(Mt5PreviewTags.HISTORY_ONLY + "_" + change.field.name.lowercase()),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (onApprove != null || onReject != null) {
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    onApprove?.let { approve ->
                        Button(
                            onClick = approve,
                            enabled = canApply,
                            modifier = Modifier.testTag(Mt5PreviewTags.APPROVE),
                        ) { Text(stringResource(R.string.mt5_preview_approve)) }
                    }
                    onReject?.let { reject ->
                        OutlinedButton(
                            onClick = reject,
                            modifier = Modifier.testTag(Mt5PreviewTags.REJECT),
                        ) { Text(stringResource(R.string.mt5_preview_reject)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun fieldLabel(field: Mt5JournalField): String = stringResource(
    when (field) {
        Mt5JournalField.EXIT_PRICE -> R.string.mt5_field_exit_price
        Mt5JournalField.CLOSED_AT -> R.string.mt5_field_closed_at
        Mt5JournalField.PROFIT_LOSS -> R.string.mt5_field_profit_loss
        Mt5JournalField.PROFIT_CURRENCY -> R.string.mt5_field_profit_currency
        Mt5JournalField.STOP_LOSS -> R.string.mt5_field_stop_loss
        Mt5JournalField.TAKE_PROFIT -> R.string.mt5_field_take_profit
    },
)
