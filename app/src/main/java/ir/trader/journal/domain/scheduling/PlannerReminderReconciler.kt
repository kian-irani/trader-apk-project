package ir.trader.journal.domain.scheduling

import ir.trader.journal.domain.model.DailyTaskState
import ir.trader.journal.domain.model.DailyTaskStatus
import ir.trader.journal.domain.model.PlannerTask
import ir.trader.journal.domain.model.Reminder
import java.security.MessageDigest
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

data class PlannerReminderReconcileResult(
    val reminders: List<Reminder>,
    val createdCount: Int,
    val updatedCount: Int,
    val removedCount: Int,
    val protectedCount: Int,
)

/**
 * Creates one-time local reminders for future generated planner tasks. Manual, disabled,
 * snoozed, or user-edited reminders are never overwritten or deleted.
 */
object PlannerReminderReconciler {
    private const val GENERATED_PREFIX = "planner-task:"

    fun reconcile(
        existing: List<Reminder>,
        tasks: List<PlannerTask>,
        statuses: List<DailyTaskStatus>,
        zoneId: ZoneId,
        nowEpochMillis: Long,
    ): PlannerReminderReconcileResult {
        require(nowEpochMillis > 0L)
        val today = Instant.ofEpochMilli(nowEpochMillis).atZone(zoneId).toLocalDate()
        val stateByTaskDate = statuses.associateBy { it.taskId to it.dateEpochDay }
        val desired = tasks.mapNotNull { task ->
            val dateEpochDay = task.scheduledDateEpochDay ?: return@mapNotNull null
            val templateId = task.generatedFromTemplateId ?: return@mapNotNull null
            val start = task.startMinuteOfDay ?: return@mapNotNull null
            if (!task.isEnabled || dateEpochDay < today.toEpochDay()) return@mapNotNull null
            val state = stateByTaskDate[task.id to dateEpochDay]?.state
            if (state in setOf(
                    DailyTaskState.STARTED,
                    DailyTaskState.DONE,
                    DailyTaskState.SKIPPED,
                    DailyTaskState.CANCELLED,
                    DailyTaskState.RESCHEDULED,
                )
            ) return@mapNotNull null
            val date = java.time.LocalDate.ofEpochDay(dateEpochDay)
            val scheduledDateTime = date.atTime(LocalTime.of(start / 60, start % 60)).atZone(zoneId)
            val at = scheduledDateTime.toInstant().toEpochMilli()
            if (at <= nowEpochMillis) return@mapNotNull null
            val draft = Reminder(
                id = "$GENERATED_PREFIX${task.id}",
                title = task.title,
                note = task.description,
                hour = scheduledDateTime.hour,
                minute = scheduledDateTime.minute,
                daysMask = 0,
                oneTimeAtEpochMillis = at,
                isEnabled = true,
                createdAtEpochMillis = task.createdAtEpochMillis,
                updatedAtEpochMillis = task.updatedAtEpochMillis,
            )
            draft.copy(generatedContentFingerprint = contentFingerprint(draft)).also {
                require(templateId.isNotBlank())
            }
        }.associateBy { it.id }

        val existingById = existing.associateBy { it.id }
        val output = linkedMapOf<String, Reminder>()
        var created = 0
        var updated = 0
        var removed = 0
        var protected = 0

        existing.filterNot { it.id.startsWith(GENERATED_PREFIX) }.forEach { output[it.id] = it }

        desired.forEach { (id, proposed) ->
            val current = existingById[id]
            if (current == null) {
                output[id] = proposed
                created++
            } else if (isProtected(current, nowEpochMillis)) {
                output[id] = current
                protected++
            } else {
                val refreshed = proposed.copy(
                    createdAtEpochMillis = current.createdAtEpochMillis,
                    updatedAtEpochMillis = if (sameContent(current, proposed)) current.updatedAtEpochMillis
                    else maxOf(nowEpochMillis, current.updatedAtEpochMillis, current.createdAtEpochMillis),
                ).let { it.copy(generatedContentFingerprint = contentFingerprint(it)) }
                output[id] = refreshed
                if (!sameContent(current, refreshed)) updated++
            }
        }

        existing.filter { it.id.startsWith(GENERATED_PREFIX) && it.id !in desired }.forEach { stale ->
            if (isProtected(stale, nowEpochMillis)) {
                output[stale.id] = stale
                protected++
            } else {
                removed++
            }
        }

        return PlannerReminderReconcileResult(
            reminders = output.values.toList(),
            createdCount = created,
            updatedCount = updated,
            removedCount = removed,
            protectedCount = protected,
        )
    }

    private fun isProtected(reminder: Reminder, nowEpochMillis: Long): Boolean =
        !reminder.isEnabled ||
            (reminder.snoozedUntilEpochMillis?.let { it > nowEpochMillis } == true) ||
            reminder.generatedContentFingerprint == null ||
            reminder.generatedContentFingerprint != contentFingerprint(reminder)

    private fun sameContent(first: Reminder, second: Reminder): Boolean =
        contentFingerprint(first) == contentFingerprint(second)

    private fun contentFingerprint(reminder: Reminder): String {
        val canonical = listOf(
            reminder.title,
            reminder.note.orEmpty(),
            reminder.hour.toString(),
            reminder.minute.toString(),
            reminder.daysMask.toString(),
            reminder.oneTimeAtEpochMillis?.toString().orEmpty(),
        ).joinToString("\u001f")
        val bytes = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(Locale.ROOT, it) }
    }
}
