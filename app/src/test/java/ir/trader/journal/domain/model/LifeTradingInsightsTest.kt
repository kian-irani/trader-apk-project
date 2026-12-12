package ir.trader.journal.domain.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LifeTradingInsightsTest {
    @Test
    fun reviewWeekKeyMustStartOnSaturday() {
        val saturday = LocalDate.of(2026, 1, 10).toEpochDay()
        val sunday = LocalDate.of(2026, 1, 11).toEpochDay()

        assertEquals(
            saturday,
            WeeklyReviewDraft(saturday, updatedAtEpochMillis = 1L).weekStartEpochDay,
        )
        assertTrue(
            runCatching {
                WeeklyReviewDraft(sunday, updatedAtEpochMillis = 1L)
            }.isFailure,
        )
    }

    @Test
    fun reviewFieldsAreBoundedAndWeightsAlwaysSumToOneHundred() {
        assertTrue(runCatching { DisciplineWeights(40, 35, 25) }.isSuccess)
        assertTrue(runCatching { DisciplineWeights(40, 30, 20) }.isFailure)
        assertTrue(
            runCatching {
                WeeklyReviewDraft(
                    weekStartEpochDay = LocalDate.of(2026, 1, 10).toEpochDay(),
                    whatToImprove = "x".repeat(WeeklyReviewDraft.MAX_NOTE_LENGTH + 1),
                    updatedAtEpochMillis = 1L,
                )
            }.isFailure,
        )
    }
}
