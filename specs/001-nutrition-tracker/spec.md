# Feature Specification: Nutrition Tracker

**Feature Branch**: `001-nutrition-tracker`
**Created**: 2026-03-12
**Status**: Draft
**Input**: User description: "Android nutrition tracking app that allows users to search for foods from a known list, select a food, choose the amount based on known serving sizes, view updated nutrition values, categorize the entry as breakfast/snack 1/lunch/snack 2/dinner/snack 3, and insert it to today's date in a user-owned Google Sheet."

## User Scenarios & Testing *(mandatory)*

### User Story 5 - View Daily Nutrition Summary (Priority: P1)

When the user opens the app, they see a dashboard showing today's nutrition totals: Calories, Fat Calories, Protein (g), and Fiber (g) consumed so far. From this page, they can navigate to the search page to add a new food entry.

**Why this priority**: The dashboard is the landing page and provides at-a-glance awareness of daily intake, which is the primary reason users check the app.

**Independent Test**: Can be tested by opening the app with entries already logged for today, and verifying the displayed totals match the sum of all entries in today's sheet tab.

**Acceptance Scenarios**:

1. **Given** the user opens the app and is signed in, **When** the dashboard loads, **Then** they see today's totals for Calories, Fat Calories, Protein (g), and Fiber (g).
2. **Given** today's tab exists in the Google Sheet with logged entries, **When** the dashboard loads, **Then** the totals reflect the sum of all entries across all meal categories for the day.
3. **Given** today's tab does not exist or has no entries, **When** the dashboard loads, **Then** all totals display as 0.
4. **Given** the user is on the dashboard, **When** they tap the "Add Food" button, **Then** the app navigates to the search page.
5. **Given** the user has just inserted a food entry, **When** they return to the dashboard, **Then** the totals are refreshed to include the new entry.
6. **Given** the user is on the dashboard, **When** they tap the calendar button, **Then** a date picker dialog appears with today's date selected by default.
7. **Given** the user selects a different date in the date picker, **When** the date is confirmed, **Then** the dashboard updates to show the totals for the selected date and the "Add Food" button uses the selected date for new entries.

---

### User Story 1 - Search and Select a Food (Priority: P2)

A user navigates to the search page from the dashboard and wants to find a food they just ate. They type part of the food name into a search field and see a filtered list of matching foods from the known food list. They tap the food they want to select it.

**Why this priority**: Without the ability to find and select a food, no other feature works. This is the entry point for all user interactions.

**Independent Test**: Can be fully tested by typing a search term, seeing filtered results, and tapping a food item. Delivers value by confirming the food database is accessible and searchable.

**Acceptance Scenarios**:

1. **Given** the user is on the search screen, **When** they type "ban" into the search field, **Then** they see a filtered list showing foods containing "ban" (e.g., "Banana", "Bran Flakes") **And** as they continue typing, the list updates in real-time to show only foods that match the current search term.
2. **Given** the user sees search results, **When** they tap "Banana", **Then** the app displays the food detail view for Banana with its default serving size and nutrition values.
3. **Given** the user has not typed anything, **When** the search field is empty, **Then** nothing is displayed.
4. **Given** the user types a search term, **When** no foods match the search, **Then** the app displays a "No foods found" message.
5. **Given** the user types a search term, **When** multiple foods match the search, **Then** the app displays a list of foods matching the search term **And** the user can tap on any of them to select it or scroll down to highlight the food they want to select.
6. **Given** the user is on the search screen, **When** they tap the "Cancel" button, **Then** the app navigates back to the dashboard.
7. **Given** the user has typed a food name into the search field that does not exist in the food list, **When** they press the Enter key, **Then** the app displays a confirmation dialog asking if they want to add this custom food.
8. **Given** the confirmation dialog is displayed, **When** the user taps "Yes", **Then** the app navigates to the food detail view with the custom food name, a default serving size of 1.0, and all nutrition values set to zero.
9. **Given** the confirmation dialog is displayed, **When** the user taps "No", **Then** the dialog is dismissed and the user remains on the search screen.

---

### User Story 2 - Adjust Serving Size and View Nutrition (Priority: P2)

After selecting a food, the user adjusts the amount they consumed based on the food's known serving size. As they change the amount, the nutrition values update in real time to reflect the adjusted quantity.

**Why this priority**: Accurate portion tracking is the core value proposition. Without it, nutrition data would be meaningless.

**Independent Test**: Can be tested by selecting a food, changing the serving multiplier, and verifying that displayed nutrition values recalculate correctly.

**Acceptance Scenarios**:

1. **Given** the user has selected "Banana" with a default serving of 1 medium (118g), **When** the food detail view loads, **Then** the app shows nutrition values for 1 serving: Calories, Fat Calories, Protein, Fiber, and Carbs, and the serving description shows the base serving size and unit.
2. **Given** the user is viewing nutrition for 1 serving of Banana, **When** they change the amount to 2 servings, **Then** all nutrition values double accordingly and the serving description updates to show the adjusted size (base serving size × multiplier, rounded to 2 decimal places).
3. **Given** the user is viewing nutrition for a food, **When** they change the amount to 0.5 servings, **Then** all nutrition values are halved accordingly and the serving description updates to show the adjusted size.
4. **Given** the user is viewing nutrition for a food, **When** the serving amount changes, **Then** the nutrition values and serving description update immediately without requiring a separate action.

---

### User Story 3 - Categorize and Insert Entry to Google Sheet (Priority: P3)

After reviewing the nutrition values for their chosen food and serving size, the user selects which meal this entry belongs to (breakfast, snack 1, lunch, snack 2, dinner, or snack 3). They press an "Insert" button to log the entry, which gets added to today's date in their Google Sheet.

**Why this priority**: This is the persistence and tracking layer. It depends on US1 (food selection) and US2 (serving/nutrition) being functional first, but completes the full user workflow.

**Independent Test**: Can be tested by selecting a food, choosing a meal category, pressing Insert, and verifying the entry appears in the correct location in the Google Sheet for today's date.

**Acceptance Scenarios**:

1. **Given** the user has selected a food and serving size, **When** the entry form is displayed, **Then** the user sees meal category options: Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3.
2. **Given** the user has selected "Lunch" as the meal category, **When** they press the "Insert" button, **Then** the food name and serving count are written to the Lunch section of today's tab in the Google Sheet.
3. **Given** the user has already logged entries for today, **When** they insert a new entry, **Then** the new entry is appended without overwriting existing entries for the same date.
4. **Given** the user presses "Insert", **When** the entry is successfully saved, **Then** the app displays a confirmation message and navigates back to the search screen for the next entry.
5. **Given** the user presses "Insert", **When** the Google Sheet is unreachable (no network), **Then** the app displays an error message and retains the entry so the user can retry.
6. **Given** the user is on the food detail screen, **When** they tap the "Cancel" button below the Insert button, **Then** the app navigates back to the search screen without saving any entry.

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

### User Story 6 - Add New Food to Food List (Priority: P5)

The user wants to add a new food that doesn't exist in their food list. They navigate to an "Add Food to List" screen, enter the food's name, serving size, serving unit, and nutrition values (Calories, Fat Calories, Protein, Fiber, Carbs), then save it to the "List" tab in the Google Sheet. The new food becomes immediately available for searching and logging.

**Why this priority**: Extends the app's usefulness by letting users grow their food database without manually editing the Google Sheet. Depends on all core workflows being functional first.

**Independent Test**: Can be tested by navigating to the add food screen, filling in food details, tapping Save, and verifying the new row appears in the "List" tab of the Google Sheet and is available in search results.

**Acceptance Scenarios**:

1. **Given** the user is on the dashboard, **When** they tap the "Add to List" button, **Then** the app navigates to the Add Food to List screen with all fields empty.
2. **Given** the user is on the Add Food to List screen, **When** they enter a food name, serving size, serving unit, and nutrition values, **Then** all fields are visible and editable.
3. **Given** the user has filled in all required fields (food name, serving size, serving unit), **When** they tap the "Save" button, **Then** the food is appended as a new row to the "List" tab in the Google Sheet with all entered values.
4. **Given** the user taps "Save", **When** the save operation completes successfully, **Then** the app displays a confirmation message, refreshes the local food list cache, and navigates back to the dashboard.
5. **Given** the user taps "Save", **When** the food name field is empty, **Then** the app displays a validation error and does not save.
6. **Given** the user taps "Save", **When** the Google Sheet is unreachable, **Then** the app displays an error message and retains all entered data so the user can retry.
7. **Given** the user is on the Add Food to List screen, **When** they tap the "Cancel" button, **Then** the app navigates back to the dashboard without saving.
8. **Given** the user has saved a new food, **When** they navigate to the search screen, **Then** the newly added food appears in search results.

---

### User Story 7 - Scan Nutrition Label to Pre-Fill Food Entry (Priority: P6)

The user wants to add a new food but doesn't want to manually type all nutrition values. They take a photo of the nutrition facts label (or select one from their gallery), the app reads the text via OCR, extracts the nutrition values, and pre-fills the Add Food to List form. The user can review and edit any values before saving.

**Why this priority**: Quality-of-life improvement that significantly reduces data entry friction for US6. Depends on the Add Food to List feature being fully functional.

**Independent Test**: Can be tested by capturing or selecting an image of a nutrition label, verifying the OCR extracts values, and confirming the Add Food to List form is pre-filled with the extracted values.

**Acceptance Scenarios**:

1. **Given** the user is on the Add Food to List screen, **When** they tap the "Scan Label" button, **Then** the app presents options to take a photo with the camera or select an image from the gallery.
2. **Given** the user takes a photo of a nutrition facts label, **When** the image is captured, **Then** the app displays the captured image with a spinner overlay while performing OCR text recognition. Once processing completes, the app transitions back to the Add Food to List form with the extracted values pre-filled.
3. **Given** the OCR has extracted text from the image, **When** the text is parsed, **Then** the app identifies and extracts nutrition values (Calories, Total Fat, Sat Fat, Protein, Carbohydrates, Fiber, Sugar, Cholesterol, Sodium, Potassium) from the recognized text.
4. **Given** the nutrition values have been extracted, **When** the parsing completes, **Then** the app overwrites all corresponding fields on the Add Food to List form with the extracted values (replacing any previously entered values) and the user can review and edit any field before saving.
5. **Given** the OCR cannot recognize any text from the image, **When** the recognition fails, **Then** the app displays an error message ("Could not read nutrition label. Please try again or enter values manually.") and leaves the form fields unchanged.
6. **Given** the OCR recognizes text but cannot extract specific nutrition values, **When** a value cannot be parsed, **Then** that field is left at its current value (default 0) and the user can enter it manually.
7. **Given** the user has pre-filled the form via OCR, **When** they review the values, **Then** all fields remain editable so the user can correct any OCR misreads before saving.
8. **Given** the user is on the Add Food to List screen, **When** they tap "Scan Label" and then dismiss the camera/gallery without capturing an image, **Then** the app returns to the form with no changes.

---

### User Story 8 - Edit and Delete Meal Entries (Priority: P7)

The user wants to review, edit, or delete food entries they've already logged for a given date. From the dashboard, they tap an "Edit Entries" button to open a dedicated screen listing all entries grouped by meal category. They can tap the edit icon to change an entry's serving count or meal category, or swipe an entry to delete it.

**Why this priority**: Correcting mistakes is essential for accurate tracking. Depends on all insert/logging workflows being functional first.

**Independent Test**: Can be tested by logging entries, opening the Edit Entries screen, verifying entries are listed by meal, editing a serving count, moving an entry between meals, and deleting an entry — then verifying the Google Sheet reflects each change.

**Acceptance Scenarios**:

1. **Given** the user is on the dashboard, **When** they tap the "Edit Entries" button, **Then** the app navigates to the Edit Entries screen showing all entries for the selected date grouped by meal category (Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3).
2. **Given** the user is on the Edit Entries screen, **When** entries exist for a meal category, **Then** each entry displays the food name, serving count, and an edit icon.
3. **Given** the user is on the Edit Entries screen, **When** a meal category has no entries, **Then** that section shows "(empty)" or is omitted.
4. **Given** the user taps the edit icon on an entry, **When** the edit view loads, **Then** the app shows the food name (read-only), a serving stepper pre-filled with the current serving count, and the 2×3 meal category grid with the current meal pre-selected.
5. **Given** the user changes the serving count on the edit view, **When** they tap "Save", **Then** the app updates column C (serving count) in the entry's row in the Google Sheet.
6. **Given** the user changes the meal category on the edit view (e.g., Breakfast → Lunch), **When** they tap "Save", **Then** the app clears columns B and C in the old row, and writes the food name and serving count to the next empty row in the target meal section. If the target meal section is full, a new row is inserted first (same logic as FR-022).
7. **Given** the user swipes left on an entry, **When** the swipe completes, **Then** the app clears columns B and C in that entry's row in the Google Sheet and removes the entry from the list.
8. **Given** the user edits or deletes an entry, **When** the operation succeeds, **Then** the entry list refreshes to reflect the change.
9. **Given** the user edits or deletes an entry, **When** the Google Sheet is unreachable, **Then** the app displays an error message and the entry remains unchanged.
10. **Given** the user is on the Edit Entries screen, **When** they tap "Cancel" or the back button, **Then** the app navigates back to the dashboard and refreshes the daily totals.

---

### Edge Cases

- What happens when the user's Google authentication token expires mid-session? The app MUST prompt the user to re-authenticate without losing any unsaved entry data.
- What happens when two entries are inserted at the same time (e.g., rapid double-tap on Insert)? The app MUST prevent duplicate entries by disabling the Insert button after the first tap until the operation completes.
- What happens when the Google Sheet structure is unexpected (missing columns, renamed sheet)? The app MUST display a clear error message identifying the issue.
- How does the app handle serving amounts of zero or negative numbers? The app MUST prevent non-positive serving amounts and show a validation message.
- What happens when the "Base" template tab is missing from the Google Sheet? The app MUST display an error message explaining that a tab named "Base" is required.
- What happens when the user tries to add a food with a name that already exists in the List tab? The app MUST display a warning that a food with that name already exists and ask for confirmation before saving.
- What happens when a meal category section is full (all rows between this header and the next are occupied)? The app MUST insert a new blank row before the next meal header via the Sheets API, copy formulas from the row above (columns D through P) into the new row, then write the entry. The sheet structure shifts down automatically.
- What happens when the OCR reads a blurry or partially obscured nutrition label? The system extracts whatever values it can identify and leaves unrecognized fields unchanged. The user is expected to review and correct values.
- What happens when the nutrition label uses non-standard formatting (e.g., "Cal. 200" instead of "Calories 200")? The parser targets standard US nutrition facts labels but should handle common abbreviations and variations (Cal, Cals, Kcal, Total Fat, Tot. Fat, etc.).
- What happens when the user denies camera permission? The app MUST show an explanation and offer the gallery option as an alternative.
- What happens when the user swipes to delete but the network is unavailable? The app MUST show an error message and leave the entry in place.
- What happens when the user moves an entry to a meal category that is full? The app MUST insert a new row in the target section (same as FR-022) before writing the entry.
- What happens when the user edits the last entry in a meal section and moves it to another meal? The old row's B and C columns are cleared; the row stays with zeroed formulas.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST provide a searchable list of foods with real-time filtering as the user types.
- **FR-002**: System MUST display nutrition information for a selected food: Calories, Fat Calories, Protein (g), Fiber (g), Carbs (g). These values are calculated locally by multiplying the food's per-serving nutrition values by the user's serving multiplier, for display purposes only.
- **FR-003**: Users MUST be able to adjust the serving amount as a multiplier of the food's standard serving size using a numeric stepper with +/- buttons in increments of 0.25, starting at 1.0.
- **FR-004**: System MUST recalculate and display updated nutrition values and the serving description (base serving size × multiplier, rounded to 2 decimal places place) immediately when the serving amount changes.
- **FR-005**: System MUST provide six meal category options in a 2×3 grid: left column Breakfast/Lunch/Dinner, right column Snack 1/Snack 2/Snack 3. Single-selection only.
- **FR-006**: System MUST insert only the food name and actual serving count into the appropriate meal category section of the tab named with today's date in `{month}/{day}` format (e.g., `3/10` for March 10th) when the user presses Insert. The Size column (serving count × food list serving size) and all nutrition columns are calculated by the sheet's own formulas.
- **FR-014**: If a tab for today's date does not exist, the system MUST create one by duplicating the "Base" template tab and renaming it to today's date in `{month}/{day}` format.
- **FR-016**: After creating a new daily tab, the system MUST position it to maintain reverse chronological order (newest first, immediately after "Base"). Specifically: find the first existing date tab that is older than the new date and insert before it. If no older date tab exists, insert immediately after "Base".
- **FR-015**: The user MUST configure the Google Sheet spreadsheet ID via a settings screen.
- **FR-007**: System MUST authenticate the user via their Google account to access their Google Sheet.
- **FR-008**: System MUST persist Google authentication across app sessions so the user does not need to sign in repeatedly.
- **FR-009**: System MUST prevent duplicate entries from rapid repeated taps on the Insert button.
- **FR-010**: System MUST display a confirmation message after a successful insert and return the user to the search screen.
- **FR-011**: System MUST display an error message when the Google Sheet is unreachable and keep the user on the entry screen with all data intact so they can tap Insert again when connectivity is restored.
- **FR-012**: System MUST read the food list from the tab named "List" in the user's Google Sheet and cache it locally on the device for offline search and selection.
- **FR-013**: System MUST refresh the local food list cache from the Google Sheet tab when the app launches and has network connectivity.
- **FR-017**: System MUST display a daily nutrition summary dashboard as the main screen after sign-in, showing today's totals for Calories, Fat Calories, Protein (g), and Fiber (g), read from row 3 of today's daily tab (columns E, F, G, and N respectively).
- **FR-018**: System MUST provide an "Add Food" button on the dashboard to navigate to the search screen.
- **FR-019**: System MUST provide a "Cancel" button on the search screen to navigate back to the dashboard.
- **FR-020**: System MUST provide a "Cancel" button on the food detail screen (below the Insert button) to navigate back to the search screen without saving.
- **FR-023**: System MUST provide a date selector on the dashboard with a calendar button next to the "Add Food" button. The date defaults to today. When the user taps the calendar button, a date picker dialog appears. The selected date is used for both the daily totals display and as the target date when inserting food entries. The date is passed through the search and food detail screens.
- **FR-022**: When a meal category section has no empty rows remaining, the system MUST insert a new blank row before the next meal header using the Sheets API InsertDimensionRequest, copy formulas from the row above (columns D through P) into the new row using CopyPasteRequest with PASTE_FORMULA, then write the entry to that row. This prevents overwriting adjacent meal sections and ensures sheet formulas are preserved.
- **FR-021**: System MUST allow users to add a custom food not in the food list by pressing Enter in the search field. The system displays a confirmation dialog; on confirmation, the app navigates to the food detail view with the typed name, a default serving size of 1.0 ("serving"), and all nutrition values set to zero.
- **FR-024**: System MUST provide an "Add to List" button on the dashboard that navigates to a dedicated screen for adding new foods to the food list.
- **FR-025**: The Add Food to List screen MUST provide input fields for: food name (required), category (required), serving size (numeric, required, default 1.0), measurement unit (text, required, e.g., "Whole", "Cup"), Calories (required), Protein (required), Total Fat (required), Sat Fat (required), Net Carbs (required), Carbohydrates (required), Fiber (required), Sugar (required), Cholesterol (required), Sodium (required), Potassium (required). All fields are required and must be greater than zero. Fat Calories is auto-calculated as Total Fat × 9. Layout pairing: Total Fat and Sat Fat share one row; Fiber and Net Carbs share one row; Sugar and Cholesterol share one row; Sodium and Potassium share one row. All paired fields are split evenly (50/50 width).
- **FR-026**: When the user taps "Save" on the Add Food to List screen, the system MUST append a new row to the "List" tab in the Google Sheet in column order: A=Food Name, B=Category, C=Serving Size, D=Measurement, E=Calories, F=Fat Calories (Total Fat × 9), G=Protein, H=Total Fat, I=Sat Fat, J=Net Carbs, K=Carbohydrates, L=Fiber, M=Sugar, N=Cholesterol, O=Sodium, P=Potassium. After appending, the system MUST sort the entire List tab by column A (Food Name) in ascending alphabetical order, excluding the header row.
- **FR-027**: After successfully saving a new food to the list, the system MUST refresh the local food list cache so the new food is immediately available for searching and logging.
- **FR-028**: The system MUST validate that food name, category, and measurement unit are not empty before saving. Serving size must be a positive number.
- **FR-029**: The system MUST prevent duplicate saves from rapid repeated taps on the Save button by disabling it after the first tap until the operation completes.
- **FR-030**: The Add Food to List screen MUST provide a "Scan Label" button that allows the user to capture a photo with the device camera or select an image from the gallery.
- **FR-031**: When an image is provided, the system MUST perform OCR text recognition using ML Kit Text Recognition (on-device, no network required) to extract text from the nutrition facts label.
- **FR-032**: The system MUST parse the OCR-extracted text from a standard US nutrition facts label to identify and extract nutrition values: Calories, Total Fat (g), Sat Fat (g), Protein (g), Carbohydrates (g), Net Carbs (g), Fiber (g), Sugar (g), Cholesterol (mg), Sodium (mg), Potassium (mg). The system MUST also extract the serving size and split it into a numeric value (serving size field) and unit text (measurement field) — e.g., "1 cup (240ml)" becomes serving size=1.0, measurement="cup (240ml)".
- **FR-033**: After parsing, the system MUST pre-fill the corresponding fields on the Add Food to List form with the extracted values. Fields that could not be extracted remain at their current value.
- **FR-034**: If OCR text recognition fails or no text is detected, the system MUST display an error message and leave the form unchanged.
- **FR-035**: All form fields MUST remain editable after OCR pre-fill so the user can correct any misreads before saving.
- **FR-036**: System MUST provide an "Edit Entries" button on the dashboard that navigates to a dedicated screen listing all entries for the selected date, grouped by meal category.
- **FR-037**: The Edit Entries screen MUST read entries from the daily tab by scanning each meal category section for rows where column B (food name) is non-empty, displaying food name and serving count (column C).
- **FR-038**: The user MUST be able to tap an edit icon on any entry to open an edit view showing the food name (read-only), a serving stepper pre-filled with the current value, and the 2×3 meal category grid with the current meal pre-selected.
- **FR-039**: When saving an edited entry with only a serving count change (same meal), the system MUST update only column C in the entry's row via Sheets API `values.update`.
- **FR-040**: When saving an edited entry with a meal category change, the system MUST clear columns B and C in the old row, then write the food name and serving count to the next empty row in the target meal section. If the target section is full, a new row MUST be inserted first (same logic as FR-022).
- **FR-041**: The user MUST be able to swipe left on an entry to delete it. Deleting clears columns B and C in the entry's row via Sheets API `values.update` with empty values. No confirmation dialog.
- **FR-042**: After a successful edit or delete, the Edit Entries screen MUST refresh the entry list to reflect the change.

### Key Entities

- **Food**: A food item from the known list. Attributes: name, standard serving size, serving size description (e.g., "1 Whole", "1 Cup", "100g"). The app reads and displays 5 nutrition fields per serving: Calories, Fat Calories, Protein (g), Fiber (g), Carbs (g). The food list tab in the sheet may contain additional nutrition columns, but the app only uses these 5.
- **Food Entry**: A record written to the Google Sheet. Written attributes: food name, actual serving count. The meal category determines which section of the daily tab the entry is placed in. The Size column (serving count × food list serving size) and all nutrition columns are calculated by sheet formulas.
- **Meal Category**: One of six fixed categories representing meal slots in a day: Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3.
- **Google Sheet**: The user's designated spreadsheet for nutrition logging. Contains one tab per day named in `{month}/{day}` format (e.g., `3/10`), a "Base" template tab used to create new daily tabs, and a dedicated food list tab.
- **Base Tab**: A template tab within the Google Sheet that defines the column structure for daily logging tabs. Duplicated and renamed when a new day's tab is needed.

### Assumptions

- The food list is maintained by the user in a tab named "List" in their Google Sheet and synced to the device on app launch.
- The app displays 5 nutrition fields: Calories, Fat Calories, Protein (g), Fiber (g), Carbs (g). The food list tab may contain additional columns, but the app only reads these 5 for display.
- Displayed nutrition values are calculated locally (food's per-serving value × serving multiplier) for preview only; the sheet's own formulas handle the actual nutrition calculations.
- The app only writes 2 columns to the sheet (food name and actual serving count); the Size column, all nutrition columns, and meal category row placement are handled by the sheet's structure and formulas.
- Serving size adjustment uses a multiplier against the food's standard serving (e.g., 0.5x, 1x, 1.5x, 2x).
- The Google Sheet uses one tab per day (named `{month}/{day}`), a "Base" template tab for creating new daily tabs, and a food list tab.
- The spreadsheet ID is configured by the user in a settings screen.
- The app is single-user (the device owner's Google account).
- Dates use the device's local date for determining "today."

## Clarifications

### Session 2026-03-12

- Q: How does the app identify which Google Sheet to use and how are daily entries organized? → A: Each day has its own tab named `{month}/{day}` (e.g., `3/10`). If today's tab doesn't exist, the app duplicates a "Base" template tab and renames it. The user configures the spreadsheet ID in a settings screen.
- Q: How does the user input serving size? → A: Numeric stepper with +/- buttons in 0.25 increments, starting at 1.0.
- Q: What happens when Insert fails due to no network? → A: Manual retry only — user stays on the entry screen with data intact and taps Insert again later.
- Q: What is the Google Sheet column structure and what does the app write? → A: Columns are: Meal Category, Food Name, Actual (serving count), Size (calculated: actual × food list serving size), Calories, Fat Calories, Protein (g), Net Carbs (g), Carbs (g), Total Fat, Sat Fat (g), Cholesterol (mg), Sodium (mg), Fiber (g), Sugar (g), Potassium (mg). The app only writes food name and actual serving count. The Size column and all nutrition columns are calculated by the sheet's formulas. The meal category determines which row section the entry is placed in.
- Q: Does the food list tab have the same nutrition columns? → A: Yes, same 12 nutrition columns per food. The food list also has serving size values used by the sheet to calculate the Size column (actual × food list serving size).
- Q: Where do daily totals come from? → A: Row 3 of today's daily tab. Columns: E=Calories, F=Fat Calories, G=Protein (g), N=Fiber (g). Carbs intentionally excluded from dashboard.
- Q: After inserting a food, where does the user go? → A: Back to the search screen to quickly add another food.

### Session 2026-03-15

- Q: What are the exact columns in the List tab for adding a new food? → A: A=Food Name, B=Category, C=Serving, D=Measurement, E=Calories, F=Fat Calories, G=Protein, H=Total Fat, I=Sat Fat, J=Net Carbs, K=Carbohydrates, L=Fiber, M=Sugar, N=Cholesterol, O=Sodium, P=Potassium. Fat Calories is auto-calculated as Total Fat × 9 (standard nutritional conversion: 9 calories per gram of fat).
- Q: Is the Category field a predefined dropdown or free-text? → A: Free-text input — user types any category they want.

### Session 2026-03-15 (US7 Clarifications)

- Q: What should the user see during OCR processing? → A: Show the captured image with a spinner overlay, then transition to the form with pre-filled values.
- Q: If fields already have values when the user scans, what happens? → A: Overwrite all fields with OCR-extracted values, replacing any previously entered data.
- Q: How should the app handle serving size from the nutrition label? → A: Extract and split into serving size (numeric) and measurement (unit) fields. The image must be a standard US nutrition facts label. User confirms all values before saving.

### Session 2026-03-17 (US8 Edit/Delete Entries Clarifications)

- Q: How does the user access the list of entries to edit? → A: "Edit Entries" button on the dashboard opens a separate screen listing all entries for the selected date grouped by meal category.
- Q: When updating an entry, what can the user change? → A: Serving count and meal category (can move entry between meals). Food name is read-only.
- Q: How should delete work? → A: Swipe-to-delete with no confirmation dialog. No delete icon shown — edit icon only.
- Q: When changing meal category, how is the sheet updated? → A: Clear columns B and C in the old row (leave row intact). Write food name and serving count to next empty row in target meal section. Only insert a new row if the target section is full (reuses FR-022 logic).
- Q: How should delete work at the sheet level? → A: Clear columns B and C only (same as move). Row stays, sheet formulas zero out naturally.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can search for and select a food in under 5 seconds.
- **SC-002**: Nutrition values update within 1 second of changing the serving amount.
- **SC-003**: A complete food logging workflow (search, select, adjust, categorize, insert) takes under 30 seconds.
- **SC-004**: 95% of insert operations complete successfully on the first attempt when network is available.
- **SC-005**: Users can log their first food entry within 2 minutes of opening the app for the first time (including Google sign-in).
- **SC-006**: Users can add a new food to the food list in under 30 seconds.
- **SC-007**: Users can scan a nutrition label and have the form pre-filled in under 10 seconds, reducing manual data entry by at least 80% of fields.
- **SC-008**: Users can edit a serving count or delete an entry in under 10 seconds from the dashboard.
