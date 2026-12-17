package ir.trader.journal.domain.presentation

import ir.trader.journal.domain.calendar.PersianDigits
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** Formats report values with stable financial separators and locale-appropriate digits. */
internal fun formatReportNumber(value: Number, localeTag: String): String {
    val westernFormatted = NumberFormat.getNumberInstance(Locale.US).format(value)
    return localizeReportDigits(westernFormatted, localeTag)
}

/** Formats stored minor currency units without changing the amount's precision. */
internal fun formatCurrencyMinorAmount(amountMinor: Long, currencyCode: String, localeTag: String): String {
    val fractionDigits = try {
        Currency.getInstance(currencyCode.trim().uppercase(Locale.ROOT)).defaultFractionDigits.coerceAtLeast(0)
    } catch (_: IllegalArgumentException) {
        return formatReportNumber(amountMinor, localeTag)
    }
    val amount = BigDecimal.valueOf(amountMinor, fractionDigits).stripTrailingZeros()
    val westernFormatted = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = fractionDigits
        minimumFractionDigits = 0
    }.format(amount)
    return localizeReportDigits(westernFormatted, localeTag)
}

private fun localizeReportDigits(value: String, localeTag: String): String =
    if (Locale.forLanguageTag(localeTag).language == "fa") PersianDigits.toPersian(value) else value
