# Feature Specification: TDEE Body Stats Display

**Feature Branch**: `037-tdee-body-stats`  
**Created**: 2026-05-26  
**Status**: Draft  
**Input**: User description: "Calculate the user's Total Daily Energy Expenditure (TDEE) from body stats using the Mifflin-St Jeor formula and display the result as a daily calorie target on the dashboard."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Enter Body Stats to Get a Daily Calorie Target (Priority: P1)

The user opens Settings, fills in their biological sex, age, weight, height, and activity level, and saves. From that point forward the dashboard shows their TDEE as a daily calorie target so they can see how their intake compares.

**Why this priority**: Delivering any calorie target at all immediately transforms the dashboard from "calories consumed" into "calories consumed vs. goal." This is the core value of the feature and is independently useful.

**Independent Test**: Open Settings, enter valid body stats, return to the dashboard, verify a "Daily Target" value is displayed alongside the consumed total.

**Acceptance Scenarios**:

1. **Given** no body stats have been entered, **When** the user opens the dashboard, **Then** no daily calorie target is shown.
2. **Given** the user enters sex=Male, age=35, weight=185 lbs, height=5ft 11in, activity=Moderately Active and saves, **When** the dashboard loads, **Then** it displays a daily calorie target value near 2,800 kcal (correct Mifflin-St Jeor result for these inputs).
3. **Given** body stats are saved, **When** the user reopens the app, **Then** the calorie target persists without re-entry.
4. **Given** body stats are saved, **When** the user updates any stat and saves, **Then** the dashboard immediately reflects the recalculated target.

---

### User Story 2 - Dashboard Shows Consumed vs. Target (Priority: P2)

Once a TDEE target is set, the dashboard displays both the calories consumed today and the daily target so the user can instantly assess their deficit or surplus.

**Why this priority**: Without a visual comparison on the dashboard, the target value is not actionable. This story makes the P1 capability visible and useful.

**Independent Test**: With body stats saved, open the dashboard and verify that the daily calorie target appears alongside (not replacing) the existing consumed-calorie total.

**Acceptance Scenarios**:

1. **Given** body stats are saved and calories have been logged, **When** the dashboard loads, **Then** it shows both the consumed and target values.
2. **Given** no calories logged for the day, **When** the dashboard loads, **Then** consumed shows 0 and the target is still displayed.
3. **Given** body stats are cleared (all fields blanked and saved), **When** the dashboard loads, **Then** the target is hidden and only the consumed value is shown.

---

### Edge Cases

- What if the user enters an implausible value (e.g., weight = 0, age = 200)? — The app must reject inputs outside a reasonable physiological range and show an error message.
- What if height feet is 0 but inches is non-zero? — This is valid (e.g., under 1 foot tall would not be; a combined height of 0 ft 0 in is invalid). The validation must check the combined height, not each field independently.
- What if only some body stats are filled in? — TDEE must not be calculated with partial data; the target remains hidden until all five fields are populated with valid values.
- What happens to the target display in weekly view? — The target is a daily value and must not appear in the weekly summary view.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Settings screen MUST include a "Body Stats" section with five fields: biological sex (Male/Female), age (whole years), weight (pounds), height (feet and inches), and activity level (five-option selector).
- **FR-002**: Body stats MUST persist across app restarts without re-entry.
- **FR-003**: When all five body stats fields are populated with valid values, the app MUST calculate TDEE using the Mifflin-St Jeor BMR formula multiplied by the appropriate activity factor.
- **FR-004**: The dashboard MUST display the calculated TDEE as a "Daily Target" alongside the existing consumed-calorie total when body stats are complete and valid.
- **FR-005**: The daily calorie target MUST be hidden when any required body stat is missing or invalid.
- **FR-006**: The TDEE MUST be recalculated automatically whenever body stats are saved; the dashboard MUST show the updated value without an app restart.
- **FR-007**: Input validation MUST reject: age outside 10–120, weight outside 50–700 lbs, combined height below 3ft 0in or above 8ft 11in. The user MUST receive an inline error for invalid entries.
- **FR-008**: The daily calorie target MUST NOT appear in the weekly summary view.

### Activity Level Options

| Label | Description | Multiplier |
|-------|-------------|-----------|
| Sedentary | Little or no exercise | 1.2 |
| Lightly Active | 1–3 days/week exercise | 1.375 |
| Moderately Active | 3–5 days/week exercise | 1.55 |
| Very Active | 6–7 days/week exercise | 1.725 |
| Extra Active | Hard exercise plus physical job | 1.9 |

### Mifflin-St Jeor BMR Reference

- Male:   (10 × weight_kg) + (6.25 × height_cm) − (5 × age) + 5
- Female: (10 × weight_kg) + (6.25 × height_cm) − (5 × age) − 161
- TDEE = BMR × activity multiplier, rounded to the nearest whole calorie.

### Key Entities

- **Body Stats**: The five user-entered properties required to compute TDEE. Stored as user preferences.
- **TDEE (Daily Target)**: A derived value calculated from body stats. Not stored independently — recalculated from stored stats whenever needed.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user with no prior body stats can enter all five fields and see a daily target on the dashboard in under 2 minutes.
- **SC-002**: The TDEE calculation produces the correct result within ±1 kcal for any valid input combination (verifiable against the Mifflin-St Jeor reference formula).
- **SC-003**: The daily target is visible on the dashboard within 1 second of returning from the Settings save action.
- **SC-004**: Body stats persist across at least 3 app restarts without re-entry.
- **SC-005**: When body stats are absent, no calorie target (including "0 kcal") is shown on the dashboard.

## Assumptions

- Weight is entered in pounds; height in feet and inches. Both are converted to metric internally for the formula.
- TDEE is rounded to the nearest whole calorie for display.
- Body stats are stored in the existing user preferences alongside protein and fiber goals.
- The TDEE display format (label and layout) is an implementation detail, provided both the consumed total and the target are legible at a glance.
- Biological sex is the two-option Male/Female selector as required by the Mifflin-St Jeor formula.
- The feature targets a single-user app; no multi-profile support is in scope.
