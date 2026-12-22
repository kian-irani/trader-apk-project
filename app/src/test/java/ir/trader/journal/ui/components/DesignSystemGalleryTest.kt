package ir.trader.journal.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import ir.trader.journal.ui.theme.TraderJournalTheme
import ir.trader.journal.ui.theme.TraderPersianFontFamily
import ir.trader.journal.ui.theme.TraderTypography
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DesignSystemGalleryTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun galleryRendersSharedComponentsAndAccessibleStateSamples() {
        composeRule.setContent {
            TraderJournalTheme {
                DesignSystemGalleryScreen()
            }
        }

        composeRule.onNodeWithText("گالری سیستم طراحی").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("نمونه مانده حساب، — USD").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("در حال بررسی").assertIsDisplayed()
        composeRule.onNodeWithText("معامله‌ای ثبت نشده است").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("نمونه کنترل غیرفعال").performScrollTo().assertIsDisplayed()
    }


    @Test
    fun galleryRendersEnglishCopyAndAccessibleMetrics() {
        composeRule.setContent {
            TraderJournalTheme(localeTag = "en-US") {
                DesignSystemGalleryScreen()
            }
        }

        composeRule.onNodeWithText("Design system gallery").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Balance sample, — USD").assertIsDisplayed()
        composeRule.onNodeWithText("No trades recorded").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Disabled control sample").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun everyMaterialTypographyRoleUsesThePersianFontFamily() {
        val styles = listOf(
            TraderTypography.displayLarge,
            TraderTypography.displayMedium,
            TraderTypography.displaySmall,
            TraderTypography.headlineLarge,
            TraderTypography.headlineMedium,
            TraderTypography.headlineSmall,
            TraderTypography.titleLarge,
            TraderTypography.titleMedium,
            TraderTypography.titleSmall,
            TraderTypography.bodyLarge,
            TraderTypography.bodyMedium,
            TraderTypography.bodySmall,
            TraderTypography.labelLarge,
            TraderTypography.labelMedium,
            TraderTypography.labelSmall,
        )
        assertTrue(styles.all { it.fontFamily == TraderPersianFontFamily })
    }
}
