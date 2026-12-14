package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradingProfileValidationIssue
import ir.trader.journal.domain.model.TradingProfileValidator
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.abs

enum class PositionSizingUnavailableReason {
    ACCOUNT_PROFILE_INVALID,
    INSTRUMENT_PROFILE_INVALID,
    CURRENCY_MISMATCH,
    ENTRY_PRICE_INVALID,
    STOP_LOSS_MISSING,
    STOP_LOSS_DIRECTION_INVALID,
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
 * Advisory-only calculation. Uses only confirmed user-entered metadata and never fetches prices,
 * balances, contract values, FX rates or broker data.
 *
 * risk per lot = (absolute entry-to-stop distance / tick size) * tick value per lot.
 * Volume is rounded DOWN to the user-confirmed volume step so the target risk is never exceeded.
 * Cross-currency conversion is intentionally unsupported.
 */
object OfflinePositionSizer {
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
        val tickCurrency = instrument.tickValueCurrencyCode!!
        if (account.currencyCode != tickCurrency) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.CURRENCY_MISMATCH)
        }
        if (!entryPrice.isFinite() || entryPrice <= 0.0) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.ENTRY_PRICE_INVALID)
        }
        val stop = stopLoss?.takeIf { it.isFinite() && it > 0.0 }
            ?: return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.STOP_LOSS_MISSING)
        val validDirection = when (direction) {
            TradeDirection.BUY -> stop < entryPrice
            TradeDirection.SELL -> stop > entryPrice
        }
        if (!validDirection) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.STOP_LOSS_DIRECTION_INVALID)
        }

        val basis = account.riskBasis!!
        val capital = when (basis) {
            AccountRiskBasis.BALANCE -> account.balance!!
            AccountRiskBasis.EQUITY -> account.equity!!
        }
        val riskPercent = account.riskPercent!!
        val riskAmount = capital * (riskPercent / 100.0)
        if (!riskAmount.isFinite() || riskAmount <= 0.0) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.RISK_AMOUNT_INVALID)
        }

        val stopDistance = abs(entryPrice - stop)
        val ticksToStop = stopDistance / instrument.tickSize!!
        val riskPerLot = ticksToStop * instrument.tickValuePerLot!!
        if (!stopDistance.isFinite() || stopDistance <= 0.0 ||
            !ticksToStop.isFinite() || ticksToStop <= 0.0 ||
            !riskPerLot.isFinite() || riskPerLot <= 0.0
        ) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.RISK_PER_LOT_INVALID)
        }

        val rawVolume = riskAmount / riskPerLot
        if (!rawVolume.isFinite() || rawVolume <= 0.0) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.RISK_PER_LOT_INVALID)
        }
        val step = BigDecimal.valueOf(instrument.volumeStep!!)
        val roundedVolume = BigDecimal.valueOf(rawVolume)
            .divide(step, 0, RoundingMode.DOWN)
            .multiply(step)
            .stripTrailingZeros()
            .toDouble()
        if (!roundedVolume.isFinite() || roundedVolume < instrument.minimumVolume!!) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.BELOW_MINIMUM_VOLUME)
        }
        if (roundedVolume > instrument.maximumVolume!!) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.ABOVE_MAXIMUM_VOLUME)
        }
        val riskAtStop = roundedVolume * riskPerLot
        if (!riskAtStop.isFinite() || riskAtStop <= 0.0 || riskAtStop > riskAmount + (riskAmount * 1e-12)) {
            return OfflinePositionSizingResult.Unavailable(PositionSizingUnavailableReason.RISK_PER_LOT_INVALID)
        }

        return OfflinePositionSizingResult.Available(
            volume = roundedVolume,
            unroundedVolume = rawVolume,
            riskAmount = riskAmount,
            riskPerLot = riskPerLot,
            riskAtStop = riskAtStop,
            stopDistance = stopDistance,
            ticksToStop = ticksToStop,
            currencyCode = tickCurrency,
            riskBasis = basis,
            riskPercent = riskPercent,
        )
    }
}
