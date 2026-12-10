package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeRecord
import kotlin.math.abs

/**
 * Candidates shown for an explicitly confirmed full-volume MT5 close.
 *
 * Keep this policy aligned with Mt5NotificationImportRepository.applyAsCloseToExistingTrade:
 * UI must not offer a trade that the transactional import boundary will reject.
 */
fun filterMt5CloseCandidates(
    notification: Mt5PendingNotification,
    trades: List<TradeRecord>,
): List<TradeRecord> {
    val eventPrice = notification.price ?: return emptyList()
    return trades.filter { trade ->
    val openVolume = trade.volume
    notification.eventKind == Mt5EventKind.DEAL &&
        notification.accountTicket.matches(Regex("[0-9]{1,32}")) &&
        eventPrice.isFinite() && eventPrice > 0.0 &&
        notification.volume.isFinite() && notification.volume > 0.0 &&
        trade.exitPrice == null && trade.closedAtEpochMillis == null &&
        trade.symbol.equals(notification.symbol, ignoreCase = true) &&
        (trade.mt5AccountTicket == null || trade.mt5AccountTicket == notification.accountTicket) &&
        openVolume != null && openVolume.isFinite() && openVolume > 0.0 &&
        abs(openVolume - notification.volume) <= 0.00000001 &&
        notification.postedAtEpochMillis >= trade.openedAtEpochMillis
    }
}
