package ir.trader.journal.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AppModuleRegistryTest {
    @Test
    fun defaultsAreKnownAndDependenciesAreResolved() {
        assertEquals(setOf("planner", "sleep", "trading"), AppModuleRegistry.defaults)
        assertEquals(setOf("trading", "journal"), AppModuleRegistry.resolveEnabled(setOf("journal")))
        assertEquals(
            setOf("planner", "trading", "reports"),
            AppModuleRegistry.resolveEnabled(setOf("reports")),
        )
    }

    @Test
    fun enablingAFeatureAddsOnlyItsActualDependenciesAndPreservesExistingModules() {
        assertEquals(
            setOf("sleep", "fitness", "personal", "planner", "trading", "reports"),
            AppModuleRegistry.enable(setOf("sleep", "fitness", "personal"), "reports"),
        )
    }

    @Test
    fun lifeWellnessAndPersonalModulesCanBeEnabledWithoutPlanner() {
        val independent = setOf("sleep", "habits", "fitness", "study", "personal")
        assertEquals(independent, AppModuleRegistry.resolveEnabled(independent))
    }

    @Test
    fun disablingPlannerPreservesIndependentLifeWellnessAndPersonalModules() {
        val all = AppModuleRegistry.resolveEnabled(AppModuleRegistry.ids)
        assertEquals(
            setOf("sleep", "habits", "fitness", "study", "personal", "trading", "journal"),
            AppModuleRegistry.disable(all, "planner"),
        )
    }

    @Test
    fun disablingTradingHidesOnlyTradingDependentsAndKeepsIndependentModules() {
        val all = AppModuleRegistry.resolveEnabled(AppModuleRegistry.ids)
        assertEquals(
            setOf("planner", "sleep", "habits", "fitness", "study", "personal"),
            AppModuleRegistry.disable(all, "trading"),
        )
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
    fun selectionChangesReportOnlyAutomaticallyEnabledPrerequisitesAndDisabledDependents() {
        val enablingReports = AppModuleRegistry.changeSelection(setOf("sleep"), "reports", enabled = true)
        assertEquals(
            setOf("sleep", "planner", "trading", "reports"),
            enablingReports.enabledModules,
        )
        assertEquals(setOf("planner", "trading"), enablingReports.enabledPrerequisiteIds)
        assertEquals(emptySet<String>(), enablingReports.disabledDependentIds)

        val disablingTrading = AppModuleRegistry.changeSelection(
            AppModuleRegistry.ids,
            "trading",
            enabled = false,
        )
        assertEquals(setOf("journal", "reports"), disablingTrading.disabledDependentIds)
        assertEquals(
            setOf("planner", "sleep", "habits", "fitness", "study", "personal"),
            disablingTrading.enabledModules,
        )
        assertEquals(emptySet<String>(), disablingTrading.enabledPrerequisiteIds)
    }

    @Test
    fun storedSelectionsDropUnknownIdsAndRestoreKnownPrerequisites() {
        assertEquals(
            setOf("sleep", "trading", "journal"),
            AppModuleRegistry.normalizeStored(setOf("sleep", "journal", "removed-module")),
        )
        assertEquals(emptySet<String>(), AppModuleRegistry.normalizeStored(setOf("removed-module")))
    }

    @Test
    fun appSettingsRejectUnregisteredModuleIds() {
        assertThrows(IllegalArgumentException::class.java) {
            AppSettings(enabledModules = setOf("future-module"))
        }
    }

    @Test
    fun everyRegisteredDependencyIsKnown() {
        assertEquals(AppModuleRegistry.ids, AppModuleRegistry.modules.map { it.id }.toSet())
        AppModuleRegistry.modules.forEach { module ->
            assertTrue(module.dependencies.all(AppModuleRegistry.ids::contains))
        }
    }
}
