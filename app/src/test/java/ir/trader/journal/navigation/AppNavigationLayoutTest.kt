package ir.trader.journal.ui.navigation

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNavigationLayoutTest {
    @Test
    fun compactWidthUsesBottomNavigation() {
        assertFalse(useAdaptiveNavigationRail(599))
    }

    @Test
    fun mediumAndExpandedWidthsUseNavigationRail() {
        assertTrue(useAdaptiveNavigationRail(600))
        assertTrue(useAdaptiveNavigationRail(840))
    }
}
