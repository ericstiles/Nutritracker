# Architecture Overview

## Hexagonal / Ports & Adapters

NutriTrack uses a hexagonal architecture with a dual-storage repository pattern. Domain logic never touches SQLite or Google Sheets directly.

## Dependency Direction

```
model → repository → service → handler → ui
```

Each layer may only depend on layers to its left. Reverse imports are forbidden and enforced by ArchUnit (`ArchitectureTest.java`).

## Layers

### Models (`model/`)
Domain objects: `Food`, `FoodEntry`, `WorkoutEntry`, `DailySnapshot`, `DailyTotals`, `WeeklySummary`, `NutritionLabelData`. No dependencies on storage, UI, or Android framework classes.

### Repositories (`repository/`)
Data access via the repository pattern. Each entity has dual implementations:
- **SQLite** (`SqliteEntryRepository`, `SqliteFoodRepository`, etc.) — local-first, always available
- **Sheets** (`SheetsEntryRepository`, `SheetsFoodRepository`, etc.) — remote sync to Google Sheets

Repositories depend on models and `db/` (for SQLite) or Google Sheets API (for Sheets).

### Services (`service/`)
Business logic orchestrating repositories: `FoodListSyncService`, `MealSyncService`, `NutritionCalculator`, `TdeeCalculator`, `WeeklyTotalsService`. Services depend on repositories and models. Never import from `ui/` or `handler/`.

### Handlers (`handler/`)
Cross-cutting sync concern. Change handlers (`MealChangeHandler`, `WorkoutChangeHandler`, `WeightChangeHandler`, `FoodListChangeHandler`) propagate local changes to Sheets.

### UI (`ui/`)
Android Activities: `DashboardActivity`, `MealDetailActivity`, `EditEntryActivity`, etc. Depends on services and models. Never accesses `db/` directly.

### Database (`db/`)
SQLite via `SQLiteOpenHelper`. Includes `NutriTrackDatabase`, `DatabaseProvider`, DAOs, and versioned migrations (`V1InitialSchema` through `V6FoodEntryNutritionSnapshot`) managed by `MigrationRunner`/`MigrationRegistry`.

### Cache (`cache/`)
SharedPreferences-backed caches: `DailyDataCache`, `FoodListCache`, `BackgroundSyncManager`. Per-date cache is preserved when navigating between dates.

### Pub/Sub (`pubsub/`)
Google Cloud Pub/Sub adapters for real-time cross-device sync: `PubSubPublisherAdapter`, `PubSubSubscriberAdapter`, `ChangeEventRouter`, `ChangeEvent`.

## Data Flow

```
User Action → Activity (ui/)
    → Service (service/)
        → SQLite Repository (repository/) → DatabaseProvider (db/) → SQLite
        → Sheets Repository (repository/) → Google Sheets API
        → Change Handler (handler/) → PubSub Publisher (pubsub/) → Other devices
```

## SOLID Enforcement

ArchUnit tests (`ArchitectureTest.java`) enforce:
- UI cannot access db directly
- Repositories cannot access ui
- Services cannot access ui
- Model classes have no framework dependencies

## Related Documentation

- [TECH_STACK.md](../../TECH_STACK.md) — Technology layers and versions
- [FIREBASE_IMPLEMENTATION.md](../../FIREBASE_IMPLEMENTATION.md) — Pub/Sub design details
- [pubsub-change-notification-design.md](../../pubsub-change-notification-design.md) — Sync architecture
