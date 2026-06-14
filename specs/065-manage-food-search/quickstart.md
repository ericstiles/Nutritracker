# Quickstart: Search Filter on Manage Food List Screen

**Feature**: 065-manage-food-search
**Date**: 2026-06-13

## Integration Scenarios

These scenarios verify the complete vertical slice from UI interaction through adapter state change.

---

### Scenario 1 — Real-time filter narrows the list

**Setup**: `ManageFoodListActivity` opens with adapter loaded from a food list containing:
- "Banana" (food)
- "Chicken Breast" (food)
- "Banana Bread" (recipe)
- "Apple" (food)

**Steps**:
1. `etSearch` is empty → `adapter.displayedFoods` contains all 4 items
2. User types "ban" → `TextWatcher.afterTextChanged()` fires → `adapter.filter("ban")`
3. `filter()` performs case-insensitive substring match

**Expected**: `displayedFoods` = ["Banana", "Banana Bread"]; `tvEmptySearch` is `GONE`; RecyclerView shows 2 items

---

### Scenario 2 — Clearing the search restores the full list

**Setup**: Continuing from Scenario 1 (filter active with "ban")

**Steps**:
1. User clears `etSearch` → `afterTextChanged("")` → `adapter.filter("")`
2. `filter("")`: `query.trim().isEmpty()` → `displayedFoods = new ArrayList<>(allFoods)`

**Expected**: `displayedFoods` = all 4 items; `tvEmptySearch` is `GONE`; RecyclerView shows 4 items

---

### Scenario 3 — No-match query shows empty state

**Setup**: Same 4-item adapter

**Steps**:
1. User types "xyz" → `adapter.filter("xyz")`
2. No items match → `displayedFoods` is empty; `filter()` returns `true`
3. Activity sets `tvEmptySearch` to `VISIBLE`, `rvFoodList` to `GONE`

**Expected**: RecyclerView hidden; `tvEmptySearch` visible with "No items match your search"

---

### Scenario 4 — Case-insensitive match

**Setup**: Same 4-item adapter

**Steps**:
1. User types "CHICKEN" → `adapter.filter("CHICKEN")`
2. `"chicken breast".toLowerCase().contains("chicken")` → true

**Expected**: `displayedFoods` = ["Chicken Breast"]; `tvEmptySearch` is `GONE`

---

### Scenario 5 — Recipe item appears in results with label, remains non-swipeable

**Setup**: Same 4-item adapter; "Banana Bread" has `isRecipe = true`

**Steps**:
1. User types "banana" → `displayedFoods` = ["Banana", "Banana Bread"]
2. `onBindViewHolder` for "Banana Bread" → `tvRecipeLabel.setVisibility(VISIBLE)`
3. `ItemTouchHelper.getSwipeDirs()` on "Banana Bread" position → `isRecipeAt(pos)` → returns 0

**Expected**: "Banana Bread" appears with "Recipe" label; swipe left has no effect

---

### Scenario 6 — Whitespace-only query treated as empty

**Setup**: Same 4-item adapter

**Steps**:
1. User types "   " (spaces) → `adapter.filter("   ")`
2. `query.trim().isEmpty()` → true → full list restored

**Expected**: `displayedFoods` = all 4 items; `tvEmptySearch` is `GONE`

---

### Scenario 7 — Search state cleared on `onResume`

**Setup**: Filter active ("ban") when user navigates to `AddFoodToListActivity` and presses Back

**Steps**:
1. `onResume()` fires
2. `etSearch.setText("")` → `afterTextChanged("")` fires → `adapter.filter("")`

**Expected**: `etSearch` is empty; full list displayed

---

## Boundary Conditions

| Condition | Expected Behavior |
|-----------|-------------------|
| Food list is empty | Search bar shown; list stays empty; no empty-state message |
| Single item list, query matches | 1 item shown, no empty state |
| Single item list, query no-match | 0 items, empty-state shown |
| Query equals full item name exactly | That item shown |
| Query is one character | Substring match applies |
