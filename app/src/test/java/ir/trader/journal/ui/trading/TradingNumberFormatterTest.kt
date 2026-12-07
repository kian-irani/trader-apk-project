package ir.trader.journal.ui.trading

import org.junit.Assert.assertEquals
import org.junit.Test

class TradingNumberFormatterTest {
    @Test fun financialValuesUseStableWesternDigitsAndDecimalPoint() {
        assertEquals("2,650.5", formatTradePrice(2650.5))
        assertEquals("-12.34", formatTradePrice(-12.34))
        assertEquals("1.2", formatTradePrice(1.20000))
    }

    @Test fun ratiosAndPercentagesUseConsistentPrecision() {
        assertEquals("2.00", formatTradeRatio(2.0))
        assertEquals("1.26", formatTradeRatio(1.256))
        assertEquals("57.1", formatTradePercent(57.142))
    }

    @Test fun nonFiniteValuesAreNeverRenderedAsNumbers() {
        assertEquals("—", formatTradePrice(Double.NaN))
        assertEquals("—", formatTradeRatio(Double.POSITIVE_INFINITY))
    }
}
