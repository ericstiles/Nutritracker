# Tasks: Daily Data Cache

**Input**: Design documents from `/specs/012-daily-data-cache/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, contracts/ ✓, quickstart.md ✓

**Tests**: Included — TDD is NON-NEGOTIABLE per the NutriTrack Constitution (Red-Green-Refactor for every task).

**Organization**: Tasks grouped by user story for independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: User story label (US1–US4)
- Paths: `app/src/main/java/com/nutritrack/app/` (source), `app/src/test/java/com/nutritrack/app/` (tests)

---

## Phase 1: Setup

**Purpose**: Add shared string resources needed across all user stories

- [x] T001 Add `sync_failed_toast` string resource to `app/src/main/res/values/strings.xml`: "Entry saved locally. Could not sync to remote store."

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core models, enums, and interfaces that ALL user stories depend on. Must complete before any user story work begins.

**⚠️ CRITICAL**: No user story work begins until this phase is complete.

- [x] T002 [P] Write failing test `DailyCacheEntryTest` in `app/src/test/java/com/nutritrack/app/cache/DailyCacheEntryTest.java`: test `loading(date)` returns LOADING state, `ready(date, totals, entries)` returns READY with immutable entries list, `error(date)` returns ERROR, `withMutation(newEntries, newTotals)` returns new instance preserving state=READY
- [x] T003 [P] Write failing test `DailyDataTest` in `app/src/test/java/com/nutritrack/app/model/DailyDataTest.java`: test constructor stores date, totals, entries; verify `getEntries()` returns unmodifiable list
- [x] T004 [P] Create `CacheState.java` enum in `app/src/main/java/com/nutritrack/app/cache/CacheState.java`: values LOADING, READY, DIRTY, ERROR
- [x] T005 [P] Create `DailyDataLoadCallback.java` interface in `app/src/main/java/com/nutritrack/app/cache/DailyDataLoadCallback.java`: methods `onLoaded(DailyCacheEntry entry)` and `onError(String date, Exception e)`
- [x] T006 [P] Create `SyncOperationType.java` enum in `app/src/main/java/com/nutritrack/app/cache/SyncOperationType.java`: values ADD, EDIT, DELETE
- [x] T007 [P] Create `SyncFailureCallback.java` interface in `app/src/main/java/com/nutritrack/app/cache/SyncFailureCallback.java`: method `onSyncFailed(String date, SyncOperationType operationType)`
- [x] T008 [P] Create `DailyData.java` in `app/src/main/java/com/nutritrack/app/model/DailyData.java`: immutable with fields `String date`, `DailyTotals totals`, `List<SheetEntry> entries`; constructor copies entries to unmodifiable list
- [x] T009 Create `DailyCacheEntry.java` in `app/src/main/java/com/nutritrack/app/cache/DailyCacheEntry.java`: immutable with fields `String date`, `DailyTotals totals`, `List<SheetEntry> entries`, `CacheState state`; static factories `loading(String date)`, `ready(String date, DailyTotals totals, List<SheetEntry> entries)`, `error(String date)`, `withMutation(List<SheetEntry> newEntries, DailyTotals newTotals)` — verify T002 tests pass
- [x] T010 Create `SyncOperation.java` in `app/src/main/java/com/nutritrack/app/cache/SyncOperation.java`: immutable value object with fields `SyncOperationType type`, `String date`, `FoodEntry foodEntry` (nullable), `SheetEntry oldEntry` (nullable), `double newServings`, `MealCategory newMeal` (nullable); static factories `forAdd(date, foodEntry, tabName)`, `forEdit(date, oldEntry, newServings, newMeal)`, `forDelete(date, entry)`
- [x] T011 Create `DailyDataCacheStore.java` interface in `app/src/main/java/com/nutritrack/app/cache/DailyDataCacheStore.java`: methods `loadDate(String date, GoogleAccountCredential credential, Context context, DailyDataLoadCallback callback)`, `getCached(String date)`, `isReady(String date)`, `applyAdd(String date, SheetEntry newEntry, FoodEntry entryForApi, GoogleAccountCredential credential, Context context, SyncFailureCallback failureCallback)`, `applyEdit(String date, SheetEntry oldEntry, double newServings, MealCategory newMeal, GoogleAccountCredential credential, Context context, SyncFailureCallback failureCallback)`, `applyDelete(String date, SheetEntry entry, GoogleAccountCredential credential, Context context, SyncFailureCallback failureCallback)`, `invalidate(String date)` — verify T003 tests pass

**Checkpoint**: All foundational models and interfaces exist. User story implementation can begin.

---

## Phase 3: User Story 1 — Date Selected: Data Loads Into Cache (Priority: P1) 🎯 MVP

**Goal**: When a date is selected on the Dashboard, all data loads into cache once. All subsequent reads from the Dashboard and meal detail views use cache — no further network calls.

**Independent Test**: Navigate to a date. Disable network. Tap any meal chip. Meal detail shows entries immediately with no loading spinner or error.

### Tests for User Story 1

> **Write these tests FIRST. Verify they FAIL before implementation.**

- [x] T012 [P] [US1] Write failing test `DailyDataCacheTest` in `app/src/test/java/com/nutritrack/app/cache/DailyDataCacheTest.java`: (a) `loadDate` when date is already READY fires callback immediately with no new thread; (b) `loadDate` when LOADING does not start a second load; (c) `getCached` returns null for unknown date; (d) `isReady` returns false for LOADING, ERROR, and unknown date; (e) `isReady` returns true when state is READY
- [x] T013 [P] [US1] Write failing test `SheetsEntryRepository_loadDailyDataTest` in `app/src/test/java/com/nutritrack/app/repository/SheetsEntryRepository_loadDailyDataTest.java`: (a) `loadDailyData` returns `DailyData` with correct date, totals, and entries; (b) returns DailyData with `DailyTotals.zero()` and empty entries list when tab does not exist; (c) performs only ONE tab-existence check (not two)

### Implementation for User Story 1

- [x] T014 [US1] Add `DailyData loadDailyData(String date)` method to `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: performs single tab-existence check, then fetches entries via `getEntries` logic and totals via `getDailyTotals` logic in same method; returns `new DailyData(date, totals, entries)` — verify T013 tests pass
- [x] T015 [US1] Create `DailyDataCache.java` singleton in `app/src/main/java/com/nutritrack/app/cache/DailyDataCache.java`: implements `DailyDataCacheStore`; backing store is `ConcurrentHashMap<String, DailyCacheEntry>`; `private static DailyDataCache instance`; `static getInstance()` factory; `AtomicLong loadGeneration` field; `loadDate()` implementation: if READY fire callback on main thread immediately, if LOADING no-op, otherwise start load thread (set LOADING, increment generation, call `SheetsEntryRepository.loadDailyData()`, check generation, store result, fire callback on main thread); `getCached()`, `isReady()`, `invalidate()` implementations — verify T012 tests pass
- [x] T016 [US1] Modify `DashboardActivity.loadDailyTotals()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: rename to `loadDateIntoCache(String date)`; call `DailyDataCache.getInstance().loadDate(date, credential, context, callback)` instead of directly calling repository; in `callback.onLoaded()` bind totals from `entry.getTotals()` and hide loading indicator; in `callback.onError()` show zeros and hide loading indicator (per FR-010 do not show stale data); update all call sites (`onCreate`, `onResume`, `navigateDate`, `showDatePicker`, `btnToday` onClick) to use `loadDateIntoCache(getSelectedTabName())`
- [x] T017 [US1] Modify `DashboardActivity.onResume()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: only call `loadDateIntoCache()` if the date is NOT already READY in cache (`!DailyDataCache.getInstance().isReady(getSelectedTabName())`); weekly view path unchanged
- [x] T018 [US1] Modify `MealDetailActivity.loadEntriesAndTotals()` in `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java`: check `DailyDataCache.getInstance().isReady(date)` first; if READY read entries from `cache.getCached(date).getEntries()`, filter by meal category, compute nutrition map from `FoodListCache.load(context)`, bind totals — no network call; if not READY trigger `loadDate()` with callback that calls this method again on load

**Checkpoint**: Navigate to a date → loading indicator → data shown. Disable network. Open any meal detail → data shows instantly.

---

## Phase 4: User Story 2 — New Entry Added: Write-Through Cache (Priority: P1)

**Goal**: Adding, editing, or deleting a food entry updates the cache immediately. The UI reflects the change instantly. Background sync pushes to API.

**Independent Test**: Add a food entry. Before background sync completes, navigate away and back to the same date. The new entry appears immediately with no network call.

### Tests for User Story 2

> **Write these tests FIRST. Verify they FAIL before implementation.**

- [x] T019 [P] [US2] Write failing test `BackgroundSyncManagerTest` in `app/src/test/java/com/nutritrack/app/cache/BackgroundSyncManagerTest.java`: (a) `enqueue` with operation that succeeds on first attempt → no failure callback; (b) operation that fails twice then succeeds → no failure callback; (c) operation that fails three times → `onSyncFailed` called with correct date and type; (d) `invalidate()` called on cache after three failures
- [x] T020 [P] [US2] Write failing test for write-through in `DailyDataCacheTest` (extend existing): (a) `applyDelete` removes entry from cached entries list and recomputes totals via `MealTotalsService`; (b) `applyAdd` appends entry to cached entries list and recomputes totals; (c) `applyEdit` updates matching entry and recomputes totals

### Implementation for User Story 2

- [x] T021 [US2] Create `BackgroundSyncManager.java` in `app/src/main/java/com/nutritrack/app/cache/BackgroundSyncManager.java`: static method `enqueue(SyncOperation op, GoogleAccountCredential credential, Context context, SyncFailureCallback failureCallback)`; spawns a new `Thread`; up to 3 attempts with 1-second sleep between failures; on each attempt calls the appropriate `SheetsEntryRepository` method based on `op.getType()` (ADD → `ensureDailyTabExists` + `insertEntry`, EDIT → `updateEntry`, DELETE → `deleteEntry`); on exhausting retries: posts `failureCallback.onSyncFailed()` via `new Handler(Looper.getMainLooper()).post(...)` and calls `DailyDataCache.getInstance().invalidate(op.getDate())` — verify T019 tests pass
- [x] T022 [US2] Add `applyAdd`, `applyEdit`, `applyDelete` implementations to `DailyDataCache.java` in `app/src/main/java/com/nutritrack/app/cache/DailyDataCache.java`: each method (a) retrieves current `DailyCacheEntry` for the date, (b) builds updated entries list (add/remove/replace the SheetEntry), (c) recomputes `DailyTotals` via `MealTotalsService.compute(newEntries, FoodListCache.load(context))`, (d) stores new `DailyCacheEntry.withMutation(newEntries, newTotals)`, (e) calls `BackgroundSyncManager.enqueue(SyncOperation.forXxx(...), credential, context, failureCallback)` — verify T020 tests pass
- [x] T023 [US2] Modify `MealDetailActivity.deleteEntry()` in `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java`: replace direct `SheetsEntryRepository.deleteEntry()` thread with `DailyDataCache.getInstance().applyDelete(date, entry, credential, context, syncFailureCallback)` where `syncFailureCallback` shows toast `R.string.sync_failed_toast`; update UI from cache after apply (re-read entries from `DailyDataCache.getCached(date)`, filter, rebind)
- [x] T024 [US2] Modify `EditEntryActivity.setupButtons()` in `app/src/main/java/com/nutritrack/app/ui/EditEntryActivity.java`: replace direct `SheetsEntryRepository.updateEntry()` thread with `DailyDataCache.getInstance().applyEdit(date, originalEntry, currentServings, selectedMealCategory, credential, context, syncFailureCallback)` where `syncFailureCallback` shows toast; call `finish()` immediately after apply (MealDetailActivity reads updated entries from cache on resume)
- [x] T025 [US2] Modify the food save flow in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java` (or `FoodDetailActivity.java` — whichever calls `SheetsEntryRepository.insertEntry()`): after the repository insert, also call `DailyDataCache.getInstance().applyAdd(date, newSheetEntry, foodEntry, credential, context, failureCallback)`; build `SheetEntry` from the food entry data so the cache contains the new entry immediately; Dashboard reads updated totals from cache on `onResume`

**Checkpoint**: Add/edit/delete any entry → change appears instantly in meal detail → toast only appears if sync fails.

---

## Phase 5: User Story 3 — Navigating Between Dates: Multi-Date Cache (Priority: P2)

**Goal**: Previously viewed dates are retained in cache. Navigating back to a cached date shows data instantly with no network call.

**Independent Test**: View date A (cache loads). Navigate to date B (cache loads). Navigate back to date A. Data appears instantly — no loading spinner.

### Tests for User Story 3

> **Write these tests FIRST. Verify they FAIL before implementation.**

- [x] T026 [P] [US3] Write failing test in `DailyDataCacheTest` (extend existing): (a) after loading date A, navigating to date B and back to date A → `getCached("A")` returns READY entry without re-triggering a load; (b) `loadDate` for a new date does not remove or overwrite other dates in the cache

### Implementation for User Story 3

- [x] T027 [US3] Verify and confirm `DashboardActivity` date navigation in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: `navigateDate()`, `showDatePicker()`, and `btnToday` onClick all call `loadDateIntoCache(newDate)` — `DailyDataCache.loadDate()` already checks `isReady` and skips load if READY; confirm there is no code that clears or invalidates the map when date changes (the `ConcurrentHashMap` retains all dates automatically); if any cache-clearing code was accidentally added, remove it — verify T026 tests pass
- [x] T028 [US3] Verify `DashboardActivity.onResume()` skip logic in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: confirm the `isReady` guard from T017 is correctly guarding both the daily and (if applicable) the cache-based paths; write a quick manual test per quickstart.md Scenario 2

**Checkpoint**: Navigate A → B → A. Date A data appears instantly on second visit.

---

## Phase 6: User Story 4 — Sync Error: Cache Invalidation (Priority: P2)

**Goal**: When a write-through sync fails after 3 retries, the user is notified via toast, and the cache entry is marked dirty. The app does not silently diverge from the remote store.

**Independent Test**: Add an entry with network disabled. After ~3 seconds (3 retry attempts × 1s sleep), a toast appears indicating the sync failed. The entry still shows in the UI (local cache), but the cache state is DIRTY.

### Tests for User Story 4

> **Write these tests FIRST. Verify they FAIL before implementation.**

- [x] T029 [P] [US4] Write failing test in `BackgroundSyncManagerTest` (extend existing): (a) after three failures the `SyncFailureCallback.onSyncFailed()` is called on the main thread; (b) `DailyDataCache.invalidate(date)` sets state to DIRTY; (c) a subsequent `isReady(date)` returns false after invalidation; (d) `getCached(date)` still returns the entry (data preserved) but with DIRTY state

### Implementation for User Story 4

- [x] T030 [US4] Verify `BackgroundSyncManager` failure handling from T021 in `app/src/main/java/com/nutritrack/app/cache/BackgroundSyncManager.java`: confirm the `Handler(Looper.getMainLooper()).post()` call for `failureCallback.onSyncFailed()` is present; confirm `DailyDataCache.getInstance().invalidate()` call is present — these were implemented in T021 but verify T029 tests pass
- [x] T031 [US4] Update `DailyDataCache.invalidate()` in `app/src/main/java/com/nutritrack/app/cache/DailyDataCache.java`: if entry exists, replace with a new `DailyCacheEntry` preserving `date`, `totals`, and `entries` but with `state = DIRTY` (not ERROR — data is preserved locally); if entry does not exist, no-op — verify T029(b)(c)(d) pass
- [x] T032 [US4] Verify `SyncFailureCallback` implementations in `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java` and `app/src/main/java/com/nutritrack/app/ui/EditEntryActivity.java` (from T023, T024): confirm they display `R.string.sync_failed_toast` as a `Toast.LENGTH_LONG` toast; no additional work needed if already wired — verify T029(a) passes

**Checkpoint**: Disable network, delete entry → entry disappears immediately → ~3s later toast appears.

---

## Phase 7: Polish & Cross-Cutting Concerns

- [ ] T033 [P] Verify all acceptance scenarios from `specs/012-daily-data-cache/quickstart.md` manually: run through all 6 scenarios on device/emulator to confirm expected behavior
- [x] T034 [P] Remove any now-dead code in `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java`: the old `SheetsFoodRepository.refreshFoodList()` call in `loadEntriesAndTotals()` is replaced by `FoodListCache.load(context)` — confirm it is removed and no duplicate calls remain
- [x] T035 Verify build is green and all unit tests pass: run `./gradlew test` from repo root; fix any compilation errors or test failures before marking complete

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — start immediately
- **Phase 2 (Foundational)**: Depends on Phase 1 — BLOCKS all user stories
- **Phase 3 (US1)**: Depends on Phase 2 — core cache read path
- **Phase 4 (US2)**: Depends on Phase 3 — write-through requires cache read path to exist
- **Phase 5 (US3)**: Depends on Phase 3 — multi-date confirmed after cache is functional
- **Phase 6 (US4)**: Depends on Phase 4 — failure handling requires write-through path
- **Phase 7 (Polish)**: Depends on Phases 3–6

### User Story Dependencies

- **US1 (P1)**: Start after Phase 2 (Foundational) — no dependency on other stories
- **US2 (P1)**: Depends on US1 — write-through requires cache to be populated first
- **US3 (P2)**: Depends on US1 — multi-date behavior extends the single-date cache
- **US4 (P2)**: Depends on US2 — sync error handling extends write-through

### Within Each Phase

- Tests MUST be written and verified to FAIL before implementation
- Models/enums before services
- Interface before implementation

### Parallel Opportunities

- T002, T003, T004, T005, T006, T007, T008 (Phase 2) — all different files, run in parallel
- T012, T013 (US1 tests) — different files, run in parallel
- T019, T020 (US2 tests) — different files, run in parallel
- T026 (US3 tests) and T029 (US4 tests) — independent

---

## Parallel Example: Phase 2 (Foundational)

```
Launch all together (different files, no dependencies):
  Task: "Write DailyCacheEntryTest in .../cache/DailyCacheEntryTest.java"          [T002]
  Task: "Write DailyDataTest in .../model/DailyDataTest.java"                      [T003]
  Task: "Create CacheState.java enum"                                              [T004]
  Task: "Create DailyDataLoadCallback.java interface"                              [T005]
  Task: "Create SyncOperationType.java enum"                                       [T006]
  Task: "Create SyncFailureCallback.java interface"                                [T007]
  Task: "Create DailyData.java model"                                              [T008]
Then sequentially (depends on above):
  Task: "Create DailyCacheEntry.java — verify T002 passes"                        [T009]
  Task: "Create SyncOperation.java"                                                [T010]
  Task: "Create DailyDataCacheStore.java interface"                                [T011]
```

---

## Implementation Strategy

### MVP First (User Stories 1 + 2 Only)

1. Complete Phase 1: Setup (T001)
2. Complete Phase 2: Foundational (T002–T011) — CRITICAL
3. Complete Phase 3: US1 — date loads into cache, reads from cache (T012–T018)
4. **STOP and VALIDATE**: Navigate to date, disable network, open meal detail — works
5. Complete Phase 4: US2 — write-through mutations (T019–T025)
6. **STOP and VALIDATE**: Add/delete entry — appears instantly, sync failure shows toast
7. Deploy MVP

### Full Delivery

8. Complete Phase 5: US3 — multi-date (T026–T028)
9. Complete Phase 6: US4 — sync error handling (T029–T032)
10. Complete Phase 7: Polish (T033–T035)

---

## Notes

- **TDD is mandatory** (NutriTrack Constitution §III): write test → verify FAIL → implement → verify PASS → refactor
- `[P]` tasks operate on different files — safe to run simultaneously
- `DailyDataCache.getInstance()` is the single session-scoped cache — consistent with `MainActivity.sharedCredential` pattern
- Weekly view (Dashboard toggle) remains unchanged — reads Sheets directly per spec assumption
- Food list is read from `FoodListCache` (SharedPreferences) for local totals recomputation — not part of the daily data cache
- Cache has no eviction — all visited dates stay in memory for the session (eviction deferred to 013-cache-expiration)
- Pending syncs are lost on app close (persistence deferred to 014-persistent-sync-queue)
