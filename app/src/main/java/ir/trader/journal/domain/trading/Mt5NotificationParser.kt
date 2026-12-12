package ir.trader.journal.domain.trading

import java.util.Locale
import java.util.Currency

enum class Mt5EventKind { ORDER, DEAL, POSITION_MODIFIED }
enum class Mt5TradeSide { BUY, SELL }
enum class Mt5OrderOperation { ADDED, MODIFIED, CANCELED, EXPIRED, UNKNOWN }
enum class Mt5OrderType { MARKET, LIMIT, STOP, STOP_LIMIT, UNKNOWN }

sealed interface Mt5LevelChange {
    data object Unspecified : Mt5LevelChange
    data object Removed : Mt5LevelChange
    data class Set(val price: Double) : Mt5LevelChange
}

sealed interface Mt5LevelChange {
    data object Unspecified : Mt5LevelChange
    data object Removed : Mt5LevelChange
    data class Set(val price: Double) : Mt5LevelChange
}

/**
 * Conservative projection of a recognized MT5 trade notification.
 *
 * The parser never infers missing prices, account metadata, position state or monetary risk.
 * Unrecognized or internally inconsistent notifications are rejected for manual review.
 */
data class Mt5NotificationEvent(
    val accountTicket: String,
    val eventKind: Mt5EventKind,
    val orderOperation: Mt5OrderOperation? = null,
    val orderType: Mt5OrderType? = null,
    val referenceTicket: String,
    val side: Mt5TradeSide,
    val volume: Double,
    val symbol: String,
    /** Legacy raw `at` value retained for compatibility; never use it as a journal entry/exit price. */
    val price: Double?,
    val stopLoss: Double?,
    val takeProfit: Double?,
    val profit: Double?,
    val profitCurrency: String?,
    val postedAtEpochMillis: Long,
    /** Order-entry price only when the source explicitly identifies a LIMIT order. */
    val entryPrice: Double? = null,
    /** Stop trigger price only when the source explicitly identifies a STOP order. */
    val triggerPrice: Double? = null,
    /** Reserved for an explicit execution-price field; the supported grammar has none. */
    val executionPrice: Double? = null,
    /** Price reported by a DEAL notification. */
    val dealPrice: Double? = null,
    /** Ticket of the order represented by this event; remains a String to preserve all digits. */
    val orderTicket: String? = null,
    /** Ticket of the deal represented by this event; remains a String to preserve all digits. */
    val dealTicket: String? = null,
    /** Explicit `based on order #...` relationship; never inferred from symbol or time. */
    val relatedOrderTicket: String? = null,
    val positionTicket: String? = null,
    val previousStopLoss: Mt5LevelChange = Mt5LevelChange.Unspecified,
    val updatedStopLoss: Mt5LevelChange = Mt5LevelChange.Unspecified,
    val previousTakeProfit: Mt5LevelChange = Mt5LevelChange.Unspecified,
    val updatedTakeProfit: Mt5LevelChange = Mt5LevelChange.Unspecified,
)

object Mt5NotificationParser {
    private val header = Regex(
        """^\s*'(?<account>\d+)'\s*:\s*(?:(?<operation>[A-Za-z]+)\s+)?(?<kind>order|deal)\s*#(?<ticket>\d+)\s+(?<side>buy|sell)\s+(?:(?<orderType>stop limit|limit|stop)\s+)?(?<volume>\d+(?:\.\d+)?)\s+(?<symbol>[A-Za-z0-9._-]{1,16})\s+at\s+(?<price>market|\d+(?:\.\d+)?)(?=$|\s+(?!\d))(?<tail>.*)$""",
        RegexOption.IGNORE_CASE,
    )
    private val positionModifiedHeader = Regex(
        """^\s*'(?<account>\d+)'\s*:\s*POSITION\s+(?:(?:#(?<ticket>\d+))\s+)?(?<side>BUY|SELL)\s+(?<volume>\d+(?:\.\d+)?)\s+(?<symbol>[A-Z0-9._-]{1,16})\s+MODIFIED:\s*(?<before>.*?)\s*->\s*(?<after>.*?)\s*$""",
        RegexOption.IGNORE_CASE,
    )
    private val positionLevelField = Regex("""(?:^|[,\s]+)(SL|TP):\s*(\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val positionModifiedHeader = Regex(
        """^\\s*'(?<account>\\d+)'\\s*:\\s*POSITION\\s+(?:(?:#(?<ticket>\\d+))\\s+)?(?<side>BUY|SELL)\\s+(?<volume>\\d+(?:\\.\\d+)?)\\s+(?<symbol>[A-Z0-9._-]{1,16})\\s+MODIFIED:\\s*(?<before>.*?)\\s*->\\s*(?<after>.*?)\\s*$""",
        RegexOption.IGNORE_CASE,
    )
    private val positionLevelField = Regex("""(?:^|[,\\s]+)(SL|TP):\\s*(\\d+(?:\\.\\d+)?)""", RegexOption.IGNORE_CASE)
    private val sl = Regex("""(?:^|\s)sl:\s*(-?\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val tp = Regex("""(?:^|\s)tp:\s*(-?\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
    private val profit = Regex("""(?:^|\s)profit:\s*(-?(?:\d{1,3}(?:[ ,]\d{3})+|\d+)(?:\.\d+)?)(?:\s+([A-Za-z]{3,4})(?![A-Za-z]))?""", RegexOption.IGNORE_CASE)
    private val relatedOrderTicket = Regex("""(?:^|\s)BASED ON ORDER #(\d+)(?=$|[,\s])""", RegexOption.IGNORE_CASE)
    private val validTail = Regex(
        """^(?!.*\bDONE\b.*\bDONE\b)(?:\s*(?:DONE|SL:\s*-?\d+(?:\.\d+)?|TP:\s*-?\d+(?:\.\d+)?|PROFIT:\s*-?(?:\d{1,3}(?:[ ,]\d{3})+|\d+)(?:\.\d+)?(?:\s+(?!DONE\b)[A-Z]{3,4})?|BASED ON ORDER #\d+)(?:\s*,?\s*(?:DONE|SL:\s*-?\d+(?:\.\d+)?|TP:\s*-?\d+(?:\.\d+)?|PROFIT:\s*-?(?:\d{1,3}(?:[ ,]\d{3})+|\d+)(?:\.\d+)?(?:\s+(?!DONE\b)[A-Z]{3,4})?|BASED ON ORDER #\d+))*)?\s*$""",
    )

    fun parse(text: String, postedAtEpochMillis: Long): Mt5NotificationEvent? {
        if (postedAtEpochMillis <= 0L) return null
        val normalized = Mt5NotificationNormalizer.normalize(text) ?: return null
        parsePositionModified(normalized, postedAtEpochMillis)?.let { return it }
        parsePositionModified(normalized, postedAtEpochMillis)?.let { return it }
        val match = header.matchEntire(normalized) ?: return null
        val values = match.groups
        val eventKind = when (values["kind"]?.value?.lowercase(Locale.ROOT)) {
            "order" -> Mt5EventKind.ORDER
            "deal" -> Mt5EventKind.DEAL
            else -> return null
        }
        val operationToken = values["operation"]?.value?.lowercase(Locale.ROOT)
        val orderTypeToken = values["orderType"]?.value?.lowercase(Locale.ROOT)
        if (eventKind == Mt5EventKind.DEAL && (operationToken != null || orderTypeToken != null)) return null

        val rawPrice = values["price"]?.value ?: return null
        val marketWithoutPrice = eventKind == Mt5EventKind.ORDER && rawPrice.equals("market", ignoreCase = true)
        val price = rawPrice.toDoubleOrNull()
        if (eventKind == Mt5EventKind.DEAL &&
            (price == null || !price.isFinite() || price <= 0.0)
        ) return null
        if (eventKind == Mt5EventKind.ORDER && !marketWithoutPrice &&
            (price == null || !price.isFinite() || price <= 0.0)
        ) return null
        if (marketWithoutPrice && orderTypeToken != null) return null

        val volume = values["volume"]?.value?.toDoubleOrNull() ?: return null
        if (!volume.isFinite() || volume <= 0.0) return null

        val tail = values["tail"]?.value.orEmpty()
        if (!validTail.matches(tail)) return null
        val relatedOrderMatches = relatedOrderTicket.findAll(tail).toList()
        if (relatedOrderMatches.size > 1) return null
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
        if (price != null) {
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
        }

        val orderOperation = if (eventKind == Mt5EventKind.ORDER) {
            when (operationToken) {
                "added" -> Mt5OrderOperation.ADDED
                "modified" -> Mt5OrderOperation.MODIFIED
                "canceled", "cancelled" -> Mt5OrderOperation.CANCELED
                "expired" -> Mt5OrderOperation.EXPIRED
                else -> Mt5OrderOperation.UNKNOWN
            }
        } else {
            null
        }
        val orderType = if (eventKind == Mt5EventKind.ORDER) {
            when {
                marketWithoutPrice -> Mt5OrderType.MARKET
                orderTypeToken == "limit" -> Mt5OrderType.LIMIT
                orderTypeToken == "stop" -> Mt5OrderType.STOP
                orderTypeToken == "stop limit" -> Mt5OrderType.STOP_LIMIT
                else -> Mt5OrderType.UNKNOWN
            }
        } else {
            null
        }
        // The legacy "at" token is deliberately not assigned a universal meaning:
        // LIMIT supplies an entry price, STOP supplies a trigger price, and STOP_LIMIT
        // remains ambiguous because this grammar carries only one of its two prices.
        val entryPrice = price.takeIf { eventKind == Mt5EventKind.ORDER && orderType == Mt5OrderType.LIMIT }
        val triggerPrice = price.takeIf { eventKind == Mt5EventKind.ORDER && orderType == Mt5OrderType.STOP }
        val dealPrice = price.takeIf { eventKind == Mt5EventKind.DEAL }

        return Mt5NotificationEvent(
            accountTicket = values["account"]?.value ?: return null,
            eventKind = eventKind,
            orderOperation = orderOperation,
            orderType = orderType,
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
            entryPrice = entryPrice,
            triggerPrice = triggerPrice,
            executionPrice = null,
            dealPrice = dealPrice,
            orderTicket = values["ticket"]?.value.takeIf { eventKind == Mt5EventKind.ORDER },
            dealTicket = values["ticket"]?.value.takeIf { eventKind == Mt5EventKind.DEAL },
            relatedOrderTicket = relatedOrderMatches.singleOrNull()?.groupValues?.get(1),
        )
    }

    private data class PositionLevels(
        val stopLoss: Mt5LevelChange,
        val takeProfit: Mt5LevelChange,
    )

    private fun parsePositionModified(
        normalized: String,
        postedAtEpochMillis: Long,
    ): Mt5NotificationEvent? {
        val match = positionModifiedHeader.matchEntire(normalized) ?: return null
        val groups = match.groups
        val previous = parsePositionLevels(groups["before"]?.value.orEmpty()) ?: return null
        val updated = parsePositionLevels(groups["after"]?.value.orEmpty()) ?: return null
        if (
            previous.stopLoss === Mt5LevelChange.Unspecified &&
            previous.takeProfit === Mt5LevelChange.Unspecified &&
            updated.stopLoss === Mt5LevelChange.Unspecified &&
            updated.takeProfit === Mt5LevelChange.Unspecified
        ) return null

        val volume = groups["volume"]?.value?.toDoubleOrNull() ?: return null
        if (!volume.isFinite() || volume <= 0.0) return null
        val side = when (groups["side"]?.value?.uppercase(Locale.ROOT)) {
            "BUY" -> Mt5TradeSide.BUY
            "SELL" -> Mt5TradeSide.SELL
            else -> return null
        }
        val ticket = groups["ticket"]?.value
        return Mt5NotificationEvent(
            accountTicket = groups["account"]?.value ?: return null,
            eventKind = Mt5EventKind.POSITION_MODIFIED,
            referenceTicket = ticket.orEmpty(),
            side = side,
            volume = volume,
            symbol = groups["symbol"]?.value?.uppercase(Locale.ROOT) ?: return null,
            price = null,
            stopLoss = null,
            takeProfit = null,
            profit = null,
            profitCurrency = null,
            postedAtEpochMillis = postedAtEpochMillis,
            positionTicket = ticket,
            previousStopLoss = previous.stopLoss,
            updatedStopLoss = updated.stopLoss,
            previousTakeProfit = previous.takeProfit,
            updatedTakeProfit = updated.takeProfit,
        )
    }

    private fun parsePositionLevels(segment: String): PositionLevels? {
        var cursor = 0
        var stopLoss: Mt5LevelChange = Mt5LevelChange.Unspecified
        var takeProfit: Mt5LevelChange = Mt5LevelChange.Unspecified
        for (match in positionLevelField.findAll(segment)) {
            val separator = segment.substring(cursor, match.range.first)
            if (separator.any { !it.isWhitespace() && it != ',' }) return null
            val name = match.groupValues[1].uppercase(Locale.ROOT)
            val value = match.groupValues[2].toDoubleOrNull() ?: return null
            if (!value.isFinite() || value < 0.0) return null
            val change = if (value == 0.0) Mt5LevelChange.Removed else Mt5LevelChange.Set(value)
            when (name) {
                "SL" -> {
                    if (stopLoss !== Mt5LevelChange.Unspecified) return null
                    stopLoss = change
                }
                "TP" -> {
                    if (takeProfit !== Mt5LevelChange.Unspecified) return null
                    takeProfit = change
                }
                else -> return null
            }
            cursor = match.range.last + 1
        }
        val trailing = segment.substring(cursor)
        if (trailing.any { !it.isWhitespace() && it != ',' }) return null
        return PositionLevels(stopLoss, takeProfit)
    }

    private data class PositionLevels(val stopLoss: Mt5LevelChange, val takeProfit: Mt5LevelChange)

    private fun parsePositionModified(normalized: String, postedAtEpochMillis: Long): Mt5NotificationEvent? {
        val match = positionModifiedHeader.matchEntire(normalized) ?: return null
        val groups = match.groups
        val previous = parsePositionLevels(groups["before"]?.value.orEmpty()) ?: return null
        val updated = parsePositionLevels(groups["after"]?.value.orEmpty()) ?: return null
        if (listOf(previous.stopLoss, previous.takeProfit, updated.stopLoss, updated.takeProfit)
                .all { it === Mt5LevelChange.Unspecified }) return null
        val volume = groups["volume"]?.value?.toDoubleOrNull() ?: return null
        if (!volume.isFinite() || volume <= 0.0) return null
        val side = when (groups["side"]?.value?.uppercase(Locale.ROOT)) {
            "BUY" -> Mt5TradeSide.BUY
            "SELL" -> Mt5TradeSide.SELL
            else -> return null
        }
        val ticket = groups["ticket"]?.value
        return Mt5NotificationEvent(
            accountTicket = groups["account"]?.value ?: return null,
            eventKind = Mt5EventKind.POSITION_MODIFIED,
            referenceTicket = ticket.orEmpty(),
            side = side,
            volume = volume,
            symbol = groups["symbol"]?.value?.uppercase(Locale.ROOT) ?: return null,
            price = null,
            stopLoss = null,
            takeProfit = null,
            profit = null,
            profitCurrency = null,
            postedAtEpochMillis = postedAtEpochMillis,
            positionTicket = ticket,
            previousStopLoss = previous.stopLoss,
            updatedStopLoss = updated.stopLoss,
            previousTakeProfit = previous.takeProfit,
            updatedTakeProfit = updated.takeProfit,
        )
    }

    private fun parsePositionLevels(segment: String): PositionLevels? {
        var cursor = 0
        var sl: Mt5LevelChange = Mt5LevelChange.Unspecified
        var tp: Mt5LevelChange = Mt5LevelChange.Unspecified
        for (match in positionLevelField.findAll(segment)) {
            if (segment.substring(cursor, match.range.first).any { !it.isWhitespace() && it != ',' }) return null
            val value = match.groupValues[2].toDoubleOrNull() ?: return null
            if (!value.isFinite() || value < 0.0) return null
            val change = if (value == 0.0) Mt5LevelChange.Removed else Mt5LevelChange.Set(value)
            when (match.groupValues[1].uppercase(Locale.ROOT)) {
                "SL" -> { if (sl !== Mt5LevelChange.Unspecified) return null; sl = change }
                "TP" -> { if (tp !== Mt5LevelChange.Unspecified) return null; tp = change }
            }
            cursor = match.range.last + 1
        }
        if (segment.substring(cursor).any { !it.isWhitespace() && it != ',' }) return null
        return PositionLevels(sl, tp)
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
        val rawValue = matches.single().groupValues[1]
        // Legacy MT5 grammar permits grouped profit values; strip separators only after
        // the strict grouped-number regex has validated their placement.
        val normalizedValue = if (name == "profit") rawValue.replace(" ", "").replace(",", "") else rawValue
        val value = normalizedValue.toDoubleOrNull()
            ?: return OptionalField(valid = false, value = null)
        if (!value.isFinite() || (name != "profit" && value <= 0.0)) {
            return OptionalField(valid = false, value = null)
        }
        return OptionalField(valid = true, value = value)
    }
}
