package ir.trader.journal.data.repository

import ir.trader.journal.data.local.InstrumentMetadataDao
import ir.trader.journal.data.local.InstrumentMetadataEntity
import ir.trader.journal.data.local.TradingAccountMetadataDao
import ir.trader.journal.data.local.TradingAccountMetadataEntity
import ir.trader.journal.domain.model.InstrumentMetadata
import ir.trader.journal.domain.model.SizingCapitalBasis
import ir.trader.journal.domain.model.TradingAccountMetadata
import ir.trader.journal.domain.repository.TradingMetadataRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

class RoomTradingMetadataRepository(
    private val accountDao: TradingAccountMetadataDao,
    private val instrumentDao: InstrumentMetadataDao,
) : TradingMetadataRepository {
    override fun observeAccounts(): Flow<List<TradingAccountMetadata>> =
        accountDao.observeAll().map { rows -> rows.map(TradingAccountMetadataEntity::toDomain) }

    override fun observeInstruments(): Flow<List<InstrumentMetadata>> =
        instrumentDao.observeAll().map { rows -> rows.map(InstrumentMetadataEntity::toDomain) }

    override suspend fun saveAccount(account: TradingAccountMetadata) {
        accountDao.upsert(
            TradingAccountMetadataEntity(
                id = account.id,
                accountAlias = account.accountAlias,
                normalizedAccountAlias = account.normalizedAccountAlias,
                currencyCode = account.currencyCode,
                balance = account.balance,
                equity = account.equity,
                sizingCapitalBasis = account.sizingCapitalBasis?.name,
                riskPercent = account.riskPercent,
                sourceLabel = account.sourceLabel,
                confirmedAtEpochMillis = account.confirmedAtEpochMillis,
                updatedAtEpochMillis = account.updatedAtEpochMillis,
            ),
        )
    }

    override suspend fun deleteAccount(accountAlias: String) {
        val normalized = TradingAccountMetadata.normalizeAccountAlias(accountAlias)
        require(normalized.isNotBlank())
        accountDao.deleteByNormalizedAlias(normalized)
    }

    override suspend fun saveInstrument(instrument: InstrumentMetadata) {
        instrumentDao.upsert(
            InstrumentMetadataEntity(
                symbol = instrument.symbol.uppercase(Locale.ROOT),
                contractSize = instrument.contractSize,
                tickSize = instrument.tickSize,
                tickValuePerLot = instrument.tickValuePerLot,
                tickValueCurrencyCode = instrument.tickValueCurrencyCode,
                lotStep = instrument.lotStep,
                minimumLot = instrument.minimumLot,
                maximumLot = instrument.maximumLot,
                sourceLabel = instrument.sourceLabel,
                confirmedAtEpochMillis = instrument.confirmedAtEpochMillis,
                updatedAtEpochMillis = instrument.updatedAtEpochMillis,
            ),
        )
    }

    override suspend fun deleteInstrument(symbol: String) {
        val normalized = symbol.trim().uppercase(Locale.ROOT)
        require(normalized.matches(Regex("[A-Z0-9._-]{1,16}")))
        instrumentDao.delete(normalized)
    }

    private fun TradingAccountMetadataEntity.toDomain() = TradingAccountMetadata(
        id = id,
        accountAlias = accountAlias,
        currencyCode = currencyCode,
        balance = balance,
        equity = equity,
        sizingCapitalBasis = sizingCapitalBasis?.let(SizingCapitalBasis::valueOf),
        riskPercent = riskPercent,
        sourceLabel = sourceLabel,
        confirmedAtEpochMillis = confirmedAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )

    private fun InstrumentMetadataEntity.toDomain() = InstrumentMetadata(
        symbol = symbol,
        contractSize = contractSize,
        tickSize = tickSize,
        tickValuePerLot = tickValuePerLot,
        tickValueCurrencyCode = tickValueCurrencyCode,
        lotStep = lotStep,
        minimumLot = minimumLot,
        maximumLot = maximumLot,
        sourceLabel = sourceLabel,
        confirmedAtEpochMillis = confirmedAtEpochMillis,
        updatedAtEpochMillis = updatedAtEpochMillis,
    )
}
