package org.lemanoman;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClockSettingsTest {

    private static final LocalDateTime AFTERNOON = LocalDateTime.of(2026, 12, 17, 15, 4, 5);

    // A throwaway node, so the tests never touch the real settings.
    private final Preferences store = Preferences.userRoot().node("swing-clock-test-" + UUID.randomUUID());
    private final ClockSettings settings = new ClockSettings(store);

    @AfterEach
    void removeStore() throws BackingStoreException {
        store.removeNode();
    }

    @Test
    void defaultsMatchTheOriginalClock() {
        assertEquals("15:04", settings.timeFormatter().format(AFTERNOON));
        assertEquals("Thursday", settings.weekdayFormatter().format(AFTERNOON));
        assertEquals("17 December 2026", settings.dateFormatter().format(AFTERNOON));
    }

    @Test
    void localeChangesWeekdayAndDate() {
        settings.setLocale(Locale.forLanguageTag("pt-BR"));
        assertEquals("quinta-feira", settings.weekdayFormatter().format(AFTERNOON));
        assertEquals("17 de dezembro de 2026", settings.dateFormatter().format(AFTERNOON));
    }

    @Test
    void changesAreReportedAndSurviveARestart() {
        int[] changes = {0};
        settings.onChange(() -> changes[0]++);
        settings.setLocale(Locale.US);
        settings.setTimePattern("hh:mm:ss a");
        settings.setTimePattern("hh:mm:ss a");
        assertEquals(2, changes[0]);

        ClockSettings reloaded = new ClockSettings(store);
        assertEquals(Locale.US, reloaded.locale());
        assertEquals("03:04:05 PM", reloaded.timeFormatter().format(AFTERNOON));
    }

    @Test
    void invalidPatternsAreRejected() {
        assertTrue(ClockSettings.isValidTimePattern("HH'h'mm"));
        for (String pattern : new String[]{"", "   ", "'", "hello", "HH:mm z"}) {
            assertFalse(ClockSettings.isValidTimePattern(pattern), pattern);
        }
        assertThrows(IllegalArgumentException.class, () -> settings.setTimePattern("hello"));
    }

    @Test
    void invalidStoredPatternFallsBackToDefault() {
        store.put("clock.timePattern", "hello");
        assertEquals("HH:mm", new ClockSettings(store).timePattern());
    }
}
