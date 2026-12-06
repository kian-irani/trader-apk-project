package ir.trader.journal;

/** Central policy for explicit consent to MT5 notification ingestion. */
final class AutoJournalSettings {
    static final String CONSENT_KEY = "auto_journal_consent";

    private AutoJournalSettings() { }

    static boolean isEnabled(boolean explicitConsent, boolean enabled) {
        return explicitConsent && enabled;
    }

    static boolean shouldClearQueue(boolean userConfirmed) {
        return userConfirmed;
    }
}
