# Feature Specification: Per-Food Default Serving Count

**Feature Branch**: `049-food-default-servings`
**Created**: 2026-06-07
**Status**: Draft
**Input**: User description: "Each food list item should have a configurable default serving count. When a user opens a food item to insert it (e.g., tapping 'Coffee'), the serving count field pre-populates with a user-defined default rather than always starting at 1.0. Users who consistently insert a food with the same non-default serving count currently must tap the stepper multiple times on every insert. The default should be configurable from FoodDetailActivity (similar to how quick pick meal slots are toggled) and persist across app restarts."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Pre-populate Serving Count from Stored Default (Priority: P1)

When a user opens a food item detail screen, the serving count field automatically shows the user's configured default for that food rather than always showing 1.0. The user can still adjust up or down from that pre-populated value before inserting.

**Why this priority**: This is the core friction-reduction benefit. Every daily log of a food with a non-default serving requires multiple stepper taps without this feature.

**Independent Test**: Set a default serving of 8 for "Coffee." Open the food detail screen for Coffee — the serving count shows 8 without any stepper interaction. Insert the entry and confirm it records 8 servings.

**Acceptance Scenarios**:

1. **Given** Coffee has a stored default serving count of 8, **When** the user opens Coffee from the food search, **Then** the serving count field shows 8.
2. **Given** Coffee has a stored default of 8, **When** the user taps minus to adjust down and inserts, **Then** the entry records the adjusted value (not 8).
3. **Given** a food has no configured default, **When** the user opens it, **Then** the serving count shows the food's standard default (typically 1.0).

---

### User Story 2 — Set Default Serving Count from Food Detail Screen (Priority: P2)

From the food detail screen, the user can enter a default serving count in a dedicated "Default Servings" field. The value saves automatically as soon as it is entered — no separate save button is needed. Once stored, every subsequent open of that food pre-populates with the new default.

**Why this priority**: Without this, the pre-population (US1) cannot be configured. However, an admin-set or import-supplied default could substitute, so US1 can deliver value independently.

**Independent Test**: Open "Coffee," enter 8 in the default serving field, save it. Close and reopen Coffee — confirm the default shows 8.

**Acceptance Scenarios**:

1. **Given** the user is on the Coffee detail screen, **When** they enter 8 in the "Default Servings" field, **Then** the default is stored immediately and the field shows 8 on the next open.
2. **Given** a default of 8 is stored, **When** the user changes it to 4, **Then** subsequent opens pre-populate with 4.
3. **Given** the user clears the default field, **Then** subsequent opens fall back to 1.0 (or the food's standard default).

---

### Edge Cases

- What happens if the user opens a food with no configured default? → Falls back to 1.0 (or food's existing standard default serving).
- What if the default serving value is 0 or negative? → Reject the input with a clear error; the minimum valid default is 0.25.
- What if the food list item is deleted and re-imported? → Default serving count is tied to the food list entry; re-import may reset it (acceptable — documented in assumptions).
- What if the user sets a default and then the food's serving unit changes? → The stored count remains; the user may need to re-configure.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: When a user opens a food item, the serving count field MUST pre-populate with the stored default serving count for that food.
- **FR-002**: If no default is configured, the serving count MUST fall back to 1.0 (or the food's standard default if one exists).
- **FR-003**: Users MUST be able to set a default serving count for any food item from a dedicated "Default Servings" field on the food detail screen; the value MUST save automatically when entered (no separate save button).
- **FR-004**: The default serving input MUST accept decimal values with a minimum of 0.25.
- **FR-005**: The stored default MUST persist across app restarts and app updates.
- **FR-006**: Changing the default MUST NOT retroactively alter previously logged food entries.
- **FR-007**: The user MUST be able to clear (remove) a previously set default, reverting the food to the standard fallback.

### Key Entities

- **Food Item**: A food in the user's food list. Each has a name, nutrition data, and optionally a default serving count.
- **Default Serving Count**: A per-food user preference (decimal ≥ 0.25) that controls the pre-populated serving value when the food detail screen opens.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: For foods with a configured default, the serving count field is pre-populated correctly 100% of the time when the food detail screen is opened.
- **SC-002**: Users can set or update a default serving count in under 10 seconds from the food detail screen.
- **SC-003**: The stored default persists correctly across app restarts — verified by setting a default, force-closing the app, reopening, and confirming the value is unchanged.
- **SC-004**: For foods with no configured default, the serving count falls back to 1.0 (or the food's existing standard default) with no error or delay.

## Clarifications

### Session 2026-06-07

- Q: How does the user save a new default serving count? → A: Auto-save — a dedicated "Default Servings" field saves immediately when the value changes; no explicit save button required.

## Assumptions

- Each food has at most one default serving count (not per-meal-slot — that level of granularity is out of scope).
- The default applies regardless of which meal slot the food is being added to.
- The existing food detail screen is the sole configuration entry point (no bulk-edit screen needed for this feature).
- Re-importing a food list from an external source may overwrite the stored default; this is acceptable behavior for the initial release.
