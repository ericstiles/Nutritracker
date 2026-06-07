# Feature Specification: Configurable Meal Quick Picks

**Feature Branch**: `048-meal-defaults`
**Created**: 2026-06-07
**Status**: Draft
**Input**: User description: "Allow users to configure which food list items appear as quick-pick chips under the search bar for each meal slot, replacing the current hardcoded suggestions."

## Clarifications

### Session 2026-06-07

- Q: What does "meal defaults" mean — auto-inserting entries on new dates, or configuring the quick-pick chips shown under the search bar? → A: Configuring the quick-pick chips shown under the search bar in the food search screen. The current chips (Coffee, Almonds, etc.) are hardcoded in MealSuggestions.java; the user wants to manage them from the food list.
- Q: Should quick pick designations be per meal slot or global (same picks for all meals)? → A: Per meal slot — a food item is marked as a quick pick for specific meals (e.g., Coffee → Breakfast only), matching the current hardcoded structure.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Mark a Food List Item as a Quick Pick for a Meal Slot (Priority: P1)

The user can mark any food list item as a quick pick for one or more meal slots. Once marked, that item appears as a tappable chip under the search bar whenever the user opens the food search screen for that meal slot.

**Why this priority**: This is the foundational setup step. Without it, there is nothing to show.

**Independent Test**: Can be fully tested by marking "Coffee" as a Breakfast quick pick, opening the food search screen for Breakfast, and verifying "Coffee" appears as a chip under the search bar.

**Acceptance Scenarios**:

1. **Given** a food list item exists, **When** the user views that item's detail and marks it as a Breakfast quick pick, **Then** the item is saved as a Breakfast quick pick.
2. **Given** "Coffee" is marked as a Breakfast quick pick, **When** the user opens food search for Breakfast, **Then** "Coffee" appears as a tappable chip below the search bar.
3. **Given** a food item is marked as a quick pick for Breakfast and Snack 1, **When** the user opens food search for Breakfast, **Then** only the Breakfast chip appears; the same item also appears when opening food search for Snack 1.
4. **Given** a food item is already a quick pick for a meal slot, **When** the user removes that designation, **Then** the chip no longer appears for that meal slot.

---

### User Story 2 - Quick Picks Chips Are Tappable and Insert Entries (Priority: P2)

Tapping a quick pick chip in the food search screen adds that food as an entry for the selected date and meal slot, exactly as the current hardcoded chips do — just with user-defined content instead.

**Why this priority**: Displaying chips without the tap-to-insert behavior delivers no value. The tap behavior already works for hardcoded chips; this story ensures it continues to work for user-defined chips.

**Independent Test**: Can be fully tested by marking a food item as a quick pick, opening food search for that meal, tapping the chip, and verifying the entry is added.

**Acceptance Scenarios**:

1. **Given** "Coffee" is a Breakfast quick pick, **When** the user taps the "Coffee" chip in the Breakfast food search, **Then** Coffee is added as a Breakfast entry for the selected date (same behavior as today's hardcoded chips).
2. **Given** multiple quick picks exist for Lunch, **When** the user opens Lunch food search, **Then** all Lunch quick picks appear as chips and each is individually tappable.
3. **Given** no quick picks are configured for a meal slot, **When** the user opens food search for that meal, **Then** no chips are shown (empty chip area or hidden row).

---

### User Story 3 - View and Manage All Quick Picks (Priority: P3)

The user can see all currently configured quick picks across all meal slots in one screen and remove any of them.

**Why this priority**: Without a management view, stale or unwanted quick picks accumulate. Lower priority because individual removal is already handled in the food item detail (US1), but a consolidated view saves navigation.

**Independent Test**: Can be fully tested by opening the Quick Picks management screen, viewing items grouped by meal slot, and removing one.

**Acceptance Scenarios**:

1. **Given** quick picks exist for multiple meal slots, **When** the user opens the Quick Picks management screen, **Then** all configured quick picks are displayed grouped by meal slot.
2. **Given** the user removes a quick pick from the management screen, **Then** it no longer appears as a chip in food search for that meal slot.
3. **Given** no quick picks are configured, **When** the user opens the management screen, **Then** an empty-state message is shown.

---

### Edge Cases

- What happens when a quick pick food item is deleted from the food list? Its quick pick designation is automatically removed for all meal slots.
- What if more quick picks are configured than fit on screen? The chip row should scroll horizontally or wrap; the exact layout is a planning concern.
- What if a food item's name changes in the food list? The chip should reflect the updated name automatically.
- What happens when no quick picks are configured for any meal? The search screen looks the same as today when a meal has no hardcoded suggestions — no chip row, or an empty/hidden chip area.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Users MUST be able to mark any food list item as a quick pick for one or more of the six meal slots (Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3).
- **FR-002**: Quick pick designations MUST be per meal slot — a food item can be a quick pick for Breakfast without appearing for Dinner.
- **FR-003**: The food search screen MUST display the user-configured quick picks for the active meal slot as tappable chips below the search bar, replacing the hardcoded suggestions.
- **FR-004**: Tapping a quick pick chip MUST add that food as an entry for the selected date and meal slot (same behavior as the current hardcoded chips).
- **FR-005**: If no quick picks are configured for a meal slot, the chip row MUST be hidden or show an empty state (no hardcoded fallback).
- **FR-006**: Users MUST be able to remove a quick pick designation from a food item's detail screen.
- **FR-007**: Users MUST be able to view all quick picks grouped by meal slot from a single management screen.
- **FR-008**: Quick pick configurations MUST persist across app restarts.
- **FR-009**: If a food list item is deleted, its quick pick designations for all meal slots MUST be automatically removed.

### Key Entities

- **Quick Pick**: A saved designation linking a food list item to a specific meal slot, causing that item to appear as a tappable chip in the food search screen for that meal. A food item may have zero or more quick pick designations (one per meal slot).
- **Food List Item** (existing): An entry in the food list. May have zero or more Quick Pick designations attached to it.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can mark a food item as a quick pick and see it appear in the food search chip row within the same session — no app restart required.
- **SC-002**: Configuring a quick pick (from food item detail to saved) takes under 15 seconds.
- **SC-003**: Tapping a quick pick chip adds the entry in under 1 second — no slower than today's hardcoded chips.
- **SC-004**: After removing the last quick pick for a meal slot, no chips are shown for that slot — the chip row is hidden or empty.
- **SC-005**: The current hardcoded suggestions (Coffee, Almonds, etc.) are fully replaced by user-configured quick picks — no hardcoded values remain in the app after this feature ships.

## Assumptions

- Quick pick designations are per meal slot (matching the current hardcoded implementation structure).
- There is no cap on the number of quick picks per meal slot.
- The "Set as Quick Pick" flow is accessible from the food list item detail screen.
- The Quick Picks management screen is accessible from the Settings screen.
- Serving count is NOT stored on a quick pick — tapping a chip opens the food detail screen pre-populated with the meal slot (same behavior as today), not a one-tap insert with a fixed serving count.

## Out of Scope

- Auto-inserting food entries on new dates (that is a separate, unrelated feature)
- Per-date or per-day-of-week quick picks
- Reordering quick picks within a meal slot
- Syncing quick picks to Google Sheets
- Quick picks that insert with a fixed serving count without opening the food detail screen
