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
            assertTrue(destination.labelRes != 0)
            assertFalse(destination.route.isBlank())
        }
    }

    @Test
    fun everyPrimaryDestinationUsesADistinctVectorIcon() {
        val icons = AppDestination.primary.map { it.icon }
        assertEquals(icons.size, icons.toSet().size)
        icons.forEach { icon ->
            assertTrue(icon.defaultWidth.value > 0f)
            assertTrue(icon.defaultHeight.value > 0f)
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
    fun everyModuleEnablesOnlyItsSupportedDestinationsAndRequiredPrerequisites() {
        val alwaysAvailable = setOf(
            AppDestination.ONBOARDING,
            AppDestination.WELCOME_TOUR,
            AppDestination.TODAY,
            AppDestination.SETTINGS,
            AppDestination.BACKUP,
        )
        val destinationsByModule = mapOf(
            "planner" to setOf(AppDestination.PLANNER, AppDestination.CHECKLIST, AppDestination.LIFE),
            "sleep" to setOf(AppDestination.LIFE),
            "habits" to setOf(AppDestination.LIFE),
            "fitness" to setOf(AppDestination.FITNESS),
            "study" to setOf(AppDestination.FITNESS),
            "personal" to setOf(AppDestination.PERSONAL),
            "trading" to setOf(AppDestination.TRADING),
            "journal" to setOf(AppDestination.TRADING),
            "reports" to setOf(
                AppDestination.PLANNER,
                AppDestination.CHECKLIST,
                AppDestination.LIFE,
                AppDestination.TRADING,
                AppDestination.REPORTS,
            ),
        )

        destinationsByModule.forEach { (moduleId, expectedDestinations) ->
            val enabled = AppModuleRegistry.resolveEnabled(setOf(moduleId))
            val actual = AppDestination.entries.filterTo(linkedSetOf()) { it.isAvailable(enabled) }
            assertEquals("$moduleId destination availability", alwaysAvailable + expectedDestinations, actual)
        }
    }

    @Test
    fun welcomeTourRouteResolvesAndIsAlwaysAvailable() {
        assertEquals(AppDestination.WELCOME_TOUR, AppDestination.fromRoute("welcome-tour"))
        assertTrue(AppDestination.WELCOME_TOUR.isAvailable(emptySet()))
        assertFalse(AppDestination.WELCOME_TOUR in AppDestination.primary)
    }

    @Test
    fun everyDestinationRouteRoundTripsWithoutChangingItsIdentity() {
        AppDestination.entries.forEach { destination ->
            assertEquals(destination, AppDestination.fromRoute(destination.route))
        }
    }

    @Test
    fun unknownRouteFallsBackToToday() {
        assertEquals(AppDestination.TODAY, AppDestination.fromRoute("unknown"))
    }
}
