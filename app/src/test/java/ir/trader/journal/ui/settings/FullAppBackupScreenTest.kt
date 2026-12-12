package ir.trader.journal.ui.settings

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsNotEnabled
import ir.trader.journal.domain.model.FullAppBackupRestorePreview
import ir.trader.journal.domain.model.FullAppBackupRestoreResult
import ir.trader.journal.ui.theme.TraderJournalTheme
import kotlinx.coroutines.CompletableDeferred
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
    fun rejectsMismatchedExportPassphrasesBeforeStartingBackup() {
        compose.setContent {
            FullAppBackupScreen(
                onCreateBackup = { error("Backup must not start when passphrases differ") },
                onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                onRestoreBackup = { _, _ -> error("Restore must not be requested") },
            )
        }

        compose.onNodeWithTag("backup_export_passphrase").performTextInput("correct-horse-12")
        compose.onNodeWithTag("backup_export_passphrase_confirm").performTextInput("different-pass-12")
        compose.onNodeWithTag("backup_create_button").performClick()
        compose.onNodeWithTag("backup_error_state").assertIsDisplayed()
        compose.onNodeWithTag("backup_error_state").assertContentDescriptionEquals("تکرار گذرواژه با گذرواژه اصلی یکسان نیست.")
    }

    @Test
    fun backupCreationFailureIsPresentedAsAnAccessibleErrorState() {
        compose.setContent {
            FullAppBackupScreen(
                onCreateBackup = { throw IllegalStateException("فضای ذخیره‌سازی در دسترس نیست.") },
                onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                onRestoreBackup = { _, _ -> error("Restore must not be requested") },
            )
        }

        compose.onNodeWithTag("backup_export_passphrase").performTextInput("correct-horse-12")
        compose.onNodeWithTag("backup_export_passphrase_confirm").performTextInput("correct-horse-12")
        compose.onNodeWithTag("backup_create_button").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("backup_error_state").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("backup_error_state").assertIsDisplayed()
    }

    @Test
    fun backupCreationShowsBusyStateAndDisablesDuplicateSubmission() {
        val gate = CompletableDeferred<String>()
        compose.setContent {
            FullAppBackupScreen(
                onCreateBackup = { gate.await() },
                onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                onRestoreBackup = { _, _ -> error("Restore must not be requested") },
            )
        }

        compose.onNodeWithTag("backup_export_passphrase").performTextInput("correct-horse-12")
        compose.onNodeWithTag("backup_export_passphrase_confirm").performTextInput("correct-horse-12")
        compose.onNodeWithTag("backup_create_button").performClick()
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithTag("backup_busy_state").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag("backup_busy_state").assertIsDisplayed()
        compose.onNodeWithTag("backup_create_button").assertIsNotEnabled()
    }

    @Test
    fun backupActionsRemainReachableInRtlAtLargeFontScale() {
        var renderedDirection: LayoutDirection? = null
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 1.8f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                TraderJournalTheme {
                    renderedDirection = LocalLayoutDirection.current
                    FullAppBackupScreen(
                        onCreateBackup = { "unused" },
                        onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                        onRestoreBackup = { _, _ -> error("Restore must not be requested") },
                    )
                }
            }
        }

        compose.onNodeWithTag("backup_screen_header").assertIsDisplayed()
        compose.onNodeWithTag("backup_export_passphrase").assertIsDisplayed()
        compose.onNodeWithTag("backup_select_file").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { org.junit.Assert.assertEquals(LayoutDirection.Rtl, renderedDirection) }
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
        compose.onNodeWithText("گذرواژه باید بین ۱۲ تا ۱۲۸ نویسه باشد.").fetchSemanticsNode()
    }
}
