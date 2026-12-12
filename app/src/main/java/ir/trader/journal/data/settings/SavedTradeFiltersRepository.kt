package ir.trader.journal.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.model.TradeFilterCriteria
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.savedTradeFiltersDataStore by preferencesDataStore(name = "saved_trade_filters")
private val savedTradeFiltersKey = stringPreferencesKey("filters_v1")

class SavedTradeFiltersRepository(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.savedTradeFiltersDataStore)

    val filters: Flow<List<SavedTradeFilter>> = dataStore.data.map { preferences ->
        decode(preferences[savedTradeFiltersKey].orEmpty())
    }

    suspend fun save(filter: SavedTradeFilter) {
        dataStore.edit { preferences ->
            val current = decode(preferences[savedTradeFiltersKey].orEmpty()).toMutableList()
            val existingIndex = current.indexOfFirst { it.id == filter.id }
            if (existingIndex >= 0) {
                current[existingIndex] = filter
            } else {
                require(current.size < MAX_FILTERS) { "Saved filter limit reached" }
                current.add(filter)
            }
            preferences[savedTradeFiltersKey] = current
                .sortedByDescending { it.updatedAtEpochMillis }
                .joinToString("\n") { encode(it) }
        }
    }

    suspend fun delete(filterId: String) {
        require(filterId.isNotBlank())
        dataStore.edit { preferences ->
            val remaining = decode(preferences[savedTradeFiltersKey].orEmpty())
                .filterNot { it.id == filterId }
            preferences[savedTradeFiltersKey] = remaining.joinToString("\n") { encode(it) }
        }
    }

    private fun encode(filter: SavedTradeFilter): String = listOf(
        filter.id,
        filter.name,
        filter.criteria.query,
        filter.criteria.symbol,
        filter.criteria.accountAlias,
        filter.criteria.setupId.orEmpty(),
        filter.criteria.sessionId.orEmpty(),
        filter.criteria.fromEpochDay?.toString().orEmpty(),
        filter.criteria.toEpochDay?.toString().orEmpty(),
        filter.updatedAtEpochMillis.toString(),
    ).joinToString("|") { escape(it) }

    private fun decode(serialized: String): List<SavedTradeFilter> {
        if (serialized.isBlank() || serialized.length > MAX_SERIALIZED_CHARS) return emptyList()
        return serialized.lineSequence().take(MAX_FILTERS).mapNotNull { line ->
            runCatching {
                val parts = line.split('|').map(::unescape)
                require(parts.size == 10)
                SavedTradeFilter(
                    id = parts[0],
                    name = parts[1],
                    criteria = TradeFilterCriteria(
                        query = parts[2],
                        symbol = parts[3],
                        accountAlias = parts[4],
                        setupId = parts[5].takeIf(String::isNotBlank),
                        sessionId = parts[6].takeIf(String::isNotBlank),
                        fromEpochDay = parts[7].takeIf(String::isNotBlank)?.toLong(),
                        toEpochDay = parts[8].takeIf(String::isNotBlank)?.toLong(),
                    ),
                    updatedAtEpochMillis = parts[9].toLong(),
                )
            }.getOrNull()
        }.toList().distinctBy { it.id }
    }

    private fun escape(value: String): String = value
        .replace("%", "%25")
        .replace("|", "%7C")
        .replace("\r", "%0D")
        .replace("\n", "%0A")

    private fun unescape(value: String): String = value
        .replace("%0A", "\n")
        .replace("%0D", "\r")
        .replace("%7C", "|")
        .replace("%25", "%")

    companion object {
        const val MAX_FILTERS = 20
        private const val MAX_SERIALIZED_CHARS = 100_000
    }
}
