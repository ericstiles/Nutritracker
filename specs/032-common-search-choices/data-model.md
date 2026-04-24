# Data Model: Common Search Choices

## Entities

### MealSuggestions (new — service layer)

A pure-data service class that returns the hardcoded suggestion list for a given `MealCategory`.

| Field | Type | Description |
|-------|------|-------------|
| SUGGESTIONS_MAP | `Map<MealCategory, List<String>>` | Static, immutable map from meal category to ordered list of food name strings |

**Key operations**:
- `getSuggestionsForCategory(MealCategory) → List<String>` — returns the hardcoded list for the given category; returns empty list if category has no entry.

**No persistence** — entirely in-memory, initialized at class load time.

---

### MealCategory (existing — no changes)

Already defined as an enum in `com.nutritrack.app.model.MealCategory`:
- `BREAKFAST` → "Breakfast"
- `SNACK_1` → "Snack 1"
- `LUNCH` → "Lunch"
- `SNACK_2` → "Snack 2"
- `DINNER` → "Dinner"
- `SNACK_3` → "Snack 3"

---

### Food (existing — no changes)

`com.nutritrack.app.model.Food` — already has `getName()`, `getDefaultServings()`, and all nutrition fields. Used to resolve a suggestion string to a full `Food` object at tap-time.

---

## Suggestion Content (Hardcoded Initial Values)

| Category | Suggestions |
|----------|-------------|
| BREAKFAST | Coffee Creamer, Bacon, Eggs |
| SNACK_1 | Almonds, String Cheese |
| LUNCH | Chicken Breast, Salad |
| SNACK_2 | Almonds, String Cheese |
| DINNER | Salmon, Broccoli, Rice |
| SNACK_3 | Greek Yogurt |

> These are placeholder values. The actual food names must match names as they exist in the user's Google Sheet food list. They can be updated in `MealSuggestions.java` without any structural changes.

---

## UI State Model

| State | Suggestions Visibility | RecyclerView |
|-------|----------------------|--------------|
| Search field empty, meal category known | VISIBLE | VISIBLE (shows full list) |
| Search field non-empty | GONE | VISIBLE (shows filtered results) |
| Meal category unknown (no extra passed) | GONE | VISIBLE |
| No suggestions defined for category | GONE | VISIBLE |
