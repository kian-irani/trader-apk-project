package ir.trader.journal.domain.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersianTextNormalizerTest {
    @Test
    fun unifiesArabicLettersDigitsAndJoiners() {
        assertEquals("کتاب یک 123", PersianTextNormalizer.normalize("كتاب  يك ١٢٣"))
        assertEquals("می خواهم 45", PersianTextNormalizer.normalize("می‌ خواهم ۴۵"))
        assertEquals("میخواهم", PersianTextNormalizer.normalize("می‌خواهم"))
        assertEquals("ایران", PersianTextNormalizer.normalize("إیران"))
    }

    @Test
    fun stripsDiacriticsTatweelAndDirectionMarks() {
        assertEquals("محمد", PersianTextNormalizer.normalize("مُحَمّـد"))
        assertEquals("متن", PersianTextNormalizer.normalize("\u200Fم\u064Eت\u0652ن\u200E"))
    }

    @Test
    fun matchesEveryTokenAcrossFieldsIgnoringLetterAndDigitVariants() {
        assertTrue(PersianTextNormalizer.matches("طلا ۲۶۵۰", "خرید طلا", "قیمت 2650"))
        assertTrue(PersianTextNormalizer.matches("xauusd", "XAUUSD", null))
        assertFalse(PersianTextNormalizer.matches("نقره", "خرید طلا"))
        assertTrue(PersianTextNormalizer.matches("   ", "anything"))
    }
}
