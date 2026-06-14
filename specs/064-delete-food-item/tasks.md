# Tasks: Delete Food Item from List

**Input**: Design documents from `/specs/064-delete-food-item/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

**Organization**: Three user stories. TDD: write and verify failing tests before implementing service/repository layers.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2, US3)
- Include exact file paths in descriptions

---

## Phase 1: Setup

**Purpose**: Verify clean build before making any changes.

- [x] T001 Verify clean build: run `./gradlew assembleDebug` and confirm BUILD SUCCESSFUL

---

## Phase 2: Foundational — Model & DAO Prerequisites

**Purpose**: Changes to `Food` model and `FoodListDao` that all user stories depend on. Must complete before any UI or service work.

- [x] T002 Add `isRecipe` boolean field to `app/src/main/java/com/nutritrack/app/model/Food.java`:
  - Add `private final boolean isRecipe;` field
  - Add new full constructor `Food(name, servingSize, servingUnit, calories, fatCalories, protein, fiber, carbs, defaultServings, isRecipe)`
  - Update the existing 8-arg constructor to chain: `this(name, servingSize, servingUnit, calories, fatCalories, protein, fiber, carbs, 0)` → chain to 9-arg with `isRecipe=false`; update 9-arg similarly
  - Add `public boolean isRecipe() { return isRecipe; }` getter

- [x] T003 Update `app/src/main/java/com/nutritrack/app/db/FoodListDao.java` (depends on T002):
  - Extract `cursorToFood(Cursor cursor, boolean isRecipe)` overload: add `isRecipe` param, pass it to `new Food(...)` using the new constructor from T002
  - Update `getAll()`, `getNonRecipeFoods()` to call `cursorToFood(cursor, false)`
  - Update `getRecipes()` to call `cursorToFood(cursor, true)`
  - Add `deleteByName(String name)`: get `id = getIdByName(name)`; if `id == -1` return immediately (no-op); else call `deleteFoodListItem(id)`

**Checkpoint**: `Food` model has `isRecipe`; DAO can delete by name and correctly marks recipes.

---

## Phase 3: User Story 1 — Manage Food List Screen (Priority: P1) 🎯 MVP

**Goal**: Replace the Dashboard "Add to List" button with "Manage Food List". The new screen lists all food items alphabetically with an "Add Food Item" button that navigates to the existing add-food flow. Recipe items are visually distinct. No delete wiring yet.

**Independent Test**: From the Dashboard tap "Manage Food List". Verify the screen opens with the full food list. Tap "Add Food Item" and confirm it navigates to the existing add-food form. Verify recipe items appear but show no swipe affordance.

### Implementation for User Story 1

- [x] T004 [P] [US1] Create `app/src/main/res/layout/activity_manage_food_list.xml`:
  - Root: `LinearLayout` (vertical, match_parent)
  - Child 1: `Button` with `android:id="@+id/btnAddFoodItem"`, `android:text="@string/manage_add_food_item"`
  - Child 2: `RecyclerView` with `android:id="@+id/rvFoodList"`, `match_parent` width and `0dp` height with `layout_weight="1"`

- [x] T005 [P] [US1] Create `app/src/main/res/layout/item_manage_food_list.xml`:
  - Root: `LinearLayout` (horizontal, match_parent, height wrap_content, padding 16dp)
  - Child 1: `TextView` with `android:id="@+id/tvFoodName"`, `layout_weight="1"`, text size 16sp
  - Child 2: `TextView` with `android:id="@+id/tvRecipeLabel"`, text `"Recipe"`, visibility `gone` by default (shown only for recipe items)

- [x] T006 [P] [US1] Add string resources to `app/src/main/res/values/strings.xml`:
  - Update `<string name="add_to_list_button">Manage Food List</string>` (was "Add to List")
  - Add `<string name="manage_add_food_item">Add Food Item</string>`
  - Add `<string name="delete_food_confirm_title">Delete food item?</string>`
  - Add `<string name="delete_food_confirm_message">"%s" will be removed from your food list.</string>`
  - Add `<string name="delete_food_confirm_ok">Delete</string>`

- [x] T007 [US1] Create `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java`:
  - Extend `AppCompatActivity`; set content view to `activity_manage_food_list`
  - Inner class `FoodListManageAdapter extends RecyclerView.Adapter<FoodListManageAdapter.ViewHolder>`:
    - Holds `List<Food> foods` (set via constructor)
    - `ViewHolder` binds `tvFoodName` (food name) and `tvRecipeLabel` (visible if `food.isRecipe()`)
    - `isRecipeAt(int position)`: returns `foods.get(position).isRecipe()`
    - `getItem(int position)`: returns `foods.get(position)`
    - `removeAt(int position)`: `foods.remove(position); notifyItemRemoved(position)`
    - `getFoods()`: returns `new ArrayList<>(foods)` (defensive copy)
  - In `onCreate()`:
    - Load all foods: `FoodListDao.getAll()` on the existing `DatabaseProvider.getDatabase(this)` (same pattern as other activities)
    - Merge non-recipe + recipe: load `dao.getNonRecipeFoods()` and `dao.getRecipes()`, combine and sort by name
    - Set up `RecyclerView` with `LinearLayoutManager` and `FoodListManageAdapter`
    - `btnAddFoodItem` click → `startActivity(new Intent(this, AddFoodToListActivity.class))`
    - No delete wiring yet (added in T014)

- [x] T008 [US1] Register `ManageFoodListActivity` in `app/src/main/AndroidManifest.xml`:
  - Add `<activity android:name=".ui.ManageFoodListActivity" />` inside `<application>`

- [x] T009 [US1] Update `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`:
  - Change the `btnAddToList` click listener from `new Intent(this, AddFoodToListActivity.class)` to `new Intent(this, ManageFoodListActivity.class)`
  - Add import for `ManageFoodListActivity` if not already present via the same package

**Checkpoint**: US1 complete — Dashboard button navigates to Manage Food List screen. All food items are shown. "Add Food Item" navigates to the existing form.

---

## Phase 4: User Story 2 — Delete Food Item (Priority: P1)

**Goal**: Swipe left on a non-recipe item in the Manage Food List screen to trigger a confirmation modal. On confirm, delete from local SQLite, delete the row from Google Sheets, and publish a Pub/Sub change notification. All failures after local deletion are silent.

**Independent Test**: Open Manage Food List. Swipe left on a non-recipe item. Confirm the modal. Verify the item disappears from the list immediately, the row is gone from the Google Sheets "List" tab, and Logcat shows `"deleteFoodItem: local delete complete"` and `"deleteFoodItem: publish succeeded"`.

### Tests for User Story 2 (TDD — write first, verify FAIL before T012/T013)

- [x] T010 [P] [US2] Add 4 tests to `app/src/test/java/com/nutritrack/app/service/FoodListSyncServiceTest.java`:
  - `deleteFoodItem_localDeleteCalledFirst()`: mock `LocalDeleter`, `SheetsDeleter`, `ChangeNotificationPort`; use `InOrder` to verify `localDeleter.delete()` is called before `sheetsDeleter.delete()`; call `service.deleteFoodItem("Banana", localDeleter, sheetsDeleter, true)`
  - `deleteFoodItem_publishesDeleteEventWithDeletedFlag()`: call `deleteFoodItem("Banana", localDeleter, sheetsDeleter, true)`; capture `ChangeEvent` passed to `notificationPort.publishChange()`; assert `event.getEntityType() == FOOD_LIST_ITEM`, `event.getEntityId().equals("Banana")`, `event.getChangedFields().get("deleted").equals(true)`
  - `deleteFoodItem_skipsPublishWhenPubSubDisabled()`: call with `pubSubEnabled=false`; verify `notificationPort.publishChange()` is never called
  - `deleteFoodItem_continuesWhenPublishFails()`: set up `notificationPort.publishChange()` to throw `PublishException`; call `deleteFoodItem("Banana", localDeleter, sheetsDeleter, true)`; verify no exception propagates

- [x] T011 [P] [US2] Add 3 tests to `app/src/test/java/com/nutritrack/app/repository/SheetsFoodRepositoryTest.java`:
  - Add `@Mock Sheets.Spreadsheets.Values mockValues;` and `@Mock Sheets.Spreadsheets.Values.Get mockValuesGet;` to existing mock fields; add `when(mockSpreadsheets.values()).thenReturn(mockValues);` to `setUp()`
  - `deleteFoodFromList_callsBatchUpdateWithCorrectRowIndex()`: mock `mockValues.get(anyString(), eq("List!A:A"))` → `mockValuesGet`; mock `mockValuesGet.execute()` → `ValueRange` with values `[["Name"], ["Apple"], ["Banana"], ["Cherry"]]` (header + 3 items); mock `spreadsheetGet.execute()` → `spreadsheetWithSheet("List", 42)`; mock `mockSpreadsheets.batchUpdate(anyString(), any())` → `mockBatchUpdate`; mock `mockBatchUpdate.execute()` → response; call `repo.deleteFoodFromList(mockSheets, SPREADSHEET_ID, "Banana")`; capture `BatchUpdateSpreadsheetRequest`; assert the request contains a `DeleteDimensionRequest` with `sheetId=42`, `dimension="ROWS"`, `startIndex=2`, `endIndex=3` (row 2 is "Banana", 0-indexed including header)
  - `deleteFoodFromList_returnsWhenFoodNameNotFound()`: mock column A with `[["Name"], ["Apple"], ["Cherry"]]`; call `repo.deleteFoodFromList(mockSheets, SPREADSHEET_ID, "Banana")`; verify `mockSpreadsheets.batchUpdate(...)` is NEVER called
  - `deleteFoodFromList_skipsHeaderRowWhenMatching()`: mock column A with `[["Banana"], ["Apple"]]` (Banana as header, Apple as only data row); call `repo.deleteFoodFromList(mockSheets, SPREADSHEET_ID, "Banana")`; verify `batchUpdate` is NEVER called (header at index 0 is skipped; "Banana" in the data rows is not present)

### Implementation for User Story 2

- [x] T012 [P] [US2] Add `LocalDeleter`, `SheetsDeleter` interfaces and `deleteFoodItem()` to `app/src/main/java/com/nutritrack/app/service/FoodListSyncService.java`:
  - Add `public interface LocalDeleter { void delete(String foodName) throws Exception; }`
  - Add `public interface SheetsDeleter { void delete(String foodName) throws Exception; }`
  - Add `deleteFoodItem(String foodName, LocalDeleter localDeleter, SheetsDeleter sheetsDeleter, boolean pubSubEnabled) throws Exception`:
    - `localDeleter.delete(foodName)` then log `"deleteFoodItem: local delete complete for food='" + foodName + "'"`
    - `sheetsDeleter.delete(foodName)`
    - If `!pubSubEnabled`: log and return
    - Build `ChangeEvent` with `entityId=foodName`, `entityType=FOOD_LIST_ITEM`, `changedFields={"name": foodName, "deleted": true}`
    - `try { notificationPort.publishChange(event); } catch (PublishException e) { Log.w(...) }`

- [x] T013 [P] [US2] Add `deleteFoodFromList()` to `app/src/main/java/com/nutritrack/app/repository/SheetsFoodRepository.java`:
  - Required new imports: `com.google.api.services.sheets.v4.model.DeleteDimensionRequest`, `com.google.api.services.sheets.v4.model.DimensionRange`
  - Signature: `void deleteFoodFromList(Sheets sheetsService, String spreadsheetId, String foodName) throws Exception`
  - Step 1: `ValueRange colA = sheetsService.spreadsheets().values().get(spreadsheetId, "List!A:A").execute()`; iterate `colA.getValues()` starting at index 1 (skip header at 0); find first row where `foodName.equals(String.valueOf(row.get(0)))`; if not found: `Log.d` and return
  - Step 2: Find `listSheetId` using the same `spreadsheets().get(spreadsheetId).setFields("sheets.properties").execute()` pattern already in `sortFoodListByName`; throw `IllegalStateException` if "List" tab not found
  - Step 3: `batchUpdate` with `new Request().setDeleteDimension(new DeleteDimensionRequest().setRange(new DimensionRange().setSheetId(listSheetId).setDimension("ROWS").setStartIndex(rowIndex).setEndIndex(rowIndex + 1)))`

- [x] T014 [US2] Wire delete into `app/src/main/java/com/nutritrack/app/ui/ManageFoodListActivity.java` (depends on T012 and T013):
  - Add `ItemTouchHelper.SimpleCallback` with swipe direction `ItemTouchHelper.LEFT`:
    - Override `getSwipeDirs(rv, vh)`: return `0` if `adapter.isRecipeAt(vh.getAdapterPosition())`, else call `super.getSwipeDirs(rv, vh)`
    - Override `onSwiped(vh, direction)`: call `adapter.notifyItemChanged(position)` first (snap item back); get `food = adapter.getItem(position)`; show `AlertDialog` with title `R.string.delete_food_confirm_title`, message `getString(R.string.delete_food_confirm_message, food.getName())`, positive button `R.string.delete_food_confirm_ok` → calls `performDelete(food, position)`, negative button cancel (no-op)
  - Add `performDelete(Food food, int position)`:
    - Get `FoodListSyncService` instance with existing `ChangeNotificationPort` (see `AddFoodToListActivity` for the construction pattern)
    - Get `boolean pubSubEnabled = SettingsActivity.isPubSubEnabled(this)`
    - Run on background executor: call `syncService.deleteFoodItem(food.getName(), localDeleter, sheetsDeleter, pubSubEnabled)` where:
      - `LocalDeleter`: `foodListDao.deleteByName(name)`
      - `SheetsDeleter`: `new SheetsFoodRepository(context, credential).deleteFoodFromList(builtSheetsService, spreadsheetId, name)` — follow `AddFoodToListActivity` pattern for building `sheetsService` and getting `spreadsheetId`
    - Wrap the service call in try/catch: on success → `runOnUiThread(() -> { adapter.removeAt(position); FoodListCache.save(this, adapter.getFoods()); Toast.makeText(...) })`; on failure (Sheets/publish) → success toast still shown, warning logged
  - Attach `new ItemTouchHelper(callback).attachToRecyclerView(recyclerView)` in `onCreate()`

**Checkpoint**: US2 complete — swipe left + confirm modal deletes food item locally, from Sheets, and publishes notification. Failures are silent.

---

## Phase 5: User Story 3 — Silent Failure (Priority: P2)

**Goal**: Verify that Sheets or Pub/Sub failures after local deletion do not surface to the user.

**Independent Test**: Force a Sheets failure (disconnect network after local delete begins). Confirm item is removed from the list, success toast is shown, and the error is only visible in Logcat as a warning.

### Implementation for User Story 3

> US3 is already implemented by the try/catch structure in T014's `performDelete()`. This phase verifies the behavior is correct and wires the error-handling tests.

- [x] T015 [US3] Verify silent failure in `ManageFoodListActivity.performDelete()` (code review of T014):
  - Confirm the `try/catch(Exception e)` around `syncService.deleteFoodItem()` catches Sheets exceptions and still calls `runOnUiThread` to show success toast and remove the item from the adapter
  - Confirm `Log.w(TAG, "performDelete: delete failed (silent)", e)` is present in the catch block
  - No code changes expected — this is a verification task to confirm T014 implemented the pattern correctly

**Checkpoint**: US3 complete — all failure paths confirmed silent.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [x] T016 Run all unit tests and confirm pass: `./gradlew test`
- [x] T017 Build and install on emulator: `./gradlew installDebug`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — start immediately
- **Phase 2 (Foundational)**: Depends on Phase 1; T002 before T003
- **Phase 3 (US1 screen)**: Depends on Phase 2 — T004/T005/T006 [P] can run together; T007 depends on T004+T005; T008/T009 after T007
- **Phase 4 (US2 delete)**: T010/T011 (tests) before T012/T013 (implementation); T014 after T012+T013
- **Phase 5 (US3 verify)**: Depends on T014
- **Phase 6 (Polish)**: Depends on all prior phases

### Within Phase 4

1. T010 and T011 in parallel — write tests, verify FAIL (RED)
2. T012 and T013 in parallel — implement to make tests pass (GREEN)
3. T014 — wire delete into ManageFoodListActivity
4. T015 — verify silent failure wiring

T012 and T013 must NOT begin until their corresponding tests (T010/T011) exist and fail.

---

## Implementation Strategy

1. Phase 1: Build check
2. Phase 2: Food model + DAO prerequisites
3. Phase 3: Manage Food List screen (US1 — navigation only, no delete yet)
4. **STOP and VALIDATE US1**: Tap Manage Food List from Dashboard; verify food list shows; Add Food Item works
5. Phase 4: Write tests (RED) → implement service/repo delete → wire into activity (US2)
6. **STOP and VALIDATE US2**: Swipe delete a food item; confirm it's gone from list and Sheets
7. Phase 5: Verify silent failure paths (US3)
8. Phase 6: Full test suite + install

---

## Notes

- `ManageFoodListActivity` loads food list by combining `FoodListDao.getNonRecipeFoods()` + `FoodListDao.getRecipes()` sorted by name — this gives all items with correct `isRecipe` flag without a new DAO query
- `ItemTouchHelper.getSwipeDirs()` returning `0` for recipe items is the correct Android idiom to make specific rows non-swipeable
- `adapter.notifyItemChanged(position)` inside `onSwiped()` is required to animate the item back before the dialog appears — without it the swiped item stays off-screen while the dialog is shown
- `deleteFoodFromList` in `SheetsFoodRepository` duplicates the sheet-ID lookup from `sortFoodListByName` by design — extraction of a shared helper is a future refactor, not needed now
- `FoodListCache.save(this, adapter.getFoods())` after deletion keeps the cache in sync so the main search screen doesn't show the deleted item until the next full refresh
