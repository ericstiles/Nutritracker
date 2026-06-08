# Research: Daily Workout List

**Feature**: 052-daily-workout-list
**Date**: 2026-06-07

---

## Decision 1: UI component for the workout history list

**Decision**: Dynamically inflated `TextView` + `ImageButton` rows inside a `LinearLayout` (id: `layoutWorkoutHistory`), not a `RecyclerView`.
**Rationale**: Users log at most a handful of workouts per day (typically 1–5). A `RecyclerView` with an `Adapter` adds significant boilerplate for a list that will rarely exceed 10 items. Inflating rows programmatically into a `LinearLayout` is simpler, directly testable, and requires no new adapter class.
**Alternatives considered**: `RecyclerView` — rejected (overkill for small list); `ListView` — rejected (deprecated pattern).

## Decision 2: Scroll behaviour

**Decision**: Wrap the entire `activity_add_workout.xml` content in a `NestedScrollView` (replacing the root `LinearLayout`). The outer container becomes `NestedScrollView`; the single child is a `LinearLayout` with the history section at the top and the existing form below.
**Rationale**: The history list can grow (many entries) and the form must always be reachable. Wrapping the whole screen in a single `NestedScrollView` is the simplest layout change; it avoids fixed-height tricks or nested scroll conflicts.
**Alternatives considered**: Fixed-height `LinearLayout` with `overflow:scroll` — rejected (requires height calculation, fragile on different screen sizes); `RecyclerView` header/footer — rejected (adds adapter complexity for no gain).

## Decision 3: Deletion key — add `id` to `WorkoutEntry`

**Decision**: Add a `long id` field to `WorkoutEntry` with a new 4-arg constructor used only when reading from the database. The existing 3-arg constructor (date, type, value) stays for inserts. `WorkoutEntryDao.getByDate()` is updated to read the `id` column and use the 4-arg constructor.
**Rationale**: The only safe way to delete a specific row is by its primary key. Matching on (date, type, value) would delete all matching rows if the user logged the same workout twice.
**Alternatives considered**: Delete by (date, type, value) triple — rejected (unsafe for duplicate entries); keep WorkoutEntry id-free and add a separate `WorkoutEntryRow` wrapper — rejected (unnecessary complexity).

## Decision 4: History loaded in `onCreate`, not `onResume`

**Decision**: Load workout history once in `onCreate` on a background thread (same pattern as other activities in this app). After a successful save, `AddWorkoutActivity` calls `finish()` — the user must re-open the screen to see the updated list. No `onResume` reload needed.
**Rationale**: The spec says "tapping Add Workout again shows the newly added workout" — this is satisfied by re-opening the screen (which triggers `onCreate` again), not by keeping the screen open. This avoids `onResume` polling and matches the existing app pattern.
**Alternatives considered**: Reload in `onResume` — rejected (not needed; save calls `finish()` and the screen closes).

## Decision 5: Delete confirmation via `AlertDialog`

**Decision**: Use `AlertDialog.Builder` with "Delete" (positive) and "Cancel" (negative) buttons.
**Rationale**: Standard Android confirmation pattern, already used elsewhere in the app. Meets FR-007 (confirmation step) without custom UI.
**Alternatives considered**: Swipe-to-dismiss — rejected (not a standard pattern in this app's existing UI style and requires touch handling on dynamic rows).
