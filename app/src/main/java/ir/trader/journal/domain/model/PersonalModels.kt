package ir.trader.journal.domain.model

import java.util.UUID

data class CalendarEvent(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    val startsAtEpochMillis: Long,
    val endsAtEpochMillis: Long,
    val location: String? = null,
    val reminderMinutesBefore: Int? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
) {
    init {
        require(id.isNotBlank() && title.isNotBlank())
        require(startsAtEpochMillis > 0 && endsAtEpochMillis >= startsAtEpochMillis)
        require(reminderMinutesBefore == null || reminderMinutesBefore in 0..10080)
        require(createdAtEpochMillis > 0 && updatedAtEpochMillis >= createdAtEpochMillis)
    }
}

enum class FinanceKind { INCOME, EXPENSE }

/** Money is stored as integer minor units to avoid floating-point rounding. */
data class FinanceTransaction(
    val id: String = UUID.randomUUID().toString(),
    val kind: FinanceKind,
    val amountMinor: Long,
    val currencyCode: String,
    val category: String,
    val occurredAtEpochMillis: Long,
    val note: String? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
) {
    init {
        require(id.isNotBlank() && amountMinor > 0)
        require(currencyCode.matches(Regex("[A-Z]{3}")))
        require(category.isNotBlank() && occurredAtEpochMillis > 0)
        require(createdAtEpochMillis > 0 && updatedAtEpochMillis >= createdAtEpochMillis)
    }
}
