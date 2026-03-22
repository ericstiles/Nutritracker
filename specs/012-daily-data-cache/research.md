# Research: Daily Data Cache

**Feature**: 012-daily-data-cache
**Date**: 2026-03-21

---

## Decision 1: Thread-safety for in-memory cache

**Decision**: `ConcurrentHashMap<String, DailyCacheEntry>` as the backing store.

**Rationale**: Read-heavy workload — multiple activities read the same date's data after initial load. `ConcurrentHashMap` provides concurrent reads without locking, better throughput than a synchronized wrapper.

**Alternatives considered**:
- `Collections.synchronizedMap(new HashMap<>())` — same semantics, worse concurrent-read performance, requires external synchronization for compound operations.
- `ReadWriteLock` + `HashMap` — verbose, no practical benefit at this scale.

---

## Decision 2: Background sync retry mechanism

**Decision**: Dedicated background `Thread` per sync operation, sleeping 1 second between up to 3 attempts.

**Rationale**: Consistent with the existing pattern in `DashboardActivity`, `MealDetailActivity`, and `EditEntryActivity` which all use `new Thread(() -> { ... }).start()`. No new infrastructure needed.

**Alternatives considered**:
- `ScheduledExecutorService` — overkill for 3 retries with no ongoing queue management.
- `WorkManager` — correct choice for persistent cross-session retry (deferred to feature 014-persistent-sync-queue); too heavyweight for in-session use.

---

## Decision 3: Toast notification from background sync thread

**Decision**: `new Handler(Looper.getMainLooper()).post(runnable)` for posting toast/notification to the UI thread from the sync retry thread.

**Rationale**: Standard Android approach for UI-thread work from any background thread; does not require an Activity reference (which may be gone when retries exhaust).

**Alternatives considered**:
- `Activity.runOnUiThread()` — requires a live Activity reference; sync thread outlives activities.
- `LiveData` — overkill; adds ViewModel infrastructure not present in the project.

---

## Decision 4: Cache access across activities

**Decision**: Static singleton `DailyDataCache.getInstance()` backed by a static field, consistent with `MainActivity.sharedCredential`.

**Rationale**: Matches the existing shared-state pattern. Simple, zero new infrastructure. Activities don't pass the cache through Intents.

**Alternatives considered**:
- Custom `Application` subclass — requires modifying `AndroidManifest.xml` and adding a new application class; unnecessary complexity.
- Dagger/Hilt injection — no DI framework in the project; major dependency introduction.

---

## Decision 5: Combined daily data load

**Decision**: New `DailyData loadDailyData(String date)` method on `SheetsEntryRepository` that fetches both `DailyTotals` (row 3) and `List<SheetEntry>` (full entries) in a single combined operation, sharing one tab-existence check.

**Rationale**: FR-001 requires "a single operation" to populate the cache. Existing `getDailyTotals` and `getEntries` each perform a separate tab-existence check — combining them into one method halves the API round trips for the initial load.

**Alternatives considered**:
- Keep two separate calls — violates spec requirement for a single load operation; double the tab-existence API calls.

---

## Decision 6: Load cancellation when date changes mid-load

**Decision**: `AtomicLong loadGeneration` counter in `DailyDataCache`, incremented each time a load is started for a new date. The load callback checks the generation matches before writing to cache.

**Rationale**: Simple, lock-free cancellation signal. Stale loads complete their network call (spec says "in-progress load continues to completion, stored in cache for that date") but discard the result if the generation has moved on.

**Alternatives considered**:
- `Future.cancel()` — interrupts the thread; network calls may not respond to interruption cleanly.
- Thread interrupt — unreliable for blocking network calls.

---

## Decision 7: Local totals recomputation after cache mutations

**Decision**: After an add/edit/delete cache mutation, recompute `DailyTotals` locally using `MealTotalsService.compute(updatedEntries, foodList)` with food data from `FoodListCache`. Update the cache entry with the locally-computed totals.

**Rationale**: The spreadsheet computes totals via formulas in row 3. After a write-through mutation, the remote value is unavailable until sync completes. The project already uses `MealTotalsService` for local computation in `MealDetailActivity.recomputeAndBindTotals()`, so the pattern is established. The locally-computed value may differ from the sheet's formula by fractions; this is acceptable per the spec.

**Alternatives considered**:
- Re-fetch totals from sheet after each sync — adds latency; defeats the purpose of write-through.
- Store totals separately and not update on mutation — dashboard would show stale totals after a local add/delete.
