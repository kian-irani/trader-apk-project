package ir.trader.journal.domain.model

data class TradingSessionWindow(
    val id: String,
    val name: String,
    val startMinuteOfDay: Int,
    val endMinuteOfDay: Int,
    val enabled: Boolean = true,
) {
    init {
        require(id.matches(Regex("[a-zA-Z0-9_-]{1,40}")))
        require(name.isNotBlank() && name.length <= 64 && '|' !in name)
        require(startMinuteOfDay in 0..1439)
        require(endMinuteOfDay in 1..1440 && endMinuteOfDay > startMinuteOfDay)
    }
}

data class OnboardingProfile(
    val wakeMinuteOfDay: Int = 7 * 60 + 30,
    val sleepMinuteOfDay: Int = 0,
    val trainingEnabled: Boolean = true,
    val trainingDaysMask: Int = 127,
    val trainingDurationMinutes: Int = 40,
    val trainingLocation: String = "home",
    val tradingWindows: List<TradingSessionWindow> = defaultTradingSessionWindows(),
    val selectedPlannerTemplateId: String = "builtin:trading-day",
    val welcomeTourCompleted: Boolean = false,
    val lastCompletedStep: Int = 0,
) {
    init {
        require(wakeMinuteOfDay in 0..1439 && sleepMinuteOfDay in 0..1439)
        require(trainingDaysMask in 0..127)
        require(trainingDurationMinutes in 10..240)
        require(trainingLocation in setOf("home", "gym", "outdoor"))
        require(tradingWindows.map { it.id }.distinct().size == tradingWindows.size)
        require(tradingWindows.size <= 12)
        val enabledWindows = tradingWindows.filter { it.enabled }
        enabledWindows.forEachIndexed { index, first ->
            enabledWindows.drop(index + 1).forEach { second ->
                require(first.startMinuteOfDay >= second.endMinuteOfDay || second.startMinuteOfDay >= first.endMinuteOfDay) {
                    "Enabled trading session windows cannot overlap"
                }
            }
        }
        require(selectedPlannerTemplateId.isNotBlank())
        require(lastCompletedStep in 0..4)
    }
}

fun defaultTradingSessionWindows(): List<TradingSessionWindow> = listOf(
    TradingSessionWindow("london", "لندن", 10 * 60, 13 * 60),
    TradingSessionWindow("us-news", "اخبار آمریکا", 15 * 60 + 30, 16 * 60 + 30),
    TradingSessionWindow("us-open", "شروع بازار آمریکا", 16 * 60 + 30, 18 * 60),
    TradingSessionWindow("optional-evening", "پنجره اختیاری عصر", 18 * 60, 21 * 60, enabled = false),
)
