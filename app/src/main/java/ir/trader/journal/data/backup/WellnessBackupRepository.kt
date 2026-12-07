package ir.trader.journal.data.backup

import androidx.room.withTransaction
import ir.trader.journal.data.local.*
import ir.trader.journal.domain.model.*
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

data class WellnessBackupSnapshot(
    val exportedAtEpochMillis: Long,
    val workoutPlans: List<WorkoutPlan>,
    val workoutSessions: List<WorkoutSession>,
    val exerciseSets: List<ExerciseSet>,
    val hydrationEntries: List<HydrationEntry>,
    val nutritionEntries: List<NutritionEntry>,
    val focusSessions: List<FocusSession>,
)

object WellnessBackupCodec {
    const val SCHEMA_VERSION = 1

    fun encode(snapshot: WellnessBackupSnapshot): String {
        validate(snapshot)
        return JSONObject()
            .put("schemaVersion", SCHEMA_VERSION)
            .put("exportedAtEpochMillis", snapshot.exportedAtEpochMillis)
            .put("workoutPlans", JSONArray().apply { snapshot.workoutPlans.forEach { put(it.toJson()) } })
            .put("workoutSessions", JSONArray().apply { snapshot.workoutSessions.forEach { put(it.toJson()) } })
            .put("exerciseSets", JSONArray().apply { snapshot.exerciseSets.forEach { put(it.toJson()) } })
            .put("hydrationEntries", JSONArray().apply { snapshot.hydrationEntries.forEach { put(it.toJson()) } })
            .put("nutritionEntries", JSONArray().apply { snapshot.nutritionEntries.forEach { put(it.toJson()) } })
            .put("focusSessions", JSONArray().apply { snapshot.focusSessions.forEach { put(it.toJson()) } })
            .toString()
    }

    fun decode(json: String): WellnessBackupSnapshot {
        require(json.isNotBlank()) { "Backup is empty" }
        val root = JSONObject(json)
        require(root.getInt("schemaVersion") == SCHEMA_VERSION) { "Unsupported wellness backup version" }
        return WellnessBackupSnapshot(
            exportedAtEpochMillis = root.getLong("exportedAtEpochMillis"),
            workoutPlans = root.getJSONArray("workoutPlans").objects().map { it.toWorkoutPlan() },
            workoutSessions = root.getJSONArray("workoutSessions").objects().map { it.toWorkoutSession() },
            exerciseSets = root.getJSONArray("exerciseSets").objects().map { it.toExerciseSet() },
            hydrationEntries = root.getJSONArray("hydrationEntries").objects().map { it.toHydrationEntry() },
            nutritionEntries = root.getJSONArray("nutritionEntries").objects().map { it.toNutritionEntry() },
            focusSessions = root.getJSONArray("focusSessions").objects().map { it.toFocusSession() },
        ).also(::validate)
    }

    private fun validate(snapshot: WellnessBackupSnapshot) {
        require(snapshot.exportedAtEpochMillis > 0)
        fun unique(ids: List<String>) = require(ids.size == ids.distinct().size) { "Duplicate IDs in wellness backup" }
        unique(snapshot.workoutPlans.map { it.id })
        unique(snapshot.workoutSessions.map { it.id })
        unique(snapshot.exerciseSets.map { it.id })
        unique(snapshot.hydrationEntries.map { it.id })
        unique(snapshot.nutritionEntries.map { it.id })
        unique(snapshot.focusSessions.map { it.id })
        val planIds = snapshot.workoutPlans.map { it.id }.toSet()
        val sessionIds = snapshot.workoutSessions.map { it.id }.toSet()
        require(snapshot.workoutSessions.all { it.planId == null || it.planId in planIds }) {
            "Workout session references a missing plan"
        }
        require(snapshot.exerciseSets.all { it.sessionId in sessionIds }) {
            "Exercise set references a missing session"
        }
    }

    private fun JSONArray.objects(): List<JSONObject> = buildList {
        for (index in 0 until length()) add(getJSONObject(index))
    }

    private fun JSONObject.nullableString(key: String): String? =
        if (isNull(key)) null else getString(key)

    private fun JSONObject.nullableLong(key: String): Long? =
        if (isNull(key)) null else getLong(key)

    private fun JSONObject.nullableInt(key: String): Int? =
        if (isNull(key)) null else getInt(key)

    private fun JSONObject.nullableDouble(key: String): Double? =
        if (isNull(key)) null else getDouble(key)

    private fun WorkoutPlan.toJson() = JSONObject()
        .put("id", id).put("title", title).put("description", description ?: JSONObject.NULL)
        .put("daysMask", daysMask).put("isActive", isActive).put("createdAtEpochMillis", createdAtEpochMillis)

    private fun WorkoutSession.toJson() = JSONObject()
        .put("id", id).put("planId", planId ?: JSONObject.NULL).put("title", title)
        .put("startedAtEpochMillis", startedAtEpochMillis).put("endedAtEpochMillis", endedAtEpochMillis ?: JSONObject.NULL)
        .put("notes", notes ?: JSONObject.NULL).put("createdAtEpochMillis", createdAtEpochMillis)

    private fun ExerciseSet.toJson() = JSONObject()
        .put("id", id).put("sessionId", sessionId).put("exerciseName", exerciseName).put("setNumber", setNumber)
        .put("repetitions", repetitions ?: JSONObject.NULL).put("weightKg", weightKg ?: JSONObject.NULL)
        .put("durationSeconds", durationSeconds ?: JSONObject.NULL).put("distanceMeters", distanceMeters ?: JSONObject.NULL)
        .put("notes", notes ?: JSONObject.NULL)

    private fun HydrationEntry.toJson() = JSONObject()
        .put("id", id).put("consumedAtEpochMillis", consumedAtEpochMillis).put("amountMl", amountMl)
        .put("beverageType", beverageType).put("notes", notes ?: JSONObject.NULL)

    private fun NutritionEntry.toJson() = JSONObject()
        .put("id", id).put("consumedAtEpochMillis", consumedAtEpochMillis).put("mealType", mealType)
        .put("description", description).put("caloriesKcal", caloriesKcal ?: JSONObject.NULL)
        .put("proteinGrams", proteinGrams ?: JSONObject.NULL).put("carbohydratesGrams", carbohydratesGrams ?: JSONObject.NULL)
        .put("fatGrams", fatGrams ?: JSONObject.NULL).put("notes", notes ?: JSONObject.NULL)

    private fun FocusSession.toJson() = JSONObject()
        .put("id", id).put("subject", subject).put("goal", goal ?: JSONObject.NULL)
        .put("startedAtEpochMillis", startedAtEpochMillis).put("endedAtEpochMillis", endedAtEpochMillis ?: JSONObject.NULL)
        .put("interruptionCount", interruptionCount).put("notes", notes ?: JSONObject.NULL)

    private fun JSONObject.toWorkoutPlan() = WorkoutPlan(
        id = getString("id"), title = getString("title"), description = nullableString("description"),
        daysMask = getInt("daysMask"), isActive = getBoolean("isActive"), createdAtEpochMillis = getLong("createdAtEpochMillis"),
    )

    private fun JSONObject.toWorkoutSession() = WorkoutSession(
        id = getString("id"), planId = nullableString("planId"), title = getString("title"),
        startedAtEpochMillis = getLong("startedAtEpochMillis"), endedAtEpochMillis = nullableLong("endedAtEpochMillis"),
        notes = nullableString("notes"), createdAtEpochMillis = getLong("createdAtEpochMillis"),
    )

    private fun JSONObject.toExerciseSet() = ExerciseSet(
        id = getString("id"), sessionId = getString("sessionId"), exerciseName = getString("exerciseName"),
        setNumber = getInt("setNumber"), repetitions = nullableInt("repetitions"), weightKg = nullableDouble("weightKg"),
        durationSeconds = nullableInt("durationSeconds"), distanceMeters = nullableDouble("distanceMeters"), notes = nullableString("notes"),
    )

    private fun JSONObject.toHydrationEntry() = HydrationEntry(
        id = getString("id"), consumedAtEpochMillis = getLong("consumedAtEpochMillis"),
        amountMl = getInt("amountMl"), beverageType = getString("beverageType"), notes = nullableString("notes"),
    )

    private fun JSONObject.toNutritionEntry() = NutritionEntry(
        id = getString("id"), consumedAtEpochMillis = getLong("consumedAtEpochMillis"),
        mealType = getString("mealType"), description = getString("description"),
        caloriesKcal = nullableDouble("caloriesKcal"), proteinGrams = nullableDouble("proteinGrams"),
        carbohydratesGrams = nullableDouble("carbohydratesGrams"), fatGrams = nullableDouble("fatGrams"),
        notes = nullableString("notes"),
    )

    private fun JSONObject.toFocusSession() = FocusSession(
        id = getString("id"), subject = getString("subject"), goal = nullableString("goal"),
        startedAtEpochMillis = getLong("startedAtEpochMillis"), endedAtEpochMillis = nullableLong("endedAtEpochMillis"),
        interruptionCount = getInt("interruptionCount"), notes = nullableString("notes"),
    )
}

class WellnessBackupRepository(private val database: TraderDatabase) {
    suspend fun exportJson(exportedAtEpochMillis: Long = System.currentTimeMillis()): String =
        database.withTransaction {
            val workoutDao = database.workoutDao()
            val plans = workoutDao.observePlans(includeInactive = true).first().map {
                WorkoutPlan(it.id, it.title, it.description, it.daysMask, it.isActive, it.createdAtEpochMillis)
            }
            val sessions = workoutDao.observeSessions(Long.MIN_VALUE, Long.MAX_VALUE).first().map {
                WorkoutSession(it.id, it.planId, it.title, it.startedAtEpochMillis, it.endedAtEpochMillis, it.notes, it.createdAtEpochMillis)
            }
            val sets = workoutDao.observeAllSets().first().map {
                ExerciseSet(it.id, it.sessionId, it.exerciseName, it.setNumber, it.repetitions, it.weightKg, it.durationSeconds, it.distanceMeters, it.notes)
            }
            val hydration = database.hydrationDao().observeEntries(Long.MIN_VALUE, Long.MAX_VALUE).first().map {
                HydrationEntry(it.id, it.consumedAtEpochMillis, it.amountMl, it.beverageType, it.notes)
            }
            val nutrition = database.nutritionDao().observeEntries(Long.MIN_VALUE, Long.MAX_VALUE).first().map {
                NutritionEntry(it.id, it.consumedAtEpochMillis, it.mealType, it.description, it.caloriesKcal, it.proteinGrams, it.carbohydratesGrams, it.fatGrams, it.notes)
            }
            val focus = database.focusSessionDao().observeSessions(Long.MIN_VALUE, Long.MAX_VALUE).first().map {
                FocusSession(it.id, it.subject, it.goal, it.startedAtEpochMillis, it.endedAtEpochMillis, it.interruptionCount, it.notes)
            }
            WellnessBackupCodec.encode(
                WellnessBackupSnapshot(exportedAtEpochMillis, plans, sessions, sets, hydration, nutrition, focus),
            )
        }

    suspend fun restoreJson(json: String) {
        val snapshot = WellnessBackupCodec.decode(json)
        database.withTransaction {
            val workout = database.workoutDao()
            workout.clearSets()
            workout.clearSessions()
            workout.clearPlans()
            database.hydrationDao().clearAll()
            database.nutritionDao().clearAll()
            database.focusSessionDao().clearAll()

            snapshot.workoutPlans.forEach { plan ->
                workout.upsertPlan(WorkoutPlanEntity(plan.id, plan.title, plan.description, plan.daysMask, plan.isActive, plan.createdAtEpochMillis))
            }
            snapshot.workoutSessions.forEach { session ->
                workout.upsertSession(WorkoutSessionEntity(session.id, session.planId, session.title, session.startedAtEpochMillis, session.endedAtEpochMillis, session.notes, session.createdAtEpochMillis))
            }
            snapshot.exerciseSets.forEach { set ->
                workout.upsertSet(ExerciseSetEntity(set.id, set.sessionId, set.exerciseName, set.setNumber, set.repetitions, set.weightKg, set.durationSeconds, set.distanceMeters, set.notes))
            }
            snapshot.hydrationEntries.forEach { entry ->
                database.hydrationDao().upsert(HydrationEntryEntity(entry.id, entry.consumedAtEpochMillis, entry.amountMl, entry.beverageType, entry.notes))
            }
            snapshot.nutritionEntries.forEach { entry ->
                database.nutritionDao().upsert(NutritionEntryEntity(entry.id, entry.consumedAtEpochMillis, entry.mealType, entry.description, entry.caloriesKcal, entry.proteinGrams, entry.carbohydratesGrams, entry.fatGrams, entry.notes))
            }
            snapshot.focusSessions.forEach { session ->
                database.focusSessionDao().upsert(FocusSessionEntity(session.id, session.subject, session.goal, session.startedAtEpochMillis, session.endedAtEpochMillis, session.interruptionCount, session.notes))
            }
        }
    }
}
