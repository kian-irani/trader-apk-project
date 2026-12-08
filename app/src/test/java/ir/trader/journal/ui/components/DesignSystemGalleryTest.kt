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

        composeRule.onNodeWithText("کتابخانه طراحی").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("مانده حساب، ۱۲٬۵۰۰ USD").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("در حال بررسی").assertIsDisplayed()
        composeRule.onNodeWithText("معامله‌ای ثبت نشده است").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("نمونه کنترل غیرفعال").performScrollTo().assertIsDisplayed()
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
