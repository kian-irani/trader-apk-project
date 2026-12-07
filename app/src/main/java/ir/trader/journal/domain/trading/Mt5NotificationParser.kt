package ir.trader.journal.domain.trading

import java.util.Locale

enum class Mt5EventKind { ORDER, DEAL }
enum class Mt5TradeSide { BUY, SELL }

/**
 * A deliberately conservative projection of an MT5 push notification.
 *
 * The parser accepts only the documented, ticket-prefixed trade-line shape. It does not
 * infer missing prices, account metadata, position state, or monetary risk.
 */
data class Mt5NotificationEvent(
    val accountTicket: String,
    val eventKind: Mt5EventKind,
    val referenceTicket: String,
    val side: Mt5TradeSide,
    val volume: Double,
    val symbol: String,
    val price: Double,
    val stopLoss: Double?,
    val takeProfit: Double?,
    val profit: Double?,
    val profitCurrency: String?,
    val postedAtEpochMillis: Long,
)

object Mt5NotificationParser {
    private val header = Regex(
        """^\s*'(?<account>\d+)'\s*:\s*(?<kind>order|deal)\s*#(?<ticket>\d+)\s+(?<side>buy|sell)\s+(?<volume>\d+(?:\.\d+)?)\s+(?<symbol>[A-Za-z0-9._-]{1,24})\s+at\s+(?<price>\d+(?:\.\d+)?)(?<tail>.*)$""",
        RegexOption.IGNORE_CASE,
    )
    private val sl = Regex("""(?:^|\s)sl:\s*(\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val tp = Regex("""(?:^|\s)tp:\s*(\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val profit = Regex("""(?:^|\s)profit:\s*(-?\d+(?:\.\d+)?)\s*([A-Za-z]{3,8})?""", RegexOption.IGNORE_CASE)

    fun parse(text: String, postedAtEpochMillis: Long): Mt5NotificationEvent? {
        if (text.isBlank() || postedAtEpochMillis <= 0L) return null
        val match = header.matchEntire(text) ?: return null
        val values = match.groups
        val volume = values["volume"]?.value?.toDoubleOrNull() ?: return null
        val price = values["price"]?.value?.toDoubleOrNull() ?: return null
        if (!volume.isFinite() || volume <= 0.0 || !price.isFinite() || price <= 0.0) return null

        val tail = values["tail"]?.value.orEmpty()
        val stopLoss = sl.find(tail)?.groupValues?.get(1)?.toDoubleOrNull()
        val takeProfit = tp.find(tail)?.groupValues?.get(1)?.toDoubleOrNull()
        val profitMatch = profit.find(tail)
        val profitValue = profitMatch?.groupValues?.get(1)?.toDoubleOrNull()
        val currency = profitMatch?.groupValues?.getOrNull(2)?.takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT)

        return Mt5NotificationEvent(
            accountTicket = values["account"]?.value ?: return null,
            eventKind = when (values["kind"]?.value?.lowercase(Locale.ROOT)) {
                "order" -> Mt5EventKind.ORDER
                "deal" -> Mt5EventKind.DEAL
                else -> return null
            },
            referenceTicket = values["ticket"]?.value ?: return null,
            side = when (values["side"]?.value?.lowercase(Locale.ROOT)) {
                "buy" -> Mt5TradeSide.BUY
                "sell" -> Mt5TradeSide.SELL
                else -> return null
            },
            volume = volume,
            symbol = values["symbol"]?.value?.uppercase(Locale.ROOT) ?: return null,
            price = price,
            stopLoss = stopLoss,
            takeProfit = takeProfit,
            profit = profitValue,
            profitCurrency = currency,
            postedAtEpochMillis = postedAtEpochMillis,
        )
    }
}
