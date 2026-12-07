package ir.trader.journal.domain.model

import java.util.UUID

data class WorkoutPlan(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String? = null,
    /** Monday is bit 0; Sunday is bit 6. */
    val daysMask: Int = 127,
    val isActive: Boolean = true,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
) {
    init {
        require(id.isNotBlank() && title.isNotBlank())
        require(daysMask in 1..127 && createdAtEpochMillis > 0)
    }
}

data class WorkoutSession(
    val id: String = UUID.randomUUID().toString(),
    val planId: String? = null,
    val title: String,
    val startedAtEpochMillis: Long,
    val endedAtEpochMillis: Long? = null,
    val notes: String? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
) {
    val durationMinutes: Long?
        get() = endedAtEpochMillis?.let { (it - startedAtEpochMillis) / 60_000L }

    init {
        require(id.isNotBlank() && title.isNotBlank() && startedAtEpochMillis > 0)
        require(endedAtEpochMillis == null || endedAtEpochMillis >= startedAtEpochMillis)
        require(createdAtEpochMillis > 0)
    }
}

data class ExerciseSet(
    val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val exerciseName: String,
    val setNumber: Int,
    val repetitions: Int? = null,
    val weightKg: Double? = null,
    val durationSeconds: Int? = null,
    val distanceMeters: Double? = null,
    val notes: String? = null,
) {
    init {
        require(id.isNotBlank() && sessionId.isNotBlank() && exerciseName.isNotBlank())
        require(setNumber >= 1)
        require(repetitions == null || repetitions >= 1)
        require(weightKg == null || (weightKg.isFinite() && weightKg >= 0.0))
        require(durationSeconds == null || durationSeconds >= 1)
        require(distanceMeters == null || (distanceMeters.isFinite() && distanceMeters > 0.0))
        require(repetitions != null || durationSeconds != null || distanceMeters != null)
    }
}

data class HydrationEntry(
    val id: String = UUID.randomUUID().toString(),
    val consumedAtEpochMillis: Long,
    val amountMl: Int,
    val beverageType: String = "water",
    val notes: String? = null,
) {
    init {
        require(id.isNotBlank() && consumedAtEpochMillis > 0)
        require(amountMl in 1..10_000 && beverageType.isNotBlank())
    }
}

data class NutritionEntry(
    val id: String = UUID.randomUUID().toString(),
    val consumedAtEpochMillis: Long,
    val mealType: String,
    val description: String,
    val caloriesKcal: Double? = null,
    val proteinGrams: Double? = null,
    val carbohydratesGrams: Double? = null,
    val fatGrams: Double? = null,
    val notes: String? = null,
) {
    init {
        require(id.isNotBlank() && consumedAtEpochMillis > 0)
        require(mealType.isNotBlank() && description.isNotBlank())
        require(caloriesKcal == null || (caloriesKcal.isFinite() && caloriesKcal >= 0.0))
        require(proteinGrams == null || (proteinGrams.isFinite() && proteinGrams >= 0.0))
        require(carbohydratesGrams == null || (carbohydratesGrams.isFinite() && carbohydratesGrams >= 0.0))
        require(fatGrams == null || (fatGrams.isFinite() && fatGrams >= 0.0))
    }
}

data class FocusSession(
    val id: String = UUID.randomUUID().toString(),
    val subject: String,
    val goal: String? = null,
    val startedAtEpochMillis: Long,
    val endedAtEpochMillis: Long? = null,
    val interruptionCount: Int = 0,
    val notes: String? = null,
) {
    val durationMinutes: Long?
        get() = endedAtEpochMillis?.let { (it - startedAtEpochMillis) / 60_000L }

    init {
        require(id.isNotBlank() && subject.isNotBlank() && startedAtEpochMillis > 0)
        require(endedAtEpochMillis == null || endedAtEpochMillis >= startedAtEpochMillis)
        require(interruptionCount >= 0)
    }
}
