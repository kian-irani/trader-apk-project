package ir.trader.journal;

import org.junit.Test;
import static org.junit.Assert.*;

public class NativeNumberParserTest {
    @Test public void parsesPersianDigitsAndDecimalSeparator() {
        assertEquals(123.45, NativeNumberParser.parse("۱۲۳٫۴۵"), 0.000001);
    }

    @Test public void parsesArabicIndicDigitsAndDecimalSeparator() {
        assertEquals(12.5, NativeNumberParser.parse("١٢٫٥"), 0.000001);
    }

    @Test public void removesArabicThousandsSeparatorAndWhitespace() {
        assertEquals(1234.5, NativeNumberParser.parse("۱٬۲۳۴٫۵"), 0.000001);
        assertEquals(12.5, NativeNumberParser.parse(" ۱۲٫۵ "), 0.000001);
    }

    @Test public void normalizesUnicodeMinusAndPreservesNegativeResultR() {
        assertEquals(-1.5, NativeNumberParser.parse("−۱٫۵"), 0.000001);
    }

    @Test public void keepsAsciiInputCompatible() {
        assertEquals(0.01, NativeNumberParser.parse("0.01"), 0.000001);
    }

    @Test public void optionalBlankUsesDefaultSentinel() {
        assertEquals(0d, NativeNumberParser.parseOptionalNonNegative("   "), 0d);
    }

    @Test public void optionalFieldRejectsNegativeAndMalformedValues() {
        assertNull(NativeNumberParser.parseOptionalNonNegative("−۱"));
        assertNull(NativeNumberParser.parseOptionalNonNegative("۱۲٫x"));
        assertNull(NativeNumberParser.parse("۱e999"));
    }

    @Test public void rejectsBlankAndNonFiniteValues() {
        assertNull(NativeNumberParser.parse(""));
        assertNull(NativeNumberParser.parse("NaN"));
        assertNull(NativeNumberParser.parse("Infinity"));
    }
}
