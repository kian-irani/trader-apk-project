package ir.trader.journal

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import ir.trader.journal.data.local.DatabaseFactory
import ir.trader.journal.data.repository.Mt5NotificationInboxRepository
import ir.trader.journal.data.settings.AppSettingsRepository
import ir.trader.journal.domain.trading.Mt5NotificationParser
import ir.trader.journal.domain.trading.Mt5NotificationCapturePolicy
import ir.trader.journal.domain.trading.Mt5NotificationSourceFilter
import ir.trader.journal.platform.NotificationListenerAccess
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Native MT5-only notification bridge.
 *
 * Android grants listener access at OS level. This service applies a second, in-app consent
 * gate and an exact source-package allowlist before reading notification content. Raw text is
 * transient: only validated structured fields and a one-way deduplication digest reach Room.
 */
class Mt5NotificationListenerService : NotificationListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var settings: AppSettingsRepository
    private lateinit var inbox: Mt5NotificationInboxRepository

    override fun onCreate() {
        super.onCreate()
        settings = AppSettingsRepository(applicationContext)
        inbox = Mt5NotificationInboxRepository(
            DatabaseFactory.get(applicationContext).mt5NotificationInboxDao(),
        )
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        runCatching { activeNotifications?.forEach(::capture) }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        capture(sbn)
    }

    private fun capture(sbn: StatusBarNotification) {
        if (!Mt5NotificationSourceFilter.accepts(sbn.packageName)) return
        serviceScope.launch {
            try {
                // Check both independent gates before inspecting notification content.
                val initialInAppConsent = settings.settings.first().autoJournalEnabled
                if (!Mt5NotificationCapturePolicy.canCapture(
                        sbn.packageName,
                        NotificationListenerAccess.isEnabled(applicationContext),
                        initialInAppConsent,
                    )
                ) return@launch

                val notification = sbn.notification ?: return@launch
                if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return@launch
                val extras = notification.extras ?: return@launch
                val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
                    ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                    ?: return@launch
                val postedAt = notification.`when`.takeIf { it > 0L } ?: sbn.postTime
                val event = Mt5NotificationParser.parse(text, postedAt) ?: return@launch

                // Re-check both gates immediately before persistence. Revocation while parsing
                // must prevent this callback from creating a new inbox row.
                val finalInAppConsent = settings.settings.first().autoJournalEnabled
                if (!Mt5NotificationCapturePolicy.canCapture(
                        sbn.packageName,
                        NotificationListenerAccess.isEnabled(applicationContext),
                        finalInAppConsent,
                    )
                ) return@launch
                val deduplicationKey = digest(sbn.packageName, sbn.key, postedAt, text)
                inbox.capture(
                    deduplicationKey = deduplicationKey,
                    event = event,
                    capturedAtEpochMillis = System.currentTimeMillis(),
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Notification callbacks must not crash the system-bound listener service.
                // Raw notification content is intentionally never written to logs.
            }
        }
    }

    override fun onListenerDisconnected() {
        // Drop queued callbacks immediately when Android revokes/disconnects listener access.
        serviceScope.coroutineContext.cancelChildren()
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun digest(packageName: String, notificationKey: String, postedAt: Long, text: String): String {
        val input = listOf(packageName, notificationKey, postedAt.toString(), text)
            .joinToString(separator = "\u0000")
            .toByteArray(StandardCharsets.UTF_8)
        return MessageDigest.getInstance("SHA-256").digest(input).joinToString("") {
            (it.toInt() and 0xff).toString(16).padStart(2, '0')
        }
    }
}
