package ir.trader.journal.ui.trading

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ir.trader.journal.R
import ir.trader.journal.domain.model.TradeAttachment
import ir.trader.journal.domain.model.TradeAttachmentImportResult
import ir.trader.journal.domain.model.TradeAttachmentPolicy
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun TradeAttachmentsSection(
    tradeId: String,
    observeAttachments: (String) -> Flow<List<TradeAttachment>>,
    resolveFile: (String) -> File?,
    onAddAttachments: suspend (String, List<Uri>) -> TradeAttachmentImportResult,
    onDeleteAttachment: suspend (String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val attachmentsFlow = remember(tradeId, observeAttachments) { observeAttachments(tradeId) }
    var attachments by remember(tradeId) { mutableStateOf<List<TradeAttachment>?>(null) }
    var loadFailure by remember(tradeId) { mutableStateOf<String?>(null) }
    var actionFailure by remember(tradeId) { mutableStateOf<String?>(null) }
    var busy by remember(tradeId) { mutableStateOf(false) }
    val loadFailureMessage = stringResource(R.string.trade_attachments_load_failed)
    val actionFailureMessage = stringResource(R.string.trade_attachments_action_failed)
    val limitReachedMessage = stringResource(R.string.trade_attachments_limit_reached)

    LaunchedEffect(attachmentsFlow, tradeId) {
        attachmentsFlow.catch {
            loadFailure = loadFailureMessage
            emit(emptyList())
        }.collect {
            attachments = it
        }
    }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(TradeAttachmentPolicy.MAX_ATTACHMENTS_PER_TRADE),
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                busy = true
                actionFailure = null
                try {
                    val result = onAddAttachments(tradeId, uris)
                    if (result.skippedCount > 0) actionFailure = limitReachedMessage
                } catch (_: Exception) {
                    actionFailure = actionFailureMessage
                } finally {
                    busy = false
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).testTag("trade_attachments_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.trade_attachments_title), style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${attachments?.size ?: 0}/${TradeAttachmentPolicy.MAX_ATTACHMENTS_PER_TRADE}",
                style = MaterialTheme.typography.labelMedium,
            )
        }

        when {
            attachments == null -> CircularProgressIndicator(modifier = Modifier.size(24.dp))
            attachments!!.isEmpty() && loadFailure == null -> Text(
                stringResource(R.string.trade_attachments_empty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            attachments!!.isNotEmpty() -> LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().testTag("trade_attachments_list"),
            ) {
                items(attachments!!, key = { it.id }) { attachment ->
                    TradeAttachmentPreview(
                        file = resolveFile(attachment.fileName),
                        onDelete = {
                            scope.launch {
                                busy = true
                                actionFailure = null
                                try {
                                    onDeleteAttachment(attachment.id)
                                } catch (_: Exception) {
                                    actionFailure = actionFailureMessage
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy,
                    )
                }
            }
        }

        loadFailure?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        actionFailure?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            enabled = attachments != null && loadFailure == null &&
                attachments!!.size < TradeAttachmentPolicy.MAX_ATTACHMENTS_PER_TRADE &&
                !busy,
            modifier = Modifier.fillMaxWidth().testTag("trade_attachments_add"),
        ) {
            Text(stringResource(R.string.trade_attachments_add))
        }
    }
}

@Composable
private fun TradeAttachmentPreview(
    file: File?,
    onDelete: () -> Unit,
    enabled: Boolean,
) {
    val bitmap by produceState(initialValue = null as android.graphics.Bitmap?, file?.absolutePath) {
        value = withContext(Dispatchers.IO) {
            file?.takeIf(File::isFile)?.let { BitmapFactory.decodeFile(it.absolutePath) }
        }
    }
    DisposableEffect(bitmap) {
        onDispose { bitmap?.recycle() }
    }
    Card(modifier = Modifier.width(124.dp)) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = stringResource(R.string.trade_attachments_image_description),
                    modifier = Modifier.size(108.dp).clip(RoundedCornerShape(10.dp)),
                )
            } else {
                Box(
                    modifier = Modifier.size(108.dp).clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(stringResource(R.string.trade_attachments_missing_image))
                }
            }
            TextButton(onClick = onDelete, enabled = enabled) {
                Text(stringResource(R.string.trade_attachments_remove))
            }
        }
    }
}
