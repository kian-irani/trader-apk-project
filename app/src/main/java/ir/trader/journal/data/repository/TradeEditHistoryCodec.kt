package ir.trader.journal.data.repository

import ir.trader.journal.data.local.TradeEditHistoryEntity
import ir.trader.journal.domain.trading.TradeEditRecord
import ir.trader.journal.domain.trading.TradeEditField
import ir.trader.journal.domain.trading.TradeFieldChange
import org.json.JSONArray
import org.json.JSONObject

/**
 * Stable, locale-independent Room representation for append-only edit history.
 * Unknown future field names are ignored so a newer history row cannot crash an older reader.
 */
internal object TradeEditHistoryCodec {
    fun encode(record: TradeEditRecord): TradeEditHistoryEntity = TradeEditHistoryEntity(
        id = record.id,
        tradeId = record.tradeId,
        revision = record.revision,
        editedAtEpochMillis = record.editedAtEpochMillis,
        reason = record.reason,
        changesJson = JSONArray().apply {
            record.changes.forEach { change ->
                put(
                    JSONObject()
                        .put("f", change.field.name)
                        .put("b", change.before ?: JSONObject.NULL)
                        .put("a", change.after ?: JSONObject.NULL)
                        .put("d", change.derived),
                )
            }
        }.toString(),
    )

    fun decode(row: TradeEditHistoryEntity): TradeEditRecord? {
        val array = runCatching { JSONArray(row.changesJson) }.getOrNull() ?: return null
        val changes = buildList {
            for (index in 0 until array.length()) {
                val item = runCatching { array.getJSONObject(index) }.getOrNull() ?: continue
                val fieldName = item.optString("f").takeIf { it.isNotBlank() } ?: continue
                val field = TradeEditField.entries.firstOrNull { it.name == fieldName } ?: continue
                val before = item.optionalString("b")
                val after = item.optionalString("a")
                add(TradeFieldChange(field, before, after, item.optBoolean("d", false)))
            }
        }
        if (changes.isEmpty()) return null
        return runCatching {
            TradeEditRecord(
                id = row.id,
                tradeId = row.tradeId,
                revision = row.revision,
                editedAtEpochMillis = row.editedAtEpochMillis,
                changes = changes,
                reason = row.reason,
            )
        }.getOrNull()
    }

    private fun JSONObject.optionalString(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).takeIf { it.isNotEmpty() }
}
