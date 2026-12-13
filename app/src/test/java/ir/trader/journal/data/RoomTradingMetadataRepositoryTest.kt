package ir.trader.journal.data

import androidx.room.Room
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.data.repository.RoomTradingMetadataRepository
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RoomTradingMetadataRepositoryTest {
    @Test
    fun persistsAccountAndAccountScopedInstrumentProfilesAndArchiveState() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            TraderDatabase::class.java,
        ).allowMainThreadQueries().build()
        try {
            val repository = RoomTradingMetadataRepository(database.tradingMetadataDao())
            val account = account()
            repository.saveAccount(account)

            assertEquals(account, repository.getAccount(account.id))
            assertEquals(listOf(account), repository.observeAccounts().first())

            val instrument = instrument(accountId = account.id)
            repository.saveInstrument(instrument)
            assertEquals(listOf(instrument), repository.observeInstruments(account.id).first())
            assertEquals(listOf(instrument), repository.observeAllInstruments().first())

            repository.archiveAccount(account.id, archived = true, updatedAtEpochMillis = 300L)
            assertTrue(repository.observeAccounts(includeArchived = true).first().single().isArchived)
            assertTrue(repository.observeAccounts(includeArchived = false).first().isEmpty())
            assertEquals(1, repository.observeInstruments(account.id).first().size)
        } finally {
            database.close()
        }
    }

    @Test
    fun rejectsDuplicateAccountLabelsAndInstrumentsForMissingAccounts() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            TraderDatabase::class.java,
        ).allowMainThreadQueries().build()
        try {
            val repository = RoomTradingMetadataRepository(database.tradingMetadataDao())
            repository.saveAccount(account(alias = "Primary"))
            assertTrue(runCatching { repository.saveAccount(account(id = "account-2", alias = "primary")) }.isFailure)
            assertTrue(runCatching { repository.saveInstrument(instrument(accountId = "missing")) }.isFailure)
        } finally {
            database.close()
        }
    }

    @Test
    fun deletingAnInstrumentDoesNotDeleteTheAccountOrTrades() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            RuntimeEnvironment.getApplication(),
            TraderDatabase::class.java,
        ).allowMainThreadQueries().build()
        try {
            val repository = RoomTradingMetadataRepository(database.tradingMetadataDao())
            val account = account()
            val instrument = instrument(accountId = account.id)
            repository.saveAccount(account)
            repository.saveInstrument(instrument)
            repository.deleteInstrument(instrument.id)

            assertEquals(account.id, repository.getAccount(account.id)?.id)
            assertTrue(repository.observeInstruments(account.id).first().isEmpty())
            assertNull(repository.getAccount("missing"))
        } finally {
            database.close()
        }
    }

    private fun account(
        id: String = "account-1",
        alias: String = "Primary",
    ) = TradingAccountProfile(
        id = id,
        alias = alias,
        currencyCode = "USD",
        balance = 9_000.0,
        equity = 10_000.0,
        source = TradingAccountProfile.USER_ENTERED_SOURCE,
        confirmedAtEpochMillis = 200L,
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = 200L,
    )

    private fun instrument(accountId: String) = TradingInstrumentProfile(
        id = "instrument-" + accountId,
        accountId = accountId,
        symbol = "XAUUSD",
        contractSize = 100_000.0,
        tickSize = 0.01,
        tickValue = 1.0,
        tickValueCurrencyCode = "USD",
        lotStep = 0.01,
        minimumLot = 0.01,
        maximumLot = 10.0,
        source = TradingAccountProfile.USER_ENTERED_SOURCE,
        confirmedAtEpochMillis = 200L,
        createdAtEpochMillis = 100L,
        updatedAtEpochMillis = 200L,
    )
}
