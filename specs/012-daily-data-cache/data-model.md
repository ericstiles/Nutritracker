# Data Model: Daily Data Cache

**Feature**: 012-daily-data-cache
**Date**: 2026-03-21

---

## Entities

### CacheState (enum)

Represents the lifecycle state of a single date's cache entry.

| Value | Description |
|-------|-------------|
| `LOADING` | Initial fetch from the remote store is in progress |
| `READY` | Data is loaded and in sync with the remote store |
| `DIRTY` | A write-through mutation is pending; data exists locally but sync failed/pending |
| `ERROR` | The initial load failed; no data is available for this date |

**Transitions**:
- `null` → `LOADING` (date selected, no prior cache)
- `LOADING` → `READY` (load succeeds)
- `LOADING` → `ERROR` (load fails, e.g., no network)
- `READY` → `LOADING` (same date re-selected; skip, no transition)
- `READY` → `DIRTY` (write-through mutation sync fails after all retries)
- `DIRTY` → `READY` (future: user refreshes; re-load replaces dirty entry)

---

### DailyCacheEntry

An immutable snapshot of all data for one date, held in the in-memory cache.

| Field | Type | Description |
|-------|------|-------------|
| `date` | `String` | Tab name key (e.g., `"3/21"`) |
| `totals` | `DailyTotals` | Nutrition totals for the day (calories, fat cal, protein, fiber) |
| `entries` | `List<SheetEntry>` | All food entries across all meal categories for this date |
| `state` | `CacheState` | Current lifecycle state of this entry |

**Constraints**:
- `entries` is an unmodifiable copy — mutations produce new `DailyCacheEntry` instances (immutable pattern)
- `totals` is recalculated locally after each mutation using `MealTotalsService`

---

### DailyData

A value object returned from `SheetsEntryRepository.loadDailyData()`. Used once to populate the cache; not stored directly.

| Field | Type | Description |
|-------|------|-------------|
| `date` | `String` | The date this data was loaded for |
| `totals` | `DailyTotals` | Nutrition totals from sheet row 3 |
| `entries` | `List<SheetEntry>` | All entries from the date tab |

---

### SyncOperationType (enum)

| Value | Description |
|-------|-------------|
| `ADD` | A new food entry was added |
| `EDIT` | An existing entry's servings or meal category was changed |
| `DELETE` | An entry was removed |

---

### SyncOperation

Represents a single pending write-through operation queued for background execution.

| Field | Type | Description |
|-------|------|-------------|
| `type` | `SyncOperationType` | ADD, EDIT, or DELETE |
| `date` | `String` | The date tab this operation targets |
| `foodEntry` | `FoodEntry` | For ADD: the new entry to insert |
| `oldEntry` | `SheetEntry` | For EDIT/DELETE: the existing entry to update or remove |
| `newServings` | `double` | For EDIT: the updated serving count (0 if not EDIT) |
| `newMeal` | `MealCategory` | For EDIT: the updated meal category (null if not EDIT) |
| `retryCount` | `int` | Number of sync attempts made so far (0–3) |

---

## Cache Structure

```
DailyDataCache (singleton)
└── cache: ConcurrentHashMap<String, DailyCacheEntry>
    ├── "3/21" → DailyCacheEntry(state=READY, totals=..., entries=[...])
    ├── "3/20" → DailyCacheEntry(state=READY, totals=..., entries=[...])
    └── "3/22" → DailyCacheEntry(state=LOADING, ...)
```

**Key**: tab name string (e.g., `"3/21"`)
**No eviction**: all visited dates remain for the full app session (eviction deferred to 013-cache-expiration)

---

## Relationships to Existing Models

- `DailyCacheEntry.entries` → `List<SheetEntry>` — same model used in `MealDetailActivity`
- `DailyCacheEntry.totals` → `DailyTotals` — same model used in `DashboardActivity`
- Local totals recomputation uses `MealTotalsService.compute(entries, foods)` with `FoodListCache` for food data
