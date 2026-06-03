# Research: Weight Entry Screen (042)

## Decision 1: History Table Rendering

**Decision**: RecyclerView with `WeightHistoryAdapter`

**Rationale**: RecyclerView is already a project dependency and used in MealDetailActivity, EditEntriesActivity, etc. Seven rows is a trivial dataset; the adapter pattern is clean and already understood by the codebase. A static LinearLayout with 7 programmatically added rows would work but is harder to maintain and inconsistent with existing list patterns.

**Alternatives considered**:
- Static LinearLayout with 7 rows added in code — rejected; no adapter pattern, harder to test
- ListView — older API, RecyclerView is the established replacement

---

## Decision 2: Activity Result Communication

**Decision**: `startActivityForResult` / `onActivityResult`

**Rationale**: The project uses Java 8 and Activity-based navigation throughout (no Fragments, no Navigation Component). The newer `ActivityResultLauncher` API requires a separate registration step and is not used elsewhere in the codebase. `startActivityForResult` is consistent with existing patterns and simpler to implement.

**Alternatives considered**:
- `ActivityResultLauncher` (registerForActivityResult) — correct modern approach but inconsistent with the rest of the codebase; deferred to a future migration
- Shared ViewModel / event bus — unnecessary complexity for a simple parent→child→parent flow

---

## Decision 3: History Date Display Format

**Decision**: `"EEE, MMM d"` (e.g., "Mon, Jun 1") using `SimpleDateFormat`

**Rationale**: Compact, readable, avoids year repetition (all rows are recent). The app already uses `SimpleDateFormat` with `Locale.US` for internal date formatting (feature 041 used `"yyyy-MM-dd"` internally). User-visible date formatting uses `Locale.getDefault()`.

**Alternatives considered**:
- `"yyyy-MM-dd"` — too technical for a history table shown to the user
- `"MMMM d, yyyy"` — verbose; year is redundant when all rows are recent

---

## Decision 4: WeightEntry Data Object

**Decision**: Simple plain Java class `WeightEntry` with two public final fields: `String date` (internal `"yyyy-MM-dd"` format) and `Double weightLbs` (nullable — null means no entry).

**Rationale**: The class is a pure data carrier — no behavior, no persistence logic. A simple POJO is consistent with how other data is passed in this project (no Room entities, no Parcelable needed since it's not passed via Intent).

**Alternatives considered**:
- Parcelable `WeightEntry` — only needed if passing a list via Intent; since we pass just the date and load data in WeightEntryActivity, not needed
- Reusing `Cursor` directly — rejected; not testable outside DB context

---

## Decision 5: Repository Method for 7-Day History

**Decision**: New `DailySnapshotRepository.getWeightHistory(String endDate)` returns `List<WeightEntry>` of exactly 7 items (most recent first), one per day in the window ending on `endDate`. Items with no recorded weight have `weightLbs = null`.

**Rationale**: The Activity should not compute date arithmetic; that belongs in the repository. The repository already has `getWeeklyAverageWeight(endDate)` which does the same date subtraction; reusing the same pattern is consistent.

**Implementation**: Query `daily_snapshots` for dates in the 7-day range, build a Map of date→weight, then iterate the 7 dates (most recent first) and produce the list — null-filling missing dates.

---

## Decision 6: No New DAO Method Needed for History

**Decision**: Reuse `DailySnapshotDao.getAverageWeight(startDate, endDate)` for the average. Add one new DAO method: `getWeightsForDateRange(startDate, endDate)` returning `Map<String, Double>` (date→weight for rows that exist).

**Rationale**: The 7-item list construction (filling nulls for missing dates) is straightforward loop logic that belongs in the repository, not the DAO. The DAO only fetches what's in the database; the repository fills gaps.
