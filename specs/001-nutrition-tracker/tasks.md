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
- [X] T031 [US2] Implement FoodDetailActivity in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`: receive Food from intent, display food name, wire +/- stepper buttons with 0.25 increment (min 0.25), on serving change call NutritionCalculator and update nutrition TextViews and serving description (base serving size × multiplier, rounded to 2 decimal places) immediately, validate serving > 0 (FR-002, FR-003, FR-004) (depends on T029, T030)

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
- [X] T036 [US3] Add meal category chips and Insert button to `app/src/main/res/layout/activity_food_detail.xml`: 2×3 grid layout (3 rows, 2 columns) with Breakfast/Lunch/Dinner in the left column and Snack 1/Snack 2/Snack 3 in the right column, single-selection via click listeners, and Insert Button below (FR-005)
- [X] T037 [US3] Wire meal selection and insert logic in FoodDetailActivity in `app/src/main/java/com/nutritrack/app/ui/FoodDetailActivity.java`: set up individual Chip click listeners for manual single-selection (chips nested in LinearLayout rows, not direct ChipGroup children), on Insert button tap: disable button (FR-009), create FoodEntry, call ensureDailyTabExists then insertEntry on background thread, on success show confirmation Toast and navigate back to MainActivity (FR-010), on failure show error and re-enable button with data intact (FR-011) (depends on T035, T036)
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

## Phase 9: User Story 7 - Scan Nutrition Label to Pre-Fill Food Entry (Priority: P6)

**Goal**: User can scan a nutrition facts label (via camera or gallery) and have the OCR-extracted values pre-fill the Add Food to List form. Uses ML Kit Text Recognition (on-device). The user reviews and confirms all values before saving.

**Independent Test**: Tap "Scan Label" on the Add Food to List screen, capture or select an image of a nutrition label, verify the form is pre-filled with extracted values, verify all fields remain editable.

### Tests for User Story 7

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T072 [P] [US7] Unit test for NutritionLabelData model in `app/src/test/java/com/nutritrack/app/model/NutritionLabelDataTest.java`: test construction with all nullable fields, test null fields represent "not detected", test hasAnyValues() returns true when at least one field is non-null, test hasAnyValues() returns false when all fields are null
- [X] T073 [P] [US7] Unit test for NutritionLabelParser in `app/src/test/java/com/nutritrack/app/service/NutritionLabelParserTest.java`: test parsing standard US nutrition label text (Calories, Total Fat, Sat Fat, Protein, Total Carbohydrate, Dietary Fiber, Sugars, Cholesterol, Sodium, Potassium, Serving Size), test common abbreviations (Cal, Tot. Fat, Sat. Fat, Chol., Sod.), test partial extraction when some fields are missing, test completely unrecognizable text returns all-null NutritionLabelData, test serving size extraction splits numeric + unit ("1 cup (240ml)" → servingSize=1.0, measurement="cup (240ml)"), test Net Carbs derivation from carbohydrates - fiber

### Implementation for User Story 7

- [X] T074 [P] [US7] Add ML Kit Text Recognition dependency to `app/build.gradle`: `implementation 'com.google.mlkit:text-recognition:16.0.1'` (bundled model)
- [X] T075 [P] [US7] Create NutritionLabelData model class in `app/src/main/java/com/nutritrack/app/model/NutritionLabelData.java` with nullable Double fields: servingSize, calories, protein, totalFat, satFat, netCarbs, carbohydrates, fiber, sugar, cholesterol, sodium, potassium, and nullable String field: measurement. Include hasAnyValues() method. All fields nullable to represent "not detected" (depends on T072 tests existing)
- [X] T076 [US7] Implement NutritionLabelParser in `app/src/main/java/com/nutritrack/app/service/NutritionLabelParser.java` with `parse(String ocrText)` method returning NutritionLabelData: use regex patterns to extract nutrition values from standard US nutrition facts label text line by line. Handle common abbreviations (Cal/Cals/Kcal, Tot. Fat, Sat. Fat, Chol., Sod.). Extract serving size and split into numeric value + unit text. Derive Net Carbs as carbohydrates - fiber when both are present (depends on T073 tests existing, T075)
- [X] T077 [P] [US7] Create FileProvider configuration: add `<provider>` element to `app/src/main/AndroidManifest.xml` with authority `${applicationId}.fileprovider`, create `app/src/main/res/xml/file_paths.xml` with `<cache-path>` entry for camera capture temp files
- [X] T078 [P] [US7] Add CAMERA permission to `app/src/main/AndroidManifest.xml`: `<uses-permission android:name="android.permission.CAMERA" />`
- [X] T079 [P] [US7] Create scan label layout in `app/src/main/res/layout/activity_scan_label.xml` with: ImageView for captured/selected image preview (centered, scaled), ProgressBar spinner overlay (centered, initially visible), TextView for status message ("Processing..."), and a "Retry" button (initially hidden, shown on failure)
- [X] T080 [US7] Implement ScanLabelActivity in `app/src/main/java/com/nutritrack/app/ui/ScanLabelActivity.java`: on launch show chooser dialog (Camera / Gallery), camera option creates temp file via FileProvider and launches ACTION_IMAGE_CAPTURE intent, gallery option launches PickVisualMedia contract. On image received: display image in ImageView with spinner overlay, create InputImage from URI, run TextRecognition.getClient().process(inputImage), on success extract full text from Text.getTextBlocks(), pass to NutritionLabelParser.parse(), return NutritionLabelData via setResult(RESULT_OK, intent). On failure: hide spinner, show error message and Retry button. Handle camera permission request at runtime — if denied, show explanation and offer gallery option. If user dismisses chooser without selection, call finish() with RESULT_CANCELED (FR-030, FR-031, FR-034) (depends on T075, T076, T077, T078, T079)
- [X] T081 [US7] Update AddFoodToListActivity in `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java`: add "Scan Label" button click handler that launches ScanLabelActivity via startActivityForResult. In onActivityResult, receive NutritionLabelData and overwrite all form fields with extracted values (null values set field to "0" for nutrition, leave name/category unchanged). Recompute Fat Calories display after overwrite (FR-030, FR-033, FR-035) (depends on T080)
- [X] T082 [US7] Update add food to list layout in `app/src/main/res/layout/activity_add_food_to_list.xml`: add "Scan Label" button between the title and the first input field, styled as outlined button (FR-030)
- [X] T083 [US7] Register ScanLabelActivity in `app/src/main/AndroidManifest.xml` (depends on T080)
- [X] T084 [US7] Add string resources for scan label feature in `app/src/main/res/values/strings.xml`: "Scan Label" button text, "Processing..." status, OCR error message ("Could not read nutrition label. Please try again or enter values manually."), camera/gallery chooser dialog title, camera permission explanation text, "Retry" button text

**Checkpoint**: User can scan a nutrition label to pre-fill the Add Food to List form. OCR works on-device without network. All fields remain editable after pre-fill.

---

## Phase 10: User Story 8 - Edit and Delete Meal Entries (Priority: P7)

**Goal**: User can view, edit, and delete food entries from the daily tab. An "Edit Entries" button on the dashboard opens a dedicated screen listing entries grouped by meal category. Users can tap an edit icon to change serving count or meal category, or swipe left to delete. All operations modify only columns B and C in the Google Sheet, preserving sheet formulas.

**Independent Test**: Log entries, open Edit Entries screen, verify entries listed by meal, edit a serving count, move an entry between meals, swipe to delete — then verify the Google Sheet reflects each change.

### Tests for User Story 8

> **NOTE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T086 [P] [US8] Unit test for SheetEntry model in `app/src/test/java/com/nutritrack/app/model/SheetEntryTest.java`: test construction with foodName, servingCount, mealCategory, rowIndex; test getters return correct values; test equality based on rowIndex
- [X] T087 [P] [US8] Unit test for SheetsEntryRepository.getEntries() parsing daily tab rows into SheetEntry list in `app/src/test/java/com/nutritrack/app/repository/EditEntryRepositoryTest.java`: test parsing entries from multiple meal sections, test empty sections are skipped, test rowIndex is correctly captured for each entry
- [X] T088 [P] [US8] Unit test for SheetsEntryRepository.updateEntry() and deleteEntry() in `app/src/test/java/com/nutritrack/app/repository/EditEntryRepositoryTest.java`: test updateEntry with same meal updates column C only, test updateEntry with meal change clears old row B+C and writes to target section, test deleteEntry clears columns B+C
- [X] T089 [P] [US8] UI test for Edit Entries screen in `app/src/androidTest/java/com/nutritrack/app/ui/EditEntriesActivityTest.java`: verify entries grouped by meal category, verify edit icon navigates to edit view, verify swipe-to-delete removes entry from list

### Implementation for User Story 8

- [X] T090 [P] [US8] Create SheetEntry model class in `app/src/main/java/com/nutritrack/app/model/SheetEntry.java` with fields: foodName (String), servingCount (double), mealCategory (MealCategory), rowIndex (int). Include getters and constructor (FR-037)
- [X] T091 [US8] Add `getEntries(String date)`, `updateEntry(String date, SheetEntry oldEntry, double newServings, MealCategory newMeal)`, and `deleteEntry(String date, SheetEntry entry)` methods to EntryRepository interface in `app/src/main/java/com/nutritrack/app/repository/EntryRepository.java` (depends on T090)
- [X] T092 [US8] Implement `getEntries(String date)` in SheetsEntryRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: read entire daily tab via `spreadsheets.values.get`, scan for meal category header rows, extract entries where column B is non-empty into List<SheetEntry> with correct mealCategory and rowIndex (FR-037) (depends on T090, T091)
- [X] T093 [US8] Implement `updateEntry()` in SheetsEntryRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: if same meal, update column C at entry's rowIndex via `values.update`; if meal changed, clear B+C at old rowIndex, find next empty row in target meal section, write foodName+servingCount; if target section full, insert new row first (reuse FR-022 logic) (FR-039, FR-040) (depends on T092)
- [X] T094 [US8] Implement `deleteEntry()` in SheetsEntryRepository in `app/src/main/java/com/nutritrack/app/repository/SheetsEntryRepository.java`: clear columns B and C at entry's rowIndex via `values.update` with empty strings (FR-041) (depends on T092)
- [X] T095 [P] [US8] Create entry list item layout in `app/src/main/res/layout/item_entry.xml` with food name TextView, serving count TextView, and edit icon ImageButton (FR-038)
- [X] T096 [P] [US8] Create meal section header layout in `app/src/main/res/layout/item_meal_header.xml` with meal category name TextView
- [X] T097 [P] [US8] Create Edit Entries screen layout in `app/src/main/res/layout/activity_edit_entries.xml` with RecyclerView for grouped entry list and Cancel/back button (FR-036)
- [X] T098 [P] [US8] Create Edit Entry screen layout in `app/src/main/res/layout/activity_edit_entry.xml` with food name TextView (read-only), serving stepper (+/- buttons with EditText, 0.25 increments), 2×3 meal category chip grid with pre-selection, Save and Cancel buttons (FR-038)
- [X] T099 [US8] Create EntryListAdapter in `app/src/main/java/com/nutritrack/app/adapter/EntryListAdapter.java`: RecyclerView adapter supporting two view types (meal header + entry item), accepts List<Object> mixing MealCategory headers and SheetEntry items, OnEditClickListener callback for edit icon tap (depends on T090, T095, T096)
- [X] T100 [US8] Implement EditEntriesActivity in `app/src/main/java/com/nutritrack/app/ui/EditEntriesActivity.java`: receive date from intent, load entries via getEntries() on background thread, display grouped by meal category using EntryListAdapter, attach ItemTouchHelper.SimpleCallback with LEFT swipe for delete (call deleteEntry on background thread, remove from list on success, show error on failure), edit icon tap launches EditEntryActivity with SheetEntry data, refresh list in onResume, Cancel/back navigates to dashboard (FR-036, FR-037, FR-041, FR-042) (depends on T092, T094, T097, T099)
- [X] T101 [US8] Implement EditEntryActivity in `app/src/main/java/com/nutritrack/app/ui/EditEntryActivity.java`: receive SheetEntry data from intent, display food name (read-only), pre-fill serving stepper with current servingCount (0.25 increments, min 0.25), pre-select current meal category in 2×3 chip grid, on Save tap: disable button, call updateEntry on background thread with new servings and meal, on success finish() back to EditEntriesActivity, on failure show error and re-enable button (FR-038, FR-039, FR-040) (depends on T093, T098)
- [X] T102 [US8] Add "Edit Entries" button to dashboard layout in `app/src/main/res/layout/activity_dashboard.xml` and wire in DashboardActivity in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: tapping "Edit Entries" launches EditEntriesActivity with selected date, refresh totals in onResume when returning (FR-036) (depends on T100)
- [X] T103 [US8] Register EditEntriesActivity and EditEntryActivity in `app/src/main/AndroidManifest.xml` (depends on T100, T101)
- [X] T104 [US8] Add string resources for Edit Entries feature in `app/src/main/res/values/strings.xml`: "Edit Entries" button text, meal section headers, edit/save/cancel button text, error messages for offline edit/delete, "(empty)" text for empty meal sections

**Checkpoint**: User can view, edit serving counts, move entries between meals, and swipe-to-delete from the Edit Entries screen. All changes are reflected in the Google Sheet.

---

## Phase 11: Final Validation

- [ ] T105 Run quickstart.md validation checklist end-to-end on physical device or emulator: verify all existing functionality (dashboard, search, select, adjust, categorize, insert, Add to List, Scan Label), plus new edit/delete features: Edit Entries button opens entry list, entries grouped by meal, edit icon opens edit view with pre-filled data, serving count update writes to sheet, meal category change clears old row and writes to new section, swipe-to-delete clears B+C, entry list refreshes after edit/delete, dashboard totals refresh on return, error shown when offline

  **Note (2026-03-28):** The following have been verified programmatically:
  - All unit tests pass (`./gradlew test`)
  - App builds and installs successfully on emulator
  - App launches to DashboardActivity without crashing
  - Instrumented (Espresso) tests require an API 34 or lower emulator — the available emulator is API 36 which has a known Espresso input injection bug. Run `./gradlew connectedAndroidTest` once an API 34 emulator is available.

  The remaining checklist items require **manual validation** with a real Google account and Spreadsheet ID:
  - Google Sign-In, food list load, search, insert, offline handling
  - Add Food to List, Scan Label / OCR
  - Edit Entries: view grouped entries, edit serving count, change meal, swipe-to-delete, refresh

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
- **User Story 6 (Phase 8)**: Depends on Phase 7 (needs dashboard for navigation + existing repository infrastructure) ✅
- **User Story 7 (Phase 9)**: Depends on Phase 8 (extends Add Food to List with OCR scanning) ✅
- **User Story 8 (Phase 10)**: Depends on Phase 7 (needs dashboard + existing repository infrastructure for daily tab read/write)
- **Final Validation (Phase 11)**: Depends on all phases being complete

### Within User Story 8

- T086, T087, T088, T089 can run in parallel (different test files)
- T090, T095, T096, T097, T098, T104 can run in parallel (model, layouts, strings — different files)
- T091 depends on T090 (interface needs model)
- T092, T093, T094 are sequential (each builds on previous repo methods)
- T099 depends on T090, T095, T096 (adapter needs model + layouts)
- T100 depends on T092, T094, T097, T099 (activity needs repo, layout, adapter)
- T101 depends on T093, T098 (activity needs updateEntry + layout)
- T102 depends on T100 (dashboard button needs EditEntriesActivity)
- T103 depends on T100, T101 (manifest needs both activities)

### Within User Story 7

- T072, T073 can run in parallel (different test files)
- T074, T075, T077, T078, T079, T084 can run in parallel (different files: gradle, model, manifest, layout, strings)
- T076 depends on T073 (tests exist), T075 (model)
- T080 depends on T075, T076, T077, T078, T079 (needs model, parser, FileProvider, permission, layout)
- T081 depends on T080 (activity needs ScanLabelActivity to exist)
- T082 can run in parallel with T081 (layout vs Java)
- T083 depends on T080 (manifest needs activity)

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

### Parallel Opportunities (Phase 10 — US8)

- T086, T087, T088, T089 can run in parallel (different test files)
- T090, T095, T096, T097, T098, T104 can run in parallel (model, layouts, strings)
- T100, T101 can run in parallel after their dependencies are met (different activity files)

### Parallel Opportunities (Phase 7)

- T044, T045, T046 can run in parallel (different test files)
- T047, T050, T058 can run in parallel (different files: model, layout, strings)
- T054, T055, T056 can run in parallel (different activity files)

---

## Implementation Strategy

### Current State

Phases 1-9 complete (T001-T084). The app has working dashboard, search, food selection, serving adjustment, nutrition preview, meal categorization, Google Sheet insertion, date picker, reverse chronological tab positioning, Add Food to List with all-field validation and post-save sort, and OCR nutrition label scanning.

### Remaining Work (Phase 10: US8 Edit and Delete Meal Entries)

1. Write tests first (T086-T089) → verify they FAIL
2. Create SheetEntry model (T090) + layouts (T095-T098) + strings (T104) in parallel
3. Add repo interface methods (T091) — depends on model
4. Implement getEntries (T092), updateEntry (T093), deleteEntry (T094) — sequential
5. Create EntryListAdapter (T099) — depends on model + layouts
6. Implement EditEntriesActivity (T100) + EditEntryActivity (T101) — can run in parallel
7. Wire dashboard button (T102) + register activities (T103)
8. End-to-end validation (T105)

---

## Notes

- [P] tasks = different files, no dependencies
- [Story] label maps task to specific user story for traceability
- US4 (Google Auth) is embedded in Phase 2 (Foundational) since it's infrastructure, not a standalone deliverable
- US5 (Dashboard) is Phase 7 because it wraps the existing search/detail flow; all earlier phases must be complete first
- US6 (Add Food to List) is Phase 8; extends the dashboard with a new screen to add foods to the List tab
- US7 (Scan Nutrition Label) is Phase 9; extends Add Food to List with OCR scanning via ML Kit Text Recognition
- US8 (Edit and Delete Meal Entries) is Phase 10; adds edit/delete capability from the dashboard via a dedicated screen with swipe-to-delete and edit view
- TDD cycle: write test → verify it fails → implement → verify it passes → refactor
- Commit after each task or logical group
- Stop at any checkpoint to validate story independently
