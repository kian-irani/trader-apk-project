package ir.trader.journal.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AppModuleRegistryTest {
    @Test
    fun defaultsAreKnownAndDependenciesAreResolved() {
        assertEquals(setOf("planner", "sleep", "trading"), AppModuleRegistry.defaults)
        assertEquals(
            setOf("planner", "trading", "journal"),
            AppModuleRegistry.resolveEnabled(setOf("journal")),
        )
    }

    @Test
    fun enablingAFeatureAddsAllDependenciesWithoutLosingExistingModules() {
        assertEquals(
            setOf("planner", "sleep", "trading", "journal", "reports"),
            AppModuleRegistry.enable(setOf("sleep"), "reports"),
        )
    }

    @Test
    fun disablingARequiredModuleHidesDependentsWithoutDeletingTheirData() {
        val current = setOf("planner", "sleep", "trading", "journal", "reports")
        assertEquals(setOf("planner", "sleep"), AppModuleRegistry.disable(current, "trading"))
    }

    @Test
    fun disablingIndependentModuleKeepsOtherFeaturesEnabled() {
        assertEquals(
            setOf("planner", "trading"),
            AppModuleRegistry.disable(setOf("planner", "sleep", "trading"), "sleep"),
        )
    }

    @Test
    fun unknownIdsAreRejectedRatherThanSilentlyPersisted() {
        assertThrows(IllegalArgumentException::class.java) {
            AppModuleRegistry.resolveEnabled(setOf("planner", "not-a-module"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            AppModuleRegistry.enable(emptySet(), "not-a-module")
        }
    }

    @Test
    fun everyRegisteredDependencyIsKnown() {
        assertEquals(AppModuleRegistry.ids, AppModuleRegistry.modules.map { it.id }.toSet())
        AppModuleRegistry.modules.forEach { module ->
            assertEquals(true, module.dependencies.all(AppModuleRegistry.ids::contains))
        }
    }
}
