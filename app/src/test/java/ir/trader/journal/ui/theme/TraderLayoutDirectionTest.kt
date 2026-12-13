package ir.trader.journal.ui.theme

import android.content.Context
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import ir.trader.journal.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TraderLayoutDirectionTest {
    @Test
    fun selectedAppLocaleControlsAndroidStringResources() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val base = context.resources.configuration

        val english = context.createConfigurationContext(configurationForLocale(base, "en-US"))
        val persian = context.createConfigurationContext(configurationForLocale(base, "fa-IR"))

        assertEquals("Today", english.getString(R.string.nav_today))
        assertEquals("امروز", persian.getString(R.string.nav_today))
    }

    @Test
    fun applyingAppLocalePreservesFontScaleAndWindowConfiguration() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val base = android.content.res.Configuration(context.resources.configuration).apply {
            fontScale = 1.5f
        }

        val localized = configurationForLocale(base, "en-US")

        assertEquals(1.5f, localized.fontScale, 0.0f)
        assertEquals(base.screenWidthDp, localized.screenWidthDp)
        assertEquals(base.screenHeightDp, localized.screenHeightDp)
    }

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
