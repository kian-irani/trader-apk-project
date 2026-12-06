package ir.trader.journal;

import org.junit.Test;
import static org.junit.Assert.*;

public class AutoJournalSettingsTest {
    @Test public void freshInstallDefaultsToOff() {
        assertFalse(AutoJournalSettings.isEnabled(false, false));
    }

    @Test public void legacyEnabledPreferenceWithoutConsentMigratesToOff() {
        assertFalse(AutoJournalSettings.isEnabled(false, true));
    }

    @Test public void explicitConsentAndEnabledPreferenceAllowIngestion() {
        assertTrue(AutoJournalSettings.isEnabled(true, true));
    }

    @Test public void explicitOptOutStopsIngestion() {
        assertFalse(AutoJournalSettings.isEnabled(true, false));
    }

    @Test public void queueCannotBeClearedWithoutConfirmation() {
        assertFalse(AutoJournalSettings.shouldClearQueue(false));
    }

    @Test public void queueCanBeClearedAfterExplicitConfirmation() {
        assertTrue(AutoJournalSettings.shouldClearQueue(true));
    }
}
