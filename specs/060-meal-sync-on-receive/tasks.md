# Tasks: Meal Sync on Receive

**Input**: Design documents from `/specs/060-meal-sync-on-receive/`  
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, quickstart.md

**Organization**: Tasks grouped by user story. US1 (P1) is the full MVP — auto-fetch on receive. US2 (P2) verifies the self-origination filter already implemented in `PubSubSubscriberAdapter`.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no shared dependencies)
- **[Story]**: Which user story ([US1], [US2])
- Exact file paths included in every task description

---

## Phase 1: Setup

**Purpose**: Get the 059 Pub/Sub infrastructure onto this branch — `MealChangeHandler`, `PubSubSubscriberAdapter`, `ChangeEventRouter`, etc. live only on `059-pubsub-sub-lifecycle`.

- [ ] T001 Rebase branch `060-meal-sync-on-receive` onto `059-pubsub-sub-lifecycle` so the pubsub infrastructure is available: run `git rebase 059-pubsub-sub-lifecycle` from the 060 branch

**Checkpoint**: `app/src/main/java/com/nutritrack/app/handler/MealChangeHandler.java` exists and `./gradlew test` passes before any changes.

---

## Phase 2: Foundational

**Purpose**: Create the `RemoteMealSyncPort` interface. It has no implementation yet, but both the test file updates and the `SheetsMealSyncAdapter` class require it to compile.

**⚠️ CRITICAL**: T003 and T004 cannot compile until T002 is complete.

- [ ] T002 Create interface `RemoteMealSyncPort` with single method `void syncForDate(String sqliteDate)` in `app/src/main/java/com/nutritrack/app/pubsub/RemoteMealSyncPort.java`. Package: `com.nutritrack.app.pubsub`. No implementation — interface only.

**Checkpoint**: `./gradlew compileDebugJavaWithJavac` succeeds with the new interface.

---

## Phase 3: User Story 1 — Auto-sync meals on receive (Priority: P1) 🎯 MVP

**Goal**: When device B receives a cross-device `MEAL_ENTRY` Pub/Sub notification, it fetches the authoritative day's entries from Google Sheets and replaces local SQLite before broadcasting `ACTION_MEAL_ENTRY_CHANGED`. The dashboard then shows remote data within 60 seconds.

**Independent Test**: Sign into two devices on the same account. Add a meal on device A. Within 60 seconds, verify device B's dashboard totals update automatically. Logs should show `SheetsMealSyncAdapter: syncForDate` on device B.

### Tests for User Story 1

> **Write these tests FIRST — they must FAIL (compilation passes but assertions fail) before implementation.**

- [ ] T003 [P] [US1] Update `app/src/test/java/com/nutritrack/app/handler/MealChangeHandlerTest.java`:
  - In `setUp()`: construct handler with `context` and a `Mockito.mock(RemoteMealSyncPort.class)`
  - Add test `onChange_callsSyncForDateWithCorrectDate`: call `handler.onChange(mealEvent("2026-06-12"))`, verify `mockPort.syncForDate("2026-06-12")` was called once via `verify()`
  - Add test `onChange_broadcastsSentEvenWhenSyncThrows`: configure mock port to throw `RuntimeException`, call `onChange`, verify the `ACTION_MEAL_ENTRY_CHANGED` broadcast is still sent
  - Existing tests (`onChange_broadcastsSentWithDate`, `onChange_applyingTwiceProducesNoDuplicateSideEffect`) must still pass after constructor change

- [ ] T004 [P] [US1] Create `app/src/test/java/com/nutritrack/app/pubsub/SheetsMealSyncAdapterTest.java`:
  - Test `syncForDate_returnsImmediately_whenCredentialNull`: set `MainActivity.sharedCredential = null`, call `adapter.syncForDate("2026-06-12")`, verify `mockSheetsRepo.getEntries()` is never called
  - Test `syncForDate_convertsDateFormat_sixTwelve`: call `adapter.syncForDate("2026-06-12")`, verify `mockSheetsRepo.getEntries("6/12")` called
  - Test `syncForDate_convertsDateFormat_leadingZeroMonth`: call `adapter.syncForDate("2026-01-05")`, verify `mockSheetsRepo.getEntries("1/5")` called
  - Test `syncForDate_replacesLocalEntries_withFetchedEntries`: configure mock `SheetsEntryRepository.getEntries("6/12")` to return 2 SheetEntry objects, verify `mockSqliteRepo.replaceAllEntriesForDate("2026-06-12", listOf2Entries)` called
  - Test `syncForDate_logsWarning_whenFetchThrows`: configure `mockSheetsRepo.getEntries()` to throw `IOException`, call `syncForDate`, verify no crash (method returns normally)

### Implementation for User Story 1

- [ ] T005 [US1] Create `app/src/main/java/com/nutritrack/app/pubsub/SheetsMealSyncAdapter.java` implementing `RemoteMealSyncPort`:
  - Constructor: `SheetsMealSyncAdapter(Context context)` — stores context for `SettingsActivity.getSpreadsheetId()` and `DatabaseProvider`
  - `syncForDate(String sqliteDate)`:
    1. Guard: `if (MainActivity.sharedCredential == null) return;`
    2. Convert date: `String[] p = sqliteDate.split("-"); String sheetsTab = Integer.parseInt(p[1]) + "/" + Integer.parseInt(p[2]);`
    3. Build `SheetsEntryRepository` using `MainActivity.sharedCredential` and `SettingsActivity.getSpreadsheetId(context)`
    4. Fetch: `List<SheetEntry> entries = sheetsRepo.getEntries(sheetsTab);`
    5. Convert: map each `SheetEntry` to `FoodEntry` (foodName, servingCount, mealCategory — discard rowIndex)
    6. Replace: `sqliteRepo.replaceAllEntriesForDate(sqliteDate, foodEntries);`
    7. Wrap the entire fetch+replace in `try/catch(Exception e)` — log warning, do not rethrow
  - Build `SqliteEntryRepository` using `new FoodEntryDao(DatabaseProvider.getDatabase(context))` and `new FoodListDao(DatabaseProvider.getDatabase(context))`

- [ ] T006 [US1] Modify `app/src/main/java/com/nutritrack/app/handler/MealChangeHandler.java`:
  - Change constructor from `MealChangeHandler(Context context)` to `MealChangeHandler(Context context, RemoteMealSyncPort remoteMealSync)`
  - Store `remoteMealSync` as a field
  - In `onChange()`: before sending the broadcast, call `try { remoteMealSync.syncForDate(date); } catch (Exception e) { Log.w(TAG, "onChange: sync failed (non-fatal)", e); }`
  - Broadcast sending remains unchanged

- [ ] T007 [US1] Wire `SheetsMealSyncAdapter` into `MealChangeHandler` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`:
  - Find where `MealChangeHandler` is constructed (search for `new MealChangeHandler`)
  - Change to: `new MealChangeHandler(this, new SheetsMealSyncAdapter(this))`
  - Add imports for `SheetsMealSyncAdapter` and `RemoteMealSyncPort` if needed

- [ ] T008 [US1] Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` — confirm all unit tests pass (including new T003/T004 tests and the existing handler/pubsub suite)

**Checkpoint**: US1 is fully functional. Two-device test (quickstart.md Scenario A) should pass.

---

## Phase 4: User Story 2 — No spurious fetch on self-origination (Priority: P2)

**Goal**: Verify the self-origination filter in `PubSubSubscriberAdapter.processMessage()` prevents `MealChangeHandler` from being called (and therefore prevents any Sheets fetch) when the own device's notification is received.

**Independent Test**: Save a meal entry on a single signed-in device. Check logs — no `SheetsMealSyncAdapter: syncForDate` line should appear.

**Note**: The filter is already implemented in `PubSubSubscriberAdapter` (checks `ownInstallationId.equals(changedBy)` and returns before routing). This phase adds a regression test.

### Tests for User Story 2

> **Write this test FIRST — it should pass immediately if the filter is working correctly.**

- [ ] T009 [P] [US2] Add test to `app/src/test/java/com/nutritrack/app/pubsub/PubSubSubscriberAdapterTest.java`:
  - Test `processMessage_doesNotRouteToHandler_whenSelfOriginated`: publish a `MEAL_ENTRY` message with `changedBy` attribute set to `ownInstallationId`, verify that the mock `ChangeEventRouter.route()` is never called
  - This confirms the filter in `processMessage()` correctly suppresses self-originated messages before they reach `MealChangeHandler` (and therefore before `syncForDate()` is ever called)

### Implementation for User Story 2

- [ ] T010 [US2] Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` — confirm T009 passes without any code changes (the filter already exists). If the test fails, inspect `PubSubSubscriberAdapter.processMessage()` and fix the filter logic.

**Checkpoint**: US1 and US2 both verified. Self-origination never triggers a Sheets fetch.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [ ] T011 Run full test suite one final time: `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` — confirm zero failures
- [ ] T012 Deploy to emulator: `/deploy` — launch app, sign in, add a meal on phone and verify emulator dashboard updates within 60 seconds (quickstart.md Scenario A)
- [ ] T013 Verify no fetch on self-save: save a meal on emulator, check logcat for absence of `SheetsMealSyncAdapter: syncForDate` (quickstart.md Scenario B)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — start immediately
- **Foundational (Phase 2)**: Depends on T001 rebase completing
- **US1 (Phase 3)**: Depends on T002 (`RemoteMealSyncPort` interface) — **blocks T003 and T004 compilation**
  - T003 and T004 (tests) can run in parallel with each other
  - T005, T006, T007 run sequentially (T005 and T006 can be parallel; T007 depends on T006)
  - T008 confirms green after all Phase 3 tasks
- **US2 (Phase 4)**: Depends on Phase 3 completion (T009 tests `MealChangeHandler` indirectly via router)
- **Polish (Phase 5)**: Depends on all story phases complete

### Within User Story 1

```
T002 → T003 [P] ─┐
      T004 [P] ─┘→ T005 [P] ─┐
                   T006 [P] ─┘→ T007 → T008
```

---

## Parallel Examples

### User Story 1 (after T002 complete)

```
# Run in parallel — different test files, no shared state:
Task: "Write failing tests for MealChangeHandler" (T003)
Task: "Write failing tests for SheetsMealSyncAdapter" (T004)

# Run in parallel — different production files:
Task: "Implement SheetsMealSyncAdapter" (T005)
Task: "Modify MealChangeHandler to inject RemoteMealSyncPort" (T006)
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Rebase (T001)
2. Complete Phase 2: Interface (T002)
3. Write failing tests (T003, T004)
4. Implement (T005, T006, T007)
5. Confirm tests pass (T008)
6. **VALIDATE**: Two-device smoke test

### Incremental Delivery

1. T001–T002 → foundation ready
2. T003–T008 → US1 complete and testable (MVP!)
3. T009–T010 → US2 regression test added
4. T011–T013 → Polish and end-to-end validation
