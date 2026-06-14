# Research: Search Filter on Manage Food List Screen

**Feature**: 065-manage-food-search
**Date**: 2026-06-13

## Decision 1: Filter mechanism — in-memory dual-list in adapter

**Decision**: Maintain two lists in `FoodListManageAdapter`: `allFoods` (master, never mutated) and `displayedFoods` (the currently visible subset). A `filter(String query)` method on the adapter populates `displayedFoods` from `allFoods` based on the query, then calls `notifyDataSetChanged()`. The Activity wires a `TextWatcher` on the `EditText` to call `adapter.filter(text)` on every `afterTextChanged`.

**Rationale**: Standard Android RecyclerView filtering idiom. The adapter is the correct owner of view-state (what is shown); the Activity is the correct owner of event wiring. Keeping `allFoods` immutable means clearing the filter is always O(1) — just copy the master list back to displayed.

**Alternatives considered**:
- `Filterable` interface — requires more boilerplate (`FilterResults`, async path) with no benefit for an in-memory list of this size. Rejected.
- Filter in Activity, swap adapter data — leaks display logic into the Activity. Rejected.

---

## Decision 2: TextWatcher vs. SearchView

**Decision**: Use `EditText` + `TextWatcher`. 

**Rationale**: `SearchView` is designed for action-bar / toolbar contexts and carries more visual weight (collapse behavior, expand animation). The Manage Food List is a plain screen; a simple `EditText` with a hint matches the existing style of the app and is simpler to test. `TextWatcher.afterTextChanged()` fires on every change and is the canonical hook for real-time filtering.

**Alternatives considered**:
- `SearchView` — appropriate for search-as-primary-action UIs (e.g., MainActivity). Rejected here due to complexity mismatch.

---

## Decision 3: Empty-state display — static TextView, visibility toggled

**Decision**: Add a `TextView` with id `@+id/tvEmptySearch` to `activity_manage_food_list.xml` (visible only when `displayedFoods` is empty after a non-empty query). The `RecyclerView` and `tvEmptySearch` share the same space; toggle their visibility in `filter()`.

**Rationale**: Simplest approach — no extra layout inflation, no Fragment swap. The adapter already calls `notifyDataSetChanged()` after filtering; `filter()` simultaneously updates both visibilities.

**Alternatives considered**:
- Show empty state inside the RecyclerView as a special item type — more code, same visual result. Rejected.

---

## Decision 4: Search state not persisted — clear on `onResume`

**Decision**: Clear the `EditText` and reset the adapter filter in `onResume()` so returning to the screen always shows the full list.

**Rationale**: FR-008 explicitly requires no persistence of search state. `onResume` is the correct lifecycle hook — it fires on both forward navigation (first open) and back navigation (returning from AddFoodToListActivity).

---

## Decision 5: Whitespace-only query treated as empty

**Decision**: In `filter(String query)`, trim the query before matching. If `query.trim().isEmpty()`, show all items.

**Rationale**: FR-005 says whitespace-only = empty. Trimming once in `filter()` handles this uniformly.
