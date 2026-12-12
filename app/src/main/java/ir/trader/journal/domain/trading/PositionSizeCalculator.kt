package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.InstrumentMetadata
import ir.trader.journal.domain.model.SizingCapitalBasis
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountMetadata
import java.math.BigDecimal
import java.math.RoundingMode

enum class PositionSizeUnavailableReason {
    ACCOUNT_LABEL_MISSING,
    ACCOUNT_METADATA_MISSING,
    ACCOUNT_METADATA_UNCONFIRMED,
    ACCOUNT_CURRENCY_MISSING,
    CAPITAL_BASIS_NOT_SELECTED,
    CAPITAL_AMOUNT_MISSING,
    RISK_PERCENT_MISSING,
    INSTRUMENT_METADATA_MISSING,
    INSTRUMENT_METADATA_UNCONFIRMED,
    INSTRUMENT_SPECIFICATION_INCOMPLETE,
    CURRENCY_MISMATCH,
    STOP_LOSS_MISSING,
    INVALID_STOP_DISTANCE,
    STOP_DISTANCE_NOT_TICK_MULTIPLE,
    INVALID_MONETARY_RESULT,
    BELOW_MINIMUM_LOT,
}

sealed interface PositionSizeEstimate {
    data class Unavailable(val reason: PositionSizeUnavailableReason) : PositionSizeEstimate

    data class Available(
        val lots: Double,
        val rawLots: Double,
        val capitalAmount: Double,
        val riskAmount: Double,
        val estimatedStopLossAmount: Double,
        val stopTicks: Double,
        val currencyCode: String,
        val capitalBasis: SizingCapitalBasis,
        val wasCappedAtMaximum: Boolean,
    ) : PositionSizeEstimate
}

/**
 * A journal-only estimate. Every capital/specification/risk input must be explicitly entered,
 * sourced and confirmed by the user. There is no FX conversion, balance inference or order action.
 */
object PositionSizeCalculator {
    private val ZERO = BigDecimal.ZERO
    private val ONE_HUNDRED = BigDecimal("100")
    private const val CALCULATION_SCALE = 12

    fun calculate(
        trade: TradeRecord,
        account: TradingAccountMetadata?,
        instrument: InstrumentMetadata?,
        nowEpochMillis: Long,
    ): PositionSizeEstimate {
        val alias = trade.accountAlias?.takeIf(String::isNotBlank)
            ?: return unavailable(PositionSizeUnavailableReason.ACCOUNT_LABEL_MISSING)
        val accountMetadata = account
            ?: return unavailable(PositionSizeUnavailableReason.ACCOUNT_METADATA_MISSING)
        if (TradingAccountMetadata.normalizeAccountAlias(alias) != accountMetadata.normalizedAccountAlias) {
            return unavailable(PositionSizeUnavailableReason.ACCOUNT_METADATA_MISSING)
        }
        if (accountMetadata.confirmedAtEpochMillis <= 0L || accountMetadata.confirmedAtEpochMillis > nowEpochMillis) {
            return unavailable(PositionSizeUnavailableReason.ACCOUNT_METADATA_UNCONFIRMED)
        }
        val accountCurrency = TradingAccountMetadata.normalizeCurrency(accountMetadata.currencyCode)
            ?: return unavailable(PositionSizeUnavailableReason.ACCOUNT_CURRENCY_MISSING)
        val capitalBasis = accountMetadata.sizingCapitalBasis
            ?: return unavailable(PositionSizeUnavailableReason.CAPITAL_BASIS_NOT_SELECTED)
        val capital = when (capitalBasis) {
            SizingCapitalBasis.BALANCE -> accountMetadata.balance
            SizingCapitalBasis.EQUITY -> accountMetadata.equity
        }?.takeIf { it.isFinite() && it > 0.0 }
            ?: return unavailable(PositionSizeUnavailableReason.CAPITAL_AMOUNT_MISSING)
        val riskPercent = accountMetadata.riskPercent?.takeIf { it.isFinite() && it > 0.0 && it <= 100.0 }
            ?: return unavailable(PositionSizeUnavailableReason.RISK_PERCENT_MISSING)

        val specifications = instrument
            ?: return unavailable(PositionSizeUnavailableReason.INSTRUMENT_METADATA_MISSING)
        if (!specifications.symbol.equals(trade.symbol, ignoreCase = true)) {
            return unavailable(PositionSizeUnavailableReason.INSTRUMENT_METADATA_MISSING)
        }
        if (specifications.confirmedAtEpochMillis <= 0L || specifications.confirmedAtEpochMillis > nowEpochMillis) {
            return unavailable(PositionSizeUnavailableReason.INSTRUMENT_METADATA_UNCONFIRMED)
        }

        val contractSize = specifications.contractSize
        val tickSize = specifications.tickSize
        val tickValue = specifications.tickValuePerLot
        val tickCurrency = TradingAccountMetadata.normalizeCurrency(specifications.tickValueCurrencyCode)
        val lotStep = specifications.lotStep
        val minimumLot = specifications.minimumLot
        val maximumLot = specifications.maximumLot
        if (
            contractSize == null || tickSize == null || tickValue == null || tickCurrency == null ||
            lotStep == null || minimumLot == null || maximumLot == null
        ) {
            return unavailable(PositionSizeUnavailableReason.INSTRUMENT_SPECIFICATION_INCOMPLETE)
        }
        if (accountCurrency != tickCurrency) {
            return unavailable(PositionSizeUnavailableReason.CURRENCY_MISMATCH)
        }

        val stop = trade.stopLoss?.takeIf { it.isFinite() && it > 0.0 }
            ?: return unavailable(PositionSizeUnavailableReason.STOP_LOSS_MISSING)
        val entry = trade.entryPrice.takeIf { it.isFinite() && it > 0.0 }
            ?: return unavailable(PositionSizeUnavailableReason.INVALID_STOP_DISTANCE)
        val stopDistance = when (trade.direction) {
            TradeDirection.BUY -> entry - stop
            TradeDirection.SELL -> stop - entry
        }.takeIf { it.isFinite() && it > 0.0 }
            ?: return unavailable(PositionSizeUnavailableReason.INVALID_STOP_DISTANCE)

        return runCatching {
            val distance = BigDecimal.valueOf(stopDistance)
            val tick = BigDecimal.valueOf(tickSize)
            val tickDivision = distance.divideAndRemainder(tick)
            if (tickDivision[1].compareTo(ZERO) != 0) {
                return unavailable(PositionSizeUnavailableReason.STOP_DISTANCE_NOT_TICK_MULTIPLE)
            }
            val stopTicks = tickDivision[0]
            val capitalAmount = BigDecimal.valueOf(capital)
            val riskAmount = capitalAmount.multiply(BigDecimal.valueOf(riskPercent))
                .divide(ONE_HUNDRED, CALCULATION_SCALE, RoundingMode.DOWN)
            val lossPerLot = stopTicks.multiply(BigDecimal.valueOf(tickValue))
            if (stopTicks <= ZERO || lossPerLot <= ZERO || riskAmount <= ZERO) {
                return unavailable(PositionSizeUnavailableReason.INVALID_MONETARY_RESULT)
            }
            val rawLots = riskAmount.divide(lossPerLot, CALCULATION_SCALE, RoundingMode.DOWN)
            val step = BigDecimal.valueOf(lotStep)
            val minimum = BigDecimal.valueOf(minimumLot)
            val maximum = BigDecimal.valueOf(maximumLot)
            val stepUnits = rawLots.divide(step, 0, RoundingMode.DOWN)
            val steppedLots = stepUnits.multiply(step)
            if (steppedLots < minimum) {
                return unavailable(PositionSizeUnavailableReason.BELOW_MINIMUM_LOT)
            }
            val capped = steppedLots > maximum
            val finalLots = if (capped) maximum else steppedLots
            val estimatedLoss = finalLots.multiply(lossPerLot)
            if (estimatedLoss > riskAmount || finalLots <= ZERO) {
                return unavailable(PositionSizeUnavailableReason.INVALID_MONETARY_RESULT)
            }
            PositionSizeEstimate.Available(
                lots = finalLots.toDouble(),
                rawLots = rawLots.toDouble(),
                capitalAmount = capitalAmount.toDouble(),
                riskAmount = riskAmount.toDouble(),
                estimatedStopLossAmount = estimatedLoss.toDouble(),
                stopTicks = stopTicks.toDouble(),
                currencyCode = accountCurrency,
                capitalBasis = capitalBasis,
                wasCappedAtMaximum = capped,
            )
        }.getOrElse { unavailable(PositionSizeUnavailableReason.INVALID_MONETARY_RESULT) }
    }

    private fun unavailable(reason: PositionSizeUnavailableReason) =
        PositionSizeEstimate.Unavailable(reason)
}
