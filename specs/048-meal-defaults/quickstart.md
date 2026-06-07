# Quickstart: Configurable Meal Quick Picks

**Branch**: `048-meal-defaults` | **Date**: 2026-06-07

## Integration Scenarios

### Scenario 1: Set a food as a Breakfast quick pick (US1)

1. Open the app and go to food search (tap Breakfast chip on dashboard)
2. Search for "Coffee" and tap it to open `FoodDetailActivity`
3. Scroll to the "Quick Picks" section — 6 meal slot chips appear, all unchecked
4. Tap the "Breakfast" chip — it becomes checked/highlighted
5. Navigate back (or close the screen)
6. Verify: open food search for Breakfast → "Coffee" now appears as a chip below the search bar
7. Verify: open food search for Lunch → "Coffee" does NOT appear

**Expected DB state:**
```sql
SELECT * FROM meal_quick_picks;
-- food_name: "Coffee", meal_category: "BREAKFAST"
```

---

### Scenario 2: Quick pick chip auto-populates food entry (US2)

1. From the dashboard, tap the "Breakfast" chip for today's date
2. Observe "Coffee" chip below the search bar (from Scenario 1)
3. Tap the "Coffee" chip
4. `FoodDetailActivity` opens with Breakfast pre-selected
5. Confirm servings and tap Insert
6. Navigate back to dashboard → Breakfast calorie total updates

---

### Scenario 3: No quick picks configured — chip row is hidden (US2 edge case)

1. Remove all quick picks (via Manage Quick Picks in Settings)
2. Tap any meal chip on the dashboard to open food search
3. Observe: the suggestions row is hidden (no chips shown)
4. Food search still functions normally via the search bar

---

### Scenario 4: Remove a quick pick via Manage Quick Picks (US3)

1. Open Settings → tap "Manage Quick Picks"
2. `ManageQuickPicksActivity` opens — shows all configured quick picks grouped by meal slot
3. Find "Coffee" under Breakfast — tap "Remove" (or swipe)
4. Confirm removal
5. Navigate to food search for Breakfast → "Coffee" chip is gone

---

### Scenario 5: Delete a food that is a quick pick (edge case FR-009)

1. "Coffee" is a Breakfast quick pick (row exists in `meal_quick_picks`)
2. Delete "Coffee" from the food list (via `AddFoodToListActivity` or similar admin path)
3. Verify: `SELECT * FROM meal_quick_picks WHERE food_name = 'Coffee'` → empty
4. Verify: open Breakfast food search → "Coffee" chip is no longer shown

---

### Scenario 6: Mark same food as quick pick for multiple meal slots (FR-001, FR-003)

1. Open "Almonds" in `FoodDetailActivity`
2. Tap "Snack 1" chip in the Quick Picks section → saves `(Almonds, SNACK_1)`
3. Tap "Snack 2" chip → saves `(Almonds, SNACK_2)`
4. Navigate back
5. Verify: Snack 1 food search shows "Almonds" chip
6. Verify: Snack 2 food search shows "Almonds" chip
7. Verify: Breakfast food search does NOT show "Almonds" chip

---

## DAO Test Matrix

| Test | Input | Expected |
|------|-------|----------|
| `setQuickPick` inserts row | `("Coffee", BREAKFAST)` | Row in table |
| `setQuickPick` is idempotent | Set twice | 1 row (no duplicate) |
| `getQuickPicksForMeal(BREAKFAST)` returns set items | Set Coffee, Oatmeal for BREAKFAST | `["Coffee", "Oatmeal"]` |
| `getQuickPicksForMeal(LUNCH)` returns only LUNCH items | Coffee=BREAKFAST, Salad=LUNCH | `["Salad"]` |
| `removeQuickPick` removes specific row | Set Coffee BREAKFAST; remove | 0 rows |
| `removeAllForFood` clears all meal slots | Coffee in BREAKFAST+SNACK_1; remove all | 0 rows |
| `getAllQuickPicks` groups by meal | Multiple entries | Map with correct grouping |
| Empty meal returns empty list | No entries for DINNER | `[]` |
