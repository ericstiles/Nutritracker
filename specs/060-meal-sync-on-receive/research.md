# Research: Meal Sync on Receive

## Decision 1: Where to initiate the Sheets fetch

**Decision**: In `MealChangeHandler.onChange()` — the inbound handler already runs on the Pub/Sub poll background thread, so I/O is safe there.

**Rationale**: No new thread needed. The handler is called from `PubSubSubscriberAdapter.pollOnce()` which runs on a `ScheduledExecutorService` thread. Performing the Sheets fetch inline keeps the flow synchronous and straightforward.

**Alternatives considered**:
- Fire a new Thread from the handler — unnecessary; already on background thread
- Post a broadcast and let DashboardActivity initiate the fetch — couples the feature to the Activity lifecycle; fetch would silently fail when the Activity is not foregrounded

---

## Decision 2: How to fetch and replace local data

**Decision**: Use existing `SheetsEntryRepository.getEntries(sheetsTab)` to fetch, then `SqliteEntryRepository.replaceAllEntriesForDate(sqliteDate, entries)` to atomically replace local entries.

**Rationale**: Both methods already exist and are tested. No new data layer code required. `replaceAllEntriesForDate` uses a SQLite transaction (via `FoodEntryDao.replaceAll`) so the replacement is atomic — no partial state visible to reads.

**Alternatives considered**:
- Delete-then-insert without transaction — risk of partial state visible between operations
- Merge/diff incoming entries with local — unnecessary complexity; Sheets is authoritative

---

## Decision 3: Dependency injection for the handler

**Decision**: Introduce a `RemoteMealSyncPort` interface that encapsulates `syncForDate(String sqliteDate)`. `MealChangeHandler` receives this via constructor. The concrete adapter (`SheetsMealSyncAdapter`) holds the Sheets and SQLite repositories.

**Rationale**: Honors the SOLID Interface Segregation and Dependency Inversion principles from the constitution. `MealChangeHandler` stays testable without a real Sheets connection. `DashboardActivity` wires the concrete adapter when signed in; when not signed in it passes a no-op or null guard.

**Alternatives considered**:
- `MealChangeHandler` calls `MainActivity.sharedCredential` directly — violates Dependency Inversion; untestable
- Pass `SheetsEntryRepository` + `SqliteEntryRepository` directly — works but leaks repository layer into the handler constructor

---

## Decision 4: Date format conversion (SQLite → Sheets tab)

**Decision**: Convert `"yyyy-MM-dd"` to `"M/D"` by splitting on `"-"` and parsing month/day as integers to drop leading zeros.

**Rationale**: `SheetsEntryRepository.getEntries()` expects the Sheets tab name (e.g., `"6/12"`), which matches the format `DashboardActivity.getSheetsTabName()` uses. The conversion is a one-liner already used elsewhere.

**Example**: `"2026-06-12"` → month=6, day=12 → `"6/12"`

---

## Decision 5: Credential availability guard

**Decision**: `SheetsMealSyncAdapter.syncForDate()` checks `MainActivity.sharedCredential != null` at call time. If null (user not signed in), it returns immediately without fetching.

**Rationale**: The Pub/Sub subscriber is only started when signed in, but a race is possible during sign-out. The guard ensures no crash if credential becomes null mid-poll.

---

## Decision 6: Spreadsheet ID

**Decision**: `SheetsMealSyncAdapter` reads the spreadsheet ID from `SettingsActivity.getSpreadsheetId(context)` at fetch time, not at construction time.

**Rationale**: Consistent with how `SheetsEntryRepository` is built elsewhere in the app (e.g., `DashboardActivity.buildSheetsRepo()`). Reading at call time avoids stale values if settings change while the adapter is held.

---

## Existing Infrastructure (no changes needed)

| Component | Location | Role |
|-----------|----------|------|
| `FoodEntryDao.replaceAll()` | `db/FoodEntryDao.java` | Atomic delete+insert for a date |
| `SqliteEntryRepository.replaceAllEntriesForDate()` | `repository/SqliteEntryRepository.java` | Wraps FoodEntryDao.replaceAll |
| `SheetsEntryRepository.getEntries(sheetsTab)` | `repository/SheetsEntryRepository.java` | Fetches day entries from Sheets tab |
| `MealChangeHandler.ACTION_MEAL_ENTRY_CHANGED` | `handler/MealChangeHandler.java` | Broadcast action for UI refresh |
| `MainActivity.sharedCredential` | `ui/MainActivity.java` | Static credential reference |
| `SettingsActivity.getSpreadsheetId(context)` | `ui/SettingsActivity.java` | Reads spreadsheet ID from SharedPreferences |
