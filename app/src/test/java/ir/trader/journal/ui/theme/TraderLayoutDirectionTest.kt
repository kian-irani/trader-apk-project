package ir.trader.journal.ui.theme

import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TraderLayoutDirectionTest {
    @Test
    fun persianAndOtherRtlLocalesResolveToRtl() {
        listOf("fa-IR", "ar-SA", "he-IL", "ur-PK").forEach { localeTag ->
            assertEquals(localeTag, LayoutDirection.Rtl, layoutDirectionForLocale(localeTag))
        }
    }

    @Test
    fun englishAndOtherLtrLocalesResolveToLtr() {
        listOf("en-US", "en-GB", "fr-FR", "de-DE").forEach { localeTag ->
            assertEquals(localeTag, LayoutDirection.Ltr, layoutDirectionForLocale(localeTag))
        }
    }
}
