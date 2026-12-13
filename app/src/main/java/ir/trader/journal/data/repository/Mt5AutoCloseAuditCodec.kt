package ir.trader.journal.data.repository

import ir.trader.journal.data.local.TradeRecordEntity
import org.json.JSONObject

/** Values changed by an automatic full-close action; unrelated trade fields are never rewritten. */
internal data class Mt5AutoCloseSnapshot(
    val exitPrice: Double?,
    val closedAtEpochMillis: Long?,
    val profitLoss: Double?,
    val profitCurrencyCode: String?,
    val notes: String?,
    val updatedAtEpochMillis: Long,
) {
    fun matches(trade: TradeRecordEntity): Boolean =
        exitPrice == trade.exitPrice &&
            closedAtEpochMillis == trade.closedAtEpochMillis &&
            profitLoss == trade.profitLoss &&
            profitCurrencyCode == trade.profitCurrencyCode &&
            notes == trade.notes &&
            updatedAtEpochMillis == trade.updatedAtEpochMillis

    fun applyTo(trade: TradeRecordEntity): TradeRecordEntity = trade.copy(
        exitPrice = exitPrice,
        closedAtEpochMillis = closedAtEpochMillis,
        profitLoss = profitLoss,
        profitCurrencyCode = profitCurrencyCode,
        notes = notes,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )
}

internal object Mt5AutoCloseAuditCodec {
    fun from(trade: TradeRecordEntity) = Mt5AutoCloseSnapshot(
        exitPrice = trade.exitPrice,
        closedAtEpochMillis = trade.closedAtEpochMillis,
        profitLoss = trade.profitLoss,
        profitCurrencyCode = trade.profitCurrencyCode,
        notes = trade.notes,
        updatedAtEpochMillis = trade.updatedAtEpochMillis,
    )

    fun encode(snapshot: Mt5AutoCloseSnapshot): String = JSONObject()
        .putNullable("exitPrice", snapshot.exitPrice)
        .putNullable("closedAtEpochMillis", snapshot.closedAtEpochMillis)
        .putNullable("profitLoss", snapshot.profitLoss)
        .putNullable("profitCurrencyCode", snapshot.profitCurrencyCode)
        .putNullable("notes", snapshot.notes)
        .put("updatedAtEpochMillis", snapshot.updatedAtEpochMillis)
        .toString()

    fun decode(json: String): Mt5AutoCloseSnapshot {
        val item = JSONObject(json)
        return Mt5AutoCloseSnapshot(
            exitPrice = item.doubleOrNull("exitPrice"),
            closedAtEpochMillis = item.longOrNull("closedAtEpochMillis"),
            profitLoss = item.doubleOrNull("profitLoss"),
            profitCurrencyCode = item.stringOrNull("profitCurrencyCode"),
            notes = item.stringOrNull("notes"),
            updatedAtEpochMillis = item.getLong("updatedAtEpochMillis"),
        )
    }

    private fun JSONObject.putNullable(name: String, value: Any?): JSONObject =
        put(name, value ?: JSONObject.NULL)

    private fun JSONObject.stringOrNull(name: String): String? =
        if (isNull(name)) null else getString(name)

    private fun JSONObject.doubleOrNull(name: String): Double? =
        if (isNull(name)) null else getDouble(name)

    private fun JSONObject.longOrNull(name: String): Long? =
        if (isNull(name)) null else getLong(name)
}
