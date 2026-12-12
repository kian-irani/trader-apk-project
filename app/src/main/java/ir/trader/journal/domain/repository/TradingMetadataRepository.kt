package ir.trader.journal.domain.repository

import ir.trader.journal.domain.model.InstrumentMetadata
import ir.trader.journal.domain.model.TradingAccountMetadata
import kotlinx.coroutines.flow.Flow

interface TradingMetadataRepository {
    fun observeAccounts(): Flow<List<TradingAccountMetadata>>
    fun observeInstruments(): Flow<List<InstrumentMetadata>>
    suspend fun saveAccount(account: TradingAccountMetadata)
    suspend fun deleteAccount(accountAlias: String)
    suspend fun saveInstrument(instrument: InstrumentMetadata)
    suspend fun deleteInstrument(symbol: String)
}
