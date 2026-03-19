# Quickstart: Loading Overlay and Meal Quick-Link Buttons

**Feature**: 008-loading-overlay-meal-buttons | **Date**: 2026-03-19

## What This Feature Does

1. Converts the loading indicator on the dashboard from an inline element (that pushes content down) to an overlay that floats on top of the nutrition card.
2. Adds six meal quick-link buttons in a 2×3 grid on the dashboard; tapping one opens the food search with that meal pre-selected.

## Touch Points

### 1. activity_dashboard.xml — Wrap card in FrameLayout

```xml
<!-- Before: loading and card are siblings in the root LinearLayout -->
<TextView android:id="@+id/textLoadingTotals" ... android:visibility="gone" />
<com.google.android.material.card.MaterialCardView ...> ... </com.google.android.material.card.MaterialCardView>

<!-- After: both are children of a FrameLayout -->
<FrameLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content">

    <com.google.android.material.card.MaterialCardView ...> ... </com.google.android.material.card.MaterialCardView>

    <TextView
        android:id="@+id/textLoadingTotals"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:gravity="center"
        android:background="#88FFFFFF"
        android:text="@string/loading_totals"
        android:visibility="gone" />
</FrameLayout>
```

**Java change**: None — `textLoadingTotals.setVisibility(View.VISIBLE / View.GONE)` calls are unchanged.

### 2. activity_dashboard.xml — Meal button grid (above Add Food)

```xml
<!-- 3 rows × 2 columns of outlined buttons -->
<LinearLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:layout_marginBottom="8dp">

    <LinearLayout android:layout_width="match_parent" android:layout_height="wrap_content"
        android:orientation="horizontal">
        <Button android:id="@+id/btnMealBreakfast" style="@style/Widget.MaterialComponents.Button.OutlinedButton"
            android:layout_width="0dp" android:layout_weight="1" android:text="Breakfast" />
        <Button android:id="@+id/btnMealSnack1" style="@style/Widget.MaterialComponents.Button.OutlinedButton"
            android:layout_width="0dp" android:layout_weight="1" android:text="Snack 1" />
    </LinearLayout>

    <!-- Row 2: Lunch | Snack 2 -->
    <!-- Row 3: Dinner | Snack 3 -->
</LinearLayout>
```

### 3. DashboardActivity.java — Wire meal buttons

```java
private static final String EXTRA_MEAL_CATEGORY = "meal_category";

// In onCreate, for each meal button:
findViewById(R.id.btnMealBreakfast).setOnClickListener(v ->
    launchFoodSearchWithMeal(MealCategory.BREAKFAST));

private void launchFoodSearchWithMeal(MealCategory meal) {
    Intent intent = new Intent(this, MainActivity.class);
    intent.putExtra(EXTRA_MEAL_CATEGORY, meal.name());
    startActivity(intent);
}
```

### 4. MainActivity.java — Pass extra to FoodDetailActivity

```java
// When launching FoodDetailActivity, forward the meal extra if present:
String mealCategory = getIntent().getStringExtra("meal_category");
if (mealCategory != null) {
    detailIntent.putExtra("meal_category", mealCategory);
}
```

### 5. FoodDetailActivity.java — Pre-select meal chip

```java
// At end of setupMealSelection(), after building chipToCategory map:
String mealExtra = getIntent().getStringExtra("meal_category");
if (mealExtra != null) {
    try {
        MealCategory preselected = MealCategory.valueOf(mealExtra);
        // find the chip for this category, check it, set selectedMealCategory
        for (Map.Entry<Integer, MealCategory> entry : chipToCategory.entrySet()) {
            if (entry.getValue() == preselected) {
                Chip chip = findViewById(entry.getKey());
                chip.setChecked(true);
                selectedMealCategory = preselected;
                break;
            }
        }
    } catch (IllegalArgumentException ignored) { /* invalid extra — no pre-selection */ }
}
```

## Acceptance Check

| Scenario | Expected |
|----------|----------|
| Navigate to a new date | Nutrition card stays in place; loading text appears on top, disappears when done |
| Tap "Breakfast" button | Food search opens; FoodDetail has Breakfast chip pre-checked |
| Tap "Snack 2" button | Food search opens; FoodDetail has Snack 2 chip pre-checked |
| Tap Add Food (existing) | Food search opens; no chip pre-selected (unchanged) |
| All 6 meal buttons visible | 2-column, 3-row grid below date selector, above Add Food button |
