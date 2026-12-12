package ir.trader.journal.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.trader.journal.domain.model.PropFirmRiskProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.propFirmRiskProfilesDataStore by preferencesDataStore(name = "prop_firm_risk_profiles")
private val propFirmRiskProfilesKey = stringPreferencesKey("profiles_v3")

/** Stores manually entered local risk thresholds. No balance or broker state is read or inferred. */
class PropFirmRiskProfilesRepository(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.propFirmRiskProfilesDataStore)

    val profiles: Flow<List<PropFirmRiskProfile>> = dataStore.data.map { preferences ->
        decode(preferences[propFirmRiskProfilesKey].orEmpty())
    }

    suspend fun save(profile: PropFirmRiskProfile) {
        dataStore.edit { preferences ->
            val current = decode(preferences[propFirmRiskProfilesKey].orEmpty()).toMutableList()
            val index = current.indexOfFirst { it.id == profile.id }
            if (index >= 0) {
                current[index] = profile
            } else {
                require(current.size < PropFirmRiskProfile.MAX_PROFILES) { "Risk profile limit reached" }
                current.add(profile)
            }
            preferences[propFirmRiskProfilesKey] = current
                .sortedByDescending { it.updatedAtEpochMillis }
                .joinToString("\n") { encode(it) }
        }
    }

    suspend fun delete(profileId: String) {
        require(profileId.isNotBlank())
        dataStore.edit { preferences ->
            preferences[propFirmRiskProfilesKey] = decode(preferences[propFirmRiskProfilesKey].orEmpty())
                .filterNot { it.id == profileId }
                .joinToString("\n") { encode(it) }
        }
    }

    private fun encode(profile: PropFirmRiskProfile): String = listOf(
        profile.id,
        profile.name,
        profile.sourceLabel,
        profile.currencyCode.orEmpty(),
        profile.accountAlias.orEmpty(),
        profile.dailyLossLimit?.toString().orEmpty(),
        profile.weeklyLossLimit?.toString().orEmpty(),
        profile.maxTradesPerDay?.toString().orEmpty(),
        profile.cooldownMinutes?.toString().orEmpty(),
        profile.dailyDrawdownLimit?.toString().orEmpty(),
        profile.totalDrawdownLimit?.toString().orEmpty(),
        profile.updatedAtEpochMillis.toString(),
    ).joinToString("|") { escape(it) }

    private fun decode(serialized: String): List<PropFirmRiskProfile> {
        if (serialized.isBlank() || serialized.length > MAX_SERIALIZED_CHARS) return emptyList()
        return serialized.lineSequence().take(PropFirmRiskProfile.MAX_PROFILES).mapNotNull { line ->
            runCatching {
                val parts = line.split('|').map(::unescape)
                require(parts.size == 12)
                PropFirmRiskProfile(
                    id = parts[0],
                    name = parts[1],
                    sourceLabel = parts[2],
                    currencyCode = parts[3].takeIf(String::isNotBlank),
                    accountAlias = parts[4].takeIf(String::isNotBlank),
                    dailyLossLimit = parts[5].takeIf(String::isNotBlank)?.toDouble(),
                    weeklyLossLimit = parts[6].takeIf(String::isNotBlank)?.toDouble(),
                    maxTradesPerDay = parts[7].takeIf(String::isNotBlank)?.toInt(),
                    cooldownMinutes = parts[8].takeIf(String::isNotBlank)?.toInt(),
                    dailyDrawdownLimit = parts[9].takeIf(String::isNotBlank)?.toDouble(),
                    totalDrawdownLimit = parts[10].takeIf(String::isNotBlank)?.toDouble(),
                    updatedAtEpochMillis = parts[11].toLong(),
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

    private companion object {
        const val MAX_SERIALIZED_CHARS = 100_000
    }
}
