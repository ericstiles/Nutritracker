# Quickstart: Recipes

## Integration Scenarios

### SC-1 — Create Recipe: Nutrition Aggregation

**Given** the food list contains:
- "Oats" (calories=150, protein=5, fiber=4, fat_calories=25, net_carbs=25, default_servings=1.0)
- "Protein Powder" (calories=120, protein=25, fiber=1, fat_calories=10, net_carbs=3, default_servings=1.0)

**When** the user creates a recipe named "Morning Mix" with:
- Oats at 1.0 servings
- Protein Powder at 1.5 servings

**Then** the `food_list` table has a new row:
```
name="Morning Mix", is_recipe=1,
calories=330, protein=42.5, fiber=5.5, fat_calories=40, net_carbs=29.5,
serving_size=1.0, default_servings=1.0, measurement="serving"
```

And `recipe_ingredients` has two rows:
```
(recipe_food_list_id=<MorningMix.id>, ingredient_food_list_id=<Oats.id>, serving_count=1.0)
(recipe_food_list_id=<MorningMix.id>, ingredient_food_list_id=<ProteinPowder.id>, serving_count=1.5)
```

### SC-2 — Log Recipe via Add Food

**Given** "Morning Mix" recipe exists in food_list (is_recipe=1, calories=330)

**When** the user opens Breakfast → Add Food → searches "Morning Mix" → selects it → enters 1.0 serving → taps Insert

**Then** `food_entries` has a new row:
```
date="2026-06-04", food_name="Morning Mix", serving_count=1.0, meal_category="BREAKFAST"
```

And the Breakfast meal shows 330 calories.

**When** the user logs at 0.5 servings instead

**Then** calories shown for that entry = 165 (330 × 0.5).

### SC-3 — Edit Recipe Updates Nutrition

**Given** "Morning Mix" exists with calories=330

**When** the user opens the recipe and adds "Banana" (calories=90, protein=1, fiber=3, fat_calories=5, net_carbs=20, default_servings=1.0) at 1.0 servings

**Then** the `food_list` row for "Morning Mix" is updated:
```
calories=420, protein=43.5, fiber=8.5, fat_calories=45, net_carbs=49.5
```

And `recipe_ingredients` now has three rows (Oats, Protein Powder, Banana).

**And** previously logged `food_entries` rows for "Morning Mix" are unchanged.

### SC-4 — Delete Recipe

**Given** "Morning Mix" exists (food_list.id=42) with 2 ingredient rows in recipe_ingredients

**When** the user deletes "Morning Mix" and confirms

**Then**:
- `food_list` row with id=42 is deleted
- Both `recipe_ingredients` rows where `recipe_food_list_id=42` are deleted
- Any existing `food_entries` rows with `food_name="Morning Mix"` are NOT deleted

### SC-5 — Recipe Excluded from Ingredient Picker

**Given** "Morning Mix" exists (is_recipe=1) and "Oats" exists (is_recipe=0)

**When** the user opens the ingredient picker inside the recipe builder

**Then** "Oats" appears in the list but "Morning Mix" does NOT appear.

### SC-6 — Validation: Empty Title

**Given** the user is in the recipe builder with 2 ingredients but has not entered a title

**When** they tap Save

**Then** an inline error is shown on the title field and no database writes occur.

### SC-7 — Validation: No Ingredients

**Given** the user has entered "My Recipe" as the title but has not added any ingredients

**When** they tap Save

**Then** an error is shown ("Add at least one ingredient") and no database writes occur.

### SC-8 — Ingredient Serving Edit

**Given** the user has added "Oats" at 1.0 serving to the recipe builder

**When** they tap the "Oats" row and change the serving count to 2.0

**Then** the ingredient row in the list shows 2.0 servings and the aggregated nutrition preview updates accordingly.
