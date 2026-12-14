package ir.trader.journal.data.repository

import androidx.room.Room
import ir.trader.journal.data.local.Mt5NotificationInboxEntity
import ir.trader.journal.data.local.TradeEditHistoryEntity
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5LevelChange
import ir.trader.journal.domain.trading.Mt5TradeSide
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
            assertEquals(2_640.0, trade.initialStopLoss!!, 0.0)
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
            insertEditHistory(database, original.id)
            val repository = Mt5NotificationImportRepository(database)

            assertTrue(repository.applyAsCloseToExistingTrade("close-event", original.id))

            val closed = database.tradeRecordDao().getById(original.id)!!
            assertEquals(2_640.0, closed.exitPrice!!, 0.0)
            assertEquals(1_800_000_000_000L, closed.closedAtEpochMillis)
            assertEquals(12.5, closed.profitLoss!!, 0.0)
            assertEquals("USD", closed.profitCurrencyCode)
            assertEquals(2_590.0, closed.initialStopLoss!!, 0.0)
            assertEquals(1, database.tradeEditHistoryDao().getForTrade(original.id).size)
            assertFalse(repository.applyAsCloseToExistingTrade("close-event", original.id))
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
            val pending = pendingEvent(id = "out-of-order-close", side = "SELL")
            val outOfOrderEvent = requireNotNull(
                Mt5NotificationEventCodec.decode(pending.eventDetailsJson),
            ).copy(postedAtEpochMillis = 1_600_000_000_000L)
            inbox.insertIfNew(
                pending.copy(
                    postedAtEpochMillis = 1_600_000_000_000L,
                    eventDetailsJson = Mt5NotificationEventCodec.encode(outOfOrderEvent),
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

    @Test
    fun manualOpenImportPersistsOnlySourceBackedAccountTicketIdentities() = runBlocking {
        val database = newDatabase()
        try {
            val opening = pendingEvent(
                id = "identity-open",
                side = "BUY",
                relatedOrderTicket = "112233",
            )
            database.mt5NotificationInboxDao().insertIfNew(opening)

            val tradeId = Mt5NotificationImportRepository(database)
                .importAsNewOpenTrade("identity-open")
            assertNotNull(tradeId)

            val identities = database.mt5TradeIdentityDao().getForTrade(requireNotNull(tradeId))
            assertEquals(
                setOf("DEAL_TICKET" to "987654", "ORDER_TICKET" to "112233"),
                identities.map { it.ticketKind to it.ticketValue }.toSet(),
            )
            assertTrue(identities.all { it.accountTicket == "123456" && it.server == null })
        } finally {
            database.close()
        }
    }

    @Test
    fun exactMatchedCloseDealAutoAppliesAndUndoRestoresTheOriginalTrade() = runBlocking {
        val database = newDatabase()
        try {
            val original = openTrade().copy(mt5AccountTicket = "123456")
            database.tradeRecordDao().upsert(original)
            insertEditHistory(database, original.id)
            database.mt5TradeIdentityDao().insert(
                ir.trader.journal.data.local.Mt5TradeIdentityEntity(
                    id = "known-order-identity",
                    tradeId = original.id,
                    accountTicket = "123456",
                    server = null,
                    ticketKind = "ORDER_TICKET",
                    ticketValue = "112233",
                    createdAtEpochMillis = original.openedAtEpochMillis,
                ),
            )
            val close = pendingEvent(
                id = "auto-close",
                side = "SELL",
                profit = 12.5,
                relatedOrderTicket = "112233",
            )
            database.mt5NotificationInboxDao().insertIfNew(close)

            val repository = Mt5NotificationImportRepository(database)
            val outcome = repository.autoApplyByDeduplicationKey(close.deduplicationKey)

            assertEquals(
                Mt5AutoApplyOutcome.Applied(original.id, "RELATED_ORDER_TICKET"),
                outcome,
            )
            assertEquals(
                Mt5AutoApplyOutcome.NotPending,
                repository.autoApplyByDeduplicationKey(close.deduplicationKey),
            )
            val appliedTrade = database.tradeRecordDao().getById(original.id)!!
            assertEquals(2_650.5, appliedTrade.exitPrice!!, 0.0)
            assertEquals(1_800_000_000_000L, appliedTrade.closedAtEpochMillis)
            assertEquals(12.5, appliedTrade.profitLoss!!, 0.0)
            assertEquals(2_590.0, appliedTrade.initialStopLoss!!, 0.0)
            assertEquals(1, database.tradeEditHistoryDao().getForTrade(original.id).size)
            val appliedInbox = database.mt5NotificationInboxDao().getById(close.id)!!
            assertEquals("AUTO_APPLIED", appliedInbox.reviewState)
            assertEquals(original.id, appliedInbox.autoAppliedTradeId)
            assertEquals("RELATED_ORDER_TICKET", appliedInbox.autoAppliedBy)
            assertNotNull(appliedInbox.autoBeforeJson)
            assertNotNull(appliedInbox.autoAfterJson)

            assertTrue(repository.undoAutoApply(close.id, undoneAtEpochMillis = 1_800_000_000_100L))
            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals(2_590.0, database.tradeRecordDao().getById(original.id)!!.initialStopLoss!!, 0.0)
            assertEquals(1, database.tradeEditHistoryDao().getForTrade(original.id).size)
            val undoneInbox = database.mt5NotificationInboxDao().getById(close.id)!!
            assertEquals("AUTO_UNDONE", undoneInbox.reviewState)
            assertEquals(1_800_000_000_100L, undoneInbox.autoUndoneAtEpochMillis)
        } finally {
            database.close()
        }
    }

    @Test
    fun ambiguousExactTicketNeverChangesAnyTradeAndRemainsPending() = runBlocking {
        val database = newDatabase()
        try {
            val first = openTrade().copy(id = "ambiguous-first", mt5AccountTicket = "123456")
            val second = openTrade().copy(id = "ambiguous-second", mt5AccountTicket = "123456", entryPrice = 2_610.0)
            database.tradeRecordDao().upsert(first)
            database.tradeRecordDao().upsert(second)
            listOf(first, second).forEachIndexed { index, trade ->
                database.mt5TradeIdentityDao().insert(
                    ir.trader.journal.data.local.Mt5TradeIdentityEntity(
                        id = "ambiguous-identity-$index",
                        tradeId = trade.id,
                        accountTicket = "123456",
                        server = null,
                        ticketKind = "ORDER_TICKET",
                        ticketValue = "112233",
                        createdAtEpochMillis = trade.openedAtEpochMillis,
                    ),
                )
            }
            val close = pendingEvent(
                id = "ambiguous-close",
                side = "SELL",
                relatedOrderTicket = "112233",
            )
            database.mt5NotificationInboxDao().insertIfNew(close)

            val outcome = Mt5NotificationImportRepository(database)
                .autoApplyByDeduplicationKey(close.deduplicationKey)

            assertTrue(outcome is Mt5AutoApplyOutcome.NoExactMatch)
            assertEquals(first, database.tradeRecordDao().getById(first.id))
            assertEquals(second, database.tradeRecordDao().getById(second.id))
            assertEquals("PENDING", database.mt5NotificationInboxDao().getById(close.id)!!.reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun accountMismatchNeverMatchesAnotherTradeAndKeepsEventPending() = runBlocking {
        val database = newDatabase()
        try {
            val original = openTrade().copy(mt5AccountTicket = "123456")
            database.tradeRecordDao().upsert(original)
            database.mt5TradeIdentityDao().insert(
                ir.trader.journal.data.local.Mt5TradeIdentityEntity(
                    id = "account-mismatch-identity",
                    tradeId = original.id,
                    accountTicket = "123456",
                    server = null,
                    ticketKind = "ORDER_TICKET",
                    ticketValue = "112233",
                    createdAtEpochMillis = original.openedAtEpochMillis,
                ),
            )
            val base = pendingEvent(
                id = "account-mismatch-close",
                side = "SELL",
                relatedOrderTicket = "112233",
            )
            val event = requireNotNull(Mt5NotificationEventCodec.decode(base.eventDetailsJson))
                .copy(accountTicket = "654321")
            val close = base.copy(
                accountTicket = "654321",
                eventDetailsJson = Mt5NotificationEventCodec.encode(event),
            )
            database.mt5NotificationInboxDao().insertIfNew(close)

            val repository = Mt5NotificationImportRepository(database)
            assertTrue(
                repository.autoApplyByDeduplicationKey(close.deduplicationKey) is Mt5AutoApplyOutcome.NoExactMatch,
            )
            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals("PENDING", database.mt5NotificationInboxDao().getById(close.id)!!.reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun partialCloseVolumeNeverAutoAppliesToFullTradeRecord() = runBlocking {
        val database = newDatabase()
        try {
            val original = openTrade().copy(mt5AccountTicket = "123456")
            database.tradeRecordDao().upsert(original)
            database.mt5TradeIdentityDao().insert(
                ir.trader.journal.data.local.Mt5TradeIdentityEntity(
                    id = "partial-close-identity",
                    tradeId = original.id,
                    accountTicket = "123456",
                    server = null,
                    ticketKind = "ORDER_TICKET",
                    ticketValue = "112233",
                    createdAtEpochMillis = original.openedAtEpochMillis,
                ),
            )
            val close = pendingEvent(
                id = "partial-close",
                side = "SELL",
                volume = 0.05,
                relatedOrderTicket = "112233",
            )
            database.mt5NotificationInboxDao().insertIfNew(close)

            val repository = Mt5NotificationImportRepository(database)
            assertEquals(
                Mt5AutoApplyOutcome.NotEligible,
                repository.autoApplyByDeduplicationKey(close.deduplicationKey),
            )
            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals("PENDING", database.mt5NotificationInboxDao().getById(close.id)!!.reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun conflictingProfitCurrencyKeepsAutomaticCloseInReview() = runBlocking {
        val database = newDatabase()
        try {
            val original = openTrade().copy(
                mt5AccountTicket = "123456",
                profitCurrencyCode = "USD",
            )
            database.tradeRecordDao().upsert(original)
            database.mt5TradeIdentityDao().insert(
                ir.trader.journal.data.local.Mt5TradeIdentityEntity(
                    id = "currency-identity",
                    tradeId = original.id,
                    accountTicket = "123456",
                    server = null,
                    ticketKind = "ORDER_TICKET",
                    ticketValue = "112233",
                    createdAtEpochMillis = original.openedAtEpochMillis,
                ),
            )
            val base = pendingEvent(
                id = "currency-mismatch-close",
                side = "SELL",
                profit = 12.5,
                relatedOrderTicket = "112233",
            )
            val event = requireNotNull(Mt5NotificationEventCodec.decode(base.eventDetailsJson))
                .copy(profitCurrency = "EUR")
            val close = base.copy(
                profitCurrency = "EUR",
                eventDetailsJson = Mt5NotificationEventCodec.encode(event),
            )
            database.mt5NotificationInboxDao().insertIfNew(close)

            val repository = Mt5NotificationImportRepository(database)
            assertEquals(
                Mt5AutoApplyOutcome.NotEligible,
                repository.autoApplyByDeduplicationKey(close.deduplicationKey),
            )
            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals("PENDING", database.mt5NotificationInboxDao().getById(close.id)!!.reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun undoDoesNotOverwriteAUserEditMadeAfterAutomaticClose() = runBlocking {
        val database = newDatabase()
        try {
            val original = openTrade().copy(mt5AccountTicket = "123456")
            database.tradeRecordDao().upsert(original)
            database.mt5TradeIdentityDao().insert(
                ir.trader.journal.data.local.Mt5TradeIdentityEntity(
                    id = "undo-identity",
                    tradeId = original.id,
                    accountTicket = "123456",
                    server = null,
                    ticketKind = "ORDER_TICKET",
                    ticketValue = "112233",
                    createdAtEpochMillis = original.openedAtEpochMillis,
                ),
            )
            val close = pendingEvent(id = "undo-after-edit", side = "SELL", relatedOrderTicket = "112233")
            database.mt5NotificationInboxDao().insertIfNew(close)
            val repository = Mt5NotificationImportRepository(database)
            assertTrue(
                repository.autoApplyByDeduplicationKey(close.deduplicationKey) is Mt5AutoApplyOutcome.Applied,
            )
            val autoClosed = database.tradeRecordDao().getById(original.id)!!
            val userEdited = autoClosed.copy(notes = "Edited by the user", updatedAtEpochMillis = autoClosed.updatedAtEpochMillis + 1)
            database.tradeRecordDao().upsert(userEdited)

            assertFalse(repository.undoAutoApply(close.id, undoneAtEpochMillis = 1_800_000_000_200L))
            assertEquals(userEdited, database.tradeRecordDao().getById(original.id))
            assertEquals("AUTO_APPLIED", database.mt5NotificationInboxDao().getById(close.id)!!.reviewState)
        } finally {
            database.close()
        }
    }

    @Test
    fun orderAndPositionModifiedEventsNeverAutoApplyToJournal() = runBlocking {
        val database = newDatabase()
        try {
            val original = openTrade().copy(mt5AccountTicket = "123456")
            database.tradeRecordDao().upsert(original)
            val order = pendingEvent(
                id = "no-auto-order",
                side = "SELL",
                eventKind = "ORDER",
                relatedOrderTicket = null,
            )
            database.mt5NotificationInboxDao().insertIfNew(order)
            val repository = Mt5NotificationImportRepository(database)

            assertEquals(
                Mt5AutoApplyOutcome.UnsupportedEvent,
                repository.autoApplyByDeduplicationKey(order.deduplicationKey),
            )
            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals("PENDING", database.mt5NotificationInboxDao().getById(order.id)!!.reviewState)

            val modifiedEvent = pendingEvent(
                id = "no-auto-position-modified",
                side = "BUY",
            ).let { row ->
                val sourceEvent = requireNotNull(Mt5NotificationEventCodec.decode(row.eventDetailsJson))
                    .copy(
                        eventKind = Mt5EventKind.POSITION_MODIFIED,
                        referenceTicket = "",
                        positionTicket = "445566",
                        previousStopLoss = Mt5LevelChange.Set(2_580.0),
                        updatedStopLoss = Mt5LevelChange.Set(2_590.0),
                        previousTakeProfit = Mt5LevelChange.Set(2_650.0),
                        updatedTakeProfit = Mt5LevelChange.Removed,
                    )
                row.copy(
                    id = "no-auto-position-modified",
                    deduplicationKey = "digest-no-auto-position-modified",
                    eventKind = Mt5EventKind.POSITION_MODIFIED.name,
                    referenceTicket = "",
                    eventDetailsJson = Mt5NotificationEventCodec.encode(sourceEvent),
                )
            }
            database.mt5NotificationInboxDao().insertIfNew(modifiedEvent)
            val storedModified = database.mt5NotificationInboxDao().getById(modifiedEvent.id)!!
            val storedEvent = requireNotNull(Mt5NotificationEventCodec.decode(storedModified.eventDetailsJson))
            assertEquals("445566", storedEvent.positionTicket)
            assertEquals(Mt5LevelChange.Set(2_580.0), storedEvent.previousStopLoss)
            assertEquals(Mt5LevelChange.Set(2_590.0), storedEvent.updatedStopLoss)
            assertEquals(Mt5LevelChange.Removed, storedEvent.updatedTakeProfit)
            assertFalse(storedModified.eventDetailsJson.orEmpty().contains("raw notification"))

            assertEquals(
                Mt5AutoApplyOutcome.UnsupportedEvent,
                repository.autoApplyByDeduplicationKey(modifiedEvent.deduplicationKey),
            )
            assertEquals(original, database.tradeRecordDao().getById(original.id))
            assertEquals("PENDING", database.mt5NotificationInboxDao().getById(modifiedEvent.id)!!.reviewState)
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
        relatedOrderTicket: String? = null,
    ): Mt5NotificationInboxEntity {
        val kind = Mt5EventKind.valueOf(eventKind)
        val event = Mt5NotificationEvent(
            accountTicket = "123456",
            eventKind = kind,
            referenceTicket = "987654",
            side = Mt5TradeSide.valueOf(side),
            volume = volume,
            symbol = symbol,
            price = price,
            stopLoss = 2_640.0,
            takeProfit = 2_670.0,
            profit = profit,
            profitCurrency = "USD",
            postedAtEpochMillis = 1_800_000_000_000L,
            dealPrice = price.takeIf { kind == Mt5EventKind.DEAL },
            orderTicket = "987654".takeIf { kind == Mt5EventKind.ORDER },
            dealTicket = "987654".takeIf { kind == Mt5EventKind.DEAL },
            relatedOrderTicket = relatedOrderTicket,
        )
        return Mt5NotificationInboxEntity(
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
        eventDetailsJson = Mt5NotificationEventCodec.encode(event),
    )
    }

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
        initialStopLoss = 2_590.0,
    )

    private suspend fun insertEditHistory(database: TraderDatabase, tradeId: String) {
        database.tradeEditHistoryDao().insert(
            TradeEditHistoryEntity(
                id = "history-$tradeId",
                tradeId = tradeId,
                revision = 1,
                editedAtEpochMillis = 1_700_000_000_001L,
                reason = "test edit",
                changesJson = """[{"f":"NOTES","b":"Manual setup","a":"Corrected setup","d":false}]""",
            ),
        )
    }

    private fun newDatabase() = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(),
        TraderDatabase::class.java,
    ).allowMainThreadQueries().build()
}
