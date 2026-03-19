# Feature Specification: Meal Detail View

**Feature Branch**: `009-meal-detail-view`
**Created**: 2026-03-19
**Status**: Draft
**Input**: User description: "The buttons on the Today's Nutrition page for the 2x3 grid Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3 should navigate to a new page very similar to the edit entries page but only showing data for that meal chosen. The new page should show meal totals similar to the Today's Nutrition page totals display."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Navigate to Meal Detail from Dashboard (Priority: P1)

A user on the Today's Nutrition page taps one of the six meal chips (Breakfast, Snack 1, Lunch, Snack 2, Dinner, or Snack 3) and is taken to a new Meal Detail page. The page title clearly identifies the selected meal. The page lists only the food entries logged under that meal for the selected date and displays nutrition totals specific to that meal.

**Why this priority**: This is the core navigation behavior. Without it, no other story is accessible. Delivers immediate value by giving users a focused per-meal view.

**Independent Test**: Can be fully tested by tapping any meal chip on the dashboard and verifying the resulting page title, entry list, and totals match the selected meal.

**Acceptance Scenarios**:

1. **Given** the user is on the Today's Nutrition page with entries logged for today, **When** the user taps the "Breakfast" chip, **Then** the Meal Detail page opens titled "Breakfast", listing only Breakfast entries for the selected date.
2. **Given** the user is on the Today's Nutrition page, **When** the user taps the "Dinner" chip, **Then** the Meal Detail page opens titled "Dinner", listing only Dinner entries.
3. **Given** a meal has no entries for the selected date, **When** the user taps that meal chip, **Then** the Meal Detail page opens and shows an empty state message indicating no entries exist for that meal.
4. **Given** the user is on the Meal Detail page, **When** the user presses back or cancel, **Then** the user returns to the Today's Nutrition page.

---

### User Story 2 - View Meal Nutrition Totals (Priority: P2)

On the Meal Detail page, a nutrition summary card shows the total calories, fat calories, protein, and fiber for only the entries in that meal. This mirrors the look and layout of the summary card on Today's Nutrition, giving the user a consistent visual experience and insight into the nutritional contribution of a single meal.

**Why this priority**: Totals are the primary analytical value of the page. Without them, the page is only a filtered list with no added insight beyond Edit Entries.

**Independent Test**: Can be tested by logging known entries to a specific meal and verifying the totals card reflects only the nutrition of those entries.

**Acceptance Scenarios**:

1. **Given** the Meal Detail page is open with entries for that meal, **When** the page loads, **Then** a nutrition summary shows total Calories, Fat Calories, Protein (grams with % of daily goal), and Fiber (grams with % of daily goal) computed from those meal entries only.
2. **Given** the meal has no entries, **When** the page loads, **Then** the nutrition summary shows all values as zero.
3. **Given** the user edits or deletes an entry on the Meal Detail page, **When** the change is saved, **Then** the meal totals refresh to reflect the updated entries.

---

### User Story 3 - Edit and Delete Meal Entries (Priority: P3)

From the Meal Detail page, the user can edit or delete individual food entries within that meal using the same interactions available on the Edit Entries page — tap the edit button to modify an entry, or swipe to delete. Changes are reflected immediately in the meal totals.

**Why this priority**: Editing and deleting add completeness but are secondary to the core read-only viewing use case.

**Independent Test**: Can be tested by editing or swiping to delete a specific entry on the Meal Detail page and confirming the entry list and totals update accordingly.

**Acceptance Scenarios**:

1. **Given** the Meal Detail page shows entries, **When** the user swipes left on an entry, **Then** the entry is removed from the list and the meal totals update.
2. **Given** the Meal Detail page shows entries, **When** the user taps the edit icon on an entry, **Then** the Edit Entry screen opens pre-populated with that entry's details.
3. **Given** the user saves changes on the Edit Entry screen and returns, **Then** the updated entry appears in the Meal Detail list and totals reflect the change.

---

### Edge Cases

- What happens when the selected date changes after navigating back to the dashboard? The Meal Detail page always reflects data for the date that was active when the meal chip was tapped; it does not update in the background.
- How does the page handle a meal with a large number of entries? The entry list must be fully scrollable regardless of entry count.
- What if data is still loading when the page opens? A loading indicator appears in the totals area while data is being fetched, consistent with the dashboard loading behavior.
- What if nutrition values for a food item cannot be computed? The entry is still displayed in the list; totals reflect only entries with available nutrition data.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST navigate to a Meal Detail page when the user taps any of the six meal chips on the Today's Nutrition dashboard.
- **FR-002**: The Meal Detail page MUST display the selected meal name as its page title.
- **FR-003**: The Meal Detail page MUST show only food entries belonging to the selected meal for the date that was active on the dashboard when the chip was tapped.
- **FR-004**: The Meal Detail page MUST include a nutrition summary showing total Calories, Fat Calories, Protein (grams and % of daily goal), and Fiber (grams and % of daily goal) calculated from the displayed meal entries only.
- **FR-005**: The Meal Detail page MUST display a loading indicator in the nutrition summary while data is being fetched.
- **FR-006**: The Meal Detail page MUST show an empty state message when no entries exist for the selected meal on the selected date.
- **FR-007**: The user MUST be able to delete an entry from the Meal Detail page using a swipe gesture.
- **FR-008**: The user MUST be able to open the Edit Entry screen from the Meal Detail page by tapping the edit button on any entry.
- **FR-009**: The meal nutrition totals MUST update automatically after any entry is edited or deleted without requiring a manual page refresh.
- **FR-010**: The user MUST be able to return to the Today's Nutrition page from the Meal Detail page via the back button or a cancel/back control.

### Key Entities

- **Meal**: A named category (Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3) that groups food entries within a single day.
- **Meal Entry**: A food item logged under a specific meal for a specific date, carrying the food name, serving count, and per-serving nutrition values.
- **Meal Totals**: The aggregated nutritional values (calories, fat calories, protein, fiber) computed from all entries within a single meal on a given date.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can tap a meal chip and view that meal's entries and totals within 3 seconds on a typical network connection.
- **SC-002**: Meal totals displayed on the Meal Detail page exactly match the sum of the individual entry nutrition values with no discrepancy.
- **SC-003**: All six meal chips successfully navigate to their respective Meal Detail pages showing only that meal's entries.
- **SC-004**: Entry edits and deletions made on the Meal Detail page are reflected in the meal totals without requiring a manual refresh.
- **SC-005**: The Meal Detail page nutrition summary is visually consistent with the Today's Nutrition page nutrition card in layout and labeling.

## Assumptions

- Nutrition values (calories, fat calories, protein, fiber) per food item and serving are accessible from the existing data source and can be aggregated at the meal level.
- The user's configured daily protein and fiber goals (used for % of goal display) are the same goals already in use on the dashboard; no new goal settings are required.
- The Meal Detail page is view/edit only — adding new food entries to a meal is out of scope (the existing chip-to-food-search flow remains the path for adding entries).
- The selected date is passed from the dashboard to the Meal Detail page; the Meal Detail page does not include its own date navigation controls.
