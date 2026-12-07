package ir.trader.journal.ui.trading

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** Financial values always use stable LTR digits and a decimal point, independent of app locale. */
internal fun formatTradePrice(value: Double): String = formatTradeNumber(value, maxFractionDigits = 5, minFractionDigits = 0)

internal fun formatTradeRatio(value: Double): String = formatTradeNumber(value, maxFractionDigits = 2, minFractionDigits = 2)

internal fun formatTradePercent(value: Double): String = formatTradeNumber(value, maxFractionDigits = 1, minFractionDigits = 1)

private fun formatTradeNumber(value: Double, maxFractionDigits: Int, minFractionDigits: Int): String {
    if (!value.isFinite()) return "—"
    val formatter = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US)).apply {
        isGroupingUsed = true
        maximumFractionDigits = maxFractionDigits
        minimumFractionDigits = minFractionDigits
    }
    return formatter.format(value)
}
