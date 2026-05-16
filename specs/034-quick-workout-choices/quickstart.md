# Quickstart: Add Quick Workout Choices

**Date**: 2026-05-14

## Manual Test Scenarios

### Scenario 1 — Log a Quick Rep Pushup

1. Open the app and navigate to Add Workout.
2. Open the workout type spinner.
3. Verify "Quick Rep Pushup" appears in the list alongside all existing types.
4. Select "Quick Rep Pushup".
5. Verify the input field accepts only whole numbers.
6. Enter `15`.
7. Tap Save.
8. Open Google Sheets → Workouts tab.
9. Verify the new row: today's date | "Quick Rep Pushup" | "15".

### Scenario 2 — Log a Quick Rep Light Squat

1. Open Add Workout.
2. Select "Quick Rep Light Squat" from the spinner.
3. Enter `20`.
4. Tap Save.
5. Verify in Sheets: today's date | "Quick Rep Light Squat" | "20".

### Scenario 3 — Zero count rejected

1. Select "Quick Rep Pushup".
2. Enter `0`.
3. Tap Save.
4. Verify an error message appears and no row is added to Sheets.

### Scenario 4 — Empty count rejected

1. Select "Quick Rep Light Squat".
2. Leave the count field empty.
3. Tap Save.
4. Verify an error message appears and no row is added to Sheets.

### Scenario 5 — Existing types unaffected

1. Log a Walking workout (e.g., 2.5 miles) — verify it saves correctly.
2. Log a Burpees workout (e.g., 30) — verify it saves correctly.
3. Confirm no regressions.

## Running Unit Tests

```bash
./gradlew testDebugUnitTest --tests "com.nutritrack.app.model.WorkoutTypeTest"
./gradlew testDebugUnitTest --tests "com.nutritrack.app.ui.AddWorkoutActivityTest"
```
