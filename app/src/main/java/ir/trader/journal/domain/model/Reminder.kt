package ir.trader.journal.domain.model

import java.util.UUID

enum class ReminderOutcome { DONE, SKIPPED }

data class Reminder(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String? = null,
    val hour: Int,
    val minute: Int,
    /** Monday is bit 0; Sunday is bit 6. Zero is reserved for one-time reminders. */
    val daysMask: Int = 127,
    val oneTimeAtEpochMillis: Long? = null,
    val isEnabled: Boolean = true,
    /** Non-null only for a generated planner reminder; guards user edits during reconciliation. */
    val generatedContentFingerprint: String? = null,
    /** Persisted snooze so a planner regeneration cannot silently replace a snoozed reminder. */
    val snoozedUntilEpochMillis: Long? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
) {
    init {
        require(id.isNotBlank() && title.isNotBlank())
        require(hour in 0..23 && minute in 0..59)
        require(daysMask in 0..127)
        require((oneTimeAtEpochMillis == null && daysMask in 1..127) ||
            (oneTimeAtEpochMillis != null && oneTimeAtEpochMillis > 0 && daysMask == 0))
        require(generatedContentFingerprint == null || generatedContentFingerprint.isNotBlank())
        require(snoozedUntilEpochMillis == null || snoozedUntilEpochMillis > 0L)
        require(updatedAtEpochMillis >= createdAtEpochMillis)
    }
}

data class ReminderLog(
    val reminderId: String,
    val dateEpochDay: Long,
    val outcome: ReminderOutcome,
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
) {
    init {
        require(reminderId.isNotBlank() && updatedAtEpochMillis >= 0)
    }
}
