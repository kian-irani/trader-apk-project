package ir.trader.journal;

import org.junit.Test;
import static org.junit.Assert.*;

public class NativeTradeValidationTest {
    @Test public void buyWithoutTargetAndPendingResultIsValid() {
        assertNull(NativeTradeValidation.validate(0.013, 2000d, 1990d, null,
                "Buy", null, null, null));
    }

    @Test public void sellWithTargetAndNegativeResultIsValid() {
        assertNull(NativeTradeValidation.validate(0.01, 2000d, 2010d, 1980d,
                "Sell", 1d, 2d, -1d));
    }

    @Test public void buyStopMustBeBelowEntry() {
        assertNotNull(NativeTradeValidation.validate(0.01, 2000d, 2000d, null,
                "Buy", null, null, null));
        assertNotNull(NativeTradeValidation.validate(0.01, 2000d, 2001d, null,
                "Buy", null, null, null));
    }

    @Test public void sellStopMustBeAboveEntry() {
        assertNotNull(NativeTradeValidation.validate(0.01, 2000d, 1999d, null,
                "Sell", null, null, null));
    }

    @Test public void targetMustBeOnTheCorrectSide() {
        assertNotNull(NativeTradeValidation.validate(0.01, 2000d, 1990d, 1999d,
                "Buy", null, null, null));
        assertNotNull(NativeTradeValidation.validate(0.01, 2000d, 2010d, 2001d,
                "Sell", null, null, null));
    }

    @Test public void optionalRiskAndPlanRRejectExplicitZero() {
        assertNotNull(NativeTradeValidation.validate(0.01, 2000d, 1990d, null,
                "Buy", 0d, null, null));
        assertNotNull(NativeTradeValidation.validate(0.01, 2000d, 1990d, null,
                "Buy", null, 0d, null));
        assertNotNull(NativeTradeValidation.validate(0.01, 2000d, 1990d, null,
                "Buy", 101d, null, null));
    }

    @Test public void resultRMayBeNegativeZeroOrPending() {
        assertNull(NativeTradeValidation.validate(0.01, 2000d, 1990d, null,
                "Buy", null, null, -2d));
        assertNull(NativeTradeValidation.validate(0.01, 2000d, 1990d, null,
                "Buy", null, null, 0d));
        assertNull(NativeTradeValidation.validate(0.01, 2000d, 1990d, null,
                "Buy", null, null, null));
    }

    @Test public void invalidVolumeAndDirectionAreRejected() {
        assertNotNull(NativeTradeValidation.validate(0d, 2000d, 1990d, null,
                "Buy", null, null, null));
        assertNotNull(NativeTradeValidation.validate(0.01, 2000d, 1990d, null,
                "Hold", null, null, null));
    }
}
