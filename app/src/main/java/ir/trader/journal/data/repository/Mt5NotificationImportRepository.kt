package ir.trader.journal.data.repository

import androidx.room.withTransaction
import ir.trader.journal.data.local.Mt5NotificationInboxEntity
import ir.trader.journal.data.local.Mt5TradeIdentityEntity
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.trading.Mt5ApplyResult
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5FieldDecision
import ir.trader.journal.domain.trading.Mt5JournalChangePreview
import ir.trader.journal.domain.trading.Mt5JournalChangePreviewBuilder
import ir.trader.journal.domain.trading.Mt5MatchResult
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5PendingNotification
import ir.trader.journal.domain.trading.Mt5TradeIdentity
import ir.trader.journal.domain.trading.Mt5TradeMatcher
import ir.trader.journal.domain.trading.Mt5TradeSide
import java.util.UUID
import kotlin.math.abs

sealed interface Mt5AutoApplyOutcome {
    data class Applied(val tradeId: String, val matchedBy: String) : Mt5AutoApplyOutcome
    data class NoExactMatch(val result: Mt5MatchResult) : Mt5AutoApplyOutcome
    data object NotPending : Mt5AutoApplyOutcome
    data object UnsupportedEvent : Mt5AutoApplyOutcome
    data object NotEligible : Mt5AutoApplyOutcome
}

/**
 * User-confirmed imports and exact-identity automated close updates.
 * Every journal mutation, identity write and inbox state transition shares one Room transaction.
 */
class Mt5NotificationImportRepository(
    private val database: TraderDatabase,
) {
    suspend fun importAsNewOpenTrade(notificationId: String): String? = database.withTransaction {
        val inbox = database.mt5NotificationInboxDao()
        val tradeDao = database.tradeRecordDao()
        val eventRow = inbox.getPendingById(notificationId) ?: return@withTransaction null
        if (eventRow.eventKind != Mt5EventKind.DEAL.name) return@withTransaction null
        val event = eventRow.toEvent() ?: return@withTransaction null
        if (!event.accountTicket.matches(Regex("[0-9]{1,32}"))) return@withTransaction null
        val entryPrice = event.dealPrice ?: return@withTransaction null
        if (event.symbol.isBlank() || event.volume <= 0.0 || !event.volume.isFinite() ||
            entryPrice <= 0.0 || !entryPrice.isFinite() || event.postedAtEpochMillis <= 0L
        ) return@withTransaction null
        if (event.side !in setOf(Mt5TradeSide.BUY, Mt5TradeSide.SELL)) return@withTransaction null

        val now = System.currentTimeMillis()
        val tradeId = UUID.randomUUID().toString()
        tradeDao.upsert(
            TradeRecordEntity(
                id = tradeId,
                symbol = event.symbol,
                direction = event.side.name,
                entryPrice = entryPrice,
                stopLoss = event.stopLoss,
                takeProfit = event.takeProfit,
                initialStopLoss = event.stopLoss,
                exitPrice = null,
                volume = event.volume,
                openedAtEpochMillis = event.postedAtEpochMillis,
                closedAtEpochMillis = null,
                profitLoss = null,
                notes = "MT5 ticket ${event.referenceTicket}",
                profitCurrencyCode = event.profitCurrency,
                mt5AccountTicket = event.accountTicket,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now,
            ),
        )
        recordSourceIdentities(tradeId, event, now)
        check(inbox.markPendingReviewed(notificationId) == 1) {
            "MT5 inbox event is no longer pending"
        }
        tradeId
    }

    /**
     * Close only an explicitly selected open trade using a full-volume DEAL notification.
     * ORDER notifications are not confirmed executions; partial closes remain pending until
     * the journal can represent them without silently closing the entire position.
     */
    suspend fun applyAsCloseToExistingTrade(notificationId: String, tradeId: String): Boolean =
        database.withTransaction {
            val inbox = database.mt5NotificationInboxDao()
            val tradeDao = database.tradeRecordDao()
            val eventRow = inbox.getPendingById(notificationId) ?: return@withTransaction false
            if (eventRow.eventKind != Mt5EventKind.DEAL.name) return@withTransaction false
            val event = eventRow.toEvent() ?: return@withTransaction false
            if (!event.accountTicket.matches(Regex("[0-9]{1,32}"))) return@withTransaction false
            val trade = tradeDao.getById(tradeId) ?: return@withTransaction false
            if (trade.closedAtEpochMillis != null || trade.exitPrice != null) return@withTransaction false
            // Imported trades are bound to their exact MT5 account. Manual/legacy records have
            // no account identity and remain eligible only through explicit user selection.
            if (trade.mt5AccountTicket != null && trade.mt5AccountTicket != event.accountTicket) {
                return@withTransaction false
            }
            if (!trade.symbol.equals(event.symbol, ignoreCase = true)) return@withTransaction false
            val exitPrice = event.dealPrice ?: return@withTransaction false
            if (exitPrice <= 0.0 || !exitPrice.isFinite()) return@withTransaction false
            if (!event.volume.isFinite() || event.volume <= 0.0) return@withTransaction false
            val openVolume = trade.volume ?: return@withTransaction false
            if (!openVolume.isFinite() || openVolume <= 0.0) return@withTransaction false
            if (abs(event.volume - openVolume) > VOLUME_MATCH_TOLERANCE) return@withTransaction false
            if (event.postedAtEpochMillis < trade.openedAtEpochMillis) return@withTransaction false
            val currencyCompatible = when {
                event.profit == null -> true
                event.profitCurrency == null && trade.profitCurrencyCode == null -> true
                event.profitCurrency == null -> false
                trade.profitCurrencyCode == null -> true
                else -> trade.profitCurrencyCode.equals(event.profitCurrency, ignoreCase = true)
            }
            val closeNote = "MT5 close ticket ${event.referenceTicket}"
            val currencyWarning = if (event.profit != null && !currencyCompatible) {
                "MT5 P/L not imported: notification currency ${event.profitCurrency ?: "unknown"} " +
                    "does not match trade currency ${trade.profitCurrencyCode ?: "unknown"}"
            } else {
                null
            }
            val notes = listOfNotNull(
                trade.notes?.takeIf(String::isNotBlank),
                closeNote,
                currencyWarning,
            ).joinToString("\n")
            tradeDao.upsert(
                trade.copy(
                    exitPrice = exitPrice,
                    closedAtEpochMillis = event.postedAtEpochMillis,
                    profitLoss = if (currencyCompatible) event.profit ?: trade.profitLoss else trade.profitLoss,
                    profitCurrencyCode = trade.profitCurrencyCode ?: event.profitCurrency,
                    notes = notes,
                    updatedAtEpochMillis = System.currentTimeMillis(),
                ),
            )
            recordSourceIdentities(tradeId, event, System.currentTimeMillis())
            check(inbox.markPendingReviewed(notificationId) == 1) {
                "MT5 inbox event is no longer pending"
            }
            true
        }

    /**
     * Only a uniquely matched full-close DEAL can update an existing trade automatically.
     * Unknown, ambiguous, incomplete, ORDER and POSITION_MODIFIED events remain in Review.
     */
    suspend fun autoApplyByDeduplicationKey(deduplicationKey: String): Mt5AutoApplyOutcome =
        database.withTransaction {
            if (deduplicationKey.isBlank()) return@withTransaction Mt5AutoApplyOutcome.NotPending
            val inbox = database.mt5NotificationInboxDao()
            val eventRow = inbox.getByDeduplicationKey(deduplicationKey)
                ?: return@withTransaction Mt5AutoApplyOutcome.NotPending
            if (eventRow.reviewState != PENDING_STATE) return@withTransaction Mt5AutoApplyOutcome.NotPending
            val event = eventRow.toEvent() ?: return@withTransaction Mt5AutoApplyOutcome.UnsupportedEvent
            if (event.eventKind != Mt5EventKind.DEAL) return@withTransaction Mt5AutoApplyOutcome.UnsupportedEvent

            val identityRows = database.mt5TradeIdentityDao().getForAccount(event.accountTicket)
            val identities = identityRows.map { row ->
                Mt5TradeIdentity(
                    tradeId = row.tradeId,
                    accountTicket = row.accountTicket,
                    server = row.server,
                    positionTicket = row.ticketValue.takeIf { row.ticketKind == POSITION_TICKET_KIND },
                    orderTickets = if (row.ticketKind == ORDER_TICKET_KIND) setOf(row.ticketValue) else emptySet(),
                    dealTickets = if (row.ticketKind == DEAL_TICKET_KIND) setOf(row.ticketValue) else emptySet(),
                )
            }
            val match = Mt5TradeMatcher.match(event, identities)
            if (match !is Mt5MatchResult.Exact) {
                return@withTransaction Mt5AutoApplyOutcome.NoExactMatch(match)
            }

            val tradeDao = database.tradeRecordDao()
            val row = tradeDao.getById(match.tradeId) ?: return@withTransaction Mt5AutoApplyOutcome.NotEligible
            val trade = runCatching { row.toDomain() }.getOrNull()
                ?: return@withTransaction Mt5AutoApplyOutcome.NotEligible
            if (event.profit != null && (
                    event.profitCurrency == null ||
                        (trade.profitCurrencyCode != null &&
                            !trade.profitCurrencyCode.equals(event.profitCurrency, ignoreCase = true))
                )
            ) {
                // Never silently mix P/L currencies or assume a missing source currency.
                return@withTransaction Mt5AutoApplyOutcome.NotEligible
            }
            val pending = eventRow.toPending(event)
            val preview = Mt5JournalChangePreviewBuilder.build(trade, event, pending)
                as? Mt5JournalChangePreview.Ready
                ?: return@withTransaction Mt5AutoApplyOutcome.NotEligible
            val decisions = preview.changes
                .filter { it.applicable }
                .associate { it.field to Mt5FieldDecision.Approve }
            if (decisions.isEmpty()) return@withTransaction Mt5AutoApplyOutcome.NotEligible
            val applied = Mt5JournalChangePreviewBuilder.apply(
                trade = trade,
                preview = preview,
                decisions = decisions,
                nowEpochMillis = System.currentTimeMillis(),
            ) as? Mt5ApplyResult.Applied ?: return@withTransaction Mt5AutoApplyOutcome.NotEligible

            val before = Mt5AutoCloseAuditCodec.from(row)
            val updatedRow = row.copy(
                exitPrice = applied.trade.exitPrice,
                closedAtEpochMillis = applied.trade.closedAtEpochMillis,
                profitLoss = applied.trade.profitLoss,
                profitCurrencyCode = applied.trade.profitCurrencyCode,
                updatedAtEpochMillis = applied.trade.updatedAtEpochMillis,
            )
            val after = Mt5AutoCloseAuditCodec.from(updatedRow)
            val now = System.currentTimeMillis()
            tradeDao.upsert(updatedRow)
            recordSourceIdentities(match.tradeId, event, now)
            check(
                inbox.markAutoApplied(
                    id = eventRow.id,
                    tradeId = match.tradeId,
                    action = AUTO_CLOSE_ACTION,
                    matchedBy = match.matchedBy.name,
                    appliedAtEpochMillis = now,
                    beforeJson = Mt5AutoCloseAuditCodec.encode(before),
                    afterJson = Mt5AutoCloseAuditCodec.encode(after),
                ) == 1,
            ) { "MT5 inbox event is no longer pending" }
            Mt5AutoApplyOutcome.Applied(match.tradeId, match.matchedBy.name)
        }

    /**
     * Restores only the six fields changed by auto-close and only while they still equal the
     * recorded after-snapshot. A later manual edit blocks Undo rather than being overwritten.
     */
    suspend fun undoAutoApply(notificationId: String, undoneAtEpochMillis: Long = System.currentTimeMillis()): Boolean =
        database.withTransaction {
            if (notificationId.isBlank() || undoneAtEpochMillis <= 0L) return@withTransaction false
            val inbox = database.mt5NotificationInboxDao().getById(notificationId)
                ?: return@withTransaction false
            if (inbox.reviewState != AUTO_APPLIED_STATE || inbox.autoAppliedAction != AUTO_CLOSE_ACTION) {
                return@withTransaction false
            }
            val tradeId = inbox.autoAppliedTradeId ?: return@withTransaction false
            val beforeJson = inbox.autoBeforeJson ?: return@withTransaction false
            val afterJson = inbox.autoAfterJson ?: return@withTransaction false
            val tradeDao = database.tradeRecordDao()
            val current = tradeDao.getById(tradeId) ?: return@withTransaction false
            val before = runCatching { Mt5AutoCloseAuditCodec.decode(beforeJson) }.getOrNull()
                ?: return@withTransaction false
            val after = runCatching { Mt5AutoCloseAuditCodec.decode(afterJson) }.getOrNull()
                ?: return@withTransaction false
            if (!after.matches(current)) return@withTransaction false
            tradeDao.upsert(before.applyTo(current))
            check(database.mt5NotificationInboxDao().markAutoUndone(notificationId, undoneAtEpochMillis) == 1) {
                "MT5 auto-apply audit state changed during Undo"
            }
            true
        }

    private suspend fun recordSourceIdentities(
        tradeId: String,
        event: Mt5NotificationEvent,
        createdAtEpochMillis: Long,
    ) {
        val tickets = buildList {
            event.positionTicket?.let { add(POSITION_TICKET_KIND to it) }
            event.orderTicket?.let { add(ORDER_TICKET_KIND to it) }
            event.relatedOrderTicket?.let { add(ORDER_TICKET_KIND to it) }
            event.dealTicket?.let { add(DEAL_TICKET_KIND to it) }
        }.filter { it.second.matches(Regex("[0-9]{1,32}")) }.distinct()
        if (tickets.isEmpty()) return
        val existing = database.mt5TradeIdentityDao().getForTrade(tradeId)
            .mapTo(mutableSetOf()) { it.ticketKind to it.ticketValue }
        val missing = tickets.filterNot { it in existing }
        if (missing.isEmpty()) return
        database.mt5TradeIdentityDao().insertAll(
            missing.map { (kind, value) ->
                Mt5TradeIdentityEntity(
                    id = UUID.randomUUID().toString(),
                    tradeId = tradeId,
                    accountTicket = event.accountTicket,
                    server = null,
                    ticketKind = kind,
                    ticketValue = value,
                    createdAtEpochMillis = createdAtEpochMillis,
                )
            },
        )
    }

    private fun Mt5NotificationInboxEntity.toEvent(): Mt5NotificationEvent? {
        Mt5NotificationEventCodec.decode(eventDetailsJson)?.let { return it }
        val kind = runCatching { Mt5EventKind.valueOf(eventKind) }.getOrNull() ?: return null
        val side = runCatching { Mt5TradeSide.valueOf(this.side) }.getOrNull() ?: return null
        return Mt5NotificationEvent(
            accountTicket = accountTicket,
            eventKind = kind,
            referenceTicket = referenceTicket,
            side = side,
            volume = volume,
            symbol = symbol,
            price = price,
            stopLoss = stopLoss,
            takeProfit = takeProfit,
            profit = profit,
            profitCurrency = profitCurrency,
            postedAtEpochMillis = postedAtEpochMillis,
            dealPrice = price.takeIf { kind == Mt5EventKind.DEAL },
            orderTicket = referenceTicket.takeIf { kind == Mt5EventKind.ORDER },
            dealTicket = referenceTicket.takeIf { kind == Mt5EventKind.DEAL },
        )
    }

    private fun Mt5NotificationInboxEntity.toPending(event: Mt5NotificationEvent) = Mt5PendingNotification(
        id = id,
        accountTicket = accountTicket,
        eventKind = event.eventKind,
        referenceTicket = referenceTicket,
        side = event.side,
        volume = volume,
        symbol = symbol,
        price = price,
        stopLoss = stopLoss,
        takeProfit = takeProfit,
        profit = profit,
        profitCurrency = profitCurrency,
        postedAtEpochMillis = postedAtEpochMillis,
        capturedAtEpochMillis = capturedAtEpochMillis,
        reviewed = false,
        eventDetails = event,
    )

    private fun TradeRecordEntity.toDomain() = TradeRecord(
        id = id,
        symbol = symbol,
        direction = TradeDirection.valueOf(direction),
        entryPrice = entryPrice,
        stopLoss = stopLoss,
        takeProfit = takeProfit,
        exitPrice = exitPrice,
        volume = volume,
        openedAtEpochMillis = openedAtEpochMillis,
        closedAtEpochMillis = closedAtEpochMillis,
        profitLoss = profitLoss,
        notes = notes,
        createdAtEpochMillis = createdAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis,
        accountAlias = accountAlias,
        profitCurrencyCode = profitCurrencyCode,
        mt5AccountTicket = mt5AccountTicket,
        initialStopLoss = initialStopLoss,
        manualMarkPrice = manualMarkPrice,
        manualMarkAtEpochMillis = manualMarkAtEpochMillis,
        accountProfileId = accountProfileId,
        instrumentProfileId = instrumentProfileId,
        emotionBefore = emotionBefore,
        emotionAfter = emotionAfter,
        planAdherence = planAdherence,
    )

    private companion object {
        const val VOLUME_MATCH_TOLERANCE = 0.00000001
        const val PENDING_STATE = "PENDING"
        const val AUTO_APPLIED_STATE = "AUTO_APPLIED"
        const val AUTO_CLOSE_ACTION = "DEAL_CLOSE"
        const val POSITION_TICKET_KIND = "POSITION_TICKET"
        const val ORDER_TICKET_KIND = "ORDER_TICKET"
        const val DEAL_TICKET_KIND = "DEAL_TICKET"
    }
}
