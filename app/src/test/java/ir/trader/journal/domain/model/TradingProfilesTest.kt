package ir.trader.journal.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TradingProfilesTest {
    @Test
    fun acceptsIncompleteDraftsAsUnconfirmedUserEnteredProfiles() {
        val account = account().copy(
            riskBasis = null,
            balance = null,
            equity = null,
            riskPercent = null,
            confirmedAtEpochMillis = null,
        )
        val instrument = instrument().copy(
            contractSize = null,
            tickSize = null,
            tickValuePerLot = null,
            tickValueCurrencyCode = null,
            minimumVolume = null,
            maximumVolume = null,
            volumeStep = null,
            confirmedAtEpochMillis = null,
        )

        assertFalse(account.isConfirmed)
        assertFalse(instrument.isConfirmed)
        assertEquals(TradingProfileProvenance.USER_ENTERED, account.provenance)
        assertEquals(TradingProfileProvenance.USER_ENTERED, instrument.provenance)
        assertEquals(TradingProfileValidationIssue.ACCOUNT_NOT_CONFIRMED, TradingProfileValidator.account(account))
        assertEquals(TradingProfileValidationIssue.INSTRUMENT_NOT_CONFIRMED, TradingProfileValidator.instrument(instrument))
    }

    @Test
    fun acceptsCompleteConfirmedProfiles() {
        assertTrue(account().isConfirmed)
        assertTrue(instrument().isConfirmed)
        assertNull(TradingProfileValidator.account(account()))
        assertNull(TradingProfileValidator.instrument(instrument()))
    }

    @Test
    fun rejectsArchivedProfilesBeforeCheckingCompleteness() {
        val archivedAccount = account().copy(
            archivedAtEpochMillis = 600L,
            updatedAtEpochMillis = 600L,
        )
        val archivedInstrument = instrument().copy(
            archivedAtEpochMillis = 600L,
            updatedAtEpochMillis = 600L,
        )

        assertTrue(archivedAccount.isArchived)
        assertTrue(archivedInstrument.isArchived)
        assertEquals(TradingProfileValidationIssue.ACCOUNT_ARCHIVED, TradingProfileValidator.account(archivedAccount))
        assertEquals(TradingProfileValidationIssue.INSTRUMENT_ARCHIVED, TradingProfileValidator.instrument(archivedInstrument))
    }

    @Test
    fun accountValidatorRequiresSelectedRiskBasisCapitalAndPercentage() {
        assertEquals(
            TradingProfileValidationIssue.ACCOUNT_RISK_BASIS_MISSING,
            TradingProfileValidator.account(account().copy(riskBasis = null)),
        )
        assertEquals(
            TradingProfileValidationIssue.ACCOUNT_RISK_AMOUNT_MISSING,
            TradingProfileValidator.account(account().copy(equity = null)),
        )
        assertEquals(
            TradingProfileValidationIssue.ACCOUNT_RISK_PERCENT_MISSING,
            TradingProfileValidator.account(account().copy(riskPercent = null)),
        )
        assertNull(TradingProfileValidator.account(account().copy(riskBasis = AccountRiskBasis.BALANCE)))
    }

    @Test
    fun instrumentValidatorRequiresEverySizingField() {
        val complete = instrument()
        assertEquals(
            TradingProfileValidationIssue.INSTRUMENT_CONTRACT_SIZE_MISSING,
            TradingProfileValidator.instrument(complete.copy(contractSize = null)),
        )
        assertEquals(
            TradingProfileValidationIssue.INSTRUMENT_TICK_SIZE_MISSING,
            TradingProfileValidator.instrument(complete.copy(tickSize = null)),
        )
        assertEquals(
            TradingProfileValidationIssue.INSTRUMENT_TICK_VALUE_MISSING,
            TradingProfileValidator.instrument(complete.copy(tickValuePerLot = null)),
        )
        assertEquals(
            TradingProfileValidationIssue.INSTRUMENT_TICK_VALUE_CURRENCY_MISSING,
            TradingProfileValidator.instrument(complete.copy(tickValueCurrencyCode = null)),
        )
        assertEquals(
            TradingProfileValidationIssue.INSTRUMENT_MINIMUM_VOLUME_MISSING,
            TradingProfileValidator.instrument(complete.copy(minimumVolume = null)),
        )
        assertEquals(
            TradingProfileValidationIssue.INSTRUMENT_MAXIMUM_VOLUME_MISSING,
            TradingProfileValidator.instrument(complete.copy(maximumVolume = null)),
        )
        assertEquals(
            TradingProfileValidationIssue.INSTRUMENT_VOLUME_STEP_MISSING,
            TradingProfileValidator.instrument(complete.copy(volumeStep = null)),
        )
    }

    @Test
    fun rejectsInvalidAccountCurrencyAmountsRiskAndTimestamps() {
        assertTrue(runCatching { account().copy(currencyCode = "US") }.isFailure)
        assertTrue(runCatching { account().copy(currencyCode = "usd") }.isFailure)
        assertTrue(runCatching { account().copy(balance = Double.NaN) }.isFailure)
        assertTrue(runCatching { account().copy(equity = 0.0) }.isFailure)
        assertTrue(runCatching { account().copy(riskPercent = 0.0) }.isFailure)
        assertTrue(runCatching { account().copy(riskPercent = 100.01) }.isFailure)
        assertTrue(runCatching { account().copy(confirmedAtEpochMillis = 99L) }.isFailure)
    }

    @Test
    fun rejectsInvalidInstrumentSymbolContractAndVolumeBounds() {
        assertTrue(runCatching { instrument().copy(symbol = "xauusd") }.isFailure)
        assertTrue(runCatching { instrument().copy(contractSize = Double.POSITIVE_INFINITY) }.isFailure)
        assertTrue(runCatching { instrument().copy(tickSize = -0.1) }.isFailure)
        assertTrue(runCatching { instrument().copy(tickValuePerLot = Double.NaN) }.isFailure)
        assertTrue(runCatching {
            instrument().copy(minimumVolume = 1.0, maximumVolume = 0.1)
        }.isFailure)
        assertTrue(runCatching { instrument().copy(volumeStep = 0.0) }.isFailure)
    }

    private fun account() = TradingAccountProfile(
        id = "account-1",
        name = "Main account",
        currencyCode = "USD",
        balance = 9_500.0,
        equity = 10_000.0,
        riskBasis = AccountRiskBasis.EQUITY,
        riskPercent = 1.0,
        confirmedAtEpochMillis = 500L,
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = 500L,
    )

    private fun instrument() = TradingInstrumentProfile(
        id = "instrument-1",
        symbol = "XAUUSD",
        contractSize = 100.0,
        tickSize = 0.1,
        tickValuePerLot = 1.0,
        tickValueCurrencyCode = "USD",
        minimumVolume = 0.01,
        maximumVolume = 100.0,
        volumeStep = 0.01,
        confirmedAtEpochMillis = 500L,
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = 500L,
    )
}
