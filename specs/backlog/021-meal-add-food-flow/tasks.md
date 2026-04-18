# Tasks: Meal-Context Add Food Flow

**Input**: `specs/_backlog/021-meal-add-food-flow/spec.md`

---

## Implementation

- [X] T001 Remove "Add Food" button from Dashboard:
  - Delete `btnAddFood` Button from `activity_dashboard.xml`
  - Remove `btnAddFood` field, `findViewById`, and click listener from `DashboardActivity.java`

- [X] T002 Add "Add Food" button to MealDetailActivity:
  - Add `btnMealDetailAddFood` Button to bottom of `activity_meal_detail.xml` (below entry list); Cancel button stays top-right
  - In `MealDetailActivity.onCreate()`: wire click to set `DashboardActivity.selectedTabName = date` and launch `MainActivity` with extras `meal_category = mealCategory.name()` and `finish_after_add = true`

- [X] T003 Update MainActivity to support `finish_after_add` flow:
  - Read `finish_after_add` boolean extra from intent; store as field `finishAfterAdd`
  - Change `startActivity(FoodDetailActivity)` → `startActivityForResult(intent, RC_FOOD_DETAIL)`
  - Merged into existing `onActivityResult`: if `RC_FOOD_DETAIL && RESULT_OK && finishAfterAdd` → `finish()`

- [X] T004 Update FoodDetailActivity insert success to signal result:
  - Change insert success from `finish()` → `setResult(RESULT_OK); finish()`
  - Wrapped meal label + `chipGroupMeal` in `mealSelectionGroup` container; hide when `meal_category` extra is provided

- [X] T005 Reduce padding and margins across all layouts:
  - `activity_dashboard.xml`: root padding 24dp→8dp; nutrition row margins 12dp→4dp; card inner padding 16dp→8dp; section margins 16dp→6dp
  - `activity_meal_detail.xml`: same card/row reductions
  - `activity_food_detail.xml`: reduce card/section padding
  - `activity_settings.xml`, `activity_add_food_to_list.xml`, `activity_edit_entry.xml`: reduce field/button spacing
  - All label TextViews: 18sp→15sp where used for data rows

- [X] T008 Move sign-in button to bottom of sign-in screen:
  - Replaced `gravity="center"` root with `layout_weight` spacer pushing app name to center and button to bottom
  - Button is now full-width at the bottom with 16dp margin

- [X] T009 Inject Google Sheets ID via `SHEETS_ID` environment variable at build time:
  - `build.gradle`: `buildConfigField "String", "DEFAULT_SHEETS_ID"` reads `System.getenv('SHEETS_ID')`
  - `SettingsActivity`: if no ID saved in prefs and `BuildConfig.DEFAULT_SHEETS_ID` is non-empty, auto-save and pre-fill it — no Save tap required
  - Build: `SHEETS_ID=<id> ./gradlew installDebug`; without the env var, field is empty and behaviour is unchanged

## Tests

- [X] T006 Build passes and all existing tests remain green (43 tests: 40 pass, 3 skipped)

## Manual Verification

- [ ] T007 Verify:
  1. Dashboard no longer shows "Add Food" button
  2. Tap meal chip → MealDetailActivity appears with "Add Food" button
  3. Tap "Add Food" → Search Foods screen opens with that meal pre-selected
  4. Select a food → FoodDetailActivity shows meal pre-selected, chip row hidden
  5. Tap insert → returns to MealDetailActivity (not Search Foods)
  6. All screens have visibly reduced whitespace/padding
