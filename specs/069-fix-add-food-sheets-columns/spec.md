# Feature Specification: Fix Add Food to List Sheets Column Mapping

**Feature Branch**: `069-fix-add-food-sheets-columns`
**Created**: 2026-06-15
**Status**: Draft
**Input**: User description: "Fix the Add Food to List save flow so it writes the complete nutrition row to the Google Sheets List tab. Currently SheetsFoodRepository.addFoodToList() only writes 9 fields (Name, ServingSize, a hardcoded 0, Measurement, Calories, FatCalories, Protein, Fiber, Carbohydrates) in a column order that does not match the List tab actual layout (Name, Category, ServingSize, Default, Measurement, Calories, FatCalories, Protein, TotalFat, SatFat, NetCarbs, Carbohydrates, Fiber, Sugar, Cholesterol, Sodium, Potassium). As a result, Category, Total Fat, Sat Fat, Net Carbs, Sugar, Cholesterol, Sodium, and Potassium are never written, and several of the fields that ARE written end up in the wrong column. The fix: addFoodToList() should write the full row using the correct column order matching the List tab layout (the same layout already documented in NewFoodListEntry.toRowValues(), and consistent with how parseRow()/Food model and FoodListDao read/store these columns), so every nutrient field entered on the Add Food to List screen is correctly persisted to Google Sheets in the right column. This is a bug fix to existing functionality - high priority, no UI/UX change, purely a correctness fix to data written to Google Sheets when adding a new food list item."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Add a new food with full nutrition data (Priority: P1)

A user fills out the "Add Food to List" form with a food name, category, serving size, measurement unit, and all nutrition fields (calories, protein, total fat, saturated fat, net carbs, carbohydrates, fiber, sugar, cholesterol, sodium, and potassium), then saves it. The new food appears in the remote Google Sheets "List" tab with every entered value stored in its correct, corresponding column.

**Why this priority**: This is the core bug. Today, saving a new food silently drops most of the nutrition data and misplaces the rest, producing a corrupted row in the spreadsheet that misrepresents the food's nutrition when later viewed, synced, or logged against.

**Independent Test**: Add a new food via "Add Food to List" with distinct, non-zero values in every field. Open the "List" tab and verify each value appears under its correct column header, with no values missing, zeroed, or shifted into a neighboring column.

**Acceptance Scenarios**:

1. **Given** the user is on the "Add Food to List" screen, **When** they enter a name, category, serving size, measurement unit, and values for calories, protein, total fat, saturated fat, net carbs, carbohydrates, fiber, sugar, cholesterol, sodium, and potassium, and save, **Then** a new row is appended to the "List" tab where every one of those values appears under the matching column header.
2. **Given** a newly saved food appears correctly in the "List" tab, **When** the app later refreshes its local food list from the spreadsheet, **Then** the food's nutrition values (including category, total fat, saturated fat, net carbs, sugar, cholesterol, sodium, and potassium) match exactly what the user entered.
3. **Given** a newly saved food with full nutrition data, **When** the user logs a meal entry using that food, **Then** the nutrition totals for that entry reflect the correct values for every nutrient (not zero or a misplaced value).

---

### User Story 2 - Add a food leaving optional fields blank (Priority: P2)

A user adds a new food but leaves some optional nutrition fields blank or at zero (e.g., they don't know the sodium or potassium content). The saved row in the "List" tab correctly reflects zero/blank for those fields without affecting any other column's values.

**Why this priority**: Confirms the fix doesn't merely shift the bug — fields intentionally left at zero must still land in the correct column rather than corrupting adjacent columns.

**Independent Test**: Add a new food leaving several nutrient fields at their default (zero) value while giving other fields distinct non-zero values. Verify in the "List" tab that the zero fields appear as zero in their correct columns and the non-zero fields are unaffected and correctly placed.

**Acceptance Scenarios**:

1. **Given** the user leaves optional nutrition fields at their default value of zero, **When** they save the new food, **Then** the "List" tab row shows zero in exactly those columns and correct non-zero values in all other entered columns.

---

### Edge Cases

- What happens when the "List" tab already contains existing rows with the legacy (incomplete/misaligned) column layout from before this fix? Existing rows are not retroactively modified by this feature; only newly added foods are affected.
- What happens if the category field is left blank when adding a new food? The row is still appended with an empty value in the Category column, consistent with how other optional text fields are handled.
- What happens if the spreadsheet append operation fails partway (network error)? Existing error handling and user-facing failure messaging for "Add Food to List" remains unchanged; this fix only changes which values are included in the row and their column positions.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: When a user saves a new food via "Add Food to List", the system MUST append a single row to the "List" tab containing values for all of the following fields, in the same column order used elsewhere in the app for the "List" tab: Name, Category, Serving Size, Default Serving, Measurement, Calories, Fat Calories, Protein, Total Fat, Saturated Fat, Net Carbs, Carbohydrates, Fiber, Sugar, Cholesterol, Sodium, and Potassium.
- **FR-002**: The system MUST compute Fat Calories from the entered Total Fat value (consistent with existing calculation logic) rather than from any other field.
- **FR-003**: The system MUST place the Serving Size value entered by the user into both the "Serving Size" and "Default Serving" columns, consistent with how this duplication is already defined for new food list entries.
- **FR-004**: For any nutrition field left blank or unset by the user, the system MUST write zero to that field's corresponding column, without shifting or omitting any other column's value.
- **FR-005**: The column order used when appending a new food row MUST be consistent with the column order the app uses when reading existing "List" tab rows back into the app (so a newly added food round-trips correctly when the food list is refreshed from the spreadsheet).
- **FR-006**: After this fix, a newly added food's nutrition values (including category, total fat, saturated fat, net carbs, sugar, cholesterol, sodium, and potassium) MUST be available to and correctly reflected in features that consume food list data, such as meal logging totals.
- **FR-007**: This fix MUST NOT change the "Add Food to List" screen's user interface, input fields, validation messages, or save/cancel interaction flow.

### Key Entities

- **Food List Entry ("List" tab row)**: A single food's complete nutrition profile as stored in the spreadsheet — Name, Category, Serving Size, Default Serving, Measurement, Calories, Fat Calories, Protein, Total Fat, Saturated Fat, Net Carbs, Carbohydrates, Fiber, Sugar, Cholesterol, Sodium, Potassium. Each field occupies a fixed column position that must remain consistent between writes (adding a new food) and reads (refreshing the local food list).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of nutrition fields entered when adding a new food (17 fields: name, category, serving size, default serving, measurement, and 12 nutrition values) are present and correctly positioned in the resulting "List" tab row.
- **SC-002**: 0% of values entered when adding a new food are lost, zeroed out, or written to the wrong column.
- **SC-003**: A food added through "Add Food to List" produces meal-logging nutrition totals (e.g., total fat, sodium, potassium) that match the values the user entered, with no manual correction needed afterward.
