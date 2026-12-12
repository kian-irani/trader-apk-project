package ir.trader.journal.ui.onboarding

import ir.trader.journal.domain.model.ModuleCategory

internal fun settingsSearchMatches(query: String, vararg keywords: String): Boolean {
    val normalizedQuery = normalizeSettingsSearchText(query)
    return normalizedQuery.isBlank() || keywords.any {
        normalizeSettingsSearchText(it).contains(normalizedQuery)
    }
}

internal fun normalizeSettingsSearchText(value: String): String =
    value.lowercase(java.util.Locale.ROOT).filter(Char::isLetterOrDigit)

internal fun moduleTitle(id: String): String = when (id) {
    "planner" -> "برنامه‌ریزی روزانه"
    "sleep" -> "خواب"
    "habits" -> "عادت‌ها"
    "fitness" -> "ورزش و تحرک"
    "study" -> "مطالعه و تمرکز"
    "personal" -> "رویدادها و امور مالی"
    "trading" -> "ترید"
    "journal" -> "ژورنال معاملات"
    "reports" -> "گزارش‌ها و تحلیل"
    else -> id
}

internal fun moduleDescription(id: String): String = when (id) {
    "planner" -> "برنامه روزانه، زمان‌بندی و چک‌لیست فعالیت‌ها"
    "sleep" -> "خواب و بیداری و داده‌های واردشده از Health Connect"
    "habits" -> "عادت‌های روزانه و پیگیری روند انجام آن‌ها"
    "fitness" -> "برنامه تمرین، جلسه‌ها و ثبت فعالیت ورزشی"
    "study" -> "مطالعه، یادگیری و جلسه‌های تمرکز"
    "personal" -> "رویدادها، درآمد و هزینه‌های شخصی"
    "trading" -> "تنظیمات بازار و بخش اصلی معاملات"
    "journal" -> "ثبت، بررسی و ارزیابی معاملات"
    "reports" -> "گزارش‌های زندگی، مالی و معاملاتی"
    else -> ""
}

internal fun moduleCategoryTitle(category: ModuleCategory): String = when (category) {
    ModuleCategory.LIFE -> "زندگی روزمره"
    ModuleCategory.WELLNESS -> "سلامت و عادت‌ها"
    ModuleCategory.PRODUCTIVITY -> "تمرکز و یادگیری"
    ModuleCategory.TRADING -> "معاملات"
    ModuleCategory.INSIGHTS -> "گزارش و تحلیل"
}

internal fun moduleSearchKeywords(id: String): Array<String> = when (id) {
    "planner" -> arrayOf("برنامه", "چک‌لیست", "روزانه", "schedule", "checklist")
    "sleep" -> arrayOf("خواب", "بیداری", "sleep", "health connect")
    "habits" -> arrayOf("عادت", "habit", "streak")
    "fitness" -> arrayOf("ورزش", "تمرین", "fitness", "workout")
    "study" -> arrayOf("مطالعه", "تمرکز", "study", "focus")
    "personal" -> arrayOf("رویداد", "درآمد", "هزینه", "مالی", "event", "expense")
    "trading" -> arrayOf("ترید", "معامله", "بازار", "trade", "market")
    "journal" -> arrayOf("ژورنال", "معاملات", "trade journal")
    "reports" -> arrayOf("گزارش", "تحلیل", "report", "analytics")
    else -> emptyArray()
}
