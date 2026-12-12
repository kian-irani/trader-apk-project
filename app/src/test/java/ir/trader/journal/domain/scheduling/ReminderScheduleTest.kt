package ir.trader.journal.domain.scheduling

import ir.trader.journal.domain.model.Reminder
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderScheduleTest {
    private val zone = ZoneId.of("Asia/Tehran")
    private val monday = LocalDate.of(2026, 12, 7)

    private fun epoch(date: LocalDate, hour: Int, minute: Int) =
        date.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun selectsNextMatchingWeekdayAndMinute() {
        val reminder = Reminder(title = "آب", hour = 9, minute = 15, daysMask = 1)
        assertEquals(epoch(monday, 9, 15), nextReminderOccurrence(reminder, epoch(monday, 8, 0), zone))
        assertEquals(epoch(monday.plusWeeks(1), 9, 15), nextReminderOccurrence(reminder, epoch(monday, 9, 15), zone))
    }

    @Test
    fun skipsDatesAlreadyMarkedDoneOrSkipped() {
        val reminder = Reminder(title = "ورزش", hour = 7, minute = 0, daysMask = 127)
        assertEquals(
            epoch(monday.plusDays(1), 7, 0),
            nextReminderOccurrence(reminder, epoch(monday, 6, 0), zone, setOf(monday.toEpochDay())),
        )
    }

    @Test
    fun oneTimeReminderIsNotRepeatedAndDisabledReminderIsIgnored() {
        val at = epoch(monday, 12, 0)
        val once = Reminder(title = "قرار", hour = 12, minute = 0, daysMask = 0, oneTimeAtEpochMillis = at)
        assertEquals(at, nextReminderOccurrence(once, at - 1, zone))
        assertNull(nextReminderOccurrence(once, at, zone))
        assertNull(nextReminderOccurrence(once.copy(isEnabled = false), at - 1, zone))
    }

    @Test
    fun persistedSnoozeOverridesTheNextRecurringOccurrenceUntilItExpires() {
        val snoozeAt = epoch(monday, 9, 25)
        val reminder = Reminder(
            title = "آب",
            hour = 9,
            minute = 15,
            daysMask = 127,
            snoozedUntilEpochMillis = snoozeAt,
        )

        assertEquals(snoozeAt, nextReminderOccurrence(reminder, epoch(monday, 9, 16), zone))
        assertEquals(
            epoch(monday.plusDays(1), 9, 15),
            nextReminderOccurrence(reminder, snoozeAt, zone),
        )
    }

    @Test
    fun rejectsInvalidOneTimeAndRecurringCombinations() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            Reminder(title = "bad", hour = 8, minute = 0, daysMask = 0)
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            Reminder(title = "bad", hour = 8, minute = 0, daysMask = 1, oneTimeAtEpochMillis = 1L)
        }
    }
}
