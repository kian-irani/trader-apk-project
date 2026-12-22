package ir.trader.journal.ui.components.v2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import ir.trader.journal.R
import ir.trader.journal.domain.presentation.TradeReviewDraft
import ir.trader.journal.ui.theme.TraderSpacing

/**
 * Tap-only review for a (usually auto-imported) trade: setup, feelings, mistakes and plan adherence.
 * Place it in a bottom sheet or a screen; it does not scroll itself, so wrap it in a scrollable parent.
 * [setups] and [mistakeOptions] are resolved by the caller (labels from resources or the setup catalog).
 */
@Composable
fun TradeReviewContent(
    initial: TradeReviewDraft,
    setups: List<TraderChoice>,
    mistakeOptions: List<TraderChoice>,
    onSave: (TradeReviewDraft) -> Unit,
    modifier: Modifier = Modifier,
    isSaving: Boolean = false,
    saveError: String? = null,
) {
    var draft by remember(initial) { mutableStateOf(initial) }
    val scale = listOf(
        TraderChoice("1", stringResource(R.string.v2_scale_1)),
        TraderChoice("2", stringResource(R.string.v2_scale_2)),
        TraderChoice("3", stringResource(R.string.v2_scale_3)),
        TraderChoice("4", stringResource(R.string.v2_scale_4)),
        TraderChoice("5", stringResource(R.string.v2_scale_5)),
    )
    val plan = listOf(
        TraderChoice("yes", stringResource(R.string.v2_plan_yes)),
        TraderChoice("no", stringResource(R.string.v2_plan_no)),
        TraderChoice("unknown", stringResource(R.string.v2_plan_unknown)),
    )
    val planSelected = when (draft.planAdherence) {
        true -> "yes"
        false -> "no"
        else -> "unknown"
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.lg),
    ) {
        Text(stringResource(R.string.v2_review_title), style = MaterialTheme.typography.titleLarge)

        ReviewGroup(stringResource(R.string.v2_review_setup)) {
            if (setups.isEmpty()) {
                Text(
                    stringResource(R.string.v2_review_setup_none),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                TraderChoiceChips(
                    choices = setups,
                    selectedIds = setOfNotNull(draft.setupId),
                    onToggle = { draft = draft.copy(setupId = toggleSingle(draft.setupId, it)) },
                )
            }
        }

        ReviewGroup(stringResource(R.string.v2_review_emotion_before)) {
            TraderChoiceChips(
                choices = scale,
                selectedIds = setOfNotNull(draft.emotionBefore?.toString()),
                onToggle = { draft = draft.copy(emotionBefore = toggleSingle(draft.emotionBefore?.toString(), it)?.toIntOrNull()) },
            )
        }

        ReviewGroup(stringResource(R.string.v2_review_emotion_after)) {
            TraderChoiceChips(
                choices = scale,
                selectedIds = setOfNotNull(draft.emotionAfter?.toString()),
                onToggle = { draft = draft.copy(emotionAfter = toggleSingle(draft.emotionAfter?.toString(), it)?.toIntOrNull()) },
            )
        }

        ReviewGroup(stringResource(R.string.v2_review_mistakes)) {
            TraderChoiceChips(
                choices = mistakeOptions,
                selectedIds = draft.mistakeTags,
                onToggle = { draft = draft.copy(mistakeTags = toggleMulti(draft.mistakeTags, it)) },
            )
        }

        ReviewGroup(stringResource(R.string.v2_review_plan)) {
            TraderChoiceChips(
                choices = plan,
                selectedIds = setOf(planSelected),
                onToggle = { tapped ->
                    draft = draft.copy(
                        planAdherence = when (tapped) {
                            "yes" -> true
                            "no" -> false
                            else -> null
                        },
                    )
                },
            )
        }

        saveError?.let { error ->
            Text(
                error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("trade_review_save_error"),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Button(
            onClick = { onSave(draft.sanitized()) },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth().testTag("trade_review_save"),
        ) {
            Text(stringResource(if (isSaving) R.string.v2_review_saving else R.string.v2_review_save))
        }
    }
}

@Composable
private fun ReviewGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}
