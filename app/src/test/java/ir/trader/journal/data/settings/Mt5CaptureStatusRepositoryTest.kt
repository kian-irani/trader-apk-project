package ir.trader.journal.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.toMutablePreferences
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Mt5CaptureStatusRepositoryTest {
    @Test
    fun warningIsPersistedAcrossRepositoryRecreationAndCanBeDismissed() = runBlocking {
        val directory = Files.createTempDirectory("mt5-capture-status").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dataStore = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "capture-status.preferences_pb") },
            )
            val repository = Mt5CaptureStatusRepository(dataStore)
            assertNull(repository.warning.first())

            repository.recordWarning(Mt5CaptureWarning.QUEUE_FULL)
            assertEquals(Mt5CaptureWarning.QUEUE_FULL, repository.warning.first())

            val recreatedRepository = Mt5CaptureStatusRepository(dataStore)
            assertEquals(Mt5CaptureWarning.QUEUE_FULL, recreatedRepository.warning.first())

            recreatedRepository.recordWarning(Mt5CaptureWarning.STORAGE_ERROR)
            assertEquals(Mt5CaptureWarning.STORAGE_ERROR, repository.warning.first())

            repository.clearWarning()
            assertNull(recreatedRepository.warning.first())
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }

    @Test
    fun unknownPersistedWarningCodeIsIgnoredSafely() = runBlocking {
        val directory = Files.createTempDirectory("mt5-capture-status-invalid").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dataStore = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "capture-status.preferences_pb") },
            )
            val repository = Mt5CaptureStatusRepository(dataStore)
            // Future warning values must not crash app startup on an older app version.
            dataStore.updateData { preferences ->
                preferences.toMutablePreferences().apply {
                    this[stringPreferencesKey("last_mt5_capture_warning")] =
                        "FUTURE_WARNING"
                }
            }

            assertNull(repository.warning.first())
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }
}
