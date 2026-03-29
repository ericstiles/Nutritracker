# Tasks: Meal Detail View

**Input**: Design documents from `/specs/009-meal-detail-view/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, contracts/ ✓

**Tests**: Included — constitution mandates TDD (Red-Green-Refactor is non-negotiable).

**Organization**: Tasks grouped by user story for independent implementation and delivery.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: User story label (US1, US2, US3)

---

## Phase 1: Setup

**Purpose**: Register new Activity; no new project structure needed (all packages already exist).

- [x] T001 Register `MealDetailActivity` in `app/src/main/AndroidManifest.xml`

---

## Phase 2: Foundational

**Purpose**: All blocking prerequisites already exist — `DailyTotals`, `MealCategory`, `EntryRepository`, `EntryListAdapter`, `NutritionCalculator`, `FoodListCache`, `SheetEntry` require no changes.

**⚠️ No new foundational work required.** Complete T001 then proceed to user stories.

**Checkpoint**: T001 complete → user story phases can begin.

---

## Phase 3: User Story 1 — Navigate to Meal Detail from Dashboard (Priority: P1) 🎯 MVP

**Goal**: Tapping a meal chip on the dashboard opens `MealDetailActivity` showing only entries for that meal/date with an empty-state fallback.

**Independent Test**: Tap "Breakfast" chip → page opens titled "Breakfast" listing only Breakfast entries. Tap back → returns to dashboard.

### Tests for User Story 1

> **Write these FIRST and verify they FAIL before implementing T005–T007**

- [x] T002 [P] [US1] Write Espresso test `shouldOpenMealDetailWithCorrectTitleWhenChipTapped` in `app/src/androidTest/java/com/nutritrack/app/ui/MealDetailActivityTest.java`
- [x] T003 [P] [US1] Write Espresso test `shouldReturnToDashboardWhenBackPressed` in `app/src/androidTest/java/com/nutritrack/app/ui/MealDetailActivityTest.java`

### Implementation for User Story 1

- [x] T004 [P] [US1] Create layout `app/src/main/res/layout/activity_meal_detail.xml` — title `TextView`, `RecyclerView` (`recyclerMealEntries`), empty-state `TextView` (`textNoMealEntries`), Cancel `Button` (`btnMealDetailCancel`)
- [x] T005 [US1] Create `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java` — receives `EXTRA_DATE` + `EXTRA_MEAL_CATEGORY`, calls `EntryRepository.getEntries(date)`, filters by `MealCategory`, drives `EntryListAdapter` + empty-state (no totals card yet)
- [x] T006 [US1] Modify `DashboardActivity` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` — replace `launchFoodSearchWithMeal(meal)` chip handler with `launchMealDetail(meal)` that starts `MealDetailActivity` with `EXTRA_DATE` + `EXTRA_MEAL_CATEGORY`

**Checkpoint**: US1 fully functional — all six chips navigate to correct filtered list; back navigation works; empty state shown when meal has no entries.

---

## Phase 4: User Story 2 — View Meal Nutrition Totals (Priority: P2)

**Goal**: Meal Detail page shows a nutrition summary card (calories, fat calories, protein with % of goal, fiber with % of goal) computed from only that meal's entries using the local food cache.

**Independent Test**: Log known entries to Breakfast; tap Breakfast chip; verify totals card matches the sum of entry nutrition values.

### Tests for User Story 2

> **Write these FIRST and verify they FAIL before implementing T010–T012**

- [x] T007 [P] [US2] Write unit test `shouldReturnZeroTotalsWhenEntryListIsEmpty` in `app/src/test/java/com/nutritrack/app/service/MealTotalsServiceTest.java`
- [x] T008 [P] [US2] Write unit test `shouldComputeCorrectTotalsForMatchingEntries` in `app/src/test/java/com/nutritrack/app/service/MealTotalsServiceTest.java`
- [x] T009 [P] [US2] Write unit test `shouldSkipEntryWhenFoodNotFoundInCache` in `app/src/test/java/com/nutritrack/app/service/MealTotalsServiceTest.java`

### Implementation for User Story 2

- [x] T010 [P] [US2] Create `app/src/main/java/com/nutritrack/app/service/MealTotalsService.java` — static `compute(List<SheetEntry> entries, List<Food> foods)` method: for each entry find matching `Food` by name, call `NutritionCalculator.calculate(food, servingCount)`, sum previews into `new DailyTotals(...)`, return `DailyTotals.zero()` if either list is null/empty
- [x] T011 [P] [US2] Add nutrition summary card to `app/src/main/res/layout/activity_meal_detail.xml` — `MaterialCardView` with loading `TextView` overlay (`textLoadingMealTotals`) and four label/value rows: Calories (`textMealCalories`), Fat Cal (`textMealFatCalories`), Protein (`textMealProtein`), Fiber (`textMealFiber`) — matching dashboard card visual style
- [x] T012 [US2] Update `MealDetailActivity.java` — on background thread after loading entries: call `FoodListCache.load(context)` + `MealTotalsService.compute(filteredEntries, foods)`, show loading overlay until complete, bind `DailyTotals` values to card `TextView`s using same format as `DashboardActivity` (protein/fiber with `NutritionCalculator.calculatePercentageOfGoal`)

**Checkpoint**: US2 fully functional — totals card shows accurate meal-level values; zero state shown when meal is empty; loading overlay displayed during fetch.

---

## Phase 5: User Story 3 — Edit and Delete Meal Entries (Priority: P3)

**Goal**: Swipe-to-delete and edit-icon interactions work identically to `EditEntriesActivity`; meal totals refresh automatically after any change.

**Independent Test**: Swipe left on a Breakfast entry → entry removed, totals update. Tap edit → `EditEntryActivity` opens; save change → return to Meal Detail with updated entry and totals.

### Tests for User Story 3

> **Write these FIRST and verify they FAIL before implementing T015–T017**

- [x] T013 [P] [US3] Write Espresso test `shouldRemoveEntryAndRefreshTotalsWhenSwiped` in `app/src/androidTest/java/com/nutritrack/app/ui/MealDetailActivityTest.java`
- [x] T014 [P] [US3] Write Espresso test `shouldOpenEditEntryActivityWhenEditIconTapped` in `app/src/androidTest/java/com/nutritrack/app/ui/MealDetailActivityTest.java`

### Implementation for User Story 3

- [x] T015 [US3] Add `ItemTouchHelper` swipe-to-delete to `MealDetailActivity.java` — same callback pattern as `EditEntriesActivity` (left swipe only, skip headers, call `EntryRepository.deleteEntry()` on background thread, call `adapter.removeItem()` + recompute and rebind totals on success, `adapter.notifyItemChanged()` + Toast on failure)
- [x] T016 [US3] Add edit-icon click handler in `MealDetailActivity.java` — pass `EXTRA_DATE`, `EXTRA_FOOD_NAME`, `EXTRA_SERVING_COUNT`, `EXTRA_MEAL_CATEGORY`, `EXTRA_ROW_INDEX` to `EditEntryActivity` (same extras as `EditEntriesActivity.onEditClick`)
- [x] T017 [US3] Add `onResume()` to `MealDetailActivity.java` — reload entries and recompute totals so that changes saved in `EditEntryActivity` are reflected on return

**Checkpoint**: US3 fully functional — all three user stories work end-to-end.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [x] T018 [P] Verify `MealDetailActivity` finishes immediately when `EXTRA_DATE` or `EXTRA_MEAL_CATEGORY` is absent (matches `EditEntriesActivity` defensive pattern)

---

## Phase 7: Test, Build & Deploy to Emulator

**Purpose**: Full verification pass and emulator deployment after all user stories are complete.

**⚠️ Prerequisites**: Emulator must be running (`Android Virtual Device` launched via Android Studio or `emulator -avd <name> &`). Confirm with `adb devices`.

### Step 1 — Run Unit Tests (no device needed)

- [x] T019 Run JVM unit tests: `./gradlew :app:test` — all tests must be GREEN before proceeding

### Step 2 — Run Instrumented Tests on Emulator

- [x] T020 Run Espresso / instrumented tests on connected emulator: `./gradlew :app:connectedAndroidTest` — all tests must pass (includes `MealDetailActivityTest`)

### Step 3 — Build Debug APK

- [x] T021 Build debug APK: `./gradlew :app:assembleDebug` — verify build succeeds with no errors or warnings

### Step 4 — Install & Launch on Emulator

- [x] T022 Install to emulator: `./gradlew :app:installDebug` (or `adb install app/build/outputs/apk/debug/app-debug.apk`)
- [x] T023 Launch app on emulator: `adb shell am start -n com.nutritrack.app/.ui.MainActivity`

### Step 5 — Manual Smoke Test on Emulator

- [ ] T024 Run manual verification checklist from `specs/009-meal-detail-view/quickstart.md` on the emulator (all 8 steps must pass)

  **Note (2026-03-28):** Unit tests pass and app builds/installs successfully. Requires **manual validation** with a real Google account and Spreadsheet ID: sign in, tap meal chips, verify totals, swipe-to-delete, edit entry, verify back navigation.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — start immediately
- **Foundational (Phase 2)**: No new work; complete T001 only
- **US1 (Phase 3)**: Depends on T001 — implement after manifest registration
- **US2 (Phase 4)**: Depends on US1 completion (totals card added to existing layout/activity)
- **US3 (Phase 5)**: Depends on US1 completion (adds interactions to existing activity); can start alongside US2 since they touch different parts of `MealDetailActivity`
- **Polish (Phase 6)**: Depends on all user stories complete

### User Story Dependencies

- **US1 (P1)**: Depends only on T001 (manifest)
- **US2 (P2)**: Depends on US1 (needs `MealDetailActivity` to exist); `MealTotalsService` itself is independent
- **US3 (P3)**: Depends on US1 (needs the activity and adapter); independent of US2

### Within Each User Story

- Tests MUST be written and confirmed failing before any implementation task in that story
- Models/services (T010) before UI binding (T012)
- Core activity creation (T005) before modifications (T006)

### Parallel Opportunities

- T002 and T003 (US1 tests) can be written together
- T004 (layout) can be done in parallel with T002/T003
- T007, T008, T009 (US2 unit tests) can all be written in parallel
- T010 (service) and T011 (layout update) can be done in parallel (different files)
- T013 and T014 (US3 tests) can be written together

---

## Parallel Example: User Story 2

```
Launch in parallel after T005 is complete:
  Task: T007 - unit test shouldReturnZeroTotalsWhenEntryListIsEmpty
  Task: T008 - unit test shouldComputeCorrectTotalsForMatchingEntries
  Task: T009 - unit test shouldSkipEntryWhenFoodNotFoundInCache

Then launch in parallel after tests are confirmed RED:
  Task: T010 - MealTotalsService.java
  Task: T011 - add totals card to layout XML
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete T001 (Setup)
2. Complete T002–T006 (US1: navigation + filtered list)
3. **STOP and VALIDATE**: All six chips navigate correctly, back works, empty state works
4. Demo / ship the filtered list without totals

### Incremental Delivery

1. T001 → US1 (T002–T006) → **working navigation + filtered list**
2. US2 (T007–T012) → **adds meal totals card**
3. US3 (T013–T017) → **adds edit/delete interactions**
4. Polish (T018) → **hardened**
5. Test & Deploy (T019–T024) → **verified on emulator**

---

## Notes

- Constitution mandates TDD: every test task must be written and confirmed RED before its implementation tasks begin
- Commit after each user story checkpoint using `feat` conventional commit script
- `MealTotalsService` is pure Java (no Android dependencies) — unit-testable with JUnit/Mockito, no emulator needed
- Espresso tests (T002, T003, T013, T014) require a connected device or emulator
- `DailyTotals` is reused as the meal-totals type — no new model class
