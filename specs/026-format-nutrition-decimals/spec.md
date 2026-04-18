# Feature Specification: Format Nutrition Values to Max 2 Decimal Places

**Feature Branch**: `026-format-nutrition-decimals`
**Created**: 2026-04-18
**Status**: Draft

## User Scenarios & Testing *(mandatory)*

### User Story 1 — No Long Decimal Strings on Add Food Form (Priority: P1)

A user editing or reviewing a food item in the Add Food form sees clean, readable numeric values (e.g., `0.24` instead of `0.23999999999999`).

**Why this priority**: This is the primary source of the defect. The Add Food form uses raw double-to-string conversion, which produces floating-point artifacts for non-integer values.

**Independent Test**: Open an existing food item for editing in the Add Food screen and verify all numeric fields display at most 2 decimal places.

**Acceptance Scenarios**:

1. **Given** a food item with a serving size stored as `0.23999999`, **When** the user opens it for editing, **Then** the serving size field displays `0.24`
2. **Given** a computed Fat Calories value with a long decimal result, **When** the auto-compute runs, **Then** the displayed value shows at most 2 decimal places
3. **Given** a whole-number value (e.g., `100.0`), **When** displayed in any field, **Then** it shows as `100` with no trailing decimal

---

### User Story 2 — Consistent Formatting Across All Nutrition Views (Priority: P2)

A user navigating between the Dashboard, Meal Detail, and Add Food screens sees nutrition numbers formatted consistently with at most 2 decimal places.

**Why this priority**: Consistency prevents user confusion. Different screens currently use different formatting rules.

**Independent Test**: Navigate to each screen that shows nutrition numbers and confirm no value has more than 2 decimal places.

**Acceptance Scenarios**:

1. **Given** nutrition totals on the Dashboard, **When** the user views daily totals, **Then** all values show at most 2 decimal places
2. **Given** per-entry nutrition in the Meal Detail list, **When** the user views a meal, **Then** each entry's calories, protein, and fiber show at most 2 decimal places
3. **Given** a nutrition value that is a whole number, **When** displayed on any screen, **Then** no unnecessary trailing `.0` is shown

---

### Edge Cases

- What happens when a value is exactly `0`? It should display as `0`, not `0.00`.
- What happens when a value rounds to a whole number at 2 decimal places (e.g., `1.000001`)? It should display as `1`.
- What happens when a value is large with fractional digits (e.g., `1234.567`)? It should display as `1234.57`.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: All nutrition values displayed to the user MUST be capped at a maximum of 2 decimal places.
- **FR-002**: Whole-number values (no fractional part after rounding) MUST display without a decimal point (e.g., `100` not `100.00`).
- **FR-003**: The formatting rule MUST apply consistently across all screens where nutrition values are shown: Dashboard, Meal Detail view, and the Add Food form.
- **FR-004**: The formatting change MUST be display-only; underlying stored data MUST NOT be modified.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: No nutrition value displayed anywhere in the app contains more than 2 digits after the decimal point.
- **SC-002**: Whole-number nutrition values display without a trailing decimal (e.g., `100` not `100.0`).
- **SC-003**: The fix is verified across all three screens (Dashboard, Meal Detail, Add Food form) with no regressions in existing display behavior.

## Assumptions

- The formatting change is display-only; no changes to how values are stored in Google Sheets or cached locally.
- Net carbs auto-compute display in the Add Food form is in scope.
- The existing 1-decimal format used in Dashboard and Meal Detail is upgraded to max-2 (allowing up to 2 decimal places, dropping trailing zeros).
