package ir.trader.journal.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSettingsRepositoryTest {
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
