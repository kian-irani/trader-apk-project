package ir.trader.journal.domain.scheduling

import ir.trader.journal.domain.model.Reminder
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/**
 * Returns the next eligible occurrence strictly after [afterEpochMillis].
 * Completed/skipped local dates are excluded. Recurrence bits are Monday=0 ... Sunday=6.
 */
fun nextReminderOccurrence(
    reminder: Reminder,
    afterEpochMillis: Long,
    zoneId: ZoneId,
    completedDates: Set<Long> = emptySet(),
): Long? {
    if (!reminder.isEnabled) return null
    reminder.snoozedUntilEpochMillis?.takeIf { it > afterEpochMillis }?.let { return it }
    val oneTime = reminder.oneTimeAtEpochMillis
    if (oneTime != null) {
        val date = Instant.ofEpochMilli(oneTime).atZone(zoneId).toLocalDate().toEpochDay()
        return oneTime.takeIf { it > afterEpochMillis && date !in completedDates }
    }

    val localAfter = Instant.ofEpochMilli(afterEpochMillis).atZone(zoneId)
    val time = LocalTime.of(reminder.hour, reminder.minute)
    for (offset in 0L..7L) {
        val date = localAfter.toLocalDate().plusDays(offset)
        val dayBit = 1 shl (date.dayOfWeek.value - 1)
        if ((reminder.daysMask and dayBit) == 0 || date.toEpochDay() in completedDates) continue
        val candidate = date.atTime(time).atZone(zoneId).toInstant().toEpochMilli()
        if (candidate > afterEpochMillis) return candidate
    }
    return null
}
