package ir.trader.journal.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mt5CaptureStatusDataStore by preferencesDataStore(name = "mt5_capture_status")

/**
 * Persists only a small warning code, never notification text or parsed trade details.
 * It uses a separate DataStore so an inbox/Room write failure can still be surfaced in the UI.
 */
class Mt5CaptureStatusRepository(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.mt5CaptureStatusDataStore)

    val warning: Flow<Mt5CaptureWarning?> = dataStore.data.map { preferences ->
        preferences[warningKey]?.let { stored ->
            Mt5CaptureWarning.entries.firstOrNull { it.name == stored }
        }
    }

    suspend fun recordWarning(warning: Mt5CaptureWarning) {
        dataStore.edit { preferences -> preferences[warningKey] = warning.name }
    }

    suspend fun clearWarning() {
        dataStore.edit { preferences -> preferences.remove(warningKey) }
    }

    private companion object {
        val warningKey = stringPreferencesKey("last_mt5_capture_warning")
    }
}
