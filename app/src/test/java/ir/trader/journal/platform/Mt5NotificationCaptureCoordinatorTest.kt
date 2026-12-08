package ir.trader.journal.platform

import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5NotificationCaptureOutcome
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5TradeSide
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class Mt5NotificationCaptureCoordinatorTest {
    private val sourcePackage = "net.metaquotes.metatrader5"
    private val rawTradeNotification =
        "'123456': deal #987 buy 0.10 XAUUSD at 2650.50 profit: 4.20 USD"
    private val postedAt = 1_800_000_000_000L
    private val capturedAt = postedAt + 10L

    @Test
    fun unrelatedPackagesAreRejectedBeforeCheckingConsentOrReadingPayload() = runBlocking {
        var androidChecks = 0
        var consentChecks = 0
        var payloadReads = 0
        var writes = 0
        val coordinator = coordinator(
            androidGrant = { androidChecks++; true },
            consent = { consentChecks++; true },
            persist = { _, _, _ -> writes++; Mt5NotificationCaptureOutcome.CAPTURED },
        )

        val captured = coordinator.capture(
            sourcePackage = "com.example.bank",
            notificationKey = "bank-notification",
            capturedAtEpochMillis = capturedAt,
            notificationPayload = { payloadReads++; payload(rawTradeNotification) },
        )

        assertEquals(Mt5NotificationCaptureOutcome.REJECTED, captured)
        assertEquals(0, androidChecks)
        assertEquals(0, consentChecks)
        assertEquals(0, payloadReads)
        assertEquals(0, writes)
    }

    @Test
    fun disabledAndroidGrantPreventsConsentReadAndPayloadInspection() = runBlocking {
        var androidChecks = 0
        var consentChecks = 0
        var payloadReads = 0
        var writes = 0
        val coordinator = coordinator(
            androidGrant = { androidChecks++; false },
            consent = { consentChecks++; true },
            persist = { _, _, _ -> writes++; Mt5NotificationCaptureOutcome.CAPTURED },
        )

        val captured = coordinator.capture(
            sourcePackage,
            "notification-1",
            capturedAt,
            notificationPayload = { payloadReads++; payload(rawTradeNotification) },
        )

        assertEquals(Mt5NotificationCaptureOutcome.REJECTED, captured)
        assertEquals(1, androidChecks)
        assertEquals(0, consentChecks)
        assertEquals(0, payloadReads)
        assertEquals(0, writes)
    }

    @Test
    fun disabledInAppConsentPreventsPayloadInspection() = runBlocking {
        var payloadReads = 0
        var writes = 0
        val coordinator = coordinator(
            androidGrant = { true },
            consent = { false },
            persist = { _, _, _ -> writes++; Mt5NotificationCaptureOutcome.CAPTURED },
        )

        val captured = coordinator.capture(
            sourcePackage,
            "notification-2",
            capturedAt,
            notificationPayload = { payloadReads++; payload(rawTradeNotification) },
        )

        assertEquals(Mt5NotificationCaptureOutcome.REJECTED, captured)
        assertEquals(0, payloadReads)
        assertEquals(0, writes)
    }

    @Test
    fun consentAndAndroidGrantAreCheckedAgainAfterParsingBeforePersistence() = runBlocking {
        var androidChecks = 0
        var writes = 0
        val coordinator = coordinator(
            androidGrant = { ++androidChecks == 1 },
            consent = { true },
            persist = { _, _, _ -> writes++; Mt5NotificationCaptureOutcome.CAPTURED },
        )

        val captured = coordinator.capture(
            sourcePackage,
            "notification-revoked",
            capturedAt,
            notificationPayload = { payload(rawTradeNotification) },
        )

        assertEquals(Mt5NotificationCaptureOutcome.REJECTED, captured)
        assertEquals(2, androidChecks)
        assertEquals(0, writes)
    }

    @Test
    fun inAppConsentRevokedAfterParsingPreventsPersistence() = runBlocking {
        var consentChecks = 0
        var writes = 0
        val coordinator = coordinator(
            androidGrant = { true },
            consent = { ++consentChecks == 1 },
            persist = { _, _, _ -> writes++; Mt5NotificationCaptureOutcome.CAPTURED },
        )

        val captured = coordinator.capture(
            sourcePackage,
            "notification-consent-revoked",
            capturedAt,
            notificationPayload = { payload(rawTradeNotification) },
        )

        assertEquals(Mt5NotificationCaptureOutcome.REJECTED, captured)
        assertEquals(2, consentChecks)
        assertEquals(0, writes)
    }

    @Test
    fun malformedOrMissingPayloadDoesNotReachPersistence() = runBlocking {
        var writes = 0
        val coordinator = coordinator(
            androidGrant = { true },
            consent = { true },
            persist = { _, _, _ -> writes++; Mt5NotificationCaptureOutcome.CAPTURED },
        )

        val malformed = coordinator.capture(
            sourcePackage,
            "malformed",
            capturedAt,
            notificationPayload = { payload("Balance: 1000 USD") },
        )
        val missing = coordinator.capture(
            sourcePackage,
            "missing",
            capturedAt,
            notificationPayload = { null },
        )

        assertEquals(Mt5NotificationCaptureOutcome.REJECTED, malformed)
        assertEquals(Mt5NotificationCaptureOutcome.REJECTED, missing)
        assertEquals(0, writes)
    }

    @Test
    fun reconnectReplayAfterLongDelayProducesTheSameDeduplicationKeyAndPersistsOnlyOnce() = runBlocking {
        val persistedKeys = linkedSetOf<String>()
        val persistedEvents = mutableListOf<Mt5NotificationEvent>()
        var persistenceAttempts = 0
        val coordinator = coordinator(
            androidGrant = { true },
            consent = { true },
            persist = { key, event, _ ->
                persistenceAttempts += 1
                if (persistedKeys.add(key)) {
                    persistedEvents += event
                    Mt5NotificationCaptureOutcome.CAPTURED
                } else {
                    Mt5NotificationCaptureOutcome.DUPLICATE
                }
            },
        )

        val first = coordinator.capture(
            sourcePackage,
            "android-notification-key",
            capturedAt,
            notificationPayload = { payload(rawTradeNotification) },
        )
        val replay = coordinator.capture(
            sourcePackage,
            "android-notification-key",
            capturedAt + 24L * 60L * 60L * 1000L,
            notificationPayload = { payload(rawTradeNotification) },
        )

        assertEquals(Mt5NotificationCaptureOutcome.CAPTURED, first)
        assertEquals(Mt5NotificationCaptureOutcome.DUPLICATE, replay)
        assertEquals(2, persistenceAttempts)
        assertEquals(1, persistedKeys.size)
        assertEquals(1, persistedEvents.size)
        assertEquals(Mt5EventKind.DEAL, persistedEvents.first().eventKind)
        assertEquals(Mt5TradeSide.BUY, persistedEvents.first().side)
        assertEquals("XAUUSD", persistedEvents.first().symbol)
    }

    @Test
    fun queueFullOutcomeIsReturnedToTheListenerForUserVisibleHandling() = runBlocking {
        val coordinator = coordinator(
            androidGrant = { true },
            consent = { true },
            persist = { _, _, _ -> Mt5NotificationCaptureOutcome.QUEUE_FULL },
        )

        val outcome = coordinator.capture(
            sourcePackage,
            "queue-full-key",
            capturedAt,
            notificationPayload = { payload(rawTradeNotification) },
        )

        assertEquals(Mt5NotificationCaptureOutcome.QUEUE_FULL, outcome)
    }

    @Test(expected = IllegalStateException::class)
    fun persistenceFailuresPropagateToTheListenerErrorHandler() = runBlocking<Unit> {
        val coordinator = coordinator(
            androidGrant = { true },
            consent = { true },
            persist = { _, _, _ -> throw IllegalStateException("database unavailable") },
        )

        coordinator.capture(
            sourcePackage,
            "storage-failure-key",
            capturedAt,
            notificationPayload = { payload(rawTradeNotification) },
        )
    }

    @Test
    fun blankKeyOrInvalidCaptureTimestampIsRejectedBeforePayloadRead() = runBlocking {
        var payloadReads = 0
        var writes = 0
        val coordinator = coordinator(
            androidGrant = { true },
            consent = { true },
            persist = { _, _, _ -> writes++; Mt5NotificationCaptureOutcome.CAPTURED },
        )

        val blankKey = coordinator.capture(
            sourcePackage,
            " ",
            capturedAt,
            notificationPayload = { payloadReads++; payload(rawTradeNotification) },
        )
        val invalidCaptureTime = coordinator.capture(
            sourcePackage,
            "valid-key",
            0L,
            notificationPayload = { payloadReads++; payload(rawTradeNotification) },
        )

        assertEquals(Mt5NotificationCaptureOutcome.REJECTED, blankKey)
        assertEquals(Mt5NotificationCaptureOutcome.REJECTED, invalidCaptureTime)
        assertEquals(0, payloadReads)
        assertEquals(0, writes)
    }

    @Test(expected = CancellationException::class)
    fun cancellationFromConsentReadIsNotConvertedIntoAnOrdinaryCaptureFailure() = runBlocking<Unit> {
        val coordinator = coordinator(
            androidGrant = { true },
            consent = { throw CancellationException("listener disconnected") },
            persist = { _, _, _ -> Mt5NotificationCaptureOutcome.CAPTURED },
        )

        coordinator.capture(
            sourcePackage,
            "cancelled",
            capturedAt,
            notificationPayload = { payload(rawTradeNotification) },
        )
    }

    private fun coordinator(
        androidGrant: () -> Boolean,
        consent: suspend () -> Boolean,
        persist: suspend (String, Mt5NotificationEvent, Long) -> Mt5NotificationCaptureOutcome,
    ) = Mt5NotificationCaptureCoordinator(
        isAndroidListenerEnabled = androidGrant,
        isInAppConsentEnabled = consent,
        persistParsedEvent = persist,
    )

    private fun payload(text: String) = Mt5RawNotificationPayload(
        text = text,
        postedAtEpochMillis = postedAt,
    )
}
