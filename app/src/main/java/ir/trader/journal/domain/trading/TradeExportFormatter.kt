package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradeSetup
import java.math.BigDecimal
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

enum class TradeExportFormat(val mimeType: String, val extension: String) {
    CSV("text/csv", "csv"),
    MARKDOWN("text/markdown", "md"),
}

/**
 * Exports only reviewable journal fields. IDs, account aliases, broker tickets, free-text notes,
 * psychology metadata and notification content are intentionally excluded by default.
 */
object TradeExportFormatter {
    fun format(
        trades: List<TradeRecord>,
        setups: List<TradeSetup>,
        timezoneId: String,
        localeTag: String,
        format: TradeExportFormat,
    ): String {
        val zone = ZoneId.of(timezoneId)
        val setupNames = setups.associate { it.id to it.name }
        val persian = localeTag.startsWith("fa", ignoreCase = true)
        val headers = if (persian) {
            listOf("نماد", "جهت", "زمان ورود", "زمان خروج", "قیمت ورود", "حد ضرر", "حد سود",
                "قیمت خروج", "حجم ثبت‌شده", "سود/زیان ثبت‌شده", "ارز", "ستاپ")
        } else {
            listOf("Symbol", "Direction", "Opened at", "Closed at", "Entry price", "Stop loss",
                "Take profit", "Exit price", "Recorded volume", "Recorded P/L", "Currency", "Setup")
        }
        val rows = trades.map { trade ->
            listOf(
                trade.symbol,
                direction(trade.direction, persian),
                dateTime(trade.openedAtEpochMillis, zone),
                trade.closedAtEpochMillis?.let { dateTime(it, zone) }.orEmpty(),
                decimal(trade.entryPrice),
                decimal(trade.stopLoss),
                decimal(trade.takeProfit),
                decimal(trade.exitPrice),
                decimal(trade.volume),
                decimal(trade.profitLoss),
                trade.profitCurrencyCode.orEmpty(),
                trade.setupId?.let(setupNames::get).orEmpty(),
            )
        }
        return when (format) {
            TradeExportFormat.CSV -> (listOf(headers) + rows)
                .joinToString("\r\n") { row -> row.joinToString(",") { csvCell(it) } } + "\r\n"
            TradeExportFormat.MARKDOWN -> buildString {
                append("| ")
                append(headers.joinToString(" | ") { markdownCell(it) })
                append(" |\n| ")
                append(headers.joinToString(" | ") { "---" })
                append(" |\n")
                rows.forEach { row ->
                    append("| ")
                    append(row.joinToString(" | ") { markdownCell(it) })
                    append(" |\n")
                }
            }
        }
    }

    private fun direction(direction: TradeDirection, persian: Boolean): String = when (direction) {
        TradeDirection.BUY -> if (persian) "خرید" else "Buy"
        TradeDirection.SELL -> if (persian) "فروش" else "Sell"
    }

    private fun dateTime(epochMillis: Long, zone: ZoneId): String =
        DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(Instant.ofEpochMilli(epochMillis).atZone(zone))

    private fun decimal(value: Double?): String =
        value?.let { BigDecimal.valueOf(it).stripTrailingZeros().toPlainString() }.orEmpty()

    private fun csvCell(value: String): String = "\"" + value.replace("\"", "\"\"") + "\""

    private fun markdownCell(value: String): String =
        value.replace("|", "\\|").replace("\r", " ").replace("\n", " ")
}
