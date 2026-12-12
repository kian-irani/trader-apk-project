package ir.trader.journal.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import ir.trader.journal.domain.model.DisciplineWeights
import ir.trader.journal.domain.model.WeeklyReviewDraft
import java.io.File
import java.nio.file.Files
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LifeTradingInsightsRepositoryTest {
    @Test
    fun weightsDefaultToDocumentedValuesAndSurviveRepositoryRecreation() = runBlocking {
        withRepository { repository, store ->
            assertEquals(DisciplineWeights(40, 35, 25), repository.weights.first())
            val selected = DisciplineWeights(25, 50, 25)
            repository.saveWeights(selected)
            assertEquals(selected, LifeTradingInsightsRepository(store).weights.first())
        }
    }

    @Test
    fun weeklyReviewDraftEscapesDelimitersAndReplacesOnlyTheSameWeek() = runBlocking {
        withRepository { repository, store ->
            val review = WeeklyReviewDraft(
                weekStartEpochDay = LocalDate.of(2026, 1, 10).toEpochDay(),
                whatWorked = "بردها | تمرکز %\nخواب",
                whatToImprove = "ورود دیرهنگام",
                nextWeekPlan = "حد ضرر را حفظ کن",
                updatedAtEpochMillis = 100L,
            )
            repository.saveWeeklyReview(review)
            repository.saveWeeklyReview(review.copy(whatWorked = "نسخه جدید", updatedAtEpochMillis = 200L))
            val anotherWeek = review.copy(weekStartEpochDay = LocalDate.of(2026, 1, 17).toEpochDay(), whatWorked = "هفته دوم")

            repository.saveWeeklyReview(anotherWeek)

            val reopened = LifeTradingInsightsRepository(store).weeklyReviews.first()
            assertEquals(2, reopened.size)
            assertEquals("نسخه جدید", reopened.single { it.weekStartEpochDay == LocalDate.of(2026, 1, 10).toEpochDay() }.whatWorked)
            assertEquals("هفته دوم", reopened.first().whatWorked)
            assertEquals("ورود دیرهنگام", reopened.single { it.weekStartEpochDay == LocalDate.of(2026, 1, 10).toEpochDay() }.whatToImprove)
        }
    }

    @Test
    fun deletingReviewRemovesOnlySelectedWeek() = runBlocking {
        withRepository { repository ->
            repository.saveWeeklyReview(WeeklyReviewDraft(LocalDate.of(2026, 1, 10).toEpochDay(), whatWorked = "one"))
            repository.saveWeeklyReview(WeeklyReviewDraft(LocalDate.of(2026, 1, 17).toEpochDay(), whatWorked = "two"))

            repository.deleteWeeklyReview(LocalDate.of(2026, 1, 10).toEpochDay())

            assertEquals(listOf(LocalDate.of(2026, 1, 17).toEpochDay()), repository.weeklyReviews.first().map { it.weekStartEpochDay })
        }
    }

    @Test
    fun invalidWeightsAndOversizedReviewTextAreRejected() {
        assertTrue(runCatching { DisciplineWeights(25, 25, 25) }.isFailure)
        assertTrue(
            runCatching {
                WeeklyReviewDraft(LocalDate.of(2026, 1, 10).toEpochDay(), whatWorked = "x".repeat(1_201))
            }.isFailure,
        )
    }

    private suspend fun withRepository(
        block: suspend (LifeTradingInsightsRepository, androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>) -> Unit,
    ) {
        val directory = Files.createTempDirectory("life-trading-insights").toFile()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { File(directory, "life-trading-insights.preferences_pb") },
            )
            block(LifeTradingInsightsRepository(store), store)
        } finally {
            scope.cancel()
            directory.deleteRecursively()
        }
    }
}
