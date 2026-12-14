package ir.trader.journal.data.repository

import androidx.room.Room
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradeDirection
import ir.trader.journal.domain.model.TradeRecord
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RoomTradingProfilesRepositoryTest {
    private val database = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.getApplication(),
        TraderDatabase::class.java,
    ).allowMainThreadQueries().build()

    @After
    fun closeDatabase() {
        database.close()
    }

    private val profiles by lazy {
        RoomTradingProfilesRepository(
            database.tradingAccountProfileDao(),
            database.tradingInstrumentProfileDao(),
        )
    }

    @Test
    fun draftsPersistWithoutBecomingEligibleForSizing() = runBlocking {
        val account = TradingAccountProfile(
            id = "account-draft",
            name = "Demo account",
            currencyCode = "USD",
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L,
        )
        val instrument = TradingInstrumentProfile(
            id = "instrument-draft",
            symbol = "XAUUSD",
            createdAtEpochMillis = 1L,
            updatedAtEpochMillis = 1L,
        )

        profiles.saveAccount(account)
        profiles.saveInstrument(instrument)

        assertEquals(listOf(account), profiles.observeAccounts().first())
        assertEquals(listOf(instrument), profiles.observeInstruments().first())
        assertFalse(profiles.observeAccounts().first().single().isConfirmed)
        assertFalse(profiles.observeInstruments().first().single().isConfirmed)
    }

    @Test
    fun confirmedProfilesRequireAllFieldsAndCanBeArchivedWithoutDeletion() = runBlocking {
        val account = confirmedAccount()
        val instrument = confirmedInstrument()

        profiles.saveAccount(account)
        profiles.saveInstrument(instrument)
        assertTrue(profiles.observeAccounts().first().single().isConfirmed)
        assertTrue(profiles.observeInstruments().first().single().isConfirmed)

        profiles.archiveAccount(account.id)
        profiles.archiveInstrument(instrument.id)

        assertTrue(profiles.observeAccounts().first().isEmpty())
        assertTrue(profiles.observeInstruments().first().isEmpty())
        assertTrue(profiles.observeAccounts(includeArchived = true).first().single().isArchived)
        assertTrue(profiles.observeInstruments(includeArchived = true).first().single().isArchived)
        assertEquals(account.id, database.tradingAccountProfileDao().getById(account.id)?.id)
        assertEquals(instrument.id, database.tradingInstrumentProfileDao().getById(instrument.id)?.id)
    }

    @Test
    fun confirmedAccountWithMissingSelectedCapitalIsRejected() = runBlocking {
        val incomplete = confirmedAccount().copy(equity = null)

        assertTrue(runCatching { profiles.saveAccount(incomplete) }.isFailure)
        assertTrue(profiles.observeAccounts(includeArchived = true).first().isEmpty())
    }

    @Test
    fun savingTradeRequiresExistingMatchingProfilesAndRetainsTheLinks() = runBlocking {
        val account = confirmedAccount()
        val instrument = confirmedInstrument()
        profiles.saveAccount(account)
        profiles.saveInstrument(instrument)
        val repository = RoomTradeRepository(database)

        val trade = sampleTrade().copy(
            accountProfileId = account.id,
            instrumentProfileId = instrument.id,
            accountAlias = account.name,
        )
        repository.saveTrade(trade)

        val restored = repository.observeTrades().first().single()
        assertEquals(account.id, restored.accountProfileId)
        assertEquals(instrument.id, restored.instrumentProfileId)
        assertEquals(account.name, restored.accountAlias)
    }

    @Test
    fun savingTradeWithMissingOrIncompatibleProfileFailsClosed() = runBlocking {
        val account = confirmedAccount()
        val instrument = confirmedInstrument()
        profiles.saveAccount(account)
        profiles.saveInstrument(instrument)
        val repository = RoomTradeRepository(database)

        assertTrue(runCatching {
            repository.saveTrade(sampleTrade().copy(accountProfileId = "missing-account"))
        }.isFailure)
        assertTrue(runCatching {
            repository.saveTrade(sampleTrade().copy(instrumentProfileId = instrument.id, symbol = "EURUSD"))
        }.isFailure)
        assertTrue(runCatching {
            repository.saveTrade(sampleTrade().copy(accountProfileId = account.id, profitCurrencyCode = "EUR"))
        }.isFailure)
        assertTrue(repository.observeTrades().first().isEmpty())
    }

    private fun confirmedAccount() = TradingAccountProfile(
        id = "account-main",
        name = "Main account",
        currencyCode = "USD",
        balance = 9_500.0,
        equity = 10_000.0,
        riskBasis = AccountRiskBasis.EQUITY,
        riskPercent = 1.0,
        confirmedAtEpochMillis = 2L,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 2L,
    )

    private fun confirmedInstrument() = TradingInstrumentProfile(
        id = "instrument-gold",
        symbol = "XAUUSD",
        contractSize = 100.0,
        tickSize = 0.1,
        tickValuePerLot = 1.0,
        tickValueCurrencyCode = "USD",
        minimumVolume = 0.01,
        maximumVolume = 100.0,
        volumeStep = 0.01,
        confirmedAtEpochMillis = 2L,
        createdAtEpochMillis = 1L,
        updatedAtEpochMillis = 2L,
    )

    private fun sampleTrade() = TradeRecord(
        id = "trade-profile",
        symbol = "XAUUSD",
        direction = TradeDirection.BUY,
        entryPrice = 2_000.0,
        stopLoss = 1_990.0,
        volume = 0.1,
        openedAtEpochMillis = 10L,
        accountAlias = "Manual account",
        profitCurrencyCode = "USD",
        createdAtEpochMillis = 10L,
        updatedAtEpochMillis = 10L,
    )
}
