# Tasks: Sort Food List After Append

**Input**: Design documents from `/specs/063-sort-food-list/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

**Organization**: Single user story. TDD: write and verify failing tests before implementing.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1)
- Include exact file paths in descriptions

---

## Phase 1: Setup

**Purpose**: Verify clean build before making any changes.

- [x] T001 Verify clean build: run `./gradlew assembleDebug` and confirm BUILD SUCCESSFUL

---

## Phase 2: User Story 1 — Sort food list alphabetically after append (Priority: P1) 🎯 MVP

**Goal**: After `SheetsFoodRepository.addFoodToList()` appends a new row, it triggers a server-side sort of the List tab by food name ascending. Sort failures are silent.

**Independent Test**: Add a food item whose name sorts mid-alphabet (e.g. "Mango") when items starting with A–L and N–Z exist in Sheets. Open the spreadsheet and confirm "Mango" appears in alphabetical order, not at the bottom. Logcat should show `SheetsFoodRepository: addFoodToList: sorted List tab after appending 'Mango'`.

### Tests for User Story 1

> **Write tests FIRST; verify they FAIL before implementing T003/T004**

- [x] T002 [US1] Add 3 tests to `app/src/test/java/com/nutritrack/app/repository/SheetsFoodRepositoryTest.java`:
  - `sortFoodListByName_callsBatchUpdateWithSortRangeRequest()`: mock `Sheets`, `Sheets.Spreadsheets`, `Sheets.Spreadsheets.Get`, `Sheets.Spreadsheets.BatchUpdate`; mock `get().execute()` returning a `Spreadsheet` with one `Sheet` whose title is "List" and sheetId is 42; mock `batchUpdate().execute()` succeeding; call `new SheetsFoodRepository(ctx, cred).sortFoodListByName(mockSheets, "spreadsheet-id")`; verify `batchUpdate` was called once with a `BatchUpdateSpreadsheetRequest` containing a `SortRangeRequest` whose `GridRange` has `startRowIndex=1`, `startColumnIndex=0`, and `SortSpec` with `dimensionIndex=0` and `sortOrder="ASCENDING"`
  - `sortFoodListByName_swallowsExceptionWhenBatchUpdateFails()`: set up same mocks but have `batchUpdate().execute()` throw `IOException`; call `sortFoodListByName(mockSheets, "spreadsheet-id")`; verify no exception propagates
  - `sortFoodListByName_throwsWhenListTabNotFound()`: mock `get().execute()` returning a `Spreadsheet` with a sheet titled "Other" (not "List"); call `sortFoodListByName(mockSheets, "spreadsheet-id")`; verify `IllegalStateException` is thrown (the caller in `addFoodToList()` catches this silently)

### Implementation for User Story 1

- [x] T003 [US1] Add package-private `sortFoodListByName(Sheets sheetsService, String spreadsheetId) throws Exception` to `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java`:
  - Call `sheetsService.spreadsheets().get(spreadsheetId).setFields("sheets.properties").execute()` to find integer sheetId where `sheet.getProperties().getTitle().equals("List")`; throw `IllegalStateException("'List' tab not found")` if not found
  - Build `SortRangeRequest` with `GridRange`: `sheetId=listSheetId`, `startRowIndex=1`, `startColumnIndex=0`, `endColumnIndex=17`; `SortSpec`: `dimensionIndex=0`, `sortOrder="ASCENDING"`
  - Call `sheetsService.spreadsheets().batchUpdate(spreadsheetId, new BatchUpdateSpreadsheetRequest().setRequests(singletonList(new Request().setSortRange(sortRequest)))).execute()`
  - Required imports: `com.google.api.services.sheets.v4.model.BatchUpdateSpreadsheetRequest`, `Request`, `SortRangeRequest`, `GridRange`, `SortSpec`, `Sheet`, `Spreadsheet`

- [x] T004 [US1] Update `addFoodToList(NewFoodListEntry entry)` in `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java`:
  - After the existing `sheetsService.spreadsheets().values().append(...).execute()` call, add:
    ```java
    try {
        sortFoodListByName(sheetsService, spreadsheetId);
        Log.d(TAG, "addFoodToList: sorted List tab after appending '" + entry.getName() + "'");
    } catch (Exception e) {
        Log.w(TAG, "addFoodToList: sort failed (silent)", e);
    }
    ```
  - `sheetsService` is the local variable already built in `addFoodToList()` — pass it directly

**Checkpoint**: US1 complete — adding a food item sorts the List tab alphabetically; sort failures are silent and do not affect the success toast.

---

## Phase 3: Polish & Cross-Cutting Concerns

- [x] T005 Run all unit tests and confirm pass: `./gradlew test`
- [x] T006 Build and install on emulator: `./gradlew installDebug`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — start immediately
- **Phase 2 (US1)**: Depends on Phase 1 — T002 (tests) before T003/T004 (implementation)
- **Phase 3 (Polish)**: Depends on Phase 2

### Within Phase 2

1. T002 — write tests, verify they FAIL (RED)
2. T003 — implement `sortFoodListByName()` — tests should now pass
3. T004 — wire `sortFoodListByName()` into `addFoodToList()`

T003 and T004 both modify the same file so must run sequentially.

---

## Implementation Strategy

1. Phase 1: Build check
2. Phase 2: Write tests → implement helper → wire into addFoodToList
3. **STOP and VALIDATE**: Add a food item; open Sheets; confirm alphabetical order
4. Phase 3: Confirmed pass → install

---

## Notes

- `sortFoodListByName` is package-private — tests in the same package (`com.nutritrack.app.repository`) can access it directly
- `endRowIndex` is left null (omitted from `GridRange`) so the sort extends to the last populated row automatically
- `endColumnIndex=17` matches the food list schema columns A–Q (0-indexed exclusive)
- Sort failure is intentionally swallowed in `addFoodToList()` — the food item is already saved at that point
