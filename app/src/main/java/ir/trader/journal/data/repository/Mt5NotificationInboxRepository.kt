package ir.trader.journal.data.repository

import ir.trader.journal.data.local.Mt5NotificationInboxDao
import ir.trader.journal.data.local.Mt5NotificationInboxEntity
import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5NotificationCaptureOutcome
import ir.trader.journal.domain.trading.Mt5PendingNotification
import java.util.UUID
import kotlinx.coroutines.flow.map

/** Stores parsed fields only; raw notification text and unrelated notification content are never persisted. */
class Mt5NotificationInboxRepository(
    private val dao: Mt5NotificationInboxDao,
) {
    suspend fun capture(
        deduplicationKey: String,
        event: Mt5NotificationEvent,
        capturedAtEpochMillis: Long,
    ): Mt5NotificationCaptureOutcome {
        // Structured before/after levels are kept as parsed JSON for lossless manual review.
        if (event.eventKind !in setOf(Mt5EventKind.ORDER, Mt5EventKind.DEAL, Mt5EventKind.POSITION_MODIFIED)) {
            return Mt5NotificationCaptureOutcome.REJECTED
        }
        if (deduplicationKey.isBlank() || capturedAtEpochMillis <= 0L) {
            return Mt5NotificationCaptureOutcome.REJECTED
        }
        val entity = Mt5NotificationInboxEntity(
            id = UUID.randomUUID().toString(),
            deduplicationKey = deduplicationKey,
            accountTicket = event.accountTicket,
            eventKind = event.eventKind.name,
            referenceTicket = event.referenceTicket,
            side = event.side.name,
            volume = event.volume,
            symbol = event.symbol,
            price = event.price,
            stopLoss = event.stopLoss,
            takeProfit = event.takeProfit,
            profit = event.profit,
            profitCurrency = event.profitCurrency,
            postedAtEpochMillis = event.postedAtEpochMillis,
            capturedAtEpochMillis = capturedAtEpochMillis,
            reviewState = "PENDING",
            eventDetailsJson = Mt5NotificationEventCodec.encode(event),
        )
        return when (dao.insertIfNewBounded(entity)) {
            Mt5NotificationInboxDao.DUPLICATE_ROW_ID -> Mt5NotificationCaptureOutcome.DUPLICATE
            Mt5NotificationInboxDao.QUEUE_FULL_ROW_ID -> Mt5NotificationCaptureOutcome.QUEUE_FULL
            in 1L..Long.MAX_VALUE -> Mt5NotificationCaptureOutcome.CAPTURED
            else -> error("Unexpected MT5 inbox insert result")
        }
    }

    fun observePending() = dao.observePending().map { rows -> rows.map { it.toDomain() } }

    fun observeRecent(limit: Int = MAX_VISIBLE_EVENTS) =
        dao.observeRecent(limit.coerceIn(1, MAX_VISIBLE_EVENTS)).map { rows -> rows.map { it.toDomain() } }

    private fun Mt5NotificationInboxEntity.toDomain() = Mt5PendingNotification(
        id = id,
        accountTicket = accountTicket,
        eventKind = ir.trader.journal.domain.trading.Mt5EventKind.valueOf(eventKind),
        referenceTicket = referenceTicket,
        side = ir.trader.journal.domain.trading.Mt5TradeSide.valueOf(side),
        volume = volume,
        symbol = symbol,
        price = price,
        stopLoss = stopLoss,
        takeProfit = takeProfit,
        profit = profit,
        profitCurrency = profitCurrency,
        postedAtEpochMillis = postedAtEpochMillis,
        capturedAtEpochMillis = capturedAtEpochMillis,
        reviewed = reviewState != "PENDING",
        eventDetails = Mt5NotificationEventCodec.decode(eventDetailsJson),
        autoAppliedTradeId = autoAppliedTradeId,
        autoAppliedAction = autoAppliedAction,
        autoAppliedBy = autoAppliedBy,
        autoAppliedAtEpochMillis = autoAppliedAtEpochMillis,
        autoUndoneAtEpochMillis = autoUndoneAtEpochMillis,
    )

    suspend fun markReviewed(id: String): Boolean =
        id.isNotBlank() && dao.markPendingReviewed(id) > 0

    /** Applies user-corrected parsed fields only to a pending item and closes its review state. */
    suspend fun editPending(id: String, event: Mt5NotificationEvent): Boolean {
        if (id.isBlank() || !event.isValidForReview()) return false
        return dao.editPendingEvent(
            id = id,
            accountTicket = event.accountTicket,
            eventKind = event.eventKind.name,
            referenceTicket = event.referenceTicket,
            side = event.side.name,
            volume = event.volume,
            symbol = event.symbol.uppercase(java.util.Locale.ROOT),
            price = event.price,
            stopLoss = event.stopLoss,
            takeProfit = event.takeProfit,
            profit = event.profit,
            profitCurrency = event.profitCurrency?.uppercase(java.util.Locale.ROOT),
            postedAtEpochMillis = event.postedAtEpochMillis,
            eventDetailsJson = Mt5NotificationEventCodec.encode(event),
        ) > 0
    }

    suspend fun discard(id: String): Boolean = id.isNotBlank() && dao.deletePending(id) > 0

    /** Clears only reviewed history; pending events remain available for user review. */
    suspend fun clearReviewedHistory() = dao.clearReviewed()

    private fun Mt5NotificationEvent.isValidForReview(): Boolean {
        if (eventKind !in setOf(Mt5EventKind.ORDER, Mt5EventKind.DEAL, Mt5EventKind.POSITION_MODIFIED)) return false
        if (!accountTicket.matches(Regex("[0-9]{1,32}"))) return false
        if (referenceTicket.isNotEmpty() && !referenceTicket.matches(Regex("[0-9]{1,32}"))) return false
        if (!symbol.matches(Regex("[A-Za-z0-9._-]{1,16}"))) return false
        if (!volume.isFinite() || volume <= 0.0) return false
        if (postedAtEpochMillis <= 0L) return false
        if (eventKind == Mt5EventKind.POSITION_MODIFIED) {
            return positionTicket == null || positionTicket.matches(Regex("[0-9]{1,32}"))
        }
        if (price == null && eventKind != Mt5EventKind.ORDER) return false
        if (price != null && (!price.isFinite() || price <= 0.0)) return false
        if (stopLoss != null && (!stopLoss.isFinite() || stopLoss <= 0.0)) return false
        if (takeProfit != null && (!takeProfit.isFinite() || takeProfit <= 0.0)) return false
        if (profit != null && !profit.isFinite()) return false
        if (profitCurrency != null && !profitCurrency.matches(Regex("[A-Za-z]{3}"))) return false
        if (price == null) return eventKind == Mt5EventKind.ORDER
        return when (side) {
            ir.trader.journal.domain.trading.Mt5TradeSide.BUY ->
                (stopLoss == null || stopLoss < price) && (takeProfit == null || takeProfit > price)
            ir.trader.journal.domain.trading.Mt5TradeSide.SELL ->
                (stopLoss == null || stopLoss > price) && (takeProfit == null || takeProfit < price)
        }
    }

    private companion object {
        const val MAX_VISIBLE_EVENTS = 500
    }
}
