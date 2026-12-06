package ir.trader.journal;

import org.junit.Test;
import static org.junit.Assert.*;

public class MtNotificationDeduplicatorTest {
    private static final String MT5 = "net.metaquotes.metatrader5";

    @Test public void sameDealIsDeduplicatedAcrossNotificationKeysAndTimes() {
        String text = "'12345678' : deal #316076209 buy 0.02 XAUUSD at 42869.29 done, profit: -1.22 USD";
        String first = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "key-one", 10, "tag-one", 1000L, text);
        String replay = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "key-two", 11, "tag-two", 90000L, text);
        assertEquals(first, replay);
    }

    @Test public void sameOrderEventIsStableButDifferentOperationIsNot() {
        String added = "'12345678' : added order #396926377 sell 0.02 BTCUSD at market";
        String cancelled = "'12345678' : canceled order #396926377 sell 0.02 BTCUSD at market";
        String first = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "a", 1, "", 1000L, added);
        String replay = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "b", 2, "", 90000L, added);
        String nextEvent = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "c", 3, "", 90000L, cancelled);
        assertEquals(first, replay);
        assertNotEquals(first, nextEvent);
    }

    @Test public void distinctOrderModificationsAreNotCollapsed() {
        String firstText = "'12345678' : modified order #396926377 sell 0.02 BTCUSD at market sl: 43800.00";
        String secondText = "'12345678' : modified order #396926377 sell 0.02 BTCUSD at market sl: 43700.00";
        String first = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "key-one", 1, "", 1000L, firstText);
        String second = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "key-two", 2, "", 90000L, secondText);
        assertNotEquals(first, second);
    }

    @Test public void genericEventsUseAndroidNotificationIdentityAndPayload() {
        String first = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "key", 7, "tag", 1000L, "'12345678' : position buy 0.10 XAUUSD modified");
        String replay = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "key", 7, "tag", 1000L, "'12345678' : position buy 0.10 XAUUSD modified");
        String update = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "key", 7, "tag", 2000L, "'12345678' : position buy 0.10 XAUUSD modified");
        assertEquals(first, replay);
        assertNotEquals(first, update);
    }

    @Test public void identityIsScopedToPackageAndServer() {
        String text = "'12345678' : deal #316076209 buy 0.02 XAUUSD at 42869.29 done";
        String base = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "key", 1, "", 1000L, text);
        assertNotEquals(base, MtNotificationDeduplicator.fingerprint(
                "net.metaquotes.metatrader4", "Broker-Demo", "key", 1, "", 1000L, text));
        assertNotEquals(base, MtNotificationDeduplicator.fingerprint(
                MT5, "Broker-Live", "key", 1, "", 1000L, text));
    }

    @Test public void fingerprintDoesNotExposeAccountOrNotificationText() {
        String text = "'12345678' : deal #316076209 buy 0.02 XAUUSD at 42869.29 done";
        String fingerprint = MtNotificationDeduplicator.fingerprint(MT5, "Broker-Demo",
                "key", 1, "", 1000L, text);
        assertTrue(fingerprint.matches("v1:[0-9a-f]{64}"));
        assertFalse(fingerprint.contains("12345678"));
        assertFalse(fingerprint.contains("316076209"));
    }
}
