package ir.trader.journal.domain.trading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Mt5LevelHistoryTest {
    private fun modified(text: String, at: Long) = Mt5NotificationParser.parse(text, at)!!
    private val base = Mt5LevelHistory(43877.70, 40822.16)
    private val both = "'91616169': position sell 0.02 BTCUSD modified: sl: 43877.70, tp: 40822.16 -> sl: 43560.57, tp: 42673.48"

    @Test fun appendKeepsInitialValuesAndDerivesCurrentLevels() {
        val result = base.appendPositionModified(modified(both, 2000L), "e1") as Mt5LevelAppendResult.Applied
        assertEquals(43877.70, result.history.initialStopLoss!!, 0.0)
        assertEquals(43560.57, result.history.currentStopLoss!!, 0.0)
        assertEquals(42673.48, result.history.currentTakeProfit!!, 0.0)
        assertEquals(2, result.history.entries.size)
        assertTrue(result.discrepancies.isEmpty())
    }

    @Test fun replayWithTheSameSourceIdIsIdempotent() {
        val applied = (base.appendPositionModified(modified(both, 2000L), "e1") as Mt5LevelAppendResult.Applied).history
        assertTrue(applied.appendPositionModified(modified(both, 2000L), "e1") is Mt5LevelAppendResult.Duplicate)
    }

    @Test fun sameSourceIdWithDifferentContentIsRejected() {
        val applied = (base.appendPositionModified(modified(both, 2000L), "e1") as Mt5LevelAppendResult.Applied).history
        val changed = modified("'91616169': position sell 0.02 BTCUSD modified: sl: 43877.70 -> sl: 43000.00", 2000L)
        assertTrue(applied.appendPositionModified(changed, "e1") is Mt5LevelAppendResult.Rejected)
    }

    @Test fun outOfOrderEventsFoldByTimeRatherThanArrival() {
        val later = modified("'91616169': position sell 0.02 BTCUSD modified: sl: 43560.57 -> sl: 43000.00", 5000L)
        val earlier = modified("'91616169': position sell 0.02 BTCUSD modified: sl: 43877.70 -> sl: 43560.57", 3000L)
        val first = (base.appendPositionModified(later, "late") as Mt5LevelAppendResult.Applied).history
        val result = first.appendPositionModified(earlier, "early") as Mt5LevelAppendResult.Applied
        assertEquals(43000.00, result.history.currentStopLoss!!, 0.0)
        assertTrue(result.discrepancies.isEmpty())
    }

    @Test fun mismatchedBeforeValueIsReportedAsDiscrepancy() {
        val event = modified("'91616169': position sell 0.02 BTCUSD modified: sl: 99999.00 -> sl: 43560.57", 2000L)
        val result = base.appendPositionModified(event, "e2") as Mt5LevelAppendResult.Applied
        assertEquals(setOf(Mt5LevelKind.STOP_LOSS), result.discrepancies)
    }

    @Test fun removingLevelPreservesInitialRiskBasis() {
        val event = modified("'91616169': position sell 0.02 BTCUSD modified: sl: 43877.70 -> sl: 0", 2000L)
        val history = (base.appendPositionModified(event, "e3") as Mt5LevelAppendResult.Applied).history
        assertNull(history.currentStopLoss)
        assertEquals(43877.70, history.initialStopLoss!!, 0.0)
        assertEquals(877.70, history.initialRiskDistance(43000.0)!!, 1e-6)
    }
}
