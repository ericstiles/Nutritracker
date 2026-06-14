# Data Model: Search Filter on Manage Food List Screen

**Feature**: 065-manage-food-search
**Date**: 2026-06-13

## No Schema Changes

This feature adds no new SQLite tables, columns, SharedPreferences keys, or network calls. Filtering is entirely in-memory.

---

## Modified Classes

### `FoodListManageAdapter` (inner class of `ManageFoodListActivity`) — modified

Add dual-list state and filter method:

```
FoodListManageAdapter
  - List<Food> allFoods      — master list, never mutated after construction
  - List<Food> displayedFoods — currently visible subset (replaces the existing single `foods` list)

  + filter(String query)
      1. trim query
      2. if query.isEmpty(): displayedFoods = new ArrayList<>(allFoods)
      3. else: displayedFoods = items from allFoods where name.toLowerCase().contains(query.toLowerCase())
      4. notifyDataSetChanged()
      5. return displayedFoods.isEmpty() && !query.isEmpty()  → caller uses this to toggle empty state

  All existing methods (isRecipeAt, getItem, removeAt, removeByName, getFoods, getItemCount,
  onBindViewHolder) operate on displayedFoods (unchanged callers, just renamed field)
```

### `ManageFoodListActivity` — modified

Wire the search `EditText` and empty-state `TextView`:

```
ManageFoodListActivity
  - In onCreate(): 
      + bind EditText (@+id/etSearch) and TextView (@+id/tvEmptySearch)
      + add TextWatcher on etSearch: afterTextChanged → boolean empty = adapter.filter(text); toggle visibility
  - In onResume():
      + etSearch.setText("") to clear search state on re-entry
      + adapter.filter("") to restore full list
```

---

## New Classes

### `ManageFoodListAdapterTest` (NEW — JUnit 4 unit test)

```
ManageFoodListAdapterTest
  + filter_returnsAllItemsWhenQueryIsEmpty()
  + filter_returnMatchingItemsCaseInsensitive()
  + filter_returnsEmptyWhenNoMatch()
  + filter_treatsWhitespaceOnlyAsEmpty()
  + filter_preservesRecipeFlag()
```

These tests exercise the filter logic directly on the adapter without Android context.

---

## Layout Changes

### `activity_manage_food_list.xml` — modified

Add above the RecyclerView:
- `EditText` with `android:id="@+id/etSearch"`, hint `@string/search_food_hint`, `inputType="text"`, `singleLine="true"`
- `TextView` with `android:id="@+id/tvEmptySearch"`, text `@string/manage_food_empty_search`, `visibility="gone"` by default

---

## Affected Call Sites

| File | Change |
|------|--------|
| `activity_manage_food_list.xml` | Add `EditText` (search bar) and `TextView` (empty state) |
| `ManageFoodListActivity.java` | Wire `TextWatcher`; clear search in `onResume()`; toggle empty-state visibility |
| `strings.xml` | Add `search_food_hint` and `manage_food_empty_search` |
| `ManageFoodListAdapterTest.java` | NEW — unit tests for `filter()` |
