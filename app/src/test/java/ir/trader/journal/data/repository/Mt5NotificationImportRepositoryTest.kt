package ir.trader.journal.data.repository

import androidx.room.Room
import ir.trader.journal.data.local.Mt5NotificationInboxEntity
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TraderDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class Mt5NotificationImportRepositoryTest {
    @Test
    fun openTradeImportCreatesTradeAndReviewsInboxInOneTransaction() = runBlocking {
        val database = newDatabase()
        try {
            val inbox = database.mt5NotificationInboxDao()
            inbox.insertIfNew(pendingEvent(id = "open-event", side = "BUY"))
            val repository = Mt5NotificationImportRepository(database)

            val tradeId = repository.importAsNewOpenTrade("open-event")

            assertNotNull(tradeId)
            val trade = database.tradeRecordDao().observeAll().first().single()
            assertEquals(tradeId, trade.id)
            assertEquals("XAUUSD", trade.symbol)
            assertEquals("BUY", trade.direction)
            assertEquals(2_650.5, trade.entryPrice, 0.0)
            assertEquals(0.1, trade.volume!!, 0.0)
            assertNull(trade.exitPrice)
            assertEquals(1_800_000_000_000L, trade.openedAtEpochMillis)
            assertNull(trade.accountAlias)
            assertEquals("USD", trade.profitCurrencyCode)
            assertEquals("123456", trade.mt5AccountTicket)
            assertFalse(trade.notes.orEmpty().contains("123456"))
            assertTrue(inbox.observePending().first().isEmpty())
            assertEquals("REVIEWED", inbox.observeRecent(10).first().single().reviewState)
            assertNull(repository.importAsNewOpenTrade("open-event"))
        } finally {
            database.close()
        }
    }

    @Test
    fun orderNotificationCannotBeImportedAsNewOpenTrade() = runBlocking {
        val database = newDatabase()
        try {
            val inbox = database.mt5NotificationInboxDao()
            inbox.insertIfNew(pendingEvent(id = "order-open", side = "BUY", eventKind = "ORDER"))
            val repository = Mt5NotificationImportRepository(database)

            assertNull(repository.importAsNewOpenTrade("order-open"))
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
            assertEquals(1, inbox.observePending().first().size)
            assertEquals("PENDING", inbox.observeRecent(10).first().single().reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun closeImportRequiresExplicitOpenTradeAndReviewsOnlyAfterUpdate() = runBlocking {
        val database = newDatabase()
        try {
            val inbox = database.mt5NotificationInboxDao()
            inbox.insertIfNew(pendingEvent(id = "close-event", side = "SELL", price = 2_640.0, profit = 12.5))
            val original = openTrade()
            database.tradeRecordDao().upsert(original)
            val repository = Mt5NotificationImportRepository(database)

            assertTrue(repository.applyAsCloseToExistingTrade("close-event", original.id))

            val closed = database.tradeRecordDao().getById(original.id)!!
            assertEquals(2_640.0, closed.exitPrice!!, 0.0)
            assertEquals(1_800_000_000_000L, closed.closedAtEpochMillis)
            assertEquals(12.5, closed.profitLoss!!, 0.0)
            assertEquals("USD", closed.profitCurrencyCode)
            assertTrue(inbox.observePending().first().isEmpty())
            assertEquals("REVIEWED", inbox.observeRecent(10).first().single().reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun closeEventFromSameMt5AccountCanCloseBoundTrade() = runBlocking {
        val database = newDatabase()
        try {
            database.mt5NotificationInboxDao().insertIfNew(
                pendingEvent(id = "same-account-close", side = "SELL"),
            )
            val original = openTrade().copy(mt5AccountTicket = "123456")
            database.tradeRecordDao().upsert(original)
            val repository = Mt5NotificationImportRepository(database)

            assertTrue(repository.applyAsCloseToExistingTrade("same-account-close", original.id))
            val closed = database.tradeRecordDao().getById(original.id)!!
            assertEquals(2_650.5, closed.exitPrice!!, 0.0)
            assertEquals("123456", closed.mt5AccountTicket)
            assertTrue(database.mt5NotificationInboxDao().observePending().first().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun hedgedSameSymbolAccountClosesOnlyTheExplicitlySelectedTrade() = runBlocking {
        val database = newDatabase()
        try {
            val inbox = database.mt5NotificationInboxDao()
            inbox.insertIfNew(
                pendingEvent(id = "hedged-close", side = "SELL"),
            )
            val selected = openTrade().copy(
                id = "selected-hedged-trade",
                mt5AccountTicket = "123456",
            )
            val other = openTrade().copy(
                id = "other-hedged-trade",
                entryPrice = 2_610.0,
                mt5AccountTicket = "123456",
            )
            database.tradeRecordDao().upsert(selected)
            database.tradeRecordDao().upsert(other)
            val repository = Mt5NotificationImportRepository(database)

            assertTrue(
                repository.applyAsCloseToExistingTrade("hedged-close", selected.id),
            )

            val closedSelected = database.tradeRecordDao().getById(selected.id)!!
            val untouchedOther = database.tradeRecordDao().getById(other.id)!!
            assertEquals(2_650.5, closedSelected.exitPrice!!, 0.0)
            assertNotNull(closedSelected.closedAtEpochMillis)
            assertNull(untouchedOther.exitPrice)
            assertNull(untouchedOther.closedAtEpochMillis)
            assertEquals(other.volume, untouchedOther.volume)
            assertTrue(inbox.observePending().first().isEmpty())
            assertEquals("REVIEWED", inbox.observeRecent(10).first().single().reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun orderNotificationCannotCloseTradeOrLeavePendingQueue() = runBlocking {
        val database = newDatabase()
        try {
            database.mt5NotificationInboxDao().insertIfNew(
                pendingEvent(id = "order-event", side = "SELL", eventKind = "ORDER"),
            )
            val original = openTrade()
            database.tradeRecordDao().upsert(original)
            val repository = Mt5NotificationImportRepository(database)

            assertFalse(repository.applyAsCloseToExistingTrade("order-event", original.id))
            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals(1, database.mt5NotificationInboxDao().observePending().first().size)
            assertEquals("PENDING", database.mt5NotificationInboxDao().observeRecent(10).first().single().reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun closeEventFromDifferentMt5AccountCannotCloseImportedTrade() = runBlocking {
        val database = newDatabase()
        try {
            database.mt5NotificationInboxDao().insertIfNew(
                pendingEvent(id = "wrong-account", side = "SELL"),
            )
            val original = openTrade().copy(mt5AccountTicket = "654321")
            database.tradeRecordDao().upsert(original)
            val repository = Mt5NotificationImportRepository(database)

            assertFalse(repository.applyAsCloseToExistingTrade("wrong-account", original.id))
            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals(1, database.mt5NotificationInboxDao().observePending().first().size)
            assertEquals("PENDING", database.mt5NotificationInboxDao().observeRecent(10).first().single().reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun tradeWithExitPriceButMissingClosedTimestampCannotBeClosedAgain() = runBlocking {
        val database = newDatabase()
        try {
            database.mt5NotificationInboxDao().insertIfNew(
                pendingEvent(id = "orphan-exit-price", side = "SELL"),
            )
            val original = openTrade().copy(exitPrice = 2_645.0)
            database.tradeRecordDao().upsert(original)
            val repository = Mt5NotificationImportRepository(database)

            assertFalse(repository.applyAsCloseToExistingTrade("orphan-exit-price", original.id))
            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals(1, database.mt5NotificationInboxDao().observePending().first().size)
            assertEquals("PENDING", database.mt5NotificationInboxDao().observeRecent(10).first().single().reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun partialCloseNotificationCannotCloseFullTradeOrLeavePendingQueue() = runBlocking {
        val database = newDatabase()
        try {
            database.mt5NotificationInboxDao().insertIfNew(
                pendingEvent(id = "partial-close", side = "SELL", volume = 0.05),
            )
            val original = openTrade()
            database.tradeRecordDao().upsert(original)
            val repository = Mt5NotificationImportRepository(database)

            assertFalse(repository.applyAsCloseToExistingTrade("partial-close", original.id))
            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals(1, database.mt5NotificationInboxDao().observePending().first().size)
            assertEquals("PENDING", database.mt5NotificationInboxDao().observeRecent(10).first().single().reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun invalidCloseSelectionLeavesBothTradeAndInboxUnchanged() = runBlocking {
        val database = newDatabase()
        try {
            database.mt5NotificationInboxDao().insertIfNew(
                pendingEvent(id = "wrong-symbol", symbol = "EURUSD", side = "SELL"),
            )
            val original = openTrade()
            database.tradeRecordDao().upsert(original)
            val repository = Mt5NotificationImportRepository(database)

            assertFalse(repository.applyAsCloseToExistingTrade("wrong-symbol", original.id))
            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals(1, database.mt5NotificationInboxDao().observePending().first().size)
        } finally {
            database.close()
        }
    }

    @Test
    fun closeImportPreservesTradeCurrencyAndSkipsConflictingNotificationPnl() = runBlocking {
        val database = newDatabase()
        try {
            database.mt5NotificationInboxDao().insertIfNew(
                pendingEvent(id = "currency-mismatch", side = "SELL", profit = 12.5),
            )
            val original = openTrade().copy(profitCurrencyCode = "EUR")
            database.tradeRecordDao().upsert(original)
            val repository = Mt5NotificationImportRepository(database)

            assertTrue(repository.applyAsCloseToExistingTrade("currency-mismatch", original.id))
            val closed = database.tradeRecordDao().getById(original.id)!!
            assertEquals(2_650.5, closed.exitPrice!!, 0.0)
            assertNull(closed.profitLoss)
            assertEquals("EUR", closed.profitCurrencyCode)
            assertTrue(closed.notes.orEmpty().contains("P/L not imported"))
            assertTrue(database.mt5NotificationInboxDao().observePending().first().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun zeroProfitCloseIsRecordedAsBreakevenAndReviewsTheEvent() = runBlocking {
        val database = newDatabase()
        try {
            val inbox = database.mt5NotificationInboxDao()
            inbox.insertIfNew(
                pendingEvent(id = "zero-profit-close", side = "SELL", profit = 0.0),
            )
            val original = openTrade()
            database.tradeRecordDao().upsert(original)
            val repository = Mt5NotificationImportRepository(database)

            assertTrue(repository.applyAsCloseToExistingTrade("zero-profit-close", original.id))

            val closed = database.tradeRecordDao().getById(original.id)!!
            assertEquals(2_650.5, closed.exitPrice!!, 0.0)
            assertEquals(0.0, closed.profitLoss!!, 0.0)
            assertEquals("USD", closed.profitCurrencyCode)
            assertTrue(database.mt5NotificationInboxDao().observePending().first().isEmpty())
            assertEquals(
                "REVIEWED",
                database.mt5NotificationInboxDao().observeRecent(10).first().single().reviewState,
            )
        } finally {
            database.close()
        }
    }

    @Test
    fun outOfOrderCloseEventCannotCloseTradeAndRemainsPending() = runBlocking {
        val database = newDatabase()
        try {
            val inbox = database.mt5NotificationInboxDao()
            inbox.insertIfNew(
                pendingEvent(id = "out-of-order-close", side = "SELL").copy(
                    postedAtEpochMillis = 1_600_000_000_000L,
                ),
            )
            val original = openTrade()
            database.tradeRecordDao().upsert(original)
            val repository = Mt5NotificationImportRepository(database)

            assertFalse(repository.applyAsCloseToExistingTrade("out-of-order-close", original.id))

            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals(1, inbox.observePending().first().size)
            assertEquals(
                "PENDING",
                inbox.observeRecent(10).first().single().reviewState,
            )
        } finally {
            database.close()
        }
    }

    private fun pendingEvent(
        id: String,
        side: String,
        symbol: String = "XAUUSD",
        price: Double = 2_650.5,
        profit: Double? = null,
        eventKind: String = "DEAL",
        volume: Double = 0.1,
    ) = Mt5NotificationInboxEntity(
        id = id,
        deduplicationKey = "digest-$id",
        accountTicket = "123456",
        eventKind = eventKind,
        referenceTicket = "987654",
        side = side,
        volume = volume,
        symbol = symbol,
        price = price,
        stopLoss = 2_640.0,
        takeProfit = 2_670.0,
        profit = profit,
        profitCurrency = "USD",
        postedAtEpochMillis = 1_800_000_000_000L,
        capturedAtEpochMillis = 1_800_000_000_010L,
        reviewState = "PENDING",
    )

    private fun openTrade() = TradeRecordEntity(
        id = "existing-trade",
        symbol = "XAUUSD",
        direction = "BUY",
        entryPrice = 2_600.0,
        stopLoss = 2_580.0,
        takeProfit = 2_650.0,
        exitPrice = null,
        volume = 0.1,
        openedAtEpochMillis = 1_700_000_000_000L,
        closedAtEpochMillis = null,
        profitLoss = null,
        notes = "Manual setup",
        createdAtEpochMillis = 1_700_000_000_000L,
        updatedAtEpochMillis = 1_700_000_000_000L,
    )

    private fun newDatabase() = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(),
        TraderDatabase::class.java,
    ).allowMainThreadQueries().build()
}
