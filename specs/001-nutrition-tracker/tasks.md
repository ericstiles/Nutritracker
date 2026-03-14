# Tasks: Nutrition Tracker

**Input**: Design documents from `/specs/001-nutrition-tracker/`
**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, contracts/

**Tests**: Included per constitution (TDD is NON-NEGOTIABLE). Tests are written first and must fail before implementation.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story. US4 (Google Auth) is absorbed into Phase 2 (Foundational) since all sheet operations depend on it.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

- **Android app**: `app/src/main/java/com/nutritrack/app/`
- **Layouts**: `app/src/main/res/layout/`
- **Unit tests**: `app/src/test/java/com/nutritrack/app/`
- **UI tests**: `app/src/androidTest/java/com/nutritrack/app/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Android project initialization and dependency configuration

- [X] T001 Create Android project structure with package `com.nutritrack.app` and subdirectories: `ui/`, `adapter/`, `model/`, `service/`, `repository/`, `util/` under `app/src/main/java/com/nutritrack/app/`
- [X] T002 Configure `app/build.gradle` with all dependencies: play-services-auth, google-api-client-android, google-api-services-sheets, google-http-client-gson, appcompat, material, constraintlayout, recyclerview, gson, junit, espresso, mockito
- [X] T003 [P] Configure `app/src/main/AndroidManifest.xml` with INTERNET permission, Google Sign-In metadata, and activity declarations for MainActivity, FoodDetailActivity, SettingsActivity
- [X] T004 [P] Create `app/src/main/res/values/strings.xml` with app name, meal category labels, error messages, and UI strings
- [X] T005 [P] Create `app/src/main/res/values/styles.xml` with Material Design theme configuration

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Models, repository interfaces, authentication, and settings that ALL user stories depend on

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

### Tests for Foundational

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T006 [P] Unit test for Food model construction and field access in `app/src/test/java/com/nutritrack/app/model/FoodTest.java`
- [X] T007 [P] Unit test for MealCategory enum values and display labels in `app/src/test/java/com/nutritrack/app/model/MealCategoryTest.java`
- [X] T008 [P] Unit test for FoodListCache save/load/clear operations in `app/src/test/java/com/nutritrack/app/util/FoodListCacheTest.java`

### Implementation for Foundational

- [X] T009 [P] Create Food model class in `app/src/main/java/com/nutritrack/app/model/Food.java` with fields: name, servingSize, servingUnit, calories, fatCalories, protein, fiber, carbs
- [X] T010 [P] Create MealCategory enum in `app/src/main/java/com/nutritrack/app/model/MealCategory.java` with values BREAKFAST, SNACK_1, LUNCH, SNACK_2, DINNER, SNACK_3 and display labels
- [X] T011 [P] Create FoodEntry model class in `app/src/main/java/com/nutritrack/app/model/FoodEntry.java` with fields: foodName, actualServings, mealCategory
- [X] T012 [P] Create NutritionPreview model class in `app/src/main/java/com/nutritrack/app/model/NutritionPreview.java` with fields: calories, fatCalories, protein, fiber, carbs
- [X] T013 [P] Create FoodRepository interface in `app/src/main/java/com/nutritrack/app/repository/FoodRepository.java` with methods: getFoodList(), refreshFoodList()
- [X] T014 [P] Create EntryRepository interface in `app/src/main/java/com/nutritrack/app/repository/EntryRepository.java` with methods: insertEntry(FoodEntry), ensureDailyTabExists(String date)
- [X] T015 Create FoodListCache utility in `app/src/main/java/com/nutritrack/app/util/FoodListCache.java` using SharedPreferences + Gson to save/load/clear List<Food> (depends on T009)
- [X] T016 Configure Google Sign-In with Sheets API scope in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`: GoogleSignInOptions, GoogleSignInClient, GoogleAccountCredential setup, sign-in flow on first launch, credential persistence across sessions (FR-007, FR-008)
- [X] T017 Create settings screen layout in `app/src/main/res/layout/activity_settings.xml` with EditText for spreadsheet ID input and Save button
- [X] T018 Implement SettingsActivity in `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java` to save/load spreadsheet ID via SharedPreferences (FR-015) (depends on T017)

**Checkpoint**: Foundation ready — models, interfaces, auth, settings, and caching all in place. User story implementation can now begin.

---

## Phase 3: User Story 1 - Search and Select a Food (Priority: P1) 🎯 MVP

**Goal**: User can search the food list by typing, see filtered results in real-time, and tap a food to select it.

**Independent Test**: Type a search term, see matching foods appear, tap one to navigate to detail view.

### Tests for User Story 1

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T019 [P] [US1] Unit test for FoodSearchAdapter filter logic in `app/src/test/java/com/nutritrack/app/adapter/FoodSearchAdapterTest.java`: test filtering by partial name match, empty query returns empty list, no match returns empty list
- [X] T020 [P] [US1] Unit test for SheetsFoodRepository parsing food list data from Sheets API response in `app/src/test/java/com/nutritrack/app/repository/SheetsFoodRepositoryTest.java`
- [X] T021 [P] [US1] UI test for search and select flow in `app/src/androidTest/java/com/nutritrack/app/ui/MainActivityTest.java`: type search text, verify filtered list, tap food item, verify navigation to detail

### Implementation for User Story 1

- [X] T022 [US1] Implement SheetsFoodRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java`: read food list tab via Sheets API values.get, parse rows into List<Food>, cache via FoodListCache, refresh on app launch when network available (FR-012, FR-013) (depends on T009, T013, T015)
- [X] T023 [US1] Create FoodSearchAdapter in `app/src/main/java/com/nutritrack/app/adapter/FoodSearchAdapter.java` with filter(String query) method that filters by case-insensitive name contains, notifyDataSetChanged on filter, OnFoodSelectedListener callback interface (FR-001) (depends on T009)
- [X] T024 [US1] Create food list item layout in `app/src/main/res/layout/item_food.xml` with food name and serving size description TextViews
- [X] T025 [US1] Create main activity layout in `app/src/main/res/layout/activity_main.xml` with EditText for search input and RecyclerView for food list results (depends on T024)
- [X] T026 [US1] Implement search and food list in MainActivity in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`: wire EditText TextWatcher to adapter.filter(), set up RecyclerView with LinearLayoutManager, show empty state when search field empty, show "No foods found" when no matches, on food tap navigate to FoodDetailActivity with selected Food (FR-001) (depends on T022, T023, T025)

**Checkpoint**: User can sign in, load food list from sheet, search foods, and tap to select. MVP search flow complete.

---

## Phase 4: User Story 2 - Adjust Serving Size and View Nutrition (Priority: P2)

**Goal**: After selecting a food, user adjusts serving size with +/- stepper and sees 5 nutrition values update in real-time.

**Independent Test**: Select a food, change serving multiplier, verify Calories/Fat Calories/Protein/Fiber/Carbs recalculate correctly.

### Tests for User Story 2

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T027 [P] [US2] Unit test for NutritionCalculator in `app/src/test/java/com/nutritrack/app/service/NutritionCalculatorTest.java`: test calculate(Food, 1.0) returns base values, calculate(Food, 2.0) doubles values, calculate(Food, 0.5) halves values, calculate(Food, 0.25) returns quarter values
- [X] T028 [P] [US2] UI test for serving adjustment and nutrition display in `app/src/androidTest/java/com/nutritrack/app/ui/FoodDetailActivityTest.java`: verify default nutrition at 1.0 serving, tap + button to 1.25, verify values update, tap - button back to 1.0

### Implementation for User Story 2

- [X] T029 [US2] Implement NutritionCalculator service in `app/src/main/java/com/nutritrack/app/service/NutritionCalculator.java` with calculate(Food food, double servings) method returning NutritionPreview (FR-002, FR-004) (depends on T009, T012)
- [X] T030 [US2] Create food detail layout in `app/src/main/res/layout/activity_food_detail.xml` with: food name and serving unit TextViews, +/- Buttons flanking EditText for serving multiplier (starting at 1.0, increment 0.25), 5 nutrition value TextViews (Calories, Fat Calories, Protein, Fiber, Carbs), placeholder area for meal category and insert button (Phase 5) (FR-003)
- [X] T031 [US2] Implement FoodDetailActivity in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`: receive Food from intent, display food name and serving info, wire +/- stepper buttons with 0.25 increment (min 0.25), on serving change call NutritionCalculator and update nutrition TextViews immediately, validate serving > 0 (FR-002, FR-003, FR-004) (depends on T029, T030)

**Checkpoint**: User can search a food, select it, adjust servings with stepper, and see nutrition values update in real-time.

---

## Phase 5: User Story 3 - Categorize and Insert Entry (Priority: P3)

**Goal**: User selects a meal category, taps Insert, entry is written to today's tab in the Google Sheet. If today's tab doesn't exist, it's created from "base" and moved to the position immediately after "base".

**Independent Test**: Select a food, choose meal category, tap Insert, verify entry appears in correct meal section of today's daily tab in the Google Sheet.

### Tests for User Story 3

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T032 [P] [US3] Unit test for SheetsEntryRepository tab name generation (date to `{month}/{day}` format) in `app/src/test/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java`
- [X] T033 [P] [US3] Integration test for insert entry flow in `app/src/androidTest/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java`: mock Sheets API, verify insertEntry writes food name and serving count to correct columns, verify ensureDailyTabExists duplicates base tab and repositions to immediately after base
- [X] T034 [P] [US3] UI test for duplicate insert prevention (FR-009) in `app/src/androidTest/java/com/nutritrack/app/ui/FoodDetailActivityInsertTest.java`: verify Insert button is disabled after first tap, verify it re-enables after operation completes or fails

### Implementation for User Story 3

- [X] T035 [US3] Implement SheetsEntryRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: ensureDailyTabExists() checks for today's tab via spreadsheets.get, if missing duplicates "base" tab via DuplicateSheetRequest and renames to `{month}/{day}`, then moves to position immediately after "base" tab via UpdateSheetPropertiesRequest; insertEntry() finds meal category section row and writes food name (col B) + serving count (col C) to next available row (FR-006, FR-014, FR-016) (depends on T011, T014)
- [X] T036 [US3] Add meal category ChipGroup and Insert button to `app/src/main/res/layout/activity_food_detail.xml`: HorizontalScrollView containing ChipGroup with 6 Chips (Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3), single-selection mode, and Insert Button below (FR-005)
- [X] T037 [US3] Wire meal selection and insert logic in FoodDetailActivity in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`: populate ChipGroup with MealCategory values, on Insert button tap: disable button (FR-009), create FoodEntry, call ensureDailyTabExists then insertEntry on background thread, on success show confirmation Toast and navigate back to MainActivity (FR-010), on failure show error and re-enable button with data intact (FR-011) (depends on T035, T036)
- [X] T038 [US3] Add error handling for missing "base" tab in SheetsEntryRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: if "base" tab not found during duplication, throw descriptive exception caught by FoodDetailActivity to show user error message (edge case)

**Checkpoint**: Full workflow complete — search, select, adjust servings, choose meal, insert to Google Sheet. App creates daily tabs from base template as needed.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Error handling, edge cases, and validation across all stories

- [X] T039 Add token expiry handling in MainActivity in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`: detect GoogleAuthException, prompt re-authentication without losing unsaved entry data (edge case)
- [X] T040 Add sheet structure validation in SheetsFoodRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java`: verify expected columns exist in "List" tab, show clear error if structure is unexpected (edge case)
- [X] T041 [P] Add serving amount validation in FoodDetailActivity in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`: prevent stepper from going below 0.25, show validation message for non-positive amounts (edge case)
- [X] T042 [P] Add navigation from MainActivity to SettingsActivity via menu/button in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`
- [ ] T043 Run quickstart.md validation checklist end-to-end on physical device or emulator

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion — BLOCKS all user stories
- **User Story 1 (Phase 3)**: Depends on Foundational — first story to implement
- **User Story 2 (Phase 4)**: Depends on US1 (needs food selection to show detail view)
- **User Story 3 (Phase 5)**: Depends on US2 (needs detail view with nutrition to add insert)
- **Polish (Phase 6)**: Depends on all user stories being complete

### Within Each User Story

- Tests MUST be written and FAIL before implementation (TDD — NON-NEGOTIABLE per constitution)
- Models before services
- Services before UI
- Layouts before Activities
- Core implementation before integration

### Parallel Opportunities

- T003, T004, T005 can run in parallel (different resource files)
- T006, T007, T008 can run in parallel (different test files)
- T009, T010, T011, T012, T013, T014 can run in parallel (different model/interface files)
- T019, T020, T021 can run in parallel (different test files)
- T027, T028 can run in parallel (different test files)
- T032, T033, T034 can run in parallel (different test files)
- T039-T042 can run partially in parallel (T041, T042 are independent)

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational (CRITICAL — blocks all stories)
3. Complete Phase 3: User Story 1
4. **STOP and VALIDATE**: Search and select food works end-to-end
5. Demo if ready

### Incremental Delivery

1. Setup + Foundational → Foundation ready
2. Add User Story 1 → Search and select food (MVP!)
3. Add User Story 2 → Serving adjustment + nutrition preview
4. Add User Story 3 → Insert to Google Sheet (full workflow!)
5. Polish → Error handling, validation, edge cases

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story for traceability
- US4 (Google Auth) is embedded in Phase 2 (Foundational) since it's infrastructure, not a standalone deliverable
- TDD cycle: write test → verify it fails → implement → verify it passes → refactor
- Commit after each task or logical group
- Stop at any checkpoint to validate story independently
