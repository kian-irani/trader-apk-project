package ir.trader.journal.domain.calendar

import org.junit.Assert.assertEquals
import org.junit.Test

class PersianDigitsTest {
    @Test
    fun convertsPersianAndArabicIndicDigitsToAscii() {
        assertEquals("1404/09/21 12:45", PersianDigits.toAscii("۱۴۰۴/۰۹/۲۱ ١٢:٤٥"))
    }

    @Test
    fun convertsAsciiDigitsToPersianAndPreservesOtherCharacters() {
        assertEquals("۱۲۳۴۵۶-AB", PersianDigits.toPersian("123456-AB"))
    }
}
