package ir.trader.journal.platform

import ir.trader.journal.domain.trading.Mt5NotificationCaptureOutcome
import ir.trader.journal.domain.trading.Mt5NotificationCapturePolicy
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5NotificationParser
import ir.trader.journal.domain.trading.Mt5NotificationSourceFilter
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

/**
 * Coordinates the fail-closed MT5 notification capture sequence.
 *
 * The raw platform payload is supplied lazily so unrelated packages and callbacks received
 * while either consent gate is disabled are rejected before notification text is inspected.
 * Both gates are checked again after parsing and immediately before persistence.
 */
internal class Mt5NotificationCaptureCoordinator(
    private val isAndroidListenerEnabled: () -> Boolean,
    private val isInAppConsentEnabled: suspend () -> Boolean,
    private val persistParsedEvent: suspend (
        deduplicationKey: String,
        event: Mt5NotificationEvent,
        capturedAtEpochMillis: Long,
    ) -> Mt5NotificationCaptureOutcome,
) {
    suspend fun capture(
        sourcePackage: String,
        notificationKey: String,
        capturedAtEpochMillis: Long,
        notificationPayload: () -> Mt5RawNotificationPayload?,
    ): Mt5NotificationCaptureOutcome {
        if (!Mt5NotificationSourceFilter.accepts(sourcePackage)) return Mt5NotificationCaptureOutcome.REJECTED
        if (notificationKey.isBlank() || capturedAtEpochMillis <= 0L) return Mt5NotificationCaptureOutcome.REJECTED
        if (!hasCaptureConsent(sourcePackage)) return Mt5NotificationCaptureOutcome.REJECTED

        // Do not access Android notification extras until the initial consent check passes.
        val payload = notificationPayload() ?: return Mt5NotificationCaptureOutcome.REJECTED
        if (payload.postedAtEpochMillis <= 0L || payload.text.isBlank()) return Mt5NotificationCaptureOutcome.REJECTED
        val event = Mt5NotificationParser.parse(payload.text, payload.postedAtEpochMillis)
            ?: return Mt5NotificationCaptureOutcome.REJECTED

        // Re-check after parsing. Revocation while parsing must prevent any Room write.
        if (!hasCaptureConsent(sourcePackage)) return Mt5NotificationCaptureOutcome.REJECTED

        val deduplicationKey = digest(
            packageName = sourcePackage,
            notificationKey = notificationKey,
            postedAt = payload.postedAtEpochMillis,
            text = payload.text,
        )
        return persistParsedEvent(deduplicationKey, event, capturedAtEpochMillis)
    }

    private suspend fun hasCaptureConsent(sourcePackage: String): Boolean {
        // Check the Android-level grant first. Kotlin evaluates function arguments eagerly,
        // so passing both lambdas directly to canCapture would read in-app settings even
        // after the OS-level permission had already been revoked.
        if (!isAndroidListenerEnabled()) return false
        val inAppConsentEnabled = isInAppConsentEnabled()
        return Mt5NotificationCapturePolicy.canCapture(
            sourcePackage = sourcePackage,
            androidListenerEnabled = true,
            inAppConsentEnabled = inAppConsentEnabled,
        )
    }

    private fun digest(
        packageName: String,
        notificationKey: String,
        postedAt: Long,
        text: String,
    ): String {
        val input = listOf(packageName, notificationKey, postedAt.toString(), text)
            .joinToString(separator = "\u0000")
            .toByteArray(StandardCharsets.UTF_8)
        return MessageDigest.getInstance("SHA-256").digest(input).joinToString("") {
            (it.toInt() and 0xff).toString(16).padStart(2, '0')
        }
    }
}

/** Short-lived projection of platform notification content. Never persist or log this value. */
internal data class Mt5RawNotificationPayload(
    val text: String,
    val postedAtEpochMillis: Long,
)
