package ir.trader.journal.domain.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class ReportNumberFormatterTest {
    @Test
    fun reportNumbersUsePersianDigitsAndStableSeparatorsInPersianLocale() {
        assertEquals("۱۲,۳۴۵", formatReportNumber(12_345L, "fa-IR"))
        assertEquals("۱۲,۳۴۵.۶۷", formatReportNumber(12_345.67, "fa-IR"))
        assertEquals("-۱,۲۳۴.۵", formatReportNumber(-1_234.5, "fa-IR"))
    }

    @Test
    fun reportNumbersKeepWesternDigitsInEnglishLocale() {
        assertEquals("12,345", formatReportNumber(12_345L, "en-US"))
        assertEquals("12,345.67", formatReportNumber(12_345.67, "en-US"))
    }
}
