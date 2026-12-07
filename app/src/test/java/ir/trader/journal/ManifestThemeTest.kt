package ir.trader.journal

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ManifestThemeTest {
    @Test
    fun launcherUsesSplashThemeAndNoLegacyPlatformMaterialTheme() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertTrue(manifest.contains("android:theme=\"@style/Theme.Trader.Splash\""))
        assertTrue(manifest.contains("android:label=\"@string/app_name\""))
        assertFalse(
            Regex("@android:style/Theme\\.Material(?:\\.|\\s|\")")
                .containsMatchIn(manifest),
        )
    }
}
