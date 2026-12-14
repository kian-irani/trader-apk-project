package ir.trader.journal.data.repository

import androidx.room.withTransaction
import ir.trader.journal.data.local.TradingAccountProfileDao
import ir.trader.journal.data.local.TradingAccountProfileEntity
import ir.trader.journal.data.local.TradingInstrumentProfileDao
import ir.trader.journal.data.local.TradingInstrumentProfileEntity
import ir.trader.journal.data.local.TraderDatabase
import ir.trader.journal.domain.model.AccountRiskBasis
import ir.trader.journal.domain.model.TradingAccountProfile
import ir.trader.journal.domain.model.TradingInstrumentProfile
import ir.trader.journal.domain.model.TradingProfileProvenance
import ir.trader.journal.domain.model.TradingProfileValidator
import ir.trader.journal.domain.repository.TradingProfilesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomTradingProfilesRepository(
    private val database: TraderDatabase,
) : TradingProfilesRepository {
    private val accounts: TradingAccountProfileDao = database.tradingAccountProfileDao()
    private val instruments: TradingInstrumentProfileDao = database.tradingInstrumentProfileDao()

    override fun observeAccounts(includeArchived: Boolean): Flow<List<TradingAccountProfile>> =
        accounts.observeAll(includeArchived).map { rows -> rows.map { it.toTradingAccountProfile() } }

    override fun observeInstruments(includeArchived: Boolean): Flow<List<TradingInstrumentProfile>> =
        instruments.observeAll(includeArchived).map { rows -> rows.map { it.toTradingInstrumentProfile() } }

    override suspend fun saveAccount(profile: TradingAccountProfile) {
        database.withTransaction {
            val existing = accounts.getById(profile.id)
            require(profile.archivedAtEpochMillis == null && existing?.archivedAtEpochMillis == null) {
                "Archived account profiles cannot be edited or unarchived"
            }
            require(existing == null || existing.createdAtEpochMillis == profile.createdAtEpochMillis) {
                "Account profile creation time is immutable"
            }
            if (profile.isConfirmed) {
                require(TradingProfileValidator.account(profile) == null) {
                    "An account profile can only be confirmed when its selected risk capital and risk percentage are complete"
                }
            }
            val updatedAt = maxOf(profile.updatedAtEpochMillis, existing?.updatedAtEpochMillis ?: profile.createdAtEpochMillis)
            accounts.upsert(profile.toEntity(updatedAt))
        }
    }

    override suspend fun archiveAccount(profileId: String, archivedAtEpochMillis: Long): Boolean {
        require(profileId.isNotBlank() && archivedAtEpochMillis > 0L)
        return database.withTransaction {
            val existing = accounts.getById(profileId) ?: return@withTransaction false
            if (existing.archivedAtEpochMillis != null) return@withTransaction false
            val archivedAt = maxOf(archivedAtEpochMillis, existing.createdAtEpochMillis, existing.updatedAtEpochMillis)
            accounts.archive(profileId, archivedAt, archivedAt) == 1
        }
    }

    override suspend fun saveInstrument(profile: TradingInstrumentProfile) {
        database.withTransaction {
            val existing = instruments.getById(profile.id)
            require(profile.archivedAtEpochMillis == null && existing?.archivedAtEpochMillis == null) {
                "Archived instrument profiles cannot be edited or unarchived"
            }
            require(existing == null || existing.createdAtEpochMillis == profile.createdAtEpochMillis) {
                "Instrument profile creation time is immutable"
            }
            if (profile.isConfirmed) {
                require(TradingProfileValidator.instrument(profile) == null) {
                    "An instrument profile can only be confirmed when contract, tick, currency and volume metadata are complete"
                }
            }
            val updatedAt = maxOf(profile.updatedAtEpochMillis, existing?.updatedAtEpochMillis ?: profile.createdAtEpochMillis)
            instruments.upsert(profile.toEntity(updatedAt))
        }
    }

    override suspend fun archiveInstrument(profileId: String, archivedAtEpochMillis: Long): Boolean {
        require(profileId.isNotBlank() && archivedAtEpochMillis > 0L)
        return database.withTransaction {
            val existing = instruments.getById(profileId) ?: return@withTransaction false
            if (existing.archivedAtEpochMillis != null) return@withTransaction false
            val archivedAt = maxOf(archivedAtEpochMillis, existing.createdAtEpochMillis, existing.updatedAtEpochMillis)
            instruments.archive(profileId, archivedAt, archivedAt) == 1
        }
    }
}

internal fun TradingAccountProfileEntity.toTradingAccountProfile() = TradingAccountProfile(
    id = id,
    name = name,
    currencyCode = currencyCode,
    balance = balance,
    equity = equity,
    riskBasis = riskBasis?.let(AccountRiskBasis::valueOf),
    riskPercent = riskPercent,
    provenance = TradingProfileProvenance.valueOf(provenance),
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    archivedAtEpochMillis = archivedAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

internal fun TradingInstrumentProfileEntity.toTradingInstrumentProfile() = TradingInstrumentProfile(
    id = id,
    symbol = symbol,
    contractSize = contractSize,
    tickSize = tickSize,
    tickValuePerLot = tickValuePerLot,
    tickValueCurrencyCode = tickValueCurrencyCode,
    minimumVolume = minimumVolume,
    maximumVolume = maximumVolume,
    volumeStep = volumeStep,
    provenance = TradingProfileProvenance.valueOf(provenance),
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    archivedAtEpochMillis = archivedAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

private fun TradingAccountProfile.toEntity(updatedAtEpochMillis: Long) = TradingAccountProfileEntity(
    id = id,
    name = name,
    currencyCode = currencyCode,
    balance = balance,
    equity = equity,
    riskBasis = riskBasis?.name,
    riskPercent = riskPercent,
    provenance = provenance.name,
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    archivedAtEpochMillis = null,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)

private fun TradingInstrumentProfile.toEntity(updatedAtEpochMillis: Long) = TradingInstrumentProfileEntity(
    id = id,
    symbol = symbol,
    contractSize = contractSize,
    tickSize = tickSize,
    tickValuePerLot = tickValuePerLot,
    tickValueCurrencyCode = tickValueCurrencyCode,
    minimumVolume = minimumVolume,
    maximumVolume = maximumVolume,
    volumeStep = volumeStep,
    provenance = provenance.name,
    confirmedAtEpochMillis = confirmedAtEpochMillis,
    archivedAtEpochMillis = null,
    createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis,
)
