# Data Model: Add Quick Workout Choices

**Date**: 2026-05-14

## WorkoutType (enum — extended)

No new fields or relationships. Two constants added:

| Constant | Display Label | Input Kind |
|----------|--------------|------------|
| `QUICK_REP_PUSHUP` | "Quick Rep Pushup" | `COUNT` |
| `QUICK_REP_LIGHT_SQUAT` | "Quick Rep Light Squat" | `COUNT` |

Existing constants (unchanged):

| Constant | Display Label | Input Kind |
|----------|--------------|------------|
| `WALKING` | "Walking" | `MILES` |
| `ELLIPTICAL` | "Elliptical" | `MINUTES` |
| `WORKOUT` | "Workout" | `TEXT` |
| `PILATES` | "Pilates" | `MINUTES` |
| `BURPEES` | "Burpees" | `COUNT` |

## WorkoutEntry (unchanged)

Stores: `date` (String), `workoutType` (WorkoutType), `value` (String).
No changes needed — already handles any `WorkoutType` value.

## Workouts Sheet (unchanged)

Columns: date | type label | value.
New rows written for new types follow the same format. No schema change.
