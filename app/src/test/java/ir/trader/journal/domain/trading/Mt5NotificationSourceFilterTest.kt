package ir.trader.journal.domain.trading

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Mt5NotificationSourceFilterTest {
    @Test
    fun acceptsOnlyKnownMetaTraderAndroidPackages() {
        assertTrue(Mt5NotificationSourceFilter.accepts("net.metaquotes.metatrader5"))
        assertTrue(Mt5NotificationSourceFilter.accepts("net.metaquotes.metatrader4"))
    }

    @Test
    fun rejectsOtherAppsAndLookalikePackageNames() {
        assertFalse(Mt5NotificationSourceFilter.accepts("com.example.bank"))
        assertFalse(Mt5NotificationSourceFilter.accepts("com.example.metatrader5"))
        assertFalse(Mt5NotificationSourceFilter.accepts("net.metaquotes.metatrader5.clone"))
        assertFalse(Mt5NotificationSourceFilter.accepts(""))
    }
}
