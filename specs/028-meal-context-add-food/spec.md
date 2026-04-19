# Feature Specification: Compact Layout Padding Reduction

**Feature Branch**: `028-meal-context-add-food`
**Created**: 2026-04-18
**Status**: Draft

## Clarifications

### Session 2026-04-18

- Q: Should the 15sp text size reduction apply to title/header text, or only form field labels? → A: All 18sp text including title bars and headers.

## Background

The meal-context add-food navigation flow (MealDetailActivity → search → FoodDetailActivity → auto-return) is already implemented. This spec covers the remaining backlog item: reducing excessive padding and margins across all screens for a denser, more efficient UI.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Compact Layout Across All Screens (Priority: P1)

All screens have their padding and margins reduced so more content fits on screen without scrolling. Labels are slightly smaller. The overall feel is denser and more efficient, matching modern compact-design conventions.

**Why this priority**: All screens are affected and the change is purely visual — no logic or data model changes. It can be developed, tested, and shipped as a single pass.

**Independent Test**: Can be fully tested by opening each screen and verifying that root layout padding, spacing between nutrition rows, card inner padding, section-group spacing, button sizing, and label text sizes match the target values below. No behavioral regression should occur.

**Acceptance Scenarios**:

1. **Given** any screen with a root layout that previously had 24dp padding, **When** the user opens that screen, **Then** the root layout padding is 8dp.
2. **Given** any screen showing nutrition rows with 12dp vertical spacing, **When** the user views that screen, **Then** the spacing between nutrition rows is 4dp.
3. **Given** any screen with card-style containers previously padded at 16dp, **When** the user views that screen, **Then** card inner padding is 8dp.
4. **Given** any screen with section-group vertical spacing previously at 16dp, **When** the user views that screen, **Then** section-group spacing is 6dp.
5. **Given** any screen with action buttons, **When** the user views the buttons, **Then** button height is 32dp with 4dp vertical padding.
6. **Given** any screen with text (labels, headers, or title bar) previously at 18sp, **When** the user views that screen, **Then** that text is 15sp.
7. **Given** any screen not containing the listed dp/sp values, **When** the user views that screen, **Then** its layout is unchanged.

---

### Edge Cases

- Screens that already use values smaller than the targets must not be increased — only reduce, never increase.
- The `include_title_bar.xml` shared layout is referenced by multiple screens; changes there must not break any screen that includes it.
- Buttons that are too small at 32dp on low-density displays should remain usable — if a button cannot fit its label at 32dp height, the compact height should not apply to that button.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST reduce root layout padding from 24dp to 8dp on all screens where it is currently 24dp.
- **FR-002**: System MUST reduce vertical spacing between nutrition rows from 12dp to 4dp on all screens where it is currently 12dp.
- **FR-003**: System MUST reduce card inner padding from 16dp to 8dp on all screens where it is currently 16dp.
- **FR-004**: System MUST reduce section-group vertical spacing from 16dp to 6dp on all screens where it is currently 16dp.
- **FR-005**: System MUST set action button height to 32dp with 4dp vertical padding on all screens.
- **FR-006**: System MUST reduce all text sized at 18sp to 15sp on all screens, including form field labels, section headers, and title bar text.
- **FR-007**: System MUST NOT modify any dp or sp value that is already at or below the target.
- **FR-008**: All existing functionality (navigation, data display, form inputs) MUST remain fully operational after layout changes.

### Padding / Margin Targets

| Element | Before | After |
|---------|--------|-------|
| Root layout padding | 24dp | 8dp |
| Between nutrition rows | 12dp | 4dp |
| Card inner padding | 16dp | 8dp |
| Between section groups | 16dp | 6dp |
| Button height / vertical padding | default | 32dp height, 4dp vertical padding |
| Text size — labels | 18sp | 15sp |

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: All screen layouts conform to the compact padding targets with zero instances of the old (larger) values remaining in layout files that previously contained them.
- **SC-002**: Zero regressions in functionality across all screens after layout changes — all existing navigation, input, and display behaviors work as before.
- **SC-003**: No layout value is increased beyond its current value as a result of this change.

## Assumptions

- Padding reduction applies to XML layout files only; no Java/Kotlin logic changes are needed.
- Screens without the listed dp/sp values are out of scope.
- The shared `include_title_bar.xml` is in scope since it contains 18sp text and is used across multiple screens.

---

## Post-Implementation Changes

### Session 2026-04-18 — Additional polish applied after initial implementation

The following changes were made during testing and are not reflected in the original requirements above:

#### FR-005 revised: Buttons reverted to wrap_content
`FR-005` (32dp button height with 4dp vertical padding) was fully reverted across all screens. 32dp proved too short for Material button labels on Android — text was clipped on all buttons. All action buttons were restored to `android:layout_height="wrap_content"`.

**Affected files**: `activity_cleanup_confirm.xml`, `activity_dashboard.xml`, `activity_food_detail.xml`, `activity_edit_entry.xml`, `activity_scan_label.xml`, `activity_main.xml`, `activity_meal_detail.xml`, `activity_add_food_to_list.xml`, `activity_edit_entries.xml`, `include_title_bar.xml`, `activity_sign_in.xml`, `activity_settings.xml`

#### ActionBar height reduced
The system ActionBar height was reduced from the Android default (56dp) to **40dp** by setting `<item name="actionBarSize">40dp</item>` in `res/values/styles.xml` (AppTheme).

#### Redundant Cancel button removed from MealDetailActivity
`activity_meal_detail.xml` had a Cancel button row at the top of the layout (~56dp tall) that was redundant — `MealDetailActivity` already sets `setDisplayHomeAsUpEnabled(true)`, putting a back arrow in the ActionBar. The Cancel button and its container were removed from both the XML layout and `MealDetailActivity.java`. This eliminated ~56dp of dead space between the ActionBar and the nutrition card.

#### "Add Food To List" title label removed
The large bold title `TextView` ("Add Food To List", 24sp) at the top of `activity_add_food_to_list.xml` was removed. The ActionBar already shows the screen context via the title bar on the calling screen.
