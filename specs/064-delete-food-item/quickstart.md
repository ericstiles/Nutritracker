# Quickstart: Delete Food Item from List

**Branch**: `064-delete-food-item`

## What this feature does

Replaces the Dashboard "Add to List" button with a "Manage Food List" button. The new screen shows all food items alphabetically. Non-recipe items can be deleted by swiping left, confirming a modal, and the item is removed locally, from Google Sheets, and a Pub/Sub notification is published. Recipe items are visible but cannot be deleted here.

## Files changed

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/model/Food.java` | **MODIFIED** — add `isRecipe` boolean field |
| `app/src/main/java/com/nutritrack/app/db/FoodListDao.java` | **MODIFIED** — add `deleteByName()`; populate `isRecipe` in `cursorToFood()` |
| `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java` | **MODIFIED** — add `deleteFoodFromList()` |
| `app/src/main/java/com/nutritrack/app/service/FoodListSyncService.java` | **MODIFIED** — add `deleteFoodItem()` + interfaces |
| `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` | **MODIFIED** — remap `btnAddToList` to `ManageFoodListActivity` |
| `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java` | **NEW** |
| `app/src/main/res/layout/activity_manage_food_list.xml` | **NEW** |
| `app/src/main/res/layout/item_manage_food_list.xml` | **NEW** |
| `app/src/main/res/values/strings.xml` | **MODIFIED** — update button label; add delete dialog strings |
| `app/src/main/AndroidManifest.xml` | **MODIFIED** — register `ManageFoodListActivity` |

## Implementation sketch

### `FoodListSyncService.deleteFoodItem()`

```java
public interface LocalDeleter {
    void delete(String foodName) throws Exception;
}

public interface SheetsDeleter {
    void delete(String foodName) throws Exception;
}

public void deleteFoodItem(String foodName, LocalDeleter localDeleter,
                           SheetsDeleter sheetsDeleter, boolean pubSubEnabled) throws Exception {
    localDeleter.delete(foodName);
    Log.d(TAG, "deleteFoodItem: local delete complete for food='" + foodName + "'");

    sheetsDeleter.delete(foodName);

    if (!pubSubEnabled) {
        Log.d(TAG, "deleteFoodItem: pub/sub disabled, skipping publish");
        return;
    }

    Map<String, Object> fields = new HashMap<>();
    fields.put("name", foodName);
    fields.put("deleted", true);

    ChangeEvent event = new ChangeEvent(
            foodName,
            ChangeEntityType.FOOD_LIST_ITEM,
            installationId,
            Instant.now(),
            fields);

    try {
        notificationPort.publishChange(event);
        Log.d(TAG, "deleteFoodItem: publish succeeded");
    } catch (PublishException e) {
        Log.w(TAG, "deleteFoodItem: publish failed (silent)", e);
    }
}
```

### `SheetsFoodRepository.deleteFoodFromList()`

```java
void deleteFoodFromList(Sheets sheetsService, String spreadsheetId, String foodName) throws Exception {
    // Step 1: find row index by name in column A
    ValueRange colA = sheetsService.spreadsheets().values()
            .get(spreadsheetId, "List!A:A")
            .execute();

    List<List<Object>> rows = colA.getValues();
    int rowIndex = -1;
    if (rows != null) {
        for (int i = 1; i < rows.size(); i++) { // skip header at index 0
            List<Object> row = rows.get(i);
            if (!row.isEmpty() && foodName.equals(String.valueOf(row.get(0)))) {
                rowIndex = i;
                break;
            }
        }
    }
    if (rowIndex == -1) {
        Log.d(TAG, "deleteFoodFromList: '" + foodName + "' not found in List tab, treating as success");
        return;
    }

    // Step 2: get numeric sheetId for "List" tab (reuse helper)
    int listSheetId = getListSheetId(sheetsService, spreadsheetId);

    // Step 3: delete the row
    DeleteDimensionRequest deleteReq = new DeleteDimensionRequest()
            .setRange(new DimensionRange()
                    .setSheetId(listSheetId)
                    .setDimension("ROWS")
                    .setStartIndex(rowIndex)
                    .setEndIndex(rowIndex + 1));

    sheetsService.spreadsheets()
            .batchUpdate(spreadsheetId, new BatchUpdateSpreadsheetRequest()
                    .setRequests(Collections.singletonList(
                            new Request().setDeleteDimension(deleteReq))))
            .execute();

    Log.d(TAG, "deleteFoodFromList: deleted row " + rowIndex + " ('" + foodName + "') from List tab");
}
```

### `ManageFoodListActivity` — swipe + confirm

```java
// ItemTouchHelper callback
ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
    @Override
    public int getSwipeDirs(RecyclerView rv, RecyclerView.ViewHolder vh) {
        if (adapter.isRecipeAt(vh.getAdapterPosition())) return 0; // no swipe for recipes
        return super.getSwipeDirs(rv, vh);
    }

    @Override
    public void onSwiped(RecyclerView.ViewHolder vh, int direction) {
        int position = vh.getAdapterPosition();
        Food food = adapter.getItem(position);
        adapter.notifyItemChanged(position); // snap item back while dialog is open

        new AlertDialog.Builder(ManageFoodListActivity.this)
            .setTitle("Delete food item")
            .setMessage("Delete \"" + food.getName() + "\" from your food list?")
            .setPositiveButton("Delete", (d, w) -> performDelete(food, position))
            .setNegativeButton("Cancel", null)
            .show();
    }
};
new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);
```

### `DashboardActivity` — button remap

```java
Button btnAddToList = findViewById(R.id.btnAddToList);
btnAddToList.setOnClickListener(v -> {
    Log.d(TAG, "btnAddToList: navigating to manage food list screen");
    startActivity(new Intent(this, ManageFoodListActivity.class));
});
```

## Integration scenarios

### Scenario A: Delete succeeds end-to-end

1. User opens Manage Food List; sees "Banana" in list
2. Swipes left on "Banana"; confirmation dialog appears
3. User taps "Delete"
4. Background thread:
   - Local: `FoodListDao.deleteByName("Banana")` ✅
   - Sheets: `SheetsFoodRepository.deleteFoodFromList(...)` removes "Banana" row ✅
   - Pub/Sub: publishes `{name: "Banana", deleted: true}` ✅
5. "Banana" removed from RecyclerView; `FoodListCache` updated
6. Success toast shown

### Scenario B: Sheets unreachable

1. Steps 1–3 same as A
2. Local deletion succeeds ✅
3. `deleteFoodFromList()` throws IOException → caught silently by try/catch in `ManageFoodListActivity`
4. "Banana" still removed from RecyclerView; success toast shown
5. Warning logged: `"deleteFoodItem: sheets delete failed (silent)"`

### Scenario C: User cancels confirmation

1. User swipes left on "Banana"; confirmation dialog appears
2. User taps "Cancel"
3. `adapter.notifyItemChanged(position)` restores "Banana" visually
4. Nothing is deleted

### Scenario D: Swipe attempted on recipe item

1. User tries to swipe left on a recipe item
2. `getSwipeDirs()` returns 0 → swipe gesture is ignored entirely
3. No dialog, no deletion
