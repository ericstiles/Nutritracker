# Feature Specification: Fix Food Insert — Populate Default Column

**Feature Branch**: `025-fix-food-default-col`  
**Created**: 2026-04-14  
**Status**: Draft  
**Input**: User description: "Fix a bug that creates a new food in the food list. I updated the food list to add a new column titled 'Default' and is column D. The food insert needs to handle this. For now just use the Serving value entered as the Default column value as well."

## Clarifications

### Session 2026-04-14

- Q: Does the edit/update flow for an existing food item also need to write the Default column value, or is this fix scoped only to the new-food insert path? → A: Insert + edit — both creating and editing a food must write/update the Default column.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Add New Food with Default Column Populated (Priority: P1)

When a user adds a new food item to the food list, the new "Default" column (column D) is automatically populated with the same value as the Serving field the user entered.

**Why this priority**: Core fix — without this, newly created foods are missing a required column value, which breaks the food list data integrity.

**Independent Test**: Add a new food item through the add-food form and verify that the resulting row in the food list has column D filled with the same value as the Serving field.

**Acceptance Scenarios**:

1. **Given** the user is on the add-food screen, **When** the user enters a Serving value and submits the form, **Then** the new row written to the food list has column D (Default) set to the same value as the Serving field.
2. **Given** a food is successfully created, **When** the food list is viewed, **Then** the new food's Default column is not blank.
3. **Given** the user enters a Serving value of "100g", **When** the food is saved, **Then** the Default column for that food also contains "100g".

---

### User Story 2 - Edit Existing Food Updates Default Column (Priority: P2)

When a user edits an existing food item and changes the Serving value, the Default column (column D) is updated to match the new Serving value.

**Why this priority**: Keeps data consistent for edited foods; lower priority than insert fix but required for full column integrity.

**Independent Test**: Edit an existing food item, change the Serving value, save, and verify column D reflects the new Serving value.

**Acceptance Scenarios**:

1. **Given** an existing food item, **When** the user edits the Serving value and saves, **Then** the Default column for that food is updated to match the new Serving value.
2. **Given** an existing food with a blank Default column (created before this fix), **When** the user edits and saves the food, **Then** the Default column is written with the current Serving value.

---

### Edge Cases

- What happens when the Serving field is left empty or blank? The Default column should also be written as blank (matching the Serving value).
- What happens when the food creation request fails mid-write? No partial row should be persisted; the existing error-handling behavior should remain unchanged.
- What happens when a food edit fails? The Default column should not be partially updated; existing error-handling behavior is unchanged.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: When a new food is inserted into the food list, the system MUST write a value to the Default column (column D).
- **FR-002**: When an existing food is edited and saved, the system MUST update the Default column (column D) to match the current Serving value.
- **FR-003**: The value written to the Default column MUST equal the value entered in the Serving field for that food item, for both insert and edit operations.
- **FR-004**: The fix MUST NOT alter the values written to any other existing columns (A, B, C, or beyond D).
- **FR-005**: The fix MUST NOT change the existing behavior of the add-food or edit-food flows in any other way (validation, error handling, navigation, etc.).

### Key Entities

- **Food Item**: A row in the food list spreadsheet representing a named food with nutritional data. Columns include Name, nutritional fields, Serving, and the newly added Default (column D).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of newly created food items have a value in the Default column equal to the entered Serving value.
- **SC-002**: 100% of edited food items have the Default column updated to match the saved Serving value.
- **SC-003**: No regression in existing food creation or editing behavior — all previously passing scenarios continue to pass.
- **SC-004**: The food list data for foods that are not created or edited is not affected.
