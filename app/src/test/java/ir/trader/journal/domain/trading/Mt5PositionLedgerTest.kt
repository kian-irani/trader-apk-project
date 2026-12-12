package ir.trader.journal.domain.trading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Mt5PositionLedgerTest {
    private fun fill(ticket: String, volume: Double, price: Double, at: Long, profit: Double? = null, currency: String? = null) =
        Mt5ExitFill(ticket, volume, price, at, profit, currency)
    private fun Mt5LedgerResult.ledger() = (this as Mt5LedgerResult.Applied).ledger

    @Test fun partialClosesAccumulateAndWeightExitPrice() {
        val ledger = Mt5PositionLedger(0.30)
            .applyExit(fill("1", 0.10, 2650.0, 10)).ledger()
            .applyExit(fill("2", 0.20, 2653.0, 20)).ledger()
        assertTrue(ledger.isClosed)
        assertEquals(2652.0, ledger.averageExitPrice!!, 1e-9)
        assertEquals(20L, ledger.lastClosedAtEpochMillis)
    }

    @Test fun cumulativeExitVolumeCannotExceedOriginalVolume() {
        val ledger = Mt5PositionLedger(0.10).applyExit(fill("1", 0.06, 1.0, 10)).ledger()
        assertEquals(
            Mt5LedgerResult.Rejected(Mt5LedgerRejection.EXCEEDS_INITIAL_VOLUME),
            ledger.applyExit(fill("2", 0.05, 1.0, 20)),
        )
    }

    @Test fun replayIsIdempotentAndConflictingTicketReuseIsRejected() {
        val first = fill("0001", 0.05, 1.0, 10)
        val ledger = Mt5PositionLedger(0.10).applyExit(first).ledger()
        assertTrue(ledger.applyExit(first) is Mt5LedgerResult.Duplicate)
        assertEquals(
            Mt5LedgerResult.Rejected(Mt5LedgerRejection.DEAL_TICKET_CONFLICT),
            ledger.applyExit(first.copy(volume = 0.04)),
        )
    }

    @Test fun outOfOrderArrivalProducesEqualAggregates() {
        val a = fill("1", 0.05, 2.0, 10)
        val b = fill("2", 0.05, 4.0, 20)
        val forward = Mt5PositionLedger(0.10).applyExit(a).ledger().applyExit(b).ledger()
        val reverse = Mt5PositionLedger(0.10).applyExit(b).ledger().applyExit(a).ledger()
        assertEquals(forward.averageExitPrice, reverse.averageExitPrice)
        assertEquals(forward.lastClosedAtEpochMillis, reverse.lastClosedAtEpochMillis)
    }

    @Test fun profitRequiresOneCurrencyAndAValueForEveryFill() {
        val same = Mt5PositionLedger(0.10)
            .applyExit(fill("1", 0.05, 1.0, 10, 5.0, "USD")).ledger()
            .applyExit(fill("2", 0.05, 1.0, 20, 7.0, "USD")).ledger()
        assertEquals(12.0, same.totalProfit!!, 1e-9)
        val mixed = Mt5PositionLedger(0.10)
            .applyExit(fill("1", 0.05, 1.0, 10, 5.0, "USD")).ledger()
            .applyExit(fill("2", 0.05, 1.0, 20, 7.0, "EUR")).ledger()
        assertNull(mixed.totalProfit)
        val missing = Mt5PositionLedger(0.10).applyExit(fill("1", 0.05, 1.0, 10)).ledger()
        assertNull(missing.totalProfit)
    }

    @Test fun invalidFillAndInvalidInitialSnapshotAreRejected() {
        val ledger = Mt5PositionLedger(0.10)
        val invalid = listOf(
            fill("", 0.05, 1.0, 10),
            fill("1", 0.0, 1.0, 10),
            fill("2", 0.05, Double.NaN, 10),
            fill("3", 0.05, 1.0, 0),
            fill("4", 0.05, 1.0, 10, 5.0, "not-a-currency"),
        )
        invalid.forEach {
            assertEquals(Mt5LedgerResult.Rejected(Mt5LedgerRejection.INVALID_FILL), ledger.applyExit(it))
        }
        try {
            Mt5PositionLedger(0.1, listOf(fill("1", 0.2, 1.0, 10)))
            throw AssertionError("oversized restored ledger must be rejected")
        } catch (_: IllegalArgumentException) {
            // Corrupt persisted state cannot be represented as a valid ledger.
        }
    }
}
