# Data Model: Add Burpees to Workout Choices

**Feature**: 033-burpees-workout  
**Date**: 2026-04-25

## Entities

### WorkoutInputKind (extended)

Enum — `com.nutritrack.app.model.WorkoutInputKind`

| Value | Meaning | Input Type |
|-------|---------|------------|
| MILES | Distance in miles | numberDecimal |
| MINUTES | Duration in minutes | numberDecimal |
| TEXT | Free-form notes | text |
| **COUNT** *(new)* | **Integer repetition count** | **number (integers only)** |

### WorkoutType (extended)

Enum — `com.nutritrack.app.model.WorkoutType`

| Value | displayLabel | inputKind |
|-------|-------------|-----------|
| WALKING | Walking | MILES |
| ELLIPTICAL | Elliptical | MINUTES |
| WORKOUT | Workout | TEXT |
| PILATES | Pilates | MINUTES |
| **BURPEES** *(new)* | **Burpees** | **COUNT** |

### WorkoutEntry (unchanged)

Immutable value object — `com.nutritrack.app.model.WorkoutEntry`

| Field | Type | Description |
|-------|------|-------------|
| date | String | ISO date (e.g., "2026-04-25") |
| workoutType | WorkoutType | Enum value (BURPEES for this feature) |
| value | String | Plain integer string (e.g., "50") |

**Validation rules (for COUNT kind)**:
- `value` must not be empty (existing check)
- `value` parsed as integer must be > 0 (new check)

## UI Contract

`AddWorkoutActivity.updateInputField(COUNT)`:
- Hint: "Count" (string resource `workout_label_count`)
- InputType: `InputType.TYPE_CLASS_NUMBER` (integers only, no decimal flag)

`AddWorkoutActivity.onSaveClicked()` for COUNT:
- Reject empty → show `workout_error_empty_value`
- Reject zero → show `workout_error_zero_count` (new string)
- Accept positive integer → append to Workouts sheet
