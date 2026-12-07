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

private val TraderAmoledColors = darkColorScheme(
    primary = TealPrimary,
    onPrimary = Color(0xFF001F1B),
    secondary = TealSoft,
    background = Color.Black,
    onBackground = Color(0xFFF2F5F7),
    surface = Color(0xFF050505),
    onSurface = Color(0xFFF2F5F7),
    surfaceVariant = Color(0xFF121212),
    onSurfaceVariant = Color(0xFFB8C5CC),
    outline = Color(0xFF34434B),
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
    val colorScheme = when (themeMode) {
        "amoled" -> TraderAmoledColors
        "dark" -> TraderDarkColors
        "light" -> TraderLightColors
        else -> if (isSystemInDarkTheme()) TraderDarkColors else TraderLightColors
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TraderTypography,
            content = content,
        )
    }
}
