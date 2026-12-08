package ir.trader.journal.ui.navigation

enum class AppDestination(
    val route: String,
    val label: String,
    val glyph: String,
) {
    ONBOARDING("onboarding", "راه‌اندازی", "◈"),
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

    companion object {
        val primary: List<AppDestination> = listOf(TODAY, PLANNER, CHECKLIST, TRADING, REPORTS)

        fun fromRoute(route: String?): AppDestination =
            entries.firstOrNull { it.route == route } ?: TODAY
    }
}
