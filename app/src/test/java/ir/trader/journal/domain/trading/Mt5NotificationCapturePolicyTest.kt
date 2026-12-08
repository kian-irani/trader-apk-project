package ir.trader.journal.domain.trading

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Mt5NotificationCapturePolicyTest {
    @Test
    fun requiresBothAndroidGrantAndInAppConsent() {
        assertFalse(Mt5NotificationCapturePolicy.canCapture(
            "net.metaquotes.metatrader5",
            androidListenerEnabled = false,
            inAppConsentEnabled = true,
        ))
        assertFalse(Mt5NotificationCapturePolicy.canCapture(
            "net.metaquotes.metatrader5",
            androidListenerEnabled = true,
            inAppConsentEnabled = false,
        ))
        assertFalse(Mt5NotificationCapturePolicy.canCapture(
            "net.metaquotes.metatrader5",
            androidListenerEnabled = false,
            inAppConsentEnabled = false,
        ))
        assertTrue(Mt5NotificationCapturePolicy.canCapture(
            "net.metaquotes.metatrader5",
            androidListenerEnabled = true,
            inAppConsentEnabled = true,
        ))
    }

    @Test
    fun rejectsNonMetaTraderPackagesEvenWhenBothGatesAreEnabled() {
        assertFalse(Mt5NotificationCapturePolicy.canCapture(
            "com.example.bank",
            androidListenerEnabled = true,
            inAppConsentEnabled = true,
        ))
        assertFalse(Mt5NotificationCapturePolicy.canCapture(
            "net.metaquotes.metatrader5.clone",
            androidListenerEnabled = true,
            inAppConsentEnabled = true,
        ))
    }
}
