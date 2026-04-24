# Research: Common Search Choices

## Decision 1: Suggestion Data Source

**Decision**: Hardcoded `MealSuggestions` service class mapping `MealCategory` → `List<String>` food names.

**Rationale**: Confirmed by clarification (Q1). No new storage, no API calls, zero latency. The `MealCategory` enum already covers all needed categories (BREAKFAST, SNACK_1, LUNCH, SNACK_2, DINNER, SNACK_3). Food name strings are resolved at tap-time against the live `FoodRepository` food list.

**Alternatives considered**:
- Frequency-derived from log history — rejected (out of scope per clarification)
- User-configurable in Settings — rejected (out of scope per clarification)

---

## Decision 2: Suggestion Lookup at Tap-Time

**Decision**: When the user taps a suggestion chip, perform a linear scan of `foodRepository.getFoodList()` to find the `Food` object whose `getName()` matches the suggestion string (case-insensitive). If found, call `onFoodSelected(food)`. If not found, silently ignore.

**Rationale**: The food list is already loaded in memory by `MainActivity` when the screen is shown. A linear scan over the in-memory list is O(n) but n is small (hundreds of foods). No additional data structure needed.

**Alternatives considered**:
- Pre-build a name→Food map at load time — over-engineered for the list size; deferred.

---

## Decision 3: Suggestion UI Component

**Decision**: A `HorizontalScrollView` containing a horizontal `LinearLayout` of `Button` views, inserted in `activity_main.xml` between the search `EditText` and the `RecyclerView`. Visibility toggled based on whether the search field is empty.

**Rationale**: `HorizontalScrollView` + `LinearLayout` is the simplest Android pattern for a scrollable row of buttons. No new library dependency. Chips (Material Design) would also work but introduce a dependency on the `com.google.android.material.chip` component — the project already uses Material but keeping it simple with standard Buttons is fine since the existing meal buttons use Button widgets.

**Alternatives considered**:
- `ChipGroup` — cleaner visually but slightly more complex to populate dynamically; deferred.
- Horizontal `RecyclerView` — overkill for a fixed list of ≤6 items.

---

## Decision 4: Suggestion Filtering Against Live Food List

**Decision**: Suggestions are filtered at display time (when search field becomes empty or activity is created) against the current `foodRepository.getFoodList()`. Food items not present in the list are excluded silently (FR-006). This filter runs on the UI thread since it is a fast in-memory pass.

**Rationale**: Ensures stale suggestions do not appear for deleted foods. If the food list is still loading, the suggestions area shows all configured items initially; after the food list loads, `updateFoods()` triggers re-filtering.

---

## Decision 5: Integration Point in MainActivity

**Decision**: Add suggestion logic directly in `MainActivity` (no new Activity or Fragment). `MealSuggestions` is a pure service class injected/accessed statically.

**Rationale**: The food search is a single-screen flow. Introducing a new Fragment solely for suggestions would violate YAGNI. `MainActivity` already owns the search lifecycle; adding suggestion show/hide hooks to the existing `TextWatcher` keeps the integration localized.
