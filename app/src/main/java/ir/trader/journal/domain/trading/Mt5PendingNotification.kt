package ir.trader.journal.domain.trading

/** Persistence-independent projection exposed to Native UI for pending MT5 notification review. */
data class Mt5PendingNotification(
    val id: String,
    val accountTicket: String,
    val eventKind: Mt5EventKind,
    val referenceTicket: String,
    val side: Mt5TradeSide,
    val volume: Double,
    val symbol: String,
    val price: Double?,
    val stopLoss: Double?,
    val takeProfit: Double?,
    val profit: Double?,
    val profitCurrency: String?,
    val postedAtEpochMillis: Long,
    val capturedAtEpochMillis: Long,
    val reviewed: Boolean,
    val eventDetails: Mt5NotificationEvent? = null,
    val autoAppliedTradeId: String? = null,
    val autoAppliedAction: String? = null,
    val autoAppliedBy: String? = null,
    val autoAppliedAtEpochMillis: Long? = null,
    val autoUndoneAtEpochMillis: Long? = null,
)
