package ir.trader.journal;

/** Exact allowlist for official MetaQuotes Android trading applications. */
final class MtNotificationPackagePolicy {
    private MtNotificationPackagePolicy() { }

    static boolean isSupported(String packageName) {
        return "net.metaquotes.metatrader5".equals(packageName)
                || "net.metaquotes.metatrader4".equals(packageName);
    }
}
