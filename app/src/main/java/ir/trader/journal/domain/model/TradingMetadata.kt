package ir.trader.journal.domain.model

import java.util.Currency
import java.util.Locale
import java.util.UUID

enum class SizingCapitalBasis {
    BALANCE,
    EQUITY,
}

/**
 * User-entered local metadata for one journal account label.
 * No broker identity, credentials or account state is fetched or inferred.
 */
data class TradingAccountMetadata(
    val id: String = UUID.randomUUID().toString(),
    val accountAlias: String,
    val currencyCode: String? = null,
    val balance: Double? = null,
    val equity: Double? = null,
    val sizingCapitalBasis: SizingCapitalBasis? = null,
    val riskPercent: Double? = null,
    val sourceLabel: String,
    val confirmedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long = confirmedAtEpochMillis,
) {
    init {
        require(id.isNotBlank() && id.length <= 64)
        require(accountAlias == accountAlias.trim() && accountAlias.isNotBlank() && accountAlias.length <= 64)
        require(currencyCode == null || isSupportedCurrency(currencyCode))
        require(balance == null || (balance.isFinite() && balance > 0.0 && balance <= MAX_ACCOUNT_AMOUNT))
        require(equity == null || (equity.isFinite() && equity > 0.0 && equity <= MAX_ACCOUNT_AMOUNT))
        require((balance == null && equity == null) || currencyCode != null)
        require(riskPercent == null || (riskPercent.isFinite() && riskPercent > 0.0 && riskPercent <= 100.0))
        require((sizingCapitalBasis == null) == (riskPercent == null))
        when (sizingCapitalBasis) {
            SizingCapitalBasis.BALANCE -> require(balance != null)
            SizingCapitalBasis.EQUITY -> require(equity != null)
            null -> Unit
        }
        require(sourceLabel == sourceLabel.trim() && sourceLabel.isNotBlank() && sourceLabel.length <= 120)
        require(confirmedAtEpochMillis > 0L && updatedAtEpochMillis >= confirmedAtEpochMillis)
    }

    val normalizedAccountAlias: String
        get() = normalizeAccountAlias(accountAlias)

    companion object {
        const val MAX_ACCOUNT_AMOUNT = 1_000_000_000_000_000.0

        fun normalizeAccountAlias(value: String): String =
            value.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)

        fun normalizeCurrency(value: String?): String? {
            val normalized = value?.trim()?.uppercase(Locale.ROOT) ?: return null
            return normalized.takeIf(::isSupportedCurrency)
        }

        private fun isSupportedCurrency(value: String): Boolean {
            val code = value.trim().uppercase(Locale.ROOT)
            if (!code.matches(Regex("[A-Z]{3}")) || code == "XXX") return false
            return runCatching { Currency.getInstance(code) }.isSuccess
        }
    }
}

/**
 * User-confirmed specifications entered from a source the user identifies.
 * All fields remain nullable; an incomplete specification can be stored but cannot size a trade.
 */
data class InstrumentMetadata(
    val symbol: String,
    val contractSize: Double? = null,
    val tickSize: Double? = null,
    val tickValuePerLot: Double? = null,
    val tickValueCurrencyCode: String? = null,
    val lotStep: Double? = null,
    val minimumLot: Double? = null,
    val maximumLot: Double? = null,
    val sourceLabel: String,
    val confirmedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long = confirmedAtEpochMillis,
) {
    init {
        require(symbol == symbol.trim().uppercase(Locale.ROOT) && symbol.matches(Regex("[A-Z0-9._-]{1,16}")))
        require(contractSize == null || isPositiveFinite(contractSize))
        require(tickSize == null || isPositiveFinite(tickSize))
        require(tickValuePerLot == null || isPositiveFinite(tickValuePerLot))
        require(tickValueCurrencyCode == null || isSupportedCurrency(tickValueCurrencyCode))
        require(tickValuePerLot == null || tickValueCurrencyCode != null)
        require(lotStep == null || isPositiveFinite(lotStep))
        require(minimumLot == null || isPositiveFinite(minimumLot))
        require(maximumLot == null || isPositiveFinite(maximumLot))
        require(minimumLot == null || maximumLot == null || minimumLot <= maximumLot)
        if (lotStep != null && minimumLot != null) require(isMultiple(minimumLot, lotStep))
        if (lotStep != null && maximumLot != null) require(isMultiple(maximumLot, lotStep))
        require(sourceLabel == sourceLabel.trim() && sourceLabel.isNotBlank() && sourceLabel.length <= 120)
        require(confirmedAtEpochMillis > 0L && updatedAtEpochMillis >= confirmedAtEpochMillis)
    }

    companion object {
        const val MAX_SPECIFICATION_VALUE = 1_000_000_000_000.0

        private fun isPositiveFinite(value: Double): Boolean =
            value.isFinite() && value > 0.0 && value <= MAX_SPECIFICATION_VALUE

        private fun isSupportedCurrency(value: String): Boolean {
            val code = value.trim().uppercase(Locale.ROOT)
            if (!code.matches(Regex("[A-Z]{3}")) || code == "XXX") return false
            return runCatching { Currency.getInstance(code) }.isSuccess
        }

        private fun isMultiple(value: Double, step: Double): Boolean {
            val amount = java.math.BigDecimal.valueOf(value)
            val increment = java.math.BigDecimal.valueOf(step)
            return runCatching { amount.remainder(increment).compareTo(java.math.BigDecimal.ZERO) == 0 }.getOrDefault(false)
        }
    }
}
