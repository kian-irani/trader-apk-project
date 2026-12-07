package ir.trader.journal.data

import androidx.room.Room
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.repository.Mt5NotificationInboxRepository
import ir.trader.journal.domain.trading.Mt5NotificationParser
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

            assertTrue(repository.capture("notification-key-1", event, 1_800_000_000_010L))
            assertFalse(repository.capture("notification-key-1", event, 1_800_000_000_020L))

            val saved = repository.observePending().first().single()
            assertEquals("XAUUSD", saved.symbol)
            assertEquals("987", saved.referenceTicket)
            assertEquals(4.20, saved.profit!!, 0.000001)
            assertEquals("PENDING", saved.reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun inboxRetentionIsBoundedToFiveHundredEvents() = runBlocking {
        val database = newDatabase()
        try {
            val repository = Mt5NotificationInboxRepository(database.mt5NotificationInboxDao())
            repeat(510) { index ->
                val postedAt = 1_800_000_000_000L + index
                val event = Mt5NotificationParser.parse(
                    "'123456': deal #$index sell 0.01 EURUSD at 1.07500 profit: 1.00 USD",
                    postedAt,
                )!!
                assertTrue(repository.capture("notification-key-$index", event, postedAt + 1))
            }

            assertEquals(500, repository.observeRecent(600).first().size)
            assertEquals(500, repository.observePending().first().size)
        } finally {
            database.close()
        }
    }

    private fun newDatabase() = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(),
        TraderDatabase::class.java,
    ).allowMainThreadQueries().build()
}
