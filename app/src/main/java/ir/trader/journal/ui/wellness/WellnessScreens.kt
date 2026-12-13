package ir.trader.journal.ui.wellness

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import androidx.compose.ui.unit.dp
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.components.TraderErrorState
import ir.trader.journal.ui.components.TraderStatusChip
import ir.trader.journal.ui.components.TraderStatusTone
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.ExerciseSet
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.NutritionEntry
import ir.trader.journal.domain.model.WorkoutPlan
import ir.trader.journal.domain.model.WorkoutSession
import ir.trader.journal.ui.util.DateFormatter
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class WellnessTab { WORKOUT, HYDRATION, NUTRITION, FOCUS }

@Composable
private fun wellnessTabTitle(tab: WellnessTab): String = when (tab) {
    WellnessTab.WORKOUT -> stringResource(R.string.wellness_tab_workout)
    WellnessTab.HYDRATION -> stringResource(R.string.wellness_tab_hydration)
    WellnessTab.NUTRITION -> stringResource(R.string.wellness_tab_nutrition)
    WellnessTab.FOCUS -> stringResource(R.string.wellness_tab_focus)
}

@Composable
fun WellnessScreen(
    workoutPlans: List<WorkoutPlan>,
    workoutSessions: List<WorkoutSession>,
    exerciseSets: List<ExerciseSet>,
    hydrationEntries: List<HydrationEntry>,
    nutritionEntries: List<NutritionEntry>,
    focusSessions: List<FocusSession>,
    timezoneId: String,
    isLoading: Boolean = false,
    onSaveWorkoutPlan: suspend (WorkoutPlan) -> Unit,
    onDeleteWorkoutPlan: suspend (String) -> Unit,
    onSaveWorkoutSession: suspend (WorkoutSession) -> Unit,
    onDeleteWorkoutSession: suspend (String) -> Unit,
    onSaveExerciseSet: suspend (ExerciseSet) -> Unit,
    onDeleteExerciseSet: suspend (String) -> Unit,
    onSaveHydration: suspend (HydrationEntry) -> Unit,
    onDeleteHydration: suspend (String) -> Unit,
    onSaveNutrition: suspend (NutritionEntry) -> Unit,
    onDeleteNutrition: suspend (String) -> Unit,
    onSaveFocusSession: suspend (FocusSession) -> Unit,
    onDeleteFocusSession: suspend (String) -> Unit,
    enabledModules: Set<String> = AppModuleRegistry.ids,
) {
    val visibleTabs = WellnessTab.entries.filter { option ->
        when (option) {
            WellnessTab.WORKOUT, WellnessTab.HYDRATION, WellnessTab.NUTRITION -> "fitness" in enabledModules
            WellnessTab.FOCUS -> "study" in enabledModules
        }
    }
    var tab by remember(enabledModules) {
        mutableStateOf(visibleTabs.firstOrNull() ?: WellnessTab.WORKOUT)
    }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val zone = remember(timezoneId) { ZoneId.of(timezoneId) }
    val saveError = stringResource(R.string.wellness_save_error)
    val today = remember(zone) { LocalDate.now(zone) }

    fun perform(action: suspend () -> Unit) {
        scope.launch {
            try {
                action()
                error = null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = saveError
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        TraderSectionHeader(title = stringResource(R.string.wellness_header_title), subtitle = stringResource(R.string.wellness_header_subtitle))
        if (visibleTabs.isNotEmpty()) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                visibleTabs.forEach { option ->
                    FilterChip(
                        selected = tab == option,
                        onClick = { tab = option },
                        modifier = Modifier.testTag("wellness_tab_" + option.name.lowercase()),
                        label = { Text(wellnessTabTitle(option)) },
                    )
                }
            }
        }
        error?.let { TraderErrorState(it, testTag = "wellness_error") }
        TraderStateHost(
            state = when {
                visibleTabs.isEmpty() -> TraderScreenState.Disabled(
                    stringResource(R.string.wellness_disabled_title),
                    stringResource(R.string.wellness_disabled_description),
                    "wellness_disabled_state",
                )
                isLoading -> TraderScreenState.Loading(stringResource(R.string.wellness_loading), "wellness_loading")
                else -> TraderScreenState.Success
            },
        ) {
            when (tab) {
                WellnessTab.WORKOUT -> WorkoutSection(
                    plans = workoutPlans,
                    sessions = workoutSessions,
                    sets = exerciseSets,
                    zone = zone,
                    onSavePlan = { perform { onSaveWorkoutPlan(it) } },
                    onDeletePlan = { perform { onDeleteWorkoutPlan(it) } },
                    onSaveSession = { perform { onSaveWorkoutSession(it) } },
                    onDeleteSession = { perform { onDeleteWorkoutSession(it) } },
                    onSaveSet = { perform { onSaveExerciseSet(it) } },
                    onDeleteSet = { perform { onDeleteExerciseSet(it) } },
                )
                WellnessTab.HYDRATION -> HydrationSection(
                    entries = hydrationEntries,
                    today = today,
                    zone = zone,
                    onSave = { perform { onSaveHydration(it) } },
                    onDelete = { perform { onDeleteHydration(it) } },
                )
                WellnessTab.NUTRITION -> NutritionSection(
                    entries = nutritionEntries,
                    zone = zone,
                    onSave = { perform { onSaveNutrition(it) } },
                    onDelete = { perform { onDeleteNutrition(it) } },
                )
                WellnessTab.FOCUS -> FocusSection(
                    sessions = focusSessions,
                    zone = zone,
                    onSave = { perform { onSaveFocusSession(it) } },
                    onDelete = { perform { onDeleteFocusSession(it) } },
                )
            }
        }
    }
}

@Composable
private fun WorkoutSection(
    plans: List<WorkoutPlan>,
    sessions: List<WorkoutSession>,
    sets: List<ExerciseSet>,
    zone: ZoneId,
    onSavePlan: (WorkoutPlan) -> Unit,
    onDeletePlan: (String) -> Unit,
    onSaveSession: (WorkoutSession) -> Unit,
    onDeleteSession: (String) -> Unit,
    onSaveSet: (ExerciseSet) -> Unit,
    onDeleteSet: (String) -> Unit,
) {
    val freeWorkoutTitle = stringResource(R.string.workout_free_title)
    val workoutPlanNameRequired = stringResource(R.string.workout_plan_name_required)
    val workoutDaysRequired = stringResource(R.string.workout_days_required)
    val invalidWorkoutSet = stringResource(R.string.workout_set_invalid)

    var pendingDelete by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showPlanEditor by remember { mutableStateOf(false) }
    var editingPlan by remember { mutableStateOf<WorkoutPlan?>(null) }
    var showSetEditor by remember { mutableStateOf(false) }
    var planTitle by remember { mutableStateOf("") }
    var planDescription by remember { mutableStateOf("") }
    var daysMask by remember { mutableStateOf(127) }
    var exerciseName by remember { mutableStateOf("") }
    var repetitions by remember { mutableStateOf("8") }
    var weight by remember { mutableStateOf("") }
    var editorError by remember { mutableStateOf<String?>(null) }
    val activePlan = plans.firstOrNull { it.isActive }
    val activeSession = sessions.firstOrNull { it.endedAtEpochMillis == null }

    Text(stringResource(R.string.workout_plans_title), style = MaterialTheme.typography.titleLarge)
    if (plans.isEmpty()) TraderEmptyState(stringResource(R.string.workout_empty_title), stringResource(R.string.workout_empty_description), Modifier.testTag("wellness_workout_empty"))
    plans.forEach { plan ->
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(plan.title, style = MaterialTheme.typography.titleMedium)
                plan.description?.let { Text(it) }
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TextButton(onClick = {
                        editingPlan = plan
                        planTitle = plan.title
                        planDescription = plan.description.orEmpty()
                        daysMask = plan.daysMask
                        showPlanEditor = true
                    }) { Text(stringResource(R.string.common_edit)) }
                    TextButton(onClick = { onSavePlan(plan.copy(isActive = !plan.isActive)) }) {
                        Text(stringResource(if (plan.isActive) R.string.common_disable else R.string.common_enable))
                    }
                    TextButton(onClick = { pendingDelete = "plan" to plan.id }, modifier = Modifier.testTag("workout_delete_plan")) { Text(stringResource(R.string.common_delete)) }
                }
            }
        }
    }
    Button(onClick = { editingPlan = null; planTitle = ""; planDescription = ""; daysMask = 127; showPlanEditor = true }, modifier = Modifier.fillMaxWidth().testTag("workout_add_plan")) {
        Text(stringResource(R.string.workout_add_plan))
    }

    Text(stringResource(R.string.workout_sessions_title), style = MaterialTheme.typography.titleLarge)
    if (activeSession == null) {
        Button(
            onClick = {
                val now = System.currentTimeMillis()
                onSaveSession(
                    WorkoutSession(
                        planId = activePlan?.id,
                        title = activePlan?.title ?: freeWorkoutTitle,
                        startedAtEpochMillis = now,
                        createdAtEpochMillis = now,
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth().testTag("workout_start_session"),
        ) { Text(stringResource(R.string.workout_start_session)) }
    } else {
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                Text(stringResource(R.string.workout_active_session, activeSession.title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.wellness_started_at, DateFormatter.dateTime(activeSession.startedAtEpochMillis, zone.id)))
                Button(
                    onClick = { onSaveSession(activeSession.copy(endedAtEpochMillis = System.currentTimeMillis())) },
                    modifier = Modifier.fillMaxWidth().testTag("workout_finish_session"),
                ) { Text(stringResource(R.string.common_finish)) }
                Button(onClick = { showSetEditor = true }, modifier = Modifier.fillMaxWidth().testTag("workout_add_set")) {
                    Text(stringResource(R.string.workout_add_exercise_set))
                }
                sets.filter { it.sessionId == activeSession.id }.forEach { set ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(
                            R.string.workout_set_summary,
                            set.exerciseName,
                            set.setNumber,
                            set.repetitions?.toString() ?: stringResource(R.string.common_not_recorded),
                            set.weightKg?.let { stringResource(R.string.workout_weight_kg, it.toString()) }
                                ?: stringResource(R.string.workout_weight_not_recorded),
                        ))
                        TextButton(onClick = { pendingDelete = "set" to set.id }, modifier = Modifier.testTag("workout_delete_set")) {
                            Text(stringResource(R.string.common_delete))
                        }
                    }
                }
                TextButton(onClick = { pendingDelete = "session" to activeSession.id }, modifier = Modifier.testTag("workout_delete_session")) {
                    Text(stringResource(R.string.workout_delete_active_session))
                }
            }
        }
    }
    sessions.filter { it.endedAtEpochMillis != null }.forEach { session ->
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(session.title, style = MaterialTheme.typography.titleMedium)
                Text("${DateFormatter.dateTime(session.startedAtEpochMillis, zone.id)} • ${DateFormatter.durationMinutes(session.durationMinutes ?: 0)}")
                val sessionSets = sets.filter { it.sessionId == session.id }
                Text(stringResource(R.string.workout_set_count, sessionSets.size))
                sessionSets.forEach { set ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(
                            R.string.workout_set_summary,
                            set.exerciseName,
                            set.setNumber,
                            set.repetitions?.toString() ?: stringResource(R.string.common_not_recorded),
                            set.weightKg?.let { stringResource(R.string.workout_weight_kg, it.toString()) }
                                ?: stringResource(R.string.workout_weight_not_recorded),
                        ))
                        TextButton(onClick = { pendingDelete = "set" to set.id }, modifier = Modifier.testTag("workout_delete_set")) {
                            Text(stringResource(R.string.common_delete))
                        }
                    }
                }
                TextButton(onClick = { pendingDelete = "session" to session.id }, modifier = Modifier.testTag("workout_delete_session")) {
                    Text(stringResource(R.string.workout_delete_session))
                }
            }
        }
    }

    if (pendingDelete != null) {
        val target = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(when (target.first) { "set" -> R.string.workout_delete_set_title; "plan" -> R.string.workout_delete_plan_title; else -> R.string.workout_delete_session_title })) },
            text = { Text(stringResource(if (target.first == "plan") R.string.workout_delete_plan_confirmation else R.string.workout_delete_confirmation)) },
            confirmButton = {
                Button(onClick = {
                    when (target.first) { "set" -> onDeleteSet(target.second); "plan" -> onDeletePlan(target.second); else -> onDeleteSession(target.second) }
                    pendingDelete = null
                }, modifier = Modifier.testTag("workout_confirm_delete")) { Text(stringResource(R.string.common_delete)) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }, modifier = Modifier.testTag("workout_cancel_delete")) { Text(stringResource(R.string.cancel)) } },
        )
    }

    if (showPlanEditor) {
        AlertDialog(
            onDismissRequest = { showPlanEditor = false },
            title = { Text(stringResource(if (editingPlan == null) R.string.workout_plan_new_title else R.string.workout_plan_edit_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(planTitle, { planTitle = it; editorError = null }, label = { Text(stringResource(R.string.workout_plan_name_label)) }, modifier = Modifier.fillMaxWidth().testTag("workout_plan_title"))
                    OutlinedTextField(planDescription, { planDescription = it }, label = { Text(stringResource(R.string.workout_plan_description_label)) }, modifier = Modifier.fillMaxWidth())
                    Text(stringResource(R.string.workout_days_label))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        listOf(1 to stringResource(R.string.weekday_monday_short), 2 to stringResource(R.string.weekday_tuesday_short), 4 to stringResource(R.string.weekday_wednesday_short), 8 to stringResource(R.string.weekday_thursday_short), 16 to stringResource(R.string.weekday_friday_short), 32 to stringResource(R.string.weekday_saturday_short), 64 to stringResource(R.string.weekday_sunday_short)).forEach { (bit, label) ->
                            FilterChip(
                                selected = (daysMask and bit) != 0,
                                onClick = { daysMask = daysMask xor bit; editorError = null },
                                label = { Text(label) },
                            )
                        }
                    }
                    editorError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (planTitle.isBlank()) editorError = workoutPlanNameRequired
                    else if (daysMask == 0) editorError = workoutDaysRequired
                    else {
                        val now = System.currentTimeMillis()
                        val existing = editingPlan
                        onSavePlan(
                            WorkoutPlan(
                                id = existing?.id ?: UUID.randomUUID().toString(),
                                title = planTitle.trim(),
                                description = planDescription.trim().ifBlank { null },
                                daysMask = daysMask,
                                isActive = existing?.isActive ?: true,
                                createdAtEpochMillis = existing?.createdAtEpochMillis ?: now,
                            ),
                        )
                        editingPlan = null
                        planTitle = ""
                        planDescription = ""
                        showPlanEditor = false
                    }
                }, modifier = Modifier.testTag("workout_save_plan")) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { showPlanEditor = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }

    if (showSetEditor && activeSession != null) {
        AlertDialog(
            onDismissRequest = { showSetEditor = false },
            title = { Text(stringResource(R.string.workout_add_exercise_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(exerciseName, { exerciseName = it; editorError = null }, label = { Text(stringResource(R.string.workout_exercise_name_label)) }, modifier = Modifier.fillMaxWidth().testTag("workout_exercise_name"))
                    OutlinedTextField(repetitions, { repetitions = it.filter(Char::isDigit).take(4); editorError = null }, label = { Text(stringResource(R.string.workout_repetitions_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(weight, { weight = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8); editorError = null }, label = { Text(stringResource(R.string.workout_weight_optional_label)) }, modifier = Modifier.fillMaxWidth())
                    editorError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val reps = repetitions.toIntOrNull()
                    val kg = weight.toDoubleOrNull()
                    if (exerciseName.isBlank() || reps == null || reps < 1 || (weight.isNotBlank() && (kg == null || !kg.isFinite() || kg < 0.0))) {
                        editorError = invalidWorkoutSet
                    } else {
                        onSaveSet(
                            ExerciseSet(
                                sessionId = activeSession.id,
                                exerciseName = exerciseName.trim(),
                                setNumber = sets.count { it.sessionId == activeSession.id } + 1,
                                repetitions = reps,
                                weightKg = kg,
                            ),
                        )
                        exerciseName = ""
                        repetitions = "8"
                        weight = ""
                        editorError = null
                        showSetEditor = false
                    }
                }, modifier = Modifier.testTag("workout_save_set")) { Text(stringResource(R.string.workout_save_set)) }
            },
            dismissButton = { TextButton(onClick = { showSetEditor = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun HydrationSection(
    entries: List<HydrationEntry>,
    today: LocalDate,
    zone: ZoneId,
    onSave: (HydrationEntry) -> Unit,
    onDelete: (String) -> Unit,
) {
    val invalidHydrationAmount = stringResource(R.string.hydration_amount_invalid)

    var amount by remember { mutableStateOf("250") }
    var error by remember { mutableStateOf<String?>(null) }
    var editingEntry by remember { mutableStateOf<HydrationEntry?>(null) }
    var editingAmount by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<HydrationEntry?>(null) }
    val todayEntries = entries.filter {
        Instant.ofEpochMilli(it.consumedAtEpochMillis).atZone(zone).toLocalDate() == today
    }
    Text(stringResource(R.string.hydration_title), style = MaterialTheme.typography.titleLarge)
    Text(stringResource(R.string.hydration_today_total, todayEntries.sumOf { it.amountMl }))
    if (todayEntries.isEmpty()) TraderEmptyState(
        stringResource(R.string.hydration_empty_title),
        stringResource(R.string.hydration_empty_description),
        Modifier.testTag("hydration_empty"),
    )
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
        listOf(250, 500, 750).forEach { value ->
            FilterChip(selected = amount == value.toString(), onClick = { amount = value.toString() }, label = { Text(stringResource(R.string.hydration_preset_amount, value)) })
        }
    }
    OutlinedTextField(amount, { amount = it.filter(Char::isDigit).take(5) }, label = { Text(stringResource(R.string.hydration_amount_label)) }, modifier = Modifier.fillMaxWidth().testTag("hydration_amount"))
    Button(
        onClick = {
            val millilitres = amount.toIntOrNull()
            if (millilitres == null || millilitres !in 1..10_000) {
                error = invalidHydrationAmount
            } else {
                onSave(HydrationEntry(consumedAtEpochMillis = System.currentTimeMillis(), amountMl = millilitres))
                error = null
            }
        },
        modifier = Modifier.fillMaxWidth().testTag("hydration_save"),
    ) { Text(stringResource(R.string.hydration_save_amount)) }
    entries.forEach { entry ->
        Card {
            Row(Modifier.fillMaxWidth().padding(TraderSpacing.md), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(stringResource(R.string.hydration_entry_amount, entry.amountMl), style = MaterialTheme.typography.titleMedium)
                    Text(DateFormatter.dateTime(entry.consumedAtEpochMillis, zone.id), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row {
                    TextButton(onClick = { editingEntry = entry; editingAmount = entry.amountMl.toString(); error = null }, modifier = Modifier.testTag("hydration_edit")) { Text(stringResource(R.string.common_edit)) }
                    TextButton(onClick = { pendingDelete = entry }, modifier = Modifier.testTag("hydration_delete")) { Text(stringResource(R.string.common_delete)) }
                }
            }
        }
    }
    editingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text(stringResource(R.string.hydration_edit_title)) },
            text = {
                OutlinedTextField(editingAmount, { editingAmount = it.filter(Char::isDigit).take(5) },
                    label = { Text(stringResource(R.string.hydration_amount_label)) }, modifier = Modifier.testTag("hydration_edit_amount"))
            },
            confirmButton = {
                Button(onClick = {
                    val millilitres = editingAmount.toIntOrNull()
                    if (millilitres == null || millilitres !in 1..10_000) error = stringResource(R.string.hydration_amount_invalid)
                    else { onSave(entry.copy(amountMl = millilitres)); editingEntry = null; error = null }
                }, modifier = Modifier.testTag("hydration_edit_save")) { Text(stringResource(R.string.common_save)) }
            },
            dismissButton = { TextButton(onClick = { editingEntry = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.hydration_delete_title)) },
            text = { Text(stringResource(R.string.hydration_delete_confirmation, entry.amountMl)) },
            confirmButton = { Button(onClick = { onDelete(entry.id); pendingDelete = null }, modifier = Modifier.testTag("hydration_confirm_delete")) { Text(stringResource(R.string.common_delete)) } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }, modifier = Modifier.testTag("hydration_cancel_delete")) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun NutritionSection(
    entries: List<NutritionEntry>,
    zone: ZoneId,
    onSave: (NutritionEntry) -> Unit,
    onDelete: (String) -> Unit,
) {
    val invalidNutrition = stringResource(R.string.nutrition_invalid)

    var showEditor by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<NutritionEntry?>(null) }
    var pendingDelete by remember { mutableStateOf<NutritionEntry?>(null) }
    val defaultMealType = stringResource(R.string.nutrition_default_meal_type)
    var mealType by remember(defaultMealType) { mutableStateOf(defaultMealType) }
    var description by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun openEditor(entry: NutritionEntry?) {
        editingEntry = entry
        mealType = entry?.mealType ?: defaultMealType
        description = entry?.description.orEmpty()
        calories = entry?.caloriesKcal?.toString().orEmpty()
        protein = entry?.proteinGrams?.toString().orEmpty()
        carbs = entry?.carbohydratesGrams?.toString().orEmpty()
        fat = entry?.fatGrams?.toString().orEmpty()
        error = null
        showEditor = true
    }

    Text(stringResource(R.string.nutrition_title), style = MaterialTheme.typography.titleLarge)
    Text(stringResource(R.string.nutrition_disclaimer), color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (entries.isEmpty()) TraderEmptyState(
        stringResource(R.string.nutrition_empty_title),
        stringResource(R.string.nutrition_empty_description),
        Modifier.testTag("nutrition_empty"),
    )
    Button(onClick = { openEditor(null) }, modifier = Modifier.fillMaxWidth().testTag("nutrition_add")) {
        Text(stringResource(R.string.nutrition_add_meal))
    }
    entries.forEach { entry ->
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(entry.description, style = MaterialTheme.typography.titleMedium)
                Text("${entry.mealType} • ${DateFormatter.dateTime(entry.consumedAtEpochMillis, zone.id)}")
                entry.caloriesKcal?.let { Text(stringResource(R.string.nutrition_energy_recorded, it)) }
                Row {
                    TextButton(onClick = { openEditor(entry) }, modifier = Modifier.testTag("nutrition_edit")) { Text(stringResource(R.string.common_edit)) }
                    TextButton(onClick = { pendingDelete = entry }, modifier = Modifier.testTag("nutrition_delete")) { Text(stringResource(R.string.common_delete)) }
                }
            }
        }
    }
    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(stringResource(if (editingEntry == null) R.string.nutrition_new_meal_title else R.string.nutrition_edit_meal_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(mealType, { mealType = it }, label = { Text(stringResource(R.string.nutrition_meal_type_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, { description = it; error = null }, label = { Text(stringResource(R.string.nutrition_food_description_label)) }, modifier = Modifier.fillMaxWidth().testTag("nutrition_description"))
                    OutlinedTextField(calories, { calories = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text(stringResource(R.string.nutrition_calories_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(protein, { protein = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text(stringResource(R.string.nutrition_protein_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(carbs, { carbs = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text(stringResource(R.string.nutrition_carbs_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(fat, { fat = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text(stringResource(R.string.nutrition_fat_label)) }, modifier = Modifier.fillMaxWidth())
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val c = calories.toDoubleOrNull()
                    val p = protein.toDoubleOrNull()
                    val cb = carbs.toDoubleOrNull()
                    val f = fat.toDoubleOrNull()
                    val invalid = listOf(calories to c, protein to p, carbs to cb, fat to f)
                        .any { (raw, parsed) -> raw.isNotBlank() && (parsed == null || !parsed.isFinite() || parsed < 0.0) }
                    if (description.isBlank() || invalid) {
                        error = invalidNutrition
                    } else {
                        val existing = editingEntry
                        val updated = if (existing == null) {
                            NutritionEntry(
                                consumedAtEpochMillis = System.currentTimeMillis(),
                                mealType = mealType.trim().ifBlank { defaultMealType },
                                description = description.trim(),
                                caloriesKcal = c,
                                proteinGrams = p,
                                carbohydratesGrams = cb,
                                fatGrams = f,
                            )
                        } else {
                            existing.copy(
                                mealType = mealType.trim().ifBlank { defaultMealType },
                                description = description.trim(),
                                caloriesKcal = c,
                                proteinGrams = p,
                                carbohydratesGrams = cb,
                                fatGrams = f,
                            )
                        }
                        onSave(updated)
                        error = null
                        showEditor = false
                    }
                }, modifier = Modifier.testTag("nutrition_save")) { Text(stringResource(R.string.nutrition_save_meal)) }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.nutrition_delete_title)) },
            text = { Text(stringResource(R.string.nutrition_delete_confirmation, entry.description)) },
            confirmButton = { Button(onClick = { onDelete(entry.id); pendingDelete = null }, modifier = Modifier.testTag("nutrition_confirm_delete")) { Text(stringResource(R.string.common_delete)) } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }, modifier = Modifier.testTag("nutrition_cancel_delete")) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

@Composable
private fun FocusSection(
    sessions: List<FocusSession>,
    zone: ZoneId,
    onSave: (FocusSession) -> Unit,
    onDelete: (String) -> Unit,
) {
    val focusSubjectRequired = stringResource(R.string.focus_subject_required)

    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var subject by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val active = sessions.firstOrNull { it.endedAtEpochMillis == null }

    Text(stringResource(R.string.wellness_tab_focus), style = MaterialTheme.typography.titleLarge)
    if (active == null) {
        if (sessions.isEmpty()) TraderEmptyState(
            stringResource(R.string.focus_empty_title),
            stringResource(R.string.focus_empty_description),
            Modifier.testTag("focus_empty"),
        )
        Button(onClick = { showEditor = true }, modifier = Modifier.fillMaxWidth().testTag("focus_start")) {
            Text(stringResource(R.string.focus_start_session))
        }
    } else {
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                Text(active.subject, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.wellness_started_at, DateFormatter.dateTime(active.startedAtEpochMillis, zone.id)))
                Text(stringResource(R.string.focus_interruptions, active.interruptionCount))
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TextButton(onClick = { onSave(active.copy(interruptionCount = active.interruptionCount + 1)) }) { Text(stringResource(R.string.focus_record_interruption)) }
                    Button(onClick = { onSave(active.copy(endedAtEpochMillis = System.currentTimeMillis())) }, modifier = Modifier.testTag("focus_finish")) {
                        Text(stringResource(R.string.common_finish))
                    }
                }
                TextButton(onClick = { pendingDeleteId = active.id }, modifier = Modifier.testTag("focus_delete_session")) {
                    Text(stringResource(R.string.focus_delete_active_session))
                }
            }
        }
    }
    sessions.filter { it.endedAtEpochMillis != null }.forEach { session ->
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(session.subject, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.focus_session_summary, DateFormatter.durationMinutes(session.durationMinutes ?: 0), session.interruptionCount))
                session.goal?.let { Text(it) }
                TextButton(onClick = { pendingDeleteId = session.id }, modifier = Modifier.testTag("focus_delete_session")) {
                    Text(stringResource(R.string.focus_delete_session_action))
                }
            }
        }
    }
    if (pendingDeleteId != null) {
        val id = pendingDeleteId!!
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text(stringResource(R.string.focus_delete_title)) },
            text = { Text(stringResource(R.string.focus_delete_confirmation)) },
            confirmButton = {
                Button(onClick = { onDelete(id); pendingDeleteId = null }, modifier = Modifier.testTag("focus_confirm_delete")) { Text(stringResource(R.string.common_delete)) }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteId = null }, modifier = Modifier.testTag("focus_cancel_delete")) { Text(stringResource(R.string.cancel)) } },
        )
    }
    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(stringResource(R.string.focus_new_session_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(subject, { subject = it; error = null }, label = { Text(stringResource(R.string.focus_subject_label)) }, modifier = Modifier.fillMaxWidth().testTag("focus_subject"))
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    OutlinedTextField(goal, { goal = it }, label = { Text(stringResource(R.string.focus_goal_label)) }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (subject.isBlank()) {
                        error = focusSubjectRequired
                    } else {
                        onSave(FocusSession(subject = subject.trim(), goal = goal.trim().ifBlank { null }, startedAtEpochMillis = System.currentTimeMillis()))
                        subject = ""
                        goal = ""
                        error = null
                        showEditor = false
                    }
                }, modifier = Modifier.testTag("focus_save")) { Text(stringResource(R.string.common_start)) }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

