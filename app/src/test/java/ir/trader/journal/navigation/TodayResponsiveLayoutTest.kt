package ir.trader.journal.ui.planner

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayResponsiveLayoutTest {
    @Test
    fun compactWidthUsesSingleColumnEntryCards() {
        assertFalse(useTodayExpandedEntryGrid(599))
    }

    @Test
    fun mediumAndExpandedWidthsUseEntryGrid() {
        assertTrue(useTodayExpandedEntryGrid(600))
        assertTrue(useTodayExpandedEntryGrid(840))
    }
}
