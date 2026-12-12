package ir.trader.journal.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.trader.journal.domain.model.Reminder
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.scheduling.PlannerReminderReconciler
import ir.trader.journal.domain.scheduling.PlannerReminderReconcileResult
import java.time.ZoneId
import ir.trader.journal.domain.model.ReminderLog
import ir.trader.journal.domain.model.ReminderOutcome
import ir.trader.journal.domain.repository.ReminderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.nativeReminderStore by preferencesDataStore(name = "native-reminders")

data class ReminderBackupSnapshot(
    val reminders: List<Reminder>,
    val logs: List<ReminderLog>,
)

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

    /** Snapshot both DataStore collections from one consistent Preferences emission. */
    suspend fun exportBackupSnapshot(): ReminderBackupSnapshot {
        val preferences = store.data.first()
        return ReminderBackupSnapshot(
            reminders = decodeReminders(preferences[remindersKey].orEmpty()),
            logs = decodeLogs(preferences[logsKey].orEmpty()),
        )
    }

    /**
     * Replaces reminder definitions and logs in one DataStore edit. Validation happens before
     * mutation so malformed or orphaned records cannot partially overwrite the current store.
     */
    fun validateBackupSnapshot(snapshot: ReminderBackupSnapshot) {
        require(snapshot.reminders.map { it.id }.distinct().size == snapshot.reminders.size) {
            "Duplicate reminder IDs in backup"
        }
        require(snapshot.logs.map { it.reminderId to it.dateEpochDay }.distinct().size == snapshot.logs.size) {
            "Duplicate reminder log keys in backup"
        }
        val reminderIds = snapshot.reminders.map { it.id }.toSet()
        require(snapshot.logs.all { it.reminderId in reminderIds }) {
            "Reminder log references a missing reminder"
        }
    }

    suspend fun restoreBackupSnapshot(snapshot: ReminderBackupSnapshot) {
        validateBackupSnapshot(snapshot)
        store.edit { preferences ->
            preferences[remindersKey] = encodeReminders(snapshot.reminders)
            preferences[logsKey] = encodeLogs(snapshot.logs)
        }
    }

    /** Reconciles generated planner reminders in one atomic DataStore edit. */
    suspend fun reconcilePlannerReminders(
        tasks: List<PlannerTask>,
        statuses: List<DailyTaskStatus>,
        zoneId: ZoneId,
        nowEpochMillis: Long = System.currentTimeMillis(),
    ): PlannerReminderReconcileResult {
        var result: PlannerReminderReconcileResult? = null
        store.edit { preferences ->
            val current = decodeReminders(preferences[remindersKey].orEmpty())
            val reconciled = PlannerReminderReconciler.reconcile(current, tasks, statuses, zoneId, nowEpochMillis)
            preferences[remindersKey] = encodeReminders(reconciled.reminders)
            result = reconciled
        }
        return checkNotNull(result)
    }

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
            val current = decodeReminders(preferences[remindersKey].orEmpty())
            val target = current.firstOrNull { it.id == reminderId }
            val keepGeneratedCancellation = target != null &&
                target.id.startsWith("planner-task:") &&
                target.generatedContentFingerprint != null
            val retained = if (keepGeneratedCancellation) {
                current.map { reminder ->
                    if (reminder.id == reminderId) reminder.copy(
                        isEnabled = false,
                        snoozedUntilEpochMillis = null,
                        updatedAtEpochMillis = maxOf(
                            System.currentTimeMillis(),
                            reminder.updatedAtEpochMillis,
                            reminder.createdAtEpochMillis,
                        ),
                    ) else reminder
                }
            } else current.filterNot { it.id == reminderId }
            preferences[remindersKey] = encodeReminders(retained)
            if (!keepGeneratedCancellation) {
                preferences[logsKey] = encodeLogs(
                    decodeLogs(preferences[logsKey].orEmpty()).filterNot { it.reminderId == reminderId },
                )
            }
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
                        generatedContentFingerprint = item.optString("generatedContentFingerprint").takeIf { it.isNotBlank() && it != "null" },
                        snoozedUntilEpochMillis = item.optLong("snoozedUntilEpochMillis", 0L).takeIf { it > 0L },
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
                    .put("generatedContentFingerprint", reminder.generatedContentFingerprint ?: JSONObject.NULL)
                    .put("snoozedUntilEpochMillis", reminder.snoozedUntilEpochMillis ?: JSONObject.NULL)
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
