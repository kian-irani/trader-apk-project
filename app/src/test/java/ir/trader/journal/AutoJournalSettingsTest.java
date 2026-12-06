package ir.trader.journal;

import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import static org.junit.Assert.*;

public class AutoJournalSettingsTest {
    private BiFunction<String, Boolean, Boolean> reader(Map<String, Boolean> stored) {
        return (key, fallback) -> stored.getOrDefault(key, fallback);
    }

    @Test public void freshInstallDefaultsToOff() {
        assertFalse(AutoJournalSettings.isEnabled(reader(new HashMap<>())));
    }

    @Test public void legacyEnabledPreferenceWithoutConsentMigratesToOff() {
        Map<String, Boolean> legacy = new HashMap<>();
        legacy.put("auto_journal", true);
        assertFalse(AutoJournalSettings.isEnabled(reader(legacy)));
    }

    @Test public void explicitConsentAndEnabledPreferenceAllowIngestion() {
        Map<String, Boolean> stored = new HashMap<>();
        stored.put(AutoJournalSettings.CONSENT_KEY, true);
        stored.put("auto_journal", true);
        assertTrue(AutoJournalSettings.isEnabled(reader(stored)));
    }

    @Test public void explicitOptOutStopsIngestion() {
        Map<String, Boolean> stored = new HashMap<>();
        stored.put(AutoJournalSettings.CONSENT_KEY, true);
        stored.put("auto_journal", false);
        assertFalse(AutoJournalSettings.isEnabled(reader(stored)));
    }

    @Test public void persistedConsentSurvivesProcessRecreation() {
        Map<String, Boolean> durableStore = new HashMap<>();
        durableStore.put(AutoJournalSettings.CONSENT_KEY, true);
        durableStore.put("auto_journal", true);

        assertTrue(AutoJournalSettings.isEnabled(reader(durableStore)));
        // A new preference reader models a new Activity/Service process after restart.
        assertTrue(AutoJournalSettings.isEnabled(reader(durableStore)));
    }

    @Test public void listenerPermissionAloneDoesNotEnableIngestion() {
        Map<String, Boolean> stored = new HashMap<>();
        assertFalse(AutoJournalSettings.shouldCollectNotifications(true, reader(stored)));
    }

    @Test public void ingestionStillRequiresListenerPermissionAfterOptIn() {
        Map<String, Boolean> stored = new HashMap<>();
        stored.put(AutoJournalSettings.CONSENT_KEY, true);
        stored.put("auto_journal", true);
        assertFalse(AutoJournalSettings.shouldCollectNotifications(false, reader(stored)));
    }

    @Test public void queueCannotBeClearedWithoutConfirmation() {
        assertFalse(AutoJournalSettings.shouldClearQueue(false));
    }

    @Test public void queueCanBeClearedAfterExplicitConfirmation() {
        assertTrue(AutoJournalSettings.shouldClearQueue(true));
    }
}
