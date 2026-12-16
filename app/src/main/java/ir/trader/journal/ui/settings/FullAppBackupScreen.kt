package ir.trader.journal.ui.settings

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderStatusChip
import ir.trader.journal.ui.components.TraderStatusTone
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.FullAppBackupRestorePreview
import ir.trader.journal.domain.model.FullAppBackupRestoreResult
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.util.currentLocaleTag
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.nio.charset.StandardCharsets

private const val MAX_BACKUP_FILE_BYTES = 15 * 1024 * 1024
private const val BACKUP_HEADER = "LTA_BACKUP_V1."

@Composable
internal fun FullAppBackupPreviewSummary(
    data: FullAppBackupRestorePreview,
    localeTag: String,
    timezoneId: String,
) {
    Text(
        stringResource(R.string.backup_preview_version, data.schemaVersion.toString()),
        style = MaterialTheme.typography.titleSmall,
    )
    Text(
        stringResource(
            R.string.backup_exported_at,
            DateFormatter.dateTime(data.exportedAtEpochMillis, timezoneId, localeTag),
        ),
    )
    data.roomTableCounts.forEach { (table, count) ->
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(table, style = MaterialTheme.typography.bodySmall)
            Text(
                DateFormatter.formatDayNumber(count, localeTag),
                modifier = Modifier.testTag("backup_table_count_$table"),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    Text(
        stringResource(
            R.string.backup_reminder_counts,
            DateFormatter.formatDayNumber(data.reminderCount, localeTag),
            DateFormatter.formatDayNumber(data.reminderLogCount, localeTag),
        ),
    )
    Text(
        stringResource(R.string.backup_restore_warning),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
    )
}

@Composable
fun FullAppBackupScreen(
    onCreateBackup: suspend (CharArray) -> String,
    onPreviewBackup: (String, CharArray) -> FullAppBackupRestorePreview,
    onRestoreBackup: suspend (String, CharArray) -> FullAppBackupRestoreResult,
) {
    val context = LocalContext.current
    val localeTag = currentLocaleTag()
    val timezoneId = ZoneId.systemDefault().id
    val scope = rememberCoroutineScope()
    var exportPassphrase by remember { mutableStateOf("") }
    var confirmExportPassphrase by remember { mutableStateOf("") }
    var restorePassphrase by remember { mutableStateOf("") }
    var encryptedBackup by remember { mutableStateOf<String?>(null) }
    var preview by remember { mutableStateOf<FullAppBackupRestorePreview?>(null) }
    var pendingExport by remember { mutableStateOf<ByteArray?>(null) }
    var busy by remember { mutableStateOf(false) }
    var showRestoreConfirmation by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var failure by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            pendingExport?.fill(0)
            pendingExport = null
            exportPassphrase = ""
            confirmExportPassphrase = ""
            restorePassphrase = ""
            encryptedBackup = null
            preview = null
        }
    }

    val createDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri: Uri? ->
        val payload = pendingExport
        if (uri == null || payload == null) {
            payload?.fill(0)
            if (pendingExport === payload) pendingExport = null
        } else {
            val writePayload = payload.copyOf()
            payload.fill(0)
            pendingExport = null
            scope.launch {
                busy = true
                try {
                    withContext(Dispatchers.IO) {
                        val output = context.contentResolver.openOutputStream(uri, "wt")
                            ?: throw IOException(context.getString(R.string.backup_error_file_write))
                        output.use { it.write(writePayload) }
                    }
                    status = context.getString(R.string.backup_export_success)
                    failure = null
                } catch (error: Exception) {
                    failure = error.message ?: context.getString(R.string.backup_export_failed)
                } finally {
                    writePayload.fill(0)
                    busy = false
                }
            }
        }
    }

    val openDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                busy = true
                try {
                    val text = withContext(Dispatchers.IO) {
                        val input = context.contentResolver.openInputStream(uri)
                            ?: throw IOException(context.getString(R.string.backup_error_file_read))
                        input.use { it.readUtf8Limited(MAX_BACKUP_FILE_BYTES, context.getString(R.string.backup_file_too_large)) }
                    }
                    require(text.startsWith(BACKUP_HEADER)) { context.getString(R.string.backup_invalid_file) }
                    encryptedBackup = text
                    preview = null
                    restorePassphrase = ""
                    status = context.getString(R.string.backup_file_selected_status)
                    failure = null
                } catch (error: Exception) {
                    encryptedBackup = null
                    preview = null
                    failure = error.message ?: context.getString(R.string.backup_file_read_failed)
                } finally {
                    busy = false
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.sectionGap),
    ) {
        TraderSectionHeader(
            title = stringResource(R.string.backup_screen_title),
            subtitle = stringResource(R.string.backup_screen_subtitle),
            modifier = Modifier.testTag("backup_screen_header"),
        )

        Card {
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.formGap),
            ) {
                Text(stringResource(R.string.backup_create_section), style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = exportPassphrase,
                    onValueChange = { exportPassphrase = it; failure = null },
                    modifier = Modifier.fillMaxWidth().testTag("backup_export_passphrase"),
                    label = { Text(stringResource(R.string.backup_passphrase_label)) },
                    supportingText = { Text(stringResource(R.string.backup_passphrase_support)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = confirmExportPassphrase,
                    onValueChange = { confirmExportPassphrase = it; failure = null },
                    modifier = Modifier.fillMaxWidth().testTag("backup_export_passphrase_confirm"),
                    label = { Text(stringResource(R.string.backup_confirm_passphrase_label)) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                )
                Button(
                    onClick = {
                        if (exportPassphrase.length !in 12..128) {
                            failure = context.getString(R.string.backup_weak_passphrase)
                        } else if (exportPassphrase != confirmExportPassphrase) {
                            failure = context.getString(R.string.backup_passphrase_mismatch)
                        } else {
                            scope.launch {
                                busy = true
                                try {
                                    val secret = exportPassphrase.toCharArray()
                                    val payload = try {
                                        withContext(Dispatchers.IO) { onCreateBackup(secret) }
                                    } finally {
                                        secret.fill('\u0000')
                                    }
                                    pendingExport?.fill(0)
                                    pendingExport = payload.toByteArray(StandardCharsets.UTF_8)
                                    exportPassphrase = ""
                                    confirmExportPassphrase = ""
                                    createDocument.launch("life-trading-assistant-backup.lta")
                                } catch (error: Exception) {
                                    pendingExport?.fill(0)
                                    pendingExport = null
                                    failure = error.message ?: context.getString(R.string.backup_create_failed)
                                } finally {
                                    busy = false
                                }
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().testTag("backup_create_button"),
                ) { Text(stringResource(R.string.backup_create_button)) }
            }
        }

        Card {
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.formGap),
            ) {
                Text(stringResource(R.string.backup_restore_section), style = MaterialTheme.typography.titleMedium)
                Button(
                    onClick = { openDocument.launch(arrayOf("application/octet-stream", "text/plain", "*/*")) },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().testTag("backup_select_file"),
                ) { Text(stringResource(R.string.backup_select_file_button)) }
                encryptedBackup?.let { selectedBackup ->
                    Text(stringResource(R.string.backup_file_selected_message), color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(
                        value = restorePassphrase,
                        onValueChange = { restorePassphrase = it; preview = null; failure = null },
                        modifier = Modifier.fillMaxWidth().testTag("backup_restore_passphrase"),
                        label = { Text(stringResource(R.string.backup_restore_passphrase_label)) },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                busy = true
                                try {
                                    val secret = restorePassphrase.toCharArray()
                                    preview = try {
                                        withContext(Dispatchers.Default) {
                                            onPreviewBackup(selectedBackup, secret)
                                        }
                                    } finally {
                                        secret.fill('\u0000')
                                    }
                                    status = context.getString(R.string.backup_preview_success)
                                    failure = null
                                } catch (error: Exception) {
                                    preview = null
                                    failure = error.message ?: context.getString(R.string.backup_preview_failed)
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy && restorePassphrase.length in 12..128,
                        modifier = Modifier.fillMaxWidth().testTag("backup_preview_button"),
                    ) { Text(stringResource(R.string.backup_preview_button)) }
                }
                preview?.let { data ->
                    FullAppBackupPreviewSummary(data, localeTag, timezoneId)
                    Button(
                        onClick = { showRestoreConfirmation = true },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(R.string.backup_restore_button)) }
                }
            }
        }

        if (busy) {
            Row(
                modifier = Modifier.fillMaxWidth().testTag("backup_busy_state"),
                horizontalArrangement = Arrangement.spacedBy(TraderSpacing.formGap),
            ) {
                CircularProgressIndicator()
                Text(stringResource(R.string.backup_busy))
            }
        }
        status?.let { TraderStatusChip(label = it, tone = TraderStatusTone.POSITIVE, modifier = Modifier.testTag("backup_success_state")) }
        failure?.let { TraderStatusChip(label = it, tone = TraderStatusTone.NEGATIVE, modifier = Modifier.testTag("backup_error_state")) }
        Text(
            stringResource(R.string.backup_security_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (showRestoreConfirmation) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirmation = false },
            title = { Text(stringResource(R.string.backup_restore_confirmation_title)) },
            text = { Text(stringResource(R.string.backup_restore_confirmation_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestoreConfirmation = false
                        val payload = encryptedBackup ?: return@TextButton
                        scope.launch {
                            busy = true
                            try {
                                val secret = restorePassphrase.toCharArray()
                                try {
                                    withContext(Dispatchers.IO) { onRestoreBackup(payload, secret) }
                                } finally {
                                    secret.fill('\u0000')
                                }
                                status = context.getString(R.string.backup_restore_success)
                                failure = null
                                preview = null
                                encryptedBackup = null
                                restorePassphrase = ""
                            } catch (error: Exception) {
                                failure = error.message ?: context.getString(R.string.backup_restore_failed)
                            } finally {
                                busy = false
                            }
                        }
                    },
                ) { Text(stringResource(R.string.backup_confirm_restore_button)) }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirmation = false }) { Text(stringResource(R.string.backup_cancel)) }
            },
        )
    }
}

private fun InputStream.readUtf8Limited(maxBytes: Int, tooLargeMessage: String): String {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    var total = 0
    while (true) {
        val read = read(buffer)
        if (read < 0) break
        total += read
        require(total <= maxBytes) { tooLargeMessage }
        output.write(buffer, 0, read)
    }
    return output.toString(StandardCharsets.UTF_8.name())
}
