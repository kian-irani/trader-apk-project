package ir.trader.journal.domain.trading

/**
 * Fail-closed capture policy: both independent Android permission and in-app consent must
 * remain enabled, and only the exact supported MetaTrader package may be inspected.
 */
object Mt5NotificationCapturePolicy {
    fun canCapture(
        sourcePackage: String,
        androidListenerEnabled: Boolean,
        inAppConsentEnabled: Boolean,
    ): Boolean = androidListenerEnabled &&
        inAppConsentEnabled &&
        Mt5NotificationSourceFilter.accepts(sourcePackage)
}
