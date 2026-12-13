package ir.trader.journal.domain.repository

import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import kotlinx.coroutines.flow.Flow

interface TradingMetadataRepository {
    fun observeAccounts(includeArchived: Boolean = false): Flow<List<TradingAccountProfile>>
    suspend fun getAccount(accountId: String): TradingAccountProfile?
    suspend fun saveAccount(account: TradingAccountProfile)
    suspend fun archiveAccount(accountId: String, archived: Boolean, updatedAtEpochMillis: Long)
    fun observeInstruments(accountId: String): Flow<List<TradingInstrumentProfile>>
    fun observeAllInstruments(): Flow<List<TradingInstrumentProfile>>
    suspend fun saveInstrument(instrument: TradingInstrumentProfile)
    suspend fun deleteInstrument(instrumentId: String)
}
