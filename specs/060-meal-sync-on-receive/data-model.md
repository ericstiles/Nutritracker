# Data Model: Meal Sync on Receive

**Feature**: 060-meal-sync-on-receive  
**Date**: 2026-06-12

## No Schema Changes

This feature adds no new tables, columns, or migrations to SQLite. All persistence is handled by existing infrastructure.

## New Interface

### `RemoteMealSyncPort`

```java
package com.nutritrack.app.pubsub;

public interface RemoteMealSyncPort {
    /**
     * Fetches the authoritative meal entries for the given date from the remote
     * store and atomically replaces local SQLite entries for that date.
     *
     * @param sqliteDate date in "yyyy-MM-dd" format (e.g., "2026-06-12")
     */
    void syncForDate(String sqliteDate);
}
```

**Implementations**: `SheetsMealSyncAdapter` (production), no-op lambda (when not signed in)

---

## New Class: `SheetsMealSyncAdapter`

Concrete adapter that wires `SheetsEntryRepository` → `SqliteEntryRepository`.

| Field | Type | Source |
|-------|------|--------|
| `context` | `Context` | Constructor — needed for `getSpreadsheetId` and `DatabaseProvider` |
| `credential` | `GoogleAccountCredential` | `MainActivity.sharedCredential` at call time |
| `spreadsheetId` | `String` | `SettingsActivity.getSpreadsheetId(context)` at call time |

**Logic** (`syncForDate(String sqliteDate)`):
1. Guard: `MainActivity.sharedCredential == null` → return immediately
2. Convert `sqliteDate` ("yyyy-MM-dd") → `sheetsTab` ("M/D"):
   - Split on `"-"`, parse month and day as `int`, join with `"/"`
   - Example: `"2026-06-12"` → `"6/12"`
3. Call `SheetsEntryRepository.getEntries(sheetsTab)` → `List<SheetEntry>`
4. Convert `List<SheetEntry>` → `List<FoodEntry>` via existing field mapping
5. Call `SqliteEntryRepository.replaceAllEntriesForDate(sqliteDate, entries)`

---

## Modified Class: `MealChangeHandler`

Receives a `RemoteMealSyncPort` via constructor (Dependency Inversion). On `onChange()`:

1. Extract `sqliteDate` from `event.getChangedFields().get("date")`
2. Call `remoteMealSyncPort.syncForDate(sqliteDate)`
3. Send `ACTION_MEAL_ENTRY_CHANGED` broadcast (existing behavior, unchanged)

If `syncForDate` throws, log a warning and still send the broadcast so the UI can re-read whatever local data is available.

---

## Reused Infrastructure (no changes)

| Component | Path | Role in this feature |
|-----------|------|---------------------|
| `FoodEntryDao.replaceAll()` | `db/FoodEntryDao.java` | Atomic delete+insert for a date |
| `SqliteEntryRepository.replaceAllEntriesForDate()` | `repository/SqliteEntryRepository.java` | Wraps `replaceAll` in a transaction |
| `SheetsEntryRepository.getEntries(sheetsTab)` | `repository/SheetsEntryRepository.java` | Fetches all entries for a Sheets tab |
| `MealChangeHandler.ACTION_MEAL_ENTRY_CHANGED` | `pubsub/MealChangeHandler.java` | Broadcast action for dashboard refresh |
| `MainActivity.sharedCredential` | `ui/MainActivity.java` | Static OAuth credential |
| `SettingsActivity.getSpreadsheetId(context)` | `ui/SettingsActivity.java` | Reads spreadsheet ID from SharedPreferences |

---

## Data Conversion: SheetEntry → FoodEntry

Used inside `SheetsMealSyncAdapter` when writing fetched entries to SQLite.

| SheetEntry field | FoodEntry field | Notes |
|-----------------|-----------------|-------|
| `getFoodName()` | `foodName` | Direct mapping |
| `getServingCount()` | `actualServings` | Direct mapping |
| `getMealCategory()` | `mealCategory` | Direct mapping |
| `getRowIndex()` | (not stored) | Sheets row index; discarded on local write |
