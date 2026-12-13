package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.PositionSizingOutcome
import ir.trader.journal.domain.model.PositionSizingUnavailableReason
import ir.trader.journal.domain.model.PositionSizingCalculator
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradeDirection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PositionSizingCalculatorTest {
    @Test
    fun calculatesOnlyFromConfirmedAccountAndInstrumentMetadata() {
        val result = PositionSizingCalculator.calculate(
            account = account(balance = 9_000.0, equity = 10_000.0),
            instrument = instrument(tickSize = 0.01, tickValue = 1.0, lotStep = 0.01),
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_995.0,
            riskPercent = 1.0,
        )

        assertTrue(result is PositionSizingOutcome.Available)
        result as PositionSizingOutcome.Available
        assertEquals(0.2, result.lots, 0.00000001)
        assertEquals(100.0, result.riskAmount, 0.000001)
        assertEquals(100.0, result.estimatedRiskAmount, 0.000001)
        assertEquals(10_000.0, result.effectiveCapital, 0.000001)
    }

    @Test
    fun fallsBackToBalanceOnlyWhenEquityIsMissing() {
        val result = PositionSizingCalculator.calculate(
            account = account(balance = 8_000.0, equity = null),
            instrument = instrument(),
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_995.0,
            riskPercent = 1.0,
        )
        assertTrue(result is PositionSizingOutcome.Available)
        result as PositionSizingOutcome.Available
        assertEquals(8_000.0, result.effectiveCapital, 0.000001)
    }

    @Test
    fun floorsLotSizeToTheConfiguredStepWithoutIncreasingRisk() {
        val result = PositionSizingCalculator.calculate(
            account = account(balance = 1_000.0, equity = null),
            instrument = instrument(tickSize = 1.0, tickValue = 1.0, lotStep = 0.1),
            direction = TradeDirection.BUY,
            entryPrice = 105.0,
            stopLoss = 100.0,
            riskPercent = 1.0,
        )
        assertTrue(result is PositionSizingOutcome.Available)
        result as PositionSizingOutcome.Available
        assertEquals(0.2, result.lots, 0.00000001)
        assertTrue(result.estimatedRiskAmount <= result.riskAmount)
    }

    @Test
    fun refusesWhenRequiredInstrumentContractDataIsIncomplete() {
        val result = calculate(instrument = instrument(contractSize = null))
        assertUnavailable(result, PositionSizingUnavailableReason.MISSING_INSTRUMENT_METADATA)
    }

    @Test
    fun refusesCurrencyConversionWhenTickValueCurrencyDiffersFromAccountCurrency() {
        val result = calculate(instrument = instrument(tickValueCurrencyCode = "EUR"))
        assertUnavailable(result, PositionSizingUnavailableReason.CURRENCY_MISMATCH)
    }

    @Test
    fun refusesUnconfirmedMetadata() {
        val result = calculate(account = account(confirmedAtEpochMillis = null))
        assertUnavailable(result, PositionSizingUnavailableReason.UNCONFIRMED_METADATA)
    }

    @Test
    fun refusesInstrumentThatBelongsToAnotherAccount() {
        val result = calculate(instrument = instrument(accountId = "other-account"))
        assertUnavailable(result, PositionSizingUnavailableReason.ACCOUNT_INSTRUMENT_MISMATCH)
    }

    @Test
    fun refusesMissingAccountCapitalOrCurrency() {
        assertUnavailable(
            calculate(account = account(balance = null, equity = null)),
            PositionSizingUnavailableReason.MISSING_ACCOUNT_CAPITAL,
        )
        assertUnavailable(
            calculate(account = account(currencyCode = null)),
            PositionSizingUnavailableReason.MISSING_ACCOUNT_CURRENCY,
        )
    }

    @Test
    fun refusesAResultBelowMinimumLotInsteadOfRaisingTheRisk() {
        val result = calculate(
            account = account(balance = 10.0, equity = null),
            instrument = instrument(minimumLot = 0.1),
        )
        assertUnavailable(result, PositionSizingUnavailableReason.BELOW_MINIMUM_LOT)
    }

    @Test
    fun refusesAResultAboveMaximumLotInsteadOfClampingIt() {
        val result = calculate(
            account = account(balance = 1_000_000.0, equity = null),
            instrument = instrument(maximumLot = 0.1),
        )
        assertUnavailable(result, PositionSizingUnavailableReason.ABOVE_MAXIMUM_LOT)
    }

    @Test
    fun refusesInvalidDirectionPricesAndRiskPercent() {
        assertUnavailable(
            calculate(entry = 2_000.0, stop = 2_001.0),
            PositionSizingUnavailableReason.INVALID_ENTRY_OR_STOP,
        )
        assertUnavailable(
            calculate(riskPercent = 0.0),
            PositionSizingUnavailableReason.INVALID_RISK_PERCENT,
        )
        assertUnavailable(
            calculate(riskPercent = 100.1),
            PositionSizingUnavailableReason.INVALID_RISK_PERCENT,
        )
    }

    @Test
    fun refusesMissingSelectionsWithoutGuessingMetadata() {
        assertUnavailable(
            PositionSizingCalculator.calculate(null, instrument(), TradeDirection.BUY, 2_000.0, 1_995.0, 1.0),
            PositionSizingUnavailableReason.ACCOUNT_NOT_SELECTED,
        )
        assertUnavailable(
            PositionSizingCalculator.calculate(account(), null, TradeDirection.BUY, 2_000.0, 1_995.0, 1.0),
            PositionSizingUnavailableReason.INSTRUMENT_NOT_SELECTED,
        )
    }

    private fun calculate(
        account: TradingAccountProfile = account(),
        instrument: TradingInstrumentProfile = instrument(),
        entry: Double? = 2_000.0,
        stop: Double? = 1_995.0,
        riskPercent: Double = 1.0,
    ) = PositionSizingCalculator.calculate(
        account, instrument, TradeDirection.BUY, entry, stop, riskPercent,
    )

    private fun assertUnavailable(
        outcome: PositionSizingOutcome,
        reason: PositionSizingUnavailableReason,
    ) {
        assertEquals(PositionSizingOutcome.Unavailable(reason), outcome)
    }

    private fun account(
        balance: Double? = 9_000.0,
        equity: Double? = 10_000.0,
        currencyCode: String? = "USD",
        confirmedAtEpochMillis: Long? = 150L,
    ) = TradingAccountProfile(
        id = "account-1",
        alias = "Primary",
        currencyCode = currencyCode,
        balance = balance,
        equity = equity,
        confirmedAtEpochMillis = confirmedAtEpochMillis,
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = 200L,
    )

    private fun instrument(
        accountId: String = "account-1",
        contractSize: Double? = 100_000.0,
        tickSize: Double? = 0.01,
        tickValue: Double? = 1.0,
        tickValueCurrencyCode: String? = "USD",
        lotStep: Double? = 0.01,
        minimumLot: Double? = 0.01,
        maximumLot: Double? = 10.0,
    ) = TradingInstrumentProfile(
        id = "xauusd",
        accountId = accountId,
        symbol = "XAUUSD",
        contractSize = contractSize,
        tickSize = tickSize,
        tickValue = tickValue,
        tickValueCurrencyCode = tickValueCurrencyCode,
        lotStep = lotStep,
        minimumLot = minimumLot,
        maximumLot = maximumLot,
        confirmedAtEpochMillis = 150L,
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = 200L,
    )
}
