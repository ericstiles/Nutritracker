package com.nutritrack.app.streak;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StreakCalculator {

    private StreakCalculator() {}

    /**
     * Returns the current consecutive-day streak from a pre-sorted date list.
     *
     * Grace period: if today has no entry but yesterday does, yesterday becomes the anchor.
     * Future-dated entries are excluded because the anchor can never be a future date.
     *
     * @param sortedDatesDesc dates in "yyyy-MM-dd" format, newest first, may be empty
     * @param today           today's local date in "yyyy-MM-dd" format
     * @return streak count (0 if no anchor found)
     */
    public static int calculate(List<String> sortedDatesDesc, String today) {
        if (sortedDatesDesc == null || sortedDatesDesc.isEmpty()) {
            return 0;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String yesterday = previousDay(sdf, today);

        // Determine anchor: today if present, else yesterday (grace period)
        String anchor = null;
        if (sortedDatesDesc.contains(today)) {
            anchor = today;
        } else if (yesterday != null && sortedDatesDesc.contains(yesterday)) {
            anchor = yesterday;
        }
        if (anchor == null) {
            return 0;
        }

        // Walk backward from anchor counting consecutive days
        int count = 1;
        String prev = anchor;
        boolean anchorFound = false;
        for (String date : sortedDatesDesc) {
            if (!anchorFound) {
                if (date.equals(anchor)) {
                    anchorFound = true;
                }
                continue;
            }
            String expectedPrev = previousDay(sdf, prev);
            if (date.equals(expectedPrev)) {
                count++;
                prev = date;
            } else {
                break;
            }
        }
        return count;
    }

    private static String previousDay(SimpleDateFormat sdf, String date) {
        try {
            Calendar cal = Calendar.getInstance();
            cal.setTime(sdf.parse(date));
            cal.add(Calendar.DAY_OF_YEAR, -1);
            return sdf.format(cal.getTime());
        } catch (ParseException e) {
            return null;
        }
    }
}
