package ir.trader.journal.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ir.trader.journal.R

/** Single source of truth for Persian UI typography across every Material 3 text role. */
val TraderPersianFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
)

/** Use for explicitly Latin/numeric labels; Persian UI text uses [TraderPersianFontFamily]. */
val TraderLatinFontFamily = FontFamily(
    Font(R.font.inter_variable, FontWeight.Normal),
)

private fun traderTextStyle(
    size: Int,
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
) = TextStyle(
    fontFamily = TraderPersianFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

val TraderTypography = Typography(
    displayLarge = traderTextStyle(36, 52, FontWeight.Bold),
    displayMedium = traderTextStyle(32, 46, FontWeight.Bold),
    displaySmall = traderTextStyle(28, 40, FontWeight.Bold),
    headlineLarge = traderTextStyle(26, 38, FontWeight.Bold),
    headlineMedium = traderTextStyle(24, 36, FontWeight.Bold),
    headlineSmall = traderTextStyle(22, 34, FontWeight.SemiBold),
    titleLarge = traderTextStyle(20, 32, FontWeight.SemiBold),
    titleMedium = traderTextStyle(16, 28, FontWeight.Medium),
    titleSmall = traderTextStyle(14, 24, FontWeight.Medium),
    bodyLarge = traderTextStyle(16, 30),
    bodyMedium = traderTextStyle(14, 26),
    bodySmall = traderTextStyle(12, 22),
    labelLarge = traderTextStyle(13, 22, FontWeight.Medium),
    labelMedium = traderTextStyle(12, 20, FontWeight.Medium),
    labelSmall = traderTextStyle(11, 18, FontWeight.Medium),
)
