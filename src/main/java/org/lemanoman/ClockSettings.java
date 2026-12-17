package org.lemanoman;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.prefs.Preferences;

/** How the clock is displayed. Changes are saved at once and reported to the listeners. */
class ClockSettings {

    static final Locale DEFAULT_LOCALE = Locale.UK;
    static final String DEFAULT_TIME_PATTERN = "HH:mm";

    private static final String LOCALE_KEY = "clock.locale";
    private static final String TIME_PATTERN_KEY = "clock.timePattern";

    private final Preferences store;
    private final List<Runnable> listeners = new ArrayList<>();
    private Locale locale;
    private String timePattern;

    ClockSettings(Preferences store) {
        this.store = store;
        locale = Locale.forLanguageTag(store.get(LOCALE_KEY, DEFAULT_LOCALE.toLanguageTag()));
        timePattern = store.get(TIME_PATTERN_KEY, DEFAULT_TIME_PATTERN);
        if (!isValidTimePattern(timePattern)) {
            timePattern = DEFAULT_TIME_PATTERN;
        }
    }

    /** Whether the pattern is well formed, uses only date and time fields, and displays something. */
    static boolean isValidTimePattern(String pattern) {
        try {
            return !DateTimeFormatter.ofPattern(pattern).format(LocalDateTime.now()).isBlank();
        } catch (IllegalArgumentException | DateTimeException e) {
            return false;
        }
    }

    Locale locale() {
        return locale;
    }

    String timePattern() {
        return timePattern;
    }

    void setLocale(Locale newLocale) {
        if (!newLocale.equals(locale)) {
            locale = newLocale;
            store.put(LOCALE_KEY, newLocale.toLanguageTag());
            listeners.forEach(Runnable::run);
        }
    }

    void setTimePattern(String newPattern) {
        if (!isValidTimePattern(newPattern)) {
            throw new IllegalArgumentException("Invalid time pattern: " + newPattern);
        }
        if (!newPattern.equals(timePattern)) {
            timePattern = newPattern;
            store.put(TIME_PATTERN_KEY, newPattern);
            listeners.forEach(Runnable::run);
        }
    }

    void onChange(Runnable listener) {
        listeners.add(listener);
    }

    DateTimeFormatter timeFormatter() {
        return DateTimeFormatter.ofPattern(timePattern, locale);
    }

    DateTimeFormatter weekdayFormatter() {
        return DateTimeFormatter.ofPattern("EEEE", locale);
    }

    /** The long date in the order and wording usual for the locale. */
    DateTimeFormatter dateFormatter() {
        return DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale);
    }
}
