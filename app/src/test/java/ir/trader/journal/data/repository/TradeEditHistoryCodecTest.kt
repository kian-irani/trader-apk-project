package ir.trader.journal.data.repository

import ir.trader.journal.data.local.TradeEditHistoryEntity
import ir.trader.journal.domain.trading.TradeEditField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TradeEditHistoryCodecTest {
    @Test
    fun roundTripPreservesNullableAndEmptyValues() {
        val row = TradeEditHistoryEntity(
            id = "history-1",
            tradeId = "trade-1",
            revision = 1,
            editedAtEpochMillis = 100L,
            reason = null,
            changesJson = """[{"f":"NOTES","b":"","a":null,"d":false}]""",
        )
        val decoded = requireNotNull(TradeEditHistoryCodec.decode(row))
        assertEquals(TradeEditField.NOTES, decoded.changes.single().field)
        assertEquals("", decoded.changes.single().before)
        assertNull(decoded.changes.single().after)
    }

    @Test
    fun unknownFutureFieldsAreSkippedWithoutBreakingKnownHistory() {
        val row = TradeEditHistoryEntity(
            id = "history-2",
            tradeId = "trade-1",
            revision = 2,
            editedAtEpochMillis = 200L,
            reason = "future-compatible",
            changesJson = """[{"f":"UNRELEASED_FIELD","b":"a","a":"b","d":false},{"f":"NOTES","b":"old","a":"new","d":false}]""",
        )
        val decoded = requireNotNull(TradeEditHistoryCodec.decode(row))
        assertEquals(1, decoded.changes.size)
        assertEquals(TradeEditField.NOTES, decoded.changes.single().field)
    }

    @Test
    fun unknownOnlyOrMalformedHistoryIsIgnored() {
        val unknown = TradeEditHistoryEntity("history-3", "trade-1", 3, 300L, null, """[{"f":"FUTURE","b":null,"a":"x"}]""")
        val malformed = TradeEditHistoryEntity("history-4", "trade-1", 4, 400L, null, "{bad")
        assertNull(TradeEditHistoryCodec.decode(unknown))
        assertNull(TradeEditHistoryCodec.decode(malformed))
    }
}
