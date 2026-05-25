# Code Review: 035-local-database

**Date:** 2026-05-18
**Scope:** New and modified Java files in the `035-local-database` feature branch — DAOs, repositories, and service layer.

---

## Critical

_None._

---

## High

**`FoodEntryDao.java:70-94` — `getDailyTotals` silently returns zeros on any unexpected DB shape**
The `cursor.moveToFirst()` branch falls through to `DailyTotals.zero()` with no log, so a schema mismatch or JOIN failure is invisible at runtime. Add a `Log.w` before returning the zero case so it's detectable in logcat.

**`FoodEntryDao.java:96-115` — `getWeeklyTotals` issues 7 serial queries**
Seven sequential `getDailyTotals()` calls means seven round-trips to SQLite inside a loop. For a weekly view this is an N+1 pattern. A single `WHERE date BETWEEN ? AND ?` aggregate query grouped by date would be more robust and significantly faster, especially once entries grow.

---

## Improvements

**`SheetsImportService.java:36-55` — `toEntry` silently drops nutritional fields not in the Sheets layout**
Fields `satFat`, `sugar`, `cholesterol`, `sodium`, `potassium` are hardcoded `0`. If the Sheets schema ever gains those columns the mapping won't pick them up. This is acceptable *now*, but the comment style ("not available") is good — keep it. The fat conversion (`fatCalories / CALORIES_PER_GRAM_FAT`) is correct but lossy in the reverse direction; worth documenting that `fat_calories` is the canonical field in Sheets while `fat` (grams) is canonical in SQLite.

**`DatabaseProvider.java` — `getDatabase()` returns `SQLiteDatabase`, not `NutriTrackDatabase`**
The provider hands out the raw `SQLiteDatabase` handle. DAOs receive it directly, which is fine for now, but it means callers can't access any helpers on `NutriTrackDatabase` without going through `DatabaseProvider` again. Consider whether `getDatabase()` should return `NutriTrackDatabase` instead, with callers calling `.getWritableDatabase()` themselves, or accept this as the intended encapsulation boundary.

**`FoodEntryDao.java:39-57` — `getByDate` maps `id` to `SheetEntry.rowIndex`**
The field is named `rowIndex` but it now holds a SQLite primary key. This naming leak from the old Sheets model will cause confusion when reading `SheetEntry` in other contexts. If `SheetEntry` is still used across the app, consider renaming the field or creating a separate `LocalEntry` model.

**`SheetsImportService.java:23-34` — `importFoodList()` has no transaction boundary at the service level**
`FoodListDao.importBatch()` presumably runs its inserts, but if `refreshFoodList()` succeeds and the batch write partially fails, the state is inconsistent (some items imported, Sheets re-fetch already done). Wrapping the batch in a transaction inside `importBatch` (if not already) protects against partial writes.

---

## Minor / Style

- `FoodEntryDao.java:30-37` — `insert()` takes individual scalar parameters. With 15-column `food_list` rows (see `FoodListDao`), a similar positional explosion would be a problem. The 4-parameter `insert` here is fine; just watch for creep.
- `SheetsImportService.java` — no logging. Since this runs on a background thread from `SettingsActivity`, a single `Log.d(TAG, "importFoodList: imported " + count + " items")` before the return would aid debugging.
- `DatabaseProvider.java` — the class is non-instantiable (private constructor) but isn't `final`. Mark it `final`.

---

## Good Practices Observed

- `volatile` on the `DatabaseProvider` singleton — correct double-checked locking, prevents partially-constructed object visibility across threads.
- `getColumnIndexOrThrow()` throughout `FoodEntryDao` — eliminates silent wrong-column reads that positional access would allow.
- Named constants `DAYS_IN_WEEK` and `CALORIES_PER_GRAM_FAT` — avoids magic numbers and makes the arithmetic self-documenting.
- `cursor.close()` in `finally` blocks consistently — no cursor leaks.
- `importBatch` skips existing names at the DAO level rather than in the service — correct place for the de-duplication constraint.
- `SheetsImportService` is constructed with interfaces/DAOs injected, making it straightforwardly testable without Android instrumentation.
