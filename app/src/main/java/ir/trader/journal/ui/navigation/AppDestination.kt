package ir.trader.journal.ui.navigation

enum class AppDestination(
    val route: String,
    val label: String,
    val glyph: String,
) {
    ONBOARDING("onboarding", "راه‌اندازی", "◈"),
    WELCOME_TOUR("welcome-tour", "راهنما", "ⓘ"),
    TODAY("today", "امروز", "⌂"),
    PLANNER("planner", "برنامه", "▦"),
    CHECKLIST("checklist", "چک‌لیست", "✓"),
    LIFE("life", "سلامت", "♡"),
    FITNESS("fitness", "ورزش و تمرکز", "◉"),
    PERSONAL("personal", "امور شخصی", "▣"),
    TRADING("trading", "ترید", "↗"),
    REPORTS("reports", "گزارش", "▤"),
    SETTINGS("settings", "تنظیمات", "⚙"),
    BACKUP("backup", "پشتیبان‌گیری", "⬡");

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
