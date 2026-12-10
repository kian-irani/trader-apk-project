package ir.trader.journal.domain.trading

import java.util.Locale
import java.util.Currency

enum class Mt5EventKind { ORDER, DEAL }
enum class Mt5TradeSide { BUY, SELL }

/**
 * Conservative projection of a recognized MT5 trade notification.
 *
 * The parser never infers missing prices, account metadata, position state or monetary risk.
 * Unrecognized or internally inconsistent notifications are rejected for manual review.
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
        """^\s*'(?<account>\d+)'\s*:\s*(?<kind>order|deal)\s*#(?<ticket>\d+)\s+(?<side>buy|sell)\s+(?<volume>\d+(?:\.\d+)?)\s+(?<symbol>[A-Za-z0-9._-]{1,16})\s+at\s+(?<price>\d+(?:\.\d+)?)(?=$|\s+(?!\d))(?<tail>.*)$""",
        RegexOption.IGNORE_CASE,
    )
    private val sl = Regex("""(?:^|\s)sl:\s*(-?\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val tp = Regex("""(?:^|\s)tp:\s*(-?\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val profit = Regex("""(?:^|\s)profit:\s*(-?\d+(?:\.\d+)?)(?:\s+([A-Za-z]{3})(?![A-Za-z]))?""", RegexOption.IGNORE_CASE)

    fun parse(text: String, postedAtEpochMillis: Long): Mt5NotificationEvent? {
        if (postedAtEpochMillis <= 0L) return null
        val normalized = Mt5NotificationNormalizer.normalize(text) ?: return null
        val match = header.matchEntire(normalized) ?: return null
        val values = match.groups
        val volume = values["volume"]?.value?.toDoubleOrNull() ?: return null
        val price = values["price"]?.value?.toDoubleOrNull() ?: return null
        if (!volume.isFinite() || volume <= 0.0 || !price.isFinite() || price <= 0.0) return null

        val tail = values["tail"]?.value.orEmpty()
        val stopLossField = optionalNumber(tail, "sl", sl)
        val takeProfitField = optionalNumber(tail, "tp", tp)
        val profitField = optionalNumber(tail, "profit", profit)
        if (!stopLossField.valid || !takeProfitField.valid || !profitField.valid) return null
        val stopLoss = stopLossField.value
        val takeProfit = takeProfitField.value
        val profitValue = profitField.value
        val profitMatch = profit.find(tail)
        val currency = profitMatch?.groupValues?.getOrNull(2)
            ?.takeIf(String::isNotBlank)
            ?.uppercase(Locale.ROOT)
            ?.takeIf { code -> runCatching { Currency.getInstance(code) }.isSuccess }

        val side = when (values["side"]?.value?.lowercase(Locale.ROOT)) {
            "buy" -> Mt5TradeSide.BUY
            "sell" -> Mt5TradeSide.SELL
            else -> return null
        }
        if ((stopLoss != null && !stopLoss.isFinite()) || (takeProfit != null && !takeProfit.isFinite())) return null
        when (side) {
            Mt5TradeSide.BUY -> {
                if (stopLoss != null && stopLoss >= price) return null
                if (takeProfit != null && takeProfit <= price) return null
            }
            Mt5TradeSide.SELL -> {
                if (stopLoss != null && stopLoss <= price) return null
                if (takeProfit != null && takeProfit >= price) return null
            }
        }

        return Mt5NotificationEvent(
            accountTicket = values["account"]?.value ?: return null,
            eventKind = when (values["kind"]?.value?.lowercase(Locale.ROOT)) {
                "order" -> Mt5EventKind.ORDER
                "deal" -> Mt5EventKind.DEAL
                else -> return null
            },
            referenceTicket = values["ticket"]?.value ?: return null,
            side = side,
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

    private data class OptionalField(val valid: Boolean, val value: Double?)

    /**
     * An absent field is valid and remains null. A present but malformed/duplicate field
     * invalidates the notification so it is queued for manual review instead of being guessed.
     */
    private fun optionalNumber(tail: String, name: String, pattern: Regex): OptionalField {
        val marker = Regex("""(?:^|\s)$name:""", RegexOption.IGNORE_CASE)
        val matches = pattern.findAll(tail).toList()
        val present = marker.containsMatchIn(tail)
        if (!present) return OptionalField(valid = true, value = null)
        if (matches.size != 1) return OptionalField(valid = false, value = null)
        val value = matches.single().groupValues[1].toDoubleOrNull()
            ?: return OptionalField(valid = false, value = null)
        if (!value.isFinite() || (name != "profit" && value <= 0.0)) {
            return OptionalField(valid = false, value = null)
        }
        return OptionalField(valid = true, value = value)
    }
}
