# Data Model: Google Sheets Sync (Push & Pull)

**Feature**: 047-sheets-sync  
**Date**: 2026-06-06

## No Schema Changes

This feature adds no new tables, columns, or migrations to SQLite. It reuses the existing `food_entries` table exclusively.

## New Methods (not schema changes)

### `FoodEntryDao.deleteAllForDate(String date)`

Deletes all rows in `food_entries` where `date = ?`. Used by the Pull operation's atomic replace.

```
food_entries
  date         TEXT   — filter column for delete
  (all other columns deleted along with the row)
```

### `SqliteEntryRepository.replaceAllEntriesForDate(String date, List<FoodEntry> entries)`

Wraps `FoodEntryDao.deleteAllForDate` + repeated `FoodEntryDao.insert` calls in a single SQLite transaction. Guarantees: either all new entries are saved or no change occurs.

### `SheetsEntryRepository.pushDayToSheets(String date, List<SheetEntry> entries)`

Orchestrates the remote write:
1. Fetch spreadsheet metadata
2. If a tab named `date` exists: delete it via `deleteSheets`
3. `ensureDailyTabExists(date)` — create fresh Base copy
4. For each entry: `insertEntry(new FoodEntry(entry), date)`

No persistence changes — all state lives in the existing Google Sheet.

## Conversion: SheetEntry → FoodEntry

Used during Pull to convert Sheets-read entries into SQLite-insertable entries.

| SheetEntry field | FoodEntry field | Notes |
|-----------------|-----------------|-------|
| `getFoodName()` | `foodName` | Direct mapping |
| `getServingCount()` | `actualServings` | Direct mapping |
| `getMealCategory()` | `mealCategory` | Direct mapping |
| `getRowIndex()` | (not used) | Sheets-specific; discarded |
