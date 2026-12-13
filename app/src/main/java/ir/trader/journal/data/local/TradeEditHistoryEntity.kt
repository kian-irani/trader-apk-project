package ir.trader.journal.data.local

/**
 * Stable local representation of one immutable trade edit revision.
 * Room registration is delivered with the incremental trade-edit persistence migration.
 */
data class TradeEditHistoryEntity(
    val id: String,
    val tradeId: String,
    val revision: Int,
    val editedAtEpochMillis: Long,
    val reason: String?,
    val changesJson: String,
)
