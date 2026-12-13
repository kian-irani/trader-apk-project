package ir.trader.journal.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.annotation.StringRes
import ir.trader.journal.R

enum class AppDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    ONBOARDING("onboarding", R.string.nav_onboarding, Icons.Rounded.Tune),
    WELCOME_TOUR("welcome-tour", R.string.nav_welcome_tour, Icons.Rounded.Info),
    TODAY("today", R.string.nav_today, Icons.Rounded.Home),
    PLANNER("planner", R.string.nav_planner, Icons.Rounded.CalendarMonth),
    CHECKLIST("checklist", R.string.nav_checklist, Icons.Rounded.Checklist),
    LIFE("life", R.string.nav_life, Icons.Rounded.Favorite),
    FITNESS("fitness", R.string.nav_fitness, Icons.Rounded.FitnessCenter),
    PERSONAL("personal", R.string.nav_personal, Icons.Rounded.Person),
    TRADING("trading", R.string.nav_trading, Icons.Rounded.ShowChart),
    REPORTS("reports", R.string.nav_reports, Icons.Rounded.Assessment),
    SETTINGS("settings", R.string.nav_settings, Icons.Rounded.Settings),
    BACKUP("backup", R.string.nav_backup, Icons.Rounded.Backup);

    fun isAvailable(enabledModules: Set<String>): Boolean = when (this) {
        ONBOARDING, WELCOME_TOUR, TODAY, SETTINGS, BACKUP -> true
        PLANNER, CHECKLIST -> "planner" in enabledModules
        LIFE -> "planner" in enabledModules || "sleep" in enabledModules || "habits" in enabledModules
        FITNESS -> "fitness" in enabledModules || "study" in enabledModules
        PERSONAL -> "personal" in enabledModules
        TRADING -> "trading" in enabledModules
        REPORTS -> "reports" in enabledModules
    }

    companion object {
        val primary: List<AppDestination> = listOf(TODAY, PLANNER, CHECKLIST, TRADING, REPORTS)

        fun fromRoute(route: String?): AppDestination =
            entries.firstOrNull { it.route == route } ?: TODAY
    }
}
