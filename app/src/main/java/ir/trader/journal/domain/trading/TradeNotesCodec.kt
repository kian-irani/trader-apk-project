package ir.trader.journal.domain.trading

data class TradeChecklist(
    val sessionTime: Boolean = false, val keyLevel: Boolean = false, val marketStructure: Boolean = false,
    val trigger: Boolean = false, val stopLoss: Boolean = false, val takeProfit: Boolean = false,
)

object TradeNotesCodec {
    private const val PREFIX = "[TJ-CHECKLIST:v1]"
    fun encode(notes: String, checklist: TradeChecklist): String {
        val flags = listOf(checklist.sessionTime, checklist.keyLevel, checklist.marketStructure,
            checklist.trigger, checklist.stopLoss, checklist.takeProfit).joinToString(",") { if (it) "1" else "0" }
        return PREFIX + " " + flags + "\n" + notes.trim()
    }
    fun decode(value: String?): Pair<String, TradeChecklist> {
        if (value == null || !value.startsWith(PREFIX)) return (value.orEmpty() to TradeChecklist())
        val first = value.lineSequence().firstOrNull().orEmpty()
        val flags = first.removePrefix(PREFIX).trim().split(",")
        if (flags.size != 6 || flags.any { it != "0" && it != "1" }) return value to TradeChecklist()
        return value.substringAfter('\n', "").trim() to TradeChecklist(
            sessionTime = flags[0] == "1", keyLevel = flags[1] == "1", marketStructure = flags[2] == "1",
            trigger = flags[3] == "1", stopLoss = flags[4] == "1", takeProfit = flags[5] == "1",
        )
    }
}
