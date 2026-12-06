package ir.trader.journal;

import java.util.function.BiFunction;

/** Central policy for explicit consent to MT5 notification ingestion. */
final class AutoJournalSettings {
    static final String CONSENT_KEY = "auto_journal_consent";

    private AutoJournalSettings() { }

    static boolean isEnabled(BiFunction<String, Boolean, Boolean> preferenceReader) {
        return Boolean.TRUE.equals(preferenceReader.apply(CONSENT_KEY, false))
                && Boolean.TRUE.equals(preferenceReader.apply("auto_journal", false));
    }

    static boolean shouldCollectNotifications(boolean listenerPermissionGranted,
                                               BiFunction<String, Boolean, Boolean> preferenceReader) {
        return listenerPermissionGranted && isEnabled(preferenceReader);
    }

    static boolean shouldClearQueue(boolean userConfirmed) {
        return userConfirmed;
    }
}
