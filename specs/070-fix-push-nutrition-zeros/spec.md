# Feature Specification: Fix Push Button Writing Zero Nutrition Values to Sheets

**Feature Branch**: `070-fix-push-nutrition-zeros`
**Created**: 2026-06-15
**Status**: Draft
**Input**: User description: "Fix the Push button on the Dashboard so it writes real, non-zero nutrition values to the daily Google Sheets tab. FoodEntryDao getByDate must read the 12 per-serving nutrition snapshot columns added by V6 migration and populate SheetEntry Total fields per-serving times serving_count. SheetsEntryRepository pushDayToSheets and insertEntry must write those real totals to Sheets columns D through O instead of zeros. Bug fix, TDD required, no UI change."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Push button writes real nutrition totals to the daily Sheet (Priority: P1)

A user has logged several food entries for the current day (each with nutrition values such as calories, protein, fat, carbs, etc. recorded at the time of logging). The user taps the "Push" button on the Dashboard to sync that day's entries to the connected Google Sheet.

**Why this priority**: This is the core, and only, bug being fixed. Without it, the daily Sheets tab is useless for nutrition tracking/analysis — every nutrition column reads zero, even though the underlying data exists. This is a high-priority correctness bug affecting every user who uses the Push feature.

**Independent Test**: Log a food entry with known non-zero nutrition values, tap "Push," then open the corresponding date tab in the connected Google Sheet and confirm every nutrition column (Calories, Fat Calories, Protein, Total Fat, Sat Fat, Carbohydrates, Net Carbs, Fiber, Sugar, Cholesterol, Sodium, Potassium) shows the correct value (per-serving value multiplied by the logged serving count), not zero.

**Acceptance Scenarios**:

1. **Given** a user has logged one food entry today with known non-zero nutrition values and a serving count greater than 1, **When** the user taps "Push" on the Dashboard, **Then** the day's tab in the connected Google Sheet shows a row for that entry where every nutrition column equals the entry's per-serving nutrition value multiplied by the serving count.
2. **Given** a user has logged multiple food entries today across different meal categories, **When** the user taps "Push," **Then** each entry's row in the day's Sheet tab shows correct, independent nutrition totals matching that entry's own values — no entry's nutrition values are mixed up with another's.
3. **Given** a user re-taps "Push" after the day's tab already exists from a previous push, **When** the push completes, **Then** the tab is rebuilt with the same correct, non-zero nutrition totals (no duplication, no reversion to zeros).

---

### Edge Cases

- An entry logged before nutrition snapshot data existed (or with all nutrition values legitimately at zero) pushes a row showing `0` in the nutrition columns — this is correct (zero is a valid value), as opposed to the current bug where *every* row is zero regardless of the entry's actual data.
- A food entry with a serving count that is not a whole number (e.g., 1.5 servings) still produces correctly scaled (per-serving × serving count) nutrition totals.
- An empty day (no logged entries) pushes a tab with header row only — unaffected by this fix.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: When a user taps "Push" on the Dashboard, the system MUST write each logged food entry's nutrition totals (Calories, Fat Calories, Protein, Total Fat, Sat Fat, Carbohydrates, Net Carbs, Fiber, Sugar, Cholesterol, Sodium, Potassium) to the corresponding columns of that entry's row in the day's Google Sheet tab, computed as the entry's per-serving nutrition value multiplied by its logged serving count.
- **FR-002**: The nutrition totals written to the Sheet MUST reflect the nutrition data that was recorded at the time the food entry was logged (its nutrition snapshot), not a default or placeholder value.
- **FR-003**: The system MUST continue to correctly write the food name, serving count, and meal category for each entry, as it does today.
- **FR-004**: The fix MUST apply uniformly to every meal category and to every entry pushed for the day — no entry's nutrition values default to zero unless the entry's own recorded nutrition values are actually zero.
- **FR-005**: Re-pushing the same day MUST continue to behave as it does today (rebuilding the day's tab), but with correct non-zero nutrition totals each time.

### Key Entities

- **Food Entry**: A logged instance of a food eaten on a given day, including the food name, serving count, meal category, and a snapshot of that food's per-serving nutrition values (calories, fat calories, protein, total fat, saturated fat, carbohydrates, net carbs, fiber, sugar, cholesterol, sodium, potassium) at the time it was logged.
- **Daily Sheet Tab**: A per-date tab in the connected Google Sheet containing one row per food entry logged that day, with columns for food name, serving count, meal category, and the 12 nutrition totals.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: After tapping "Push," 100% of food entries with non-zero recorded nutrition values produce non-zero nutrition columns in the day's Google Sheet tab.
- **SC-002**: For any pushed entry, each nutrition column's value in the Sheet equals (per-serving nutrition value × serving count) for that entry, verifiable by manual spot-check against the entry's logged data.
- **SC-003**: Users can rely on the daily Sheet tab as an accurate record of nutrition consumed, with zero manual correction needed after pushing.
