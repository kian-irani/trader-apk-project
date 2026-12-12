package ir.trader.journal.domain.model

import java.time.DayOfWeek
import java.time.LocalDate

data class DisciplineWeights(
    val habitAdherence: Int = 40,
    val tradePlanAdherence: Int = 35,
    val setupChecklistCompletion: Int = 25,
) {
    init {
        require(habitAdherence in 0..100)
        require(tradePlanAdherence in 0..100)
        require(setupChecklistCompletion in 0..100)
        require(habitAdherence + tradePlanAdherence + setupChecklistCompletion == 100)
    }
}

data class WeeklyReviewDraft(
    val weekStartEpochDay: Long,
    val whatWorked: String = "",
    val whatToImprove: String = "",
    val nextWeekPlan: String = "",
    val updatedAtEpochMillis: Long = System.currentTimeMillis(),
) {
    init {
        require(weekStartEpochDay in MIN_EPOCH_DAY..MAX_EPOCH_DAY)
        require(LocalDate.ofEpochDay(weekStartEpochDay).dayOfWeek == DayOfWeek.SATURDAY)
        require(whatWorked.length <= MAX_NOTE_LENGTH)
        require(whatToImprove.length <= MAX_NOTE_LENGTH)
        require(nextWeekPlan.length <= MAX_NOTE_LENGTH)
        require(updatedAtEpochMillis > 0L)
    }

    companion object {
        const val MAX_NOTE_LENGTH = 1_200
        private const val MIN_EPOCH_DAY = -365_243_219_162L
        private const val MAX_EPOCH_DAY = 365_241_780_471L
    }
}
