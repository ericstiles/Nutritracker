# Research: Delete Food Item from List

**Feature**: 064-delete-food-item
**Date**: 2026-06-13

## Decision 1: Sheets row deletion mechanism — DeleteDimensionRequest via batchUpdate

**Decision**: Use `Sheets.Spreadsheets.batchUpdate()` with a `DeleteDimensionRequest` to remove the target row server-side after locating it by name.

**Rationale**: The Sheets API's `DeleteDimensionRequest` deletes a row by zero-based index. The lookup is: call `spreadsheets().values().get(spreadsheetId, "List!A:A")` to retrieve all values in column A, find the first row where the cell value equals the food name (skipping row index 0 which is the header), then call `batchUpdate` with `DeleteDimensionRequest(sheetId=<listSheetId>, dimension=ROWS, startIndex=<rowIndex>, endIndex=<rowIndex+1>)`. Both `DeleteDimensionRequest` and `DimensionRange` are available in `google-api-services-sheets:v4-rev20240319-2.0.0` (existing dependency).

**Key classes** (all in `com.google.api.services.sheets.v4.model`):
- `DeleteDimensionRequest` — wraps the delete configuration
- `DimensionRange` — specifies sheetId, dimension (`"ROWS"`), startIndex, endIndex

**Alternatives considered**:
- Clear-cell approach (VALUES range clear) — rejected: leaves an empty row; Sheets behaviour on empty rows is inconsistent
- Find-replace API — not available in Sheets v4 batchUpdate for row deletion

**"Not found" handling**: If the food name is not found in column A (e.g., already deleted from another device), the method returns silently (treated as success), consistent with FR-009 and the spec edge case.

**No re-sort needed**: Deleting a row from an already-sorted list leaves the remaining rows in order.

---

## Decision 2: Food model — add isRecipe boolean field

**Decision**: Add `boolean isRecipe` to the `Food` model class with `false` as default for all existing constructors. Add a new constructor that accepts `isRecipe`.

**Rationale**: The Manage Food List screen needs to display both recipe and non-recipe items but suppress the delete affordance for recipes. `FoodListDao` already has `getNonRecipeFoods()` and `getRecipes()` but both return `Food` objects without a recipe flag. Rather than creating a new wrapper type or building two separate adapter lists, adding `isRecipe` to `Food` is the minimal change that makes the adapter self-contained. All existing `Food` construction sites are unaffected (default `false`).

**Alternatives considered**:
- `ManageFoodListItem` wrapper class — more types, more boilerplate; unnecessary for a single boolean
- Two separate RecyclerView sections — complicates the adapter; single alpha-sorted list with visual distinction is simpler

---

## Decision 3: Local deletion — reuse FoodListDao.deleteFoodListItem(int id) via name lookup

**Decision**: Add `deleteByName(String name)` to `FoodListDao` that resolves the id via the existing `getIdByName(name)` then delegates to the existing `deleteFoodListItem(int id)`.

**Rationale**: `deleteFoodListItem(int id)` already handles cascading cleanup of `meal_quick_picks` entries by food name. Reusing it via a name-based wrapper avoids duplicating that logic. `getIdByName(String name)` already exists in `FoodListDao`.

**If name not found locally**: `getIdByName` returns `-1`; `deleteByName` should be a no-op in this case (item was never in local DB or already deleted).

---

## Decision 4: Service layer — add deleteFoodItem() to FoodListSyncService

**Decision**: Add `deleteFoodItem(String foodName, LocalDeleter localDeleter, SheetsDeleter sheetsDeleter, boolean pubSubEnabled) throws Exception` to `FoodListSyncService`, modelling the pattern of the existing `addFoodItem()` with functional interfaces for testability.

**Execution order** (mirrors addFoodItem):
1. `localDeleter.delete(foodName)` — local deletion first; must always succeed
2. `sheetsDeleter.delete(foodName)` — remote deletion; failure is silent (caught by caller)
3. Publish `ChangeEvent(foodName, FOOD_LIST_ITEM, ...)` if pubSubEnabled — failure is silent

**Publish payload**: `changedFields` includes `{"name": foodName, "deleted": true}` so subscribers know to remove rather than upsert.

---

## Decision 5: Manage Food List screen — ManageFoodListActivity with ItemTouchHelper swipe

**Decision**: New `ManageFoodListActivity` with a `RecyclerView` (all foods, alphabetical), an "Add Food Item" button (navigates to existing `AddFoodToListActivity`), and swipe-left-to-delete via `ItemTouchHelper`. Recipes are shown but `ItemTouchHelper.getSwipeDirs()` returns 0 for recipe items, preventing the swipe gesture on them.

**Rationale**: `ItemTouchHelper` is the standard Android mechanism for swipe-to-delete in `RecyclerView`. Returning 0 for swipe directions on recipe items is the correct idiom for making specific rows non-swipeable.

**Confirmation modal**: Triggered after swipe gesture, before deletion executes. Uses `AlertDialog` (already used elsewhere in the app). If the user cancels, `adapter.notifyItemChanged(position)` restores the swiped item visually.

---

## Decision 6: DashboardActivity button replacement

**Decision**: Remap the existing `btnAddToList` (`R.id.btnAddToList`) click listener to navigate to `ManageFoodListActivity`. Update the button's string resource (`add_to_list_button`) from `"Add to List"` to `"Manage Food List"`.

**Rationale**: Changing the string resource updates the button label without changing the view ID, keeping the diff minimal and avoiding layout changes to `activity_dashboard.xml`. The button ID `btnAddToList` becomes a semantic mismatch but the risk of churn from renaming IDs outweighs the benefit for this feature.

**FoodListCache update after deletion**: After local deletion, call `FoodListCache.save(context, updatedFoodList)` so the in-memory cache reflects the removal immediately. The updated list is the current RecyclerView contents minus the deleted item.
