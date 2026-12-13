package ir.trader.journal.ui.trading

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RiskStepperValuesTest {
    @Test
    fun integerSteppersStartUnsetStepAndAllowExplicitClearAtMinimum() {
        assertEquals("1", RiskStepperValues.stepInteger("", 1, 1))
        assertEquals("2", RiskStepperValues.stepInteger("1", 1, 1))
        assertEquals("", RiskStepperValues.stepInteger("1", 1, -1))
        assertEquals("12", RiskStepperValues.stepInteger("7", 5, 1))
        assertEquals("2", RiskStepperValues.stepInteger("7", 5, -1))
    }

    @Test
    fun integerStepperHonoursTheStorageAndDomainMaximum() {
        assertEquals(
            Int.MAX_VALUE.toString(),
            RiskStepperValues.stepInteger((Int.MAX_VALUE - 1).toString(), 5, 1),
        )
        assertEquals(Int.MAX_VALUE.toString(), RiskStepperValues.stepInteger(Int.MAX_VALUE.toString(), 1, 1))
        assertFalse(RiskStepperValues.canIncreaseInteger(Int.MAX_VALUE.toString()))
        assertTrue(RiskStepperValues.canDecreaseInteger(Int.MAX_VALUE.toString()))
    }

    @Test
    fun drawdownStepperUsesTheDomainPercentageRangeAndHalfPercentSteps() {
        assertEquals("0.01", RiskStepperValues.stepDrawdownPercent("", 1))
        assertEquals("0.51", RiskStepperValues.stepDrawdownPercent("0.01", 1))
        assertEquals("", RiskStepperValues.stepDrawdownPercent("0.01", -1))
        assertEquals("100", RiskStepperValues.stepDrawdownPercent("99.75", 1))
        assertFalse(RiskStepperValues.canIncreaseDrawdown("100"))
        assertTrue(RiskStepperValues.canDecreaseDrawdown("0.01"))
    }
}
