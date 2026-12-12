package ir.trader.journal.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.OnboardingProfile
import ir.trader.journal.domain.model.TradingSessionWindow
import ir.trader.journal.domain.model.defaultTradingSessionWindows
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


    @Test
    fun onboardingProfileDefaultsUseRoutineAndTradingWindowPreset() = runBlocking {
        withRepository { repository ->
            val profile = repository.onboardingProfile.first()
            assertEquals(450, profile.wakeMinuteOfDay)
            assertEquals(0, profile.sleepMinuteOfDay)
            assertEquals(40, profile.trainingDurationMinutes)
            assertEquals("home", profile.trainingLocation)
            assertEquals(defaultTradingSessionWindows(), profile.tradingWindows)
            assertEquals("builtin:trading-day", profile.selectedPlannerTemplateId)
            assertEquals(0, profile.lastCompletedStep)
        }
    }

    @Test
    fun onboardingProfilePersistsTypedRoutineAndTradingWindows() = runBlocking {
        val directory = Files.createTempDirectory("onboarding-profile").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dataStore = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "settings.preferences_pb") },
            )
            val repository = AppSettingsRepository(dataStore)
            val customWindows = listOf(
                TradingSessionWindow("london", "London", 630, 780, true),
                TradingSessionWindow("ny", "New York", 900, 1020, false),
            )
            repository.updateOnboardingProfile {
                it.copy(
                    wakeMinuteOfDay = 465,
                    sleepMinuteOfDay = 30,
                    trainingDaysMask = 31,
                    trainingDurationMinutes = 60,
                    trainingLocation = "gym",
                    tradingWindows = customWindows,
                    selectedPlannerTemplateId = "builtin:practice",
                    welcomeTourCompleted = true,
                    lastCompletedStep = 4,
                )
            }

            val recreated = AppSettingsRepository(dataStore).onboardingProfile.first()
            assertEquals(465, recreated.wakeMinuteOfDay)
            assertEquals(30, recreated.sleepMinuteOfDay)
            assertEquals(31, recreated.trainingDaysMask)
            assertEquals(60, recreated.trainingDurationMinutes)
            assertEquals("gym", recreated.trainingLocation)
            assertEquals(customWindows, recreated.tradingWindows)
            assertEquals("builtin:practice", recreated.selectedPlannerTemplateId)
            assertTrue(recreated.welcomeTourCompleted)
            assertEquals(4, recreated.lastCompletedStep)
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }

    @Test
    fun invalidOnboardingProfileIsRejectedWithoutPartialPreferenceWrites() = runBlocking {
        withRepository { repository ->
            val before = repository.onboardingProfile.first()
            var rejected = false
            try {
                repository.updateOnboardingProfile { it.copy(wakeMinuteOfDay = 1_500) }
            } catch (_: IllegalArgumentException) {
                rejected = true
            }

            assertTrue(rejected)
            assertEquals(before, repository.onboardingProfile.first())
        }
    }


    @Test
    fun overlappingEnabledSessionWindowsAreRejectedWithoutChangingSavedProfile() = runBlocking {
        withRepository { repository ->
            val before = repository.onboardingProfile.first()
            var rejected = false
            try {
                repository.updateOnboardingProfile {
                    it.copy(
                        tradingWindows = listOf(
                            TradingSessionWindow("session-a", "A", 600, 780),
                            TradingSessionWindow("session-b", "B", 750, 900),
                        ),
                    )
                }
            } catch (_: IllegalArgumentException) {
                rejected = true
            }

            assertTrue(rejected)
            assertEquals(before, repository.onboardingProfile.first())
        }
    }


    @Test
    fun completeOnboardingWritesSettingsAndProfileTogether() = runBlocking {
        withRepository { repository ->
            val settingsDraft = AppSettings(
                hasCompletedOnboarding = true,
                timezoneId = "Asia/Tehran",
                localeTag = "fa-IR",
                primarySymbol = "XAUUSD",
                brokerUtcOffsetHours = 2,
            )
            val profile = OnboardingProfile(
                wakeMinuteOfDay = 465,
                sleepMinuteOfDay = 30,
                trainingDaysMask = 31,
                trainingDurationMinutes = 60,
                trainingLocation = "gym",
                tradingWindows = listOf(TradingSessionWindow("london", "London", 630, 780)),
                selectedPlannerTemplateId = "builtin:practice",
                welcomeTourCompleted = true,
                lastCompletedStep = 4,
            )

            repository.completeOnboarding(settingsDraft, profile)

            assertEquals("Asia/Tehran", repository.settings.first().timezoneId)
            assertEquals("XAUUSD", repository.settings.first().primarySymbol)
            assertEquals(2, repository.settings.first().brokerUtcOffsetHours)
            assertTrue(repository.settings.first().hasCompletedOnboarding)
            assertEquals(profile, repository.onboardingProfile.first())
        }
    }

    @Test
    fun resetPreferencesRestoresSettingsAndProfileWithoutClearingUserDataRepositories() = runBlocking {
        withRepository { repository ->
            repository.update { it.copy(localeTag = "en-US", timezoneId = "Europe/Berlin", autoJournalEnabled = true) }
            repository.updateOnboardingProfile { it.copy(wakeMinuteOfDay = 500, selectedPlannerTemplateId = "builtin:rest") }

            repository.resetPreferences()

            val settings = repository.settings.first()
            val profile = repository.onboardingProfile.first()
            assertTrue(settings.hasCompletedOnboarding)
            assertEquals(AppModuleRegistry.defaults, settings.enabledModules)
            assertFalse(settings.autoJournalEnabled)
            assertEquals("Asia/Tehran", settings.timezoneId)
            assertEquals(OnboardingProfile(), profile)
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
