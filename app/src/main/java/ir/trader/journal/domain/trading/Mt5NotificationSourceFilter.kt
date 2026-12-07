package ir.trader.journal.domain.trading

/**
 * Exact Android package allowlist for MetaTrader mobile notifications.
 * Display names and substring matches are deliberately not used as package identity.
 */
object Mt5NotificationSourceFilter {
    private val supportedPackages = setOf(
        "net.metaquotes.metatrader5",
        "net.metaquotes.metatrader4",
    )

    fun accepts(packageName: String): Boolean = packageName in supportedPackages
}
