package ir.trader.journal;

import org.junit.Test;
import static org.junit.Assert.*;

public class MtNotificationPackagePolicyTest {
    @Test public void acceptsOfficialMetaTrader5Package() {
        assertTrue(MtNotificationPackagePolicy.isSupported("net.metaquotes.metatrader5"));
    }

    @Test public void acceptsOfficialMetaTrader4Package() {
        assertTrue(MtNotificationPackagePolicy.isSupported("net.metaquotes.metatrader4"));
    }

    @Test public void rejectsPackagesThatOnlyContainMetaTraderWords() {
        assertFalse(MtNotificationPackagePolicy.isSupported("com.fake.metaquotes.metatrader5"));
        assertFalse(MtNotificationPackagePolicy.isSupported("net.metaquotes.metatrader5.fake"));
        assertFalse(MtNotificationPackagePolicy.isSupported("com.metatrader.client"));
    }

    @Test public void rejectsNullAndEmptyPackageNames() {
        assertFalse(MtNotificationPackagePolicy.isSupported(null));
        assertFalse(MtNotificationPackagePolicy.isSupported(""));
    }
}
