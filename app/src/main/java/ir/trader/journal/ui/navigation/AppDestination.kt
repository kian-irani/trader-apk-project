package ir.trader.journal.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    ONBOARDING("onboarding", "راه‌اندازی", Icons.Rounded.Tune),
    WELCOME_TOUR("welcome-tour", "راهنما", Icons.Rounded.Info),
    TODAY("today", "امروز", Icons.Rounded.Home),
    PLANNER("planner", "برنامه", Icons.Rounded.CalendarMonth),
    CHECKLIST("checklist", "چک‌لیست", Icons.Rounded.Checklist),
    LIFE("life", "سلامت", Icons.Rounded.Favorite),
    FITNESS("fitness", "ورزش و تمرکز", Icons.Rounded.FitnessCenter),
    PERSONAL("personal", "امور شخصی", Icons.Rounded.Person),
    TRADING("trading", "ترید", Icons.Rounded.ShowChart),
    REPORTS("reports", "گزارش", Icons.Rounded.Assessment),
    SETTINGS("settings", "تنظیمات", Icons.Rounded.Settings),
    BACKUP("backup", "پشتیبان‌گیری", Icons.Rounded.Backup);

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
