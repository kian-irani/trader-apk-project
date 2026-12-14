package ir.trader.journal.ui.theme

import android.content.res.Configuration
import android.os.LocaleList
import android.text.TextUtils
import android.view.View
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import java.util.Locale

val LocalReduceMotionEnabled = staticCompositionLocalOf { false }

internal fun layoutDirectionForLocale(localeTag: String): LayoutDirection {
    val locale = Locale.forLanguageTag(localeTag)
    return if (TextUtils.getLayoutDirectionFromLocale(locale) == View.LAYOUT_DIRECTION_RTL) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }
}

internal fun configurationForLocale(
    configuration: Configuration,
    localeTag: String,
): Configuration = Configuration(configuration).apply {
    setLocales(LocaleList.forLanguageTags(localeTag.ifBlank { "en-US" }))
}

private fun TraderColorPalette.toDarkColorScheme() = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    secondary = secondary,
    onSecondary = onSecondary,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    background = background,
    onBackground = onBackground,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
    outlineVariant = outlineVariant,
    inverseSurface = inverseSurface,
    inverseOnSurface = inverseOnSurface,
    inversePrimary = inversePrimary,
)

private fun TraderColorPalette.toLightColorScheme() = lightColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    secondary = secondary,
    onSecondary = onSecondary,
    tertiary = tertiary,
    onTertiary = onTertiary,
    tertiaryContainer = tertiaryContainer,
    onTertiaryContainer = onTertiaryContainer,
    error = error,
    onError = onError,
    errorContainer = errorContainer,
    onErrorContainer = onErrorContainer,
    background = background,
    onBackground = onBackground,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariant,
    outline = outline,
    outlineVariant = outlineVariant,
    inverseSurface = inverseSurface,
    inverseOnSurface = inverseOnSurface,
    inversePrimary = inversePrimary,
)

val TraderShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
)

@Composable
fun TraderJournalTheme(
    themeMode: String = "system",
    localeTag: String = "fa-IR",
    reduceMotionEnabled: Boolean = false,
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

    val context = LocalContext.current
    val baseConfiguration = LocalConfiguration.current
    val localizedConfiguration = remember(context, baseConfiguration, localeTag) {
        configurationForLocale(baseConfiguration, localeTag)
    }
    val localizedContext = remember(context, localizedConfiguration) {
        context.createConfigurationContext(localizedConfiguration)
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfiguration,
        LocalLayoutDirection provides layoutDirectionForLocale(localeTag),
        LocalReduceMotionEnabled provides reduceMotionEnabled,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TraderTypography,
            shapes = TraderShapes,
            content = content,
        )
    }
}
