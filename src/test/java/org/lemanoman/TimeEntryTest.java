package org.lemanoman;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeEntryTest {

    private static TimeEntry typed(String keys) {
        TimeEntry entry = new TimeEntry();
        keys.chars().forEach(c -> entry.type((char) c));
        return entry;
    }

    @Test
    void fourDigitsMakeACompleteTime() {
        assertTrue(typed("1830").isComplete());
        assertEquals(LocalTime.of(18, 30), typed("1830").toTime());
        assertEquals(LocalTime.of(18, 30), typed("18:30").toTime());
    }

    @Test
    void singleDigitHoursWork() {
        assertEquals("09:30", typed("930").toString());
        assertEquals("01:30", typed("1:30").toString());
    }

    @Test
    void impossibleDigitsAreIgnored() {
        assertEquals("2_:__", typed("2x9").toString());
        assertEquals("23:__", typed("2379").toString());
        assertEquals("18:30", typed("18305").toString());
    }

    @Test
    void missingDigitsCountAsZero() {
        assertFalse(typed("18").isComplete());
        assertEquals(LocalTime.of(1, 0), typed("1").toTime());
        assertEquals(LocalTime.of(18, 0), typed("18").toTime());
        assertEquals(LocalTime.of(18, 30), typed("183").toTime());
    }

    @Test
    void backspaceRemovesTheLastDigit() {
        TimeEntry entry = typed("18");
        entry.backspace();
        assertEquals("1_:__", entry.toString());
        entry.backspace();
        entry.backspace();
        assertTrue(entry.isEmpty());
    }
}
