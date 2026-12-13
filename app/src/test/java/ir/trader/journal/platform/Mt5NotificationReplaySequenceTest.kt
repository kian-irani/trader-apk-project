package ir.trader.journal.platform

import androidx.room.Room
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.repository.Mt5NotificationInboxRepository
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5LevelChange
import ir.trader.journal.domain.trading.Mt5NotificationCaptureOutcome
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class Mt5NotificationReplaySequenceTest {
    private data class Fixture(
        val key: String,
        val text: String,
        val postedAtEpochMillis: Long,
    )

    @Test
    fun sequentialDeliveryKeepsTheWholeSyntheticOrderAndDealSequencePending() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val coordinator = coordinator(repository)

            fixtures().forEach { fixture ->
                assertEquals(
                    Mt5NotificationCaptureOutcome.CAPTURED,
                    capture(coordinator, fixture),
                )
            }

            assertPendingSequence(repository)
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun concurrentBatchDeliveryProducesTheSamePendingSequence() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val coordinator = coordinator(repository)

            val outcomes = coroutineScope {
                fixtures().map { fixture ->
                    async(Dispatchers.IO) { capture(coordinator, fixture) }
                }.awaitAll()
            }

            assertEquals(
                List(fixtures().size) { Mt5NotificationCaptureOutcome.CAPTURED },
                outcomes,
            )
            assertPendingSequence(repository)
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun reversedArrivalDoesNotChangeChronologicalPendingPresentation() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val coordinator = coordinator(repository)

            fixtures().asReversed().forEach { fixture ->
                assertEquals(
                    Mt5NotificationCaptureOutcome.CAPTURED,
                    capture(coordinator, fixture),
                )
            }

            assertPendingSequence(repository)
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun reconnectReplayWithSameNotificationIdentityIsDuplicateEvenWhenCaptureTimeChanges() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val coordinator = coordinator(repository)
            val sequence = fixtures()

            sequence.forEach { fixture ->
                assertEquals(
                    Mt5NotificationCaptureOutcome.CAPTURED,
                    capture(coordinator, fixture),
                )
            }

            sequence.asReversed().forEach { fixture ->
                assertEquals(
                    Mt5NotificationCaptureOutcome.DUPLICATE,
                    capture(
                        coordinator,
                        fixture,
                        capturedAtEpochMillis = fixture.postedAtEpochMillis + 86_400_000L,
                    ),
                )
            }

            assertPendingSequence(repository)
            assertEquals(sequence.size, repository.observeRecent().first().size)
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun unsupportedGroupedAndMalformedEventsAreRejectedWhileSupportedEventsStayPending() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val coordinator = coordinator(repository)
            val positionChange = Fixture(
                key = "position-change",
                text = "'111111': position buy 0.10 XAUUSD modified: sl: 2640.00, tp: 2670.00 -> sl: 2645.00, tp: 2680.00",
                postedAtEpochMillis = BASE_POSTED_AT + 4_000L,
            )
            val unsupported = listOf(
                Fixture(
                    key = "grouped-events",
                    text = "'111111': deal #910099 buy 0.10 XAUUSD at 2641.00 done\n'111111': deal #910100 sell 0.10 XAUUSD at 2650.00 done",
                    postedAtEpochMillis = BASE_POSTED_AT + 5_000L,
                ),
                Fixture(
                    key = "missing-ticket",
                    text = "'111111': deal # buy 0.10 XAUUSD at 2641.00 done",
                    postedAtEpochMillis = BASE_POSTED_AT + 6_000L,
                ),
            )

            unsupported.forEach { fixture ->
                assertEquals(
                    Mt5NotificationCaptureOutcome.REJECTED,
                    capture(coordinator, fixture),
                )
            }
            assertTrue(repository.observePending().first().isEmpty())

            assertEquals(
                Mt5NotificationCaptureOutcome.CAPTURED,
                capture(coordinator, positionChange),
            )
            val positionPending = repository.observePending().first().single()
            assertEquals(Mt5EventKind.POSITION_MODIFIED, positionPending.eventKind)
            val positionDetails = requireNotNull(positionPending.eventDetails)
            assertEquals(Mt5LevelChange.Set(2640.0), positionDetails.previousStopLoss)
            assertEquals(Mt5LevelChange.Set(2670.0), positionDetails.previousTakeProfit)
            assertEquals(Mt5LevelChange.Set(2645.0), positionDetails.updatedStopLoss)
            assertEquals(Mt5LevelChange.Set(2680.0), positionDetails.updatedTakeProfit)
            assertFalse(positionPending.reviewed)

            assertEquals(
                Mt5NotificationCaptureOutcome.CAPTURED,
                capture(coordinator, fixtures().first()),
            )
            val pending = repository.observePending().first()
            assertEquals(listOf("900001"), pending.filter { it.eventKind != Mt5EventKind.POSITION_MODIFIED }.map { it.referenceTicket })
            assertEquals(2, pending.size)
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
        } finally {
            database.close()
        }
    }

    private fun coordinator(repository: Mt5NotificationInboxRepository) =
        Mt5NotificationCaptureCoordinator(
            isAndroidListenerEnabled = { true },
            isInAppConsentEnabled = { true },
            persistParsedEvent = { key, event, capturedAt ->
                repository.capture(key, event, capturedAt)
            },
        )

    private suspend fun capture(
        coordinator: Mt5NotificationCaptureCoordinator,
        fixture: Fixture,
        capturedAtEpochMillis: Long = fixture.postedAtEpochMillis + 10L,
    ) = coordinator.capture(
        sourcePackage = SOURCE_PACKAGE,
        notificationKey = fixture.key,
        capturedAtEpochMillis = capturedAtEpochMillis,
        notificationPayload = {
            Mt5RawNotificationPayload(
                text = fixture.text,
                postedAtEpochMillis = fixture.postedAtEpochMillis,
            )
        },
    )

    private suspend fun assertPendingSequence(repository: Mt5NotificationInboxRepository) {
        val pending = repository.observePending().first()
        assertEquals(
            listOf("910002", "910001", "900001"),
            pending.map { it.referenceTicket },
        )
        assertTrue(pending.all { !it.reviewed })
        assertEquals(
            listOf("DEAL", "DEAL", "ORDER"),
            pending.map { it.eventKind.name },
        )
    }

    private fun fixtures() = listOf(
        Fixture(
            key = "notification-order-900001",
            text = "'111111': added order #900001 buy limit 0.10 XAUUSD at 2640.00",
            postedAtEpochMillis = BASE_POSTED_AT + 1_000L,
        ),
        Fixture(
            key = "notification-deal-910001",
            text = "'111111': deal #910001 buy 0.10 XAUUSD at 2641.00 done, based on order #900001",
            postedAtEpochMillis = BASE_POSTED_AT + 2_000L,
        ),
        Fixture(
            key = "notification-deal-910002",
            text = "'111111': deal #910002 sell 0.10 XAUUSD at 2650.00 done, profit: 9.00 USD, based on order #900001",
            postedAtEpochMillis = BASE_POSTED_AT + 3_000L,
        ),
    )

    private fun newDatabase() = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(),
        TraderDatabase::class.java,
    ).allowMainThreadQueries().build()

    private companion object {
        const val SOURCE_PACKAGE = "net.metaquotes.metatrader5"
        const val BASE_POSTED_AT = 1_800_000_000_000L
    }
}
