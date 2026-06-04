# Tasks: Fix Saving Servings

**Input**: Design documents from `/specs/043-fix-saving-servings/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

**TDD**: Required by project constitution — tests MUST be written and verified to FAIL before implementation.

---

## Phase 1: Setup

No project initialization needed — this is a targeted bug fix in two existing Activities with no new infrastructure.

---

## Phase 2: User Story 1 — Fix Saving Servings (Priority: P1) 🎯

**Goal**: When a user types a serving amount directly into the EditText (bypassing the +/– stepper), the typed value is saved — not the original default. Fix applies to both the insert flow (`FoodDetailActivity`) and the edit flow (`EditEntryActivity`).

**Independent Test**: Navigate to any food detail screen, clear the servings field, type "2.5", tap Insert — the saved entry must show 2.5. Navigate to Edit Entries, open an entry, clear the servings field, type "3.0", tap Save — the entry must show 3.0. (SC-B and SC-F from quickstart.md)

### Tests — Insert Flow (TDD RED first)

- [ ] T001 [P] [US1] Create `app/src/test/java/com/nutritrack/app/ui/FoodDetailActivityServingsTest.java` with 4 Robolectric tests covering SC-A through SC-D (quickstart.md):
  - `typedServingsAreSaved` (SC-B): sets `editServings` text to "2.5" directly, clicks Insert, asserts the `FoodEntry` saved has servings=2.5
  - `stepperServingsAreSaved` (SC-A): clicks "+" twice to reach 1.5, clicks Insert, asserts servings=1.5 (regression)
  - `typedValueBelowMinimumShowsError` (SC-C): sets text to "0.1", clicks Insert, asserts `editServings.getError()` non-null and no entry saved
  - `emptyServingsFieldShowsError` (SC-D): clears text to "", clicks Insert, asserts `editServings.getError()` non-null and no entry saved
  - **NOTE**: Tests must use Robolectric. Extract a package-private `parseServings(String raw)` method from `setupInsertButton()` in `FoodDetailActivity` for testability — test that method. Verify all 4 tests FAIL (RED) before proceeding to T002.

### Tests — Edit Flow (TDD RED first)

- [ ] T002 [P] [US1] Create `app/src/test/java/com/nutritrack/app/ui/EditEntryActivityServingsTest.java` with 3 Robolectric tests covering SC-E through SC-G (quickstart.md):
  - `typedServingsAreSavedOnEdit` (SC-F): sets `editServings` text to "3.0" directly, clicks Save, asserts the repo was called with servings=3.0
  - `stepperServingsAreSavedOnEdit` (SC-E): clicks "+" once to 1.25, clicks Save, asserts servings=1.25 (regression)
  - `typedValueBelowMinimumShowsErrorOnEdit` (SC-G): sets text to "0.0", clicks Save, asserts error shown and repo NOT called with that value
  - **NOTE**: Extract a package-private `parseServings(String raw)` method from `setupButtons()` in `EditEntryActivity` for testability. Verify all 3 tests FAIL (RED) before proceeding to T003.

### Implementation — Insert Flow

- [ ] T003 [US1] Fix `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java` — in `setupInsertButton()`:
  (a) Extract `double parseServings(String raw)` as a package-private method: parse raw to double; if empty or non-numeric, call `editServings.setError(getString(R.string.error_invalid_serving))`, re-enable `btnInsert`, throw `IllegalArgumentException`; if `< MIN_SERVINGS`, same error and throw.
  (b) In the click listener, replace `currentServings` with the result of `parseServings(editServings.getText().toString().trim())` wrapped in a try-catch that returns early on `IllegalArgumentException`.
  (c) Verify all T001 tests pass (GREEN).
  - **DEPENDS ON**: T001 confirmed RED

### Implementation — Edit Flow

- [ ] T004 [US1] Fix `app/src/main/java/com/nutritrack/app/ui/EditEntryActivity.java` — in `setupButtons()`:
  (a) Extract `double parseServings(String raw)` as a package-private method with identical logic to FoodDetailActivity (same validation, same error string `R.string.error_invalid_serving`).
  (b) In the Save click listener, replace `currentServings` with the result of `parseServings(editServings.getText().toString().trim())` wrapped in try-catch that re-enables `btnSave` and returns early on `IllegalArgumentException`.
  (c) Verify all T002 tests pass (GREEN).
  - **DEPENDS ON**: T002 confirmed RED

---

## Phase 3: Polish & Cross-Cutting Concerns

- [ ] T005 Run full unit test suite and confirm no regressions: `JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.19/libexec/openjdk.jdk/Contents/Home ./gradlew testDebugUnitTest`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 2 (US1)**: No blocking prerequisites — fix is self-contained in existing Activities
- **T001 → T003**: Insert flow TDD pair (sequential within insert flow)
- **T002 → T004**: Edit flow TDD pair (sequential within edit flow)
- **T001/T002 [P]**: Can be written in parallel (different test files)
- **T003/T004 [P]**: Can be fixed in parallel after their respective tests are RED
- **T005**: Depends on T003 and T004 both complete

### Execution Graph

```
T001 (RED: FoodDetail tests) → T003 (GREEN: FoodDetail fix)
T002 (RED: EditEntry tests)  → T004 (GREEN: EditEntry fix)
                                         ↓
                                T005 (full test run)
```

T001 and T002 can be written in parallel.
T003 and T004 can be fixed in parallel.

---

## Implementation Strategy

### MVP (all 5 tasks — this is the full feature)

1. Write T001 tests → confirm RED
2. Write T002 tests → confirm RED
3. Fix T003 (FoodDetailActivity) → confirm GREEN
4. Fix T004 (EditEntryActivity) → confirm GREEN
5. Run T005 full test suite
6. **VALIDATE**: Manually type a serving amount in both screens → confirm correct value saved

Total tasks: 5 (2 test tasks + 2 fix tasks + 1 polish)
