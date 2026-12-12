package ir.trader.journal.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import ir.trader.journal.domain.model.PropFirmRiskProfile
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PropFirmRiskProfilesRepositoryTest {
    @Test
    fun manualProfileRoundTripsThroughANewRepositoryWrapperAndEscapesUserText() = runBlocking {
        withRepository { repository ->
            val profile = PropFirmRiskProfile(
                id = "profile-1",
                name = "چالش | لندن %1",
                sourceLabel = "Rulebook | Section 4",
                currencyCode = "USD",
                accountAlias = "Monta | Primary",
                dailyDrawdownLimit = 100.25,
                weeklyDrawdownLimit = 250.5,
                overallDrawdownLimit = 500.75,
                maxTradesPerDay = 3,
                cooldownMinutes = 90,
                updatedAtEpochMillis = 100L,
            )

            repository.save(profile)
            val reopenedRepository = PropFirmRiskProfilesRepository(store)

            assertEquals(listOf(profile), reopenedRepository.profiles.first())
        }
    }

    @Test
    fun savingSameIdentityReplacesAndDeleteRemovesOnlySelectedProfile() = runBlocking {
        withRepository { repository ->
            val original = PropFirmRiskProfile(
                id = "same",
                name = "Original",
                sourceLabel = "Personal plan",
                maxTradesPerDay = 2,
            )
            val updated = original.copy(name = "Updated", updatedAtEpochMillis = 200L)
            val another = PropFirmRiskProfile(
                id = "another",
                name = "Keep",
                sourceLabel = "Demo policy",
                currencyCode = "EUR",
                dailyDrawdownLimit = 75.0,
            )

            repository.save(original)
            repository.save(another)
            repository.save(updated)

            assertEquals(2, repository.profiles.first().size)
            assertEquals("Updated", repository.profiles.first().first { it.id == "same" }.name)

            repository.delete("same")
            assertEquals(listOf(another), repository.profiles.first())
        }
    }

    @Test
    fun profileLimitRejectsOverflowWithoutChangingExistingProfiles() = runBlocking {
        withRepository { repository ->
            (1..PropFirmRiskProfile.MAX_PROFILES).forEach { index ->
                repository.save(
                    PropFirmRiskProfile(
                        id = "profile-$index",
                        name = "Profile $index",
                        sourceLabel = "Manual threshold",
                        maxTradesPerDay = index,
                        updatedAtEpochMillis = index.toLong(),
                    ),
                )
            }
            val before = repository.profiles.first()
            val rejected = runCatching {
                repository.save(
                    PropFirmRiskProfile(id = "overflow", name = "Overflow",
                        sourceLabel = "Manual threshold", maxTradesPerDay = 1),
                )
            }.isFailure

            assertTrue(rejected)
            assertEquals(PropFirmRiskProfile.MAX_PROFILES, before.size)
            assertEquals(before, repository.profiles.first())
        }
    }

    private suspend fun withRepository(block: suspend (PropFirmRiskProfilesRepository) -> Unit) {
        val directory = Files.createTempDirectory("prop-firm-risk-profiles").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "risk-profiles.preferences_pb") },
            )
            block(PropFirmRiskProfilesRepository(store))
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }
}
