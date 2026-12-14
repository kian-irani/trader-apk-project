package ir.trader.journal.domain.model

import java.util.Currency
import java.util.UUID

enum class AccountRiskBasis { BALANCE, EQUITY }

/**
 * Provenance is deliberately restricted to manual entry. No broker or market data source exists.
 */
enum class TradingProfileProvenance { USER_ENTERED }

/**
 * User-entered account metadata. Null fields mean unknown, never zero or an inferred value.
 * A profile is usable for sizing only after the user explicitly confirms it.
 */
data class TradingAccountProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val currencyCode: String,
    val balance: Double? = null,
    val equity: Double? = null,
    val riskBasis: AccountRiskBasis? = null,
    val riskPercent: Double? = null,
    val provenance: TradingProfileProvenance = TradingProfileProvenance.USER_ENTERED,
    val confirmedAtEpochMillis: Long? = null,
    val archivedAtEpochMillis: Long? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
) {
    val isConfirmed: Boolean get() = confirmedAtEpochMillis != null
    val isArchived: Boolean get() = archivedAtEpochMillis != null

    init {
        require(id.isNotBlank() && id.length <= 64)
        require(name == name.trim() && name.isNotBlank() && name.length <= 64)
        require(currencyCode == currencyCode.uppercase() &&
            runCatching { Currency.getInstance(currencyCode) }.isSuccess)
        require(balance == null || balance.isFinite() && balance > 0.0)
        require(equity == null || equity.isFinite() && equity > 0.0)
        require(riskPercent == null || riskPercent.isFinite() && riskPercent in 0.01..100.0)
        require(createdAtEpochMillis > 0L && updatedAtEpochMillis >= createdAtEpochMillis)
        require(confirmedAtEpochMillis == null ||
            confirmedAtEpochMillis >= createdAtEpochMillis && confirmedAtEpochMillis <= updatedAtEpochMillis)
        require(archivedAtEpochMillis == null ||
            archivedAtEpochMillis >= createdAtEpochMillis && archivedAtEpochMillis <= updatedAtEpochMillis)
    }
}

/**
 * User-entered contract metadata. Tick value is explicitly denominated in tickValueCurrencyCode.
 * It is not fetched from a broker and no currency conversion is performed by the app.
 */
data class TradingInstrumentProfile(
    val id: String = UUID.randomUUID().toString(),
    val symbol: String,
    val contractSize: Double? = null,
    val tickSize: Double? = null,
    val tickValuePerLot: Double? = null,
    val tickValueCurrencyCode: String? = null,
    val minimumVolume: Double? = null,
    val maximumVolume: Double? = null,
    val volumeStep: Double? = null,
    val provenance: TradingProfileProvenance = TradingProfileProvenance.USER_ENTERED,
    val confirmedAtEpochMillis: Long? = null,
    val archivedAtEpochMillis: Long? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
) {
    val isConfirmed: Boolean get() = confirmedAtEpochMillis != null
    val isArchived: Boolean get() = archivedAtEpochMillis != null

    init {
        require(id.isNotBlank() && id.length <= 64)
        require(symbol == symbol.trim() && symbol.matches(Regex("[A-Z0-9._-]{1,16}")))
        require(contractSize == null || contractSize.isFinite() && contractSize > 0.0)
        require(tickSize == null || tickSize.isFinite() && tickSize > 0.0)
        require(tickValuePerLot == null || tickValuePerLot.isFinite() && tickValuePerLot > 0.0)
        require(tickValueCurrencyCode == null || (
            tickValueCurrencyCode == tickValueCurrencyCode.uppercase() &&
                runCatching { Currency.getInstance(tickValueCurrencyCode) }.isSuccess
            ))
        require(minimumVolume == null || minimumVolume.isFinite() && minimumVolume > 0.0)
        require(maximumVolume == null || maximumVolume.isFinite() && maximumVolume > 0.0)
        require(volumeStep == null || volumeStep.isFinite() && volumeStep > 0.0)
        require(minimumVolume == null || maximumVolume == null || minimumVolume <= maximumVolume)
        require(createdAtEpochMillis > 0L && updatedAtEpochMillis >= createdAtEpochMillis)
        require(confirmedAtEpochMillis == null ||
            confirmedAtEpochMillis >= createdAtEpochMillis && confirmedAtEpochMillis <= updatedAtEpochMillis)
        require(archivedAtEpochMillis == null ||
            archivedAtEpochMillis >= createdAtEpochMillis && archivedAtEpochMillis <= updatedAtEpochMillis)
    }
}

enum class TradingProfileValidationIssue {
    ACCOUNT_ARCHIVED,
    ACCOUNT_NOT_CONFIRMED,
    ACCOUNT_RISK_BASIS_MISSING,
    ACCOUNT_RISK_AMOUNT_MISSING,
    ACCOUNT_RISK_PERCENT_MISSING,
    INSTRUMENT_ARCHIVED,
    INSTRUMENT_NOT_CONFIRMED,
    INSTRUMENT_CONTRACT_SIZE_MISSING,
    INSTRUMENT_TICK_SIZE_MISSING,
    INSTRUMENT_TICK_VALUE_MISSING,
    INSTRUMENT_TICK_VALUE_CURRENCY_MISSING,
    INSTRUMENT_MINIMUM_VOLUME_MISSING,
    INSTRUMENT_MAXIMUM_VOLUME_MISSING,
    INSTRUMENT_VOLUME_STEP_MISSING,
}

object TradingProfileValidator {
    fun account(profile: TradingAccountProfile): TradingProfileValidationIssue? {
        if (profile.isArchived) return TradingProfileValidationIssue.ACCOUNT_ARCHIVED
        if (!profile.isConfirmed) return TradingProfileValidationIssue.ACCOUNT_NOT_CONFIRMED
        val basis = profile.riskBasis ?: return TradingProfileValidationIssue.ACCOUNT_RISK_BASIS_MISSING
        val riskAmount = when (basis) {
            AccountRiskBasis.BALANCE -> profile.balance
            AccountRiskBasis.EQUITY -> profile.equity
        }
        if (riskAmount == null) return TradingProfileValidationIssue.ACCOUNT_RISK_AMOUNT_MISSING
        if (profile.riskPercent == null) return TradingProfileValidationIssue.ACCOUNT_RISK_PERCENT_MISSING
        return null
    }

    fun instrument(profile: TradingInstrumentProfile): TradingProfileValidationIssue? {
        if (profile.isArchived) return TradingProfileValidationIssue.INSTRUMENT_ARCHIVED
        if (!profile.isConfirmed) return TradingProfileValidationIssue.INSTRUMENT_NOT_CONFIRMED
        if (profile.contractSize == null) return TradingProfileValidationIssue.INSTRUMENT_CONTRACT_SIZE_MISSING
        if (profile.tickSize == null) return TradingProfileValidationIssue.INSTRUMENT_TICK_SIZE_MISSING
        if (profile.tickValuePerLot == null) return TradingProfileValidationIssue.INSTRUMENT_TICK_VALUE_MISSING
        if (profile.tickValueCurrencyCode == null) {
            return TradingProfileValidationIssue.INSTRUMENT_TICK_VALUE_CURRENCY_MISSING
        }
        if (profile.minimumVolume == null) return TradingProfileValidationIssue.INSTRUMENT_MINIMUM_VOLUME_MISSING
        if (profile.maximumVolume == null) return TradingProfileValidationIssue.INSTRUMENT_MAXIMUM_VOLUME_MISSING
        if (profile.volumeStep == null) return TradingProfileValidationIssue.INSTRUMENT_VOLUME_STEP_MISSING
        return null
    }
}
