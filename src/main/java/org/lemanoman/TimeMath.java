package org.lemanoman;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Date and time calculations, kept free of Swing so they can be unit tested. */
final class TimeMath {

    private TimeMath() {
    }

    /** The next moment the wall clock shows {@code time}: today, or tomorrow if it has already passed. */
    static ZonedDateTime nextOccurrence(ZonedDateTime now, LocalTime time) {
        ZonedDateTime today = now.with(time);
        return today.isAfter(now) ? today : now.plusDays(1).with(time);
    }

    /** Whole seconds, rounded up so that zero is only reached once the time is really over. */
    static long secondsLeft(Duration left) {
        return left.isNegative() ? 0 : left.plusNanos(999_999_999).getSeconds();
    }

    /** Formats the {@link #secondsLeft} as HH:MM:SS. */
    static String countdown(Duration left) {
        long seconds = secondsLeft(left);
        return "%02d:%02d:%02d".formatted(seconds / 3600, seconds / 60 % 60, seconds % 60);
    }

    /** Calendar difference in years, months, days, etc. The order of the two dates does not matter. */
    static String humanDifference(LocalDateTime a, LocalDateTime b) {
        LocalDateTime from = a.isBefore(b) ? a : b;
        LocalDateTime to = a.isBefore(b) ? b : a;
        long months = ChronoUnit.MONTHS.between(from, to);
        return describe(months, Duration.between(from.plusMonths(months), to));
    }

    /** Exact length using days as the largest unit, because months and years vary in length. */
    static String humanDuration(Duration duration) {
        return describe(0, duration);
    }

    private static String describe(long months, Duration rest) {
        List<String> parts = new ArrayList<>();
        addPart(parts, months / 12, "year");
        addPart(parts, months % 12, "month");
        addPart(parts, rest.toDays(), "day");
        addPart(parts, rest.toHoursPart(), "hour");
        addPart(parts, rest.toMinutesPart(), "minute");
        addPart(parts, rest.toSecondsPart(), "second");
        if (parts.isEmpty()) {
            return "0 seconds";
        }
        String last = parts.removeLast();
        return parts.isEmpty() ? last : String.join(", ", parts) + " and " + last;
    }

    private static void addPart(List<String> parts, long amount, String unit) {
        if (amount != 0) {
            parts.add(amount + " " + unit + (amount == 1 ? "" : "s"));
        }
    }
}
