package ir.trader.journal.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

class TraderColorContrastTest {
    @Test
    fun semanticTextPairsMeetWcagAaInEveryPalette() {
        listOf(
            "Light" to TraderLightPalette,
            "Dark" to TraderDarkPalette,
            "AMOLED" to TraderAmoledPalette,
        ).forEach { (name, palette) ->
            assertAa("$name primary", palette.onPrimary, palette.primary)
            assertAa("$name secondary", palette.onSecondary, palette.secondary)
            assertAa("$name tertiary", palette.onTertiary, palette.tertiary)
            assertAa("$name tertiary container", palette.onTertiaryContainer, palette.tertiaryContainer)
            assertAa("$name error", palette.onError, palette.error)
            assertAa("$name error container", palette.onErrorContainer, palette.errorContainer)
            assertAa("$name background", palette.onBackground, palette.background)
            assertAa("$name surface", palette.onSurface, palette.surface)
            assertAa("$name surface variant", palette.onSurfaceVariant, palette.surfaceVariant)
            assertAa("$name inverse surface", palette.inverseOnSurface, palette.inverseSurface)
        }
    }

    @Test
    fun amoledPaletteUsesTrueBlackForBackgroundAndSurface() {
        assertTrue(TraderAmoledPalette.background == Color.Black)
        assertTrue(TraderAmoledPalette.surface == Color.Black)
    }

    private fun assertAa(label: String, foreground: Color, background: Color) {
        val ratio = contrastRatio(foreground, background)
        assertTrue("$label contrast was $ratio:1; expected at least 4.5:1", ratio >= 4.5)
    }

    private fun contrastRatio(first: Color, second: Color): Double {
        val lighter = maxOf(relativeLuminance(first), relativeLuminance(second))
        val darker = minOf(relativeLuminance(first), relativeLuminance(second))
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun relativeLuminance(color: Color): Double {
        fun linearize(component: Float): Double {
            val value = component.toDouble()
            return if (value <= 0.04045) value / 12.92 else Math.pow((value + 0.055) / 1.055, 2.4)
        }

        return 0.2126 * linearize(color.red) +
            0.7152 * linearize(color.green) +
            0.0722 * linearize(color.blue)
    }
}
