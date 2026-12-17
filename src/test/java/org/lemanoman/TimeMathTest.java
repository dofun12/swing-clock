package org.lemanoman;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimeMathTest {

    private static String diff(String a, String b) {
        return TimeMath.humanDifference(LocalDateTime.parse(a), LocalDateTime.parse(b));
    }

    @Test
    void differenceUsesEveryUnit() {
        assertEquals("1 year, 2 months, 3 days, 4 hours, 5 minutes and 6 seconds",
                diff("2024-01-01T00:00:00", "2025-03-04T04:05:06"));
    }

    @Test
    void differenceIgnoresOrder() {
        assertEquals("1 day and 1 hour", diff("2026-12-18T13:00:00", "2026-12-17T12:00:00"));
    }

    @Test
    void differenceHandlesMonthEndsAndLeapDays() {
        assertEquals("1 month and 1 day", diff("2026-01-31T00:00:00", "2026-03-01T00:00:00"));
        assertEquals("2 days", diff("2024-02-28T00:00:00", "2024-03-01T00:00:00"));
        assertEquals("1 day", diff("2026-02-28T00:00:00", "2026-03-01T00:00:00"));
    }

    @Test
    void differenceBorrowsAcrossMidnight() {
        assertEquals("2 hours", diff("2026-12-31T23:00:00", "2027-01-01T01:00:00"));
    }

    @Test
    void equalDatesAreZero() {
        assertEquals("0 seconds", diff("2026-12-17T12:00:00", "2026-12-17T12:00:00"));
    }

    @Test
    void durationStopsAtDays() {
        assertEquals("400 days and 1 minute", TimeMath.humanDuration(Duration.ofDays(400).plusMinutes(1)));
    }

    @Test
    void nextOccurrenceIsTodayOrTomorrow() {
        ZonedDateTime now = ZonedDateTime.parse("2026-12-31T14:30:20-03:00[America/Sao_Paulo]");
        assertEquals("2026-12-31T18:00", next(now, 18, 0));
        assertEquals("2027-01-01T09:00", next(now, 9, 0));
        assertEquals("2027-01-01T14:30", next(now, 14, 30));
    }

    private static String next(ZonedDateTime now, int hour, int minute) {
        return TimeMath.nextOccurrence(now, LocalTime.of(hour, minute)).toLocalDateTime().toString();
    }

    @Test
    void countdownRoundsUpAndNeverGoesNegative() {
        assertEquals("01:01:01", TimeMath.countdown(Duration.ofSeconds(3661)));
        assertEquals("00:00:01", TimeMath.countdown(Duration.ofMillis(1)));
        assertEquals("00:00:00", TimeMath.countdown(Duration.ZERO));
        assertEquals("00:00:00", TimeMath.countdown(Duration.ofSeconds(-5)));
    }
}
