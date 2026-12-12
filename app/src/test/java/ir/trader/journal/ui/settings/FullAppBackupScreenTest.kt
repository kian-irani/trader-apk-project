package ir.trader.journal.ui.settings

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.assertIsDisplayed
import kotlinx.coroutines.CompletableDeferred
import ir.trader.journal.domain.model.FullAppBackupRestorePreview
import ir.trader.journal.domain.model.FullAppBackupRestoreResult
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class FullAppBackupScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun usesSharedDesignSystemHeader() {
        compose.setContent {
            FullAppBackupScreen(
                onCreateBackup = { "unused" },
                onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                onRestoreBackup = { _, _ -> error("Restore must not be requested") },
            )
        }

        compose.onNodeWithTag("backup_screen_header").assertExists()
        compose.onNodeWithText("ساخت نسخه پشتیبان").assertExists()
        compose.onNodeWithText("بازیابی از فایل").assertExists()
    }

    @Test
    fun backupProcessingShowsAccessibleLoadingState() {
        val gate = CompletableDeferred<Unit>()
        compose.setContent {
            FullAppBackupScreen(
                onCreateBackup = { gate.await(); "LTA_BACKUP_V1.encrypted" },
                onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                onRestoreBackup = { _, _ -> error("Restore must not be requested") },
            )
        }

        compose.onNodeWithText("گذرواژه پشتیبان").performTextInput("123456789012")
        compose.onNodeWithText("تکرار گذرواژه").performTextInput("123456789012")
        compose.onNodeWithText("ساخت و ذخیره فایل").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("backup_loading").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("backup_loading").assertIsDisplayed()
        gate.complete(Unit)
    }

    @Test
    fun rejectsWeakExportPassphraseBeforeStartingBackup() {
        compose.setContent {
            FullAppBackupScreen(
                onCreateBackup = { error("Backup must not start with a weak passphrase") },
                onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                onRestoreBackup = { _, _ -> error("Restore must not be requested") },
            )
        }

        compose.onNodeWithText("ساخت و ذخیره فایل").performClick()
        compose.onNodeWithTag("backup_restore_empty").assertIsDisplayed()
        compose.onNodeWithTag("backup_error").assertIsDisplayed()
        compose.onNodeWithText("گذرواژه باید بین ۱۲ تا ۱۲۸ نویسه باشد.").fetchSemanticsNode()
    }
}
