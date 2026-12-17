package org.lemanoman;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TimerTrayTest {

    @Test
    void iconShowsTheUnitsThatMatter() {
        assertEquals(List.of("23h", "59"), TimerTray.iconLines(86399));
        assertEquals(List.of("1h", "00"), TimerTray.iconLines(3600));
        assertEquals(List.of("59"), TimerTray.iconLines(3599));
        assertEquals(List.of("1"), TimerTray.iconLines(60));
        assertEquals(List.of("59"), TimerTray.iconLines(59));
    }
}
