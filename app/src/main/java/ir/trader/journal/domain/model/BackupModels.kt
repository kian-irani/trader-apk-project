package ir.trader.journal.domain.model

/** Public, persistence-agnostic summary shown before a destructive full-app restore. */
data class FullAppBackupRestorePreview(
    val schemaVersion: Int,
    val exportedAtEpochMillis: Long,
    val roomTableCounts: Map<String, Int>,
    val reminderCount: Int,
    val reminderLogCount: Int,
)

/** Persistence-agnostic summary of a completed full-app restore. */
data class FullAppBackupRestoreResult(
    val restoredTableCounts: Map<String, Int>,
    val restoredReminderCount: Int,
    val restoredReminderLogCount: Int,
)
