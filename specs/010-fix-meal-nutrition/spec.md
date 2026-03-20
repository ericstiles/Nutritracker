# Feature Specification: Meal Detail Nutrition Fix

**Feature Branch**: `010-fix-meal-nutrition`
**Created**: 2026-03-20
**Status**: Draft
**Input**: User description: "Two bugs on the Meal Detail page need to be fixed. Bug 1: The nutrition summary card always shows zero values even when the user has food entries logged for that meal. Bug 2: Each food entry in the meal list does not show per-entry nutrition (calories, protein in grams, fiber in grams). Both bugs are caused by the food list not being reliably loaded when the Meal Detail page opens."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Meal Nutrition Summary Shows Correct Values (Priority: P1)

A user opens the Meal Detail page for a meal that has food entries logged. The nutrition summary card at the top of the page displays accurate non-zero values for calories, fat calories, protein, and fiber — matching the actual entries shown in the list. Previously this card always showed zero regardless of what was logged.

**Why this priority**: The nutrition summary is the primary reason for opening the Meal Detail page. Showing zero actively misleads the user about their nutrition intake. This is the highest severity visible defect.

**Independent Test**: Log one or more food entries under a meal. Open that meal's detail page. Verify the summary card shows non-zero values that match the sum of the entries.

**Acceptance Scenarios**:

1. **Given** the user has food entries logged under Breakfast for today, **When** the user opens the Breakfast meal detail page, **Then** the nutrition summary card shows non-zero calories, fat calories, protein, and fiber values.
2. **Given** the user is on the Meal Detail page, **When** the page finishes loading, **Then** the totals in the summary card exactly match the sum of the individual entries shown in the list.
3. **Given** a meal has no entries, **When** the user opens that meal's detail page, **Then** the nutrition summary card correctly shows zero for all values and an empty-state message is displayed.

---

### User Story 2 - Per-Entry Nutrition Visible in Entry List (Priority: P2)

Each food entry row in the Meal Detail list shows the entry's calories, protein (grams), and fiber (grams) as a secondary line beneath the food name and serving count. Previously this line was invisible — users could see the food name and servings but not the nutritional contribution of each item.

**Why this priority**: Without per-entry nutrition, the list provides no analytical value beyond showing names. The fix uses the same food data load that fixes the summary totals, so both bugs are resolved together.

**Independent Test**: Log a food entry with known nutrition values. Open the meal detail page. Verify each entry row shows a secondary line with calories, protein, and fiber values.

**Acceptance Scenarios**:

1. **Given** a meal entry exists for a food with known nutrition values, **When** the Meal Detail page loads, **Then** each entry row shows a secondary line displaying calories, protein in grams, and fiber in grams for that entry at its logged serving count.
2. **Given** a food item whose nutrition data cannot be determined, **When** the Meal Detail page loads, **Then** the entry is still displayed with its food name and serving count; the nutrition line is simply omitted for that entry only.

---

### Edge Cases

- What if the food list cannot be loaded due to a network error? The page shows the entry list (food names and servings) but the nutrition summary shows an error state and per-entry nutrition lines are omitted. The user sees an error message.
- What if a food's name in the entry no longer matches any item in the current food list? That entry is still shown; nutrition is omitted for that entry only and does not affect others.
- What if the page is re-opened after an edit or delete? The food list should be current and totals should reflect the updated entries.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Meal Detail page MUST display non-zero nutrition totals (calories, fat calories, protein, fiber) when the selected meal has entries with computable nutrition values.
- **FR-002**: The Meal Detail page MUST load current food data from the data source each time the page opens to ensure nutrition values are not stale.
- **FR-003**: Each entry row on the Meal Detail page MUST display the entry's individual nutrition contribution (calories, protein in grams, fiber in grams) as a secondary line when nutrition data is available for that food.
- **FR-004**: The nutrition summary totals MUST equal the sum of per-entry nutrition values with no discrepancy.
- **FR-005**: If food data cannot be loaded, the Meal Detail page MUST still display the entry list (food names and serving counts) and show an appropriate error message.
- **FR-006**: The nutrition data loading behavior on the Meal Detail page MUST be consistent with how the food search screen loads food data — both refresh from the source on each open.

### Key Entities

- **Food Entry**: A logged item under a specific meal for a specific date, identified by food name and serving count.
- **Food**: An item from the master food list carrying per-serving nutrition values (calories, fat calories, protein, fiber).
- **Meal Nutrition Summary**: Aggregated nutrition totals for all entries in a meal, displayed as a card at the top of the Meal Detail page.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: The nutrition summary card shows accurate non-zero values for 100% of meals that have entries with available food data — zero occurrences of the all-zeros display bug.
- **SC-002**: Per-entry nutrition (calories, protein, fiber) is visible on every entry row where food data is available — no entry rows with available nutrition silently omit the secondary line.
- **SC-003**: The totals in the nutrition summary card match the sum of individual entry values with zero discrepancy across all meals tested.
- **SC-004**: The Meal Detail page and the food search screen behave consistently with respect to food data freshness — both reflect current data on each open.

## Assumptions

- The master food list (with per-serving nutrition values) is accessible from the data source and can be fetched on-demand when the Meal Detail page opens.
- The loading indicator already present on the Meal Detail page accounts for the time needed to fetch food data alongside entries.
- The fix is scoped to nutrition data loading only — no changes to navigation, edit, delete, or back behavior.
- Food names stored in logged entries are expected to match names in the master food list; mismatches are handled gracefully by omitting nutrition for that entry.
