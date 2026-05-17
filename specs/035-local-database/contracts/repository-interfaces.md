# Repository Interface Contracts (035-local-database)

These are the internal contracts that `SqliteEntryRepository`, `SqliteFoodRepository`, and `SqliteWorkoutRepository` must satisfy. The interfaces themselves are unchanged; this document records the expected behavior for the SQLite implementations specifically.

---

## `EntryRepository` — SQLite Semantics

```java
public interface EntryRepository {
    void insertEntry(FoodEntry entry, String tabName) throws Exception;
    void ensureDailyTabExists(String date) throws Exception;
    DailyTotals getDailyTotals(String date) throws Exception;
    void addFoodToList(NewFoodListEntry entry) throws Exception;
    List<SheetEntry> getEntries(String date) throws Exception;
    void updateEntry(String date, SheetEntry oldEntry, double newServings, MealCategory newMeal) throws Exception;
    void deleteEntry(String date, SheetEntry entry) throws Exception;
    List<DailyTotals> getWeeklyTotals(String endDate) throws Exception;
}
```

| Method | SQLite Behavior |
|--------|----------------|
| `insertEntry(entry, tabName)` | INSERT into `food_entries`; `tabName` is the `date` column value |
| `ensureDailyTabExists(date)` | **No-op** — SQLite has no tabs; returns immediately without error |
| `getDailyTotals(date)` | SELECT food_entries for date, join food_list, aggregate calories/fatCalories/protein/fiber |
| `addFoodToList(entry)` | INSERT OR IGNORE into `food_list` (name is UNIQUE) |
| `getEntries(date)` | SELECT food_entries for date; map to `SheetEntry` using `id` as `rowIndex` |
| `updateEntry(date, oldEntry, newServings, newMeal)` | UPDATE food_entries WHERE id = oldEntry.getRowIndex() |
| `deleteEntry(date, entry)` | DELETE FROM food_entries WHERE id = entry.getRowIndex() |
| `getWeeklyTotals(endDate)` | SELECT 7 days ending at endDate; compute DailyTotals per date |

**Error contract**: All methods throw `Exception` on SQLite failure (consistent with Sheets implementation).

---

## `FoodRepository` — SQLite Semantics

```java
public interface FoodRepository {
    List<Food> getFoodList();
    void refreshFoodList() throws Exception;
}
```

| Method | SQLite Behavior |
|--------|----------------|
| `getFoodList()` | SELECT all rows from `food_list`; map to `Food` objects; returns empty list if table is empty |
| `refreshFoodList()` | **No-op** — SQLite is always current; no network refresh needed |

**Note**: `getFoodList()` returns synchronously. Callers may invoke on any thread; no blocking network call occurs.

---

## `WorkoutRepository` — SQLite Semantics

```java
public interface WorkoutRepository {
    void appendWorkout(WorkoutEntry entry) throws Exception;
}
```

| Method | SQLite Behavior |
|--------|----------------|
| `appendWorkout(entry)` | INSERT into `workout_entries` using `entry.getDate()`, `entry.getWorkoutType().name()`, `entry.getValue()` |

---

## `SheetsImportService` — New Service Contract

Not an interface implementation — a standalone service class.

```java
public class SheetsImportService {
    // Reads food list from SheetsFoodRepository, writes to FoodListDao
    // Skips items where food_list.name already exists (de-duplication by name)
    void importFoodList(Context context) throws Exception;
}
```

**Inputs**: Google Sheets food list via `SheetsFoodRepository.refreshFoodList()` + `getFoodList()`  
**Output**: Rows inserted into `food_list` (items skipped if name already present)  
**Error contract**: Throws `Exception` on network failure (caller shows retry UI per FR-007)  
**Auth contract**: Requires Google Sign-In; caller must check auth state and prompt sign-in if needed (FR-007)
