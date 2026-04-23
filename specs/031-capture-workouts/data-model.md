# Data Model: Capture Workouts

**Branch**: `031-capture-workouts` | **Date**: 2026-04-21

## Entities

### WorkoutInputKind (enum)

Controls which input field type is shown.

| Constant | UI Hint | inputType |
|----------|---------|-----------|
| `MILES` | "Miles" | `numberDecimal` |
| `MINUTES` | "Minutes" | `numberDecimal` |
| `TEXT` | "Notes" | `text` |

---

### WorkoutType (enum)

Fixed set of supported workout types.

| Constant | displayLabel | inputKind |
|----------|-------------|-----------|
| `WALKING` | "Walking" | `MILES` |
| `ELLIPTICAL` | "Elliptical" | `MINUTES` |
| `WORKOUT` | "Workout" | `TEXT` |
| `PILATES` | "Pilates" | `MINUTES` |

**Validation rules**:
- List is closed / hardcoded — no runtime additions.
- `values()` order determines Spinner display order.

---

### WorkoutEntry (value object)

A single logged workout.

| Field | Type | Required | Validation |
|-------|------|----------|-----------|
| `date` | `String` | Yes | Non-null, non-empty; format `M/d` (e.g. "4/21") — matches existing tab-name format |
| `workoutType` | `WorkoutType` | Yes | Non-null |
| `value` | `String` | Yes | Non-null, non-empty (trimmed); validated before save |

**Immutable**: constructed via constructor, no setters.

---

## Google Sheets Storage

### "Workouts" Tab (pre-existing)

Each `WorkoutEntry` maps to one appended row:

| Column | Value | Example |
|--------|-------|---------|
| A | `entry.getDate()` | `4/21` |
| B | `entry.getWorkoutType().getDisplayLabel()` | `Walking` |
| C | `entry.getValue()` | `2.5` |

- **Append only**: rows are never updated or deleted by this feature.
- **Multiple workouts per day**: multiple rows with the same date value — no deduplication.
- **Append API**: `spreadsheets().values().append()` on range `Workouts!A:C` with `USER_ENTERED` + `INSERT_ROWS`.

---

## Layer Map

```
AddWorkoutActivity
    │  (builds WorkoutEntry, calls repo on background thread)
    ▼
WorkoutRepository (interface)
    │
SheetsWorkoutRepository (implementation)
    │  (Google Sheets API v4 append)
    ▼
"Workouts" tab in user's spreadsheet
```
