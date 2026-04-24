# Feature Specification: Show Common Choices in Search Bar

**Feature Branch**: `032-common-search-choices`
**Created**: 2026-04-23
**Status**: Draft
**Input**: User description: "Show common choices in search bar to quickly add to meal"

## Clarifications

### Session 2026-04-23

- Q: How are common choices determined — hardcoded per meal category, derived from frequency of past log entries, or user-configurable in Settings? → A: Hardcoded per meal category; lists are fixed in the application.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Quick-Add Common Food at Breakfast (Priority: P1)

A user opens the food search screen for Breakfast. Before typing anything, they see a row of common breakfast items (e.g., "Coffee Creamer", "Bacon"). They tap "Coffee Creamer" and it is immediately added to the Breakfast meal using its default serving size — no typing required.

**Why this priority**: This is the core value of the feature — eliminating repetitive typing for foods the user logs frequently at a specific meal.

**Independent Test**: Can be fully tested by opening the food search screen from a meal context, verifying suggestions appear, tapping one, and confirming the food is added to the correct meal.

**Acceptance Scenarios**:

1. **Given** the user opens food search from the Breakfast meal, **When** the search field is empty, **Then** a set of common breakfast food suggestions is displayed above the search results area.
2. **Given** common suggestions are visible, **When** the user taps a suggestion, **Then** that food is added to Breakfast using its default serving size and the screen closes (or navigates back).
3. **Given** common suggestions are visible, **When** the user begins typing in the search field, **Then** the suggestions area collapses and standard search results appear.
4. **Given** the user was typing and then clears the search field, **When** the field is empty again, **Then** the common suggestions reappear.

---

### User Story 2 - Meal-Context-Aware Suggestions (Priority: P2)

A user who logs Lunch opens the food search screen from the Lunch meal context. The suggestions shown are different from those shown for Breakfast — they reflect common lunch items, not breakfast items.

**Why this priority**: Meal-context awareness makes suggestions genuinely useful rather than generic. Without this, the feature degrades to a static shortcut list that rarely matches the current meal.

**Independent Test**: Can be tested by comparing the suggestions shown when opening food search from different meal categories (Breakfast vs Lunch vs Dinner vs Snack).

**Acceptance Scenarios**:

1. **Given** the user opens food search from a Lunch meal, **When** the search field is empty, **Then** suggestions reflect common lunch foods, distinct from breakfast suggestions.
2. **Given** the user opens food search from a Dinner meal, **When** the search field is empty, **Then** suggestions reflect common dinner foods.
3. **Given** the user opens food search from a Snack meal, **When** the search field is empty, **Then** suggestions reflect common snack foods.

---

### Edge Cases

- What happens when a suggested food item is no longer in the food list (e.g., it was deleted)? The suggestion should be silently excluded from display.
- What if a meal category has no common choices defined? The suggestions area should not appear — search behaves as it does today.
- What if the user taps a suggestion while the food list is still loading? The action should be deferred or an appropriate loading state shown.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The food search screen MUST display a set of pre-configured food suggestions when the search field is empty and a meal context is active.
- **FR-002**: Suggestions MUST be specific to the meal category (Breakfast, Lunch, Dinner, Snack) in which the search was opened.
- **FR-003**: Tapping a suggestion MUST add the corresponding food item to the active meal using its default serving size, identical to selecting the food from search results.
- **FR-004**: The suggestions area MUST collapse and disappear when the user begins typing in the search field.
- **FR-005**: The suggestions area MUST reappear when the user clears the search field back to empty.
- **FR-006**: Suggestions MUST only display food items that exist in the current food list; items not found in the list MUST be excluded silently.
- **FR-007**: The common choices for each meal category MUST be defined as a hardcoded list per meal category (Breakfast, Lunch, Dinner, Snack). These lists are fixed in the application and do not change based on user history or user configuration.

### Key Entities

- **MealSuggestion**: A food item recommended for a specific meal category; references the food by name, carries the meal category it belongs to.
- **MealCategory**: The meal context (Breakfast, Lunch, Dinner, Snack) that determines which suggestions are shown.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can add a common food item to a meal in a single tap from the food search screen, with no typing required.
- **SC-002**: Suggestions appear within 0.5 seconds of the food search screen opening.
- **SC-003**: Suggestions correctly reflect the active meal category 100% of the time.
- **SC-004**: The search experience when typing is identical to the pre-feature behavior — suggestions do not interfere with or delay search results.

## Assumptions

- The food search screen already receives the meal category as context when launched.
- Default serving sizes for suggested foods are already defined in the food list data.
- Common choices are hardcoded per meal category; frequency-derived or user-configurable suggestions are out of scope for this feature.
