package ir.trader.journal.data.repository

import ir.trader.journal.data.local.TradingAccountEntity
import ir.trader.journal.data.local.TradingInstrumentEntity
import ir.trader.journal.data.local.TradingMetadataDao
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.repository.TradingMetadataRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

class RoomTradingMetadataRepository(
    private val dao: TradingMetadataDao,
) : TradingMetadataRepository {
    override fun observeAccounts(includeArchived: Boolean): Flow<List<TradingAccountProfile>> =
        dao.observeAccounts(includeArchived).map { rows -> rows.map(TradingAccountEntity::toDomain) }

    override suspend fun getAccount(accountId: String): TradingAccountProfile? {
        require(accountId.isNotBlank())
        return dao.getAccount(accountId)?.toDomain()
    }

    override suspend fun saveAccount(account: TradingAccountProfile) {
        val duplicate = dao.getAccountByAlias(account.alias)
        require(duplicate == null || duplicate.id == account.id) {
            "An account with this label already exists"
        }
        dao.upsertAccount(account.toEntity())
    }

    override suspend fun archiveAccount(accountId: String, archived: Boolean, updatedAtEpochMillis: Long) {
        require(accountId.isNotBlank() && updatedAtEpochMillis > 0)
        check(dao.setAccountArchived(accountId, archived, updatedAtEpochMillis) == 1) {
            "Trading account does not exist"
        }
    }

    override fun observeInstruments(accountId: String): Flow<List<TradingInstrumentProfile>> {
        require(accountId.isNotBlank())
        return dao.observeInstruments(accountId).map { rows -> rows.map(TradingInstrumentEntity::toDomain) }
    }

    override fun observeAllInstruments(): Flow<List<TradingInstrumentProfile>> =
        dao.observeAllInstruments().map { rows -> rows.map(TradingInstrumentEntity::toDomain) }

    override suspend fun saveInstrument(instrument: TradingInstrumentProfile) {
        require(dao.getAccount(instrument.accountId) != null) { "Trading account does not exist" }
        dao.upsertInstrument(instrument.toEntity())
    }

    override suspend fun deleteInstrument(instrumentId: String) {
        require(instrumentId.isNotBlank())
        dao.deleteInstrument(instrumentId)
    }
}

private fun TradingAccountProfile.toEntity() = TradingAccountEntity(
    id = id,
    alias = alias.trim(),
    currencyCode = currencyCode,
    balance = balance,
    equity = equity,
    source = source,
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    isArchived = isArchived,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

private fun TradingAccountEntity.toDomain() = TradingAccountProfile(
    id = id,
    alias = alias,
    currencyCode = currencyCode,
    balance = balance,
    equity = equity,
    source = source,
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    isArchived = isArchived,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

private fun TradingInstrumentProfile.toEntity() = TradingInstrumentEntity(
    id = id,
    accountId = accountId,
    symbol = symbol.uppercase(Locale.ROOT),
    contractSize = contractSize,
    tickSize = tickSize,
    tickValue = tickValue,
    tickValueCurrencyCode = tickValueCurrencyCode,
    lotStep = lotStep,
    minimumLot = minimumLot,
    maximumLot = maximumLot,
    source = source,
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

private fun TradingInstrumentEntity.toDomain() = TradingInstrumentProfile(
    id = id,
    accountId = accountId,
    symbol = symbol,
    contractSize = contractSize,
    tickSize = tickSize,
    tickValue = tickValue,
    tickValueCurrencyCode = tickValueCurrencyCode,
    lotStep = lotStep,
    minimumLot = minimumLot,
    maximumLot = maximumLot,
    source = source,
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)
