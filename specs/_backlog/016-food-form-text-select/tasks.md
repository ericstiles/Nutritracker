# Tasks: Food Form Text Select-All on Focus

**Input**: `specs/_backlog/016-food-form-text-select/spec.md`

---

## Implementation

- [X] T001 Add `setSelectAllOnFocus(true)` to all numeric fields in `AddFoodToListActivity.applyNumericFilters()` — applies to: editServingSize, editCalories, editProtein, editTotalFat, editSatFat, editNetCarbs, editCarbohydrates, editFiber, editSugar, editCholesterol, editSodium, editPotassium

## Tests

- [X] T002 Espresso test in `app/src/androidTest/java/com/nutritrack/app/ui/AddFoodToListActivityTest.java`: pre-fill a numeric field, defocus, re-focus, type a new value, verify it replaces (not appends) the old value — covers editCalories and editServingSize

  **Note**: Requires API 34 or lower emulator to run (Espresso input injection broken on API 36).

## Manual Verification

- [ ] T003 Open Add to Food List screen, tap a numeric field pre-filled with a value, verify text is highlighted, type a new value, verify it replaces the old value without manual deletion required
