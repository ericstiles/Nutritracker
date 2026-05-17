# Research: Switch to Local Database (035-local-database)

## Existing Codebase Findings

### Repository Interfaces (unchanged)

Three interfaces define the data layer contract:

| Interface | Methods | Callers |
|-----------|---------|---------|
| `EntryRepository` | `insertEntry`, `ensureDailyTabExists`, `getDailyTotals`, `addFoodToList`, `getEntries`, `updateEntry`, `deleteEntry`, `getWeeklyTotals` | `DashboardActivity`, `FoodDetailActivity`, `EditEntriesActivity`, `EditEntryActivity`, `AddFoodToListActivity`, `MealDetailActivity` |
| `FoodRepository` | `getFoodList`, `refreshFoodList` | `MainActivity` |
| `WorkoutRepository` | `appendWorkout` | `AddWorkoutActivity` |

The Open/Closed principle is already satisfied — callers depend on interfaces. Swapping implementations requires only changing instantiation sites.

### Model Inventory

| Model | Fields | Notes |
|-------|--------|-------|
| `FoodEntry` | foodName, actualServings, mealCategory | No `date` field — date passed as `tabName` to `insertEntry` |
| `WorkoutEntry` | date, workoutType, value | Has date ✓ |
| `Food` | name, servingSize, servingUnit, calories, fatCalories, protein, fiber, carbs, defaultServings | Read model for food list |
| `NewFoodListEntry` | name, category, servingSize, measurement, calories, protein, totalFat, satFat, netCarbs, carbohydrates, fiber, sugar, cholesterol, sodium, potassium | Write model for food list (15 nutrition fields) |
| `SheetEntry` | foodName, servingCount, mealCategory, rowIndex | Read model for logged entries — `rowIndex` is Sheets row; SQLite will use `id` cast to int |
| `DailyTotals` | calories, fatCalories, protein, fiber | Aggregated summary — computed from `food_entries` by date |

### Sheets-Specific Artefacts to Handle

| Artefact | Disposition |
|----------|-------------|
| `ensureDailyTabExists(String date)` in `EntryRepository` | No-op in `SqliteEntryRepository` — SQLite has no tabs |
| `insertEntry(FoodEntry entry, String tabName)` | `tabName` is repurposed as the date string ("2026-05-17") in SQLite |
| `SheetEntry.rowIndex` | Used as SQLite `id` (cast int — safe at personal-app scale) |
| `FoodListCache` (SharedPreferences JSON) | Deprecated — SQLite is source of truth; `SqliteFoodRepository.getFoodList()` reads directly from DB |
| `DailyDataCache` (in-memory `ConcurrentHashMap`) | Retained as-is — async loading from Sheets is replaced with synchronous SQLite reads; cache still useful for grouping |

### Existing Test Infrastructure

| Layer | Framework | Status |
|-------|-----------|--------|
| Unit | JUnit 4.13.2 + Mockito 5.8.0 | Active — 30+ test classes |
| Instrumented / Espresso | Espresso 3.6.1 | Active — 10 androidTest classes |
| Robolectric | Not installed | Not present; alternative: use `androidx.test.core` with `ApplicationProvider` for in-process Android tests |

**Decision**: Use `android.database.sqlite.SQLiteDatabase.create(null)` (in-memory SQLite) for unit tests — no Robolectric needed. For instrumented tests, use the real on-device DB via `InstrumentationRegistry.getInstrumentation().getTargetContext()`.

---

## Decision Log

### D1 — Database Library

**Decision**: Plain `SQLiteOpenHelper` (Android SDK built-in)  
**Rationale**: Developer inspectability requirement; no ORM complexity; well-understood Android pattern; chosen by user during clarification  
**Alternatives considered**: Room (rejected — adds annotation processor, less inspectable); Realm (rejected — proprietary, different paradigm)

### D2 — Schema Versioning

**Decision**: Single `NutriTrackDatabase` class extends `SQLiteOpenHelper`. Schema version starts at `1`. Each structural change increments the version and adds a migration block in `onUpgrade`.  
**Rationale**: Simplest approach; forward-compatible per FR-010; no third-party migration tool needed  
**Alternatives considered**: Flyway (rejected — server-side tool, not suitable for Android)

### D3 — `FoodEntry` Model Evolution

**Decision**: Do not add `date` to `FoodEntry`. The `tabName` parameter in `insertEntry(FoodEntry entry, String tabName)` is already the date string in the Sheets implementation. `SqliteEntryRepository` interprets `tabName` as the `date` column value.  
**Rationale**: Zero model changes reduces risk; interface contract is unchanged; the Sheets tab name is already "YYYY-MM-DD"  
**Alternatives considered**: Add `date` field to `FoodEntry` (rejected — changes model and all call sites; larger diff)

### D4 — `SheetEntry.rowIndex` in SQLite Context

**Decision**: `SqliteEntryRepository` populates `rowIndex` with the SQLite `ROWID` cast to `int`. At personal-app scale, overflow is not a concern.  
**Rationale**: No model changes; existing callers of `getEntries()` use `rowIndex` to identify entries for update/delete — SQLite `id` serves the same purpose  
**Alternatives considered**: New `LocalEntry` model (rejected — would require updating all callers of `getEntries()`)

### D5 — `FoodListCache` Deprecation

**Decision**: `FoodListCache` reads in `MealDetailActivity` are replaced with `SqliteFoodRepository.getFoodList()`. `FoodListCache` class is retained but no longer written to after migration.  
**Rationale**: SQLite reads are synchronous and fast; no need for a JSON cache layer  
**Alternatives considered**: Keep cache as warmup layer (rejected — unnecessary complexity; SQLite is already fast enough)

### D6 — Unit Testing Strategy for SQLite

**Decision**: Use `SQLiteDatabase.create(null)` (in-memory SQLite) in JVM unit tests. `NutriTrackDatabase` accepts a `Context` parameter; in tests, pass `null` and create an in-memory DB directly.  
**Rationale**: No Robolectric dependency needed; fast; runs without emulator  
**Alternatives considered**: Robolectric (not installed; adding it is a separate concern tracked by ww-app-claude-z18)

### D7 — Repository Wiring

**Decision**: Replace direct constructor calls to `SheetsEntryRepository` / `SheetsFoodRepository` / `SheetsWorkoutRepository` in activities with `SqliteEntryRepository` / `SqliteFoodRepository` / `SqliteWorkoutRepository`. No dependency injection framework introduced.  
**Rationale**: Minimizes scope; DI framework is a separate architectural decision  
**Alternatives considered**: Application-level factory (deferred — useful future refactor but not required for this feature)

### D8 — `SheetsImportService` for Food List Import

**Decision**: New `SheetsImportService` class reads the food list from `SheetsFoodRepository` and writes to `FoodListDao`, skipping items where `name` already exists in `food_list`.  
**Rationale**: Single responsibility; isolated from repository implementations; easily unit-testable with mocks  
**Alternatives considered**: Put import logic in `SettingsActivity` (rejected — violates SRP)
