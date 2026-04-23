# Research: Capture Workouts

**Branch**: `031-capture-workouts` | **Date**: 2026-04-21

## Decision 1: Sheets Append Pattern

**Decision**: Use `spreadsheets().values().append()` with `INSERT_ROWS` and `USER_ENTERED` on the range `Workouts!A:C`.

**Rationale**: This is identical to the `addFoodToList` pattern already in `SheetsEntryRepository` (line 221). No sorting is needed after append because workout rows are append-only (order = insertion order = chronological).

**Alternatives considered**: `values().update()` to a specific row — rejected because it requires knowing the next empty row index, adding a read-before-write; `append` handles this automatically.

**Row columns**: A=date (same `month/day` string from `SheetsEntryRepository.formatTabName`), B=workout type display label, C=value (string).

## Decision 2: WorkoutType as Java Enum

**Decision**: Model the four workout types as a Java enum (`WorkoutType`) with fields: `displayLabel` (String) and `inputKind` (enum: MILES, MINUTES, TEXT).

**Rationale**: Matches the existing `MealCategory` enum pattern. Enum is the right tool — the list is fixed, each type has associated metadata, and it's used in the Spinner adapter and the save path. No separate class hierarchy needed.

**Alternatives considered**: A plain `String` array — rejected because it loses the type/inputKind association and would scatter conditionals. A data class/POJO list — rejected as over-engineering for a closed, fixed set.

## Decision 3: Entry Point via MealDetailActivity

**Decision**: Add "Add Workout" button to `activity_meal_detail.xml` alongside existing buttons. `MealDetailActivity` passes the current `date` string to `AddWorkoutActivity` via intent extra.

**Rationale**: User explicitly confirmed this pattern. The date is already available in `MealDetailActivity` as the `date` field (received from `DashboardActivity` as `EXTRA_DATE`). No new date resolution logic is needed.

**Date navigation for past dates**: The existing dashboard date picker / prev-next navigation sets the date before the user enters `MealDetailActivity`. The workout entry screen inherits that date — same behavioral pattern as food entry. No date controls are added to `AddWorkoutActivity`.

## Decision 4: SheetsWorkoutRepository — Separate Class

**Decision**: Create `SheetsWorkoutRepository` as a standalone class (not added to `SheetsEntryRepository`).

**Rationale**: SOLID Single Responsibility. `SheetsEntryRepository` already handles food entries, daily tabs, cleanup, and food list — it is large. Workout persistence is a new domain concern and belongs in its own repository. Matches the constitution's DI/abstraction mandate.

**Interface**: `WorkoutRepository` with a single method `appendWorkout(WorkoutEntry entry) throws Exception`.

## Decision 5: Input Field Switching on Type Selection

**Decision**: Use a single `TextInputEditText` whose `inputType` is changed programmatically when the workout type spinner selection changes. MILES → `numberDecimal`; MINUTES → `numberDecimal`; TEXT → `text|textMultiLine` (no line limit).

**Rationale**: Simplest implementation — one view, one validator. No need for multiple view visibility toggles. Resets the field value on type switch to avoid stale input (miles value leaking into a text field).

**Alternatives considered**: Multiple EditText views toggled via `VISIBLE`/`GONE` — rejected because it increases layout complexity and requires syncing visibility with selection state.
