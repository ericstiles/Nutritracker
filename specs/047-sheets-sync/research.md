# Research: Google Sheets Sync (Push & Pull)

**Feature**: 047-sheets-sync  
**Date**: 2026-06-06

## Finding 1: Push — Tab Delete + Recreate Pattern

**Decision**: Push uses `deleteSheets(List<CleanupCandidate>)` to remove the existing tab (if present), then `ensureDailyTabExists(date)` to recreate it from the "Base" template, then loops `insertEntry(FoodEntry, tabName)` for each local entry.

**Rationale**: `deleteSheets` already exists and takes a `CleanupCandidate` (tabName + sheetId + position). To use it for Push, we need to get the sheetId by calling `spreadsheets().get()` first and searching for the tab by name — the same pattern already used throughout `SheetsEntryRepository`. `ensureDailyTabExists` already handles the Base-duplication correctly including positioning.

**Alternatives considered**:
- Clear and rewrite rows in place — rejected because the Base tab has formulas and structure that need to come from a fresh copy, not an overwrite.
- Use `values.clear()` + re-write — rejected for same reason; the Base formulas are the source of truth for column layout.

## Finding 2: Pull — Atomic SQLite Replace

**Decision**: Pull calls `SheetsEntryRepository.getEntries(date)` → converts `SheetEntry` list to `FoodEntry` list → calls a new `SqliteEntryRepository.replaceAllEntriesForDate(date, entries)` that runs inside a SQLite transaction (delete all for date, then insert all).

**Rationale**: `FoodEntryDao.delete(int id)` deletes by ID, which requires fetching existing entries first. A simpler and safer approach is to add `deleteAllForDate(String date)` to `FoodEntryDao` using `db.delete("food_entries", "date = ?", ...)` and wrap the delete+insert in a `db.beginTransaction()` block. This guarantees SC-004 (no partial state on failure).

**Alternatives considered**:
- Delete each existing entry individually by ID — rejected because it requires fetching local entries first and is not atomic.
- Use a single `INSERT OR REPLACE` — rejected because Sheets rows have no stable primary key that maps to the local `id` column.

## Finding 3: SheetEntry → FoodEntry Conversion

**Decision**: Conversion is a one-liner: `new FoodEntry(entry.getFoodName(), entry.getServingCount(), entry.getMealCategory())`. `SheetEntry` fields map directly to the `FoodEntry(String, double, MealCategory)` constructor.

**Rationale**: `SheetEntry` fields (`foodName`, `servingCount`, `mealCategory`) are identical semantics to `FoodEntry` (`foodName`, `actualServings`, `mealCategory`). No transformation needed.

## Finding 4: Background Threading in DashboardActivity

**Decision**: Use `ExecutorService` (single-thread executor) for Sheets API calls, with `runOnUiThread` to update the UI on completion.

**Rationale**: The existing codebase already uses `new Thread(...)` + `runOnUiThread` patterns in other activities (e.g., `SettingsActivity`). `ExecutorService` is slightly cleaner and already available via `java.util.concurrent`. `AsyncTask` is deprecated since API 30.

**Alternatives considered**:
- `AsyncTask` — deprecated since API 30, rejected.
- `HandlerThread` — more boilerplate than needed for a one-shot operation.
- Kotlin coroutines — not applicable; codebase is pure Java.

## Finding 5: Credential Access in DashboardActivity

**Decision**: Reuse `MainActivity.sharedCredential` (already accessed by `DashboardActivity` at line 383 in existing code). If null, show an error message rather than attempting the Sheets operation.

**Rationale**: `DashboardActivity` already checks `MainActivity.sharedCredential` and calls `showSignInScreen()` when null. Push/Pull can follow the same guard pattern.

## Finding 6: New Method — `pushDayToSheets`

**Decision**: Add `pushDayToSheets(String date, List<SheetEntry> entries)` to `SheetsEntryRepository`. This method:
1. Gets spreadsheet info
2. Finds and deletes the tab for `date` if it exists
3. Calls `ensureDailyTabExists(date)` to create a fresh Base copy
4. Calls `insertEntry(new FoodEntry(...), date)` for each entry

**Rationale**: Encapsulates the multi-step Push in a single repository method, keeping `DashboardActivity` thin. Consistent with the existing single-responsibility pattern of `SheetsEntryRepository` handling all Sheets I/O.
