# Data Model: Switch to Local Database (035-local-database)

## SQLite Database

**Class**: `com.nutritrack.app.db.NutriTrackDatabase extends SQLiteOpenHelper`  
**DB Name**: `nutritrack.db`  
**Schema Version**: 1  
**Location**: App-private storage — `Context.getDatabasePath("nutritrack.db")`  
**Inspectability**: Accessible via Android Studio Device File Explorer and `adb pull` on debug builds

---

## Tables

### `food_entries`

Stores each food item logged by the user for a specific date and meal.

```sql
CREATE TABLE food_entries (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    date             TEXT    NOT NULL,   -- "YYYY-MM-DD", maps to Sheets tab name
    food_name        TEXT    NOT NULL,
    serving_count    REAL    NOT NULL,
    meal_category    TEXT    NOT NULL    -- MealCategory.name() e.g. "BREAKFAST"
);

CREATE INDEX idx_food_entries_date ON food_entries(date);
```

| Column | Type | Notes |
|--------|------|-------|
| `id` | INTEGER PK | Auto-increment; used as `SheetEntry.rowIndex` in SQLite context |
| `date` | TEXT | ISO date "YYYY-MM-DD"; mapped from `tabName` parameter in `insertEntry` |
| `food_name` | TEXT | `FoodEntry.getFoodName()` |
| `serving_count` | REAL | `FoodEntry.getActualServings()` |
| `meal_category` | TEXT | `MealCategory.name()` — stored as enum name for stability |

**`DailyTotals` computation**: Aggregated by joining `food_entries` with `food_list` on `food_name`, multiplying nutrition values by `serving_count`. Replaces the Sheets row-scan approach.

---

### `workout_entries`

Stores each workout logged by the user.

```sql
CREATE TABLE workout_entries (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    date         TEXT    NOT NULL,   -- "YYYY-MM-DD"
    workout_type TEXT    NOT NULL,   -- WorkoutType.name() e.g. "WALKING"
    value        TEXT    NOT NULL    -- raw value string (miles, minutes, reps, etc.)
);

CREATE INDEX idx_workout_entries_date ON workout_entries(date);
```

| Column | Type | Notes |
|--------|------|-------|
| `id` | INTEGER PK | Auto-increment |
| `date` | TEXT | `WorkoutEntry.getDate()` |
| `workout_type` | TEXT | `WorkoutType.name()` — enum name for forward-compatibility |
| `value` | TEXT | `WorkoutEntry.getValue()` |

---

### `food_list`

The searchable food library. Populated via the "Import from Google Sheets" button or the in-app "Add Food to List" screen.

```sql
CREATE TABLE food_list (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    name            TEXT    NOT NULL UNIQUE,  -- de-duplication key
    category        TEXT,
    serving_size    REAL,
    default_servings REAL,
    measurement     TEXT,
    calories        REAL,
    fat_calories    REAL,
    protein         REAL,
    total_fat       REAL,
    sat_fat         REAL,
    net_carbs       REAL,
    carbohydrates   REAL,
    fiber           REAL,
    sugar           REAL,
    cholesterol     REAL,
    sodium          REAL,
    potassium       REAL
);
```

| Column | Type | Notes |
|--------|------|-------|
| `id` | INTEGER PK | Auto-increment |
| `name` | TEXT UNIQUE | De-duplication key for import (FR-005) |
| `category` | TEXT | `NewFoodListEntry.getCategory()` |
| `serving_size` | REAL | `NewFoodListEntry.getServingSize()` |
| `default_servings` | REAL | `NewFoodListEntry.getServingSize()` (mirrors serving at creation; editable later) |
| `measurement` | TEXT | `NewFoodListEntry.getMeasurement()` |
| `calories` | REAL | |
| `fat_calories` | REAL | `totalFat * 9` |
| `protein` | REAL | |
| `total_fat` | REAL | |
| `sat_fat` | REAL | |
| `net_carbs` | REAL | |
| `carbohydrates` | REAL | |
| `fiber` | REAL | |
| `sugar` | REAL | |
| `cholesterol` | REAL | |
| `sodium` | REAL | |
| `potassium` | REAL | |

**Read mapping to `Food`**: `name` → `name`, `serving_size` → `servingSize`, `measurement` → `servingUnit`, `calories`, `fat_calories` → `fatCalories`, `protein`, `fiber`, `carbs` → `net_carbs` (net carbs used for display), `default_servings` → `defaultServings`.

---

## Schema Migrations

Managed in `NutriTrackDatabase.onUpgrade(db, oldVersion, newVersion)`:

```java
// Template — add a case for each version increment:
if (oldVersion < 2) {
    db.execSQL("ALTER TABLE food_list ADD COLUMN new_field TEXT");
}
```

**Current version**: 1 (initial schema)  
**Rule**: Never `DROP TABLE` in `onUpgrade` — add columns only (FR-010 forward-compatibility).

---

## Model ↔ Table Mapping Summary

| Model | Table | Direction | Key Notes |
|-------|-------|-----------|-----------|
| `FoodEntry` | `food_entries` | write | `tabName` param = `date` column |
| `SheetEntry` | `food_entries` | read | `rowIndex` = SQLite `id` |
| `WorkoutEntry` | `workout_entries` | read/write | Direct mapping |
| `NewFoodListEntry` | `food_list` | write | All 15 nutrition fields stored |
| `Food` | `food_list` | read | 9 fields mapped from table |
| `DailyTotals` | computed | read | Aggregated from `food_entries` ✕ `food_list` |

---

## What Is NOT in SQLite

| Data | Location | Reason |
|------|----------|--------|
| `spreadsheet_id` | SharedPreferences | Needed for Sheets import + cleanup; unchanged |
| `protein_goal_grams` | SharedPreferences | App setting; unchanged |
| `fiber_goal_grams` | SharedPreferences | App setting; unchanged |
| Food list JSON cache | `FoodListCache` (SharedPreferences) | Deprecated — SQLite is source of truth after migration |
