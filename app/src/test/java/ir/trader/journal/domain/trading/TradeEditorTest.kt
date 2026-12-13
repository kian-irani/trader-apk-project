package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TradeEditorTest {
    private val now = 2_000_000L

    private fun closedBuy(initial: Double? = 1990.0, stop: Double? = 1990.0) = TradeRecord(
        id = "t1", symbol = "XAUUSD", direction = TradeDirection.BUY, entryPrice = 2000.0,
        stopLoss = stop, initialStopLoss = initial, takeProfit = 2020.0, exitPrice = 2010.0, volume = 0.1,
        openedAtEpochMillis = 1_000, closedAtEpochMillis = 1_500, profitLoss = 100.0, profitCurrencyCode = "USD",
        createdAtEpochMillis = 1_000, updatedAtEpochMillis = 1_500,
    )

    private fun applied(r: TradeEditResult) = r as TradeEditResult.Applied
    private fun rejected(r: TradeEditResult) = (r as TradeEditResult.Rejected).errors

    @Test fun openTradeCannotBeEditedThroughClosedFlow() {
        val open = closedBuy().copy(closedAtEpochMillis = null, exitPrice = null, profitLoss = null)
        assertEquals(listOf(TradeEditError.NotClosed), rejected(TradeEditor.apply(open, TradeEdit(notes = FieldPatch.Set("x")), 1, now)))
    }

    @Test fun emptyEditIsNoChange() {
        assertEquals(TradeEditResult.NoChange, TradeEditor.apply(closedBuy(), TradeEdit(), 1, now))
    }

    @Test fun settingSameValueIsNoChangeAndCreatesNoHistory() {
        val r = TradeEditor.apply(closedBuy(), TradeEdit(exitPrice = FieldPatch.Set(2010.0), notes = FieldPatch.Set(null)), 1, now)
        assertEquals(TradeEditResult.NoChange, r)
    }

    @Test fun exitEditProducesHistoryWithBeforeAndAfter() {
        val a = applied(TradeEditor.apply(closedBuy(), TradeEdit(exitPrice = FieldPatch.Set(2015.0), reason = "  typo  "), 1, now, { "h1" }))
        assertEquals(2015.0, a.trade.exitPrice!!, 0.0)
        assertEquals(now, a.trade.updatedAtEpochMillis)
        assertEquals("h1", a.record.id)
        assertEquals("t1", a.record.tradeId)
        assertEquals(1, a.record.revision)
        assertEquals("typo", a.record.reason)
        assertEquals(listOf(TradeFieldChange(TradeEditField.EXIT_PRICE, "2010", "2015")), a.record.changes)
    }

    @Test fun realizedRUsesInitialStopEvenAfterStopMoved() {
        val before = TradeRiskCalculator.calculate(closedBuy()).realizedR!!
        val a = applied(TradeEditor.apply(closedBuy(), TradeEdit(stopLoss = FieldPatch.Set(1999.0)), 1, now))
        assertEquals(1990.0, a.trade.initialStopLoss!!, 0.0)
        assertEquals(before, TradeRiskCalculator.calculate(a.trade).realizedR!!, 1e-9)
        assertEquals(1.0, before, 1e-9)
    }

    @Test fun legacyTradeFreezesInitialStopFromPreviousCurrentStopAndFlagsItDerived() {
        val legacy = closedBuy(initial = null, stop = 1990.0)
        val a = applied(TradeEditor.apply(legacy, TradeEdit(stopLoss = FieldPatch.Set(1995.0)), 1, now))
        assertEquals(1990.0, a.trade.initialStopLoss!!, 0.0)
        assertEquals(1.0, TradeRiskCalculator.calculate(a.trade).realizedR!!, 1e-9)
        val derived = a.record.changes.single { it.field == TradeEditField.INITIAL_STOP_LOSS }
        assertTrue(derived.derived)
        assertNull(derived.before)
        assertEquals("1990", derived.after)
        assertFalse(a.record.changes.single { it.field == TradeEditField.STOP_LOSS }.derived)
    }

    @Test fun explicitInitialStopEditIsHonouredAndNotMarkedDerived() {
        val a = applied(TradeEditor.apply(closedBuy(), TradeEdit(initialStopLoss = FieldPatch.Set(1980.0)), 1, now))
        assertEquals(0.5, TradeRiskCalculator.calculate(a.trade).realizedR!!, 1e-9)
        assertFalse(a.record.changes.single().derived)
    }

    @Test fun derivedOnlyChangeNeverCountsAsAnEdit() {
        // stop set to the value it already has -> no stop change -> no freeze, no history
        val legacy = closedBuy(initial = null, stop = 1990.0)
        assertEquals(TradeEditResult.NoChange, TradeEditor.apply(legacy, TradeEdit(stopLoss = FieldPatch.Set(1990.0)), 1, now))
    }

    @Test fun cannotReopenOrClearExit() {
        assertEquals(listOf(TradeEditError.CannotReopen), rejected(TradeEditor.apply(closedBuy(), TradeEdit(closedAtEpochMillis = FieldPatch.Set(null)), 1, now)))
        assertEquals(listOf(TradeEditError.CannotClearExitPrice), rejected(TradeEditor.apply(closedBuy(), TradeEdit(exitPrice = FieldPatch.Set(null)), 1, now)))
    }

    @Test fun legacyClosedTradeWithoutExitCanGainOne() {
        val noExit = closedBuy().copy(exitPrice = null)
        val a = applied(TradeEditor.apply(noExit, TradeEdit(exitPrice = FieldPatch.Set(2005.0)), 1, now))
        assertEquals(0.5, TradeRiskCalculator.calculate(a.trade).realizedR!!, 1e-9)
    }

    @Test fun invalidValuesAreRejectedWithoutThrowing() {
        listOf(
            TradeEdit(entryPrice = FieldPatch.Set(Double.NaN)),
            TradeEdit(entryPrice = FieldPatch.Set(-1.0)),
            TradeEdit(exitPrice = FieldPatch.Set(Double.POSITIVE_INFINITY)),
            TradeEdit(exitPrice = FieldPatch.Set(0.0)),
            TradeEdit(stopLoss = FieldPatch.Set(2005.0)),            // BUY stop above entry
            TradeEdit(initialStopLoss = FieldPatch.Set(2005.0)),
            TradeEdit(takeProfit = FieldPatch.Set(1999.0)),
            TradeEdit(closedAtEpochMillis = FieldPatch.Set(999L)),   // before open
            TradeEdit(openedAtEpochMillis = FieldPatch.Set(1_600L)), // after close
            TradeEdit(volume = FieldPatch.Set(0.0)),
            TradeEdit(profitCurrencyCode = FieldPatch.Set("ZZZ9")),
        ).forEach { e ->
            val errs = rejected(TradeEditor.apply(closedBuy(), e, 1, now))
            assertTrue(errs.single() is TradeEditError.InvalidRecord)
        }
    }

    @Test fun entryChangeThatBreaksStopSideIsRejected() {
        // moving entry below the (BUY) stop makes the stop invalid
        assertTrue(rejected(TradeEditor.apply(closedBuy(), TradeEdit(entryPrice = FieldPatch.Set(1985.0)), 1, now)).single() is TradeEditError.InvalidRecord)
    }

    @Test fun sellTradeEditAndR() {
        val sell = TradeRecord(id = "s", symbol = "EURUSD", direction = TradeDirection.SELL, entryPrice = 1.1000,
            stopLoss = 1.1050, initialStopLoss = 1.1050, exitPrice = 1.0950, openedAtEpochMillis = 1, closedAtEpochMillis = 2)
        assertEquals(1.0, TradeRiskCalculator.calculate(sell).realizedR!!, 1e-9)
        val a = applied(TradeEditor.apply(sell, TradeEdit(exitPrice = FieldPatch.Set(1.1025)), 1, now))
        assertEquals(-0.5, TradeRiskCalculator.calculate(a.trade).realizedR!!, 1e-9) // sell closed above entry = loss
        assertEquals("1.095", a.record.changes.single().before)
        assertEquals("1.1025", a.record.changes.single().after)
    }

    @Test fun reasonIsValidated() {
        val long = "x".repeat(201)
        assertEquals(listOf(TradeEditError.ReasonTooLong), rejected(TradeEditor.apply(closedBuy(), TradeEdit(notes = FieldPatch.Set("n"), reason = long), 1, now)))
        val a = applied(TradeEditor.apply(closedBuy(), TradeEdit(notes = FieldPatch.Set("n"), reason = "   "), 1, now))
        assertNull(a.record.reason)
    }

    @Test fun profitLossIsNeverRecomputedAndWarningIsRaised() {
        val a = applied(TradeEditor.apply(closedBuy(), TradeEdit(exitPrice = FieldPatch.Set(2015.0)), 1, now))
        assertEquals(100.0, a.trade.profitLoss!!, 0.0)
        assertEquals(setOf(TradeEditWarning.PROFIT_LOSS_NOT_RECALCULATED), a.warnings)
        val b = applied(TradeEditor.apply(closedBuy(), TradeEdit(exitPrice = FieldPatch.Set(2015.0), profitLoss = FieldPatch.Set(150.0)), 1, now))
        assertTrue(b.warnings.isEmpty())
        val c = applied(TradeEditor.apply(closedBuy(), TradeEdit(notes = FieldPatch.Set("memo")), 1, now))
        assertTrue(c.warnings.isEmpty())
    }

    @Test fun updatedAtNeverGoesBackwards() {
        val future = closedBuy().copy(updatedAtEpochMillis = 9_000_000L)
        val a = applied(TradeEditor.apply(future, TradeEdit(notes = FieldPatch.Set("n")), 1, now))
        assertEquals(9_000_000L, a.trade.updatedAtEpochMillis)
        assertEquals(now, a.record.editedAtEpochMillis)
    }

    @Test fun untouchedFieldsAndIdentityArePreserved() {
        val t = closedBuy().copy(accountAlias = "main", mt5AccountTicket = "123", setupId = "s1", emotionBefore = 3)
        val a = applied(TradeEditor.apply(t, TradeEdit(notes = FieldPatch.Set("n")), 1, now))
        assertEquals(t.copy(notes = "n", updatedAtEpochMillis = now), a.trade)
    }

    @Test fun canonicalNumbersAreLocaleFreeAndPlain() {
        assertEquals("0.0001", TradeEditor.canonical(1.0E-4))
        assertEquals("2000", TradeEditor.canonical(2000.0))
        assertEquals("1.1025", TradeEditor.canonical(1.1025))
        assertNull(TradeEditor.canonical(null))
    }

    @Test fun historyChainRules() {
        fun rec(rev: Int, at: Long, trade: String = "t1") =
            TradeEditRecord("h$rev", trade, rev, at, listOf(TradeFieldChange(TradeEditField.NOTES, "a", "b")))
        assertEquals(1, TradeEditHistoryRules.nextRevision(emptyList()))
        val h = listOf(rec(1, 10), rec(2, 20))
        assertEquals(3, TradeEditHistoryRules.nextRevision(h))
        assertTrue(TradeEditHistoryRules.canAppend(h, rec(3, 20)))
        assertFalse(TradeEditHistoryRules.canAppend(h, rec(4, 30)))          // gap
        assertFalse(TradeEditHistoryRules.canAppend(h, rec(2, 30)))          // duplicate revision
        assertFalse(TradeEditHistoryRules.canAppend(h, rec(3, 19)))          // time going backwards
        assertFalse(TradeEditHistoryRules.canAppend(h, rec(3, 30, "other"))) // other trade
        assertTrue(TradeEditHistoryRules.isValidChain(h))
        assertFalse(TradeEditHistoryRules.isValidChain(listOf(rec(1, 10), rec(3, 20))))
    }

    @Test(expected = IllegalArgumentException::class)
    fun historyRecordRequiresChanges() {
        TradeEditRecord("h", "t", 1, 1L, emptyList())
    }

    @Test fun sequentialEditsBuildAChain() {
        val t0 = closedBuy(initial = null, stop = 1990.0)
        val a1 = applied(TradeEditor.apply(t0, TradeEdit(stopLoss = FieldPatch.Set(1995.0)), 1, now))
        val a2 = applied(TradeEditor.apply(a1.trade, TradeEdit(exitPrice = FieldPatch.Set(2012.0)), TradeEditHistoryRules.nextRevision(listOf(a1.record)), now + 1))
        assertTrue(TradeEditHistoryRules.canAppend(listOf(a1.record), a2.record))
        assertEquals(1.2, TradeRiskCalculator.calculate(a2.trade).realizedR!!, 1e-9) // still /10, not /5
    }
}
