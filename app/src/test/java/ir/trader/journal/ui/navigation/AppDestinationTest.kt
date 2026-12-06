package ir.trader.journal.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AppDestinationTest {
    @Test
    fun primaryRoutesAreUnique() {
        val routes = AppDestination.primary.map { it.route }
        assertEquals(routes.size, routes.toSet().size)
    }

    @Test
    fun everyDestinationHasLabelAndRoute() {
        AppDestination.entries.forEach { destination ->
            assertFalse(destination.label.isBlank())
            assertFalse(destination.route.isBlank())
        }
    }

    @Test
    fun unknownRouteFallsBackToToday() {
        assertEquals(AppDestination.TODAY, AppDestination.fromRoute("unknown"))
    }
}
