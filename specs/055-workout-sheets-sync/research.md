# Research: Push/Pull Workout Data with Google Sheets

## Decision 1: Deduplication Strategy for Push

**Decision**: Stateless set-intersection — before appending, read all existing Sheets rows, build a `Set<String>` of composite keys (`date|type|value|time`), then append only local entries whose composite key is absent.

**Rationale**: Avoids a new database migration (no `synced_to_sheets` column on `workout_entries`). The push operation is idempotent without any persistent sync state — the Sheets data itself is the source of truth for what has been synced. For the typical use case (dozens to low hundreds of entries), the cost of reading all Sheets rows before writing is negligible.

**Composite key**: `date + "|" + workoutTypeDisplayLabel + "|" + value + "|" + time` where `time` is the empty string when null. This uniquely identifies an entry — the combination of when it happened, what type, what quantity, and at what time of day.

**Alternatives considered**:
- `synced_to_sheets` boolean flag on `workout_entries`: Simpler on subsequent pushes but requires a V6 migration, and a flag can drift out of sync with reality. Rejected.
- Full replace (delete all Sheets rows, re-push all local): Simple but destructive — wipes any manual Sheets edits. Rejected.
- Timestamp-based watermark: Track "last push time", push only entries newer than watermark. Fails when entries are backdated or when the watermark gets corrupted. Rejected.

---

## Decision 2: Workouts Tab Column Format

**Decision**: Write 4 columns on push: `A=date, B=workout_type_display_label, C=value, D=time`. Pull tolerates both 3-column (old, pre-feature rows) and 4-column (new) rows — time defaults to `null` when column D is absent.

**Rationale**: Feature 053 added a `time` field to `workout_entries`. The spec (FR-005) requires time to be included in sync. The existing `SheetsWorkoutRepository.appendWorkout()` only writes 3 columns — this was correct before feature 053 added time. Push and pull must now handle the 4-column format, while remaining backward-compatible with existing 3-column rows already in Sheets.

**Current state**: The Workouts tab may already have rows written by `SheetsWorkoutRepository.appendWorkout()` with only 3 columns (no time). These are left as-is; pull reads them with `time = null`.

**Alternatives considered**:
- Backfill existing 3-column rows with empty time column: Unnecessary complexity, existing rows can remain as-is. Rejected.

---

## Decision 3: WorkoutRepository Interface Extension

**Decision**: Add two new methods to a new `WorkoutSyncRepository` interface (`pushAllWorkouts(List<WorkoutEntry>)` and `List<WorkoutEntry> pullWorkoutsFromSheets()`), separate from the existing `WorkoutRepository` interface.

**Rationale**: The existing `WorkoutRepository` interface is used by both `SheetsWorkoutRepository` and `SqliteWorkoutRepository` for single-entry append. Widening that interface to include bulk sync methods would force `SqliteWorkoutRepository` to implement push/pull (which it doesn't do — it's the sync target, not the sync source). A separate `WorkoutSyncRepository` interface keeps single responsibility and allows `SheetsWorkoutRepository` to implement both interfaces cleanly.

**Alternatively**:
- Add `getAll()` to `WorkoutRepository` and make push/pull methods on `SheetsWorkoutRepository` without an interface: Simpler, avoids another interface, but reduces testability. Acceptable tradeoff given the small surface area. 
- Actually, for this feature: add `getAll()` to `WorkoutEntryDao` and `SqliteWorkoutRepository`, and add `pushAllWorkouts` / `pullWorkoutsFromSheets` directly as public methods on `SheetsWorkoutRepository` (no new interface). The DashboardActivity wires them up directly. This is the simplest approach — no new interface needed.

**Final decision**: No new interface. Add `getAll()` to `WorkoutEntryDao` and `SqliteWorkoutRepository`, and add `pushAllWorkouts` / `pullWorkoutsFromSheets` as public methods on `SheetsWorkoutRepository`. DashboardActivity calls them directly, consistent with how `pushDayToSheets` is called today.

---

## Decision 4: UI Entry Point

**Decision**: Two new buttons on the Dashboard layout — `btnPushWorkouts` and `btnPullWorkouts` — positioned near the existing workout chip, styled consistently with the existing `btnPushToSheets` / `btnPullFromSheets` food sync buttons.

**Rationale**: The spec (FR-009 clarified) requires a dedicated "Sync Workouts" button on the Dashboard. The existing food push/pull buttons (`btnPushToSheets`, `btnPullFromSheets`) are for food entries only. Reusing them for workouts would conflate features and produce confusing toast messages. New buttons with the same visual pattern preserve the existing food sync UX.

**Button disabling during sync**: Both new workout buttons are disabled while any workout sync is running (same pattern as `setSyncButtonsEnabled()` used for food sync). Food sync buttons and workout sync buttons are independent — one can run while the other is in progress.

**Alternatives considered**:
- Extend existing food push/pull to also sync workouts: Conflates features, toast messages become ambiguous ("Pushed to Sheets" — which data?). Rejected.
- Single "Sync Workouts" button that pushes and pulls in sequence: Simpler UI but the user loses control over direction. Push and pull are distinct user actions with different implications. Rejected.

---

## Decision 5: Pull From Sheets — Workouts Tab Auto-Existence

**Decision**: On pull, if the Workouts tab does not exist, return an empty list and show a toast "No workout data in Sheets" (no error). On push, auto-create the Workouts tab if absent (FR-006).

**Workouts tab creation**: Unlike food tabs (which are date-named duplicates of a Base tab), the Workouts tab is a simple flat sheet. Auto-creation on push uses `spreadsheets.batchUpdate` with an `AddSheetRequest` specifying the name "Workouts".

**Alternatives considered**:
- Create Workouts tab on both push and pull: Creates an empty tab the user didn't intend when just pulling. Rejected.
- Fail with error if Workouts tab absent on push: Forces user to manually create the tab. Rejected (spec FR-006 requires auto-creation).

---

## Decision 6: WorkoutEntryDao.getAll()

**Decision**: Add `public List<WorkoutEntry> getAll()` to `WorkoutEntryDao` with query `SELECT id, date, workout_type, value, time FROM workout_entries ORDER BY date, id`. No date filter — returns all entries for push-all.

**Rationale**: Push requires all local entries, not just those for a specific date. The existing `getByDate()` is insufficient. The query orders by date then id to produce a stable, chronological append order to Sheets.
