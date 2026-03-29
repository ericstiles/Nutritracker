# Tasks: Per-Screen Toolbar Titles

**Input**: `specs/_backlog/020-screen-titles/spec.md`

---

## Implementation

- [X] T001 Set static `android:label` per activity in `AndroidManifest.xml`:
  - DashboardActivity → "Today's Nutrition"
  - MainActivity → "Search Foods"
  - SettingsActivity → "Settings"
  - AddFoodToListActivity → "Add Food"
  - ScanLabelActivity → "Scan Label"
  - EditEntriesActivity → "Edit Entries"
  - EditEntryActivity → "Edit Entry"
  - CleanupConfirmActivity → "Clean Up Sheets"

- [X] T002 Set dynamic title in `FoodDetailActivity.onCreate()`: `getSupportActionBar().setTitle(food.getName())`

- [X] T003 Set dynamic title in `MealDetailActivity.onCreate()`: `getSupportActionBar().setTitle(mealCategory.getDisplayLabel())`

- [X] T006 Remove duplicate in-layout title views now that the toolbar carries the title:
  - Remove `textFoodName` TextView from `activity_food_detail.xml` and `displayFoodInfo()` from `FoodDetailActivity`
  - Remove `textMealDetailTitle` TextView from `activity_meal_detail.xml` and its `titleView.setText()` call from `MealDetailActivity`
  - Remove in-layout title TextViews from DashboardActivity, SettingsActivity, CleanupConfirmActivity, EditEntriesActivity

- [X] T007 Add toolbar back arrow (Up navigation) to all non-root activities:
  - Call `getSupportActionBar().setDisplayHomeAsUpEnabled(true)` in `onCreate()` for: MainActivity, SettingsActivity, AddFoodToListActivity, ScanLabelActivity, EditEntriesActivity, EditEntryActivity, CleanupConfirmActivity, FoodDetailActivity, MealDetailActivity
  - Override `onSupportNavigateUp()` to call `finish()` and return `true`
  - DashboardActivity is the root launcher — no back arrow

## Tests

- [X] T004 Build passes and all existing tests remain green

## Manual Verification

- [ ] T005 Open each screen and verify the toolbar shows the correct title instead of "NutriTrack"
