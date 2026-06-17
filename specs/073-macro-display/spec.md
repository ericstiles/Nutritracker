# Feature Specification: Macro Totals Display

**Feature Branch**: `073-macro-display`  
**Created**: 2026-06-16  
**Status**: Draft  
**Input**: Surface macro totals (protein g, carbs g, total fat g) on the Dashboard daily summary and on the MealDetail per-meal view.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Dashboard Daily Macro Summary (Priority: P1)

As a user on the Dashboard, I want to see my daily totals for protein, carbs, and total fat in grams alongside calories, so I can assess whether my macros are on track without opening each meal.

**Why this priority**: The Dashboard is the first screen users see. Adding carbs and total fat completes the daily macro picture already partially shown (calories, protein, fiber). Highest value for the least effort.

**Independent Test**: Navigate to the Dashboard on any date with logged food entries and confirm that protein (g), carbs (g), and total fat (g) all appear with correct summed values.

**Acceptance Scenarios**:

1. **Given** I have food entries logged for the current date, **When** I view the Dashboard, **Then** I see protein, carbs, and total fat each displayed in grams as separate fields.
2. **Given** no food has been logged for the selected date, **When** I view the Dashboard, **Then** protein, carbs, and total fat all show 0g.
3. **Given** I navigate to a past date with logged entries, **When** I view the Dashboard, **Then** the macro totals reflect that date's data, not today's.

---

### User Story 2 - Meal Detail Per-Meal Macro Summary (Priority: P2)

As a user viewing a specific meal (e.g., Breakfast), I want to see the macro totals (protein g, carbs g, total fat g) for that meal as a summary row, so I can see how each meal contributes to my daily macros.

**Why this priority**: The per-meal breakdown helps users make adjustments mid-day. Lower priority than the dashboard since it requires navigating into a meal.

**Independent Test**: Open a meal with at least two food entries and confirm the macro summary row at the bottom correctly sums each entry's protein, carbs, and fat.

**Acceptance Scenarios**:

1. **Given** a meal has two or more food entries, **When** I view the Meal Detail screen, **Then** a summary row shows the sum of protein (g), carbs (g), and total fat (g) across all entries.
2. **Given** a meal has exactly one food entry, **When** I view the Meal Detail screen, **Then** the summary row shows that entry's protein, carbs, and total fat values.
3. **Given** a meal has no entries, **When** I view the Meal Detail screen, **Then** the macro summary is not shown or shows 0g for all fields.

---

### Edge Cases

- What if a food entry has zero or missing values for a macro? → Treat as 0 and continue summing; do not show blank or error.
- What if a serving count multiplier applies? → Display macros after multiplying by serving count (consistent with how calories are shown today).
- What if the user navigates between dates rapidly? → Macro totals must update to match the newly selected date.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Dashboard MUST display daily total protein in grams for the selected date.
- **FR-002**: The Dashboard MUST display daily total carbohydrates in grams for the selected date.
- **FR-003**: The Dashboard MUST display daily total fat in grams for the selected date.
- **FR-004**: All Dashboard macro values MUST update when the user navigates to a different date.
- **FR-005**: All Dashboard macro values MUST show 0g when no food has been logged for the selected date.
- **FR-006**: The Meal Detail screen MUST display a per-meal macro summary showing protein (g), carbs (g), and total fat (g) summed across all entries in that meal.
- **FR-007**: Per-meal macro values MUST reflect serving count multipliers applied to each entry.
- **FR-008**: Macro values MUST be sourced from locally stored data — no network request is required.
- **FR-009**: Macro values MUST display in grams only (no percentage breakdowns for carbs or fat).

### Key Entities

- **Daily Macro Total**: Sum of protein, carbs, and total fat across all food entries for a given date. Derived from existing stored data — no new storage schema needed.
- **Per-Meal Macro Total**: Sum of protein, carbs, and total fat for all food entries within a single meal category. Derived from existing stored data.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: All three macro fields (protein, carbs, fat) are visible on the Dashboard without scrolling on a standard phone in portrait orientation.
- **SC-002**: Dashboard macro totals match the arithmetic sum of individual entry macros for a given date (spot-check verifiable).
- **SC-003**: Per-meal macro summary appears on the Meal Detail screen for every meal with at least one entry.
- **SC-004**: Dashboard macro values update within the same render cycle as calorie totals when the user changes dates — no additional load step.

## Assumptions

- Protein already appears on the Dashboard with a percentage; the percentage display will be retained for protein. Carbs and fat will show grams only.
- "Total fat" refers to fat grams, not fat calories. Fat calories remain a separate existing Dashboard field and are not affected.
- The existing daily totals data structure already carries carbs and total fat — no new aggregation logic is needed, only new UI display bindings.
- Fiber is already displayed on the Dashboard and is out of scope for this feature.
