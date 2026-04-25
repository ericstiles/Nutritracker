# Quickstart: Add Burpees to Workout Choices

**Feature**: 033-burpees-workout  
**Date**: 2026-04-25

## Manual Test Scenario

1. Launch the app and navigate to the Dashboard.
2. Tap "Add Workout".
3. Verify "Burpees" appears in the workout type spinner alongside Walking, Elliptical, Workout, Pilates.
4. Select "Burpees" — the input field hint should change to "Count" and the keyboard should be numeric (integers only).
5. Enter "50" and tap Save — a toast should confirm the save and the screen should close.
6. Verify the Workouts sheet contains a new row: [today's date], "Burpees", "50".

## Edge Case Tests

- **Empty count**: Select Burpees, tap Save without entering anything → error "Value cannot be empty" shown, nothing saved.
- **Zero count**: Select Burpees, enter "0", tap Save → error shown, nothing saved.
- **Large count**: Select Burpees, enter "99999", tap Save → accepted and saved normally.
- **Decimal attempt**: Select Burpees, attempt to type "50.5" → decimal point should not be enterable (keyboard is integers-only).
- **Switch types**: Select Burpees, then switch to Walking → input resets, hint changes to miles, decimal keyboard appears.

## Regression Tests

- Walking/Elliptical/Workout/Pilates: each should still save normally after Burpees is added.
