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
fun FullAppBackupScreen(
    onCreateBackup: suspend (CharArray) -> String,
    onPreviewBackup: (String, CharArray) -> FullAppBackupRestorePreview,
    onRestoreBackup: suspend (String, CharArray) -> FullAppBackupRestoreResult,
) {
    val context = LocalContext.current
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
                            ?: throw IOException("امکان نوشتن فایل پشتیبان وجود ندارد.")
                        output.use { it.write(writePayload) }
                    }
                    status = "فایل پشتیبان رمزگذاری‌شده ذخیره شد."
                    failure = null
                } catch (error: Exception) {
                    failure = error.message ?: "ذخیره فایل پشتیبان ناموفق بود."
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
                            ?: throw IOException("فایل انتخاب‌شده قابل خواندن نیست.")
                        input.use { it.readUtf8Limited(MAX_BACKUP_FILE_BYTES) }
                    }
                    require(text.startsWith(BACKUP_HEADER)) { "فایل انتخاب‌شده پشتیبان معتبر این برنامه نیست." }
                    encryptedBackup = text
                    preview = null
                    restorePassphrase = ""
                    status = "فایل انتخاب شد؛ گذرواژه را وارد و فایل را بررسی کنید."
                    failure = null
                } catch (error: Exception) {
                    encryptedBackup = null
                    preview = null
                    failure = error.message ?: "خواندن فایل پشتیبان ناموفق بود."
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
            title = "پشتیبان‌گیری و بازیابی",
            subtitle = "از اطلاعات زندگی و معاملات در یک فایل محلی و رمزگذاری‌شده نسخه پشتیبان بگیرید. محل ذخیره را خودتان با انتخاب‌گر Android مشخص می‌کنید.",
            modifier = Modifier.testTag("backup_screen_header"),
        )

        Card {
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.formGap),
            ) {
                Text("ساخت نسخه پشتیبان", style = MaterialTheme.typography.titleMedium)
                OutlinedTextField(
                    value = exportPassphrase,
                    onValueChange = { exportPassphrase = it; failure = null },
                    modifier = Modifier.fillMaxWidth().testTag("backup_export_passphrase"),
                    label = { Text("گذرواژه پشتیبان") },
                    supportingText = { Text("۱۲ تا ۱۲۸ نویسه؛ این گذرواژه در برنامه ذخیره نمی‌شود.") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = confirmExportPassphrase,
                    onValueChange = { confirmExportPassphrase = it; failure = null },
                    modifier = Modifier.fillMaxWidth().testTag("backup_export_passphrase_confirm"),
                    label = { Text("تکرار گذرواژه") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                )
                Button(
                    onClick = {
                        if (exportPassphrase.length !in 12..128) {
                            failure = "گذرواژه باید بین ۱۲ تا ۱۲۸ نویسه باشد."
                        } else if (exportPassphrase != confirmExportPassphrase) {
                            failure = "تکرار گذرواژه با گذرواژه اصلی یکسان نیست."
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
                                    failure = error.message ?: "ساخت نسخه پشتیبان ناموفق بود."
                                } finally {
                                    busy = false
                                }
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().testTag("backup_create_button"),
                ) { Text("ساخت و ذخیره فایل") }
            }
        }

        Card {
            Column(
                Modifier.fillMaxWidth().padding(TraderSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(TraderSpacing.formGap),
            ) {
                Text("بازیابی از فایل", style = MaterialTheme.typography.titleMedium)
                Button(
                    onClick = { openDocument.launch(arrayOf("application/octet-stream", "text/plain", "*/*")) },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth().testTag("backup_select_file"),
                ) { Text("انتخاب فایل پشتیبان") }
                encryptedBackup?.let { selectedBackup ->
                    Text("فایل رمزگذاری‌شده انتخاب شده است.", color = MaterialTheme.colorScheme.primary)
                    OutlinedTextField(
                        value = restorePassphrase,
                        onValueChange = { restorePassphrase = it; preview = null; failure = null },
                        modifier = Modifier.fillMaxWidth().testTag("backup_restore_passphrase"),
                        label = { Text("گذرواژه فایل") },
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
                                    status = "اعتبار فایل بررسی شد. پیش از جایگزینی، محتوا را مرور کنید."
                                    failure = null
                                } catch (error: Exception) {
                                    preview = null
                                    failure = error.message ?: "بررسی فایل ناموفق بود."
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy && restorePassphrase.length in 12..128,
                        modifier = Modifier.fillMaxWidth().testTag("backup_preview_button"),
                    ) { Text("بررسی و پیش‌نمایش") }
                }
                preview?.let { data ->
                    Text("پیش‌نمایش نسخه ${data.schemaVersion}", style = MaterialTheme.typography.titleSmall)
                    Text("زمان خروجی: ${data.exportedAtEpochMillis}")
                    data.roomTableCounts.forEach { (table, count) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(table, style = MaterialTheme.typography.bodySmall)
                            Text(count.toString(), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text("یادآورها: ${data.reminderCount}  •  تاریخچه یادآورها: ${data.reminderLogCount}")
                    Text(
                        "بازیابی، داده‌های فعلی برنامه را با محتوای فایل جایگزین می‌کند. این کار قابل بازگشت از داخل برنامه نیست.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Button(
                        onClick = { showRestoreConfirmation = true },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("جایگزینی اطلاعات و بازیابی") }
                }
            }
        }

        if (busy) {
            Row(
                modifier = Modifier.fillMaxWidth().testTag("backup_busy_state"),
                horizontalArrangement = Arrangement.spacedBy(TraderSpacing.formGap),
            ) {
                CircularProgressIndicator()
                Text("در حال پردازش…")
            }
        }
        status?.let { TraderStatusChip(label = it, tone = TraderStatusTone.POSITIVE, modifier = Modifier.testTag("backup_success_state")) }
        failure?.let { TraderStatusChip(label = it, tone = TraderStatusTone.NEGATIVE, modifier = Modifier.testTag("backup_error_state")) }
        Text(
            "اگر گذرواژه را فراموش کنید، فایل قابل بازیابی نیست. فایل پشتیبان و گذرواژه را جداگانه و در محل امن نگهداری کنید.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (showRestoreConfirmation) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirmation = false },
            title = { Text("تأیید جایگزینی اطلاعات") },
            text = { Text("تمام اطلاعات فعلی با داده‌های فایل انتخاب‌شده جایگزین می‌شوند. ادامه می‌دهید؟") },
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
                                status = "بازیابی اطلاعات با موفقیت انجام شد."
                                failure = null
                                preview = null
                                encryptedBackup = null
                                restorePassphrase = ""
                            } catch (error: Exception) {
                                failure = error.message ?: "بازیابی نسخه پشتیبان ناموفق بود."
                            } finally {
                                busy = false
                            }
                        }
                    },
                ) { Text("بله، جایگزین کن") }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirmation = false }) { Text("انصراف") }
            },
        )
    }
}

private fun InputStream.readUtf8Limited(maxBytes: Int): String {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    var total = 0
    while (true) {
        val read = read(buffer)
        if (read < 0) break
        total += read
        require(total <= maxBytes) { "حجم فایل پشتیبان بیش از حد مجاز است." }
        output.write(buffer, 0, read)
    }
    return output.toString(StandardCharsets.UTF_8.name())
}
