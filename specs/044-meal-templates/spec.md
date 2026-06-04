# Feature Specification: Recipes

**Feature Branch**: `044-meal-templates`
**Created**: 2026-06-03
**Status**: Draft
**Input**: User description: "A recipe page similar to a meal page that I navigate to when I click a chip on the Dashboard. I can add items from the food list to it with a title section. On save, the title and aggregated nutritional values are saved to the food list. Additionally, in a new table, save the food list ID and the associated food list IDs that make up the recipe."

## Clarifications

### Session 2026-06-04

- Q: Where does the user access "Use Template" to log a meal? → A: A Recipe chip on the Dashboard navigates to a recipe builder page (similar to the meal detail page). The recipe is saved as a food list item, so logging it uses the standard Add Food flow — no special log-time flow needed.
- Q: When adding an ingredient to a recipe, does the user go through the existing food search + detail flow, or a new simpler picker? → A: Option A — reuse the existing food search + food detail screens; the Insert button is replaced with "Add to Recipe" that adds the ingredient back to the in-progress recipe builder.
- Q: In the recipe builder, can users edit an ingredient's serving count after adding it? → A: Option A — tap an ingredient row to edit its serving count (similar to EditEntryActivity in the meal detail view).

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Create a Recipe (Priority: P1)

A user regularly eats a protein bowl they make at home. They navigate to the Recipe builder (via a "Recipes" chip on the Dashboard), tap "New Recipe", add the four ingredient foods from the food list, give it a name, and tap Save. The recipe now appears in the food list and can be logged like any other food.

**Why this priority**: This is the core of the feature. Without recipe creation, nothing else works. A recipe is saved as a food list item with aggregated nutrition, so it immediately becomes searchable and loggable via the existing Add Food flow — no new logging UI is needed.

**Independent Test**: Navigate to Recipes from the Dashboard chip, create a recipe named "Protein Bowl" with 3 ingredient foods, save it, then open Add Food and confirm "Protein Bowl" appears in the food list with the correct summed nutrition values.

**Acceptance Scenarios**:

1. **Given** the user taps the "Recipes" chip on the Dashboard, **When** the recipe list screen opens, **Then** a list of saved recipes is shown (or an empty state with a "New Recipe" prompt if none exist).
2. **Given** the user taps "New Recipe", **When** they enter a title and add at least one ingredient from the food list, **Then** they can tap Save to create the recipe.
3. **Given** the user saves a recipe with 3 ingredient foods, **When** the recipe is saved, **Then** a new food list item is created with the recipe title as its name and nutrition values equal to the sum of each ingredient's nutrition multiplied by its serving count.
4. **Given** a recipe has been saved, **When** the user searches for it in Add Food, **Then** the recipe appears in the food list and can be logged like any other food item.
5. **Given** the user tries to save a recipe with no title, **When** they tap Save, **Then** an error is shown and the recipe is not saved.
6. **Given** the user tries to save a recipe with no ingredients, **When** they tap Save, **Then** an error is shown and the recipe is not saved.

---

### User Story 2 — Log a Recipe (Priority: P2)

A user saved their "Protein Bowl" recipe last week. Today they made it again. They navigate to a meal (e.g., Lunch), tap "Add Food", search for "Protein Bowl", select it, and log it at 1.0 servings. The nutrition for the full recipe is counted toward that meal.

**Why this priority**: Relies on P1 (recipe must exist first), but this is the payoff — the user only had to add it to the food list once, and now logging is no different from any other food.

**Independent Test**: After creating a recipe via US1, navigate to any meal on the Dashboard, open Add Food, search for the recipe name, select it, and confirm it appears in the meal with the correct aggregated nutrition values.

**Acceptance Scenarios**:

1. **Given** a recipe exists in the food list, **When** the user adds it to a meal via Add Food, **Then** it appears in the meal log with the recipe's aggregated nutrition values at 1.0 servings.
2. **Given** a recipe is logged at 0.5 servings, **When** the entry is saved, **Then** all nutrition values are halved proportionally.

---

### User Story 3 — View and Edit a Recipe (Priority: P3)

A user's "Morning Shake" recipe changed because they now add an extra scoop of protein. They open the recipe, add the new ingredient, remove the old one, and save. The food list entry for "Morning Shake" is updated with the new aggregated values.

**Why this priority**: Lifecycle management. Without edit, recipes become stale and must be deleted and recreated. Lower priority than creation and logging.

**Independent Test**: Open an existing recipe, add one ingredient and remove another, save, and confirm the food list item for that recipe reflects the updated aggregated nutrition.

**Acceptance Scenarios**:

1. **Given** a saved recipe, **When** the user opens it from the recipe list, **Then** the current title and ingredient list are shown.
2. **Given** the user modifies a recipe's ingredients and saves, **Then** the food list item for that recipe is updated with the new aggregated nutrition values, and the recipe_ingredients table is updated.
3. **Given** a recipe was previously logged as a food entry, **When** the recipe is edited, **Then** the existing logged entries are NOT changed — they retain the nutrition values at the time of logging.

---

### User Story 4 — Delete a Recipe (Priority: P4)

A recipe the user no longer makes is cluttering the food list. They open the recipe list, long-press or tap a delete button, confirm, and the recipe disappears from both the food list and the recipe composition table.

**Why this priority**: Clean-up convenience. Low risk if deferred — the recipe just sits unused in the food list.

**Acceptance Scenarios**:

1. **Given** a saved recipe, **When** the user deletes it and confirms, **Then** the food list item is removed and the recipe's rows in the recipe_ingredients table are deleted.
2. **Given** a recipe has previously been logged as food entries, **When** the recipe is deleted, **Then** those logged food entries are NOT removed — they remain in the meal history.

---

### Edge Cases

- What if an ingredient food is deleted from the food list after the recipe is created? The recipe's food list entry retains its aggregated nutrition values (they were snapshotted on save); the recipe_ingredients row still references the deleted food_list_id, so the ingredient name may not resolve on the edit screen. The recipe remains usable for logging.
- What if two recipes have the same name? Allowed — food list items are identified by internal ID, not name.
- What if the user logs a recipe and later edits the recipe? Previously logged entries keep the nutrition values from the time of logging (the food list item's nutrition may change on recipe edit, but logged entries reference the snapshotted values stored in food_entries at log time).
- What if a recipe is added as an ingredient to another recipe? Not supported in this version — only food list items (non-recipe foods) can be added as ingredients.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Dashboard MUST display a "Recipes" chip that navigates to the recipe list screen.
- **FR-002**: The recipe list screen MUST show all saved recipes with their names, or an empty state with a "New Recipe" prompt when none exist.
- **FR-003**: Users MUST be able to create a new recipe by entering a title and adding one or more ingredient foods from the food list using the existing food search and food detail screens; in food detail, the Insert button is replaced with "Add to Recipe" to add the ingredient (with its chosen serving count) back to the recipe builder.
- **FR-004**: Each ingredient in a recipe MUST store the number of servings used (defaults to the food's default serving size, editable by the user before saving the recipe).
- **FR-005**: On save, the system MUST create a new food list item with: the recipe title as its name, and nutrition values (calories, protein, fat, fiber, carbs) equal to the sum of each ingredient's per-serving nutrition multiplied by its serving count in the recipe.
- **FR-006**: On save, the system MUST store the recipe's composition in a dedicated table recording: the food list ID of the recipe and the food list ID + serving count of each ingredient.
- **FR-007**: A saved recipe MUST appear in the food list and be findable and loggable via the existing Add Food search flow, identical to any other food item.
- **FR-008**: Users MUST be able to open an existing recipe and edit its title and ingredient list; tapping an ingredient row opens a serving count editor (similar to the edit entry flow in meal detail).
- **FR-008a**: Users MUST be able to remove an ingredient from a recipe by swiping or tapping a remove control on its row.
- **FR-009**: Editing and re-saving a recipe MUST update the food list item's nutrition values and the recipe composition table to reflect the changes.
- **FR-010**: Editing a recipe MUST NOT modify previously logged food entries that referenced that recipe.
- **FR-011**: Users MUST be able to delete a recipe; deletion MUST remove the food list item and all rows in the recipe composition table for that recipe.
- **FR-012**: Deleting a recipe MUST NOT delete previously logged food entries that referenced that recipe.
- **FR-013**: Saving a recipe with no title or no ingredients MUST show an inline error and prevent saving.
- **FR-014**: When adding ingredients to a recipe, recipe items in the food list MUST NOT be selectable as ingredients (recipes cannot contain other recipes).

### Key Entities

- **Recipe** (represented as a food list item): Stored in the existing `food_list` table. Name = recipe title. Nutrition columns = aggregated totals. A new boolean or marker column distinguishes recipe items from regular food items (for display in the recipe list vs. general food list).
- **Recipe Ingredient** (new table): Associates a recipe food_list_id with its constituent food_list_ids and their serving counts. Columns: recipe_food_list_id, ingredient_food_list_id, serving_count.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can create a recipe with 3 ingredients and save it in under 90 seconds.
- **SC-002**: After saving, the recipe appears in the food list search within the same session with correct aggregated nutrition values.
- **SC-003**: Logging a recipe via Add Food takes no more steps than logging any other food item.
- **SC-004**: Recipe creation, editing, deletion, and logging each complete without error or data loss in the happy path.

## Assumptions

- One serving of a recipe = the full batch (all ingredients at the specified serving counts). Users log fractional servings of the recipe to represent partial portions (e.g., 0.5 servings = half the batch).
- The recipe builder screen is modeled after the meal detail page (shows a list of ingredients the user can add to).
- The "Recipes" chip on the Dashboard is a new chip alongside but visually distinct from the meal chips (Breakfast, Snack 1, etc.), since it navigates to a creation/management screen rather than a log entry view.
- Recipes cannot use other recipes as ingredients (flat composition only, no nesting).
- A recipe food list item is marked internally as a recipe so it can be listed on the Recipes screen; regular (non-recipe) foods do not appear there.
