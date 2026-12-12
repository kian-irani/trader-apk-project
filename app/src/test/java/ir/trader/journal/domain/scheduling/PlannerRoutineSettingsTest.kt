package ir.trader.journal.domain.scheduling

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PlannerRoutineSettingsTest {
    @Test
    fun parsesAndFormatsDayAndOvernightTradingWindows() {
        val windows = parseTradingWindowsInput("10:00-13:00, 22:00-02:00")

        assertEquals(2, windows.size)
        assertEquals(180, windows[0].durationMinutes)
        assertEquals(240, windows[1].durationMinutes)
        assertEquals(127, windows[1].daysMask)
        assertEquals("10:00-13:00, 22:00-02:00", formatTradingWindowsInput(windows))
    }

    @Test
    fun acceptsPersianDigitsAndRejectsMalformedOrZeroLengthWindows() {
        val windows = parseTradingWindowsInput("۱۰:۰۰-۱۳:۰۰")
        assertEquals(600, windows.single().startMinuteOfDay)
        assertThrows(IllegalArgumentException::class.java) {
            parseTradingWindowsInput("10:00-10:00")
        }
        assertThrows(IllegalArgumentException::class.java) {
            parseTradingWindowsInput("25:00-26:00")
        }
    }

    @Test
    fun capsTheNumberOfUserDefinedTradingWindows() {
        assertThrows(IllegalArgumentException::class.java) {
            parseTradingWindowsInput(
                "00:00-01:00, 02:00-03:00, 04:00-05:00, 06:00-07:00, " +
                    "08:00-09:00, 10:00-11:00, 12:00-13:00, 14:00-15:00, 16:00-17:00",
            )
        }
    }
}
