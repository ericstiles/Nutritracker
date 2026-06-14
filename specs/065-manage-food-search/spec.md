# Feature Specification: Search Filter on Manage Food List Screen

**Feature Branch**: `065-manage-food-search`
**Created**: 2026-06-13
**Status**: Draft
**Input**: User description: "Add a search bar to the Manage Food List screen so the user can filter the displayed food items by name. As the user types, the list updates in real time to show only items whose names contain the search text (case-insensitive). Clearing the search restores the full list."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Real-Time Name Filter (Priority: P1)

The user opens the Manage Food List screen and sees a search bar at the top. As they type a name or partial name, the list below narrows instantly to show only food items whose names contain the typed text. Deleting characters or clearing the field restores the full list.

**Why this priority**: This is the core feature — without real-time filtering, the search bar provides no value.

**Independent Test**: Open Manage Food List with several food items loaded. Type a partial name (e.g., "ban") and confirm only matching items appear. Clear the field and confirm all items return.

**Acceptance Scenarios**:

1. **Given** the Manage Food List screen is open with a full food list, **When** the user types "ban" in the search bar, **Then** only items whose names contain "ban" (case-insensitive) are displayed.
2. **Given** the user has typed a search term and the list is filtered, **When** the user clears the search bar, **Then** the full food list is restored.
3. **Given** the user types a term that matches no food items, **When** the list updates, **Then** an empty state message is shown (e.g., "No items match your search").
4. **Given** the search bar is empty, **When** the screen opens, **Then** all food items are shown (same as before this feature).

---

### User Story 2 - Case-Insensitive Matching (Priority: P2)

Searches match regardless of capitalization. Typing "BANANA", "banana", or "Banana" all return the same results.

**Why this priority**: Without case-insensitive matching, users must remember exact capitalization, making the search error-prone.

**Independent Test**: Type a food name in all caps and confirm it matches the same items as typing it in lowercase.

**Acceptance Scenarios**:

1. **Given** a food item named "Banana" exists, **When** the user types "BANANA", **Then** "Banana" appears in the filtered list.
2. **Given** a food item named "Chicken Breast" exists, **When** the user types "chicken", **Then** "Chicken Breast" appears in the filtered list.

---

### Edge Cases

- What happens when the food list is empty? → Search bar is shown but list remains empty; no error displayed.
- What happens when the user types and then navigates away and returns? → Search bar is cleared and full list is restored on re-entry (no persistence of search state between visits).
- Do recipe items appear in search results? → Yes; recipe items appear in filtered results with the same "Recipe" label as in the unfiltered list, but remain non-swipeable.
- What if the search term contains only spaces? → Treat as empty search — show full list.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Manage Food List screen MUST display a search input field above the food item list.
- **FR-002**: As the user types in the search field, the displayed list MUST update in real time to show only food items whose names contain the entered text.
- **FR-003**: Matching MUST be case-insensitive (e.g., "banana" matches "Banana" and "BANANA").
- **FR-004**: Matching MUST use substring matching — an item is shown if its name contains the search term anywhere (not just at the start).
- **FR-005**: When the search field is empty or contains only whitespace, the full food list MUST be shown.
- **FR-006**: When no items match the search term, an empty-state message MUST be shown to indicate no results were found.
- **FR-007**: Recipe items MUST appear in filtered results with their "Recipe" label visible; they MUST remain non-swipeable (same behavior as the unfiltered list).
- **FR-008**: The search state MUST NOT persist between screen visits — returning to the screen shows the full unfiltered list with an empty search bar.

### Key Entities

- **Search Term**: The text entered by the user; used for real-time substring matching against food item names.
- **Filtered Food List**: The subset of all food items whose names match the current search term; replaces the full list while a search term is active.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can locate a specific food item by typing 3 or fewer characters in 95% of cases with a typical food list (50+ items).
- **SC-002**: The filtered list updates within 100 milliseconds of each keystroke, appearing instantaneous to the user.
- **SC-003**: Clearing the search field restores the full list in a single action (one tap on the clear button or backspace to empty).
- **SC-004**: Users can find any food item by name without scrolling the full list.

## Assumptions

- The search filters the in-memory food list already loaded on screen — no additional network or database calls are made during filtering.
- The search bar appears above the food item list (exact placement relative to the "Add Food Item" button decided at implementation time).
- No search history or autocomplete suggestions are required for this feature.
- The empty-state message is a simple text label (e.g., "No items match your search") with no illustration.
