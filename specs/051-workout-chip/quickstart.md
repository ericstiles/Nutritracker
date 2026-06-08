# Quickstart: Dashboard Workout Chip

**Feature**: 051-workout-chip
**Date**: 2026-06-07

---

## Overview

This document shows the end-to-end integration scenario for the workout chip feature. Each scenario exercises the spec's acceptance criteria in isolation so they can be validated independently.

---

## Scenario 1: Chip is visible in the chip group (AC1 + AC3)

**Spec reference**: User Story 1, Acceptance Scenarios 1 and 3

**Setup**: Launch DashboardActivity (any date, daily view).

**Expected**:
- `chipDashWorkout` with text "Add Workout" is visible in the chip group above the date selector.
- No `btnAddWorkout` Button exists in the layout.

**Espresso check**:
```java
onView(withId(R.id.chipDashWorkout)).check(matches(isDisplayed()));
onView(withId(R.id.btnAddWorkout)).check(doesNotExist());
```

---

## Scenario 2: Tapping the chip launches AddWorkoutActivity (AC2)

**Spec reference**: User Story 1, Acceptance Scenario 2

**Setup**: Launch DashboardActivity. Tap `chipDashWorkout`.

**Expected**: `AddWorkoutActivity` starts with the currently selected date in `EXTRA_DATE`.

**Espresso check**:
```java
Intents.init();
onView(withId(R.id.chipDashWorkout)).perform(click());
intended(hasComponent(AddWorkoutActivity.class.getName()));
Intents.release();
```

---

## Scenario 3: Chip visible in weekly view (AC4)

**Spec reference**: User Story 1, Acceptance Scenario 4

**Setup**: Launch DashboardActivity, tap "Weekly" toggle.

**Expected**: `chipDashWorkout` remains visible.

**Espresso check**:
```java
onView(withId(R.id.btnWeekly)).perform(click());
onView(withId(R.id.chipDashWorkout)).check(matches(isDisplayed()));
```

---

## Integration with Dashboard

- The chip's `setOnClickListener` in `DashboardActivity.showDashboard()` launches `AddWorkoutActivity` with `intent.putExtra(AddWorkoutActivity.EXTRA_DATE, getSelectedTabName())` — identical to the removed button's handler.
- No other code paths are affected; the workout logging flow is unchanged.
