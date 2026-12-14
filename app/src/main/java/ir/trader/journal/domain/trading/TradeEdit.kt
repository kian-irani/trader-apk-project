package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeRecord
import java.math.BigDecimal
import java.util.UUID

/** Keep = leave the field alone; Set(value) = replace it (Set(null) clears a nullable field). */
sealed interface FieldPatch<out T> {
    data object Keep : FieldPatch<Nothing>
    data class Set<out T>(val value: T) : FieldPatch<T>
}

enum class TradeEditField {
    ENTRY_PRICE, STOP_LOSS, INITIAL_STOP_LOSS, TAKE_PROFIT, EXIT_PRICE, VOLUME,
    OPENED_AT, CLOSED_AT, PROFIT_LOSS, PROFIT_CURRENCY, NOTES,
}

/**
 * User-requested change to a CLOSED trade. Symbol, direction and account identity are deliberately not editable:
 * MT5 matching and currency isolation depend on them. profitLoss is never recomputed (no balance/contract data).
 */
data class TradeEdit(
    val entryPrice: FieldPatch<Double> = FieldPatch.Keep,
    val stopLoss: FieldPatch<Double?> = FieldPatch.Keep,
    val initialStopLoss: FieldPatch<Double?> = FieldPatch.Keep,
    val takeProfit: FieldPatch<Double?> = FieldPatch.Keep,
    val exitPrice: FieldPatch<Double?> = FieldPatch.Keep,
    val volume: FieldPatch<Double?> = FieldPatch.Keep,
    val openedAtEpochMillis: FieldPatch<Long> = FieldPatch.Keep,
    val closedAtEpochMillis: FieldPatch<Long?> = FieldPatch.Keep,
    val profitLoss: FieldPatch<Double?> = FieldPatch.Keep,
    val profitCurrencyCode: FieldPatch<String?> = FieldPatch.Keep,
    val notes: FieldPatch<String?> = FieldPatch.Keep,
    val reason: String? = null,
)

/** Values are canonical strings so history is storage-agnostic and stable across locales. */
data class TradeFieldChange(
    val field: TradeEditField,
    val before: String?,
    val after: String?,
    /** True when the system, not the user, produced this change (legacy initial-stop freeze). */
    val derived: Boolean = false,
)

/** One immutable history row. Never updated or deleted by itself; removed only together with its trade. */
data class TradeEditRecord(
    val id: String = UUID.randomUUID().toString(),
    val tradeId: String,
    val revision: Int,
    val editedAtEpochMillis: Long,
    val changes: List<TradeFieldChange>,
    val reason: String? = null,
) {
    init {
        require(id.isNotBlank() && id.length <= 64)
        require(tradeId.isNotBlank() && tradeId.length <= 64)
        require(revision >= 1)
        require(editedAtEpochMillis > 0L)
        require(changes.isNotEmpty() && changes.map { it.field }.distinct().size == changes.size)
        require(reason == null || (reason == reason.trim() && reason.isNotBlank() && reason.length <= MAX_REASON))
    }

    companion object { const val MAX_REASON = 200 }
}

sealed interface TradeEditError {
    data object NotFound : TradeEditError
    data object NotClosed : TradeEditError
    data object CannotReopen : TradeEditError
    data object CannotClearExitPrice : TradeEditError
    data object ReasonTooLong : TradeEditError
    data class InvalidRecord(val message: String) : TradeEditError
}

enum class TradeEditWarning {
    /** Entry/exit/volume changed but profitLoss was not edited; it is NOT recomputed automatically. */
    PROFIT_LOSS_NOT_RECALCULATED,
}

sealed interface TradeEditResult {
    data class Applied(val trade: TradeRecord, val record: TradeEditRecord, val warnings: Set<TradeEditWarning>) : TradeEditResult
    data object NoChange : TradeEditResult
    data class Rejected(val errors: List<TradeEditError>) : TradeEditResult
}

object TradeEditor {
    fun apply(
        trade: TradeRecord,
        edit: TradeEdit,
        nextRevision: Int,
        nowMillis: Long,
        idFactory: () -> String = { UUID.randomUUID().toString() },
    ): TradeEditResult {
        if (trade.closedAtEpochMillis == null) return TradeEditResult.Rejected(listOf(TradeEditError.NotClosed))
        val errors = mutableListOf<TradeEditError>()
        val reason = edit.reason?.trim()?.takeIf { it.isNotEmpty() }
        if (reason != null && reason.length > TradeEditRecord.MAX_REASON) errors += TradeEditError.ReasonTooLong
        val closedPatch = edit.closedAtEpochMillis
        if (closedPatch is FieldPatch.Set && closedPatch.value == null) errors += TradeEditError.CannotReopen
        val exitPatch = edit.exitPrice
        if (exitPatch is FieldPatch.Set && exitPatch.value == null && trade.exitPrice != null) errors += TradeEditError.CannotClearExitPrice
        if (errors.isNotEmpty()) return TradeEditResult.Rejected(errors)

        var initialPatch = edit.initialStopLoss
        val stopWillChange = edit.stopLoss.let { it is FieldPatch.Set && it.value != trade.stopLoss }
        val freezeLegacy = stopWillChange && initialPatch is FieldPatch.Keep && trade.initialStopLoss == null && trade.stopLoss != null
        if (freezeLegacy) initialPatch = FieldPatch.Set(trade.stopLoss)

        val candidate = runCatching {
            trade.copy(
                entryPrice = edit.entryPrice.resolve(trade.entryPrice),
                stopLoss = edit.stopLoss.resolve(trade.stopLoss),
                initialStopLoss = initialPatch.resolve(trade.initialStopLoss),
                takeProfit = edit.takeProfit.resolve(trade.takeProfit),
                exitPrice = edit.exitPrice.resolve(trade.exitPrice),
                volume = edit.volume.resolve(trade.volume),
                openedAtEpochMillis = edit.openedAtEpochMillis.resolve(trade.openedAtEpochMillis),
                closedAtEpochMillis = edit.closedAtEpochMillis.resolve(trade.closedAtEpochMillis),
                profitLoss = edit.profitLoss.resolve(trade.profitLoss),
                profitCurrencyCode = edit.profitCurrencyCode.resolve(trade.profitCurrencyCode),
                notes = edit.notes.resolve(trade.notes),
                updatedAtEpochMillis = maxOf(nowMillis, trade.updatedAtEpochMillis),
            )
        }.getOrElse { e ->
            if (e is IllegalArgumentException) return TradeEditResult.Rejected(listOf(TradeEditError.InvalidRecord(e.message ?: "invalid")))
            throw e
        }

        val changes = diff(trade, candidate, derivedInitial = freezeLegacy)
        if (changes.none { !it.derived }) return TradeEditResult.NoChange
        val record = runCatching {
            TradeEditRecord(idFactory(), trade.id, nextRevision, nowMillis, changes, reason)
        }.getOrElse { e ->
            if (e is IllegalArgumentException) return TradeEditResult.Rejected(listOf(TradeEditError.InvalidRecord(e.message ?: "invalid")))
            throw e
        }
        val touched = changes.map { it.field }.toSet()
        val warnings = if (touched.any { it in PL_DEPENDENCIES } && TradeEditField.PROFIT_LOSS !in touched)
            setOf(TradeEditWarning.PROFIT_LOSS_NOT_RECALCULATED) else emptySet()
        return TradeEditResult.Applied(candidate, record, warnings)
    }

    private val PL_DEPENDENCIES = setOf(TradeEditField.ENTRY_PRICE, TradeEditField.EXIT_PRICE, TradeEditField.VOLUME)

    private fun <T> FieldPatch<T>.resolve(current: T): T = when (this) {
        is FieldPatch.Keep -> current
        is FieldPatch.Set -> value
    }

    private fun diff(a: TradeRecord, b: TradeRecord, derivedInitial: Boolean): List<TradeFieldChange> = buildList {
        fun num(field: TradeEditField, x: Double?, y: Double?, derived: Boolean = false) {
            if (x != y) add(TradeFieldChange(field, canonical(x), canonical(y), derived))
        }
        num(TradeEditField.ENTRY_PRICE, a.entryPrice, b.entryPrice)
        num(TradeEditField.STOP_LOSS, a.stopLoss, b.stopLoss)
        num(TradeEditField.INITIAL_STOP_LOSS, a.initialStopLoss, b.initialStopLoss, derivedInitial)
        num(TradeEditField.TAKE_PROFIT, a.takeProfit, b.takeProfit)
        num(TradeEditField.EXIT_PRICE, a.exitPrice, b.exitPrice)
        num(TradeEditField.VOLUME, a.volume, b.volume)
        if (a.openedAtEpochMillis != b.openedAtEpochMillis) add(TradeFieldChange(TradeEditField.OPENED_AT, a.openedAtEpochMillis.toString(), b.openedAtEpochMillis.toString()))
        if (a.closedAtEpochMillis != b.closedAtEpochMillis) add(TradeFieldChange(TradeEditField.CLOSED_AT, a.closedAtEpochMillis?.toString(), b.closedAtEpochMillis?.toString()))
        num(TradeEditField.PROFIT_LOSS, a.profitLoss, b.profitLoss)
        if (a.profitCurrencyCode != b.profitCurrencyCode) add(TradeFieldChange(TradeEditField.PROFIT_CURRENCY, a.profitCurrencyCode, b.profitCurrencyCode))
        if (a.notes != b.notes) add(TradeFieldChange(TradeEditField.NOTES, a.notes, b.notes))
    }

    /** Locale-independent, no scientific notation, no trailing zeros: 1.0E-4 -> "0.0001", 2000.0 -> "2000". */
    fun canonical(value: Double?): String? = value?.let { BigDecimal(it.toString()).stripTrailingZeros().toPlainString() }
}

object TradeEditHistoryRules {
    fun nextRevision(history: List<TradeEditRecord>): Int = (history.maxOfOrNull { it.revision } ?: 0) + 1

    /** Append-only invariant: same trade, contiguous revision, non-decreasing time. */
    fun canAppend(history: List<TradeEditRecord>, record: TradeEditRecord): Boolean {
        if (history.any { it.tradeId != record.tradeId }) return false
        if (record.revision != nextRevision(history)) return false
        val last = history.maxByOrNull { it.revision }
        return last == null || record.editedAtEpochMillis >= last.editedAtEpochMillis
    }

    fun isValidChain(history: List<TradeEditRecord>): Boolean {
        val ordered = history.sortedBy { it.revision }
        return ordered.withIndex().all { (i, r) -> r.revision == i + 1 && r.tradeId == ordered.first().tradeId } &&
            ordered.zipWithNext().all { (a, b) -> b.editedAtEpochMillis >= a.editedAtEpochMillis }
    }
}
