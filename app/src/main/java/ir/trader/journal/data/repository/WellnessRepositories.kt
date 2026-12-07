package ir.trader.journal.data.repository

import ir.trader.journal.data.local.*
import ir.trader.journal.domain.model.*
import ir.trader.journal.domain.repository.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomWorkoutRepository(private val dao: WorkoutDao) : WorkoutRepository {
    override fun observePlans(includeInactive: Boolean): Flow<List<WorkoutPlan>> =
        dao.observePlans(includeInactive).map { rows -> rows.map {
            WorkoutPlan(it.id, it.title, it.description, it.daysMask, it.isActive, it.createdAtEpochMillis)
        } }

    override fun observeSessions(startEpochMillis: Long, endEpochMillis: Long): Flow<List<WorkoutSession>> =
        dao.observeSessions(startEpochMillis, endEpochMillis).map { rows -> rows.map {
            WorkoutSession(it.id, it.planId, it.title, it.startedAtEpochMillis, it.endedAtEpochMillis, it.notes, it.createdAtEpochMillis)
        } }

    override fun observeSets(sessionId: String): Flow<List<ExerciseSet>> =
        dao.observeSets(sessionId).map { rows -> rows.map {
            ExerciseSet(it.id, it.sessionId, it.exerciseName, it.setNumber, it.repetitions, it.weightKg, it.durationSeconds, it.distanceMeters, it.notes)
        } }

    override fun observeAllSets(): Flow<List<ExerciseSet>> =
        dao.observeAllSets().map { rows -> rows.map {
            ExerciseSet(it.id, it.sessionId, it.exerciseName, it.setNumber, it.repetitions, it.weightKg, it.durationSeconds, it.distanceMeters, it.notes)
        } }

    override suspend fun savePlan(plan: WorkoutPlan) {
        dao.upsertPlan(WorkoutPlanEntity(plan.id, plan.title, plan.description, plan.daysMask, plan.isActive, plan.createdAtEpochMillis))
    }

    override suspend fun saveSession(session: WorkoutSession) {
        dao.upsertSession(WorkoutSessionEntity(session.id, session.planId, session.title, session.startedAtEpochMillis, session.endedAtEpochMillis, session.notes, session.createdAtEpochMillis))
    }

    override suspend fun saveSet(set: ExerciseSet) {
        dao.upsertSet(ExerciseSetEntity(set.id, set.sessionId, set.exerciseName, set.setNumber, set.repetitions, set.weightKg, set.durationSeconds, set.distanceMeters, set.notes))
    }

    override suspend fun deletePlan(planId: String) { require(planId.isNotBlank()); dao.deletePlan(planId) }
    override suspend fun deleteSession(sessionId: String) { require(sessionId.isNotBlank()); dao.deleteSession(sessionId) }
    override suspend fun deleteSet(setId: String) { require(setId.isNotBlank()); dao.deleteSet(setId) }
}

class RoomHydrationRepository(private val dao: HydrationDao) : HydrationRepository {
    override fun observeEntries(startEpochMillis: Long, endEpochMillis: Long): Flow<List<HydrationEntry>> =
        dao.observeEntries(startEpochMillis, endEpochMillis).map { rows -> rows.map {
            HydrationEntry(it.id, it.consumedAtEpochMillis, it.amountMl, it.beverageType, it.notes)
        } }

    override suspend fun saveEntry(entry: HydrationEntry) {
        dao.upsert(HydrationEntryEntity(entry.id, entry.consumedAtEpochMillis, entry.amountMl, entry.beverageType, entry.notes))
    }

    override suspend fun deleteEntry(entryId: String) { require(entryId.isNotBlank()); dao.delete(entryId) }
}

class RoomNutritionRepository(private val dao: NutritionDao) : NutritionRepository {
    override fun observeEntries(startEpochMillis: Long, endEpochMillis: Long): Flow<List<NutritionEntry>> =
        dao.observeEntries(startEpochMillis, endEpochMillis).map { rows -> rows.map {
            NutritionEntry(it.id, it.consumedAtEpochMillis, it.mealType, it.description, it.caloriesKcal, it.proteinGrams, it.carbohydratesGrams, it.fatGrams, it.notes)
        } }

    override suspend fun saveEntry(entry: NutritionEntry) {
        dao.upsert(NutritionEntryEntity(entry.id, entry.consumedAtEpochMillis, entry.mealType, entry.description, entry.caloriesKcal, entry.proteinGrams, entry.carbohydratesGrams, entry.fatGrams, entry.notes))
    }

    override suspend fun deleteEntry(entryId: String) { require(entryId.isNotBlank()); dao.delete(entryId) }
}

class RoomFocusRepository(private val dao: FocusSessionDao) : FocusRepository {
    override fun observeSessions(startEpochMillis: Long, endEpochMillis: Long): Flow<List<FocusSession>> =
        dao.observeSessions(startEpochMillis, endEpochMillis).map { rows -> rows.map {
            FocusSession(it.id, it.subject, it.goal, it.startedAtEpochMillis, it.endedAtEpochMillis, it.interruptionCount, it.notes)
        } }

    override suspend fun saveSession(session: FocusSession) {
        dao.upsert(FocusSessionEntity(session.id, session.subject, session.goal, session.startedAtEpochMillis, session.endedAtEpochMillis, session.interruptionCount, session.notes))
    }

    override suspend fun deleteSession(sessionId: String) { require(sessionId.isNotBlank()); dao.delete(sessionId) }
}
