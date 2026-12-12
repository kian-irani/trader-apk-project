package ir.trader.journal.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import ir.trader.journal.domain.model.AppModuleRegistry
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
    fun disablingPlannerKeepsIndependentLifeWellnessAndPersonalDestinationsAvailable() {
        val allEnabled = AppModuleRegistry.resolveEnabled(AppModuleRegistry.ids)
        val withoutPlanner = AppModuleRegistry.disable(allEnabled, "planner")

        assertTrue(AppDestination.TODAY.isAvailable(withoutPlanner))
        assertTrue(AppDestination.SETTINGS.isAvailable(withoutPlanner))
        assertFalse(AppDestination.PLANNER.isAvailable(withoutPlanner))
        assertFalse(AppDestination.CHECKLIST.isAvailable(withoutPlanner))
        assertTrue(AppDestination.LIFE.isAvailable(withoutPlanner))
        assertTrue(AppDestination.FITNESS.isAvailable(withoutPlanner))
        assertTrue(AppDestination.PERSONAL.isAvailable(withoutPlanner))
        assertFalse(AppDestination.REPORTS.isAvailable(withoutPlanner))
        assertTrue(AppDestination.TRADING.isAvailable(withoutPlanner))
    }

    @Test
    fun combinedDestinationsRemainAvailableForAnEnabledChildModule() {
        assertTrue(AppDestination.LIFE.isAvailable(AppModuleRegistry.resolveEnabled(setOf("habits"))))
        assertTrue(AppDestination.LIFE.isAvailable(AppModuleRegistry.resolveEnabled(setOf("sleep"))))
        assertTrue(AppDestination.FITNESS.isAvailable(AppModuleRegistry.resolveEnabled(setOf("study"))))
        assertTrue(AppDestination.FITNESS.isAvailable(AppModuleRegistry.resolveEnabled(setOf("fitness"))))
    }

    @Test
    fun welcomeTourRouteResolvesAndIsAlwaysAvailable() {
        assertEquals(AppDestination.WELCOME_TOUR, AppDestination.fromRoute("welcome-tour"))
        assertTrue(AppDestination.WELCOME_TOUR.isAvailable(emptySet()))
        assertFalse(AppDestination.WELCOME_TOUR in AppDestination.primary)
    }

    @Test
    fun unknownRouteFallsBackToToday() {
        assertEquals(AppDestination.TODAY, AppDestination.fromRoute("unknown"))
    }
}
