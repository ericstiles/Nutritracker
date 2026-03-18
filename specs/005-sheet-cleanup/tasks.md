# Tasks: Sheet Cleanup

**Input**: Design documents from `/specs/005-sheet-cleanup/`
**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, contracts/

**Tests**: Included — constitution requires TDD (Red-Green-Refactor cycle).

**Organization**: Tasks grouped by user story for independent implementation and testing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

---

## Phase 1: Setup

**Purpose**: Create new model classes and interfaces.

- [X] T001 [P] Create `CleanupCandidate` model with fields: tabName (String), sheetId (int), position (int) in `app/src/main/java/com/nutritrack/app/model/CleanupCandidate.java`
- [X] T002 [P] Create `CleanupResult` model with fields: deletedTabs (List<String>), failedTabs (List<String>), totalAttempted (int) in `app/src/main/java/com/nutritrack/app/model/CleanupResult.java`
- [X] T003 [P] Create `SheetCleanupRepository` interface with methods `findCleanupCandidates(int retentionDays)` returning `List<CleanupCandidate>` and `deleteSheets(List<CleanupCandidate> candidates)` returning `CleanupResult` in `app/src/main/java/com/nutritrack/app/repository/SheetCleanupRepository.java`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Implement the core cleanup logic — finding candidates by position and deleting via batch API.

**⚠️ CRITICAL**: All user stories depend on the cleanup service and repository implementation.

### Tests

- [X] T004 [P] Write failing test: `SheetCleanupService.findCandidates()` given 120 daily tabs and retention of 90 returns the last 30 tabs from the end of the list in `app/src/test/java/com/nutritrack/app/service/SheetCleanupServiceTest.java`
- [X] T005 [P] Write failing test: `SheetCleanupService.findCandidates()` filters out non-daily tabs ("Base", "List") — only tabs matching `^\d{1,2}/\d{1,2}$` are considered in `app/src/test/java/com/nutritrack/app/service/SheetCleanupServiceTest.java`
- [X] T006 [P] Write failing test: `SheetCleanupService.findCandidates()` given fewer daily tabs than retention period returns empty list in `app/src/test/java/com/nutritrack/app/service/SheetCleanupServiceTest.java`
- [X] T007 [P] Write failing test: `SheetCleanupService.findCandidates()` validates minimum retention period of 1 day in `app/src/test/java/com/nutritrack/app/service/SheetCleanupServiceTest.java`

### Implementation

- [X] T008 Create `SheetCleanupService` with `findCandidates(List<Sheet> allSheets, int retentionDays)` — filter to daily tabs by regex, assume position order (oldest at end), return tabs beyond the retention count from the end in `app/src/main/java/com/nutritrack/app/service/SheetCleanupService.java`
- [X] T009 Verify all tests from T004-T007 pass
- [X] T010 Implement `findCleanupCandidates(int retentionDays)` in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` — call `spreadsheets().get()` to list all tabs, pass to `SheetCleanupService.findCandidates()`, return result
- [X] T011 Implement `deleteSheets(List<CleanupCandidate> candidates)` in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` — create `DeleteSheetRequest` for each candidate's sheetId, execute via `batchUpdate`, split into batches of 100 if needed, return `CleanupResult` with deleted/failed lists

**Checkpoint**: Cleanup service identifies candidates and repository can delete tabs. UI work can begin.

---

## Phase 3: User Story 1 - Delete Old Daily Tabs with Confirmation (Priority: P1) 🎯 MVP

**Goal**: Users can initiate cleanup from settings, see a confirmation screen, confirm or cancel, and see results.

**Independent Test**: Spreadsheet with 120 days of tabs, initiate cleanup with 90-day retention, confirm deletion, verify 30 oldest tabs are removed.

### Implementation for User Story 1

- [X] T012 [P] [US1] Create `activity_cleanup_confirm.xml` layout with: progress indicator (loading state), RecyclerView for tab list (preview state), total count text, confirm button, cancel button, result summary text (result state) in `app/src/main/res/layout/activity_cleanup_confirm.xml`
- [X] T013 [P] [US1] Add "Clean Up Old Tabs" button to `app/src/main/res/layout/activity_settings.xml`
- [X] T014 [US1] Add cleanup button click handler in `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java` — navigate to `CleanupConfirmActivity` with retention period as intent extra (default 90)
- [X] T015 [US1] Create `CleanupConfirmActivity` in `app/src/main/java/com/nutritrack/app/ui/CleanupConfirmActivity.java` — implement Loading state: fetch candidates via `SheetCleanupRepository.findCleanupCandidates()` on background thread, show progress indicator
- [X] T016 [US1] Implement Preview state in `CleanupConfirmActivity` — display candidates in RecyclerView with tab names, show total count, enable confirm/cancel buttons
- [X] T017 [US1] Implement Empty state in `CleanupConfirmActivity` — show "No tabs to clean up" message with back button when candidate list is empty
- [X] T018 [US1] Implement confirm action in `CleanupConfirmActivity` — call `SheetCleanupRepository.deleteSheets()` on background thread, show Deleting state (progress indicator, disable buttons)
- [X] T019 [US1] Implement Result state in `CleanupConfirmActivity` — show "X tabs deleted" summary, show failed tabs if any, done button to return to settings
- [X] T020 [US1] Implement cancel action in `CleanupConfirmActivity` — finish activity, return to settings without deleting anything
- [X] T021 [US1] Register `CleanupConfirmActivity` in `app/src/main/AndroidManifest.xml`

**Checkpoint**: Full cleanup flow works with hardcoded 90-day retention. MVP is deliverable.

---

## Phase 4: User Story 2 - Configure Retention Period (Priority: P2)

**Goal**: Users can change the retention period in settings, and the cleanup uses the configured value.

**Independent Test**: Change retention to 30 days, run cleanup, verify only tabs beyond 30-day count are flagged.

### Implementation for User Story 2

- [X] T022 [US2] Add retention period `EditText` (number input, hint "90") and label to `app/src/main/res/layout/activity_settings.xml`
- [X] T023 [US2] Add `saveRetentionDays(Context, int)` and `getRetentionDays(Context)` static methods to `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java` — use SharedPreferences key `"retention_days"` in `"nutritrack_settings"` store, default 90
- [X] T024 [US2] Load saved retention period into EditText on settings open, save on button press with minimum validation (must be >= 1) in `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`
- [X] T025 [US2] Update cleanup button handler to pass the configured retention period (not hardcoded 90) to `CleanupConfirmActivity` in `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`

**Checkpoint**: Retention period is configurable and persists across sessions.

---

## Phase 5: User Story 3 - Preview Before Deletion (Priority: P3)

**Goal**: Confirmation screen shows individual tab names sorted oldest to newest.

**Independent Test**: Verify tab names listed match the daily tabs beyond the retention count, sorted oldest first.

### Implementation for User Story 3

- [X] T026 [US3] Ensure candidates in RecyclerView display tab names (e.g., "1/1", "1/2") sorted from oldest to newest (reverse of their position order) in `app/src/main/java/com/nutritrack/app/ui/CleanupConfirmActivity.java`
- [X] T027 [US3] Verify no tabs within the retention period appear in the preview list — add visual separator or header showing "Tabs older than X days" in `app/src/main/java/com/nutritrack/app/ui/CleanupConfirmActivity.java`

**Checkpoint**: Users can review exact tab names before confirming deletion.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [X] T028 Handle network errors in CleanupConfirmActivity — show Error state with retry/back buttons in `app/src/main/java/com/nutritrack/app/ui/CleanupConfirmActivity.java`
- [X] T029 Implement partial failure display — show which tabs were deleted and which failed with tab names in Result state in `app/src/main/java/com/nutritrack/app/ui/CleanupConfirmActivity.java`
- [X] T030 Verify "Base" and "List" tabs are never included in candidates regardless of position or count in `app/src/test/java/com/nutritrack/app/service/SheetCleanupServiceTest.java`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can start immediately
- **Foundational (Phase 2)**: Depends on Setup (models + interface must exist)
- **User Story 1 (Phase 3)**: Depends on Foundational (service + repository must work)
- **User Story 2 (Phase 4)**: Can start after Setup — settings UI is independent of cleanup logic. But full testing requires US1.
- **User Story 3 (Phase 5)**: Depends on US1 (needs CleanupConfirmActivity to exist)
- **Polish (Phase 6)**: Depends on all user stories being complete

### User Story Dependencies

- **User Story 1 (P1)**: Can start after Foundational — no dependencies on US2/US3
- **User Story 2 (P2)**: Settings UI can be built in parallel with US1, but integration testing requires US1
- **User Story 3 (P3)**: Depends on US1 (needs the confirmation screen)

### Within Each User Story

- Tests written and FAIL before implementation (T004-T007 before T008)
- Models before interfaces, interfaces before implementations
- Repository before UI (UI calls repository)

### Parallel Opportunities

- T001, T002, T003 can all run in parallel (different files)
- T004, T005, T006, T007 can all run in parallel (different test methods)
- T012, T013 can run in parallel (different layout files)
- US2 settings UI (T022-T024) can run in parallel with US1 confirmation screen

---

## Parallel Example: Setup

```bash
# Create all models and interface in parallel:
Task: "T001 - Create CleanupCandidate model"
Task: "T002 - Create CleanupResult model"
Task: "T003 - Create SheetCleanupRepository interface"
```

## Parallel Example: Foundational Tests

```bash
# Write all failing tests in parallel:
Task: "T004 - Test candidate selection with 120 tabs"
Task: "T005 - Test non-daily tab filtering"
Task: "T006 - Test empty result when within retention"
Task: "T007 - Test minimum retention validation"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup (models + interface)
2. Complete Phase 2: Foundational (service + repository + tests)
3. Complete Phase 3: User Story 1 (settings button + confirmation flow)
4. **STOP and VALIDATE**: Full cleanup flow works with 90-day default
5. Deploy if ready — configurable retention and detailed preview follow

### Incremental Delivery

1. Setup + Foundational → cleanup logic tested ✓
2. Add US1 → cleanup flow works → Deploy (MVP!)
3. Add US2 → configurable retention → Deploy
4. Add US3 → detailed tab preview → Deploy
5. Polish → error handling + partial failures → Final

---

## Notes

- Total: 30 tasks (3 setup, 8 foundational, 10 US1, 4 US2, 2 US3, 3 polish)
- Position-based candidate identification (no date parsing needed)
- Batch deletion via single `batchUpdate` API call (split at 100 if needed)
- Retention period stored in SharedPreferences alongside spreadsheet ID
- "Base" and "List" tabs are always excluded via regex filter
