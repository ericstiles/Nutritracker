# Feature Specification: Food Default Serving Value

**Feature Branch**: `029-food-default-serving`
**Created**: 2026-04-19
**Status**: Draft

## Clarifications

### Session 2026-04-19

- Q: Should users be able to update the default serving for an existing food, or is this limited to setting a default only when first adding a new food? → A: New foods only — editing existing foods' defaults is out of scope.

## Background

The food list already stores a Default serving quantity per food item (col D in the Google Sheet). This feature makes that default value useful in two places: pre-filling the serving quantity stepper when a user adds a food from a meal chip, and capturing a default value when adding a new food to the list.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Pre-fill Serving Quantity from Food Default (Priority: P1)

When a user taps a meal chip (e.g. Breakfast), searches for a food, and selects it, the serving quantity shown between the +/− stepper buttons is automatically set to that food's stored default value instead of always starting at 1.0.

**Why this priority**: This is the primary user-facing benefit. Users with regular foods (e.g. "2 eggs every morning") no longer need to adjust the quantity on every entry — the default fills it in automatically.

**Independent Test**: Can be fully tested by selecting a food that has a default value set in the sheet and verifying the stepper shows the correct pre-filled amount before the user touches it.

**Acceptance Scenarios**:

1. **Given** a food item with a stored default value of 2.0, **When** the user selects that food from the meal chip add-food flow, **Then** the serving quantity stepper displays 2.0.
2. **Given** a food item with no stored default value, **When** the user selects that food from the meal chip add-food flow, **Then** the serving quantity stepper displays 1.0 as the fallback.
3. **Given** the serving quantity has been pre-filled, **When** the user taps + or −, **Then** the stepper adjusts from the pre-filled value (not from 1.0).

---

### User Story 2 - Enter Default Serving When Adding a New Food (Priority: P2)

When a user adds a new food item to the food list via the Add Food form, they can enter a default serving quantity that is saved alongside the food's nutrition data.

**Why this priority**: Without this, newly added foods will always show the fallback value (1.0) in the stepper, defeating the purpose of the default column. This story enables the default column to stay populated for all foods going forward.

**Independent Test**: Can be fully tested by adding a new food with a default value, then selecting that food from a meal chip and verifying the stepper pre-fills correctly.

**Acceptance Scenarios**:

1. **Given** the Add Food form, **When** the user enters a value in the Default Serving field and saves, **Then** the food is saved with that default value in the food list.
2. **Given** the Add Food form, **When** the user leaves the Default Serving field blank and saves, **Then** the food is saved with no default value (the field is optional).
3. **Given** a food was added with a default value, **When** the user later selects that food from a meal chip, **Then** the stepper pre-fills with the saved default.

---

### Edge Cases

- Foods added before this feature was built have no default value — the stepper must fall back to 1.0 gracefully.
- The default serving field accepts decimal values (e.g. 0.5, 1.5, 2.0) consistent with other serving-size fields.
- If the default value stored in the sheet is 0 or negative, the system should treat it as absent and use 1.0 as the fallback.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: When a user selects a food item in the add-food flow (from a meal chip), the serving quantity field MUST be pre-filled with that food's default value from the food list.
- **FR-002**: If a food item has no default value (empty, absent, zero, or negative), the serving quantity field MUST fall back to 1.0.
- **FR-003**: The Add Food to List form MUST include an optional "Default Serving" input field.
- **FR-004**: When a new food is saved, the default serving value entered by the user MUST be persisted to the food list.
- **FR-005**: The Default Serving field MUST accept decimal values and MUST be optional — leaving it blank must not prevent saving.
- **FR-006**: All existing add-food functionality (nutrition fields, save, cancel) MUST remain fully operational after this change.

### Key Entities

- **Food Item**: Represents a food in the food list. Includes a `defaultServing` attribute (numeric, optional) indicating the user's typical serving quantity for that food.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: For any food with a stored default value, the serving quantity field shows the correct pre-filled value on 100% of selections — no manual adjustment needed for a first entry at the default quantity.
- **SC-002**: Users can add a new food with a default serving value in a single form submission with zero additional steps beyond filling in the field.
- **SC-003**: No regression in existing add-food, search, or entry-save behavior after this change.
- **SC-004**: Foods without a default value continue to work correctly with a 1.0 fallback — zero error states introduced for legacy foods.

## Assumptions

- The `FoodItem` model may already carry a `defaultServing` (or equivalent) field populated from col D. Implementation should verify and reuse that field before adding new ones.
- The add-food flow from a meal chip passes the selected food object through to the serving quantity screen — the default value only needs to be read from the food object already in memory.
- The Default Serving field in the Add Food form is positioned near the Serving Size field for logical grouping.
- No changes are needed to food list cache loading logic — col D is already fetched as part of the food list; the field just needs to be mapped into the model if not already present.
- Editing the default serving of an existing food is explicitly out of scope. The default can only be set at the time a new food is added to the list.
