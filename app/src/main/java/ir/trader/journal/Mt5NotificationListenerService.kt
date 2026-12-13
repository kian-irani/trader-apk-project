package ir.trader.journal

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import ir.trader.journal.data.local.DatabaseFactory
import ir.trader.journal.data.repository.Mt5NotificationInboxRepository
import ir.trader.journal.data.repository.Mt5NotificationImportRepository
import ir.trader.journal.data.settings.AppSettingsRepository
import ir.trader.journal.data.settings.Mt5CaptureStatusRepository
import ir.trader.journal.domain.trading.Mt5CaptureWarning
import ir.trader.journal.domain.trading.Mt5NotificationCaptureOutcome
import ir.trader.journal.domain.trading.Mt5NotificationSourceFilter
import ir.trader.journal.platform.Mt5NotificationCaptureCoordinator
import ir.trader.journal.platform.Mt5RawNotificationPayload
import ir.trader.journal.platform.NotificationListenerAccess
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
 * Android grants listener access at OS level. The capture coordinator applies a second,
 * in-app consent gate and an exact source-package allowlist before reading notification text.
 * Raw text is transient: only validated structured fields and a one-way deduplication digest
 * reach Room. Queue/storage warnings are persisted separately from the Room inbox.
 */
class Mt5NotificationListenerService : NotificationListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var settings: AppSettingsRepository
    private lateinit var inbox: Mt5NotificationInboxRepository
    private lateinit var importRepository: Mt5NotificationImportRepository
    private lateinit var captureStatus: Mt5CaptureStatusRepository
    private lateinit var captureCoordinator: Mt5NotificationCaptureCoordinator

    override fun onCreate() {
        super.onCreate()
        settings = AppSettingsRepository(applicationContext)
        val database = DatabaseFactory.get(applicationContext)
        inbox = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
        importRepository = Mt5NotificationImportRepository(database)
        captureStatus = Mt5CaptureStatusRepository(applicationContext)
        captureCoordinator = Mt5NotificationCaptureCoordinator(
            isAndroidListenerEnabled = {
                NotificationListenerAccess.isEnabled(applicationContext)
            },
            isInAppConsentEnabled = {
                settings.settings.first().autoJournalEnabled
            },
            persistParsedEvent = { deduplicationKey, event, capturedAtEpochMillis ->
                val outcome = inbox.capture(deduplicationKey, event, capturedAtEpochMillis)
                if (outcome == Mt5NotificationCaptureOutcome.CAPTURED &&
                    NotificationListenerAccess.isEnabled(applicationContext) &&
                    settings.settings.first().autoJournalEnabled
                ) {
                    // The coordinator already checked both gates before reading/parsing text.
                    // Re-check them immediately before the transactional automatic journal write.
                    importRepository.autoApplyByDeduplicationKey(deduplicationKey)
                }
                outcome
            },
        )
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        // Android may replay active notifications after reconnect/restart. The stable digest
        // and Room unique key make replay idempotent.
        runCatching { activeNotifications?.forEach(::capture) }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        capture(sbn)
    }

    private fun capture(sbn: StatusBarNotification) {
        // Keep a cheap exact-package guard at the Android callback boundary as defense in depth.
        if (!Mt5NotificationSourceFilter.accepts(sbn.packageName)) return
        serviceScope.launch {
            try {
                val outcome = captureCoordinator.capture(
                    sourcePackage = sbn.packageName,
                    notificationKey = sbn.key,
                    capturedAtEpochMillis = System.currentTimeMillis(),
                    notificationPayload = {
                        // This supplier is invoked only after both initial capture gates pass.
                        val notification = sbn.notification
                        if (notification == null ||
                            (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0
                        ) {
                            null
                        } else {
                            val extras = notification.extras
                            val text = extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
                                ?: extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                            text?.let {
                                val postedAt = notification.`when`.takeIf { value -> value > 0L }
                                    ?: sbn.postTime
                                Mt5RawNotificationPayload(
                                    text = it,
                                    postedAtEpochMillis = postedAt,
                                )
                            }
                        }
                    },
                )
                when (outcome) {
                    Mt5NotificationCaptureOutcome.CAPTURED -> captureStatus.clearWarning()
                    Mt5NotificationCaptureOutcome.QUEUE_FULL ->
                        captureStatus.recordWarning(Mt5CaptureWarning.QUEUE_FULL)
                    Mt5NotificationCaptureOutcome.DUPLICATE,
                    Mt5NotificationCaptureOutcome.REJECTED -> Unit
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                // Keep the system-bound listener alive. Persist only a generic warning code;
                // raw notification content and exception messages are intentionally not logged.
                recordStorageWarning()
            }
        }
    }

    private suspend fun recordStorageWarning() {
        try {
            captureStatus.recordWarning(Mt5CaptureWarning.STORAGE_ERROR)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // The independent warning store may itself be unavailable; never crash the listener.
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
}
