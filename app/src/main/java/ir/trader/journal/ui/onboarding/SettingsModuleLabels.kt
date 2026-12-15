package ir.trader.journal.ui.onboarding

import ir.trader.journal.domain.model.ModuleCategory
import ir.trader.journal.R

internal fun settingsSearchMatches(query: String, vararg keywords: String): Boolean {
    val normalizedQuery = normalizeSettingsSearchText(query)
    return normalizedQuery.isBlank() || keywords.any {
        normalizeSettingsSearchText(it).contains(normalizedQuery)
    }
}

internal fun normalizeSettingsSearchText(value: String): String =
    value.lowercase(java.util.Locale.ROOT).filter(Char::isLetterOrDigit)

internal fun moduleTitleResource(id: String): Int = when (id) {
    "planner" -> R.string.v2_module_title_planner
    "sleep" -> R.string.v2_module_title_sleep
    "habits" -> R.string.v2_module_title_habits
    "fitness" -> R.string.v2_module_title_fitness
    "study" -> R.string.v2_module_title_study
    "personal" -> R.string.v2_module_title_personal
    "trading" -> R.string.v2_module_title_trading
    "journal" -> R.string.v2_module_title_journal
    "reports" -> R.string.v2_module_title_reports
    else -> R.string.v2_module_title_unknown
}

internal fun moduleDescriptionResource(id: String): Int = when (id) {
    "planner" -> R.string.v2_module_description_planner
    "sleep" -> R.string.v2_module_description_sleep
    "habits" -> R.string.v2_module_description_habits
    "fitness" -> R.string.v2_module_description_fitness
    "study" -> R.string.v2_module_description_study
    "personal" -> R.string.v2_module_description_personal
    "trading" -> R.string.v2_module_description_trading
    "journal" -> R.string.v2_module_description_journal
    "reports" -> R.string.v2_module_description_reports
    else -> R.string.v2_module_description_unknown
}

internal fun moduleCategoryTitleResource(category: ModuleCategory): Int = when (category) {
    ModuleCategory.LIFE -> R.string.v2_module_category_life
    ModuleCategory.WELLNESS -> R.string.v2_module_category_wellness
    ModuleCategory.PRODUCTIVITY -> R.string.v2_module_category_productivity
    ModuleCategory.TRADING -> R.string.v2_module_category_trading
    ModuleCategory.INSIGHTS -> R.string.v2_module_category_insights
}

internal fun moduleSearchKeywordResource(id: String): Int = when (id) {
    "planner" -> R.string.settings_search_module_planner
    "sleep" -> R.string.settings_search_module_sleep
    "habits" -> R.string.settings_search_module_habits
    "fitness" -> R.string.settings_search_module_fitness
    "study" -> R.string.settings_search_module_study
    "personal" -> R.string.settings_search_module_personal
    "trading" -> R.string.settings_search_module_trading
    "journal" -> R.string.settings_search_module_journal
    "reports" -> R.string.settings_search_module_reports
    else -> 0
}
