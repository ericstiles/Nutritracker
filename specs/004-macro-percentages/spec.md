# Feature Specification: Protein & Fiber Percentage on Daily Total

**Feature Branch**: `004-macro-percentages`
**Created**: 2026-03-18
**Status**: Draft
**Input**: User description: "Display protein and fiber as percentages of total daily calories in the daily totals view. Helps users quickly gauge macronutrient balance at a glance."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - View Protein Percentage of Daily Calories (Priority: P1)

As a user viewing my daily nutrition totals, I want to see what percentage of my total calories comes from protein, so I can quickly assess whether I'm hitting my protein targets without doing mental math.

The daily totals view already shows Protein in grams. This feature adds a percentage display (e.g., "25%") alongside the gram value, calculated as: (protein grams × 4 calories per gram) / total calories × 100.

**Why this priority**: Protein percentage is the most commonly tracked macronutrient ratio for fitness and health goals. It delivers the core value of this feature.

**Independent Test**: Can be fully tested by logging foods with known protein and calorie values, then verifying the displayed percentage matches the expected calculation.

**Acceptance Scenarios**:

1. **Given** my daily totals show 150g protein and 2000 calories, **When** I view the daily totals, **Then** I see protein displayed as "150g (30%)" or equivalent format showing both grams and percentage.
2. **Given** my daily totals show 0 calories (no food logged), **When** I view the daily totals, **Then** the protein percentage shows "0%" or is not displayed (no division-by-zero error).
3. **Given** I add a new food entry, **When** the daily totals refresh, **Then** the protein percentage updates to reflect the new totals.

---

### User Story 2 - View Fiber Percentage of Daily Calories (Priority: P2)

As a user, I want to see what percentage of my total calories comes from fiber, so I can monitor my fiber intake relative to my overall diet.

The daily totals view already shows Fiber in grams. This feature adds a percentage display alongside the gram value, calculated as: (fiber grams × 4 calories per gram) / total calories × 100.

**Why this priority**: Fiber percentage provides similar value to protein percentage but is tracked by fewer users as a primary goal. It uses the same calculation pattern, making it a natural extension.

**Independent Test**: Can be tested by logging foods with known fiber and calorie values, then verifying the displayed percentage matches the expected calculation.

**Acceptance Scenarios**:

1. **Given** my daily totals show 30g fiber and 2000 calories, **When** I view the daily totals, **Then** I see fiber displayed as "30g (6%)" or equivalent format showing both grams and percentage.
2. **Given** my daily totals show 0 calories, **When** I view the daily totals, **Then** the fiber percentage shows "0%" or is not displayed.

---

### Edge Cases

- What happens when total calories are zero but protein or fiber grams are non-zero (data inconsistency)? The percentage displays as 0% to avoid division by zero or misleading values.
- What happens when the calculated percentage exceeds 100% (e.g., due to data entry errors)? The percentage is displayed as-is (e.g., "120%") — the system does not cap or hide unusual values, as they signal a data issue to the user.
- What happens with very small percentages (e.g., 0.3%)? Percentages are rounded to the nearest whole number (displays as "0%" for values under 0.5%).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST display protein as a percentage of total daily calories alongside the existing gram value in the daily totals view.
- **FR-002**: System MUST display fiber as a percentage of total daily calories alongside the existing gram value in the daily totals view.
- **FR-003**: Protein percentage MUST be calculated as: (protein grams × 4) / total calories × 100.
- **FR-004**: Fiber percentage MUST be calculated as: (fiber grams × 4) / total calories × 100.
- **FR-005**: When total calories are zero, percentages MUST display as 0% (no errors or undefined values).
- **FR-006**: Percentages MUST be rounded to the nearest whole number.
- **FR-007**: Percentages MUST update whenever the daily totals refresh (e.g., after adding or editing entries).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can see protein and fiber percentages at a glance without navigating away from the daily totals view.
- **SC-002**: Displayed percentages are mathematically accurate to within 1% of the true value (due to rounding).
- **SC-003**: Percentages update within the same refresh cycle as the gram values — no separate load or delay.
- **SC-004**: Zero-calorie days display 0% for both metrics without errors.

## Assumptions

- Protein and fiber both use the standard 4 calories per gram conversion factor.
- The percentage is displayed inline with the existing gram value (e.g., "150g (30%)"), not in a separate section or screen.
- Only protein and fiber get percentages — fat calories and total calories do not (fat calories are already expressed as calories, and total calories is the denominator).
- The existing daily totals layout has enough space to accommodate the additional percentage text alongside each metric.
