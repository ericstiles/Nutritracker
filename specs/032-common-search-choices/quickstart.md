# Quickstart: Common Search Choices — Manual Test Scenarios

## Prerequisites

- App installed and signed in
- Google Sheet food list has at least one food item whose name matches a suggestion (e.g., "Coffee Creamer" exists in the List tab)

---

## Scenario 1: Suggestions appear on Breakfast search open

1. From Dashboard, tap the Breakfast meal chip to open Meal Detail
2. Tap "Add Food" (or equivalent entry point to food search)
3. **Expect**: A horizontal row of suggestion buttons appears above the food list — e.g., "Coffee Creamer", "Bacon", "Eggs"
4. **Expect**: Search field is empty; full food list is visible below suggestions

---

## Scenario 2: Tapping a suggestion adds the food

1. Open food search from Breakfast (see Scenario 1)
2. Tap "Coffee Creamer" suggestion button
3. **Expect**: Navigates to Food Detail screen with "Coffee Creamer" pre-populated
4. Confirm the add
5. **Expect**: Food entry appears in the Breakfast meal for the selected date

---

## Scenario 3: Typing hides suggestions

1. Open food search from Breakfast
2. Verify suggestions are visible
3. Type any character in the search field
4. **Expect**: Suggestions row disappears immediately
5. **Expect**: Search results appear normally

---

## Scenario 4: Clearing search restores suggestions

1. Open food search from Breakfast
2. Type "sal" in the search field (suggestions hidden)
3. Clear the search field completely (tap X or delete all text)
4. **Expect**: Suggestions row reappears
5. **Expect**: Full food list is visible below suggestions

---

## Scenario 5: Meal-context awareness — Dinner shows different suggestions

1. Open food search from the Dinner meal
2. **Expect**: Suggestion buttons show Dinner items (e.g., "Salmon", "Broccoli", "Rice") — NOT Breakfast items
3. Open food search from the Lunch meal
4. **Expect**: Suggestion buttons show Lunch items — distinct from Breakfast and Dinner

---

## Scenario 6: Food not in list is excluded

1. Remove a food that appears in the suggestion list from the Google Sheet (or use a device where that food does not exist)
2. Open food search from that meal
3. **Expect**: The missing food's button does NOT appear in suggestions
4. **Expect**: Other suggestions for that meal still appear normally

---

## Scenario 7: No suggestions for a meal category (if applicable)

1. If Snack 3 has no suggestions configured, open food search from Snack 3
2. **Expect**: No suggestions row appears
3. **Expect**: Food search works normally with no UI change

---

## Scenario 8: No meal context (search opened without meal context)

1. Open food search without a meal category Intent extra
2. **Expect**: No suggestions row appears
3. **Expect**: Search works normally

---

## Scenario 9: Food list still loading — tap suggestion

1. On a fresh open (no cache), open food search from Breakfast immediately
2. Tap a suggestion button before the food list finishes loading
3. **Expect**: Either a loading indicator or graceful no-op; no crash

---

## Scenario 10: Search clears on screen re-open

1. Open food search, type something, navigate away (Back)
2. Re-open food search from the same meal
3. **Expect**: Search field is empty and suggestions are visible (existing `onResume` behavior preserved)
