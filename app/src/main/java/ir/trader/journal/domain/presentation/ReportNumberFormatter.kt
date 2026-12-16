package ir.trader.journal.domain.presentation

import ir.trader.journal.domain.calendar.PersianDigits
import java.text.NumberFormat
import java.util.Locale

/** Formats report values with stable financial separators and locale-appropriate digits. */
internal fun formatReportNumber(value: Number, localeTag: String): String {
    val westernFormatted = NumberFormat.getNumberInstance(Locale.US).format(value)
    return if (Locale.forLanguageTag(localeTag).language == "fa") {
        PersianDigits.toPersian(westernFormatted)
    } else {
        westernFormatted
    }
}
