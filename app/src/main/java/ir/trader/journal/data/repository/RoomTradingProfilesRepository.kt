package ir.trader.journal.data.repository

import ir.trader.journal.data.local.TradingAccountProfileDao
import ir.trader.journal.data.local.TradingAccountProfileEntity
import ir.trader.journal.data.local.TradingInstrumentProfileDao
import ir.trader.journal.data.local.TradingInstrumentProfileEntity
import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradingProfileValidator
import ir.trader.journal.domain.repository.TradingProfilesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTradingProfilesRepository(
    private val accountDao: TradingAccountProfileDao,
    private val instrumentDao: TradingInstrumentProfileDao,
) : TradingProfilesRepository {
    override fun observeAccounts(includeArchived: Boolean): Flow<List<TradingAccountProfile>> =
        accountDao.observeAll(includeArchived).map { rows -> rows.map(TradingAccountProfileEntity::toDomain) }

    override fun observeInstruments(includeArchived: Boolean): Flow<List<TradingInstrumentProfile>> =
        instrumentDao.observeAll(includeArchived).map { rows -> rows.map(TradingInstrumentProfileEntity::toDomain) }

    override suspend fun saveAccount(profile: TradingAccountProfile) {
        if (profile.isConfirmed) {
            require(!profile.isArchived && TradingProfileValidator.account(profile) == null) {
                "An account profile must be complete and active before confirmation"
            }
        }
        val previous = accountDao.getById(profile.id)
        require(previous == null || previous.createdAtEpochMillis == profile.createdAtEpochMillis) {
            "Account profile creation timestamp is immutable"
        }
        accountDao.upsert(profile.toEntity())
    }

    override suspend fun archiveAccount(profileId: String) {
        require(profileId.isNotBlank())
        val existing = accountDao.getById(profileId) ?: return
        if (existing.archivedAtEpochMillis != null) return
        val now = System.currentTimeMillis().coerceAtLeast(existing.updatedAtEpochMillis)
        check(accountDao.archive(profileId, now, now) == 1) { "Account profile could not be archived" }
    }

    override suspend fun saveInstrument(profile: TradingInstrumentProfile) {
        if (profile.isConfirmed) {
            require(!profile.isArchived && TradingProfileValidator.instrument(profile) == null) {
                "An instrument profile must be complete and active before confirmation"
            }
        }
        val previous = instrumentDao.getById(profile.id)
        require(previous == null || previous.createdAtEpochMillis == profile.createdAtEpochMillis) {
            "Instrument profile creation timestamp is immutable"
        }
        instrumentDao.upsert(profile.toEntity())
    }

    override suspend fun archiveInstrument(profileId: String) {
        require(profileId.isNotBlank())
        val existing = instrumentDao.getById(profileId) ?: return
        if (existing.archivedAtEpochMillis != null) return
        val now = System.currentTimeMillis().coerceAtLeast(existing.updatedAtEpochMillis)
        check(instrumentDao.archive(profileId, now, now) == 1) { "Instrument profile could not be archived" }
    }
}

private fun TradingAccountProfile.toEntity() = TradingAccountProfileEntity(
    id = id,
    name = name,
    currencyCode = currencyCode,
    balance = balance,
    equity = equity,
    riskBasis = riskBasis?.name,
    riskPercent = riskPercent,
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    archivedAtEpochMillis = archivedAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

private fun TradingAccountProfileEntity.toDomain() = TradingAccountProfile(
    id = id,
    name = name,
    currencyCode = currencyCode,
    balance = balance,
    equity = equity,
    riskBasis = riskBasis?.let(AccountRiskBasis::valueOf),
    riskPercent = riskPercent,
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    archivedAtEpochMillis = archivedAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

private fun TradingInstrumentProfile.toEntity() = TradingInstrumentProfileEntity(
    id = id,
    symbol = symbol,
    contractSize = contractSize,
    tickSize = tickSize,
    tickValuePerLot = tickValuePerLot,
    tickValueCurrencyCode = tickValueCurrencyCode,
    minimumVolume = minimumVolume,
    maximumVolume = maximumVolume,
    volumeStep = volumeStep,
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    archivedAtEpochMillis = archivedAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

private fun TradingInstrumentProfileEntity.toDomain() = TradingInstrumentProfile(
    id = id,
    symbol = symbol,
    contractSize = contractSize,
    tickSize = tickSize,
    tickValuePerLot = tickValuePerLot,
    tickValueCurrencyCode = tickValueCurrencyCode,
    minimumVolume = minimumVolume,
    maximumVolume = maximumVolume,
    volumeStep = volumeStep,
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    archivedAtEpochMillis = archivedAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)
