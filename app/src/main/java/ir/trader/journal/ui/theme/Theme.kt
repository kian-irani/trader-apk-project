package ir.trader.journal.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private fun TraderColorPalette.toDarkColorScheme() = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    secondary = secondary,
    onSecondary = onSecondary,
    background = background,
    onBackground = onBackground,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
)

private fun TraderColorPalette.toLightColorScheme() = lightColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    secondary = secondary,
    onSecondary = onSecondary,
    background = background,
    onBackground = onBackground,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
)

@Composable
fun TraderJournalTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit,
) {
    val colorScheme = when (themeMode) {
        "light" -> TraderLightPalette.toLightColorScheme()
        "amoled" -> TraderAmoledPalette.toDarkColorScheme()
        "dark" -> TraderDarkPalette.toDarkColorScheme()
        else -> if (isSystemInDarkTheme()) {
            TraderDarkPalette.toDarkColorScheme()
        } else {
            TraderLightPalette.toLightColorScheme()
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TraderTypography,
            content = content,
        )
    }
}
