# Feature Specification: Net Carbs Auto-Calculate

**Feature Branch**: `017-net-carbs-auto-calculate`
**Created**: 2026-03-25
**Status**: Backlog
**Input**: User description: "Keep the Net Carbs editable. Update the value to be Carbohydrates minus Fiber anytime either of those two fields are updated."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Net Carbs auto-updates when Carbohydrates or Fiber changes (Priority: P1)

On the Add to Food List page, the Net Carbs field updates automatically to `Carbohydrates - Fiber` whenever either of those fields is modified. The Net Carbs field remains editable so the user can override the calculated value if needed.

**Why this priority**: Net Carbs is a derived value in nutrition. Auto-calculating it reduces data entry effort and prevents arithmetic errors. Keeping it editable preserves flexibility for foods where the label value differs from the formula.

**Independent Test**: Enter a value in Carbohydrates, then enter a value in Fiber, and verify Net Carbs updates to the difference. Then manually edit Net Carbs and verify the override is preserved.

**Acceptance Scenarios**:

1. **Given** the Add to Food List page is open, **When** the user enters `27` in Carbohydrates and `3` in Fiber, **Then** the Net Carbs field automatically shows `24`.
2. **Given** Net Carbs has been auto-calculated, **When** the user changes the Fiber value, **Then** Net Carbs recalculates immediately.
3. **Given** Net Carbs has been auto-calculated, **When** the user manually edits the Net Carbs field, **Then** the override value is preserved and used when saving.
4. **Given** Fiber is greater than Carbohydrates, **When** the auto-calculation runs, **Then** Net Carbs shows `0` (not a negative number).

---

## Implementation Notes

- Attach a `TextWatcher` to both the Carbohydrates and Fiber `EditText` fields.
- On `afterTextChanged`, parse both values and set Net Carbs to `max(0, carbs - fiber)`.
- Guard against re-entrant updates: setting Net Carbs programmatically should not re-trigger the watchers on Carbohydrates/Fiber.
- If either Carbohydrates or Fiber is empty/invalid, leave Net Carbs unchanged rather than clearing it.
