package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.trader.journal.R
import ir.trader.journal.domain.model.TradeMistakeTag
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import ir.trader.journal.domain.presentation.TradeReviewDraft
import ir.trader.journal.ui.components.v2.TradeReviewContent
import ir.trader.journal.ui.components.v2.TraderChoice
import ir.trader.journal.ui.theme.TraderSpacing

@Composable
internal fun TradeReviewDialog(
    trade: TradeRecord,
    setups: List<TradeSetup>,
    onDismiss: () -> Unit,
    onSave: (TradeRecord) -> Unit,
) {
    val selectableSetups = setups.filter { !it.isArchived || it.id == trade.setupId }
    val setupChoices = selectableSetups.map { TraderChoice(it.id, it.name) }
    val mistakeChoices = TradeMistakeTag.entries.map { tag ->
        TraderChoice(tag.name, stringResource(mistakeTagResource(tag.name)))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.v2_review_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()).padding(vertical = TraderSpacing.sm),
            ) {
                TradeReviewContent(
                    initial = TradeReviewDraft.from(trade),
                    setups = setupChoices,
                    mistakeOptions = mistakeChoices,
                    onSave = { draft ->
                        val reviewed = draft.applyTo(trade, System.currentTimeMillis())
                        val setupChanged = reviewed.setupId != trade.setupId
                        val selectedSetup = selectableSetups.firstOrNull { it.id == reviewed.setupId }
                        val withSetupSnapshot = if (setupChanged) {
                            reviewed.copy(
                                setupRuleTitles = selectedSetup?.rules?.associate { it.id to it.title }.orEmpty(),
                                setupChecklist = selectedSetup?.rules?.associate { it.id to false }.orEmpty(),
                            )
                        } else {
                            reviewed
                        }
                        onSave(withSetupSnapshot)
                        onDismiss()
                    },
                    modifier = Modifier.padding(horizontal = TraderSpacing.sm),
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}
