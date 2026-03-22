# Quickstart: Custom Page Title Bar — Integration Scenarios

**Feature**: 013-page-title-bar | **Date**: 2026-03-22

## Scenario 1: Back Arrow on Edit Entries

**Flow**: Dashboard → Edit Entries → back arrow → Dashboard

1. Launch app; reach Dashboard.
2. Tap "Edit Entries" button.
3. **Verify**: "Edit Entries" appears as the title in the title bar (not "NutriTrack").
4. **Verify**: A left-pointing arrow appears to the left of the title.
5. Tap the back arrow.
6. **Verify**: Dashboard is shown.

---

## Scenario 2: Dynamic Title on Meal Detail

**Flow**: Dashboard → Breakfast chip → MealDetail titled "Breakfast" → back

1. Launch app; reach Dashboard.
2. Tap the "Breakfast" chip.
3. **Verify**: MealDetailActivity title bar shows "Breakfast".
4. **Verify**: A left-pointing arrow appears.
5. Tap the back arrow.
6. **Verify**: Dashboard is shown.
7. Repeat for "Lunch", "Dinner", "Snack 1", etc. — title must match the chip label.

---

## Scenario 3: Hardware Back Button Equivalence

**Flow**: Open any secondary screen → press hardware/system back → same result as back arrow

1. Navigate to Settings.
2. Press the device hardware back button.
3. **Verify**: Navigates back to the previous screen (same as tapping the arrow).

---

## Scenario 4: Action Bar Absent on Secondary Screens

**Flow**: Check all 8 secondary screens for absence of system action bar

1. Open each of the 8 secondary activities.
2. **Verify**: No Android system action bar (containing "NutriTrack") is visible above the custom title bar on any screen.
3. **Verify**: Dashboard still shows the action bar with "NutriTrack" (out of scope).

---

## Scenario 5: Compact Title Bar Height

**Flow**: Visual check on all screens

1. Open any secondary screen.
2. **Verify**: The title bar row takes no more vertical space than a standard toolbar (~56dp).
3. **Verify**: The content below the title bar (form fields, list items, etc.) starts immediately after the title bar with no large gap.

---

## Scenario 6: Scan Label Screen

**Flow**: Add Food → Scan Label → back arrow → Add Food to List

1. Navigate to Add Food to List.
2. Tap "Scan Label".
3. **Verify**: Title bar with "Scan Label" and back arrow is visible at the top of the black camera screen.
4. Tap the back arrow.
5. **Verify**: Returns to Add Food to List.
