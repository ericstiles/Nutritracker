# Tasks: Cleanup UX Rework

**Input**: Design documents from `/specs/007-cleanup-ux-rework/`
**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, quickstart.md

**Tests**: Included — constitution requires TDD (Red-Green-Refactor cycle). The 10 existing `SheetCleanupServiceTest` tests must be rewritten to fail before the service logic changes.

**Organization**: Tasks grouped by user story for independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to
- Include exact file paths in descriptions

---

## Phase 1: Foundational — Service Logic Inversion (Blocking US1)

**Purpose**: Invert the tab-selection logic in `SheetCleanupService` from "skip-first-N (keep)" to "take-last-N (delete)". Must be done TDD-first because US1 depends on this method.

**⚠️ CRITICAL**: All user story work depends on this logic change. Tests must fail before implementation.

### Tests (Red)

- [X] T001 Rewrite all 10 tests in `app/src/test/java/com/nutritrack/app/service/SheetCleanupServiceTest.java` to match new `tabDeleteCount` semantics:
  - `shouldReturnLastNTabsWhenDeleteCountProvided`: 120 daily tabs, `tabDeleteCount=30` → expect exactly 30 candidates (the last 30)
  - `shouldFilterOutNonDailyTabs`: 5 daily tabs + non-daily, `tabDeleteCount=2` → expect 2 candidates (last 2 daily tabs)
  - `shouldReturnAllTabsWhenCountExceedsAvailable`: 10 daily tabs, `tabDeleteCount=90` → expect 10 candidates (all daily tabs, service is lenient)
  - `shouldRejectZeroDeleteCount`: `tabDeleteCount=0` → `IllegalArgumentException`
  - `shouldRejectNegativeDeleteCount`: `tabDeleteCount=-5` → `IllegalArgumentException`
  - `shouldReturnAllTabsWhenCountEqualsAvailable`: 10 daily tabs, `tabDeleteCount=10` → all 10 returned
  - `shouldReturnOneTabWhenCountIsOne`: 3 daily tabs, `tabDeleteCount=1` → only the last tab returned
  - `shouldReturnEmptyForEmptyTabList`: empty list, any count → empty result
  - `shouldNeverIncludeBaseOrListTabs`: mixed list, `tabDeleteCount=5` → no "Base" or "List" in results
  - `shouldPreserveSheetIdAndPosition`: verify sheetId and position are copied correctly into candidates
  - Confirm all 10 tests **FAIL** before continuing (the old implementation still uses `retentionDays` semantics)

### Implementation (Green)

- [X] T002 Update `findCandidates(List<? extends TabInfo> allTabs, int tabDeleteCount)` in `app/src/main/java/com/nutritrack/app/service/SheetCleanupService.java`:
  - Rename parameter from `retentionDays` to `tabDeleteCount`
  - Change guard: `if (tabDeleteCount < 1) throw new IllegalArgumentException("Delete count must be at least 1")`
  - Remove the `dailyTabs.size() <= retentionDays` early-return check
  - Change selection: `int startIndex = Math.max(0, dailyTabs.size() - tabDeleteCount);`
  - Keep rest of the method unchanged
- [X] T003 Update `findCleanupCandidates(int tabDeleteCount)` parameter name in `app/src/main/java/com/nutritrack/app/repository/SheetCleanupRepository.java` interface
- [X] T004 Update `findCleanupCandidates(int tabDeleteCount)` call site in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` — rename the parameter and the log message
- [X] T005 Verify all 10 rewritten tests pass

**Checkpoint**: `SheetCleanupService` selects the last N tabs and is fully tested. US1 and US2 can now be implemented.

---

## Phase 2: User Story 1 — Delete a Specific Number of Oldest Tabs (Priority: P1) 🎯 MVP

**Goal**: The Settings screen has a "Number of tabs to delete" input field (replacing retention days). Pressing "Clean Up Old Tabs" validates the count, then shows the same preview-and-confirm flow. Excess-count errors are shown in the confirm screen.

**Independent Test**: Enter 4 in the tab-count field, tap "Clean Up Old Tabs" — preview screen shows exactly the 4 oldest date tabs. Enter a number larger than the available tab count — an error is shown, no preview appears.

### Settings — Remove old field, add new field

- [X] T006 [P] [US1] Remove all retention-days code from `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`:
  - Remove constants: `KEY_RETENTION_DAYS`, `DEFAULT_RETENTION_DAYS`
  - Remove field: `private EditText editRetentionDays`
  - Remove static helpers: `saveRetentionDays(Context, int)`, `getRetentionDays(Context)`
  - Remove `editRetentionDays = findViewById(...)` and `editRetentionDays.setText(...)` calls in `onCreate`
  - Remove retention-days save block from `btnSave` handler
  - Add field: `private EditText editTabDeleteCount`
  - In `onCreate`: `editTabDeleteCount = findViewById(R.id.editTabDeleteCount)`
  - In `btnCleanup` click handler: read `editTabDeleteCount.getText()`, validate >= 1, if invalid show Toast with `R.string.tab_delete_count_invalid` and return, else launch `CleanupConfirmActivity` with `EXTRA_TAB_DELETE_COUNT` intent extra

- [X] T007 [P] [US1] Update `app/src/main/res/layout/activity_settings.xml`:
  - Remove the `TextInputLayout` containing `editRetentionDays`
  - Add a new `TextInputLayout` + `TextInputEditText` with `android:id="@+id/editTabDeleteCount"`, `android:inputType="number"`, `android:hint="@string/tab_delete_count_hint"` — place this block above `btnCleanup`

- [X] T008 [P] [US1] Add string resources to `app/src/main/res/values/strings.xml`:
  - Add `tab_delete_count_hint` = "Number of oldest tabs to delete"
  - Add `tab_delete_count_invalid` = "Enter a number (1 or more)"
  - Add `cleanup_exceeds_available` = "Cannot delete %1$d tabs — only %2$d available"
  - Remove (or keep unused if safer): `retention_days_hint`, `retention_saved`, `retention_invalid`

### CleanupConfirmActivity — rename extra, add excess-count check

- [X] T009 [US1] Update `app/src/main/java/com/nutritrack/app/ui/CleanupConfirmActivity.java`:
  - Rename constant: `EXTRA_RETENTION_DAYS` → `EXTRA_TAB_DELETE_COUNT = "tab_delete_count"`
  - Rename field: `retentionDays` → `tabDeleteCount`
  - Change `getIntent().getIntExtra(EXTRA_RETENTION_DAYS, 90)` → `getIntent().getIntExtra(EXTRA_TAB_DELETE_COUNT, 1)`
  - In `loadCandidates()`, after fetching candidates: count available daily tabs. If `tabDeleteCount > dailyTabCount` → call `showError(getString(R.string.cleanup_exceeds_available, tabDeleteCount, dailyTabCount))`
  - Hint: the `candidates` list size after `findCleanupCandidates()` can be compared to `tabDeleteCount` — if `candidates.size() < tabDeleteCount` and `tabDeleteCount` is the issue, handle accordingly. Alternatively, fetch the total daily tab count separately or pass it via the service result.
  - Simplest approach: the `candidates` returned by `findCleanupCandidates(tabDeleteCount)` will have size = min(available, tabDeleteCount). If `candidates.size() < tabDeleteCount`, it means the count exceeded available — show the excess error.

**Checkpoint**: Users can enter a tab count, see the preview of oldest N tabs, and confirm or cancel.

---

## Phase 3: User Story 2 — Save Button at the Bottom (Priority: P2)

**Goal**: The Save button is the last interactive element on the Settings screen, positioned below "Clean Up Old Tabs".

**Independent Test**: Open Settings — the Save button appears below the "Clean Up Old Tabs" button. Change spreadsheet ID + protein goal, tap Save, close and reopen the app — both values persisted.

### Implementation

- [X] T010 [US2] Move `btnSave` in `app/src/main/res/layout/activity_settings.xml` to below `btnCleanup`:
  - Remove the `<Button android:id="@+id/btnSave" ...>` element from its current position (after the protein/fiber fields)
  - Add it as the last element in the layout, after `btnCleanup`
  - No Java changes required — `btnSave` is already wired in `onCreate`

**Checkpoint**: Save button is at the bottom, all fields save together.

---

## Phase 4: Polish & Cross-Cutting Concerns

- [X] T011 Remove the `cleanup_older_than` string from `app/src/main/res/values/strings.xml` if it is only used by the title in `CleanupConfirmActivity` (which now uses tab-count semantics). Update `txtCleanupTitle` in `CleanupConfirmActivity` if needed — e.g., display "Delete %d tabs?" using the tab count instead of "Tabs older than X days retention".
- [X] T012 Verify that any reference to `getRetentionDays()` elsewhere in the codebase (e.g., `SheetsEntryRepository`) is removed — confirm with a search for `getRetentionDays` and `KEY_RETENTION_DAYS`.
- [X] T013 Run all unit tests to confirm no regressions: `./gradlew :app:testDebugUnitTest`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 1)**: No dependencies — start immediately (TDD first)
- **US1 (Phase 2)**: Depends on Foundational — T006/T007/T008 can start in parallel after T005; T009 depends on T006 (constant rename must exist)
- **US2 (Phase 3)**: Independent of US1 — pure XML layout change, can run any time after T007 (same file)
- **Polish (Phase 4)**: After all user stories complete

### Within US1

- T006 (Java), T007 (XML), T008 (strings) are all parallel (different files)
- T009 (CleanupConfirmActivity) depends on T008 (needs the new string resource)

### Parallel Opportunities

```
# Foundational:
T001 (rewrite tests) → T002+T003+T004 (implement) → T005 (verify)

# US1:
T006 (SettingsActivity Java) ─┐
T007 (activity_settings.xml)  ├─ all parallel (different files)
T008 (strings.xml)            ─┘
T009 (CleanupConfirmActivity) → after T008

# US2:
T010 (btnSave layout move) → independent, can run alongside US1 XML work
     Note: T007 and T010 both edit activity_settings.xml — serialize these
```

---

## Implementation Strategy

### MVP First (User Story 1)

1. Phase 1: Rewrite tests → update service → verify passing (TDD)
2. Phase 2: Update Settings UI + CleanupConfirmActivity
3. **STOP and VALIDATE**: Enter a count, see correct preview, confirm deletion works
4. Deploy MVP — Save button move follows

### Incremental Delivery

1. Foundational → service correctly selects last N tabs ✓
2. Add US1 → tab-count input works end-to-end → Deploy (MVP!)
3. Add US2 → Save button at bottom → Deploy
4. Polish → cleanup strings + regression check → Final

---

## Notes

- Total: 13 tasks (5 foundational, 4 US1, 1 US2, 3 polish)
- T007 and T010 both edit `activity_settings.xml` — must run sequentially (T007 first, T010 second, or combine)
- The deletion mechanism (`deleteSheets()` in `SheetsEntryRepository`) and `CleanupTabAdapter` are untouched
- `saveRetentionDays` / `getRetentionDays` helpers are removed; no other code depends on them
