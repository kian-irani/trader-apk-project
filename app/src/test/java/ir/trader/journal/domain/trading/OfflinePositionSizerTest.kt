package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradingProfileValidationIssue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflinePositionSizerTest {
    @Test
    fun calculatesConfirmedBuySizingAndFloorsVolumeWithoutExceedingRisk() {
        val result = OfflinePositionSizer.calculate(
            account = confirmedAccount(),
            instrument = confirmedInstrument(tickSize = 0.1, tickValuePerLot = 1.0),
            direction = TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_994.9,
        )

        val available = result as OfflinePositionSizingResult.Available
        assertEquals(100.0, available.riskAmount, 1e-9)
        assertEquals(51.0, available.riskPerLot, 1e-9)
        assertEquals(1.96, available.volume, 1e-9)
        assertEquals(1.9607843137, available.unroundedVolume, 1e-8)
        assertTrue(available.riskAtStop <= available.riskAmount)
        assertEquals("USD", available.currencyCode)
        assertEquals(AccountRiskBasis.EQUITY, available.riskBasis)
        assertEquals(1.0, available.riskPercent, 0.0)
    }

    @Test
    fun usesOnlyTheExplicitlySelectedBalanceRiskBasis() {
        val account = confirmedAccount().copy(
            balance = 5_000.0,
            equity = 9_000.0,
            riskBasis = AccountRiskBasis.BALANCE,
        )
        val result = OfflinePositionSizer.calculate(
            account,
            confirmedInstrument(),
            TradeDirection.BUY,
            entryPrice = 100.0,
            stopLoss = 99.0,
        ) as OfflinePositionSizingResult.Available

        assertEquals(50.0, result.riskAmount, 1e-9)
    }

    @Test
    fun calculatesSellSizingFromStopAboveEntry() {
        val result = OfflinePositionSizer.calculate(
            confirmedAccount(),
            confirmedInstrument(),
            TradeDirection.SELL,
            entryPrice = 100.0,
            stopLoss = 101.0,
        ) as OfflinePositionSizingResult.Available

        assertEquals(1.0, result.stopDistance, 1e-9)
        assertTrue(result.volume > 0.0 && result.volume.isFinite())
        assertTrue(result.riskAtStop <= result.riskAmount)
    }

    @Test
    fun refusesUnconfirmedOrArchivedProfiles() {
        val unconfirmed = confirmedAccount().copy(confirmedAtEpochMillis = null)
        val accountResult = OfflinePositionSizer.calculate(
            unconfirmed, confirmedInstrument(), TradeDirection.BUY, 100.0, 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(TradingProfileValidationIssue.ACCOUNT_NOT_CONFIRMED, accountResult.accountIssue)

        val archived = confirmedInstrument().copy(
            archivedAtEpochMillis = 600L,
            updatedAtEpochMillis = 600L,
        )
        val instrumentResult = OfflinePositionSizer.calculate(
            confirmedAccount(), archived, TradeDirection.BUY, 100.0, 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(TradingProfileValidationIssue.INSTRUMENT_ARCHIVED, instrumentResult.instrumentIssue)
    }

    @Test
    fun refusesMissingAccountOrInstrumentMetadata() {
        val noBasis = confirmedAccount().copy(riskBasis = null)
        val accountResult = OfflinePositionSizer.calculate(
            noBasis, confirmedInstrument(), TradeDirection.BUY, 100.0, 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(TradingProfileValidationIssue.ACCOUNT_RISK_BASIS_MISSING, accountResult.accountIssue)

        val noSelectedCapital = confirmedAccount().copy(equity = null)
        val capitalResult = OfflinePositionSizer.calculate(
            noSelectedCapital, confirmedInstrument(), TradeDirection.BUY, 100.0, 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(TradingProfileValidationIssue.ACCOUNT_RISK_AMOUNT_MISSING, capitalResult.accountIssue)

        val incompleteInstrument = confirmedInstrument().copy(contractSize = null)
        val instrumentResult = OfflinePositionSizer.calculate(
            confirmedAccount(), incompleteInstrument, TradeDirection.BUY, 100.0, 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(
            TradingProfileValidationIssue.INSTRUMENT_CONTRACT_SIZE_MISSING,
            instrumentResult.instrumentIssue,
        )
    }

    @Test
    fun refusesCurrencyMismatchWithoutConverting() {
        val result = OfflinePositionSizer.calculate(
            confirmedAccount(currencyCode = "USD"),
            confirmedInstrument(tickCurrency = "EUR"),
            TradeDirection.BUY,
            entryPrice = 100.0,
            stopLoss = 99.0,
        ) as OfflinePositionSizingResult.Unavailable

        assertEquals(PositionSizingUnavailableReason.CURRENCY_MISMATCH, result.reason)
    }

    @Test
    fun refusesInvalidEntryAndStopPrices() {
        val invalidEntry = OfflinePositionSizer.calculate(
            confirmedAccount(), confirmedInstrument(), TradeDirection.BUY, Double.NaN, 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(PositionSizingUnavailableReason.ENTRY_PRICE_INVALID, invalidEntry.reason)

        val invalidStop = OfflinePositionSizer.calculate(
            confirmedAccount(), confirmedInstrument(), TradeDirection.BUY, 100.0, Double.POSITIVE_INFINITY,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(PositionSizingUnavailableReason.STOP_LOSS_INVALID, invalidStop.reason)

        val missingStop = OfflinePositionSizer.calculate(
            confirmedAccount(), confirmedInstrument(), TradeDirection.SELL, 100.0, null,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(PositionSizingUnavailableReason.STOP_LOSS_MISSING, missingStop.reason)
    }

    @Test
    fun refusesStopOnWrongSideAndPricesNotAlignedToTickSize() {
        val wrongDirection = OfflinePositionSizer.calculate(
            confirmedAccount(), confirmedInstrument(), TradeDirection.BUY, 100.0, 101.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(PositionSizingUnavailableReason.STOP_LOSS_DIRECTION_INVALID, wrongDirection.reason)

        val unaligned = OfflinePositionSizer.calculate(
            confirmedAccount(),
            confirmedInstrument(tickSize = 0.25, tickValuePerLot = 1.0),
            TradeDirection.BUY,
            entryPrice = 100.1,
            stopLoss = 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(PositionSizingUnavailableReason.PRICE_NOT_ALIGNED_TO_TICK_SIZE, unaligned.reason)
    }

    @Test
    fun anchorsStepRoundingAtConfirmedMinimumVolume() {
        val result = OfflinePositionSizer.calculate(
            confirmedAccount(),
            confirmedInstrument(
                tickSize = 1.0,
                tickValuePerLot = 2_000.0,
                minimumVolume = 0.03,
                maximumVolume = 1.0,
                volumeStep = 0.02,
            ),
            TradeDirection.BUY,
            entryPrice = 100.0,
            stopLoss = 99.0,
        ) as OfflinePositionSizingResult.Available

        assertEquals(0.05, result.volume, 1e-12)
        assertTrue(result.riskAtStop <= result.riskAmount)
    }

    @Test
    fun refusesVolumesBelowMinimumOrAboveMaximum() {
        val belowMinimum = OfflinePositionSizer.calculate(
            confirmedAccount(riskPercent = 0.01),
            confirmedInstrument(minimumVolume = 0.1),
            TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_990.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(PositionSizingUnavailableReason.BELOW_MINIMUM_VOLUME, belowMinimum.reason)

        val aboveMaximum = OfflinePositionSizer.calculate(
            confirmedAccount(equity = 1_000_000.0),
            confirmedInstrument(maximumVolume = 1.0),
            TradeDirection.BUY,
            entryPrice = 2_000.0,
            stopLoss = 1_999.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(PositionSizingUnavailableReason.ABOVE_MAXIMUM_VOLUME, aboveMaximum.reason)
    }

    private fun confirmedAccount(
        currencyCode: String = "USD",
        equity: Double? = 10_000.0,
        riskPercent: Double = 1.0,
    ) = TradingAccountProfile(
        id = "account-main",
        name = "Main account",
        currencyCode = currencyCode,
        balance = 9_500.0,
        equity = equity,
        riskBasis = AccountRiskBasis.EQUITY,
        riskPercent = riskPercent,
        confirmedAtEpochMillis = 500L,
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = 500L,
    )

    private fun confirmedInstrument(
        tickSize: Double = 0.1,
        tickValuePerLot: Double? = 1.0,
        tickCurrency: String = "USD",
        minimumVolume: Double = 0.01,
        maximumVolume: Double = 100.0,
        volumeStep: Double = 0.01,
    ) = TradingInstrumentProfile(
        id = "instrument-gold",
        symbol = "XAUUSD",
        contractSize = 100.0,
        tickSize = tickSize,
        tickValuePerLot = tickValuePerLot,
        tickValueCurrencyCode = tickCurrency,
        minimumVolume = minimumVolume,
        maximumVolume = maximumVolume,
        volumeStep = volumeStep,
        confirmedAtEpochMillis = 500L,
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = 500L,
    )
}
