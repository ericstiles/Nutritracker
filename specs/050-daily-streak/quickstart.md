# Quickstart: Daily Activity Streak Counter

**Feature**: 050-daily-streak  
**Date**: 2026-06-07

---

## Overview

This document shows the end-to-end integration scenario for the streak feature. Each scenario exercises the spec's acceptance criteria in isolation so they can be validated independently.

---

## Scenario 1: Three independent streaks with fire on one (US1 + US2)

**Spec reference**: US1 Acceptance Scenario 1, US2 Acceptance Scenario 1

**Setup**:
```java
// Insert food for 5 consecutive days ending today
for (int i = 4; i >= 0; i--) {
    String date = dateMinusDays(today, i);
    foodEntryDao.insert(date, "Coffee", 1.0, MealCategory.BREAKFAST);
}

// Insert exercise for 2 consecutive days ending today
for (int i = 1; i >= 0; i--) {
    String date = dateMinusDays(today, i);
    workoutEntryDao.insert(new WorkoutEntry(date, WorkoutType.BURPEES, "20"));
}

// Insert weight for 8 consecutive days ending today
for (int i = 7; i >= 0; i--) {
    String date = dateMinusDays(today, i);
    dailySnapshotDao.saveWeight(date, 180.0);
}
```

**Expected streak display**: `5 / 2 / 8🔥`

- Food: 5 (no fire — threshold is strictly > 5)
- Exercise: 2 (no fire)
- Weight: 8 (fire — 8 > 5)

---

## Scenario 2: Zero streaks with no entries

**Spec reference**: US1 Acceptance Scenario 2

**Setup**: Empty database — no inserts.

**Expected streak display**: `0 / 0 / 0`

---

## Scenario 3: Food streak broken mid-run

**Spec reference**: US1 Acceptance Scenario 4

**Setup**:
```java
// Log food 3 days ago and today; skip the 2 days in between
foodEntryDao.insert(dateMinusDays(today, 3), "Eggs", 2.0, MealCategory.BREAKFAST);
foodEntryDao.insert(today, "Coffee", 1.0, MealCategory.BREAKFAST);
```

**Expected streak display**: `1 / 0 / 0`

- Food streak is 1 because the most recent consecutive run starting from today is only today (gap exists between today and 3 days ago).

---

## Scenario 4: Grace period — no entry today, yesterday preserved

**Spec reference**: FR-005; edge case "What if the user hasn't logged food today?"

**Setup**:
```java
// Log food yesterday and the 4 days before that (5 total), but NOT today
for (int i = 5; i >= 1; i--) {
    String date = dateMinusDays(today, i);
    foodEntryDao.insert(date, "Coffee", 1.0, MealCategory.BREAKFAST);
}
```

**Expected streak display**: `5 / 0 / 0`

- Anchor = yesterday (today has no food entry).
- Streak walks backward from yesterday: 5 consecutive days.

---

## Scenario 5: Fire threshold boundary — exactly 5 vs. 6

**Spec reference**: US2 Acceptance Scenarios 1–4

| Streak count | Expected display |
|---|---|
| 5 | `5` (no fire) |
| 6 | `6🔥` |

**Setup for count = 6**:
```java
for (int i = 5; i >= 0; i--) {
    workoutEntryDao.insert(new WorkoutEntry(dateMinusDays(today, i), WorkoutType.BURPEES, "20"));
}
```

**Expected**: `0 / 6🔥 / 0`

---

## Scenario 6: Delete last entry for a day — streak drops on next load

**Spec reference**: FR-010; SC-005

**Setup**:
```java
// Log food for 3 consecutive days
for (int i = 2; i >= 0; i--) {
    foodEntryDao.insert(dateMinusDays(today, i), "Coffee", 1.0, MealCategory.BREAKFAST);
}
// Verify streak = 3, then delete today's only food entry
foodEntryDao.deleteAllForDate(today);
// Reload dashboard (onResume triggers loadStreaks)
```

**Expected**: Food streak drops from 3 → 2 (yesterday becomes the anchor; today is gone).

---

## Helper: Date arithmetic

```java
private String dateMinusDays(String today, int days) {
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    Calendar cal = Calendar.getInstance();
    try {
        cal.setTime(sdf.parse(today));
    } catch (ParseException e) {
        throw new RuntimeException(e);
    }
    cal.add(Calendar.DAY_OF_YEAR, -days);
    return sdf.format(cal.getTime());
}
```

---

## Integration with Dashboard

1. `DashboardActivity.showDashboard()` calls `loadStreaks()` (initial load).
2. `DashboardActivity.onResume()` calls `loadStreaks()` (every return to dashboard).
3. `loadStreaks()` runs on a background thread, calls `StreakDao` → `StreakCalculator`, then `runOnUiThread` sets `textStreak.setText(buildStreakText(counts))`.
4. While streaks load, `textStreak` shows an empty string (no spinner needed — query is fast).
