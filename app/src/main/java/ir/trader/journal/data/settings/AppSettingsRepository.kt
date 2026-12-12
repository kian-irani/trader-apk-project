package ir.trader.journal.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import ir.trader.journal.domain.model.AppSettings
import ir.trader.journal.domain.model.AppModuleRegistry
import ir.trader.journal.domain.model.OnboardingProfile
import ir.trader.journal.domain.model.TradingSessionWindow
import ir.trader.journal.domain.model.defaultTradingSessionWindows
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.traderSettingsDataStore by preferencesDataStore(name = "trader_settings")

class AppSettingsRepository(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.traderSettingsDataStore)
    val settings: Flow<AppSettings> = dataStore.data.map { it.toAppSettings() }
    val onboardingProfile: Flow<OnboardingProfile> = dataStore.data.map { it.toOnboardingProfile() }

    suspend fun updateOnboardingProfile(transform: (OnboardingProfile) -> OnboardingProfile) {
        dataStore.edit { preferences ->
            val updated = transform(preferences.toOnboardingProfile())
            // Constructing the model validates every value before any DataStore key is changed.
            preferences[wakeMinuteKey] = updated.wakeMinuteOfDay
            preferences[sleepMinuteKey] = updated.sleepMinuteOfDay
            preferences[trainingEnabledKey] = updated.trainingEnabled
            preferences[trainingDaysKey] = updated.trainingDaysMask
            preferences[trainingDurationKey] = updated.trainingDurationMinutes
            preferences[trainingLocationKey] = updated.trainingLocation
            preferences[tradingWindowsKey] = updated.tradingWindows.map(::encodeTradingWindow).toSet()
            preferences[selectedTemplateKey] = updated.selectedPlannerTemplateId
            preferences[welcomeTourKey] = updated.welcomeTourCompleted
            preferences[onboardingStepKey] = updated.lastCompletedStep
        }
    }

    suspend fun completeOnboarding(settings: AppSettings, profile: OnboardingProfile) {
        val resolvedModules = AppModuleRegistry.resolveEnabled(settings.enabledModules)
        dataStore.edit { preferences ->
            preferences[onboardingKey] = true
            preferences[timezoneKey] = settings.timezoneId
            preferences[localeKey] = settings.localeTag
            preferences[unitsKey] = settings.unitsSystem
            preferences[themeKey] = settings.themeMode
            preferences[symbolKey] = settings.primarySymbol
            preferences[brokerOffsetKey] = settings.brokerUtcOffsetHours
            preferences[modulesKey] = resolvedModules
            preferences[autoJournalKey] = settings.autoJournalEnabled
            preferences[notificationsKey] = settings.notificationsEnabled
            preferences[wakeMinuteKey] = profile.wakeMinuteOfDay
            preferences[sleepMinuteKey] = profile.sleepMinuteOfDay
            preferences[trainingEnabledKey] = profile.trainingEnabled
            preferences[trainingDaysKey] = profile.trainingDaysMask
            preferences[trainingDurationKey] = profile.trainingDurationMinutes
            preferences[trainingLocationKey] = profile.trainingLocation
            preferences[tradingWindowsKey] = profile.tradingWindows.map(::encodeTradingWindow).toSet()
            preferences[selectedTemplateKey] = profile.selectedPlannerTemplateId
            preferences[welcomeTourKey] = profile.welcomeTourCompleted
            preferences[onboardingStepKey] = profile.lastCompletedStep
        }
    }

    suspend fun resetPreferences() {
        val defaults = AppSettings(hasCompletedOnboarding = true)
        val defaultProfile = OnboardingProfile()
        completeOnboarding(defaults, defaultProfile)
    }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        dataStore.edit { preferences ->
            val updated = transform(preferences.toAppSettings())
            // Validate and expand module dependencies before mutating any preference.
            val resolvedModules = AppModuleRegistry.resolveEnabled(updated.enabledModules)
            preferences[onboardingKey] = updated.hasCompletedOnboarding
            preferences[timezoneKey] = updated.timezoneId
            preferences[localeKey] = updated.localeTag
            preferences[unitsKey] = updated.unitsSystem
            preferences[themeKey] = updated.themeMode
            preferences[symbolKey] = updated.primarySymbol
            preferences[brokerOffsetKey] = updated.brokerUtcOffsetHours
            preferences[modulesKey] = resolvedModules
            preferences[autoJournalKey] = updated.autoJournalEnabled
            preferences[notificationsKey] = updated.notificationsEnabled
        }
    }
}

private val onboardingKey = booleanPreferencesKey("onboarding_complete")
private val timezoneKey = stringPreferencesKey("timezone_id")
private val localeKey = stringPreferencesKey("locale_tag")
private val unitsKey = stringPreferencesKey("units_system")
private val themeKey = stringPreferencesKey("theme_mode")
private val symbolKey = stringPreferencesKey("primary_symbol")
private val brokerOffsetKey = intPreferencesKey("broker_utc_offset_hours")
private val modulesKey = stringSetPreferencesKey("enabled_modules")
private val autoJournalKey = booleanPreferencesKey("auto_journal_enabled")
private val notificationsKey = booleanPreferencesKey("notifications_enabled")
private val wakeMinuteKey = intPreferencesKey("routine_wake_minute")
private val sleepMinuteKey = intPreferencesKey("routine_sleep_minute")
private val trainingEnabledKey = booleanPreferencesKey("training_enabled")
private val trainingDaysKey = intPreferencesKey("training_days_mask")
private val trainingDurationKey = intPreferencesKey("training_duration_minutes")
private val trainingLocationKey = stringPreferencesKey("training_location")
private val tradingWindowsKey = stringSetPreferencesKey("trading_windows")
private val selectedTemplateKey = stringPreferencesKey("planner_template_id")
private val welcomeTourKey = booleanPreferencesKey("welcome_tour_completed")
private val onboardingStepKey = intPreferencesKey("onboarding_last_step")

private fun encodeTradingWindow(window: TradingSessionWindow): String =
    listOf(window.id, window.name, window.startMinuteOfDay, window.endMinuteOfDay, window.enabled).joinToString("|")

private fun decodeTradingWindow(value: String): TradingSessionWindow? = runCatching {
    val parts = value.split("|")
    require(parts.size == 5)
    TradingSessionWindow(
        id = parts[0],
        name = parts[1],
        startMinuteOfDay = parts[2].toInt(),
        endMinuteOfDay = parts[3].toInt(),
        enabled = parts[4].toBooleanStrict(),
    )
}.getOrNull()

private fun Preferences.toOnboardingProfile(): OnboardingProfile {
    val storedWindows = this[tradingWindowsKey]
    val windows = if (storedWindows == null) {
        defaultTradingSessionWindows()
    } else {
        val accepted = mutableListOf<TradingSessionWindow>()
        storedWindows.mapNotNull(::decodeTradingWindow)
            .distinctBy { it.id }
            .sortedBy { it.startMinuteOfDay }
            .take(12)
            .forEach { candidate ->
                val overlapsEnabled = candidate.enabled && accepted.any { existing ->
                    existing.enabled &&
                        candidate.startMinuteOfDay < existing.endMinuteOfDay &&
                        existing.startMinuteOfDay < candidate.endMinuteOfDay
                }
                if (!overlapsEnabled) accepted += candidate
            }
        accepted
    }
    val wakeMinute = this[wakeMinuteKey] ?: 450
    val sleepMinute = this[sleepMinuteKey] ?: 0
    val trainingDays = this[trainingDaysKey] ?: 127
    val trainingDuration = this[trainingDurationKey] ?: 40
    val trainingLocation = this[trainingLocationKey] ?: "home"
    val templateId = this[selectedTemplateKey] ?: "builtin:trading-day"
    val lastStep = this[onboardingStepKey] ?: 0
    return OnboardingProfile(
        wakeMinuteOfDay = wakeMinute.takeIf { it in 0..1439 } ?: 450,
        sleepMinuteOfDay = sleepMinute.takeIf { it in 0..1439 } ?: 0,
        trainingEnabled = this[trainingEnabledKey] ?: true,
        trainingDaysMask = trainingDays.takeIf { it in 0..127 } ?: 127,
        trainingDurationMinutes = trainingDuration.takeIf { it in 10..240 } ?: 40,
        trainingLocation = trainingLocation.takeIf { it in setOf("home", "gym", "outdoor") } ?: "home",
        tradingWindows = windows,
        selectedPlannerTemplateId = templateId.takeIf { it.isNotBlank() } ?: "builtin:trading-day",
        welcomeTourCompleted = this[welcomeTourKey] ?: false,
        lastCompletedStep = lastStep.takeIf { it in 0..4 } ?: 0,
    )
}

private fun Preferences.toAppSettings() = AppSettings(
    hasCompletedOnboarding = this[onboardingKey] ?: false,
    timezoneId = this[timezoneKey] ?: "Asia/Tehran",
    localeTag = this[localeKey] ?: "fa-IR",
    unitsSystem = this[unitsKey] ?: "metric",
    themeMode = this[themeKey] ?: "system",
    primarySymbol = this[symbolKey] ?: "XAUUSD",
    brokerUtcOffsetHours = this[brokerOffsetKey] ?: 2,
    enabledModules = this[modulesKey] ?: AppModuleRegistry.defaults,
    autoJournalEnabled = this[autoJournalKey] ?: false,
    notificationsEnabled = this[notificationsKey] ?: true,
)
