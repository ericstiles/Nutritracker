---
description: "Task list for 047-sheets-sync: Google Sheets Push/Pull"
---

# Tasks: Google Sheets Sync (Push & Pull)

**Input**: Design documents from `/specs/047-sheets-sync/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, quickstart.md

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2)

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: No new project initialization needed — existing Android project structure is reused.

- [x] T001 Verify branch `047-sheets-sync` is checked out and `./gradlew test` passes clean before any changes

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core DAO and repository methods that both Push and Pull depend on.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [x] T002 Add `deleteAllForDate(String date)` to `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` — `db.delete("food_entries", "date = ?", new String[]{date})`
- [x] T003 Add `replaceAll(String date, List<FoodEntry> entries)` to `app/src/main/java/com/nutritrack/app/db/FoodEntryDao.java` — SQLite transaction wrapping `deleteAllForDate` + insert loop
- [x] T004 Add `replaceAllEntriesForDate(String date, List<FoodEntry> entries)` to `app/src/main/java/com/nutritrack/app/repository/SqliteEntryRepository.java` — delegates to `foodEntryDao.replaceAll`
- [x] T005 Write unit test for `deleteAllForDate` in `app/src/test/java/com/nutritrack/app/db/FoodEntryDaoTest.java` — insert rows for two dates, call `deleteAllForDate` on one, verify only that date's rows are deleted and other date is unaffected
- [x] T006 Run `./gradlew test` and confirm T005 passes

**Checkpoint**: Foundation ready — Push and Pull stories can now proceed.

---

## Phase 3: User Story 1 — Push Today's Meals to Google Sheets (Priority: P1) 🎯 MVP

**Goal**: User taps Push; local SQLite entries for the displayed date are written to a Google Sheets tab (delete + recreate if tab exists).

**Independent Test**: With entries logged for today and a Google account signed in, tap Push. Open the spreadsheet — the tab for today's date exists with the correct entries. Tap Push again — existing tab is replaced, not appended.

### Implementation for User Story 1

- [x] T007 [US1] Add `pushDayToSheets(String date, List<SheetEntry> entries) throws Exception` to `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` per quickstart.md sketch: fetch spreadsheet metadata, find and delete existing tab by name if present, call `ensureDailyTabExists(date)`, loop `insertEntry(new FoodEntry(entry.getFoodName(), entry.getServingCount(), entry.getMealCategory()), date)` for each entry
- [x] T008 [US1] Add horizontal `LinearLayout` button row (Push + Pull, equal weight) to `app/src/main/res/layout/activity_dashboard.xml` below the existing totals/chip section — use `weightSum="2"`, each button `layout_weight="1"`, IDs `@+id/btnPushToSheets` and `@+id/btnPullFromSheets`
- [x] T009 [US1] Add `ExecutorService executor` field, `btnPushToSheets` / `btnPullFromSheets` view fields, and `setSyncButtonsEnabled(boolean)` helper to `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`
- [x] T010 [US1] Wire `btnPushToSheets` click handler in `DashboardActivity.java`: auth guard on `MainActivity.sharedCredential`, call `setSyncButtonsEnabled(false)`, run `sheetsRepo.pushDayToSheets(date, entries)` on `executor`, show success/failure Toast and re-enable on `runOnUiThread`

**Checkpoint**: Push button visible on dashboard; tap Push with entries logged → Sheets tab created/replaced correctly.

---

## Phase 4: User Story 2 — Pull Today's Meals from Google Sheets (Priority: P2)

**Goal**: User taps Pull; Sheets entries for the displayed date replace all local SQLite entries for that date atomically.

**Independent Test**: With a Sheets tab containing entries for today, tap Pull. Local entries match the sheet exactly including entries not previously in the app. Tapping Pull on a date with no Sheets tab shows "No data found" and leaves local entries unchanged.

### Implementation for User Story 2

- [x] T011 [US2] Wire `btnPullFromSheets` click handler in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: auth guard, `setSyncButtonsEnabled(false)`, run `sheetsRepo.getEntries(date)` on `executor`, convert `SheetEntry` list to `FoodEntry` list via `new FoodEntry(e.getFoodName(), e.getServingCount(), e.getMealCategory())`, call `sqliteRepo.replaceAllEntriesForDate(date, foodEntries)`, call `loadDateIntoCache(date)` on `runOnUiThread` to refresh UI, show success Toast and re-enable; handle empty-entries case with "No data found for this date" Toast (no local change)

**Checkpoint**: Pull button replaces local entries with sheet data; "No data found" message shown when tab is absent.

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: Verify correctness and run all tests.

- [x] T012 Run `./gradlew test` — all unit tests must pass including T005
- [x] T013 Manually verify quickstart.md acceptance steps 1–7 on emulator (or note emulator-only steps)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — run immediately
- **Phase 2 (Foundational)**: Depends on Phase 1 — **blocks both user stories**
- **Phase 3 (US1 Push)**: Depends on Phase 2 completion
- **Phase 4 (US2 Pull)**: Depends on Phase 2 completion (T004 `replaceAllEntriesForDate`); can start in parallel with Phase 3
- **Phase 5 (Polish)**: Depends on Phase 3 + Phase 4 completion

### Within Each User Story

- T007 (pushDayToSheets) before T010 (Push click handler)
- T008 (layout XML) before T009/T010/T011 (DashboardActivity view binding)
- T009 (fields + helper) before T010 and T011 (click handlers)
- T011 (Pull handler) depends on T009 (fields + helper already added) and T004 (replaceAllEntriesForDate)

### Parallel Opportunities

- T002 and T005 (new DAO method + its test) can be written together
- T007 (SheetsEntryRepository) and T008 (layout XML) have no file conflicts — can run in parallel
- Phase 3 and Phase 4 implementation tasks can proceed in parallel once Phase 2 is done (different methods, same file — coordinate T009 first, then T010/T011 can proceed)

---

## Parallel Example: Phase 2 + Phase 3

```bash
# Phase 2 — foundation (sequential within phase due to same file):
T002 → T003 → T004 in FoodEntryDao/SqliteEntryRepository
T005 → T006: unit test + verify

# Phase 3 — parallel opportunities:
Task: "T007 pushDayToSheets in SheetsEntryRepository.java"
Task: "T008 layout XML button row in activity_dashboard.xml"
# Then: T009 → T010 sequentially in DashboardActivity.java
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup verification
2. Complete Phase 2: Foundational DAO/repository methods
3. Complete Phase 3: US1 Push button
4. **STOP and VALIDATE**: Push entries to Sheets, confirm tab created/replaced
5. Proceed to Phase 4 (Pull) only after Push is confirmed working

### Incremental Delivery

1. Phase 1 + 2 → Foundation ready
2. Phase 3 → Push working (MVP — backup to Sheets)
3. Phase 4 → Pull working (restore from Sheets)
4. Phase 5 → Verified and clean

---

## Notes

- `getSelectedTabName()` in `DashboardActivity` returns the `M/D` formatted date — use this for all `date` arguments
- `MainActivity.sharedCredential` is the `GoogleAccountCredential` — null means not signed in
- `setSyncButtonsEnabled(false)` disables BOTH buttons during any operation (prevents duplicate requests per FR-008)
- The `replaceAll` transaction in `FoodEntryDao` must use `db.beginTransaction()` / `db.setTransactionSuccessful()` / `db.endTransaction()` to satisfy SC-004 (no partial state on failure)
- `ensureDailyTabExists` in `SheetsEntryRepository` already handles Base-tab duplication — do not re-implement
- `insertEntry(FoodEntry, String tabName)` already exists in `SheetsEntryRepository` — call it directly in the push loop
