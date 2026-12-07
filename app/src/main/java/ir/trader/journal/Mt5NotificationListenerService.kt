package ir.trader.journal

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import ir.trader.journal.data.TraderAppContainer
import ir.trader.journal.domain.trading.Mt5NotificationParser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.security.MessageDigest

/**
 * Read-only MT5 notification ingestion.
 *
 * The Android system binds this service only after Notification Access is granted. The
 * independent in-app consent flag is checked again for every notification. No raw text,
 * broker credentials, or order/position commands are persisted or executed.
 */
class Mt5NotificationListenerService : NotificationListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var container: TraderAppContainer

    override fun onCreate() {
        super.onCreate()
        container = TraderAppContainer(applicationContext)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (!isMetaTraderPackage(sbn.packageName)) return
        val notification = sbn.notification ?: return
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) return

        val extras = notification.extras ?: return
        val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString() ?: return
        val event = Mt5NotificationParser.parse(text, sbn.postTime) ?: return
        val deduplicationKey = deduplicationKey(event.accountTicket, event.eventKind.name, event.referenceTicket)

        serviceScope.launch {
            try {
                val settings = container.settings.settings.first()
                if (!settings.autoJournalEnabled) return@launch
                container.mt5NotificationInboxRepository.capture(
                    deduplicationKey = deduplicationKey,
                    event = event,
                    capturedAtEpochMillis = System.currentTimeMillis(),
                )
            } catch (_: Exception) {
                // Fail closed: malformed preferences or storage failures never trigger fallback ingestion.
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun isMetaTraderPackage(packageName: String): Boolean {
        val normalized = packageName.lowercase()
        return normalized.contains("metaquotes") || normalized.contains("metatrader")
    }

    private fun deduplicationKey(account: String, kind: String, ticket: String): String {
        val input = "$account:$kind:$ticket".toByteArray(Charsets.UTF_8)
        return MessageDigest.getInstance("SHA-256").digest(input).joinToString("") { "%02x".format(it) }
    }
}
