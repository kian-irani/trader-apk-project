package ir.trader.journal.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Semantic Material 3 palette. Paired foreground/background roles are covered by
 * WCAG AA tests. These values are tokens, not ad-hoc screen-specific colors.
 */
data class TraderColorPalette(
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onSecondary: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    val inverseSurface: Color,
    val inverseOnSurface: Color,
    val inversePrimary: Color,
)

val TraderLightPalette = TraderColorPalette(
    primary = Color(0xFF006B60),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF356B63),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF4A5F8A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDCE5FF),
    onTertiaryContainer = Color(0xFF101F42),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5F7FA),
    onBackground = Color(0xFF17232D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF17232D),
    surfaceVariant = Color(0xFFE7EEF3),
    onSurfaceVariant = Color(0xFF52616D),
    outline = Color(0xFF71818D),
    outlineVariant = Color(0xFFC2CCD3),
    inverseSurface = Color(0xFF2D3135),
    inverseOnSurface = Color(0xFFF2F2F2),
    inversePrimary = Color(0xFF80D5C9),
)

val TraderDarkPalette = TraderColorPalette(
    primary = Color(0xFF35C7B4),
    onPrimary = Color(0xFF09131F),
    secondary = Color(0xFF8AE0D4),
    onSecondary = Color(0xFF09131F),
    tertiary = Color(0xFFB9C9FF),
    onTertiary = Color(0xFF1B2F55),
    tertiaryContainer = Color(0xFF30456B),
    onTertiaryContainer = Color(0xFFDCE5FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF09131F),
    onBackground = Color(0xFFEAF0F6),
    surface = Color(0xFF111E2B),
    onSurface = Color(0xFFEAF0F6),
    surfaceVariant = Color(0xFF1B2B3A),
    onSurfaceVariant = Color(0xFFB7C4D0),
    outline = Color(0xFF8496A7),
    outlineVariant = Color(0xFF40515E),
    inverseSurface = Color(0xFFEAF0F6),
    inverseOnSurface = Color(0xFF202B34),
    inversePrimary = Color(0xFF006B60),
)

val TraderAmoledPalette = TraderColorPalette(
    primary = Color(0xFF46DCC7),
    onPrimary = Color(0xFF001B17),
    secondary = Color(0xFF83DCCF),
    onSecondary = Color(0xFF001B17),
    tertiary = Color(0xFFB9C9FF),
    onTertiary = Color(0xFF1B2F55),
    tertiaryContainer = Color(0xFF263B62),
    onTertiaryContainer = Color(0xFFDCE5FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF3F7FA),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF3F7FA),
    surfaceVariant = Color(0xFF080D12),
    onSurfaceVariant = Color(0xFFB8C7D2),
    outline = Color(0xFF8797A4),
    outlineVariant = Color(0xFF40515E),
    inverseSurface = Color(0xFFF3F7FA),
    inverseOnSurface = Color(0xFF202830),
    inversePrimary = Color(0xFF006B60),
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
