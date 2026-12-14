package ir.trader.journal.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.PlannerTimeWindow
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSettingsRepositoryTest {
    @Test
    fun settingsDefaultsUseTheSingleModuleRegistrySource() = runBlocking {
        withRepository { repository ->
            assertEquals(AppModuleRegistry.defaults, repository.settings.first().enabledModules)
        }
    }

    @Test
    fun staleStoredModuleIdsAreNormalizedWithoutLosingKnownSelections() = runBlocking {
        val directory = Files.createTempDirectory("app-settings-stale-modules").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dataStore = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "settings.preferences_pb") },
            )
            val storedModulesKey = stringSetPreferencesKey("enabled_modules")
            dataStore.edit {
                it[storedModulesKey] = setOf("sleep", "journal", "removed-module")
            }

            val repository = AppSettingsRepository(dataStore)
            val normalized = setOf("sleep", "trading", "journal")
            assertEquals(normalized, repository.settings.first().enabledModules)

            repository.update { it.copy(localeTag = "en-US") }

            assertEquals(normalized, dataStore.data.first()[storedModulesKey])
            assertEquals(normalized, repository.settings.first().enabledModules)
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }

    @Test
    fun reducedMotionPreferenceDefaultsOffAndPersistsAcrossUpdates() = runBlocking {
        withRepository { repository ->
            assertFalse(repository.settings.first().reduceMotion)

            repository.update { it.copy(reduceMotion = true) }
            assertTrue(repository.settings.first().reduceMotion)

            repository.update { it.copy(reduceMotion = false) }
            assertFalse(repository.settings.first().reduceMotion)
        }
    }

    @Test
    fun reducedMotionPreferenceDefaultsOffAndPersistsAcrossUpdates() = runBlocking {
        withRepository { repository ->
            assertFalse(repository.settings.first().reduceMotion)

            repository.update { it.copy(reduceMotion = true) }
            assertTrue(repository.settings.first().reduceMotion)

            repository.update { it.copy(reduceMotion = false) }
            assertFalse(repository.settings.first().reduceMotion)
        }
    }

    @Test
    fun settingsUpdatesExpandModuleDependenciesBeforePersistence() = runBlocking {
        withRepository { repository ->
            repository.update { it.copy(enabledModules = setOf("reports")) }

            assertEquals(
                setOf("planner", "trading", "reports"),
                repository.settings.first().enabledModules,
            )
        }
    }


    @Test
    fun settingsCanPersistIndependentLifeWellnessAndPersonalModulesWithoutPlanner() = runBlocking {
        withRepository { repository ->
            val independent = setOf("sleep", "habits", "fitness", "study", "personal")
            repository.update { it.copy(enabledModules = independent) }
            assertEquals(independent, repository.settings.first().enabledModules)
        }
    }

    @Test
    fun unknownModuleUpdateIsRejectedWithoutPartiallyChangingSettings() = runBlocking {
        withRepository { repository ->
            val before = repository.settings.first()
            var rejected = false
            try {
                repository.update {
                    it.copy(
                        localeTag = "en-US",
                        enabledModules = setOf("not-a-registered-module"),
                    )
                }
            } catch (_: IllegalArgumentException) {
                rejected = true
            }

            assertTrue(rejected)
            assertEquals(before, repository.settings.first())
        }
    }

    @Test
    fun onboardingProfileAndRoutinePreferencesPersistAndUpdateAtomically() = runBlocking {
        withRepository { repository ->
            repository.update {
                it.copy(
                    hasCompletedOnboarding = true,
                    displayName = "Trader",
                    wakeTimeLocal = "06:45",
                    sleepTimeLocal = "23:15",
                    trainingDaysMask = 85,
                    selectedPlannerTemplateId = "builtin:practice",
                    tradingWindows = listOf(
                        PlannerTimeWindow(
                            id = "user-window-1",
                            label = "پنجره معاملاتی ۱",
                            daysMask = 127,
                            startMinuteOfDay = 600,
                            durationMinutes = 180,
                        ),
                    ),
                )
            }
            val saved = repository.settings.first()
            assertTrue(saved.hasCompletedOnboarding)
            assertEquals("Trader", saved.displayName)
            assertEquals("06:45", saved.wakeTimeLocal)
            assertEquals("23:15", saved.sleepTimeLocal)
            assertEquals(85, saved.trainingDaysMask)
            assertEquals("builtin:practice", saved.selectedPlannerTemplateId)
            assertEquals(1, saved.tradingWindows.size)
            assertEquals(600, saved.tradingWindows.single().startMinuteOfDay)
        }
    }

    @Test
    fun invalidRoutineSettingsAreRejectedWithoutWriting() = runBlocking {
        withRepository { repository ->
            val before = repository.settings.first()
            var rejected = false
            try {
                repository.update { it.copy(wakeTimeLocal = "25:70") }
            } catch (_: IllegalArgumentException) {
                rejected = true
            }
            assertTrue(rejected)
            assertEquals(before, repository.settings.first())
        }
    }

    @Test
    fun autoJournalConsentDefaultsToOff() = runBlocking {
        withRepository { repository ->
            assertFalse(repository.settings.first().autoJournalEnabled)
        }
    }

    @Test
    fun autoJournalConsentSurvivesRepositoryRecreationAndCanBeRevoked() = runBlocking {
        val directory = Files.createTempDirectory("app-settings-consent").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dataStore = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "settings.preferences_pb") },
            )
            val firstRepository = AppSettingsRepository(dataStore)
            firstRepository.update { it.copy(autoJournalEnabled = true) }
            assertTrue(firstRepository.settings.first().autoJournalEnabled)

            // Recreate the repository around the same application-scoped DataStore instance.
            // DataStore enforces one active instance per file; process restart is device QA.
            val recreatedRepository = AppSettingsRepository(dataStore)
            assertTrue(recreatedRepository.settings.first().autoJournalEnabled)

            recreatedRepository.update { it.copy(autoJournalEnabled = false) }
            val afterRevocation = AppSettingsRepository(dataStore)
            assertFalse(afterRevocation.settings.first().autoJournalEnabled)
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }

    private suspend fun withRepository(block: suspend (AppSettingsRepository) -> Unit) {
        val directory = Files.createTempDirectory("app-settings-default").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val repository = AppSettingsRepository(
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = { File(directory, "settings.preferences_pb") },
                ),
            )
            block(repository)
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }
}
