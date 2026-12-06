package ir.trader.journal.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val TraderDarkColors = darkColorScheme(
    primary = TealPrimary,
    onPrimary = NavyBackground,
    secondary = TealSoft,
    background = NavyBackground,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
)

private val TraderLightColors = lightColorScheme(
    primary = Color(0xFF006B60),
    onPrimary = Color.White,
    secondary = Color(0xFF356B63),
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF17232D),
    surface = Color.White,
    onSurface = Color(0xFF17232D),
    surfaceVariant = Color(0xFFE7EEF3),
    onSurfaceVariant = Color(0xFF52616D),
    outline = Color(0xFF8A9AA6),
)

@Composable
fun TraderJournalTheme(
    themeMode: String = "system",
    content: @Composable () -> Unit,
) {
    val useDarkTheme = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = if (useDarkTheme) TraderDarkColors else TraderLightColors,
            typography = TraderTypography,
            content = content,
        )
    }
}
