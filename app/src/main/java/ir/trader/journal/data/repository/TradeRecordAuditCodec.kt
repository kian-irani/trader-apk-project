package ir.trader.journal.data.repository

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import org.json.JSONArray
import org.json.JSONObject

/** Deterministic, lossless snapshot encoding for append-only closed-trade edit history. */
internal object TradeRecordAuditCodec {
    fun encode(trade: TradeRecord): String = JSONObject()
        .put("id", trade.id)
        .put("symbol", trade.symbol)
        .put("direction", trade.direction.name)
        .put("entryPrice", trade.entryPrice)
        .putNullable("stopLoss", trade.stopLoss)
        .putNullable("takeProfit", trade.takeProfit)
        .putNullable("exitPrice", trade.exitPrice)
        .putNullable("volume", trade.volume)
        .put("openedAtEpochMillis", trade.openedAtEpochMillis)
        .putNullable("closedAtEpochMillis", trade.closedAtEpochMillis)
        .putNullable("profitLoss", trade.profitLoss)
        .putNullable("notes", trade.notes)
        .put("createdAtEpochMillis", trade.createdAtEpochMillis)
        .put("updatedAtEpochMillis", trade.updatedAtEpochMillis)
        .putNullable("accountAlias", trade.accountAlias)
        .putNullable("profitCurrencyCode", trade.profitCurrencyCode)
        .putNullable("mt5AccountTicket", trade.mt5AccountTicket)
        .putNullable("setupId", trade.setupId)
        .put("setupRuleTitles", JSONObject().apply {
            trade.setupRuleTitles.toSortedMap().forEach { (id, title) -> put(id, title) }
        })
        .put("setupChecklist", JSONObject().apply {
            trade.setupChecklist.toSortedMap().forEach { (id, checked) -> put(id, checked) }
        })
        .putNullable("emotionBefore", trade.emotionBefore)
        .putNullable("emotionAfter", trade.emotionAfter)
        .put("mistakeTags", JSONArray().apply { trade.mistakeTags.forEach { put(it) } })
        .putNullable("planAdherence", trade.planAdherence)
        .put("initialEntryPrice", trade.initialEntryPrice)
        .put("initialDirection", trade.initialDirection.name)
        .putNullable("initialStopLoss", trade.initialStopLoss)
        .putNullable("manualCurrentPrice", trade.manualCurrentPrice)
        .putNullable("manualCurrentPriceUpdatedAtEpochMillis", trade.manualCurrentPriceUpdatedAtEpochMillis)
        .toString()

    fun decode(json: String): TradeRecord {
        val source = JSONObject(json)
        val direction = TradeDirection.valueOf(source.getString("direction"))
        val initialEntry = if (source.has("initialEntryPrice") && !source.isNull("initialEntryPrice")) {
            source.getDouble("initialEntryPrice")
        } else {
            source.getDouble("entryPrice")
        }
        val initialDirection = if (source.has("initialDirection") && !source.isNull("initialDirection")) {
            TradeDirection.valueOf(source.getString("initialDirection"))
        } else {
            direction
        }
        val initialStop = if (source.has("initialStopLoss")) {
            source.doubleOrNull("initialStopLoss")
        } else {
            source.doubleOrNull("stopLoss")
        }
        val ruleTitles = source.optJSONObject("setupRuleTitles") ?: JSONObject()
        val checklist = source.optJSONObject("setupChecklist") ?: JSONObject()
        val mistakes = source.optJSONArray("mistakeTags") ?: JSONArray()
        return TradeRecord(
            id = source.getString("id"),
            symbol = source.getString("symbol"),
            direction = direction,
            entryPrice = source.getDouble("entryPrice"),
            stopLoss = source.doubleOrNull("stopLoss"),
            takeProfit = source.doubleOrNull("takeProfit"),
            exitPrice = source.doubleOrNull("exitPrice"),
            volume = source.doubleOrNull("volume"),
            openedAtEpochMillis = source.getLong("openedAtEpochMillis"),
            closedAtEpochMillis = source.longOrNull("closedAtEpochMillis"),
            profitLoss = source.doubleOrNull("profitLoss"),
            notes = source.stringOrNull("notes"),
            createdAtEpochMillis = source.getLong("createdAtEpochMillis"),
            updatedAtEpochMillis = source.getLong("updatedAtEpochMillis"),
            accountAlias = source.stringOrNull("accountAlias"),
            profitCurrencyCode = source.stringOrNull("profitCurrencyCode"),
            mt5AccountTicket = source.stringOrNull("mt5AccountTicket"),
            setupId = source.stringOrNull("setupId"),
            setupRuleTitles = buildMap {
                val keys = ruleTitles.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, ruleTitles.getString(key))
                }
            },
            setupChecklist = buildMap {
                val keys = checklist.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, checklist.getBoolean(key))
                }
            },
            emotionBefore = source.intOrNull("emotionBefore"),
            emotionAfter = source.intOrNull("emotionAfter"),
            mistakeTags = buildList {
                for (index in 0 until mistakes.length()) add(mistakes.getString(index))
            },
            planAdherence = source.booleanOrNull("planAdherence"),
            initialEntryPrice = initialEntry,
            initialDirection = initialDirection,
            initialStopLoss = initialStop,
            manualCurrentPrice = source.doubleOrNull("manualCurrentPrice"),
            manualCurrentPriceUpdatedAtEpochMillis = source.longOrNull("manualCurrentPriceUpdatedAtEpochMillis"),
        )
    }

    private fun JSONObject.putNullable(key: String, value: Any?): JSONObject =
        put(key, value ?: JSONObject.NULL)

    private fun JSONObject.stringOrNull(key: String): String? = if (isNull(key)) null else getString(key)
    private fun JSONObject.longOrNull(key: String): Long? = if (isNull(key)) null else getLong(key)
    private fun JSONObject.intOrNull(key: String): Int? = if (isNull(key)) null else getInt(key)
    private fun JSONObject.doubleOrNull(key: String): Double? = if (isNull(key)) null else getDouble(key)
    private fun JSONObject.booleanOrNull(key: String): Boolean? = if (isNull(key)) null else getBoolean(key)
}
