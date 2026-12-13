package ir.trader.journal.domain.model

import ir.trader.journal.domain.model.TradeDirection
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Currency
import java.util.Locale
import java.util.UUID

data class TradingAccountProfile(
    val id: String = UUID.randomUUID().toString(),
    val alias: String,
    val currencyCode: String? = null,
    val balance: Double? = null,
    val equity: Double? = null,
    val source: String = USER_ENTERED_SOURCE,
    val confirmedAtEpochMillis: Long? = null,
    val isArchived: Boolean = false,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
) {
    init {
        require(id.isNotBlank() && id.length <= 64)
        require(alias == alias.trim() && alias.isNotBlank() && alias.length <= 64)
        require(currencyCode == null || isCurrencyCode(currencyCode))
        require(balance == null || (balance.isFinite() && balance > 0.0))
        require(equity == null || (equity.isFinite() && equity > 0.0))
        require(source == USER_ENTERED_SOURCE)
        require(confirmedAtEpochMillis == null || confirmedAtEpochMillis in createdAtEpochMillis..updatedAtEpochMillis)
        require(createdAtEpochMillis > 0 && updatedAtEpochMillis >= createdAtEpochMillis)
    }

    /** Equity is preferred; balance is only a fallback when the user has not supplied equity. */
    val sizingCapital: Double? get() = equity ?: balance

    companion object {
        const val USER_ENTERED_SOURCE = "USER_ENTERED"
    }
}

data class TradingInstrumentProfile(
    val id: String = UUID.randomUUID().toString(),
    val accountId: String,
    val symbol: String,
    val contractSize: Double? = null,
    val tickSize: Double? = null,
    /** Monetary value of one tick for one standard lot, in tickValueCurrencyCode. */
    val tickValue: Double? = null,
    val tickValueCurrencyCode: String? = null,
    val lotStep: Double? = null,
    val minimumLot: Double? = null,
    val maximumLot: Double? = null,
    val source: String = TradingAccountProfile.USER_ENTERED_SOURCE,
    val confirmedAtEpochMillis: Long? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val updatedAtEpochMillis: Long = createdAtEpochMillis,
) {
    init {
        require(id.isNotBlank() && id.length <= 64)
        require(accountId.isNotBlank() && accountId.length <= 64)
        require(symbol == symbol.uppercase(Locale.ROOT) && symbol.matches(Regex("[A-Z0-9._-]{1,16}")))
        require(contractSize == null || (contractSize.isFinite() && contractSize > 0.0))
        require(tickSize == null || (tickSize.isFinite() && tickSize > 0.0))
        require(tickValue == null || (tickValue.isFinite() && tickValue > 0.0))
        require(tickValueCurrencyCode == null || isCurrencyCode(tickValueCurrencyCode))
        require(lotStep == null || (lotStep.isFinite() && lotStep > 0.0))
        require(minimumLot == null || (minimumLot.isFinite() && minimumLot > 0.0))
        require(maximumLot == null || (maximumLot.isFinite() && maximumLot > 0.0))
        require(minimumLot == null || maximumLot == null || minimumLot <= maximumLot)
        require(source == TradingAccountProfile.USER_ENTERED_SOURCE)
        require(confirmedAtEpochMillis == null || confirmedAtEpochMillis in createdAtEpochMillis..updatedAtEpochMillis)
        require(createdAtEpochMillis > 0 && updatedAtEpochMillis >= createdAtEpochMillis)
    }
}

enum class PositionSizingUnavailableReason {
    ACCOUNT_NOT_SELECTED,
    INSTRUMENT_NOT_SELECTED,
    ACCOUNT_INSTRUMENT_MISMATCH,
    UNCONFIRMED_METADATA,
    MISSING_ACCOUNT_CAPITAL,
    MISSING_ACCOUNT_CURRENCY,
    MISSING_INSTRUMENT_METADATA,
    CURRENCY_MISMATCH,
    INVALID_RISK_PERCENT,
    INVALID_ENTRY_OR_STOP,
    BELOW_MINIMUM_LOT,
    ABOVE_MAXIMUM_LOT,
}

sealed interface PositionSizingOutcome {
    data class Available(
        val lots: Double,
        val riskAmount: Double,
        val estimatedRiskAmount: Double,
        val effectiveCapital: Double,
        val riskPercent: Double,
    ) : PositionSizingOutcome

    data class Unavailable(val reason: PositionSizingUnavailableReason) : PositionSizingOutcome
}

object PositionSizingCalculator {
    /**
     * Uses only user-confirmed metadata. No currency conversion, contract inference or market data
     * is performed. Tick value is interpreted as the value of one tick for one standard lot.
     */
    fun calculate(
        account: TradingAccountProfile?,
        instrument: TradingInstrumentProfile?,
        direction: TradeDirection,
        entryPrice: Double?,
        stopLoss: Double?,
        riskPercent: Double,
    ): PositionSizingOutcome {
        if (account == null) return unavailable(PositionSizingUnavailableReason.ACCOUNT_NOT_SELECTED)
        if (instrument == null) return unavailable(PositionSizingUnavailableReason.INSTRUMENT_NOT_SELECTED)
        if (instrument.accountId != account.id) return unavailable(PositionSizingUnavailableReason.ACCOUNT_INSTRUMENT_MISMATCH)
        if (account.confirmedAtEpochMillis == null || instrument.confirmedAtEpochMillis == null ||
            account.source != TradingAccountProfile.USER_ENTERED_SOURCE ||
            instrument.source != TradingAccountProfile.USER_ENTERED_SOURCE
        ) return unavailable(PositionSizingUnavailableReason.UNCONFIRMED_METADATA)

        val capital = account.sizingCapital
            ?: return unavailable(PositionSizingUnavailableReason.MISSING_ACCOUNT_CAPITAL)
        val accountCurrency = account.currencyCode
            ?: return unavailable(PositionSizingUnavailableReason.MISSING_ACCOUNT_CURRENCY)
        val contractSize = instrument.contractSize
        val tickSize = instrument.tickSize
        val tickValue = instrument.tickValue
        val lotStep = instrument.lotStep
        val minimumLot = instrument.minimumLot
        val maximumLot = instrument.maximumLot
        val tickCurrency = instrument.tickValueCurrencyCode
        if (contractSize == null || tickSize == null || tickValue == null ||
            lotStep == null || minimumLot == null || maximumLot == null || tickCurrency == null
        ) return unavailable(PositionSizingUnavailableReason.MISSING_INSTRUMENT_METADATA)
        if (accountCurrency != tickCurrency) return unavailable(PositionSizingUnavailableReason.CURRENCY_MISMATCH)
        if (!riskPercent.isFinite() || riskPercent <= 0.0 || riskPercent > 100.0) {
            return unavailable(PositionSizingUnavailableReason.INVALID_RISK_PERCENT)
        }

        val entry = entryPrice
        val stop = stopLoss
        if (entry == null || stop == null || !entry.isFinite() || !stop.isFinite() ||
            entry <= 0.0 || stop <= 0.0 ||
            (direction == TradeDirection.BUY && stop >= entry) ||
            (direction == TradeDirection.SELL && stop <= entry)
        ) return unavailable(PositionSizingUnavailableReason.INVALID_ENTRY_OR_STOP)

        val stopDistance = kotlin.math.abs(entry - stop)
        val perLotRisk = (stopDistance / tickSize) * tickValue
        if (!perLotRisk.isFinite() || perLotRisk <= 0.0) {
            return unavailable(PositionSizingUnavailableReason.MISSING_INSTRUMENT_METADATA)
        }

        val requestedRisk = capital * riskPercent / 100.0
        if (!requestedRisk.isFinite() || requestedRisk <= 0.0) {
            return unavailable(PositionSizingUnavailableReason.MISSING_ACCOUNT_CAPITAL)
        }

        // Floor to the broker's user-entered lot step so rounding never increases risk.
        val step = BigDecimal.valueOf(lotStep)
        val rawLots = BigDecimal.valueOf(requestedRisk)
            .divide(BigDecimal.valueOf(perLotRisk), 12, RoundingMode.DOWN)
        val lots = rawLots.divide(step, 0, RoundingMode.DOWN).multiply(step)
            .setScale(8, RoundingMode.DOWN).toDouble()
        if (!lots.isFinite() || lots < minimumLot) {
            return unavailable(PositionSizingUnavailableReason.BELOW_MINIMUM_LOT)
        }
        if (lots > maximumLot) {
            return unavailable(PositionSizingUnavailableReason.ABOVE_MAXIMUM_LOT)
        }

        val actualRisk = lots * perLotRisk
        if (!actualRisk.isFinite() || actualRisk > requestedRisk + maxOf(1e-8, requestedRisk * 1e-10)) {
            return unavailable(PositionSizingUnavailableReason.MISSING_INSTRUMENT_METADATA)
        }
        return PositionSizingOutcome.Available(
            lots = lots,
            riskAmount = requestedRisk,
            estimatedRiskAmount = actualRisk,
            effectiveCapital = capital,
            riskPercent = riskPercent,
        )
    }

    private fun unavailable(reason: PositionSizingUnavailableReason) =
        PositionSizingOutcome.Unavailable(reason)
}

private fun isCurrencyCode(code: String): Boolean =
    code == code.uppercase(Locale.ROOT) && runCatching { Currency.getInstance(code) }.isSuccess
