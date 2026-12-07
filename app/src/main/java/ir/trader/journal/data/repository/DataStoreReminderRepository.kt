package ir.trader.journal.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.ReminderLog
import ir.trader.journal.domain.model.ReminderOutcome
import ir.trader.journal.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.nativeReminderStore by preferencesDataStore(name = "native-reminders")

class DataStoreReminderRepository internal constructor(
    private val store: DataStore<Preferences>,
) : ReminderRepository {
    constructor(context: Context) : this(context.applicationContext.nativeReminderStore)
    private val remindersKey = stringPreferencesKey("reminders_json")
    private val logsKey = stringPreferencesKey("reminder_logs_json")

    override fun observeReminders(): Flow<List<Reminder>> =
        store.data.map { decodeReminders(it[remindersKey].orEmpty()) }

    override fun observeLogs(): Flow<List<ReminderLog>> =
        store.data.map { decodeLogs(it[logsKey].orEmpty()) }

    override suspend fun saveReminder(reminder: Reminder) {
        store.edit { preferences ->
            val current = decodeReminders(preferences[remindersKey].orEmpty()).toMutableList()
            val index = current.indexOfFirst { it.id == reminder.id }
            if (index >= 0) current[index] = reminder else current.add(reminder)
            preferences[remindersKey] = encodeReminders(current)
        }
    }

    override suspend fun deleteReminder(reminderId: String) {
        require(reminderId.isNotBlank())
        store.edit { preferences ->
            preferences[remindersKey] = encodeReminders(
                decodeReminders(preferences[remindersKey].orEmpty()).filterNot { it.id == reminderId },
            )
            preferences[logsKey] = encodeLogs(
                decodeLogs(preferences[logsKey].orEmpty()).filterNot { it.reminderId == reminderId },
            )
        }
    }

    override suspend fun saveLog(log: ReminderLog) {
        store.edit { preferences ->
            val current = decodeLogs(preferences[logsKey].orEmpty()).toMutableList()
            val index = current.indexOfFirst { it.reminderId == log.reminderId && it.dateEpochDay == log.dateEpochDay }
            if (index >= 0) current[index] = log else current.add(log)
            preferences[logsKey] = encodeLogs(current)
        }
    }

    private fun decodeReminders(raw: String): List<Reminder> = if (raw.isBlank()) emptyList() else runCatching {
        val array = JSONArray(raw)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                val once = item.optLong("oneTimeAtEpochMillis", 0L).takeIf { it > 0L }
                add(
                    Reminder(
                        id = item.getString("id"),
                        title = item.getString("title"),
                        note = item.optString("note").takeIf { it.isNotBlank() && it != "null" },
                        hour = item.getInt("hour"),
                        minute = item.getInt("minute"),
                        daysMask = item.getInt("daysMask"),
                        oneTimeAtEpochMillis = once,
                        isEnabled = item.optBoolean("isEnabled", true),
                        createdAtEpochMillis = item.getLong("createdAtEpochMillis"),
                        updatedAtEpochMillis = item.getLong("updatedAtEpochMillis"),
                    ),
                )
            }
        }
    }.getOrElse { throw IllegalStateException("Reminder definitions are corrupt", it) }

    private fun encodeReminders(items: List<Reminder>): String = JSONArray().apply {
        items.forEach { reminder ->
            put(
                JSONObject()
                    .put("id", reminder.id)
                    .put("title", reminder.title)
                    .put("note", reminder.note ?: JSONObject.NULL)
                    .put("hour", reminder.hour)
                    .put("minute", reminder.minute)
                    .put("daysMask", reminder.daysMask)
                    .put("oneTimeAtEpochMillis", reminder.oneTimeAtEpochMillis ?: JSONObject.NULL)
                    .put("isEnabled", reminder.isEnabled)
                    .put("createdAtEpochMillis", reminder.createdAtEpochMillis)
                    .put("updatedAtEpochMillis", reminder.updatedAtEpochMillis),
            )
        }
    }.toString()

    private fun decodeLogs(raw: String): List<ReminderLog> = if (raw.isBlank()) emptyList() else runCatching {
        val array = JSONArray(raw)
        buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                add(
                    ReminderLog(
                        reminderId = item.getString("reminderId"),
                        dateEpochDay = item.getLong("dateEpochDay"),
                        outcome = ReminderOutcome.valueOf(item.getString("outcome")),
                        updatedAtEpochMillis = item.getLong("updatedAtEpochMillis"),
                    ),
                )
            }
        }
    }.getOrElse { throw IllegalStateException("Reminder history is corrupt", it) }

    private fun encodeLogs(items: List<ReminderLog>): String = JSONArray().apply {
        items.forEach { log ->
            put(
                JSONObject()
                    .put("reminderId", log.reminderId)
                    .put("dateEpochDay", log.dateEpochDay)
                    .put("outcome", log.outcome.name)
                    .put("updatedAtEpochMillis", log.updatedAtEpochMillis),
            )
        }
    }.toString()
}
