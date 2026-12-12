package ir.trader.journal.domain.model

import java.util.UUID

data class TradeFilterCriteria(
    val query: String = "",
    val symbol: String = "",
    val accountAlias: String = "",
    val setupId: String? = null,
    val sessionId: String? = null,
    val fromEpochDay: Long? = null,
    val toEpochDay: Long? = null,
) {
    init {
        require(query.length <= 120)
        require(symbol.length <= 32)
        require(accountAlias.length <= 64)
        require(setupId == null || (setupId.isNotBlank() && setupId.length <= 64))
        require(sessionId == null || sessionId in SESSION_IDS)
        require(fromEpochDay == null || fromEpochDay in MIN_EPOCH_DAY..MAX_EPOCH_DAY)
        require(toEpochDay == null || toEpochDay in MIN_EPOCH_DAY..MAX_EPOCH_DAY)
        require(fromEpochDay == null || toEpochDay == null || fromEpochDay <= toEpochDay)
    }

    val isEmpty: Boolean
        get() = query.isBlank() && symbol.isBlank() && accountAlias.isBlank() &&
            setupId == null && sessionId == null && fromEpochDay == null && toEpochDay == null

    companion object {
        val SESSION_IDS = setOf("london", "new_york", "tokyo")
        private const val MIN_EPOCH_DAY = -365_243_219_162L
        private const val MAX_EPOCH_DAY = 365_241_780_471L
    }
}

data class SavedTradeFilter(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val criteria: TradeFilterCriteria,
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
) {
    init {
        require(id.isNotBlank() && id.length <= 64)
        require(name == name.trim() && name.isNotBlank() && name.length <= 40)
        require(updatedAtEpochMillis > 0)
    }
}
