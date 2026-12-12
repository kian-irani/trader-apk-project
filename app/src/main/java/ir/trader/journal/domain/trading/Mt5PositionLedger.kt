package ir.trader.journal.domain.trading

import java.util.Currency
import kotlin.math.abs

/** One exit deal. [dealTicket] is the replay/idempotency key and remains a String. */
data class Mt5ExitFill(
    val dealTicket: String,
    val volume: Double,
    val price: Double,
    val closedAtEpochMillis: Long,
    val profit: Double? = null,
    val profitCurrency: String? = null,
)

enum class Mt5LedgerRejection { INVALID_FILL, EXCEEDS_INITIAL_VOLUME, DEAL_TICKET_CONFLICT }

sealed interface Mt5LedgerResult {
    data class Applied(val ledger: Mt5PositionLedger) : Mt5LedgerResult
    data class Duplicate(val ledger: Mt5PositionLedger) : Mt5LedgerResult
    data class Rejected(val reason: Mt5LedgerRejection) : Mt5LedgerResult
}

/**
 * Immutable partial-close accounting. Replays are idempotent and aggregate exit volume can
 * never exceed the original position volume. Arrival order does not affect derived results.
 */
data class Mt5PositionLedger(
    val initialVolume: Double,
    val fills: List<Mt5ExitFill> = emptyList(),
) {
    init {
        require(initialVolume.isFinite() && initialVolume > 0.0)
        require(fills.all { fill -> fill.isValid() })
        require(fills.map(Mt5ExitFill::dealTicket).distinct().size == fills.size)
        require(fills.sumOf(Mt5ExitFill::volume).let { it.isFinite() && it <= initialVolume + EPSILON })
    }

    private val ordered: List<Mt5ExitFill>
        get() = fills.sortedWith(compareBy(Mt5ExitFill::closedAtEpochMillis, Mt5ExitFill::dealTicket))

    val closedVolume: Double get() = fills.sumOf(Mt5ExitFill::volume)
    val remainingVolume: Double get() = (initialVolume - closedVolume).coerceAtLeast(0.0)
    val isClosed: Boolean get() = remainingVolume <= EPSILON
    val lastClosedAtEpochMillis: Long? get() = ordered.lastOrNull()?.closedAtEpochMillis

    /** Volume-weighted average; null when no exit fill has been accepted. */
    val averageExitPrice: Double?
        get() {
            if (fills.isEmpty() || closedVolume <= 0.0) return null
            return fills.sumOf { (it.volume / closedVolume) * it.price }
                .takeIf { it.isFinite() && it > 0.0 }
        }

    /** Profit is usable only when every fill supplies both P/L and the same valid currency. */
    val totalProfit: Double?
        get() {
            if (fills.isEmpty() || fills.any { it.profit == null || it.profitCurrency == null }) return null
            if (profitCurrency == null) return null
            return fills.sumOf { it.profit!! }.takeIf(Double::isFinite)
        }

    val profitCurrency: String?
        get() = fills.mapNotNull(Mt5ExitFill::profitCurrency).distinct().singleOrNull()

    fun applyExit(fill: Mt5ExitFill): Mt5LedgerResult {
        if (!fill.isValid()) return Mt5LedgerResult.Rejected(Mt5LedgerRejection.INVALID_FILL)
        fills.firstOrNull { it.dealTicket == fill.dealTicket }?.let { existing ->
            return if (existing == fill) Mt5LedgerResult.Duplicate(this)
            else Mt5LedgerResult.Rejected(Mt5LedgerRejection.DEAL_TICKET_CONFLICT)
        }
        val newClosedVolume = closedVolume + fill.volume
        if (!newClosedVolume.isFinite() || newClosedVolume > initialVolume + EPSILON) {
            return Mt5LedgerResult.Rejected(Mt5LedgerRejection.EXCEEDS_INITIAL_VOLUME)
        }
        return Mt5LedgerResult.Applied(copy(fills = fills + fill))
    }

    private fun Mt5ExitFill.isValid(): Boolean =
        dealTicket.isNotBlank() &&
            volume.isFinite() && volume > 0.0 &&
            price.isFinite() && price > 0.0 &&
            closedAtEpochMillis > 0L &&
            (profit == null || profit.isFinite()) &&
            (profitCurrency == null || runCatching {
                Currency.getInstance(profitCurrency).currencyCode == profitCurrency
            }.getOrDefault(false))

    companion object {
        const val EPSILON = 0.00000001
        fun approximatelyEqual(a: Double, b: Double): Boolean = abs(a - b) <= EPSILON
    }
}
