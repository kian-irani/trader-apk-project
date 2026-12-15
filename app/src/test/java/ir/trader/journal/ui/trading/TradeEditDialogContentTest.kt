package ir.trader.journal.ui.trading

import ir.trader.journal.R
import ir.trader.journal.domain.trading.TradeEditField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeEditDialogContentTest {
    @Test
    fun revisionFieldLabelsCoverEveryPersistedEditField() {
        val fields = TradeEditField.entries
        val resourceIds = fields.map(::tradeEditFieldLabelResource)

        assertEquals(fields.size, resourceIds.size)
        assertEquals(fields.size, resourceIds.toSet().size)
        assertEquals(R.string.trade_edit_field_entry, tradeEditFieldLabelResource(TradeEditField.ENTRY_PRICE))
        assertEquals(R.string.trade_edit_field_initial_stop, tradeEditFieldLabelResource(TradeEditField.INITIAL_STOP_LOSS))
        assertEquals(R.string.trade_edit_field_currency, tradeEditFieldLabelResource(TradeEditField.PROFIT_CURRENCY))
    }

    @Test
    fun historyTimestampUsesTheInjectedTimezone() {
        val utc = formatTradeEditTimestamp(1_765_000_000_000L, "en-US", "UTC")
        val tehran = formatTradeEditTimestamp(1_765_000_000_000L, "en-US", "Asia/Tehran")

        assertTrue(utc.isNotBlank())
        assertTrue(tehran.isNotBlank())
        assertNotEquals(utc, tehran)
    }

    @Test
    fun invalidTimezoneFallsBackToRecordedEpochMillis() {
        val recordedAt = 1_765_000_000_000L
        assertEquals(
            recordedAt.toString(),
            formatTradeEditTimestamp(recordedAt, "en-US", "not/a-timezone"),
        )
    }
}
