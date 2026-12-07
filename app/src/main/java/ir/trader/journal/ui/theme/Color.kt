package ir.trader.journal.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Semantic Material 3 palette. Foreground roles are paired with the surface
 * roles they are intended to appear on and are covered by WCAG contrast tests.
 */
data class TraderColorPalette(
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
)

val TraderLightPalette = TraderColorPalette(
    primary = Color(0xFF006B60),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF356B63),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF17232D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF17232D),
    surfaceVariant = Color(0xFFE7EEF3),
    onSurfaceVariant = Color(0xFF52616D),
    outline = Color(0xFF71818D),
)

val TraderDarkPalette = TraderColorPalette(
    primary = Color(0xFF35C7B4),
    onPrimary = Color(0xFF09131F),
    secondary = Color(0xFF8AE0D4),
    onSecondary = Color(0xFF09131F),
    background = Color(0xFF09131F),
    onBackground = Color(0xFFEAF0F6),
    surface = Color(0xFF111E2B),
    onSurface = Color(0xFFEAF0F6),
    surfaceVariant = Color(0xFF1B2B3A),
    onSurfaceVariant = Color(0xFFB7C4D0),
    outline = Color(0xFF647789),
)

val TraderAmoledPalette = TraderColorPalette(
    primary = Color(0xFF46DCC7),
    onPrimary = Color(0xFF001B17),
    secondary = Color(0xFF83DCCF),
    onSecondary = Color(0xFF001B17),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF3F7FA),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF3F7FA),
    surfaceVariant = Color(0xFF080D12),
    onSurfaceVariant = Color(0xFFB8C7D2),
    outline = Color(0xFF40515E),
)

// Compatibility aliases for existing Native screens while they migrate to semantic roles.
val TealPrimary = TraderDarkPalette.primary
val TealSoft = TraderDarkPalette.secondary
val NavyBackground = TraderDarkPalette.background
val NavySurface = TraderDarkPalette.surface
val NavySurfaceVariant = TraderDarkPalette.surfaceVariant
val TextPrimary = TraderDarkPalette.onBackground
val TextSecondary = TraderDarkPalette.onSurfaceVariant
val BorderSubtle = TraderDarkPalette.outline
