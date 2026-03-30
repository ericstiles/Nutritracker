# Feature Specification: Net Carbs Auto-Calculate

**Feature Branch**: `017-net-carbs-auto-calculate`
**Created**: 2026-03-29
**Status**: Draft
**Input**: User description: "Keep the Net Carbs editable. Update the value to be Carbohydrates minus Fiber anytime either of those two fields are updated."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Net Carbs auto-updates when Carbohydrates or Fiber changes (Priority: P1)

When the user enters or changes a value in either the Carbohydrates or Fiber field on the Add to Food List page, the Net Carbs field automatically updates to show Carbohydrates minus Fiber. The Net Carbs field remains editable so the user can override the calculated value if needed.

**Why this priority**: Net Carbs is a derived nutritional value (Carbs − Fiber). Auto-calculating it eliminates mental arithmetic and prevents entry errors. Keeping it editable preserves flexibility for foods where the label value differs from the simple formula.

**Independent Test**: Enter 27 in Carbohydrates and 3 in Fiber — verify Net Carbs shows 24 without any additional user action.

**Acceptance Scenarios**:

1. **Given** the Add to Food List page is open, **When** the user enters `27` in Carbohydrates and `3` in Fiber, **Then** the Net Carbs field automatically shows `24`.
2. **Given** Net Carbs has been auto-calculated, **When** the user changes the Fiber value, **Then** Net Carbs recalculates immediately.
3. **Given** Net Carbs has been auto-calculated, **When** the user changes the Carbohydrates value, **Then** Net Carbs recalculates immediately.
4. **Given** Net Carbs has been auto-calculated, **When** the user manually types a different value in Net Carbs, **Then** the user's override is preserved.
5. **Given** Fiber is greater than Carbohydrates, **When** the auto-calculation runs, **Then** Net Carbs shows `0` (not a negative number).
6. **Given** either Carbohydrates or Fiber is empty, **When** the other field changes, **Then** Net Carbs is left unchanged.

---

### Edge Cases

- What if the user clears the Carbohydrates field entirely? Net Carbs is left unchanged until both fields have valid values.
- What if the user enters a decimal value (e.g. 27.5 carbs, 3.2 fiber)? Net Carbs calculates to 24.3.
- What if Fiber exactly equals Carbohydrates? Net Carbs shows `0`.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Net Carbs field MUST update automatically to `Carbohydrates − Fiber` whenever either field changes.
- **FR-002**: The Net Carbs field MUST remain editable so users can override the calculated value.
- **FR-003**: Net Carbs MUST never display a negative value — the floor is `0`.
- **FR-004**: Auto-calculation MUST NOT fire when either Carbohydrates or Fiber is empty or invalid — Net Carbs MUST be left unchanged in that case.
- **FR-005**: A user-entered override of Net Carbs MUST be preserved until the user changes Carbohydrates or Fiber again.

### Assumptions

- Auto-calculation applies only to the Add to Food List page, per the original request scope.
- Decimal values are supported (matching the existing decimal input fields).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user entering Carbohydrates and Fiber values sees Net Carbs update without any additional action — zero extra steps required.
- **SC-002**: Net Carbs auto-calculates correctly for 100% of valid value combinations, including decimals and cases where Fiber ≥ Carbohydrates.
- **SC-003**: No regression in Net Carbs manual editability — users can override the calculated value and have it persist.
- **SC-004**: Test coverage for the auto-calculate logic meets or exceeds 80%.
