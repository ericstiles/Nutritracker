# Tasks: Push Daily Weight to Google Sheets

**Input**: Design documents from `/specs/056-push-weight-sheets/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to
- Include exact file paths in descriptions

---

## Phase 1: Setup

*(No new project structure, migrations, or dependencies — all infrastructure is already in place.)*

---

## Phase 2: Foundational

*(No shared UI or foundational prerequisites — only one user story, all work is self-contained in Phase 3.)*

---

## Phase 3: User Story 1 — Auto-Sync Weight to Sheets on Save (Priority: P1) 🎯 MVP

**Goal**: When a weight is saved in the app, automatically push it to column H of the "wt" tab in Google Sheets (column E = date). If a row for today already exists, overwrite it and show a distinct message.

**Independent Test**: Log a weight in the app. Open Google Sheets "wt" tab — verify today's date appears in column E and the weight in column H of that row. Save a different weight for the same day — verify column H is overwritten (no new row) and a distinct "updated" message appeared.

### Tests for User Story 1

> **Write these tests FIRST — verify they FAIL before implementing T003**

- [X] T001 [P] [US1] Create `app/src/test/java/com/nutritrack/app/repository/SheetsWeightRepositoryTest.java` with 4 tests using `@RunWith(MockitoJUnitRunner.StrictStubs.class)` and test constructor `new SheetsWeightRepository(sheetsService, SPREADSHEET_ID)`:
  - `pushWeight_returnsTrue_whenDateRowExists` — mock `values().get("wt!E:H")` returns a ValueRange with one row where col[0] = today's date; verify `values().update()` is called on a range matching `wt!H{rowNum}` and method returns `true`
  - `pushWeight_returnsFalse_whenDateRowNotFound` — mock returns ValueRange with rows for other dates; verify `values().update()` is called twice (for E and H columns of a new row) and method returns `false`
  - `pushWeight_returnsFalse_whenSheetIsEmpty` — mock returns ValueRange with null values; verify new row is written at row 1 and method returns `false`
  - `pushWeight_doesNotTouchColumnsAToD` — verify no update call targets a range in columns A, B, C, D, F, or G

- [X] T002 [P] [US1] No string resources needed — toast messages are inline strings matching existing push/pull pattern. *(Skip if no new layout or string resource changes are required.)*

### Implementation for User Story 1

- [X] T003 [US1] Create `app/src/main/java/com/nutritrack/app/repository/SheetsWeightRepository.java` (depends on T001 tests passing RED):
  - Package-private test constructor: `SheetsWeightRepository(Sheets sheetsService, String spreadsheetId)`
  - Production constructor: `SheetsWeightRepository(Context context, GoogleAccountCredential credential)` — builds Sheets service via `NetHttpTransport` / `GsonFactory`, reads spreadsheetId from `SettingsActivity.getSpreadsheetId(context)`
  - `public boolean pushWeight(String date, double weightLbs) throws Exception`:
    1. Call `sheetsService.spreadsheets().values().get(spreadsheetId, "wt!E:H").execute()`
    2. Iterate rows; if any row's col[0] (trimmed) equals `date`, record its 1-indexed row number
    3. If found at row N: call `values().update(spreadsheetId, "wt!H" + N, new ValueRange().setValues(singletonList(singletonList(weightLbs)))).setValueInputOption("USER_ENTERED").execute()`; return `true`
    4. If not found: determine next row = `(existingRows == null ? 0 : existingRows.size()) + 1`; write date via `values().update(spreadsheetId, "wt!E" + nextRow, ...)` and weight via `values().update(spreadsheetId, "wt!H" + nextRow, ...)`; return `false`

- [X] T004 [US1] Modify `saveAndFinish()` in `app/src/main/java/com/nutritrack/app/ui/WeightEntryActivity.java` — replace the two-line `new Thread(() -> repo.saveWeightForDate(date, value)).start(); setResult(RESULT_OK); finish();` block (valid-weight path only) with a single background thread that: (a) calls `repo.saveWeightForDate(date, value)` synchronously, (b) if `MainActivity.sharedCredential != null`, creates `new SheetsWeightRepository(WeightEntryActivity.this, MainActivity.sharedCredential)` and calls `pushWeight(date, value)`, (c) posts to `runOnUiThread`: show `"Weight updated in Sheets"` if result is `true`, `"Weight saved to Sheets"` if `false`, then calls `setResult(RESULT_OK)` and `finish()`; (d) if Sheets push throws, post `"Weight sync failed: " + e.getMessage()` toast then still call `setResult(RESULT_OK)` and `finish()`; (e) if credential is null, show `"Sign in required to sync weight"` toast (non-blocking) and complete local flow normally. Add import for `SheetsWeightRepository` and `MainActivity`.

---

## Phase 4: Polish & Cross-Cutting Concerns

- [X] T005 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` and fix any failures
- [X] T006 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew lint` and fix any new warnings

---

## Dependencies

```
T001 (tests) — no dependencies, write first
T002 — no dependencies (skippable if no string resources needed)
T003 (SheetsWeightRepository) — depends on T001 tests RED
T004 (WeightEntryActivity wiring) — depends on T003
T005 (tests pass) — depends on T004
T006 (lint) — depends on T005
```

## Parallel Opportunities

- T001 and T002 can run in parallel (different files)
- T003 and T004 are sequential (T003 must exist before T004 can import it)

## Implementation Strategy

### MVP (single user story — this entire feature)

1. T001 — Write tests (RED)
2. T003 — Implement `SheetsWeightRepository` (GREEN)
3. T004 — Wire into `WeightEntryActivity`
4. T005 → T006 — Quality gates
