# Feature Specification: Nutrition Tracker

**Feature Branch**: `001-nutrition-tracker`
**Created**: 2026-03-12
**Status**: Draft
**Input**: User description: "Android nutrition tracking app that allows users to search for foods from a known list, select a food, choose the amount based on known serving sizes, view updated nutrition values, categorize the entry as breakfast/snack 1/lunch/snack 2/dinner/snack 3, and insert it to today's date in a user-owned Google Sheet."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Search and Select a Food (Priority: P1)

A user opens the app and wants to find a food they just ate. They type part of the food name into a search field and see a filtered list of matching foods from the known food list. They tap the food they want to select it.

**Why this priority**: Without the ability to find and select a food, no other feature works. This is the entry point for all user interactions.

**Independent Test**: Can be fully tested by typing a search term, seeing filtered results, and tapping a food item. Delivers value by confirming the food database is accessible and searchable.

**Acceptance Scenarios**:

1. **Given** the user is on the main screen, **When** they type "ban" into the search field, **Then** they see a filtered list showing foods containing "ban" (e.g., "Banana", "Bran Flakes") **And** as they continue typing, the list updates in real-time to show only foods that match the current search term.
2. **Given** the user sees search results, **When** they tap "Banana", **Then** the app displays the food detail view for Banana with its default serving size and nutrition values.
3. **Given** the user has not typed anything, **When** the search field is empty, **Then** nothing is displayed.
4. **Given** the user types a search term, **When** no foods match the search, **Then** the app displays a "No foods found" message.
5. **Given** the user types a search term, **When** multiple foods match the search, **Then** the app displays a list of foods matching the search term **And** the user can tap on any of them to select it or scroll down to highlight the food they want to select.

---

### User Story 2 - Adjust Serving Size and View Nutrition (Priority: P2)

After selecting a food, the user adjusts the amount they consumed based on the food's known serving size. As they change the amount, the nutrition values update in real time to reflect the adjusted quantity.

**Why this priority**: Accurate portion tracking is the core value proposition. Without it, nutrition data would be meaningless.

**Independent Test**: Can be tested by selecting a food, changing the serving multiplier, and verifying that displayed nutrition values recalculate correctly.

**Acceptance Scenarios**:

1. **Given** the user has selected "Banana" with a default serving of 1 medium (118g), **When** the food detail view loads, **Then** the app shows nutrition values for 1 serving: calories, protein, carbs, fat, fiber, and sugar.
2. **Given** the user is viewing nutrition for 1 serving of Banana, **When** they change the amount to 2 servings, **Then** all nutrition values double accordingly.
3. **Given** the user is viewing nutrition for a food, **When** they change the amount to 0.5 servings, **Then** all nutrition values are halved accordingly.
4. **Given** the user is viewing nutrition for a food, **When** the serving amount changes, **Then** the nutrition values update immediately without requiring a separate action.

---

### User Story 3 - Categorize and Insert Entry to Google Sheet (Priority: P3)

After reviewing the nutrition values for their chosen food and serving size, the user selects which meal this entry belongs to (breakfast, snack 1, lunch, snack 2, dinner, or snack 3). They press an "Insert" button to log the entry, which gets added to today's date in their Google Sheet.

**Why this priority**: This is the persistence and tracking layer. It depends on US1 (food selection) and US2 (serving/nutrition) being functional first, but completes the full user workflow.

**Independent Test**: Can be tested by selecting a food, choosing a meal category, pressing Insert, and verifying the entry appears in the correct location in the Google Sheet for today's date.

**Acceptance Scenarios**:

1. **Given** the user has selected a food and serving size, **When** the entry form is displayed, **Then** the user sees meal category options: Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3.
2. **Given** the user has selected "Lunch" as the meal category, **When** they press the "Insert" button, **Then** the entry (food name, serving size, nutrition values, meal category) is added to the Google Sheet under today's date.
3. **Given** the user has already logged entries for today, **When** they insert a new entry, **Then** the new entry is appended without overwriting existing entries for the same date.
4. **Given** the user presses "Insert", **When** the entry is successfully saved, **Then** the app displays a confirmation message and resets to the search screen for the next entry.
5. **Given** the user presses "Insert", **When** the Google Sheet is unreachable (no network), **Then** the app displays an error message and retains the entry so the user can retry.

---

### User Story 4 - Google Account Authentication (Priority: P4)

When the user first opens the app, they connect their Google account so the app can read from and write to their designated Google Sheet. This connection persists across app sessions.

**Why this priority**: Required for US3 to work, but is a one-time setup step rather than part of the core daily workflow.

**Independent Test**: Can be tested by launching the app, signing in with a Google account, and verifying the app can access the designated Google Sheet.

**Acceptance Scenarios**:

1. **Given** the user opens the app for the first time, **When** the app detects no Google account is connected, **Then** the app prompts the user to sign in with their Google account.
2. **Given** the user has signed in previously, **When** they reopen the app, **Then** the app uses the stored credentials without requiring re-authentication.
3. **Given** the user is signed in, **When** the app attempts to access the Google Sheet, **Then** it has read and write permissions to the designated sheet.

---

### Edge Cases

- What happens when the user's Google authentication token expires mid-session? The app MUST prompt the user to re-authenticate without losing any unsaved entry data.
- What happens when two entries are inserted at the same time (e.g., rapid double-tap on Insert)? The app MUST prevent duplicate entries by disabling the Insert button after the first tap until the operation completes.
- What happens when the Google Sheet structure is unexpected (missing columns, renamed sheet)? The app MUST display a clear error message identifying the issue.
- How does the app handle serving amounts of zero or negative numbers? The app MUST prevent non-positive serving amounts and show a validation message.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST provide a searchable list of foods with real-time filtering as the user types.
- **FR-002**: System MUST display nutrition information for a selected food: calories, protein (g), carbohydrates (g), fat (g), fiber (g), and sugar (g).
- **FR-003**: Users MUST be able to adjust the serving amount as a multiplier of the food's standard serving size (supporting increments of 0.25).
- **FR-004**: System MUST recalculate and display updated nutrition values immediately when the serving amount changes.
- **FR-005**: System MUST provide six meal category options: Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3.
- **FR-006**: System MUST insert the food entry (food name, serving amount, nutrition values, meal category) into the user's Google Sheet under today's date when the user presses Insert.
- **FR-007**: System MUST authenticate the user via their Google account to access their Google Sheet.
- **FR-008**: System MUST persist Google authentication across app sessions so the user does not need to sign in repeatedly.
- **FR-009**: System MUST prevent duplicate entries from rapid repeated taps on the Insert button.
- **FR-010**: System MUST display a confirmation message after a successful insert and return the user to the search screen.
- **FR-011**: System MUST display an error message when the Google Sheet is unreachable and allow the user to retry.
- **FR-012**: System MUST read the food list from a dedicated tab in the user's Google Sheet and cache it locally on the device for offline search and selection.
- **FR-013**: System MUST refresh the local food list cache from the Google Sheet tab when the app launches and has network connectivity.

### Key Entities

- **Food**: A food item from the known list. Attributes: name, standard serving size, serving unit (e.g., "1 medium", "1 cup", "100g"), calories, protein, carbohydrates, fat, fiber, sugar.
- **Food Entry**: A logged consumption record. Attributes: food reference, serving multiplier, calculated nutrition values, meal category, date logged.
- **Meal Category**: One of six fixed categories representing meal slots in a day: Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3.
- **Google Sheet**: The user's designated spreadsheet for nutrition logging. Contains date-organized rows of food entries with nutrition columns.

### Assumptions

- The food list is maintained by the user in a dedicated tab of their Google Sheet and synced to the device on app launch.
- Nutrition values are tracked per food item for six fields: calories, protein, carbs, fat, fiber, sugar.
- Serving size adjustment uses a multiplier against the food's standard serving (e.g., 0.5x, 1x, 1.5x, 2x).
- The Google Sheet has a known, fixed structure that the app expects (specific columns for date, food, servings, nutrition, meal category).
- The app is single-user (the device owner's Google account).
- Dates use the device's local date for determining "today."

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can search for and select a food in under 5 seconds.
- **SC-002**: Nutrition values update within 1 second of changing the serving amount.
- **SC-003**: A complete food logging workflow (search, select, adjust, categorize, insert) takes under 30 seconds.
- **SC-004**: 95% of insert operations complete successfully on the first attempt when network is available.
- **SC-005**: Users can log their first food entry within 2 minutes of opening the app for the first time (including Google sign-in).
