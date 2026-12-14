package ir.trader.journal.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.PlannerTimeWindow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.traderSettingsDataStore by preferencesDataStore(name = "trader_settings")

class AppSettingsRepository(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.traderSettingsDataStore)
    val settings: Flow<AppSettings> = dataStore.data.map { it.toAppSettings() }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        dataStore.edit { preferences ->
            val updated = transform(preferences.toAppSettings())
            // Validate and expand module dependencies before mutating any preference.
            val resolvedModules = AppModuleRegistry.resolveEnabled(updated.enabledModules)
            preferences[onboardingKey] = updated.hasCompletedOnboarding
            preferences[displayNameKey] = updated.displayName
            preferences[wakeTimeKey] = updated.wakeTimeLocal
            preferences[sleepTimeKey] = updated.sleepTimeLocal
            preferences[trainingDaysKey] = updated.trainingDaysMask
            preferences[selectedPlannerTemplateKey] = updated.selectedPlannerTemplateId
            preferences[tradingWindowsKey] = updated.tradingWindows.map { window ->
                listOf(window.id, window.daysMask.toString(), window.startMinuteOfDay.toString(), window.durationMinutes.toString())
                    .joinToString("|")
            }.toSet()
            preferences[timezoneKey] = updated.timezoneId
            preferences[localeKey] = updated.localeTag
            preferences[unitsKey] = updated.unitsSystem
            preferences[themeKey] = updated.themeMode
            preferences[symbolKey] = updated.primarySymbol
            preferences[brokerOffsetKey] = updated.brokerUtcOffsetHours
            preferences[modulesKey] = resolvedModules
            preferences[autoJournalKey] = updated.autoJournalEnabled
            preferences[notificationsKey] = updated.notificationsEnabled
            preferences[reduceMotionKey] = updated.reduceMotion
            updated.tradingGoalAlertSoundUri?.let { preferences[tradingGoalAlertSoundKey] = it }
                ?: preferences.remove(tradingGoalAlertSoundKey)
        }
    }
}

private val onboardingKey = booleanPreferencesKey("onboarding_complete")
private val displayNameKey = stringPreferencesKey("profile_display_name")
private val wakeTimeKey = stringPreferencesKey("routine_wake_time")
private val sleepTimeKey = stringPreferencesKey("routine_sleep_time")
private val trainingDaysKey = intPreferencesKey("routine_training_days_mask")
private val tradingWindowsKey = stringSetPreferencesKey("routine_trading_windows")
private val selectedPlannerTemplateKey = stringPreferencesKey("selected_planner_template_id")
private val timezoneKey = stringPreferencesKey("timezone_id")
private val localeKey = stringPreferencesKey("locale_tag")
private val unitsKey = stringPreferencesKey("units_system")
private val themeKey = stringPreferencesKey("theme_mode")
private val symbolKey = stringPreferencesKey("primary_symbol")
private val brokerOffsetKey = intPreferencesKey("broker_utc_offset_hours")
private val modulesKey = stringSetPreferencesKey("enabled_modules")
private val autoJournalKey = booleanPreferencesKey("auto_journal_enabled")
private val notificationsKey = booleanPreferencesKey("notifications_enabled")
private val reduceMotionKey = booleanPreferencesKey("reduce_motion_enabled")
private val tradingGoalAlertSoundKey = stringPreferencesKey("trading_goal_alert_sound_uri")

private fun Preferences.toAppSettings() = AppSettings(
    hasCompletedOnboarding = this[onboardingKey] ?: false,
    displayName = this[displayNameKey] ?: "",
    wakeTimeLocal = this[wakeTimeKey] ?: "07:30",
    sleepTimeLocal = this[sleepTimeKey] ?: "00:00",
    trainingDaysMask = this[trainingDaysKey] ?: 31,
    selectedPlannerTemplateId = this[selectedPlannerTemplateKey] ?: "builtin:trading-day",
    tradingWindows = this[tradingWindowsKey].orEmpty().sorted().mapIndexed { index, encoded ->
        val parts = encoded.split('|')
        require(parts.size == 4) { "Stored trading window is malformed" }
        PlannerTimeWindow(
            id = parts[0],
            label = "پنجره معاملاتی ${index + 1}",
            daysMask = parts[1].toInt(),
            startMinuteOfDay = parts[2].toInt(),
            durationMinutes = parts[3].toInt(),
        )
    },
    timezoneId = this[timezoneKey] ?: "Asia/Tehran",
    localeTag = this[localeKey] ?: "fa-IR",
    unitsSystem = this[unitsKey] ?: "metric",
    themeMode = this[themeKey] ?: "system",
    primarySymbol = this[symbolKey] ?: "XAUUSD",
    brokerUtcOffsetHours = this[brokerOffsetKey] ?: 2,
    enabledModules = AppModuleRegistry.normalizeStored(this[modulesKey] ?: AppModuleRegistry.defaults),
    autoJournalEnabled = this[autoJournalKey] ?: false,
    notificationsEnabled = this[notificationsKey] ?: true,
    reduceMotion = this[reduceMotionKey] ?: false,
    tradingGoalAlertSoundUri = this[tradingGoalAlertSoundKey],
)
