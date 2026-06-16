# Feature Specification: Fix Nutrition Display Bugs on Dashboard and Meal Pages

**Feature Branch**: `071-fix-nutrition-display`  
**Created**: 2026-06-15  
**Status**: Draft  
**Input**: User description: "Multiple nutrition display bugs: on the main page calories shows as zero (should be ~284), fat calories shows as 712 (incorrect), fiber shows the saturated fat value (11 instead of 22). On the meal page no nutrition values are shown even though items exist in the list for that day."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Dashboard Shows Correct Calories (Priority: P1)

When a user views the dashboard for a day that has food entries, the calories total must reflect the actual calories of those entries, not zero.

**Why this priority**: Calories is the most fundamental nutrition metric. Showing zero when the user has logged food fundamentally breaks trust in the app and makes the dashboard useless.

**Independent Test**: Add a food entry with known calorie content, open dashboard for that day, verify non-zero calorie total.

**Acceptance Scenarios**:

1. **Given** the food list contains a food with 284 calories per serving, **When** a user adds one serving to the log for today, **Then** the dashboard shows 284 calories (not zero).
2. **Given** multiple entries have been logged for a day, **When** the dashboard loads, **Then** total calories equals the sum of (calories-per-serving × serving-count) for all entries.
3. **Given** no entries exist for a day, **When** the dashboard loads, **Then** calories shows zero.

---

### User Story 2 - Dashboard Shows Correct Fiber (Not Saturated Fat) (Priority: P1)

When a user views the dashboard, the fiber value must show actual fiber content, not the saturated fat value of the food.

**Why this priority**: Displaying saturated fat in place of fiber causes incorrect dietary tracking and could impact health decisions.

**Independent Test**: Add a food entry with known distinct saturated fat (11g) and fiber (22g) values; verify dashboard fiber shows 22, not 11.

**Acceptance Scenarios**:

1. **Given** a food has saturated fat = 11g and fiber = 22g per serving, **When** a user adds one serving and views the dashboard, **Then** the fiber display shows 22g, not 11g.
2. **Given** a food has saturated fat = 11g and fiber = 22g, **When** the dashboard loads, **Then** the saturated fat value (11g) does not appear in the fiber field.

---

### User Story 3 - Dashboard Shows Correct Fat Calories (Priority: P2)

When a user views the dashboard, the fat calories value must correctly reflect the fat calories recorded for the day's entries.

**Why this priority**: Incorrect fat calories can mislead ketogenic or fat-tracking dietary plans, but is secondary to the zero-calories issue.

**Independent Test**: Add a food entry with a known fat calories value; verify dashboard fat calories matches that value.

**Acceptance Scenarios**:

1. **Given** a food has fat calories = 284 per serving, **When** a user adds one serving and views the dashboard, **Then** the fat calories display shows 284, not 712 or any other incorrect value.
2. **Given** multiple entries with known fat calories, **When** viewing the dashboard, **Then** fat calories total equals the sum of all entries' fat calories.

---

### User Story 4 - Meal Page Shows Nutrition Values for Logged Items (Priority: P2)

When a user opens a meal page (e.g., Breakfast) and food items have been logged for that meal on the selected day, nutrition totals and per-item previews must be visible — not blank.

**Why this priority**: A blank meal page when items have been logged makes the meal detail screen non-functional, depriving users of the granular view they navigated there to see.

**Independent Test**: Log one food item to Breakfast, open the Breakfast meal page for that day, verify calorie and protein totals are non-zero.

**Acceptance Scenarios**:

1. **Given** a food item is logged under Breakfast for today, **When** the user opens the Breakfast meal page, **Then** the meal page shows nutrition totals (calories, fat calories, protein, fiber) reflecting that food item.
2. **Given** multiple items are logged under the same meal, **When** the user views that meal page, **Then** the totals reflect the sum of all items in that meal.
3. **Given** a food item is logged with known nutrition snapshot values, **When** the meal page loads, **Then** per-item nutrition previews reflect the snapshot values stored on the entry (not a real-time food-list lookup).
4. **Given** no items are logged for a meal, **When** the user opens that meal page, **Then** the page shows empty state with zero totals.

---

### Edge Cases

- What happens when a food entry has all-zero nutrition snapshot values (e.g., added before V6 migration)? Meal page should show zero for that item — entries are still visible but contribute zero to totals.
- What happens when serving count is zero? Division-by-zero must be guarded; entry should contribute zero to totals.
- What if the food list is empty? Both dashboard and meal page read from the entry snapshot, so an empty food list does not cause blank totals.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The dashboard MUST display the sum of (calories-per-serving × serving-count) for all food entries on the selected date, using the nutrition snapshot stored with each entry.
- **FR-002**: The dashboard MUST display fiber from the fiber snapshot field of each entry, not from any fat-related field (e.g., sat fat).
- **FR-003**: The dashboard MUST display fat calories from the fat-calories snapshot field of each entry, using the value recorded at log time.
- **FR-004**: The meal detail page MUST display nutrition totals (calories, fat calories, protein, fiber) for logged items in the selected meal, computed from the nutrition snapshot stored on each entry — not from a real-time food-list lookup.
- **FR-005**: The meal detail page MUST show per-item nutrition previews using the nutrition snapshot values stored on each entry at log time.
- **FR-006**: When a food entry is added, all 12 nutrition snapshot columns MUST be populated from the selected food's current values so that dashboard totals remain accurate even if the food list is later changed or deleted.
- **FR-007**: Nutrition field mapping MUST be consistent end-to-end: calories → calories, fat calories → fat calories, sat fat → sat fat, fiber → fiber, with no cross-field swapping at any layer (storage, aggregation, or display).

### Key Entities

- **Food Entry**: A logged serving of food for a specific date and meal; carries a 12-column nutrition snapshot (calories, fat calories, protein, total fat, sat fat, carbohydrates, net carbs, fiber, sugar, cholesterol, sodium, potassium) recorded at log time.
- **Daily Totals**: Aggregated nutrition for a day computed by summing (serving-count × per-serving-value) across all entries for that date.
- **Meal Totals**: Daily totals filtered to a single meal category.
- **Food List**: The catalog of foods with per-serving nutrition values used as the source when adding a new entry.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Dashboard calories for any day with logged entries shows a non-zero, accurate total equal to the sum of (calories × serving-count) for all entries (verified to ±0.01).
- **SC-002**: Dashboard fiber value equals the sum of (fiber × serving-count) for all entries, distinct from the sat-fat total (verified with a food where sat fat ≠ fiber).
- **SC-003**: Dashboard fat calories value equals the sum of (fat-calories × serving-count) for all entries (verified to ±0.01).
- **SC-004**: Meal detail page shows non-zero nutrition totals when at least one food entry exists for that meal with non-zero nutrition snapshot values (no food-list lookup required).
- **SC-005**: All four displayed nutrition values (calories, fat calories, protein, fiber) correctly map to their respective stored fields with zero cross-field contamination.

## Clarifications

### Session 2026-06-15

- Q: Should the meal detail page compute nutrition totals from the entry's stored snapshot or from a real-time food-list lookup? → A: Entry snapshot (same approach as the dashboard).
- Q: What is the root cause of calories = 0 / fat-calories = 712 on the dashboard? → A: Code bug in the pull-from-Sheets path — when entries pulled from Sheets have zero nutrition columns (from the buggy push), the fallback food-list lookup fails to populate `calories` correctly, leaving it at 0 while `fat_calories` (stored as `totalFat × 9`) is non-zero.

## Assumptions

- The calories = 0 / fat-calories = 712 bug originates in the pull-from-Sheets path: when Sheets entries carry zeros (written by a prior buggy push), the fallback food-list lookup does not correctly populate `calories` in the entry snapshot, while `fat_calories` (computed as `totalFat × 9`) is non-zero.
- The fiber = satFat bug is a field-mapping error somewhere in the data-flow between storage, aggregation, and display.
- No schema changes are needed; the V6 migration column names are authoritative.
- "Fat calories" means calories derived from fat as stored in the `fat_calories` nutrition snapshot column.
