# Tasks: Fix Food Insert — Populate Default Column

**Input**: Design documents from `/specs/025-fix-food-default-col/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓

**TDD Note**: Constitution mandates Red-Green-Refactor. Tests must be written first and verified to FAIL before implementation.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2)

---

## Phase 1: Foundational

**Purpose**: No new project structure needed — fix touches existing files only. No blocking prerequisites beyond reading the current code.

- [x] T001 Read and understand `NewFoodListEntry.toRowValues()` in `app/src/main/java/com/nutritrack/app/model/NewFoodListEntry.java` (lines 98–117) and `addFoodToList()` in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` (line 212–246) to confirm exact insertion points before writing any tests or code

**Checkpoint**: Insertion points confirmed — ready to begin US1

---

## Phase 2: User Story 1 — Add New Food with Default Column Populated (Priority: P1) 🎯 MVP

**Goal**: Every new food row written to the sheet includes the Default column (column D) populated with the Serving value.

**Independent Test**: Open the add-food screen, enter any food with a non-zero serving size, submit — verify the row in the Google Sheet "List" tab has the same value in column D as in column C.

### Tests for User Story 1 (TDD — write and verify FAIL before implementation)

- [x] T002 [US1] Update existing test `shouldProduceCorrectColumnOrderInRowValues` in `app/src/test/java/com/nutritrack/app/model/NewFoodListEntryTest.java` to assert 17 columns total and that index 3 (column D) equals `servingSize` and index 4 equals `measurement` — run test, verify it FAILS (currently asserts 16 cols and measurement at index 3)
- [x] T003 [P] [US1] Add new test `shouldMirrorServingSizeAsDefaultColumnValue` in `app/src/test/java/com/nutritrack/app/model/NewFoodListEntryTest.java`: create entry with serving size 2.5, assert `row.get(3)` equals 2.5 — run test, verify it FAILS

### Implementation for User Story 1

- [x] T004 [US1] Fix `toRowValues()` in `app/src/main/java/com/nutritrack/app/model/NewFoodListEntry.java`: insert `servingSize` at list index 3 (column D) so that `measurement` shifts to index 4 and all subsequent values shift right by one — result is 17 values total
- [x] T005 [US1] Update range string in `addFoodToList()` in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java` (line 217): change `"List!A:P"` to `"List!A:Q"`
- [x] T006 [US1] Run all tests in `NewFoodListEntryTest.java` — verify T002 and T003 are now GREEN and no other tests regressed

**Checkpoint**: US1 complete — `toRowValues()` produces 17 values with Default at column D; insert range covers column Q

---

## Phase 3: User Story 2 — Edit Existing Food Updates Default Column (Priority: P2)

**Goal**: Scaffold a `updateFoodInList()` method in the repository that writes all 17 columns (including Default) for an edited food row, so the layer is correct when a future edit UI is built.

**Scope note**: No edit UI is created in this spec. This phase implements and tests the data-write layer only.

**Independent Test**: Unit test that `updateFoodInList()` calls the Sheets API with a 17-value row where index 3 equals `servingSize`.

### Tests for User Story 2 (TDD — write and verify FAIL before implementation)

- [x] T007 [US2] Add test `shouldScaffoldUpdateFoodInListWithSeventeenColumns` in `app/src/test/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java`: create a `NewFoodListEntry` with known serving size, call `updateFoodInList(rowNum, entry)` on a mocked-Sheets repository, assert the method exists and that `entry.toRowValues().size()` equals 17 with Default at index 3 — run test, verify it FAILS (method does not exist yet)

### Implementation for User Story 2

- [x] T008 [US2] Add method `updateFoodInList(int sheetRow, NewFoodListEntry entry)` to `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: build range `"List!A" + sheetRow + ":Q" + sheetRow`, call `sheetsService.spreadsheets().values().update(spreadsheetId, range, body).setValueInputOption("RAW").execute()` using `entry.toRowValues()` — pattern follows existing `update()` calls in the same file
- [x] T009 [US2] Run T007 test — verify it is now GREEN; run full test suite and verify no regressions

**Checkpoint**: US2 complete — `updateFoodInList()` scaffolded and tested; edit UI can call this method in a future spec

---

## Phase 4: Polish & Verification

- [x] T010 [P] Verify `SheetsFoodRepository.parseRow()` in `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java` (line 83–117): confirm the existing `defaultServings = toDoubleOrZero(row.get(2 + offset))` reads column D correctly for a 17-column row with category — no code change expected, document confirmation in a code comment if helpful
- [x] T011 Run the full unit test suite (`./gradlew test`) and confirm all tests pass with zero failures

---

## Dependencies & Execution Order

### Phase Dependencies

- **Foundational (Phase 1)**: No dependencies — start immediately
- **US1 (Phase 2)**: Depends on Phase 1 read task (T001) — can begin once T001 done
- **US2 (Phase 3)**: Depends on T004 (toRowValues fix) being complete — `updateFoodInList` must use the corrected 17-column `toRowValues()`
- **Polish (Phase 4)**: Depends on all prior phases complete

### Within Each User Story

- Tests (T002, T003, T007) MUST be written and verified FAIL before implementation (T004, T005, T008)
- T002 and T003 can run in parallel (same file but independent test methods)
- T004 and T005 can run in parallel (different files, no dependency on each other)

---

## Parallel Example: User Story 1

```
# Write RED tests in parallel:
Task T002: Update shouldProduceCorrectColumnOrderInRowValues (NewFoodListEntryTest.java)
Task T003: Add shouldMirrorServingSizeAsDefaultColumnValue (NewFoodListEntryTest.java)

# After confirming RED, implement in parallel:
Task T004: Fix toRowValues() (NewFoodListEntry.java)
Task T005: Fix addFoodToList range (SheetsEntryRepository.java)
```

---

## Implementation Strategy

### MVP (US1 only — ~3 tasks after reading)

1. T001 — read and confirm insertion points
2. T002 + T003 — write failing tests
3. T004 + T005 — fix implementation
4. T006 — verify GREEN
5. **Ship**: insert path is fixed, Default column populated correctly

### Full delivery (US1 + US2 + Polish)

Continue with T007 → T008 → T009 → T010 → T011
