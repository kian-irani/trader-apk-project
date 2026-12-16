package ir.trader.journal.ui.planner

import org.junit.Assert.assertEquals
import org.junit.Test

class PlannerTextFormattersTest {
    @Test
    fun timeDisplayUsesRequestedLocaleWhileEditorDefaultRemainsAscii() {
        assertEquals("10:00", formatMinute(600))
        assertEquals("10:00", formatMinute(600, "en-US"))
        assertEquals("۱۰:۰۰", formatMinute(600, "fa-IR"))
        assertEquals("23:59", formatMinute(1439, "en-US"))
        assertEquals("۲۳:۵۹", formatMinute(1439, "fa-IR"))
    }
}
