package ir.trader.journal.data

import androidx.room.Room
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.repository.Mt5NotificationInboxRepository
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5LevelChange
import ir.trader.journal.domain.trading.Mt5NotificationCaptureOutcome
import ir.trader.journal.domain.trading.Mt5NotificationParser
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class Mt5NotificationInboxRepositoryTest {
    @Test
    fun captureIsIdempotentAndStoresOnlyParsedFields() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val event = Mt5NotificationParser.parse(
                "'123456': deal #987 buy 0.10 XAUUSD at 2650.50 profit: 4.20 USD",
                1_800_000_000_000L,
            )!!

            assertEquals(Mt5NotificationCaptureOutcome.CAPTURED, repository.capture("notification-key-1", event, 1_800_000_000_010L))
            assertEquals(Mt5NotificationCaptureOutcome.DUPLICATE, repository.capture("notification-key-1", event, 1_800_000_000_020L))

            val saved = repository.observePending().first().single()
            assertEquals("XAUUSD", saved.symbol)
            assertEquals("987", saved.referenceTicket)
            assertEquals(4.20, saved.profit!!, 0.000001)
            assertEquals(2_650.50, saved.price!!, 0.000001)
            assertFalse(saved.reviewed)
        } finally {
            database.close()
        }
    }


    @Test
    fun capturesMarketOrderWithNullPriceWithoutSubstitutingZero() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val event = Mt5NotificationParser.parse(
                "'123456': added order #992 buy 0.02 BTCUSD at market sl: 43877.70 tp: 41452.12",
                1_800_000_000_000L,
            )!!

            assertEquals(Mt5NotificationCaptureOutcome.CAPTURED, repository.capture("market-null-price", event, 1_800_000_000_010L))
            val saved = repository.observePending().first().single()
            assertEquals(Mt5EventKind.ORDER, saved.eventKind)
            assertNull(saved.price)
            assertFalse(saved.reviewed)
        } finally {
            database.close()
        }
    }

    @Test
    fun pendingQueueRejectsOverflowAndNeverEvictsUnreviewedEvents() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            repeat(500) { index ->
                val postedAt = 1_800_000_000_000L + index
                val event = Mt5NotificationParser.parse(
                    "'123456': deal #$index sell 0.01 EURUSD at 1.07500 profit: 1.00 USD",
                    postedAt,
                )!!
                assertEquals(
                    Mt5NotificationCaptureOutcome.CAPTURED,
                    repository.capture("notification-key-$index", event, postedAt + 1),
                )
            }

            val overflowEvent = Mt5NotificationParser.parse(
                "'123456': deal #500 sell 0.01 EURUSD at 1.07500 profit: 1.00 USD",
                1_800_000_000_500L,
            )!!
            assertEquals(
                Mt5NotificationCaptureOutcome.DUPLICATE,
                repository.capture(
                    "notification-key-0",
                    Mt5NotificationParser.parse(
                        "'123456': deal #0 sell 0.01 EURUSD at 1.07500 profit: 1.00 USD",
                        1_800_000_000_000L,
                    )!!,
                    1_800_000_000_600L,
                ),
            )
            assertEquals(
                Mt5NotificationCaptureOutcome.QUEUE_FULL,
                repository.capture("notification-key-500", overflowEvent, 1_800_000_000_501L),
            )

            val pending = repository.observePending().first()
            assertEquals(500, pending.size)
            assertTrue(pending.any { it.referenceTicket == "0" })
            assertFalse(pending.any { it.referenceTicket == "500" })
            assertEquals(500, repository.observeRecent(600).first().size)
        } finally {
            database.close()
        }
    }

    @Test
    fun reviewingAnEventFreesCapacityWithoutDeletingOtherPendingEvents() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            var lastPendingId = ""
            repeat(500) { index ->
                val postedAt = 1_800_000_000_000L + index
                val event = Mt5NotificationParser.parse(
                    "'123456': deal #$index buy 0.01 XAUUSD at 2650.50",
                    postedAt,
                )!!
                assertEquals(
                    Mt5NotificationCaptureOutcome.CAPTURED,
                    repository.capture("capacity-key-$index", event, postedAt + 1),
                )
                if (index == 499) lastPendingId = repository.observePending().first().first { it.referenceTicket == "499" }.id
            }

            assertTrue(repository.markReviewed(lastPendingId))
            val nextEvent = Mt5NotificationParser.parse(
                "'123456': deal #500 buy 0.01 XAUUSD at 2650.50",
                1_800_000_000_500L,
            )!!
            assertEquals(
                Mt5NotificationCaptureOutcome.CAPTURED,
                repository.capture("capacity-key-500", nextEvent, 1_800_000_000_501L),
            )

            val pending = repository.observePending().first()
            assertEquals(500, pending.size)
            assertTrue(pending.any { it.referenceTicket == "0" })
            assertFalse(pending.any { it.referenceTicket == "499" })
            assertTrue(pending.any { it.referenceTicket == "1" })
            assertTrue(pending.any { it.referenceTicket == "500" })
            assertEquals(1, repository.observeRecent(500).first().count { it.reviewed })
        } finally {
            database.close()
        }
    }


    @Test
    fun editPendingEventUpdatesStructuredFieldsAndClosesReview() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val original = Mt5NotificationParser.parse(
                "'123456': deal #987 buy 0.10 XAUUSD at 2650.50 sl: 2640.00 tp: 2670.00 profit: 4.20 USD",
                1_800_000_000_000L,
            )!!
            assertEquals(Mt5NotificationCaptureOutcome.CAPTURED, repository.capture("notification-key-edit", original, 1_800_000_000_010L))
            val pendingId = repository.observePending().first().single().id

            val corrected = original.copy(
                symbol = "eurusd",
                price = 1.0800,
                stopLoss = 1.0700,
                takeProfit = 1.0900,
                profit = 3.5,
                profitCurrency = "eur",
            )
            assertTrue(repository.editPending(pendingId, corrected))
            assertFalse(repository.editPending(pendingId, corrected))
            assertTrue(repository.observePending().first().isEmpty())

            val saved = repository.observeRecent().first().single()
            assertEquals("EURUSD", saved.symbol)
            assertEquals(1.0800, saved.price!!, 0.000001)
            assertEquals(3.5, saved.profit!!, 0.000001)
            assertEquals("EUR", saved.profitCurrency)
            assertTrue(saved.reviewed)
        } finally {
            database.close()
        }
    }

    @Test
    fun invalidEditDoesNotChangePendingEvent() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val original = Mt5NotificationParser.parse(
                "'123456': deal #988 buy 0.10 XAUUSD at 2650.50",
                1_800_000_000_000L,
            )!!
            assertEquals(Mt5NotificationCaptureOutcome.CAPTURED, repository.capture("notification-key-invalid-edit", original, 1_800_000_000_010L))
            val pendingId = repository.observePending().first().single().id

            assertFalse(repository.editPending(pendingId, original.copy(volume = -0.1)))
            val stillPending = repository.observePending().first().single()
            assertEquals("XAUUSD", stillPending.symbol)
            assertFalse(stillPending.reviewed)
        } finally {
            database.close()
        }
    }

    @Test
    fun markReviewedIsIdempotentAndOnlyTransitionsPendingItems() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val event = Mt5NotificationParser.parse(
                "'123456': deal #989 sell 0.10 XAUUSD at 2650.50",
                1_800_000_000_000L,
            )!!
            assertEquals(Mt5NotificationCaptureOutcome.CAPTURED, repository.capture("notification-key-review", event, 1_800_000_000_010L))
            val id = repository.observePending().first().single().id

            assertTrue(repository.markReviewed(id))
            assertFalse(repository.markReviewed(id))
            assertTrue(repository.observePending().first().isEmpty())
            assertTrue(repository.observeRecent().first().single().reviewed)
        } finally {
            database.close()
        }
    }

    @Test
    fun clearReviewedHistoryPreservesPendingEvents() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val pendingEvent = Mt5NotificationParser.parse(
                "'123456': deal #990 buy 0.10 XAUUSD at 2650.50",
                1_800_000_000_000L,
            )!!
            val reviewedEvent = Mt5NotificationParser.parse(
                "'123456': deal #991 sell 0.10 EURUSD at 1.07500",
                1_800_000_000_100L,
            )!!
            assertEquals(Mt5NotificationCaptureOutcome.CAPTURED, repository.capture("pending-to-keep", pendingEvent, 1_800_000_000_010L))
            assertEquals(Mt5NotificationCaptureOutcome.CAPTURED, repository.capture("reviewed-to-clear", reviewedEvent, 1_800_000_000_110L))
            val reviewedId = repository.observePending().first().first { it.referenceTicket == "991" }.id
            assertTrue(repository.markReviewed(reviewedId))

            repository.clearReviewedHistory()

            val remainingPending = repository.observePending().first()
            assertEquals(1, remainingPending.size)
            assertEquals("990", remainingPending.single().referenceTicket)
            assertEquals(1, repository.observeRecent().first().size)
        } finally {
            database.close()
        }
    }

    @Test
    fun captureRejectsBlankDeduplicationKeyAndInvalidCaptureTimestamp() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val event = Mt5NotificationParser.parse(
                "'123456': deal #992 buy 0.10 XAUUSD at 2650.50",
                1_800_000_000_000L,
            )!!

            assertEquals(Mt5NotificationCaptureOutcome.REJECTED, repository.capture(" ", event, 1_800_000_000_010L))
            assertEquals(Mt5NotificationCaptureOutcome.REJECTED, repository.capture("valid-key", event, 0L))
            assertEquals(Mt5NotificationCaptureOutcome.REJECTED, repository.capture("valid-key", event, -1L))
            assertTrue(repository.observePending().first().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun invalidTradeGeometryAndMetadataCannotCloseOrMutatePendingReview() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val original = Mt5NotificationParser.parse(
                "'123456': deal #993 buy 0.10 XAUUSD at 2650.50 sl: 2640.00 tp: 2670.00",
                1_800_000_000_000L,
            )!!
            assertEquals(
                Mt5NotificationCaptureOutcome.CAPTURED,
                repository.capture("notification-key-geometry", original, 1_800_000_000_010L),
            )
            val pendingId = repository.observePending().first().single().id

            assertFalse(repository.editPending(pendingId, original.copy(stopLoss = 2660.0)))
            assertFalse(repository.editPending(pendingId, original.copy(takeProfit = 2640.0)))
            assertFalse(repository.editPending(pendingId, original.copy(accountTicket = "not-a-ticket")))
            assertFalse(repository.editPending(pendingId, original.copy(profitCurrency = "USDT")))

            val unchanged = repository.observePending().first().single()
            assertEquals("993", unchanged.referenceTicket)
            assertEquals("XAUUSD", unchanged.symbol)
            assertEquals(2650.50, unchanged.price!!, 0.000001)
            assertEquals(2640.00, unchanged.stopLoss!!, 0.000001)
            assertEquals(2670.00, unchanged.takeProfit!!, 0.000001)
            assertFalse(unchanged.reviewed)
        } finally {
            database.close()
        }
    }

    private fun newDatabase() = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(),
        TraderDatabase::class.java,
    ).allowMainThreadQueries().build()

    @Test
    fun capturesPositionModifiedAndPersistsEveryBeforeAndAfterLevelForReview() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val event = Mt5NotificationParser.parse(
                "'91616169': position sell 0.02 BTCUSD modified: sl: 1, tp: 2 -> sl: 3, tp: 4",
                1_800_000_000_000L,
            )!!

            assertEquals(Mt5EventKind.POSITION_MODIFIED, event.eventKind)
            assertEquals(
                Mt5NotificationCaptureOutcome.CAPTURED,
                repository.capture("position-modified-notification", event, 1_800_000_000_010L),
            )

            val pending = repository.observePending().first().single()
            val details = requireNotNull(pending.eventDetails)
            assertEquals(Mt5LevelChange.Set(1.0), details.previousStopLoss)
            assertEquals(Mt5LevelChange.Set(2.0), details.previousTakeProfit)
            assertEquals(Mt5LevelChange.Set(3.0), details.updatedStopLoss)
            assertEquals(Mt5LevelChange.Set(4.0), details.updatedTakeProfit)
            assertFalse(pending.reviewed)

            val stored = database.mt5NotificationInboxDao().getById(pending.id)!!
            assertTrue(stored.eventDetailsJson.orEmpty().contains("\"previousStopLoss\""))
            assertFalse(stored.eventDetailsJson.orEmpty().contains("position sell 0.02 BTCUSD"))
            assertTrue(repository.observeRecent().first().single().eventDetails != null)
        } finally {
            database.close()
        }
    }

    @Test
    fun positionModifiedRemainsPendingAndNeverMutatesTheTradeJournal() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            val event = Mt5NotificationParser.parse(
                "'91616169': position sell 0.02 BTCUSD modified: sl: 1, tp: 2 -> sl: 3, tp: 4",
                1_800_000_000_000L,
            )!!

            assertEquals(
                Mt5NotificationCaptureOutcome.CAPTURED,
                repository.capture("position-modified", event, 1_800_000_000_010L),
            )
            val pending = repository.observePending().first()
            assertEquals(1, pending.size)
            assertEquals(Mt5EventKind.POSITION_MODIFIED, pending.single().eventKind)
            assertFalse(pending.single().reviewed)
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
            assertEquals(1, repository.observeRecent().first().size)
        } finally {
            database.close()
        }
    }

}
