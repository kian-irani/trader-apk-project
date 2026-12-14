package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradingProfileValidationIssue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflinePositionSizerTest {
    @Test
    fun calculatesFromConfirmedUserMetadataAndFloorsVolumeToStep() {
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
    }

    @Test
    fun usesExplicitBalanceWhenBalanceIsTheSelectedRiskBasis() {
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
    fun doesNotSizeUnconfirmedOrArchivedProfiles() {
        val unconfirmed = confirmedAccount().copy(confirmedAtEpochMillis = null)
        val accountResult = OfflinePositionSizer.calculate(
            unconfirmed, confirmedInstrument(), TradeDirection.BUY, 100.0, 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(TradingProfileValidationIssue.ACCOUNT_NOT_CONFIRMED, accountResult.accountIssue)

        val archived = confirmedInstrument().copy(archivedAtEpochMillis = 600L, updatedAtEpochMillis = 600L)
        val instrumentResult = OfflinePositionSizer.calculate(
            confirmedAccount(), archived, TradeDirection.BUY, 100.0, 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(TradingProfileValidationIssue.INSTRUMENT_ARCHIVED, instrumentResult.instrumentIssue)
    }

    @Test
    fun refusesMissingRiskBasisAndSelectedCapital() {
        val noBasis = confirmedAccount().copy(riskBasis = null)
        val basisResult = OfflinePositionSizer.calculate(
            noBasis, confirmedInstrument(), TradeDirection.BUY, 100.0, 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(TradingProfileValidationIssue.ACCOUNT_RISK_BASIS_MISSING, basisResult.accountIssue)

        val noEquity = confirmedAccount().copy(equity = null)
        val equityResult = OfflinePositionSizer.calculate(
            noEquity, confirmedInstrument(), TradeDirection.BUY, 100.0, 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(TradingProfileValidationIssue.ACCOUNT_RISK_AMOUNT_MISSING, equityResult.accountIssue)
    }

    @Test
    fun refusesCurrencyMismatchInsteadOfConverting() {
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
    fun refusesInvalidPricesAndWrongStopDirection() {
        val invalidEntry = OfflinePositionSizer.calculate(
            confirmedAccount(), confirmedInstrument(), TradeDirection.BUY, Double.NaN, 99.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(PositionSizingUnavailableReason.ENTRY_PRICE_INVALID, invalidEntry.reason)

        val wrongDirection = OfflinePositionSizer.calculate(
            confirmedAccount(), confirmedInstrument(), TradeDirection.BUY, 100.0, 101.0,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(PositionSizingUnavailableReason.STOP_LOSS_DIRECTION_INVALID, wrongDirection.reason)

        val missingStop = OfflinePositionSizer.calculate(
            confirmedAccount(), confirmedInstrument(), TradeDirection.SELL, 100.0, null,
        ) as OfflinePositionSizingResult.Unavailable
        assertEquals(PositionSizingUnavailableReason.STOP_LOSS_MISSING, missingStop.reason)
    }

    @Test
    fun refusesIncompleteInstrumentMetadata() {
        val incomplete = confirmedInstrument().copy(tickValuePerLot = null)
        val result = OfflinePositionSizer.calculate(
            confirmedAccount(), incomplete, TradeDirection.BUY, 100.0, 99.0,
        ) as OfflinePositionSizingResult.Unavailable

        assertEquals(TradingProfileValidationIssue.INSTRUMENT_TICK_VALUE_MISSING, result.instrumentIssue)
    }

    @Test
    fun refusesVolumesOutsideConfirmedBrokerLimits() {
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

    @Test
    fun sellSizingUsesDistanceAboveEntryAndOnlyReturnsFinitePositiveVolume() {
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
    fun accountAndInstrumentRecordsAllowIncompleteDraftsButNotInvalidValues() {
        val accountDraft = TradingAccountProfile(
            name = "Demo",
            currencyCode = "USD",
            createdAtEpochMillis = 100L,
            updatedAtEpochMillis = 100L,
        )
        val instrumentDraft = TradingInstrumentProfile(
            symbol = "XAUUSD",
            createdAtEpochMillis = 100L,
            updatedAtEpochMillis = 100L,
        )
        assertFalse(accountDraft.isConfirmed)
        assertFalse(instrumentDraft.isConfirmed)
        assertTrue(runCatching {
            accountDraft.copy(riskPercent = 101.0)
        }.isFailure)
        assertTrue(runCatching {
            instrumentDraft.copy(minimumVolume = 1.0, maximumVolume = 0.1)
        }.isFailure)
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
    ) = TradingInstrumentProfile(
        id = "instrument-gold",
        symbol = "XAUUSD",
        contractSize = 100.0,
        tickSize = tickSize,
        tickValuePerLot = tickValuePerLot,
        tickValueCurrencyCode = tickCurrency,
        minimumVolume = minimumVolume,
        maximumVolume = maximumVolume,
        volumeStep = 0.01,
        confirmedAtEpochMillis = 500L,
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = 500L,
    )
}
