# Quickstart: Green Toolbar with Back Navigation on Manage Food List Screen

**Feature**: 066-manage-food-toolbar
**Date**: 2026-06-13

## Integration Scenarios

### Scenario 1 — Green toolbar with back arrow appears on screen open

**Steps**:
1. Launch app, sign in
2. Tap "Manage Food List" button on the dashboard
3. `ManageFoodListActivity` opens

**Expected**: Green action bar visible at top of screen; left-pointing back chevron visible on the left; title "Manage Food List" displayed.

---

### Scenario 2 — Tapping back arrow returns to dashboard

**Steps**:
1. On Manage Food List screen
2. Tap the back arrow in the green toolbar

**Expected**: `ManageFoodListActivity` finishes; dashboard is restored to foreground.

---

### Scenario 3 — Device back button returns to dashboard (unchanged behavior)

**Steps**:
1. On Manage Food List screen
2. Press device back button or use back gesture

**Expected**: Same result as Scenario 2 — dashboard restored.

---

### Scenario 4 — Toolbar style matches MealDetailActivity

**Steps**:
1. From dashboard, tap any meal chip → note green toolbar color and back arrow style
2. Navigate back to dashboard
3. Tap "Manage Food List" → observe toolbar

**Expected**: Green color, back arrow style, and title placement are visually consistent between `MealDetailActivity` and `ManageFoodListActivity`.

---

## Boundary Conditions

| Condition | Expected Behavior |
|-----------|-------------------|
| Action bar returned as null by `getSupportActionBar()` | No crash; guard with null check |
| Back tapped while delete dialog is open | Dialog dismisses first (standard Android behavior); Activity does not finish until dialog is dismissed |
