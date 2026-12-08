package ir.trader.journal.data.repository

import androidx.room.withTransaction
import ir.trader.journal.data.local.TradeRecordEntity
import ir.trader.journal.data.local.TraderDatabase
import java.util.UUID

/**
 * User-confirmed import bridge. Open and close interpretation is explicit at the UI boundary;
 * both the TradeRecord write and inbox review transition commit in one Room transaction.
 */
class Mt5NotificationImportRepository(
    private val database: TraderDatabase,
) {
    suspend fun importAsNewOpenTrade(notificationId: String): String? = database.withTransaction {
        val inbox = database.mt5NotificationInboxDao()
        val tradeDao = database.tradeRecordDao()
        val event = inbox.getPendingById(notificationId) ?: return@withTransaction null
        if (event.symbol.isBlank() || event.volume <= 0.0 || !event.volume.isFinite() ||
            event.price <= 0.0 || !event.price.isFinite() || event.postedAtEpochMillis <= 0L
        ) return@withTransaction null
        if (event.side !in setOf("BUY", "SELL")) return@withTransaction null

        val now = System.currentTimeMillis()
        val tradeId = UUID.randomUUID().toString()
        tradeDao.upsert(
            TradeRecordEntity(
                id = tradeId,
                symbol = event.symbol,
                direction = event.side,
                entryPrice = event.price,
                stopLoss = event.stopLoss,
                takeProfit = event.takeProfit,
                exitPrice = null,
                volume = event.volume,
                openedAtEpochMillis = event.postedAtEpochMillis,
                closedAtEpochMillis = null,
                profitLoss = null,
                notes = "MT5 ticket ${event.referenceTicket}",
                profitCurrencyCode = event.profitCurrency,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now,
            ),
        )
        check(inbox.markPendingReviewed(notificationId) == 1) {
            "MT5 inbox event is no longer pending"
        }
        tradeId
    }

    /**
     * Close only an explicitly selected open trade using a DEAL notification.
     * ORDER notifications describe order activity, not a confirmed execution/close.
     * Direction is not inferred because MT5 close-side notifications can oppose position side.
     */
    suspend fun applyAsCloseToExistingTrade(notificationId: String, tradeId: String): Boolean =
        database.withTransaction {
            val inbox = database.mt5NotificationInboxDao()
            val tradeDao = database.tradeRecordDao()
            val event = inbox.getPendingById(notificationId) ?: return@withTransaction false
            if (event.eventKind != "DEAL") return@withTransaction false
            val trade = tradeDao.getById(tradeId) ?: return@withTransaction false
            if (trade.closedAtEpochMillis != null) return@withTransaction false
            if (!trade.symbol.equals(event.symbol, ignoreCase = true)) return@withTransaction false
            if (event.price <= 0.0 || !event.price.isFinite()) return@withTransaction false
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
                    exitPrice = event.price,
                    closedAtEpochMillis = event.postedAtEpochMillis,
                    profitLoss = if (currencyCompatible) event.profit ?: trade.profitLoss else trade.profitLoss,
                    profitCurrencyCode = trade.profitCurrencyCode ?: event.profitCurrency,
                    notes = notes,
                    updatedAtEpochMillis = System.currentTimeMillis(),
                ),
            )
            check(inbox.markPendingReviewed(notificationId) == 1) {
                "MT5 inbox event is no longer pending"
            }
            true
        }
}
