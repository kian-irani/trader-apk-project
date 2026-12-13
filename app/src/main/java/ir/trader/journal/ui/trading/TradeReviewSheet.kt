package ir.trader.journal.ui.trading

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import android.net.Uri
import java.io.File
import kotlinx.coroutines.flow.Flow
import ir.trader.journal.domain.model.TradeAttachment
import ir.trader.journal.domain.model.TradeAttachmentImportResult
import androidx.compose.ui.platform.testTag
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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TradeReviewSheet(
    trade: TradeRecord,
    setups: List<TradeSetup>,
    onDismiss: () -> Unit,
    onSave: suspend (TradeRecord) -> Unit,
    observeAttachments: (String) -> Flow<List<TradeAttachment>>,
    resolveAttachmentFile: (String) -> File?,
    onAddAttachments: suspend (String, List<Uri>) -> TradeAttachmentImportResult,
    onDeleteAttachment: suspend (String) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    var isSaving by remember(trade.id) { mutableStateOf(false) }
    var saveError by remember(trade.id) { mutableStateOf<String?>(null) }
    val saveFailedMessage = stringResource(R.string.v2_review_save_failed)
    val selectableSetups = setups.filter { !it.isArchived || it.id == trade.setupId }
    val setupChoices = selectableSetups.map { TraderChoice(it.id, it.name) }
    val mistakeChoices = TradeMistakeTag.entries.map { tag ->
        TraderChoice(tag.name, stringResource(mistakeTagResource(tag.name)))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("trade_review_sheet"),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TraderSpacing.lg, vertical = TraderSpacing.sm),
        ) {
            TradeAttachmentsSection(
                tradeId = trade.id,
                observeAttachments = observeAttachments,
                resolveFile = resolveAttachmentFile,
                onAddAttachments = onAddAttachments,
                onDeleteAttachment = onDeleteAttachment,
            )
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
                    if (!isSaving) {
                        coroutineScope.launch {
                            isSaving = true
                            saveError = null
                            try {
                                onSave(withSetupSnapshot)
                                onDismiss()
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                saveError = saveFailedMessage
                            } finally {
                                isSaving = false
                            }
                        }
                    }
                },
                isSaving = isSaving,
                saveError = saveError,
                modifier = Modifier.testTag("trade_review_sheet_content").padding(bottom = TraderSpacing.xl),
            )
        }
    }
}
