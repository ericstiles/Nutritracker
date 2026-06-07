package com.nutritrack.app.streak;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class StreakCalculatorTest {

    @Test
    public void emptyList_returnsZero() {
        assertEquals(0, StreakCalculator.calculate(Collections.emptyList(), "2026-06-07"));
    }

    @Test
    public void nullList_returnsZero() {
        assertEquals(0, StreakCalculator.calculate(null, "2026-06-07"));
    }

    @Test
    public void noAnchor_returnsZero() {
        // Most recent entry is 3 days ago — no entry today or yesterday
        List<String> dates = Arrays.asList("2026-06-04", "2026-06-03");
        assertEquals(0, StreakCalculator.calculate(dates, "2026-06-07"));
    }

    @Test
    public void todayAnchor_threeConsecutiveDays_returnsThree() {
        List<String> dates = Arrays.asList("2026-06-07", "2026-06-06", "2026-06-05");
        assertEquals(3, StreakCalculator.calculate(dates, "2026-06-07"));
    }

    @Test
    public void yesterdayAnchor_gracePeriod_fiveConsecutiveDays_returnsFive() {
        // No entry today — grace period: anchor = yesterday
        List<String> dates = Arrays.asList("2026-06-06", "2026-06-05", "2026-06-04", "2026-06-03", "2026-06-02");
        assertEquals(5, StreakCalculator.calculate(dates, "2026-06-07"));
    }

    @Test
    public void gapInRun_onlyRecentConsecutiveCount() {
        // Today present, then gap — only today counts
        List<String> dates = Arrays.asList("2026-06-07", "2026-06-04", "2026-06-03");
        assertEquals(1, StreakCalculator.calculate(dates, "2026-06-07"));
    }

    @Test
    public void futureEntriesIgnored_anchorIsToday() {
        // Future date comes first in list (newest-first), then today, then consecutive
        List<String> dates = Arrays.asList("2026-06-10", "2026-06-07", "2026-06-06");
        // Anchor = today (2026-06-07), future date is before anchor in loop → skipped
        assertEquals(2, StreakCalculator.calculate(dates, "2026-06-07"));
    }

    @Test
    public void streakOfFive_returnsExactlyFive() {
        List<String> dates = Arrays.asList("2026-06-07", "2026-06-06", "2026-06-05", "2026-06-04", "2026-06-03");
        assertEquals(5, StreakCalculator.calculate(dates, "2026-06-07"));
    }

    @Test
    public void streakOfSix_returnsExactlySix() {
        List<String> dates = Arrays.asList("2026-06-07", "2026-06-06", "2026-06-05", "2026-06-04", "2026-06-03", "2026-06-02");
        assertEquals(6, StreakCalculator.calculate(dates, "2026-06-07"));
    }

    @Test
    public void todayOnly_returnsOne() {
        List<String> dates = Collections.singletonList("2026-06-07");
        assertEquals(1, StreakCalculator.calculate(dates, "2026-06-07"));
    }
}
