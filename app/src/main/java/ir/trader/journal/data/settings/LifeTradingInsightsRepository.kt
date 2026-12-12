package ir.trader.journal.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.trader.journal.domain.model.DisciplineWeights
import ir.trader.journal.domain.model.WeeklyReviewDraft
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lifeTradingInsightsDataStore by preferencesDataStore(name = "life_trading_insights")
private val habitWeightKey = intPreferencesKey("weight_habit_adherence_v1")
private val planWeightKey = intPreferencesKey("weight_plan_adherence_v1")
private val checklistWeightKey = intPreferencesKey("weight_setup_checklist_v1")
private val weeklyReviewKey = stringSetPreferencesKey("weekly_reviews_v1")

/** Stores only local user-edited weights and reflection notes; no data is synchronized or uploaded. */
class LifeTradingInsightsRepository(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.lifeTradingInsightsDataStore)

    val weights: Flow<DisciplineWeights> = dataStore.data.map { preferences ->
        runCatching {
            DisciplineWeights(
                habitAdherence = preferences[habitWeightKey] ?: DEFAULT_WEIGHTS.habitAdherence,
                tradePlanAdherence = preferences[planWeightKey] ?: DEFAULT_WEIGHTS.tradePlanAdherence,
                setupChecklistCompletion = preferences[checklistWeightKey] ?: DEFAULT_WEIGHTS.setupChecklistCompletion,
            )
        }.getOrDefault(DEFAULT_WEIGHTS)
    }

    val weeklyReviews: Flow<List<WeeklyReviewDraft>> = dataStore.data.map { preferences ->
        decodeReviews(preferences[weeklyReviewKey].orEmpty())
    }

    suspend fun saveWeights(value: DisciplineWeights) {
        dataStore.edit { preferences ->
            preferences[habitWeightKey] = value.habitAdherence
            preferences[planWeightKey] = value.tradePlanAdherence
            preferences[checklistWeightKey] = value.setupChecklistCompletion
        }
    }

    suspend fun saveWeeklyReview(review: WeeklyReviewDraft) {
        dataStore.edit { preferences ->
            val current = decodeReviews(preferences[weeklyReviewKey].orEmpty())
                .associateBy { it.weekStartEpochDay }
                .toMutableMap()
            current[review.weekStartEpochDay] = review
            preferences[weeklyReviewKey] = current.values
                .sortedByDescending { it.weekStartEpochDay }
                .take(MAX_WEEKLY_REVIEWS)
                .map(::encodeReview)
                .toSet()
        }
    }

    suspend fun deleteWeeklyReview(weekStartEpochDay: Long) {
        dataStore.edit { preferences ->
            preferences[weeklyReviewKey] = decodeReviews(preferences[weeklyReviewKey].orEmpty())
                .filterNot { it.weekStartEpochDay == weekStartEpochDay }
                .map(::encodeReview)
                .toSet()
        }
    }

    private fun encodeReview(review: WeeklyReviewDraft): String = listOf(
        review.weekStartEpochDay.toString(),
        review.whatWorked,
        review.whatToImprove,
        review.nextWeekPlan,
        review.updatedAtEpochMillis.toString(),
    ).joinToString("|") { escape(it) }

    private fun decodeReviews(serialized: Set<String>): List<WeeklyReviewDraft> {
        if (serialized.size > MAX_WEEKLY_REVIEWS) {
            // Keep the most recent bounded entries when recovering an unexpectedly large local value.
            return serialized.asSequence()
                .take(MAX_WEEKLY_REVIEWS * 2)
                .mapNotNull(::decodeReview)
                .sortedByDescending { it.weekStartEpochDay }
                .take(MAX_WEEKLY_REVIEWS)
                .toList()
        }
        return serialized.mapNotNull(::decodeReview)
            .distinctBy { it.weekStartEpochDay }
            .sortedByDescending { it.weekStartEpochDay }
    }

    private fun decodeReview(encoded: String): WeeklyReviewDraft? {
        if (encoded.length > MAX_REVIEW_SERIALIZED_CHARS) return null
        return runCatching {
            val parts = encoded.split('|').map(::unescape)
            require(parts.size == 5)
            WeeklyReviewDraft(
                weekStartEpochDay = parts[0].toLong(),
                whatWorked = parts[1],
                whatToImprove = parts[2],
                nextWeekPlan = parts[3],
                updatedAtEpochMillis = parts[4].toLong(),
            )
        }.getOrNull()
    }

    private fun escape(value: String): String = value
        .replace("%", "%25")
        .replace("|", "%7C")
        .replace("\r", "%0D")
        .replace("\n", "%0A")

    private fun unescape(value: String): String = value
        .replace("%0A", "\n")
        .replace("%0D", "\r")
        .replace("%7C", "|")
        .replace("%25", "%")

    companion object {
        val DEFAULT_WEIGHTS = DisciplineWeights()
        const val MAX_WEEKLY_REVIEWS = 52
        private const val MAX_REVIEW_SERIALIZED_CHARS = 12_500
    }
}
