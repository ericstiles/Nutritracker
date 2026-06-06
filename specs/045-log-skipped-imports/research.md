# Research: Log Skipped Food List Imports

**Branch**: `045-log-skipped-imports` | **Date**: 2026-06-05

## Decision: SQLite CONFLICT_IGNORE return value

- **Decision**: `insertWithOnConflict(..., CONFLICT_IGNORE)` returns `-1` when the row is skipped due to a conflict; `rowId > 0` on success.
- **Rationale**: Documented Android SDK behavior; already exploited by the existing `if (rowId != -1)` branch in `importBatch()` at line 62.
- **Alternatives considered**: None — this is the existing contract.

## Decision: Log level

- **Decision**: `Log.i` (info level).
- **Rationale**: Skipped imports are noteworthy debugging signals, not errors. Info level is visible under standard logcat filtering (`*:I`) without requiring verbose mode. `Log.d` would be invisible in a release build by default; `Log.w` overstates severity for an expected CONFLICT_IGNORE.
- **Alternatives considered**: `Log.d` (too quiet for diagnosing import discrepancies), `Log.w` (implies a warning/problem, but duplicate suppression is by design).

## Decision: Log tag

- **Decision**: Class-level `private static final String TAG = "FoodListDao"`.
- **Rationale**: Consistent with the project's convention (other DAOs and services use a class-name TAG). Allows filtering logcat by `FoodListDao` to isolate all DB-layer messages.
- **Alternatives considered**: Hardcoded inline string (fragile, not refactoring-safe).

## Decision: Log message format

- **Decision**: `"Skipped import: " + entry.getName()`
- **Rationale**: Matches the format proposed in the original backlog item. Includes enough context (action + item name) to identify the duplicate without being verbose.
- **Alternatives considered**: Including row index or total count in each per-item message — unnecessary; the existing `SheetsImportService` summary log already prints "imported N of M items".

## Decision: Test approach

- **Decision**: Unit test in `FoodListDaoTest` using a real in-memory SQLite database (Robolectric or direct SQLiteDatabase via `SQLiteOpenHelper`).
- **Rationale**: Existing `FoodListDaoTest` already uses this approach. Mocking `SQLiteDatabase` would undermine the CONFLICT_IGNORE behavior being tested.
- **Alternatives considered**: Mockito mock of SQLiteDatabase — rejected because `CONFLICT_IGNORE` behavior is in SQLite itself, not application code.

## No NEEDS CLARIFICATION items remain.
