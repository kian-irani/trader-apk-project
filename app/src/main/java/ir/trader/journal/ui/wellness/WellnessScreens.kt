package ir.trader.journal.ui.wellness

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import ir.trader.journal.R
import ir.trader.journal.ui.components.TraderStateHost
import ir.trader.journal.ui.components.TraderSectionHeader
import ir.trader.journal.ui.components.TraderScreenState
import ir.trader.journal.ui.components.TraderErrorState
import ir.trader.journal.ui.theme.TraderSpacing
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.ExerciseSet
import ir.trader.journal.domain.model.FocusSession
import ir.trader.journal.domain.model.HydrationEntry
import ir.trader.journal.domain.model.NutritionEntry
import ir.trader.journal.domain.model.WorkoutPlan
import ir.trader.journal.domain.model.WorkoutSession
import java.time.LocalDate
import java.time.ZoneId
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
