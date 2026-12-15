package ir.trader.journal.data.repository

import androidx.room.Room
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradingProfileValidationIssue
import ir.trader.journal.domain.model.TradingProfileValidator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RoomTradingProfilesRepositoryTest {
    @Test
    fun persistsDraftAndConfirmedProfilesIncludingProvenance() = runBlocking {
        val database = newDatabase()
        try {
            val repository = RoomTradingProfilesRepository(database)
            val draftAccount = account(confirmedAtEpochMillis = null)
            val draftInstrument = instrument(confirmedAtEpochMillis = null)

            repository.saveAccount(draftAccount)
            repository.saveInstrument(draftInstrument)

            assertEquals(draftAccount, repository.observeAccounts().first().single())
            assertEquals(draftInstrument, repository.observeInstruments().first().single())
            assertEquals("USER_ENTERED", database.tradingAccountProfileDao().getById(draftAccount.id)!!.provenance)
            assertEquals("USER_ENTERED", database.tradingInstrumentProfileDao().getById(draftInstrument.id)!!.provenance)
            assertEquals(TradingProfileValidationIssue.ACCOUNT_NOT_CONFIRMED, TradingProfileValidator.account(draftAccount))
            assertEquals(TradingProfileValidationIssue.INSTRUMENT_NOT_CONFIRMED, TradingProfileValidator.instrument(draftInstrument))

            val confirmedAccount = account()
            val confirmedInstrument = instrument()
            repository.saveAccount(confirmedAccount)
            repository.saveInstrument(confirmedInstrument)

            assertEquals(confirmedAccount, repository.observeAccounts().first().last())
            assertEquals(confirmedInstrument, repository.observeInstruments().first().last())
        } finally {
            database.close()
        }
    }

    @Test
    fun rejectsIncompleteConfirmationAndChangedCreationTime() = runBlocking {
        val database = newDatabase()
        try {
            val repository = RoomTradingProfilesRepository(database)
            assertTrue(runCatching { repository.saveAccount(account(riskBasis = null)) }.isFailure)
            assertTrue(runCatching { repository.saveInstrument(instrument(tickValuePerLot = null)) }.isFailure)

            val saved = account(confirmedAtEpochMillis = 150L)
            repository.saveAccount(saved)
            assertTrue(runCatching {
                repository.saveAccount(saved.copy(createdAtEpochMillis = saved.createdAtEpochMillis + 1L))
            }.isFailure)
            repository.saveAccount(saved.copy(balance = 9_600.0, updatedAtEpochMillis = 450L))
            assertEquals(500L, database.tradingAccountProfileDao().getById(saved.id)!!.updatedAtEpochMillis)
        } finally {
            database.close()
        }
    }

    @Test
    fun archiveIsNonDestructiveAndArchivedProfilesAreHiddenByDefault() = runBlocking {
        val database = newDatabase()
        try {
            val repository = RoomTradingProfilesRepository(database)
            val savedAccount = account()
            val savedInstrument = instrument()
            repository.saveAccount(savedAccount)
            repository.saveInstrument(savedInstrument)

            assertTrue(repository.archiveAccount(savedAccount.id, 700L))
            assertTrue(repository.archiveInstrument(savedInstrument.id, 700L))
            assertFalse(repository.archiveAccount(savedAccount.id, 800L))
            assertFalse(repository.archiveInstrument("missing", 800L))
            assertTrue(repository.observeAccounts().first().isEmpty())
            assertTrue(repository.observeInstruments().first().isEmpty())
            assertEquals(savedAccount.id, repository.observeAccounts(includeArchived = true).first().single().id)
            assertEquals(savedInstrument.id, repository.observeInstruments(includeArchived = true).first().single().id)
            assertEquals(700L, database.tradingAccountProfileDao().getById(savedAccount.id)!!.archivedAtEpochMillis)
            assertEquals(700L, database.tradingInstrumentProfileDao().getById(savedInstrument.id)!!.archivedAtEpochMillis)
            assertTrue(runCatching { repository.saveAccount(savedAccount.copy(updatedAtEpochMillis = 800L)) }.isFailure)
        } finally {
            database.close()
        }
    }

    @Test
    fun savesAndMapsProfileLinksAndPreservesHistoricalLinksAfterArchive() = runBlocking {
        val database = newDatabase()
        try {
            val profiles = RoomTradingProfilesRepository(database)
            val account = account()
            val instrument = instrument()
            profiles.saveAccount(account)
            profiles.saveInstrument(instrument)
            val trades = RoomTradeRepository(database)
            val linked = trade(account.id, instrument.id)

            trades.saveTrade(linked)
            assertEquals(linked, trades.observeTrades().first().single())

            assertTrue(profiles.archiveAccount(account.id, 900L))
            assertTrue(profiles.archiveInstrument(instrument.id, 900L))
            trades.saveTrade(linked.copy(notes = "retain historical profile link"))
            assertEquals(account.id, trades.observeTrades().first().single().accountProfileId)
            assertEquals(instrument.id, trades.observeTrades().first().single().instrumentProfileId)
        } finally {
            database.close()
        }
    }

    @Test
    fun rejectsMissingDraftAndMismatchedProfileLinks() = runBlocking {
        val database = newDatabase()
        try {
            val profiles = RoomTradingProfilesRepository(database)
            val trades = RoomTradeRepository(database)

            assertTrue(runCatching { trades.saveTrade(trade("missing-account", instrument().id)) }.isFailure)
            val draft = account(confirmedAtEpochMillis = null)
            val validInstrument = instrument()
            profiles.saveAccount(draft)
            profiles.saveInstrument(validInstrument)
            assertTrue(runCatching { trades.saveTrade(trade(draft.id, validInstrument.id)) }.isFailure)

            val validAccount = account()
            profiles.saveAccount(validAccount)
            assertTrue(runCatching {
                trades.saveTrade(trade(validAccount.id, validInstrument.id, symbol = "EURUSD"))
            }.isFailure)
            assertTrue(runCatching {
                trades.saveTrade(trade(validAccount.id, validInstrument.id, profitCurrencyCode = "EUR"))
            }.isFailure)

            val euroInstrument = instrument(id = "instrument-eur", tickValueCurrencyCode = "EUR")
            profiles.saveInstrument(euroInstrument)
            assertTrue(runCatching {
                trades.saveTrade(trade(validAccount.id, euroInstrument.id))
            }.isFailure)
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
        } finally {
            database.close()
        }
    }

    @Test
    fun rejectsNewLinksToArchivedProfiles() = runBlocking {
        val database = newDatabase()
        try {
            val profiles = RoomTradingProfilesRepository(database)
            val account = account()
            val instrument = instrument()
            profiles.saveAccount(account)
            profiles.saveInstrument(instrument)
            profiles.archiveAccount(account.id, 900L)
            profiles.archiveInstrument(instrument.id, 900L)

            assertTrue(runCatching { RoomTradeRepository(database).saveTrade(trade(account.id, instrument.id)) }.isFailure)
            assertTrue(database.tradeRecordDao().observeAll().first().isEmpty())
        } finally {
            database.close()
        }
    }

    private fun account(
        id: String = "account-usd",
        balance: Double? = 9_500.0,
        equity: Double? = 10_000.0,
        currencyCode: String = "USD",
        riskBasis: AccountRiskBasis? = AccountRiskBasis.EQUITY,
        confirmedAtEpochMillis: Long? = 500L,
        updatedAtEpochMillis: Long = 500L,
    ) = TradingAccountProfile(
        id = id,
        name = "Primary account",
        currencyCode = currencyCode,
        balance = balance,
        equity = equity,
        riskBasis = riskBasis,
        riskPercent = 1.0,
        confirmedAtEpochMillis = confirmedAtEpochMillis,
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )

    private fun instrument(
        id: String = "instrument-xau",
        symbol: String = "XAUUSD",
        tickValuePerLot: Double? = 1.0,
        tickValueCurrencyCode: String? = "USD",
        confirmedAtEpochMillis: Long? = 500L,
        updatedAtEpochMillis: Long = 500L,
    ) = TradingInstrumentProfile(
        id = id,
        symbol = symbol,
        contractSize = 100.0,
        tickSize = 0.1,
        tickValuePerLot = tickValuePerLot,
        tickValueCurrencyCode = tickValueCurrencyCode,
        minimumVolume = 0.01,
        maximumVolume = 100.0,
        volumeStep = 0.01,
        confirmedAtEpochMillis = confirmedAtEpochMillis,
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )

    private fun trade(
        accountId: String? = null,
        instrumentId: String? = "instrument-xau",
        symbol: String = "XAUUSD",
        profitCurrencyCode: String? = "USD",
    ) = TradeRecord(
        id = "profile-link-trade",
        symbol = symbol,
        direction = TradeDirection.BUY,
        entryPrice = 2_000.0,
        stopLoss = 1_990.0,
        takeProfit = 2_020.0,
        volume = 0.1,
        openedAtEpochMillis = 1_000L,
        accountAlias = "Primary account",
        profitCurrencyCode = profitCurrencyCode,
        accountProfileId = accountId,
        instrumentProfileId = instrumentId,
    )

    private fun newDatabase() = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(),
        TraderDatabase::class.java,
    ).allowMainThreadQueries().build()
}
