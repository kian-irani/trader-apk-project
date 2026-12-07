package ir.trader.journal.data.repository

import ir.trader.journal.data.local.Mt5NotificationInboxDao
import ir.trader.journal.data.local.Mt5NotificationInboxEntity
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import java.util.UUID

/** Stores parsed fields only; raw notification text and unrelated notification content are never persisted. */
class Mt5NotificationInboxRepository(
    private val dao: Mt5NotificationInboxDao,
) {
    suspend fun capture(
        deduplicationKey: String,
        event: Mt5NotificationEvent,
        capturedAtEpochMillis: Long,
    ): Boolean {
        if (deduplicationKey.isBlank() || capturedAtEpochMillis <= 0L) return false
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
        )
        return dao.insertIfNewBounded(entity) != -1L
    }

    fun observePending() = dao.observePending()

    fun observeRecent(limit: Int = MAX_VISIBLE_EVENTS) = dao.observeRecent(limit.coerceIn(1, MAX_VISIBLE_EVENTS))

    suspend fun markReviewed(id: String) = dao.setReviewState(id, "REVIEWED")

    suspend fun discard(id: String) = dao.delete(id)

    private companion object {
        const val MAX_VISIBLE_EVENTS = 500
    }
}
