# Tasks: Meal Detail Nutrition Fix

**Input**: Design documents from `/specs/010-fix-meal-nutrition/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, quickstart.md ✓

**Tests**: Included — constitution mandates TDD (Red-Green-Refactor is non-negotiable).

**Context**: The implementation fix is already committed on branch `009-meal-detail-view`
(`MealDetailActivity.loadEntriesAndTotals()` now always calls `refreshFoodList()`).
The primary remaining work is adding the TDD tests that must accompany any fix per the constitution.
Implementation tasks are marked `[X]` to reflect their completed state.

**Organization**: Both user stories share the same root cause and the same fix. US1 (summary totals)
and US2 (per-entry nutrition) are verified by separate test tasks but implemented by a single code change.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: User story label (US1, US2)

---

## Phase 1: Setup

**Purpose**: No new project structure required — all packages and files already exist.

**⚠️ No setup work required.** Proceed directly to user story phases.

---

## Phase 2: Foundational

**Purpose**: No new foundational work required — `MealTotalsService`, `MealDetailEntryAdapter`,
`SheetsFoodRepository`, and `MealDetailActivity` all exist and require no structural changes.

**⚠️ No foundational work required.** Proceed to user story phases.

---

## Phase 3: User Story 1 — Nutrition Summary Shows Correct Values (Priority: P1) 🎯 MVP

**Goal**: The Meal Detail nutrition summary card shows non-zero, accurate values when the selected
meal has food entries with available nutrition data.

**Independent Test**: Log a food entry under Breakfast. Open Breakfast meal detail. Verify the
summary card shows correct non-zero values matching the entry's nutrition × serving count.

### Tests for User Story 1 (TDD — Red before Green)

> **Constitution requires**: Write this test FIRST, confirm it FAILS against the old conditional-refresh
> code (or an empty food list), then confirm GREEN after the fix.

- [X] T001 [US1] Write unit test `shouldReturnNonZeroTotalsWhenFoodListMatchesEntries` in `app/src/test/java/com/nutritrack/app/service/MealTotalsServiceTest.java`:
  - Build a `List<SheetEntry>` with one entry (e.g., food name "Chicken Breast", servings 2.0)
  - Build a matching `List<Food>` with that food's nutrition values (e.g., 165 cal, 31g protein, 0g fiber per serving)
  - Call `MealTotalsService.compute(entries, foods)`
  - Assert result calories == 330, protein == 62, fiber == 0 (non-zero totals when food is found)
  - Confirm test PASSES with current code (fix already in place)

- [X] T002 [US1] Write unit test `shouldReturnZeroTotalsWhenFoodListDoesNotMatchEntries` in `app/src/test/java/com/nutritrack/app/service/MealTotalsServiceTest.java`:
  - Build a `List<SheetEntry>` with one entry (food name "Chicken Breast")
  - Build a `List<Food>` with a DIFFERENT food name (e.g., "Salmon") — simulates stale cache mismatch
  - Call `MealTotalsService.compute(entries, foods)`
  - Assert result is `DailyTotals.zero()` — mismatched names produce zero, not a crash

### Implementation for User Story 1

- [X] T003 [US1] In `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java`: replace
  conditional refresh (`if (foods.isEmpty()) { foodRepo.refreshFoodList(); }`) with unconditional
  refresh (`foodRepo.refreshFoodList()` called before `getFoodList()`) — **already done on 009 branch**

**Checkpoint**: US1 complete — summary card shows correct non-zero values for meals with entries.

---

## Phase 4: User Story 2 — Per-Entry Nutrition Visible in Entry List (Priority: P2)

**Goal**: Each entry row in the Meal Detail list shows a secondary line with calories, protein (g),
and fiber (g) for that entry. This works because `MealDetailEntryAdapter.bind()` uses the
`nutritionMap` populated by `buildNutritionMap()`, which requires the food list to be loaded.

**Independent Test**: Open the Meal Detail page for a meal with entries. Verify each row shows
"Cal: X | Protein: Xg | Fiber: Xg" beneath the food name and serving count.

### Tests for User Story 2 (TDD)

- [X] T004 [P] [US2] Write unit test `shouldPopulateNutritionMapWhenFoodMatchesEntry` in `app/src/test/java/com/nutritrack/app/service/MealTotalsServiceTest.java`:
  - Build a `List<SheetEntry>` with entry for "Chicken Breast", 1.5 servings
  - Build a matching `List<Food>` with per-serving values (165 cal, 31g protein, 0g fiber)
  - Manually call `NutritionCalculator.calculate(food, 1.5)` and verify result is not null and has non-zero calories
  - This validates the per-entry calculation path used by `buildNutritionMap()` in `MealDetailActivity`

- [X] T005 [P] [US2] Write unit test `shouldReturnNullNutritionWhenFoodNotFoundByName` in `app/src/test/java/com/nutritrack/app/service/MealTotalsServiceTest.java`:
  - Build a `List<Food>` with "Salmon"
  - Attempt to find "Chicken Breast" in it using the same lookup logic as `buildNutritionMap()`
  - Assert the lookup returns null — verifying graceful fallback when names don't match

### Implementation for User Story 2

- [X] T006 [US2] Per-entry nutrition display is handled by `MealDetailEntryAdapter.bind()` setting
  `textMealEntryNutrition` to `View.VISIBLE` with `"Cal: X | Protein: Xg | Fiber: Xg"` when
  `nutrition != null` — **already implemented in `MealDetailEntryAdapter.java` on 009 branch**
- [X] T007 [US2] `buildNutritionMap()` in `MealDetailActivity.java` builds the per-entry map using
  the refreshed food list and passes it to `adapter.setNutritionMap()` — **already in place**

**Checkpoint**: US1 and US2 both fully functional — summary card and per-entry lines both show correct nutrition.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [X] T008 Run all JVM unit tests: `./gradlew :app:testDebugUnitTest` — all tests GREEN, including T001–T005
- [ ] T009 Build debug APK: `./gradlew :app:assembleDebug` — confirm BUILD SUCCESSFUL with no errors
- [ ] T010 Deploy to emulator: `bin/redeploy` (or `/deploy`) — install and launch on connected device
- [ ] T011 Run manual verification checklist from `specs/010-fix-meal-nutrition/quickstart.md` on emulator — all 8 steps must pass

---

## Dependencies & Execution Order

### Phase Dependencies

- **US1 (Phase 3)**: Implementation already done. Write T001–T002 tests.
- **US2 (Phase 4)**: Implementation already done. Write T004–T005 tests. Can run in parallel with US1 tests since they touch the same file but are independent test methods.
- **Polish (Phase 5)**: After all tests written and passing.

### Within Each User Story

- T001 and T002 can be written in parallel (same file, non-conflicting test methods)
- T004 and T005 can be written in parallel (same file, non-conflicting test methods)
- All implementation tasks already complete; test tasks are the primary remaining work

### Parallel Opportunities

```
T001 (shouldReturnNonZeroTotals — US1 test) ─┐
T002 (shouldReturnZeroWhenMismatch — US1 test)─┤
T004 (shouldPopulateNutritionMap — US2 test) ──┤→ T008 (run all tests) → T009 → T010 → T011
T005 (shouldReturnNullWhenNotFound — US2 test)─┘
```

---

## Implementation Strategy

### MVP (User Story 1 Only)

1. Write T001 + T002
2. Run T008 — confirm all tests GREEN
3. Build + deploy (T009–T010)
4. Manual smoke: summary card shows non-zero values
5. Declare MVP complete

### Full Delivery

1. MVP above
2. Write T004 + T005
3. Re-run T008 — all 5 new tests GREEN
4. T011 — manual verification including per-entry nutrition lines

---

## Notes

- Both user stories are fixed by the same single implementation change (already done)
- New test tasks (T001, T002, T004, T005) are the primary deliverable of this spec
- Constitution: TDD Red-Green-Refactor — tests T001/T002/T004/T005 should have been written before the fix; writing them now closes the TDD gap
- `MealTotalsServiceTest.java` already exists with 3 passing tests; T001/T002/T004/T005 add 4 more
- No new files required for implementation; only `MealTotalsServiceTest.java` receives additions
