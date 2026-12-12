package ir.trader.journal.domain.trading

import ir.trader.journal.domain.model.InstrumentMetadata
import ir.trader.journal.domain.model.SizingCapitalBasis
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountMetadata
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PositionSizeCalculatorTest {
    private val now = Instant.parse("2026-01-05T12:00:00Z").toEpochMilli()

    @Test
    fun calculatesSyntheticSizeOnlyFromExplicitMatchingConfirmedMetadata() {
        val estimate = PositionSizeCalculator.calculate(
            trade = trade(),
            account = account(),
            instrument = instrument(),
            nowEpochMillis = now,
        ) as PositionSizeEstimate.Available

        // Risk budget = 10,000 USD * 1% = 100 USD.
        // A 10.00 price stop at 0.50 per tick = 20 ticks; 1 lot loses 10 USD.
        assertEquals(10.0, estimate.rawLots, 0.0000001)
        assertEquals(10.0, estimate.lots, 0.0000001)
        assertEquals(100.0, estimate.riskAmount, 0.0000001)
        assertEquals(100.0, estimate.estimatedStopLossAmount, 0.0000001)
        assertEquals("USD", estimate.currencyCode)
        assertFalse(estimate.wasCappedAtMaximum)
    }

    @Test
    fun roundsDownToTheUserEnteredLotStepAndCapsAtTheUserEnteredMaximum() {
        val rounded = PositionSizeCalculator.calculate(
            trade = trade(entry = 2_000.0, stop = 1_997.0),
            account = account(riskPercent = 1.0, balance = 10_000.0),
            instrument = instrument(tickValue = 2.0, lotStep = 0.1, minimumLot = 0.1, maximumLot = 1.0),
            nowEpochMillis = now,
        ) as PositionSizeEstimate.Available
        assertEquals(1.0, rounded.lots, 0.0)
        assertTrue(rounded.wasCappedAtMaximum)
        assertTrue(rounded.estimatedStopLossAmount <= rounded.riskAmount)

        val roundedDown = PositionSizeCalculator.calculate(
            trade = trade(entry = 2_000.0, stop = 1_997.0),
            account = account(riskPercent = 1.0, balance = 10_000.0),
            instrument = instrument(tickValue = 15.0, lotStep = 0.1, minimumLot = 0.1, maximumLot = 10.0),
            nowEpochMillis = now,
        ) as PositionSizeEstimate.Available
        assertEquals(1.1, roundedDown.lots, 0.0000001)
        assertTrue(roundedDown.estimatedStopLossAmount <= roundedDown.riskAmount)
    }

    @Test
    fun refusesMissingMetadataAndDoesNotInventValues() {
        assertReason(PositionSizeUnavailableReason.ACCOUNT_METADATA_MISSING, account = null)
        assertReason(PositionSizeUnavailableReason.ACCOUNT_CURRENCY_MISSING, account = account(balance = null, equity = null, currency = null, basis = null, riskPercent = null))
        assertReason(PositionSizeUnavailableReason.CAPITAL_BASIS_NOT_SELECTED, account = account(basis = null, riskPercent = null))
        assertReason(PositionSizeUnavailableReason.INSTRUMENT_METADATA_MISSING, instrument = null)
        assertReason(
            PositionSizeUnavailableReason.INSTRUMENT_SPECIFICATION_INCOMPLETE,
            instrument = instrument(tickSize = null),
        )
        assertReason(PositionSizeUnavailableReason.STOP_LOSS_MISSING, trade = trade(stop = null))
    }

    @Test
    fun refusesUnconfirmedMetadataAndFutureConfirmationTimestamps() {
        val unconfirmed = account(confirmedAt = now + 60_000L)
        assertReason(PositionSizeUnavailableReason.ACCOUNT_METADATA_UNCONFIRMED, account = unconfirmed)
        val future = instrument(confirmedAt = now + 60_000L)
        assertReason(PositionSizeUnavailableReason.INSTRUMENT_METADATA_UNCONFIRMED, instrument = future)
    }

    @Test
    fun refusesCurrencyMismatchAndNonMultipleStopDistanceWithoutConversion() {
        assertReason(
            PositionSizeUnavailableReason.CURRENCY_MISMATCH,
            instrument = instrument(currency = "EUR"),
        )
        assertReason(
            PositionSizeUnavailableReason.STOP_DISTANCE_NOT_TICK_MULTIPLE,
            trade = trade(entry = 2_000.0, stop = 1_999.75),
        )
    }

    @Test
    fun refusesBelowMinimumInsteadOfRoundingUpRisk() {
        assertReason(
            PositionSizeUnavailableReason.BELOW_MINIMUM_LOT,
            account = account(balance = 100.0, riskPercent = 0.1),
            instrument = instrument(minimumLot = 0.1, maximumLot = 10.0),
        )
    }

    @Test
    fun keepsJournalAccountAliasesAndSymbolsIsolated() {
        assertReason(
            PositionSizeUnavailableReason.ACCOUNT_METADATA_MISSING,
            trade = trade(alias = "Other"),
        )
        assertReason(
            PositionSizeUnavailableReason.INSTRUMENT_METADATA_MISSING,
            trade = trade(symbol = "EURUSD"),
        )
    }

    @Test
    fun accountAndInstrumentMetadataRejectInvalidOrUnconfirmedValues() {
        assertFalse(runCatching { account(balance = Double.NaN) }.isSuccess)
        assertFalse(runCatching { account(balance = 1_000.0, currency = null) }.isSuccess)
        assertFalse(runCatching { instrument(tickSize = 0.0) }.isSuccess)
        assertFalse(runCatching { instrument(lotStep = 0.1, minimumLot = 0.15) }.isSuccess)
        assertFalse(runCatching { instrument(currency = "USDT") }.isSuccess)
    }

    private fun assertReason(
        expected: PositionSizeUnavailableReason,
        trade: TradeRecord = trade(),
        account: TradingAccountMetadata? = account(),
        instrument: InstrumentMetadata? = instrument(),
    ) {
        val actual = PositionSizeCalculator.calculate(trade, account, instrument, now)
        assertEquals(PositionSizeEstimate.Unavailable(expected), actual)
    }

    private fun trade(
        symbol: String = "XAUUSD",
        alias: String = "Monta Primary",
        entry: Double = 2_000.0,
        stop: Double? = 1_990.0,
    ) = TradeRecord(
        id = "synthetic-trade",
        symbol = symbol,
        direction = TradeDirection.BUY,
        entryPrice = entry,
        stopLoss = stop,
        openedAtEpochMillis = now - 60_000L,
        accountAlias = alias,
    )

    private fun account(
        balance: Double? = 10_000.0,
        equity: Double? = 9_500.0,
        currency: String? = "USD",
        basis: SizingCapitalBasis? = SizingCapitalBasis.BALANCE,
        riskPercent: Double? = 1.0,
        confirmedAt: Long = now - 1_000L,
    ) = TradingAccountMetadata(
        id = "account-1",
        accountAlias = "Monta Primary",
        currencyCode = currency,
        balance = balance,
        equity = equity,
        sizingCapitalBasis = basis,
        riskPercent = riskPercent,
        sourceLabel = "Synthetic account fixture",
        confirmedAtEpochMillis = confirmedAt,
        updatedAtEpochMillis = confirmedAt,
    )

    private fun instrument(
        tickSize: Double? = 0.5,
        tickValue: Double? = 0.5,
        currency: String? = "USD",
        lotStep: Double? = 0.01,
        minimumLot: Double? = 0.01,
        maximumLot: Double? = 100.0,
        confirmedAt: Long = now - 1_000L,
    ) = InstrumentMetadata(
        symbol = "XAUUSD",
        contractSize = 100.0,
        tickSize = tickSize,
        tickValuePerLot = tickValue,
        tickValueCurrencyCode = currency,
        lotStep = lotStep,
        minimumLot = minimumLot,
        maximumLot = maximumLot,
        sourceLabel = "Synthetic instrument fixture",
        confirmedAtEpochMillis = confirmedAt,
        updatedAtEpochMillis = confirmedAt,
    )
}
