package ir.trader.journal.navigation

import ir.trader.journal.ui.trading.useTradingExpandedStatGrid
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TradingResponsiveLayoutTest {
    @Test
    fun compactWidthUsesTwoColumnStatRows() {
        assertFalse(useTradingExpandedStatGrid(599))
    }

    @Test
    fun mediumAndExpandedWidthsUseFourColumnGrid() {
        assertTrue(useTradingExpandedStatGrid(600))
        assertTrue(useTradingExpandedStatGrid(840))
    }
}
