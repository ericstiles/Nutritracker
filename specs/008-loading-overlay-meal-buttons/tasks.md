# Tasks: Loading Overlay and Meal Quick-Link Chips

**Input**: Design documents from `/specs/008-loading-overlay-meal-buttons/`
**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, quickstart.md

**Tests**: Included for the testable business logic in US2 (FoodDetailActivity meal pre-selection). Constitution requires TDD. US1 is a pure XML layout change with no unit-testable logic.

**Organization**: Tasks grouped by user story. US1 and US2 are independent — US1 modifies `activity_dashboard.xml` (wrapping the card), US2 adds new XML elements and Java logic. T001 must complete before T004 since both edit the same file.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to
- Include exact file paths in descriptions

---

## Phase 1: User Story 1 — Loading Indicator as Overlay (Priority: P1) 🎯 MVP

**Goal**: The loading text appears on top of the nutrition card without shifting the layout.

**Independent Test**: Navigate to a different date — the nutrition card stays in place; loading text appears overlaid on it; layout never jumps.

### Implementation

- [X] T001 [US1] In `app/src/main/res/layout/activity_dashboard.xml`: wrap the `MaterialCardView` (nutrition summary) and `textLoadingTotals` together inside a new `FrameLayout` (`layout_width="match_parent"`, `layout_height="wrap_content"`). Move `textLoadingTotals` inside the `FrameLayout` as the second child so it layers on top of the card. Update `textLoadingTotals` to `android:layout_width="match_parent"`, `android:layout_height="match_parent"`, `android:gravity="center"`, `android:background="#88FFFFFF"`. No Java changes required — `setVisibility()` calls in `DashboardActivity.java` remain unchanged.

**Checkpoint**: Navigate dates on the emulator — nutrition card stays fixed while loading text floats on top.

---

## Phase 2: User Story 2 — Meal Quick-Link Chips (Priority: P2)

**Goal**: Six Choice Chips in a 2×3 grid appear below the nutrition card; tapping any chip opens the Add Food screen with that meal pre-selected.

**Independent Test**: Tap "Lunch" chip → Add Food opens with Lunch chip pre-checked. Tap "Snack 2" → Add Food opens with Snack 2 pre-checked. Tap the existing Add Food button → no chip pre-selected (unchanged).

### Tests (Red — write first, confirm FAILING before implementation)

- [X] T002 [US2] Write failing unit test `shouldPreSelectMealChipWhenExtraProvided` in `app/src/test/java/com/nutritrack/app/ui/FoodDetailActivityTest.java`:
  - Create a robolectric or local test that calls `setupMealSelection()` with a mock intent extra `EXTRA_MEAL_CATEGORY = "LUNCH"`
  - Assert that `selectedMealCategory == MealCategory.LUNCH`
  - Confirm this test **FAILS** before continuing (pre-selection not yet implemented)

### Implementation (Green)

- [X] T003 [P] [US2] Check `app/src/main/res/values/strings.xml` for existing meal label strings (`meal_breakfast`, `meal_snack_1`, `meal_lunch`, `meal_snack_2`, `meal_dinner`, `meal_snack_3`). Add any that are missing. These will be used as chip labels.

- [X] T004 [P] [US2] In `app/src/main/res/layout/activity_dashboard.xml`: add a vertical `LinearLayout` containing three horizontal rows of two Choice Chips each, placed immediately after the nutrition `FrameLayout` (after T001's FrameLayout block). Use `android:layout_marginBottom="8dp"` on the wrapper. Chip IDs and layout:
  - Row 1: `chipDashBreakfast` (`@string/meal_breakfast`) | `chipDashSnack1` (`@string/meal_snack_1`)
  - Row 2: `chipDashLunch` (`@string/meal_lunch`) | `chipDashSnack2` (`@string/meal_snack_2`)
  - Row 3: `chipDashDinner` (`@string/meal_dinner`) | `chipDashSnack3` (`@string/meal_snack_3`)
  - Each chip: `android:layout_width="0dp"`, `android:layout_weight="1"`, `style="@style/Widget.MaterialComponents.Chip.Choice"`, `android:checkable="false"` (these are navigation taps, not toggle selections)

- [X] T005 [US2] In `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`:
  - Add constant `private static final String EXTRA_MEAL_CATEGORY = "meal_category";`
  - Add private fields for the six chips; bind them with `findViewById` in `onCreate`
  - Add private helper `launchFoodSearchWithMeal(MealCategory meal)` that creates an `Intent` for `MainActivity.class`, puts `meal.name()` as the `EXTRA_MEAL_CATEGORY` extra, and calls `startActivity(intent)`
  - Wire click listeners for all six chips calling `launchFoodSearchWithMeal` with the correct `MealCategory` value

- [X] T006 [US2] In `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`: in the location where `FoodDetailActivity` is launched (when a food item is selected from search results), read `getIntent().getStringExtra("meal_category")`; if non-null, put it on the `FoodDetailActivity` intent as `putExtra("meal_category", mealCategory)`. No change to the existing Add Food flow when the extra is absent.

- [X] T007 [US2] In `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`: at the end of `setupMealSelection()`, after the `chipToCategory` map is built, add pre-selection logic:
  - Read `String mealExtra = getIntent().getStringExtra("meal_category")`
  - If non-null: `MealCategory preselected = MealCategory.valueOf(mealExtra)` (wrap in try/catch `IllegalArgumentException` for safety)
  - Iterate `chipToCategory.entrySet()`, find the entry matching `preselected`, `chip.setChecked(true)`, set `selectedMealCategory = preselected`, break
  - Verify the T002 test now **PASSES**

**Checkpoint**: All six chips visible below the nutrition card; each opens Add Food with correct meal pre-selected; existing Add Food button still works without pre-selection.

---

## Phase 3: Polish & Cross-Cutting Concerns

- [X] T008 Run all unit tests: `./gradlew :app:testDebugUnitTest` — confirm no regressions
- [X] T009 Verify `activity_dashboard.xml` order is: title → toggle → weekly info → FrameLayout(card+loading) → chip grid → date selector → spacer → Add Food → Edit Entries → Add to List

---

## Dependencies & Execution Order

### Phase Dependencies

- **US1 (Phase 1)**: No dependencies — start immediately
- **US2 (Phase 2)**: T001 must be complete before T004 (both modify `activity_dashboard.xml`)
- **Polish (Phase 3)**: After all user story tasks complete

### Within US2

- T002 (test): independent — can start any time
- T003 (strings) and T004 (XML) are parallel (different files)
- T005 (DashboardActivity) and T006 (MainActivity) are parallel (different files); T005 references chip IDs from T004 — write after T004
- T007 (FoodDetailActivity) depends on T002 (TDD) and T006 (extra must be forwarded)

### Parallel Opportunities

```
# US1:
T001 (activity_dashboard.xml — wrap card)

# US2:
T002 (test — write first) ──────────────────────────────┐
T003 (strings.xml) ─────┐                               │
T004 (activity_dashboard.xml — chip grid) ─┐            │
                         ├─ T005 (DashboardActivity.java)│
                         └─ T006 (MainActivity.java) ────┤
                                                          └─ T007 (FoodDetailActivity.java)
```

---

## Implementation Strategy

### MVP First (User Story 1)

1. Complete T001 — layout overlay fix
2. **STOP and VALIDATE**: Navigate dates on emulator — no layout shift during loading
3. Deploy if ready, then proceed to US2

### Incremental Delivery

1. T001 → loading overlay working → Deploy (MVP)
2. T002 → T003+T004 → T005+T006 → T007 → meal chips working → Deploy
3. T008+T009 → Polish → Final

---

## Notes

- Total: 9 tasks (1 US1, 7 US2, 1 polish)
- T001 and T004 both edit `activity_dashboard.xml` — must run sequentially (T001 first)
- `DashboardActivity` chip IDs (`chipDashBreakfast` etc.) are prefixed with `Dash` to avoid collision with FoodDetailActivity's `chipBreakfast` IDs
- `android:checkable="false"` on dashboard chips — they are navigation triggers, not toggles
- The meal pre-selection in `FoodDetailActivity` uses the existing `chipToCategory` map pattern; no structural changes to that method
