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

private fun wellnessTabTitle(tab: WellnessTab): String = when (tab) {
    WellnessTab.WORKOUT -> "تمرین"
    WellnessTab.HYDRATION -> "آب"
    WellnessTab.NUTRITION -> "تغذیه"
    WellnessTab.FOCUS -> "مطالعه و تمرکز"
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
    val today = remember(zone) { LocalDate.now(zone) }

    fun perform(action: suspend () -> Unit) {
        scope.launch {
            try {
                action()
                error = null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = "ذخیره اطلاعات انجام نشد. دوباره تلاش کنید."
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(TraderSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(TraderSpacing.md),
    ) {
        TraderSectionHeader(title = "ورزش، تغذیه و تمرکز", subtitle = "تمرین، آب‌رسانی، تغذیه و مطالعه")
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
                    "هیچ بخش فعالی در این صفحه وجود ندارد.",
                    "برای نمایش تمرین، آب، تغذیه یا تمرکز، ماژول مربوط را از تنظیمات فعال کنید.",
                    "wellness_disabled_state",
                )
                isLoading -> TraderScreenState.Loading("در حال بارگذاری اطلاعات…", "wellness_loading")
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

    Text("برنامه‌های تمرین", style = MaterialTheme.typography.titleLarge)
    if (plans.isEmpty()) TraderEmptyState("هنوز برنامه تمرینی ثبت نشده است.", "برای ثبت جلسه ورزشی، ابتدا یک برنامه تمرینی بسازید.", Modifier.testTag("wellness_workout_empty"))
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
                    }) { Text("ویرایش") }
                    TextButton(onClick = { onSavePlan(plan.copy(isActive = !plan.isActive)) }) {
                        Text(if (plan.isActive) "غیرفعال‌کردن" else "فعال‌کردن")
                    }
                    TextButton(onClick = { pendingDelete = "plan" to plan.id }, modifier = Modifier.testTag("workout_delete_plan")) { Text("حذف") }
                }
            }
        }
    }
    Button(onClick = { editingPlan = null; planTitle = ""; planDescription = ""; daysMask = 127; showPlanEditor = true }, modifier = Modifier.fillMaxWidth().testTag("workout_add_plan")) {
        Text("افزودن برنامه تمرین")
    }

    Text("جلسه‌های تمرین", style = MaterialTheme.typography.titleLarge)
    if (activeSession == null) {
        Button(
            onClick = {
                val now = System.currentTimeMillis()
                onSaveSession(
                    WorkoutSession(
                        planId = activePlan?.id,
                        title = activePlan?.title ?: "تمرین آزاد",
                        startedAtEpochMillis = now,
                        createdAtEpochMillis = now,
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth().testTag("workout_start_session"),
        ) { Text("شروع جلسه تمرین") }
    } else {
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                Text("جلسه فعال: ${activeSession.title}", style = MaterialTheme.typography.titleMedium)
                Text("شروع: ${DateFormatter.dateTime(activeSession.startedAtEpochMillis, zone.id)}")
                Button(
                    onClick = { onSaveSession(activeSession.copy(endedAtEpochMillis = System.currentTimeMillis())) },
                    modifier = Modifier.fillMaxWidth().testTag("workout_finish_session"),
                ) { Text("پایان جلسه") }
                Button(onClick = { showSetEditor = true }, modifier = Modifier.fillMaxWidth().testTag("workout_add_set")) {
                    Text("ثبت حرکت / ست")
                }
                sets.filter { it.sessionId == activeSession.id }.forEach { set ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${set.exerciseName} • ست ${set.setNumber} • ${set.repetitions ?: "—"} تکرار • ${set.weightKg?.let { "$it kg" } ?: "وزن ثبت نشده"}")
                        TextButton(onClick = { pendingDelete = "set" to set.id }, modifier = Modifier.testTag("workout_delete_set")) {
                            Text("حذف")
                        }
                    }
                }
                TextButton(onClick = { pendingDelete = "session" to activeSession.id }, modifier = Modifier.testTag("workout_delete_session")) {
                    Text("حذف جلسه فعال")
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
                Text("حرکت/ست ثبت‌شده: ${sessionSets.size}")
                sessionSets.forEach { set ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${set.exerciseName} • ست ${set.setNumber} • ${set.repetitions ?: "—"} تکرار • ${set.weightKg?.let { "$it kg" } ?: "وزن ثبت نشده"}")
                        TextButton(onClick = { pendingDelete = "set" to set.id }, modifier = Modifier.testTag("workout_delete_set")) {
                            Text("حذف")
                        }
                    }
                }
                TextButton(onClick = { pendingDelete = "session" to session.id }, modifier = Modifier.testTag("workout_delete_session")) {
                    Text("حذف جلسه")
                }
            }
        }
    }

    if (pendingDelete != null) {
        val target = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(when (target.first) { "set" -> "حذف ست تمرین"; "plan" -> "حذف برنامه تمرین"; else -> "حذف جلسه تمرین" }) },
            text = { Text(if (target.first == "plan") "برنامه حذف شود؟ سوابق جلسه‌های انجام‌شده حفظ می‌شوند." else "این مورد و اطلاعات وابسته آن حذف شود؟ این عملیات قابل بازگشت نیست.") },
            confirmButton = {
                Button(onClick = {
                    when (target.first) { "set" -> onDeleteSet(target.second); "plan" -> onDeletePlan(target.second); else -> onDeleteSession(target.second) }
                    pendingDelete = null
                }, modifier = Modifier.testTag("workout_confirm_delete")) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }, modifier = Modifier.testTag("workout_cancel_delete")) { Text("انصراف") } },
        )
    }

    if (showPlanEditor) {
        AlertDialog(
            onDismissRequest = { showPlanEditor = false },
            title = { Text(if (editingPlan == null) "برنامه تمرین جدید" else "ویرایش برنامه تمرین") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(planTitle, { planTitle = it; editorError = null }, label = { Text("عنوان برنامه") }, modifier = Modifier.fillMaxWidth().testTag("workout_plan_title"))
                    OutlinedTextField(planDescription, { planDescription = it }, label = { Text("توضیحات (اختیاری)") }, modifier = Modifier.fillMaxWidth())
                    Text("روزهای تمرین")
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                        listOf(1 to "د", 2 to "س", 4 to "چ", 8 to "پ", 16 to "ج", 32 to "ش", 64 to "ی").forEach { (bit, label) ->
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
                    if (planTitle.isBlank()) editorError = "عنوان برنامه الزامی است."
                    else if (daysMask == 0) editorError = "حداقل یک روز تمرین انتخاب کنید."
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
                }, modifier = Modifier.testTag("workout_save_plan")) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { showPlanEditor = false }) { Text("انصراف") } },
        )
    }

    if (showSetEditor && activeSession != null) {
        AlertDialog(
            onDismissRequest = { showSetEditor = false },
            title = { Text("ثبت حرکت") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(exerciseName, { exerciseName = it; editorError = null }, label = { Text("نام حرکت") }, modifier = Modifier.fillMaxWidth().testTag("workout_exercise_name"))
                    OutlinedTextField(repetitions, { repetitions = it.filter(Char::isDigit).take(4); editorError = null }, label = { Text("تکرار") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(weight, { weight = it.filter { ch -> ch.isDigit() || ch == '.' }.take(8); editorError = null }, label = { Text("وزن (کیلوگرم، اختیاری)") }, modifier = Modifier.fillMaxWidth())
                    editorError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val reps = repetitions.toIntOrNull()
                    val kg = weight.toDoubleOrNull()
                    if (exerciseName.isBlank() || reps == null || reps < 1 || (weight.isNotBlank() && (kg == null || !kg.isFinite() || kg < 0.0))) {
                        editorError = "نام حرکت و تعداد تکرار معتبر الزامی است."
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
                }, modifier = Modifier.testTag("workout_save_set")) { Text("ذخیره ست") }
            },
            dismissButton = { TextButton(onClick = { showSetEditor = false }) { Text("انصراف") } },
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
    var amount by remember { mutableStateOf("250") }
    var error by remember { mutableStateOf<String?>(null) }
    var editingEntry by remember { mutableStateOf<HydrationEntry?>(null) }
    var editingAmount by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<HydrationEntry?>(null) }
    val todayEntries = entries.filter {
        Instant.ofEpochMilli(it.consumedAtEpochMillis).atZone(zone).toLocalDate() == today
    }
    Text("ثبت آب و نوشیدنی", style = MaterialTheme.typography.titleLarge)
    Text("مجموع ثبت‌شده امروز: ${todayEntries.sumOf { it.amountMl }} میلی‌لیتر")
    if (todayEntries.isEmpty()) TraderEmptyState(
        "هنوز آب یا نوشیدنی ثبت نشده است.",
        "مقدار نوشیدنی را فقط پس از مصرف ثبت کنید؛ هدف یا مصرف واقعی حدس زده نمی‌شود.",
        Modifier.testTag("hydration_empty"),
    )
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
        listOf(250, 500, 750).forEach { value ->
            FilterChip(selected = amount == value.toString(), onClick = { amount = value.toString() }, label = { Text("$value ml") })
        }
    }
    OutlinedTextField(amount, { amount = it.filter(Char::isDigit).take(5) }, label = { Text("مقدار به میلی‌لیتر") }, modifier = Modifier.fillMaxWidth().testTag("hydration_amount"))
    Button(
        onClick = {
            val millilitres = amount.toIntOrNull()
            if (millilitres == null || millilitres !in 1..10_000) {
                error = "مقدار باید بین ۱ تا ۱۰٬۰۰۰ میلی‌لیتر باشد."
            } else {
                onSave(HydrationEntry(consumedAtEpochMillis = System.currentTimeMillis(), amountMl = millilitres))
                error = null
            }
        },
        modifier = Modifier.fillMaxWidth().testTag("hydration_save"),
    ) { Text("ثبت مقدار") }
    entries.forEach { entry ->
        Card {
            Row(Modifier.fillMaxWidth().padding(TraderSpacing.md), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("${entry.amountMl} میلی‌لیتر", style = MaterialTheme.typography.titleMedium)
                    Text(DateFormatter.dateTime(entry.consumedAtEpochMillis, zone.id), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row {
                    TextButton(onClick = { editingEntry = entry; editingAmount = entry.amountMl.toString(); error = null }, modifier = Modifier.testTag("hydration_edit")) { Text("ویرایش") }
                    TextButton(onClick = { pendingDelete = entry }, modifier = Modifier.testTag("hydration_delete")) { Text("حذف") }
                }
            }
        }
    }
    editingEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            title = { Text("ویرایش مقدار آب") },
            text = {
                OutlinedTextField(editingAmount, { editingAmount = it.filter(Char::isDigit).take(5) },
                    label = { Text("مقدار به میلی‌لیتر") }, modifier = Modifier.testTag("hydration_edit_amount"))
            },
            confirmButton = {
                Button(onClick = {
                    val millilitres = editingAmount.toIntOrNull()
                    if (millilitres == null || millilitres !in 1..10_000) error = "مقدار باید بین ۱ تا ۱۰٬۰۰۰ میلی‌لیتر باشد."
                    else { onSave(entry.copy(amountMl = millilitres)); editingEntry = null; error = null }
                }, modifier = Modifier.testTag("hydration_edit_save")) { Text("ذخیره") }
            },
            dismissButton = { TextButton(onClick = { editingEntry = null }) { Text("انصراف") } },
        )
    }
    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف ثبت آب") },
            text = { Text("ثبت ${entry.amountMl} میلی‌لیتری حذف شود؟") },
            confirmButton = { Button(onClick = { onDelete(entry.id); pendingDelete = null }, modifier = Modifier.testTag("hydration_confirm_delete")) { Text("حذف") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }, modifier = Modifier.testTag("hydration_cancel_delete")) { Text("انصراف") } },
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
    var showEditor by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<NutritionEntry?>(null) }
    var pendingDelete by remember { mutableStateOf<NutritionEntry?>(null) }
    var mealType by remember { mutableStateOf("وعده") }
    var description by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    fun openEditor(entry: NutritionEntry?) {
        editingEntry = entry
        mealType = entry?.mealType ?: "وعده"
        description = entry?.description.orEmpty()
        calories = entry?.caloriesKcal?.toString().orEmpty()
        protein = entry?.proteinGrams?.toString().orEmpty()
        carbs = entry?.carbohydratesGrams?.toString().orEmpty()
        fat = entry?.fatGrams?.toString().orEmpty()
        error = null
        showEditor = true
    }

    Text("ثبت اختیاری تغذیه", style = MaterialTheme.typography.titleLarge)
    Text("مقادیر انرژی و درشت‌مغذی‌ها اختیاری هستند؛ هیچ مقداری به‌صورت خودکار تخمین زده نمی‌شود.", color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (entries.isEmpty()) TraderEmptyState(
        "هنوز وعده‌ای ثبت نشده است.",
        "ثبت تغذیه اختیاری است؛ کالری و درشت‌مغذی‌ها فقط با مقادیر واردشده نمایش داده می‌شوند.",
        Modifier.testTag("nutrition_empty"),
    )
    Button(onClick = { openEditor(null) }, modifier = Modifier.fillMaxWidth().testTag("nutrition_add")) {
        Text("ثبت وعده")
    }
    entries.forEach { entry ->
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(entry.description, style = MaterialTheme.typography.titleMedium)
                Text("${entry.mealType} • ${DateFormatter.dateTime(entry.consumedAtEpochMillis, zone.id)}")
                entry.caloriesKcal?.let { Text("انرژی ثبت‌شده: $it kcal") }
                Row {
                    TextButton(onClick = { openEditor(entry) }, modifier = Modifier.testTag("nutrition_edit")) { Text("ویرایش") }
                    TextButton(onClick = { pendingDelete = entry }, modifier = Modifier.testTag("nutrition_delete")) { Text("حذف") }
                }
            }
        }
    }
    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(if (editingEntry == null) "ثبت وعده غذایی" else "ویرایش وعده غذایی") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(mealType, { mealType = it }, label = { Text("نوع وعده") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(description, { description = it; error = null }, label = { Text("شرح غذا") }, modifier = Modifier.fillMaxWidth().testTag("nutrition_description"))
                    OutlinedTextField(calories, { calories = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text("کالری (اختیاری)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(protein, { protein = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text("پروتئین گرم (اختیاری)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(carbs, { carbs = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text("کربوهیدرات گرم (اختیاری)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(fat, { fat = it.filter { ch -> ch.isDigit() || ch == '.' }; error = null }, label = { Text("چربی گرم (اختیاری)") }, modifier = Modifier.fillMaxWidth())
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
                        error = "شرح غذا و مقادیر عددی معتبر لازم است."
                    } else {
                        val existing = editingEntry
                        val updated = if (existing == null) {
                            NutritionEntry(
                                consumedAtEpochMillis = System.currentTimeMillis(),
                                mealType = mealType.trim().ifBlank { "وعده" },
                                description = description.trim(),
                                caloriesKcal = c,
                                proteinGrams = p,
                                carbohydratesGrams = cb,
                                fatGrams = f,
                            )
                        } else {
                            existing.copy(
                                mealType = mealType.trim().ifBlank { "وعده" },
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
                }, modifier = Modifier.testTag("nutrition_save")) { Text("ذخیره وعده") }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text("انصراف") } },
        )
    }
    pendingDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف وعده غذایی") },
            text = { Text("«${entry.description}» حذف شود؟") },
            confirmButton = { Button(onClick = { onDelete(entry.id); pendingDelete = null }, modifier = Modifier.testTag("nutrition_confirm_delete")) { Text("حذف") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }, modifier = Modifier.testTag("nutrition_cancel_delete")) { Text("انصراف") } },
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
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var subject by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val active = sessions.firstOrNull { it.endedAtEpochMillis == null }

    Text("مطالعه و تمرکز", style = MaterialTheme.typography.titleLarge)
    if (active == null) {
        if (sessions.isEmpty()) TraderEmptyState(
            "هنوز جلسه تمرکزی ثبت نشده است.",
            "برای شروع ثبت زمان تمرکز، یک جلسه جدید آغاز کنید.",
            Modifier.testTag("focus_empty"),
        )
        Button(onClick = { showEditor = true }, modifier = Modifier.fillMaxWidth().testTag("focus_start")) {
            Text("شروع جلسه تمرکز")
        }
    } else {
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                Text(active.subject, style = MaterialTheme.typography.titleMedium)
                Text("شروع: ${DateFormatter.dateTime(active.startedAtEpochMillis, zone.id)}")
                Text("وقفه‌ها: ${active.interruptionCount}")
                Row(horizontalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    TextButton(onClick = { onSave(active.copy(interruptionCount = active.interruptionCount + 1)) }) { Text("ثبت وقفه") }
                    Button(onClick = { onSave(active.copy(endedAtEpochMillis = System.currentTimeMillis())) }, modifier = Modifier.testTag("focus_finish")) {
                        Text("پایان جلسه")
                    }
                }
                TextButton(onClick = { pendingDeleteId = active.id }, modifier = Modifier.testTag("focus_delete_session")) {
                    Text("حذف جلسه فعال")
                }
            }
        }
    }
    sessions.filter { it.endedAtEpochMillis != null }.forEach { session ->
        Card {
            Column(Modifier.fillMaxWidth().padding(TraderSpacing.md), verticalArrangement = Arrangement.spacedBy(TraderSpacing.xs)) {
                Text(session.subject, style = MaterialTheme.typography.titleMedium)
                Text("${DateFormatter.durationMinutes(session.durationMinutes ?: 0)} • ${session.interruptionCount} وقفه")
                session.goal?.let { Text(it) }
                TextButton(onClick = { pendingDeleteId = session.id }, modifier = Modifier.testTag("focus_delete_session")) {
                    Text("حذف جلسه")
                }
            }
        }
    }
    if (pendingDeleteId != null) {
        val id = pendingDeleteId!!
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("حذف جلسه تمرکز") },
            text = { Text("این جلسه حذف شود؟ این عملیات قابل بازگشت نیست.") },
            confirmButton = {
                Button(onClick = { onDelete(id); pendingDeleteId = null }, modifier = Modifier.testTag("focus_confirm_delete")) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteId = null }, modifier = Modifier.testTag("focus_cancel_delete")) { Text("انصراف") } },
        )
    }
    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text("جلسه تمرکز جدید") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(TraderSpacing.sm)) {
                    OutlinedTextField(subject, { subject = it; error = null }, label = { Text("موضوع") }, modifier = Modifier.fillMaxWidth().testTag("focus_subject"))
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    OutlinedTextField(goal, { goal = it }, label = { Text("هدف (اختیاری)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (subject.isBlank()) {
                        error = "موضوع جلسه الزامی است."
                    } else {
                        onSave(FocusSession(subject = subject.trim(), goal = goal.trim().ifBlank { null }, startedAtEpochMillis = System.currentTimeMillis()))
                        subject = ""
                        goal = ""
                        error = null
                        showEditor = false
                    }
                }, modifier = Modifier.testTag("focus_save")) { Text("شروع") }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text("انصراف") } },
        )
    }
}

