# Data Model: Delete Food Item from List

**Feature**: 064-delete-food-item
**Date**: 2026-06-13

## No Schema Changes

This feature adds no new SQLite tables, columns, or SharedPreferences keys. All existing data structures are unchanged.

---

## Modified Classes

### `Food` (modified)

Add `boolean isRecipe` field so the Manage Food List adapter can suppress the delete affordance for recipe items without a separate wrapper type.

```
Food
  + boolean isRecipe          — false for all existing construction sites (backward-compatible)
  + Food(name, servingSize, servingUnit, calories, fatCalories, protein, fiber, carbs, defaultServings, isRecipe)  — new full constructor
  (all existing constructors chain to the new one with isRecipe=false)
```

### `FoodListDao` (modified)

```
FoodListDao
  + deleteByName(String name)
      1. id = getIdByName(name)
      2. if id == -1: return (not found, no-op)
      3. deleteFoodListItem(id)   ← existing method; handles meal_quick_picks cascade
```

Also, the two existing query methods need to set `isRecipe` on returned `Food` objects:

```
getNonRecipeFoods()  — returns Food with isRecipe=false (unchanged semantics, new field set)
getRecipes()         — returns Food with isRecipe=true
```

The `cursorToFood()` private method does not include `is_recipe` from the cursor today. It needs a new overload or a flag parameter to populate `isRecipe`:

```
cursorToFood(cursor, isRecipe)  — new private helper
```

### `SheetsFoodRepository` (modified)

```
SheetsFoodRepository
  + deleteFoodFromList(Sheets sheetsService, String spreadsheetId, String foodName) throws Exception
      1. Get column A values: spreadsheets().values().get(spreadsheetId, "List!A:A").execute()
      2. Find first row index where cell == foodName (row 0 = header, skip it; data starts at row 1)
      3. If not found: return silently
      4. Get sheetId for "List" tab (same logic as sortFoodListByName — can extract private helper)
      5. batchUpdate with DeleteDimensionRequest(sheetId, "ROWS", rowIndex, rowIndex+1)
```

New imports required:
- `com.google.api.services.sheets.v4.model.DeleteDimensionRequest`
- `com.google.api.services.sheets.v4.model.DimensionRange`

### `FoodListSyncService` (modified)

```
FoodListSyncService
  + interface LocalDeleter { void delete(String foodName) throws Exception; }
  + interface SheetsDeleter { void delete(String foodName) throws Exception; }

  + deleteFoodItem(String foodName, LocalDeleter localDeleter,
                   SheetsDeleter sheetsDeleter, boolean pubSubEnabled) throws Exception
      1. localDeleter.delete(foodName)
      2. sheetsDeleter.delete(foodName)
      3. if pubSubEnabled: publish ChangeEvent(foodName, FOOD_LIST_ITEM, installationId, now,
                                               {"name": foodName, "deleted": true})
         catch PublishException: Log.w, continue
```

---

## New Classes

### `ManageFoodListActivity` (NEW)

```
ManageFoodListActivity extends AppCompatActivity
  - RecyclerView with ManageFoodListAdapter (all foods, alphabetical, recipe items non-swipeable)
  - Button "Add Food Item" → navigates to AddFoodToListActivity
  - ItemTouchHelper: swipe-left on non-recipe item → AlertDialog confirmation → deleteFoodItem()
  - Background thread for deletion (ExecutorService, same pattern as AddFoodToListActivity)
  - On deletion success: remove item from adapter, save updated FoodListCache
  - On deletion failure from Sheets/Pub/Sub: success toast still shown (silent failure)
```

### `ManageFoodListAdapter` (NEW — inner class or separate file)

```
ManageFoodListAdapter extends RecyclerView.Adapter
  - Holds List<Food> (all foods including recipes, set via setFoods())
  - ViewHolder: food name TextView, recipe label (if isRecipe)
  - getItemViewType: recipe vs non-recipe (for visual distinction)
  - isRecipeAt(int position): used by ItemTouchHelper to suppress swipe on recipes
  - removeAt(int position): called after confirmed deletion
```

---

## Affected External Data (Google Sheets)

### `List` tab — row deletion

After this feature, the user can remove a row from the "List" tab by food name. The tab structure and column layout are unchanged. The remaining rows stay in sorted order (no re-sort needed after deletion).

---

## Affected Call Sites

| File | Change |
|------|--------|
| `Food.java` | Add `isRecipe` field + new constructor |
| `FoodListDao.java` | Add `deleteByName()`; update `cursorToFood()` to populate `isRecipe` |
| `SheetsFoodRepository.java` | Add `deleteFoodFromList()` |
| `FoodListSyncService.java` | Add `LocalDeleter`, `SheetsDeleter` interfaces + `deleteFoodItem()` |
| `DashboardActivity.java` | Remap `btnAddToList` to navigate to `ManageFoodListActivity` |
| `strings.xml` | Update `add_to_list_button` to `"Manage Food List"`; add `delete_confirm_*` strings |
| `AndroidManifest.xml` | Register `ManageFoodListActivity` |
| `ManageFoodListActivity.java` | NEW |
| `activity_manage_food_list.xml` | NEW |
| `item_manage_food_list.xml` | NEW |
