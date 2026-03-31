# Quickstart: Meal-Context Add Food Flow and UI Density

**Branch**: `024-meal-context-add-food` | **Date**: 2026-03-31

## Integration Scenarios

### Scenario 1: Add food from Meal Detail (happy path)

1. Launch app, sign in, navigate to today's Dashboard
2. Tap the "Breakfast" meal chip → MealDetailActivity opens
3. Tap "Add Food" → MainActivity (search screen) opens
4. Verify: no meal selection chip row visible in the subsequent FoodDetailActivity
5. Search for "Egg", select it → FoodDetailActivity opens
6. Confirm the add
7. **Expected**: User is returned to MealDetailActivity; new entry appears in Breakfast list

### Scenario 2: Back navigation in meal-context flow

1. From MealDetailActivity, tap "Add Food" → search screen opens
2. Press device back button
3. **Expected**: Returns to MealDetailActivity (not Dashboard)

### Scenario 3: Add food fails (network error)

1. From MealDetailActivity, tap "Add Food", select a food
2. Disable network before confirming
3. Confirm the add
4. **Expected**: Error message shown; user remains on FoodDetailActivity; back stack intact

### Scenario 4: Dashboard has no Add Food button

1. Open Dashboard
2. Scroll through all content
3. **Expected**: No "Add Food" button visible anywhere on Dashboard

### Scenario 5: Direct food add without meal context (regression)

1. Navigate to food search without a meal context (if any such path exists)
2. Select a food → FoodDetailActivity opens
3. **Expected**: Meal chip row IS visible; user can select meal category

### Scenario 6: UI density verification

1. Open Dashboard on a standard phone (e.g., Pixel 5, 5.4" screen)
2. **Expected**: All daily nutrition rows, weekly toggle, and at least 3 meal chips visible without scrolling
3. Open FoodDetailActivity
4. **Expected**: Nutrition card labels show at 15sp; stepper buttons are compact (32dp height)
