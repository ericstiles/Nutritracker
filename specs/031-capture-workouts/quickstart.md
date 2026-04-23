# Quickstart: Capture Workouts

**Branch**: `031-capture-workouts` | **Date**: 2026-04-21

## Manual Test Scenarios

These scenarios verify each acceptance criterion from the spec without a device emulator.

---

### Scenario 1 — "Add Workout" button visible on meal detail screen

1. Open the app and sign in.
2. Tap any meal chip on the dashboard (e.g., Breakfast).
3. **Verify**: The meal detail screen shows an "Add Workout" button alongside the existing "Add Food" and Cancel buttons.

---

### Scenario 2 — Workout type list shows all four types

1. From the meal detail screen, tap "Add Workout".
2. **Verify**: The workout entry screen opens showing a spinner (or list) with: Walking, Elliptical, Workout, Pilates.

---

### Scenario 3 — Walking shows miles input (decimal)

1. Open the workout entry screen.
2. Select "Walking".
3. **Verify**: The input field is labeled "Miles" and accepts decimal input (keyboard shows numeric with decimal point). Tap the field and type "2.5" — it is accepted.

---

### Scenario 4 — Elliptical/Pilates shows minutes input

1. Open the workout entry screen.
2. Select "Elliptical".
3. **Verify**: The input field is labeled "Minutes" and accepts decimal input.
4. Switch to "Pilates".
5. **Verify**: Same label and input type. Field value is cleared on switch.

---

### Scenario 5 — Workout (general) shows free-text input

1. Open the workout entry screen.
2. Select "Workout".
3. **Verify**: The input field is labeled "Notes" and accepts any text input.

---

### Scenario 6 — Successful save writes row to Workouts sheet

1. Navigate to today on the dashboard.
2. Tap a meal chip → tap "Add Workout".
3. Select "Walking", enter "3.0", tap "Save".
4. **Verify**: Save completes without error. A toast or success indicator is shown.
5. Open the Google Sheet and navigate to the "Workouts" tab.
6. **Verify**: A new row appears with: A=today's date (e.g. "4/21"), B="Walking", C="3.0".

---

### Scenario 7 — Save for a past date uses selected date

1. On the dashboard, navigate to yesterday using the back arrow.
2. Tap a meal chip → tap "Add Workout".
3. Select "Pilates", enter "45", tap "Save".
4. **Verify**: The Workouts sheet row has yesterday's date in column A, not today's.

---

### Scenario 8 — Empty value is blocked with validation message

1. Open the workout entry screen.
2. Select any workout type. Leave the value field empty.
3. Tap "Save".
4. **Verify**: No row is written to the sheet. A validation message appears (e.g., "Please enter a value").

---

### Scenario 9 — Multiple workouts on the same day produce multiple rows

1. Log "Walking / 2.0" for today.
2. Return to the meal detail screen.
3. Tap "Add Workout" again.
4. Log "Elliptical / 30", tap "Save".
5. **Verify**: The Workouts sheet now has two rows with today's date — one for Walking, one for Elliptical.

---

### Scenario 10 — Network error re-enables Save button

1. Disable Wi-Fi/cellular on the device.
2. Open the workout entry screen, enter a value, tap "Save".
3. **Verify**: An error message is shown (e.g., "Failed to save. Please try again.") and the Save button becomes tappable again.
