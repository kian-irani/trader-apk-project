package ir.trader.journal.ui.settings

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
    fun rejectsWeakExportPassphraseBeforeStartingBackup() {
        compose.setContent {
            FullAppBackupScreen(
                onCreateBackup = { error("Backup must not start with a weak passphrase") },
                onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                onRestoreBackup = { _, _ -> error("Restore must not be requested") },
            )
        }

        compose.onNodeWithText("ساخت و ذخیره فایل").performClick()
        compose.onNodeWithTag("backup_error").assertIsDisplayed()
        compose.onNodeWithText("گذرواژه باید بین ۱۲ تا ۱۲۸ نویسه باشد.").fetchSemanticsNode()
    }
}
