package ir.trader.journal.navigation

import ir.trader.journal.ui.trading.useTradingExpandedStatGrid
import ir.trader.journal.ui.trading.useTradingExpandedTwoPane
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

    @Test
    fun onlyExpandedWidthUsesTwoPaneTradingLayout() {
        assertFalse(useTradingExpandedTwoPane(600))
        assertFalse(useTradingExpandedTwoPane(839))
        assertTrue(useTradingExpandedTwoPane(840))
        assertTrue(useTradingExpandedTwoPane(1200))
    }
}
