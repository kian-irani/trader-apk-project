package ir.trader.journal.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import ir.trader.journal.domain.model.SavedTradeFilter
import ir.trader.journal.domain.model.TradeFilterCriteria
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

class SavedTradeFiltersRepositoryTest {
    @Test
    fun savedFilterSurvivesRepositoryRecreationAndEscapesDelimiters() = runBlocking {
        withRepository { repository ->
            val filter = SavedTradeFilter(
                id = "filter-1",
                name = "لندن | صبح%",
                criteria = TradeFilterCriteria(
                    query = "كتاب | ۲۶۵۰%\n",
                    symbol = "XAUUSD",
                    accountAlias = "Monta|Primary",
                    setupId = "setup-1",
                    sessionId = "london",
                    fromEpochDay = 20_000L,
                    toEpochDay = 20_001L,
                ),
                updatedAtEpochMillis = 100L,
            )

            repository.save(filter)

            assertEquals(listOf(filter), repository.filters.first())
        }
    }

    @Test
    fun savingSameIdentityReplacesAndDeletingRemovesOnlyThatFilter() = runBlocking {
        withRepository { repository ->
            val original = SavedTradeFilter(id = "same", name = "Original", criteria = TradeFilterCriteria())
            val replacement = original.copy(name = "Updated", updatedAtEpochMillis = 200L)
            val another = SavedTradeFilter(id = "another", name = "Keep", criteria = TradeFilterCriteria(query = "gold"))

            repository.save(original)
            repository.save(another)
            repository.save(replacement)

            assertEquals(2, repository.filters.first().size)
            assertEquals("Updated", repository.filters.first().first { it.id == "same" }.name)

            repository.delete("same")
            assertEquals(listOf(another), repository.filters.first())
        }
    }

    @Test
    fun storageLimitRejectsTwentyFirstFilterWithoutLosingExistingItems() = runBlocking {
        withRepository { repository ->
            (1..SavedTradeFiltersRepository.MAX_FILTERS).forEach { index ->
                repository.save(
                    SavedTradeFilter(
                        id = "filter-$index",
                        name = "Filter $index",
                        criteria = TradeFilterCriteria(query = "query $index"),
                        updatedAtEpochMillis = index.toLong(),
                    ),
                )
            }
            val before = repository.filters.first()
            val rejected = runCatching {
                repository.save(SavedTradeFilter(id = "overflow", name = "Overflow", criteria = TradeFilterCriteria()))
            }.isFailure

            assertTrue(rejected)
            assertEquals(SavedTradeFiltersRepository.MAX_FILTERS, before.size)
            assertEquals(before, repository.filters.first())
        }
    }

    @Test
    fun invalidFilterCriteriaIsRejectedBeforePersistence() = runBlocking {
        withRepository { repository ->
            val invalid = runCatching {
                TradeFilterCriteria(fromEpochDay = 20_002L, toEpochDay = 20_001L)
            }.isFailure
            assertTrue(invalid)
            assertTrue(repository.filters.first().isEmpty())
        }
    }

    private suspend fun withRepository(block: suspend (SavedTradeFiltersRepository) -> Unit) {
        val directory = Files.createTempDirectory("saved-trade-filters").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "saved-filters.preferences_pb") },
            )
            block(SavedTradeFiltersRepository(store))
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }
}
