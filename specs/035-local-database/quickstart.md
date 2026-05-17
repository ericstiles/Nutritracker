# Quickstart: 035-local-database

## What This Feature Does

Moves all data storage from Google Sheets to a local SQLite database. After this feature ships, the app works fully offline. Google Sheets is retained only for: sheet cleanup and the optional food list import button in Settings.

## Key Files

| File | Role |
|------|------|
| `app/src/main/java/com/nutritrack/app/db/NutriTrackDatabase.java` | `SQLiteOpenHelper` — creates and migrates the DB |
| `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` | CRUD for `food_entries` table |
| `app/src/main/java/com/nutritrack/app/db/WorkoutEntryDao.java` | CRUD for `workout_entries` table |
| `app/src/main/java/com/nutritrack/app/db/FoodListDao.java` | CRUD for `food_list` table |
| `app/src/main/java/com/nutritrack/app/repository/SqliteEntryRepository.java` | Implements `EntryRepository` using DAOs |
| `app/src/main/java/com/nutritrack/app/repository/SqliteFoodRepository.java` | Implements `FoodRepository` using `FoodListDao` |
| `app/src/main/java/com/nutritrack/app/repository/SqliteWorkoutRepository.java` | Implements `WorkoutRepository` using `WorkoutEntryDao` |
| `app/src/main/java/com/nutritrack/app/service/SheetsImportService.java` | Reads food list from Sheets, inserts into `food_list` |

## Inspecting the Database

On a debug build:
1. Android Studio → Device File Explorer → `data/data/com.nutritrack.app/databases/nutritrack.db`
2. Or: `adb pull /data/data/com.nutritrack.app/databases/nutritrack.db ./nutritrack.db`
3. Open with any SQLite viewer (DB Browser for SQLite, etc.)

## Running Tests

```bash
# Unit tests (JVM — fast)
./gradlew test

# Instrumented tests (requires emulator or device)
./gradlew connectedAndroidTest
```

## Schema

Three tables: `food_entries`, `workout_entries`, `food_list`. See [data-model.md](data-model.md) for full schema.

## Key Design Decisions

- **No ORM** — plain `SQLiteOpenHelper` + manual SQL for developer inspectability
- **TDD mandatory** — write failing tests before implementing each DAO or repository method
- **`ensureDailyTabExists`** — no-op in `SqliteEntryRepository` (Sheets concept; not needed in SQLite)
- **`tabName` parameter** — repurposed as the date string in `SqliteEntryRepository.insertEntry()`
- **`SheetEntry.rowIndex`** — holds SQLite `id` in the SQLite implementation (safe at personal-app scale)
- **`FoodListCache`** — deprecated; SQLite is source of truth; no longer written to after migration

## Wiring Change Summary

Every activity that previously instantiated `SheetsEntryRepository`, `SheetsFoodRepository`, or `SheetsWorkoutRepository` is updated to instantiate the corresponding SQLite version. The Sheets implementations remain in the codebase for sheet cleanup and import.
