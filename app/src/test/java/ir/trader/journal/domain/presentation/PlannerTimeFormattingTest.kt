package ir.trader.journal.domain.presentation

import ir.trader.journal.ui.planner.formatMinute
import org.junit.Assert.assertEquals
import org.junit.Test

class PlannerTimeFormattingTest {
    @Test
    fun timeDisplayUsesRequestedLocaleWhileEditorDefaultRemainsAscii() {
        assertEquals("10:00", formatMinute(600))
        assertEquals("10:00", formatMinute(600, "en-US"))
        assertEquals("۱۰:۰۰", formatMinute(600, "fa-IR"))
        assertEquals("23:59", formatMinute(1439, "en-US"))
        assertEquals("۲۳:۵۹", formatMinute(1439, "fa-IR"))
    }
}
