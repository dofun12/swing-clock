package org.lemanoman;

import java.time.LocalTime;

/** A time of day being typed digit by digit, such as 1830 for 18:30. Impossible digits are ignored. */
final class TimeEntry {

    private String digits = "";

    void type(char c) {
        if (c == ':' && digits.length() == 1) {
            digits = "0" + digits;
        } else if (c >= '0' && c <= '9') {
            switch (digits.length()) {
                case 0 -> digits = c <= '2' ? "" + c : "0" + c; // 9 can only mean 09
                case 1 -> append(c, digits.equals("2") ? '3' : '9');
                case 2 -> append(c, '5');
                case 3 -> append(c, '9');
                default -> { }
            }
        }
    }

    private void append(char c, char max) {
        if (c <= max) {
            digits += c;
        }
    }

    void backspace() {
        if (!digits.isEmpty()) {
            digits = digits.substring(0, digits.length() - 1);
        }
    }

    boolean isEmpty() {
        return digits.isEmpty();
    }

    boolean isComplete() {
        return digits.length() == 4;
    }

    /** The time typed so far, taking missing digits as zero: 9 is 09:00 and 183 is 18:30. */
    LocalTime toTime() {
        String hhmm = ((digits.length() == 1 ? "0" : "") + digits + "0000").substring(0, 4);
        return LocalTime.of(Integer.parseInt(hhmm.substring(0, 2)), Integer.parseInt(hhmm.substring(2)));
    }

    /** For display, with an underscore for each digit still missing. */
    @Override
    public String toString() {
        String slots = (digits + "____").substring(0, 4);
        return slots.substring(0, 2) + ":" + slots.substring(2);
    }
}
