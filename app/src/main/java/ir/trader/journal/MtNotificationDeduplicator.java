package ir.trader.journal;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Stable, privacy-preserving identity for a MetaTrader notification event. */
final class MtNotificationDeduplicator {
    private static final Pattern ACCOUNT = Pattern.compile("^\\s*'(\\d+)'\\s*:");
    private static final Pattern DEAL = Pattern.compile("(?i)\\bdeal\\s+#(\\d+)\\b");
    private static final Pattern ORDER = Pattern.compile("(?i)\\b(added|cancelled|canceled|modified|expired)\\s+order\\s+#(\\d+)\\b");

    private MtNotificationDeduplicator() { }

    static String fingerprint(String packageName, String server, String notificationKey,
                              int notificationId, String tag, long eventTime, String text) {
        String body = text == null ? "" : text.trim().replaceAll("\\s+", " ");
        Matcher accountMatcher = ACCOUNT.matcher(body);
        String account = accountMatcher.find() ? accountMatcher.group(1) : "";
        Matcher dealMatcher = DEAL.matcher(body);
        Matcher orderMatcher = ORDER.matcher(body);
        String event;
        if (dealMatcher.find()) {
            event = "deal|" + account + "|" + dealMatcher.group(1);
        } else if (orderMatcher.find()) {
            event = "order|" + account + "|" + orderMatcher.group(1).toLowerCase(Locale.ROOT)
                    + "|" + orderMatcher.group(2) + "|" + body;
        } else {
            // For position modifications and other supported formats, retain Android's stable
            // notification identity plus the payload and event time to distinguish updates.
            event = "notification|" + safe(notificationKey) + "|" + notificationId + "|"
                    + safe(tag) + "|" + eventTime + "|" + body;
        }
        return "v1:" + sha256(safe(packageName) + "\n" + safe(server) + "\n" + event);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder(digest.length * 2);
            for (byte b : digest) out.append(String.format(Locale.ROOT, "%02x", b & 0xff));
            return out.toString();
        } catch (Exception impossible) {
            throw new IllegalStateException("SHA-256 unavailable", impossible);
        }
    }
}
