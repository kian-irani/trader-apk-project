package ir.trader.journal.ui.wellness

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.domain.calendar.PersianDigits
import ir.trader.journal.domain.presentation.formatReportNumber
import ir.trader.journal.ui.components.TraderEmptyState
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.ExerciseSet
import ir.trader.journal.domain.model.WorkoutPlan
import ir.trader.journal.domain.model.WorkoutSession
import ir.trader.journal.ui.util.DateFormatter
import ir.trader.journal.ui.util.rememberDateFormatterResources
import java.time.ZoneId
import java.util.UUID

@Composable
internal fun WorkoutSection(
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
    val dateFormatterResources = rememberDateFormatterResources()
    val localeTag = LocalConfiguration.current.locales[0].toLanguageTag()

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
                Text(stringResource(R.string.wellness_started_at, DateFormatter.dateTime(activeSession.startedAtEpochMillis, zone.id, localeTag)))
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
                            formatReportNumber(set.setNumber, localeTag),
                            set.repetitions?.let { formatReportNumber(it, localeTag) } ?: stringResource(R.string.common_not_recorded),
                            set.weightKg?.let { stringResource(R.string.workout_weight_kg, formatReportNumber(it, localeTag)) }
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
                Text(
                    stringResource(
                        R.string.workout_session_time_duration,
                        DateFormatter.dateTime(session.startedAtEpochMillis, zone.id, localeTag),
                        DateFormatter.durationMinutes(session.durationMinutes ?: 0, dateFormatterResources),
                    ),
                )
                val sessionSets = sets.filter { it.sessionId == session.id }
                Text(stringResource(R.string.workout_set_count, formatReportNumber(sessionSets.size, localeTag)))
                sessionSets.forEach { set ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(
                            R.string.workout_set_summary,
                            set.exerciseName,
                            formatReportNumber(set.setNumber, localeTag),
                            set.repetitions?.let { formatReportNumber(it, localeTag) } ?: stringResource(R.string.common_not_recorded),
                            set.weightKg?.let { stringResource(R.string.workout_weight_kg, formatReportNumber(it, localeTag)) }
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
                    OutlinedTextField(repetitions, { repetitions = PersianDigits.toAscii(it).filter(Char::isDigit).take(4); editorError = null }, label = { Text(stringResource(R.string.workout_repetitions_label)) }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(weight, { weight = PersianDigits.toAscii(it).replace('٫', '.').filter { ch -> ch.isDigit() || ch == '.' }.take(8); editorError = null }, label = { Text(stringResource(R.string.workout_weight_optional_label)) }, modifier = Modifier.fillMaxWidth())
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
