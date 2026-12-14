package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradingProfileValidationIssue
import ir.trader.journal.domain.model.TradingProfileValidator
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

enum class PositionSizingUnavailableReason {
    ACCOUNT_PROFILE_INVALID,
    INSTRUMENT_PROFILE_INVALID,
    CURRENCY_MISMATCH,
    ENTRY_PRICE_INVALID,
    STOP_LOSS_MISSING,
    STOP_LOSS_INVALID,
    STOP_LOSS_DIRECTION_INVALID,
    PRICE_NOT_ALIGNED_TO_TICK_SIZE,
    RISK_AMOUNT_INVALID,
    RISK_PER_LOT_INVALID,
    BELOW_MINIMUM_VOLUME,
    ABOVE_MAXIMUM_VOLUME,
}

sealed interface OfflinePositionSizingResult {
    data class Unavailable(
        val reason: PositionSizingUnavailableReason,
        val accountIssue: TradingProfileValidationIssue? = null,
        val instrumentIssue: TradingProfileValidationIssue? = null,
    ) : OfflinePositionSizingResult

    data class Available(
        val volume: Double,
        val unroundedVolume: Double,
        val riskAmount: Double,
        val riskPerLot: Double,
        val riskAtStop: Double,
        val stopDistance: Double,
        val ticksToStop: Double,
        val currencyCode: String,
        val riskBasis: AccountRiskBasis,
        val riskPercent: Double,
    ) : OfflinePositionSizingResult
}

/**
 * Advisory-only calculation over user-entered prices and confirmed metadata.
 *
 * risk per lot = (absolute entry-to-stop distance / tick size) * tick value per lot.
 * Volume is floored from the confirmed minimum volume in confirmed step increments.
 * Exact currency equality is required; the app never performs FX conversion.
 * Contract size is stored and validated as profile metadata; the explicit tick value per lot
 * is already denominated per lot and is not multiplied by contract size a second time.
 */
object OfflinePositionSizer {
    private val HUNDRED = BigDecimal("100")
    private val MATH_CONTEXT = MathContext.DECIMAL128
    private val ZERO = BigDecimal.ZERO

    fun calculate(
        account: TradingAccountProfile,
        instrument: TradingInstrumentProfile,
        direction: TradeDirection,
        entryPrice: Double,
        stopLoss: Double?,
    ): OfflinePositionSizingResult {
        val accountIssue = TradingProfileValidator.account(account)
        if (accountIssue != null) {
            return OfflinePositionSizingResult.Unavailable(
                PositionSizingUnavailableReason.ACCOUNT_PROFILE_INVALID,
                accountIssue = accountIssue,
            )
        }
        val instrumentIssue = TradingProfileValidator.instrument(instrument)
        if (instrumentIssue != null) {
            return OfflinePositionSizingResult.Unavailable(
                PositionSizingUnavailableReason.INSTRUMENT_PROFILE_INVALID,
                instrumentIssue = instrumentIssue,
            )
        }

        val tickCurrency = requireNotNull(instrument.tickValueCurrencyCode)
        if (account.currencyCode != tickCurrency) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.CURRENCY_MISMATCH)
        }
        if (!entryPrice.isFinite() || entryPrice <= 0.0) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.ENTRY_PRICE_INVALID)
        }
        val stop = stopLoss
            ?: return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.STOP_LOSS_MISSING)
        if (!stop.isFinite() || stop <= 0.0) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.STOP_LOSS_INVALID)
        }

        val validDirection = when (direction) {
            TradeDirection.BUY -> stop < entryPrice
            TradeDirection.SELL -> stop > entryPrice
        }
        if (!validDirection) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.STOP_LOSS_DIRECTION_INVALID)
        }

        val entry = BigDecimal.valueOf(entryPrice)
        val stopPrice = BigDecimal.valueOf(stop)
        val tickSize = BigDecimal.valueOf(requireNotNull(instrument.tickSize))
        if (entry.remainder(tickSize).compareTo(ZERO) != 0 ||
            stopPrice.remainder(tickSize).compareTo(ZERO) != 0
        ) {
            return OfflinePositionSizingResult.Unavailable(
                PositionSizingUnavailableReason.PRICE_NOT_ALIGNED_TO_TICK_SIZE,
            )
        }

        val basis = requireNotNull(account.riskBasis)
        val capital = when (basis) {
            AccountRiskBasis.BALANCE -> BigDecimal.valueOf(requireNotNull(account.balance))
            AccountRiskBasis.EQUITY -> BigDecimal.valueOf(requireNotNull(account.equity))
        }
        val riskPercent = BigDecimal.valueOf(requireNotNull(account.riskPercent))
        val riskAmount = capital.multiply(riskPercent, MATH_CONTEXT).divide(HUNDRED, MATH_CONTEXT)
        if (!riskAmount.isPositiveFiniteDouble()) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.RISK_AMOUNT_INVALID)
        }

        val stopDistance = entry.subtract(stopPrice).abs()
        val ticksToStop = stopDistance.divide(tickSize, MATH_CONTEXT)
        val tickValuePerLot = BigDecimal.valueOf(requireNotNull(instrument.tickValuePerLot))
        val riskPerLot = ticksToStop.multiply(tickValuePerLot, MATH_CONTEXT)
        if (!stopDistance.isPositiveFiniteDouble() ||
            !ticksToStop.isPositiveFiniteDouble() ||
            !riskPerLot.isPositiveFiniteDouble()
        ) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.RISK_PER_LOT_INVALID)
        }

        val rawVolume = riskAmount.divide(riskPerLot, MATH_CONTEXT)
        if (!rawVolume.isPositiveFiniteDouble()) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.RISK_PER_LOT_INVALID)
        }

        val minimumVolume = BigDecimal.valueOf(requireNotNull(instrument.minimumVolume))
        val maximumVolume = BigDecimal.valueOf(requireNotNull(instrument.maximumVolume))
        val volumeStep = BigDecimal.valueOf(requireNotNull(instrument.volumeStep))
        if (rawVolume < minimumVolume) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.BELOW_MINIMUM_VOLUME)
        }

        val wholeSteps = rawVolume.subtract(minimumVolume)
            .divide(volumeStep, 0, RoundingMode.DOWN)
        val volume = minimumVolume.add(wholeSteps.multiply(volumeStep))
        if (volume > maximumVolume) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.ABOVE_MAXIMUM_VOLUME)
        }

        val riskAtStop = volume.multiply(riskPerLot, MATH_CONTEXT)
        if (riskAtStop > riskAmount || !riskAtStop.isPositiveFiniteDouble()) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.RISK_PER_LOT_INVALID)
        }

        val outputValues = listOf(
            volume,
            rawVolume,
            riskAmount,
            riskPerLot,
            riskAtStop,
            stopDistance,
            ticksToStop,
        ).map(BigDecimal::toDouble)
        if (outputValues.any { !it.isFinite() || it <= 0.0 }) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.RISK_PER_LOT_INVALID)
        }

        return OfflinePositionSizingResult.Available(
            volume = outputValues[0],
            unroundedVolume = outputValues[1],
            riskAmount = outputValues[2],
            riskPerLot = outputValues[3],
            riskAtStop = outputValues[4],
            stopDistance = outputValues[5],
            ticksToStop = outputValues[6],
            currencyCode = tickCurrency,
            riskBasis = basis,
            riskPercent = riskPercent.toDouble(),
        )
    }

    private fun BigDecimal.isPositiveFiniteDouble(): Boolean {
        val value = toDouble()
        return value.isFinite() && value > 0.0
    }
}
