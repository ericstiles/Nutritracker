# Feature Specification: Per-Screen Toolbar Titles

**Feature Branch**: `020-screen-titles`
**Created**: 2026-03-28
**Status**: Backlog
**Input**: User request: "Have the page title at the top of each screen vs. everything having NutriTrack at the top."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Each screen shows a descriptive title in the toolbar (Priority: P1)

Every activity displays a title that describes the current screen rather than always showing "NutriTrack". This helps users orient themselves as they navigate the app.

**Independent Test**: Open each screen and verify the toolbar shows the correct title.

**Acceptance Scenarios**:

1. **Given** the user is on the food search screen, **Then** the toolbar shows "Search Foods".
2. **Given** the user is on the food detail/insert screen, **Then** the toolbar shows the food name (e.g., "Egg - Medium").
3. **Given** the user is on the dashboard, **Then** the toolbar shows "Today's Nutrition" (or similar).
4. **Given** the user is on the Settings screen, **Then** the toolbar shows "Settings".
5. **Given** the user is on the Add Food to List screen, **Then** the toolbar shows "Add Food".
6. **Given** the user is on the Edit Entries screen, **Then** the toolbar shows "Edit Entries".
7. **Given** the user is on the Edit Entry screen, **Then** the toolbar shows "Edit Entry".
8. **Given** the user is on the Meal Detail screen, **Then** the toolbar shows the meal name (e.g., "Breakfast").
9. **Given** the user is on the Sheet Cleanup screen, **Then** the toolbar shows "Clean Up Sheets".

---

## Implementation Notes

- Set `android:label` per `<activity>` in `AndroidManifest.xml` for static titles (Settings, Add Food, Edit Entries, Edit Entry, Clean Up Sheets, Search Foods, Dashboard).
- For dynamic titles (food name in FoodDetailActivity, meal name in MealDetailActivity), call `getSupportActionBar().setTitle(...)` in `onCreate()` after the intent data is read.
- No toolbar XML changes required if activities already use the default AppCompat action bar.
