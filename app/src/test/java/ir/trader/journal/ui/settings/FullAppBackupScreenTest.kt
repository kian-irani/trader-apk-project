package ir.trader.journal.ui.settings

import ir.trader.journal.ui.setContentWithActivityResultRegistryOwner

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.runtime.CompositionLocalProvider
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Locale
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
import androidx.compose.ui.test.assertTextEquals
import ir.trader.journal.domain.model.FullAppBackupRestorePreview
import java.time.Instant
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
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun usesSharedDesignSystemHeader() {
        setPersianContent {
            FullAppBackupScreen(
                onCreateBackup = { "unused" },
                onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                onRestoreBackup = { _, _ -> error("Restore must not be requested") },
            )
        }

        compose.onNodeWithTag("backup_screen_header").assertExists()
        compose.onNodeWithText("ساخت نسخه پشتیبان").assertIsDisplayed()
        compose.onNodeWithText("بازیابی از فایل").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun rejectsMismatchedExportPassphrasesBeforeStartingBackup() {
        setPersianContent {
            FullAppBackupScreen(
                onCreateBackup = { error("Backup must not start when passphrases differ") },
                onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                onRestoreBackup = { _, _ -> error("Restore must not be requested") },
            )
        }

        compose.onNodeWithTag("backup_export_passphrase").performTextInput("correct-horse-12")
        compose.onNodeWithTag("backup_export_passphrase_confirm").performTextInput("different-pass-12")
        compose.onNodeWithTag("backup_create_button").performScrollTo().performClick()
        compose.onNodeWithTag("backup_error_state").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("backup_error_state").assertContentDescriptionEquals("تکرار گذرواژه با گذرواژه اصلی یکسان نیست.")
    }

    @Test
    fun backupCreationFailureIsPresentedAsAnAccessibleErrorState() {
        setPersianContent {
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
        compose.onNodeWithTag("backup_error_state").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun backupCreationShowsBusyStateAndDisablesDuplicateSubmission() {
        val gate = CompletableDeferred<String>()
        setPersianContent {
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
        compose.onNodeWithTag("backup_busy_state").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("backup_create_button").assertIsNotEnabled()
    }

    @Test
    fun backupActionsRemainReachableInRtlAtLargeFontScale() {
        var renderedDirection: LayoutDirection? = null
        setPersianContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 1.8f),
                LocalLayoutDirection provides LayoutDirection.Rtl,
            ) {
                renderedDirection = LocalLayoutDirection.current
                FullAppBackupScreen(
                    onCreateBackup = { "unused" },
                    onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                    onRestoreBackup = { _, _ -> error("Restore must not be requested") },
                )
            }
        }

        compose.onNodeWithTag("backup_screen_header").assertIsDisplayed()
        compose.onNodeWithTag("backup_export_passphrase").assertIsDisplayed()
        compose.onNodeWithTag("backup_select_file").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { org.junit.Assert.assertEquals(LayoutDirection.Rtl, renderedDirection) }
    }

    @Test
    fun rejectsWeakExportPassphraseBeforeStartingBackup() {
        setPersianContent {
            FullAppBackupScreen(
                onCreateBackup = { error("Backup must not start with a weak passphrase") },
                onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                onRestoreBackup = { _, _ -> error("Restore must not be requested") },
            )
        }

        compose.onNodeWithTag("backup_create_button").performScrollTo().performClick()
        compose.onNodeWithTag("backup_error_state").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun backupScreenUsesEnglishResourcesForLabelsAndValidation() {
        compose.setContentWithActivityResultRegistryOwner {
            val configuration = Configuration(LocalConfiguration.current).apply {
                setLocale(Locale.forLanguageTag("en-US"))
            }
            TraderJournalTheme(localeTag = "en-US") {
                CompositionLocalProvider(LocalConfiguration provides configuration) {
                    FullAppBackupScreen(
                        onCreateBackup = { error("Backup must not start with a missing passphrase") },
                    onPreviewBackup = { _, _ -> error("Preview must not be requested") },
                        onRestoreBackup = { _, _ -> error("Restore must not be requested") },
                    )
                }
            }
        }

        compose.onNodeWithText("Backup and restore").assertIsDisplayed()
        compose.onNodeWithText("Create a backup").assertIsDisplayed()
        compose.onNodeWithText("Backup passphrase").assertIsDisplayed()
        compose.onNodeWithText("Confirm passphrase").assertIsDisplayed()
        compose.onNodeWithText("Restore from a file").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Select backup file").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("backup_create_button").performScrollTo().performClick()
        compose.onNodeWithTag("backup_error_state").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun backupPreviewFormatsTimestampAndCountsForEnglishLocale() {
        setBackupPreviewContent("en-US")

        compose.onNodeWithText("Backup schema version 12").assertIsDisplayed()
        compose.onNodeWithText("Export timestamp: 2026/01/05 07:05").assertIsDisplayed()
        compose.onNodeWithTag("backup_table_count_planner_tasks").assertTextEquals("12")
        compose.onNodeWithText("Reminders: 7 • Reminder history: 3").assertIsDisplayed()
    }

    @Test
    fun backupPreviewFormatsTimestampAndCountsForPersianLocale() {
        setBackupPreviewContent("fa-IR")

        compose.onNodeWithText("پیش‌نمایش نسخه 12").assertIsDisplayed()
        compose.onNodeWithText("زمان خروجی: ۱۴۰۴/۱۰/۱۵ ۰۷:۰۵").assertIsDisplayed()
        compose.onNodeWithTag("backup_table_count_planner_tasks").assertTextEquals("۱۲")
        compose.onNodeWithText("یادآورها: ۷ • تاریخچه یادآورها: ۳").assertIsDisplayed()
    }

    private fun setBackupPreviewContent(localeTag: String) {
        val preview = FullAppBackupRestorePreview(
            schemaVersion = 12,
            exportedAtEpochMillis = Instant.parse("2026-01-05T07:05:00Z").toEpochMilli(),
            roomTableCounts = mapOf("planner_tasks" to 12),
            reminderCount = 7,
            reminderLogCount = 3,
        )
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme(localeTag = localeTag) {
                FullAppBackupPreviewSummary(preview, localeTag, "UTC")
            }
        }
    }

    private fun setPersianContent(content: @Composable () -> Unit) {
        compose.setContentWithActivityResultRegistryOwner {
            TraderJournalTheme(localeTag = "fa-IR") {
                val configuration = Configuration(LocalConfiguration.current).apply {
                    setLocale(Locale.forLanguageTag("fa-IR"))
                }
                CompositionLocalProvider(LocalConfiguration provides configuration) {
                    content()
                }
            }
        }
    }

}
