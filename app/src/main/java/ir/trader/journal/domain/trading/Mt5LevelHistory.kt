package ir.trader.journal.domain.trading

enum class Mt5LevelKind { STOP_LOSS, TAKE_PROFIT }

/** One immutable SL/TP change. A null [after] means the level was removed. */
data class Mt5LevelHistoryEntry(
    val kind: Mt5LevelKind,
    val before: Double?,
    val after: Double?,
    val changedAtEpochMillis: Long,
    val sourceEventId: String,
)

sealed interface Mt5LevelAppendResult {
    data class Applied(val history: Mt5LevelHistory, val discrepancies: Set<Mt5LevelKind>) : Mt5LevelAppendResult
    data class Duplicate(val history: Mt5LevelHistory) : Mt5LevelAppendResult
    data class Rejected(val reason: String) : Mt5LevelAppendResult
}

/**
 * Initial levels never mutate. Current levels are folded from the append-only event log in
 * (timestamp, source id) order, so replay and arrival order do not rewrite history.
 */
data class Mt5LevelHistory(
    val initialStopLoss: Double?,
    val initialTakeProfit: Double?,
    val entries: List<Mt5LevelHistoryEntry> = emptyList(),
) {
    init {
        require(validLevel(initialStopLoss) && validLevel(initialTakeProfit))
        require(entries.all { it.changedAtEpochMillis > 0L && it.sourceEventId.isNotBlank() &&
            validLevel(it.before) && validLevel(it.after) })
        require(entries.map { it.sourceEventId to it.kind }.distinct().size == entries.size)
    }

    val currentStopLoss: Double? get() = currentOf(Mt5LevelKind.STOP_LOSS, initialStopLoss)
    val currentTakeProfit: Double? get() = currentOf(Mt5LevelKind.TAKE_PROFIT, initialTakeProfit)

    /** Initial risk distance only; moved stops never replace the original risk basis. */
    fun initialRiskDistance(entryPrice: Double): Double? {
        val stop = initialStopLoss ?: return null
        if (!entryPrice.isFinite() || entryPrice <= 0.0) return null
        return kotlin.math.abs(entryPrice - stop).takeIf { it.isFinite() && it > 0.0 }
    }

    fun appendPositionModified(event: Mt5NotificationEvent, sourceEventId: String): Mt5LevelAppendResult {
        if (event.eventKind != Mt5EventKind.POSITION_MODIFIED || sourceEventId.isBlank() ||
            event.postedAtEpochMillis <= 0L) {
            return Mt5LevelAppendResult.Rejected("invalid position-modified event identity")
        }
        val newEntries = mutableListOf<Mt5LevelHistoryEntry>()
        val discrepancies = mutableSetOf<Mt5LevelKind>()
        var invalidChange = false

        fun consider(kind: Mt5LevelKind, previous: Mt5LevelChange, updated: Mt5LevelChange) {
            if (updated is Mt5LevelChange.Unspecified) return
            val beforeKnown = currentBefore(kind, event.postedAtEpochMillis, sourceEventId)
            val before = when (previous) {
                Mt5LevelChange.Unspecified -> beforeKnown
                Mt5LevelChange.Removed -> null
                is Mt5LevelChange.Set -> previous.price
            }
            val after = when (updated) {
                Mt5LevelChange.Unspecified -> return
                Mt5LevelChange.Removed -> null
                is Mt5LevelChange.Set -> updated.price
            }
            if (!validLevel(before) || !validLevel(after)) {
                invalidChange = true
                return
            }
            if (previous !== Mt5LevelChange.Unspecified && before != beforeKnown) discrepancies += kind
            newEntries += Mt5LevelHistoryEntry(kind, before, after, event.postedAtEpochMillis, sourceEventId)
        }

        consider(Mt5LevelKind.STOP_LOSS, event.previousStopLoss, event.updatedStopLoss)
        consider(Mt5LevelKind.TAKE_PROFIT, event.previousTakeProfit, event.updatedTakeProfit)
        if (invalidChange) return Mt5LevelAppendResult.Rejected("invalid level price")
        if (newEntries.isEmpty()) return Mt5LevelAppendResult.Rejected("no valid level change")

        val alreadyRecorded = entries.filter { it.sourceEventId == sourceEventId }
        if (alreadyRecorded.isNotEmpty()) {
            return if (alreadyRecorded.sortedBy { it.kind.name } == newEntries.sortedBy { it.kind.name }) {
                Mt5LevelAppendResult.Duplicate(this)
            } else {
                Mt5LevelAppendResult.Rejected("source event id was reused with different values")
            }
        }
        return Mt5LevelAppendResult.Applied(copy(entries = entries + newEntries), discrepancies)
    }

    private fun currentBefore(kind: Mt5LevelKind, timestamp: Long, sourceEventId: String): Double? {
        val initial = if (kind == Mt5LevelKind.STOP_LOSS) initialStopLoss else initialTakeProfit
        return entries.asSequence()
            .filter { it.kind == kind && it.sourceEventId != sourceEventId }
            .filter { it.changedAtEpochMillis < timestamp ||
                (it.changedAtEpochMillis == timestamp && it.sourceEventId < sourceEventId) }
            .sortedWith(compareBy(Mt5LevelHistoryEntry::changedAtEpochMillis, Mt5LevelHistoryEntry::sourceEventId))
            .fold(initial) { _, entry -> entry.after }
    }

    private fun currentOf(kind: Mt5LevelKind, initial: Double?): Double? =
        entries.asSequence()
            .filter { it.kind == kind }
            .sortedWith(compareBy(Mt5LevelHistoryEntry::changedAtEpochMillis, Mt5LevelHistoryEntry::sourceEventId))
            .fold(initial) { _, entry -> entry.after }

    private fun validLevel(value: Double?): Boolean = value == null || (value.isFinite() && value > 0.0)
}
