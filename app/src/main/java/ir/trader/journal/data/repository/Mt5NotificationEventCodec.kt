package ir.trader.journal.data.repository

import ir.trader.journal.domain.trading.Mt5EventKind
import ir.trader.journal.domain.trading.Mt5LevelChange
import ir.trader.journal.domain.trading.Mt5NotificationEvent
import ir.trader.journal.domain.trading.Mt5OrderOperation
import ir.trader.journal.domain.trading.Mt5OrderType
import ir.trader.journal.domain.trading.Mt5TradeSide
import org.json.JSONObject

/**
 * Encodes only parser-derived MT5 fields needed for safe review and exact ticket matching.
 * The raw notification body is deliberately never accepted by this codec.
 */
internal object Mt5NotificationEventCodec {
    fun encode(event: Mt5NotificationEvent): String = JSONObject()
        .put("accountTicket", event.accountTicket)
        .put("eventKind", event.eventKind.name)
        .putNullable("orderOperation", event.orderOperation?.name)
        .putNullable("orderType", event.orderType?.name)
        .put("referenceTicket", event.referenceTicket)
        .put("side", event.side.name)
        .put("volume", event.volume)
        .put("symbol", event.symbol)
        .putNullable("price", event.price)
        .putNullable("stopLoss", event.stopLoss)
        .putNullable("takeProfit", event.takeProfit)
        .putNullable("profit", event.profit)
        .putNullable("profitCurrency", event.profitCurrency)
        .put("postedAtEpochMillis", event.postedAtEpochMillis)
        .putNullable("entryPrice", event.entryPrice)
        .putNullable("triggerPrice", event.triggerPrice)
        .putNullable("executionPrice", event.executionPrice)
        .putNullable("dealPrice", event.dealPrice)
        .putNullable("orderTicket", event.orderTicket)
        .putNullable("dealTicket", event.dealTicket)
        .putNullable("relatedOrderTicket", event.relatedOrderTicket)
        .putNullable("positionTicket", event.positionTicket)
        .put("previousStopLoss", event.previousStopLoss.toJson())
        .put("updatedStopLoss", event.updatedStopLoss.toJson())
        .put("previousTakeProfit", event.previousTakeProfit.toJson())
        .put("updatedTakeProfit", event.updatedTakeProfit.toJson())
        .toString()

    fun decode(json: String?): Mt5NotificationEvent? {
        if (json.isNullOrBlank()) return null
        return runCatching {
            val item = JSONObject(json)
            Mt5NotificationEvent(
                accountTicket = item.getString("accountTicket"),
                eventKind = Mt5EventKind.valueOf(item.getString("eventKind")),
                orderOperation = item.stringOrNull("orderOperation")?.let(Mt5OrderOperation::valueOf),
                orderType = item.stringOrNull("orderType")?.let(Mt5OrderType::valueOf),
                referenceTicket = item.optString("referenceTicket", ""),
                side = Mt5TradeSide.valueOf(item.getString("side")),
                volume = item.getDouble("volume"),
                symbol = item.getString("symbol"),
                price = item.doubleOrNull("price"),
                stopLoss = item.doubleOrNull("stopLoss"),
                takeProfit = item.doubleOrNull("takeProfit"),
                profit = item.doubleOrNull("profit"),
                profitCurrency = item.stringOrNull("profitCurrency"),
                postedAtEpochMillis = item.getLong("postedAtEpochMillis"),
                entryPrice = item.doubleOrNull("entryPrice"),
                triggerPrice = item.doubleOrNull("triggerPrice"),
                executionPrice = item.doubleOrNull("executionPrice"),
                dealPrice = item.doubleOrNull("dealPrice"),
                orderTicket = item.stringOrNull("orderTicket"),
                dealTicket = item.stringOrNull("dealTicket"),
                relatedOrderTicket = item.stringOrNull("relatedOrderTicket"),
                positionTicket = item.stringOrNull("positionTicket"),
                previousStopLoss = item.optJSONObject("previousStopLoss")?.toLevelChange()
                    ?: Mt5LevelChange.Unspecified,
                updatedStopLoss = item.optJSONObject("updatedStopLoss")?.toLevelChange()
                    ?: Mt5LevelChange.Unspecified,
                previousTakeProfit = item.optJSONObject("previousTakeProfit")?.toLevelChange()
                    ?: Mt5LevelChange.Unspecified,
                updatedTakeProfit = item.optJSONObject("updatedTakeProfit")?.toLevelChange()
                    ?: Mt5LevelChange.Unspecified,
            )
        }.getOrNull()
    }

    private fun Mt5LevelChange.toJson(): JSONObject = when (this) {
        Mt5LevelChange.Unspecified -> JSONObject().put("kind", "UNSPECIFIED")
        Mt5LevelChange.Removed -> JSONObject().put("kind", "REMOVED")
        is Mt5LevelChange.Set -> JSONObject().put("kind", "SET").put("price", price)
    }

    private fun JSONObject.toLevelChange(): Mt5LevelChange = when (getString("kind")) {
        "UNSPECIFIED" -> Mt5LevelChange.Unspecified
        "REMOVED" -> Mt5LevelChange.Removed
        "SET" -> Mt5LevelChange.Set(getDouble("price"))
        else -> error("Unsupported level change kind")
    }

    private fun JSONObject.putNullable(name: String, value: Any?): JSONObject =
        put(name, value ?: JSONObject.NULL)

    private fun JSONObject.stringOrNull(name: String): String? =
        if (isNull(name)) null else getString(name)

    private fun JSONObject.doubleOrNull(name: String): Double? =
        if (isNull(name)) null else getDouble(name)
}
