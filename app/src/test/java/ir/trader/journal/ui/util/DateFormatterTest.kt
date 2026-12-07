package ir.trader.journal.ui.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DateFormatterTest {
    @Test
    fun formatsEpochInConfiguredTimezoneAndHandlesLongDurations() {
        assertEquals("1970/01/01 03:30", DateFormatter.dateTime(0L, "Asia/Tehran", "en-US"))
        assertEquals("2 ساعت و 5 دقیقه", DateFormatter.durationMinutes(125L))
        assertEquals("45 دقیقه", DateFormatter.durationMinutes(45L))
    }
}
