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

## Phase 3: User Story 1 - Search and Select a Food (Priority: P2) 🎯 MVP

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

**Goal**: User selects a meal category, taps Insert, entry is written to today's tab in the Google Sheet. If today's tab doesn't exist, it's created from "Base" and moved to the position immediately after "Base".

**Independent Test**: Select a food, choose meal category, tap Insert, verify entry appears in correct meal section of today's daily tab in the Google Sheet.

### Tests for User Story 3

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T032 [P] [US3] Unit test for SheetsEntryRepository tab name generation (date to `{month}/{day}` format) in `app/src/test/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java`
- [X] T033 [P] [US3] Integration test for insert entry flow in `app/src/androidTest/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java`: mock Sheets API, verify insertEntry writes food name and serving count to correct columns, verify ensureDailyTabExists duplicates base tab and repositions to immediately after base
- [X] T034 [P] [US3] UI test for duplicate insert prevention (FR-009) in `app/src/androidTest/java/com/nutritrack/app/ui/FoodDetailActivityInsertTest.java`: verify Insert button is disabled after first tap, verify it re-enables after operation completes or fails

### Implementation for User Story 3

- [X] T035 [US3] Implement SheetsEntryRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: ensureDailyTabExists() checks for today's tab via spreadsheets.get, if missing duplicates "Base" tab via DuplicateSheetRequest and renames to `{month}/{day}`, then moves to position immediately after "Base" tab via UpdateSheetPropertiesRequest; insertEntry() finds meal category section row and writes food name (col B) + serving count (col C) to next available row (FR-006, FR-014, FR-016) (depends on T011, T014)
- [X] T036 [US3] Add meal category ChipGroup and Insert button to `app/src/main/res/layout/activity_food_detail.xml`: HorizontalScrollView containing ChipGroup with 6 Chips (Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3), single-selection mode, and Insert Button below (FR-005)
- [X] T037 [US3] Wire meal selection and insert logic in FoodDetailActivity in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`: populate ChipGroup with MealCategory values, on Insert button tap: disable button (FR-009), create FoodEntry, call ensureDailyTabExists then insertEntry on background thread, on success show confirmation Toast and navigate back to MainActivity (FR-010), on failure show error and re-enable button with data intact (FR-011) (depends on T035, T036)
- [X] T038 [US3] Add error handling for missing "Base" tab in SheetsEntryRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: if "Base" tab not found during duplication, throw descriptive exception caught by FoodDetailActivity to show user error message (edge case)

**Checkpoint**: Full workflow complete — search, select, adjust servings, choose meal, insert to Google Sheet. App creates daily tabs from base template as needed.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Error handling, edge cases, and validation across all stories

- [X] T039 Add token expiry handling in MainActivity in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`: detect GoogleAuthException, prompt re-authentication without losing unsaved entry data (edge case)
- [X] T040 Add sheet structure validation in SheetsFoodRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java`: verify expected columns exist in "List" tab, show clear error if structure is unexpected (edge case)
- [X] T041 [P] Add serving amount validation in FoodDetailActivity in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`: prevent stepper from going below 0.25, show validation message for non-positive amounts (edge case)
- [X] T042 [P] Add navigation from MainActivity to SettingsActivity via menu/button in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`

**Checkpoint**: Error handling, validation, and settings navigation complete.

---

## Phase 7: User Story 5 - Daily Nutrition Summary Dashboard (Priority: P1)

**Goal**: When the user opens the app (after sign-in), they see a dashboard showing today's nutrition totals: Calories, Fat Calories, Protein (g), and Fiber (g). From this page, they navigate to the search screen to add a new food entry. Cancel buttons provide navigation back through the flow.

**Independent Test**: Open the app with entries logged for today, verify the displayed totals match row 3 of today's tab (cols D, E, F, L). Tap "Add Food" to navigate to search. Tap "Cancel" on search to return to dashboard. Tap "Cancel" on food detail to return to search.

### Tests for User Story 5

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T044 [P] [US5] Unit test for DailyTotals model construction and field access in `app/src/test/java/com/nutritrack/app/model/DailyTotalsTest.java`: test construction with calories, fatCalories, protein, fiber values, test zero-value construction for empty/missing tab
- [X] T045 [P] [US5] Unit test for SheetsEntryRepository.getDailyTotals() parsing row 3 values from Sheets API response in `app/src/test/java/com/nutritrack/app/repository/DailyTotalsRepositoryTest.java`: test parsing valid row 3 data (cols D, E, F, L), test missing tab returns zeros, test empty row returns zeros
- [X] T046 [P] [US5] UI test for dashboard display and navigation in `app/src/androidTest/java/com/nutritrack/app/ui/DashboardActivityTest.java`: verify totals display, verify "Add Food" button navigates to search, verify returning from search refreshes totals

### Implementation for User Story 5

- [X] T047 [US5] Create DailyTotals model class in `app/src/main/java/com/nutritrack/app/model/DailyTotals.java` with fields: calories (double), fatCalories (double), protein (double), fiber (double). Include static factory method `zero()` returning all-zero instance (FR-017)
- [X] T048 [US5] Add `getDailyTotals(String date)` method to EntryRepository interface in `app/src/main/java/com/nutritrack/app/repository/EntryRepository.java` returning DailyTotals (depends on T047)
- [X] T049 [US5] Implement `getDailyTotals(String date)` in SheetsEntryRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: read row 3 from today's tab via `spreadsheets.values.get` with range `{date}!D3:L3`, extract Calories (col D), Fat Calories (col E), Protein (col F), Fiber (col L = index 8 within D:L range). Return DailyTotals.zero() if tab doesn't exist or row is empty (FR-017) (depends on T047, T048)
- [X] T050 [US5] Create dashboard layout in `app/src/main/res/layout/activity_dashboard.xml` with: 4 nutrition summary cards (Calories, Fat Calories, Protein g, Fiber g), "Add Food" Button at the bottom (FR-017, FR-018)
- [X] T051 [US5] Create DashboardActivity in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: load daily totals on background thread using SheetsEntryRepository.getDailyTotals(), display in 4 TextViews, show zeros when no tab exists, wire "Add Food" button to launch MainActivity (search screen), refresh totals in onResume when returning from search/insert flow (FR-017, FR-018) (depends on T049, T050)
- [X] T052 [US5] Register DashboardActivity in `app/src/main/AndroidManifest.xml` as the new launcher activity. Move the LAUNCHER intent filter from MainActivity to DashboardActivity. MainActivity becomes a regular activity launched from the dashboard (FR-017)
- [X] T053 [US5] Move Google Sign-In flow from MainActivity to DashboardActivity in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: on first launch, prompt sign-in before loading dashboard. Pass GoogleAccountCredential to MainActivity and FoodDetailActivity via shared static field or intent extras (FR-007, FR-008) (depends on T051)
- [X] T054 [US5] Add "Cancel" button to search screen layout in `app/src/main/res/layout/activity_main.xml` and wire in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`: tapping Cancel calls finish() to return to DashboardActivity (FR-019)
- [X] T055 [US5] Add "Cancel" button below Insert button in food detail layout `app/src/main/res/layout/activity_food_detail.xml` and wire in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`: tapping Cancel calls finish() to return to search screen without saving (FR-020)
- [X] T056 [US5] Update post-insert navigation in FoodDetailActivity in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`: after successful insert, navigate back to MainActivity (search screen) instead of finishing activity, so user can quickly add another food (FR-010)
- [X] T057 [US5] Add settings menu to DashboardActivity in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: inflate menu_main.xml with Settings and Sign Out options, handle navigation to SettingsActivity and sign-out flow (moved from MainActivity) (depends on T051)
- [X] T058 [US5] Update `app/src/main/res/values/strings.xml` with new string resources: dashboard title, nutrition label strings (Calories, Fat Calories, Protein, Fiber), "Add Food" button text, "Cancel" button text

---

## Phase 8: User Story 6 - Add New Food to Food List (Priority: P5)

**Goal**: User can add a new food to the "List" tab in the Google Sheet from a dedicated screen, with all 16 columns (A-P). Fat Calories is auto-calculated as Total Fat × 9. After saving, the local food list cache is refreshed so the new food is immediately searchable.

**Independent Test**: Navigate to Add Food to List screen, fill in food name/category/serving/measurement and nutrition values, tap Save, verify new row appears in "List" tab and food is available in search results.

### Tests for User Story 6

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T060 [P] [US6] Unit test for NewFoodListEntry model in `app/src/test/java/com/nutritrack/app/model/NewFoodListEntryTest.java`: test construction with all 16 fields, test fatCalories auto-calculation (totalFat × 9), test default values (nutrition fields default to 0, servingSize defaults to 1.0), test toRowValues() returns List<Object> in correct column order (A-P)
- [X] T061 [P] [US6] Unit test for SheetsEntryRepository.addFoodToList() in `app/src/test/java/com/nutritrack/app/repository/SheetsEntryRepositoryTest.java`: test that toRowValues() produces correct 16-element list in column order, test fatCalories is computed not user-entered
- [X] T062 [P] [US6] Unit test for validation logic in `app/src/test/java/com/nutritrack/app/model/NewFoodListEntryTest.java`: test validation rejects empty name, empty category, empty measurement, non-positive serving size; test validation passes with all required fields filled

### Implementation for User Story 6

- [X] T063 [P] [US6] Create NewFoodListEntry model class in `app/src/main/java/com/nutritrack/app/model/NewFoodListEntry.java` with fields: name (String), category (String), servingSize (double, default 1.0), measurement (String), calories (double), protein (double), totalFat (double), satFat (double), netCarbs (double), carbohydrates (double), fiber (double), sugar (double), cholesterol (double), sodium (double), potassium (double). Include computed getFatCalories() returning totalFat × 9. Include toRowValues() returning List<Object> in column order A-P. Include validate() method returning error message or null (FR-025, FR-028)
- [X] T064 [P] [US6] Add `addFoodToList(NewFoodListEntry entry)` method to EntryRepository interface in `app/src/main/java/com/nutritrack/app/repository/EntryRepository.java` (depends on T063)
- [X] T065 [US6] Implement `addFoodToList(NewFoodListEntry entry)` in SheetsEntryRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: use spreadsheets.values.append to append entry.toRowValues() to "List" tab range "List!A:P" with valueInputOption USER_ENTERED (FR-026) (depends on T063, T064)
- [X] T066 [P] [US6] Create add food to list layout in `app/src/main/res/layout/activity_add_food_to_list.xml` with: EditText fields for food name, category, serving size (numeric, default "1.0"), measurement unit; EditText fields for each nutrition value (Calories, Protein, Total Fat, Sat Fat, Net Carbs, Carbohydrates, Fiber, Sugar, Cholesterol, Sodium, Potassium) with numeric input type and default "0"; read-only TextView showing computed Fat Calories; Save and Cancel buttons at bottom (FR-025)
- [X] T067 [US6] Implement AddFoodToListActivity in `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java`: collect all field values into NewFoodListEntry, auto-compute and display Fat Calories (Total Fat × 9) on Total Fat text change, validate required fields on Save tap (FR-028), disable Save button on tap (FR-029), call addFoodToList on background thread, on success show Toast and call SheetsFoodRepository.refreshFoodList() to update cache (FR-027), then finish() back to dashboard. On failure show error Toast and re-enable Save button (FR-026). Cancel button calls finish() (depends on T063, T065, T066)
- [X] T068 [US6] Add "Add to List" button to dashboard layout in `app/src/main/res/layout/activity_dashboard.xml` and wire in DashboardActivity in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: tapping "Add to List" launches AddFoodToListActivity (FR-024) (depends on T067)
- [X] T069 [US6] Register AddFoodToListActivity in `app/src/main/AndroidManifest.xml` (depends on T067)
- [X] T070 [US6] Add string resources for Add Food to List screen in `app/src/main/res/values/strings.xml`: field labels, button text, validation error messages, success message

**Checkpoint**: User can add new foods to the List tab from the app. New foods are immediately available for searching and logging.

---

## Phase 9: Final Validation

- [ ] T071 Run quickstart.md validation checklist end-to-end on physical device or emulator: verify dashboard loads with totals, Add Food navigates to search, search and select food, adjust servings, choose meal category, insert entry, verify return to search, cancel back to dashboard, verify totals refreshed, Add to List creates new food in List tab, new food appears in search results

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — can start immediately ✅
- **Foundational (Phase 2)**: Depends on Setup completion — BLOCKS all user stories ✅
- **User Story 1 (Phase 3)**: Depends on Foundational — first story to implement ✅
- **User Story 2 (Phase 4)**: Depends on US1 (needs food selection to show detail view) ✅
- **User Story 3 (Phase 5)**: Depends on US2 (needs detail view with nutrition to add insert) ✅
- **Polish (Phase 6)**: Depends on all user stories being complete ✅
- **User Story 5 (Phase 7)**: Depends on Phases 3-5 being complete (dashboard wraps existing search/detail flow) ✅
- **User Story 6 (Phase 8)**: Depends on Phase 7 (needs dashboard for navigation + existing repository infrastructure)
- **Final Validation (Phase 9)**: Depends on all phases being complete

### Within User Story 6

- T060, T061, T062 can run in parallel (different test files/methods)
- T063, T066, T070 can run in parallel (model, layout, strings — different files)
- T064 depends on T063 (interface needs model)
- T065 depends on T063, T064 (implementation needs model + interface)
- T067 depends on T063, T065, T066 (activity needs model, repo method, layout)
- T068 depends on T067 (dashboard button needs activity to exist)
- T069 depends on T067 (manifest needs activity)

### Within User Story 5

- T044, T045, T046 can run in parallel (different test files)
- T047 must complete before T048, T049
- T050 must complete before T051
- T051 must complete before T052, T053, T057
- T054, T055, T056 can run in parallel after T051 (different files)
- T058 can run in parallel with any implementation task (resource file only)

### Parallel Opportunities (Phase 7)

- T044, T045, T046 can run in parallel (different test files)
- T047, T050, T058 can run in parallel (different files: model, layout, strings)
- T054, T055, T056 can run in parallel (different activity files)

---

## Implementation Strategy

### Current State

Phases 1-7 complete (T001-T058). The app has working dashboard, search, food selection, serving adjustment, nutrition preview, meal categorization, Google Sheet insertion, date picker, and reverse chronological tab positioning.

### Remaining Work (Phase 8: US6 Add Food to List)

1. Write tests first (T060-T062) → verify they FAIL
2. Create NewFoodListEntry model (T063) + layout (T066) + strings (T070) in parallel
3. Add addFoodToList to repository interface (T064) and implementation (T065)
4. Implement AddFoodToListActivity (T067)
5. Add "Add to List" button to dashboard (T068) + register activity in manifest (T069)
6. End-to-end validation (T071)

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story for traceability
- US4 (Google Auth) is embedded in Phase 2 (Foundational) since it's infrastructure, not a standalone deliverable
- US5 (Dashboard) is Phase 7 because it wraps the existing search/detail flow; all earlier phases must be complete first
- US6 (Add Food to List) is Phase 8; extends the dashboard with a new screen to add foods to the List tab
- TDD cycle: write test → verify it fails → implement → verify it passes → refactor
- Commit after each task or logical group
- Stop at any checkpoint to validate story independently
