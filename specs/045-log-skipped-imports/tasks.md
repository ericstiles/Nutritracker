# Tasks: Log Skipped Food List Imports

**Input**: Design documents from `/specs/045-log-skipped-imports/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, quickstart.md ✓

**TDD**: Required by constitution — write failing test before implementation.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to
- Exact file paths included in all descriptions

---

## Phase 1: Setup

No project setup required — change is confined to one existing class and one existing test file.

---

## Phase 2: Foundational

No foundational prerequisites — `FoodListDao` and its test harness already exist.

---

## Phase 3: User Story 1 — Diagnose a Short Import Count (Priority: P1) 🎯 MVP

**Goal**: A developer can open logcat after an import and see exactly which food list items were skipped due to duplicates.

**Independent Test**: Run an import with at least one duplicate item name; confirm the item name appears in the device/test log and the inserted count is correct.

### Tests for User Story 1 ⚠️ Write first — verify FAIL before implementing

- [x] T001 [US1] Add `importBatch_skipsExistingEntry_returnsCorrectCount` test to `app/src/test/java/com/nutritrack/app/db/FoodListDaoTest.java` — inserts the same item twice, asserts return value is 1

### Implementation for User Story 1

- [x] T002 [US1] Add `private static final String TAG = "FoodListDao";` constant and `import android.util.Log;` to `app/src/main/java/com/nutritrack/app/db/FoodListDao.java`
- [x] T003 [US1] Add `Log.i(TAG, "Skipped import: " + entry.getName());` in the `else` branch of `importBatch()` in `app/src/main/java/com/nutritrack/app/db/FoodListDao.java` (line ~63)

**Checkpoint**: Run `./gradlew test` — all tests must pass. Filter logcat by `FoodListDao` during a live import to confirm skipped item names appear.

---

## Phase 4: Polish & Cross-Cutting Concerns

- [x] T004 Run `./gradlew test` from repo root and confirm BUILD SUCCESSFUL with no new failures
- [x] T005 Verify no per-item log output appears when all items in an import are new (happy path produces no skip messages)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 3 (US1)**: No blocking prerequisites — begin immediately
- **Phase 4 (Polish)**: Depends on T001–T003 complete

### Within User Story 1

1. T001 — write and verify test FAILS (RED)
2. T002 — add TAG constant and import (compile fix)
3. T003 — add `Log.i` (GREEN: test now passes)
4. T004/T005 — polish verification

---

## Parallel Opportunities

None in this feature — all tasks touch the same two files and must execute in order (TDD: test → implement → verify).

---

## Implementation Strategy

### MVP (User Story 1 Only)

1. T001 — write failing test
2. T002 — add TAG + import
3. T003 — add `Log.i`
4. T004 — full test run
5. T005 — happy-path smoke check

Total estimated scope: ~10 lines of code across 2 files.

---

## Notes

- Constitution requires TDD: T001 must be written and confirmed failing before T002/T003.
- `insertWithOnConflict(..., CONFLICT_IGNORE)` returns `-1` on skip — existing check at line ~62 already branches on this; add `Log.i` in the `else`.
- No new dependencies required — `android.util.Log` is part of the Android SDK already on the classpath.
