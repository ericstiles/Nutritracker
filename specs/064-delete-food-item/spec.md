# Feature Specification: Delete Food Item from List

**Feature Branch**: `064-delete-food-item`
**Created**: 2026-06-13
**Status**: Draft
**Input**: User description: "The user can delete a food item from the master food list. Deleting removes the item from the local SQLite food_list table, deletes the matching row from the Google Sheets List tab, and publishes a Pub/Sub change notification so other devices can sync the deletion. The deletion should only apply to non-recipe items (recipes have their own delete flow). Sort failures and publish failures are silent — the item must be removed locally and from Sheets regardless."

## Clarifications

### Session 2026-06-13

- Q: Where does the delete action appear — main search screen, food detail screen, or dedicated manage screen? → A: Dedicated "Manage Food List" screen (Option B). The existing "Add to List" button on the Dashboard is replaced by a "Manage Food List" button that opens this screen. The "Add new food item" action moves inside the Manage Food List screen.
- Q: What gesture/control triggers delete on a list item? → A: Swipe left on the item to trigger a confirmation modal; the item is deleted only after the user confirms in the modal.

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Navigate to and use the Manage Food List screen (Priority: P1)

The Dashboard currently has an "Add to List" button that goes directly to the add-food form. This button is replaced by a "Manage Food List" button. Tapping it opens a new screen showing all food items (non-recipe and recipe). From this screen the user can add a new food item or delete a non-recipe item.

**Why this priority**: The Manage Food List screen is the entry point for all food list management — without it neither the delete nor the relocated add-food action is reachable.

**Independent Test**: From the Dashboard, tap "Manage Food List". Verify the screen opens showing the full food list. Tap "Add Food Item" and verify it navigates to the existing add-food form. Verify recipe items show no delete affordance.

**Acceptance Scenarios**:

1. **Given** the user is on the Dashboard, **When** they tap "Manage Food List", **Then** the Manage Food List screen opens showing all food items.

2. **Given** the Manage Food List screen is open, **When** the user taps "Add Food Item", **Then** the app navigates to the existing add-food form (same as before).

3. **Given** the Manage Food List screen is open, **When** the list is displayed, **Then** recipe items are shown but have no delete affordance; only non-recipe items show a delete option.

---

### User Story 2 — Delete a food item from the list (Priority: P1)

A user sees a food item in the Manage Food List screen that they no longer want (e.g., a discontinued product, a duplicate, or a mistake). They can delete it directly from the screen. The item is immediately removed from their local list and from the shared Google Sheet so the change is reflected for all users and devices.

**Why this priority**: Core feature request. Without the ability to delete, the food list can only grow — there is no way to correct mistakes or remove stale items.

**Independent Test**: Open Manage Food List, swipe left on a non-recipe item, confirm the modal. Verify the item disappears from the list immediately, is gone from the "List" tab in Google Sheets, and does not reappear after returning to the screen.

**Acceptance Scenarios**:

1. **Given** the Manage Food List screen is open with at least one non-recipe item, **When** the user initiates a delete on that item and confirms, **Then** the item is removed from the local list immediately and the screen updates in place.

2. **Given** the user confirms deletion of a food item, **When** the deletion completes, **Then** the matching row is also removed from the Google Sheets "List" tab and a success message is shown.

3. **Given** the user initiates a delete action, **When** a confirmation prompt appears and the user cancels, **Then** the item remains in the list unchanged.

4. **Given** the user deletes a food item while connected, **When** the deletion completes, **Then** a cross-device sync notification is published so other devices reflect the removal on their next sync.

---

### User Story 3 — Silent failure when Sheets or sync is unavailable (Priority: P2)

The network is unavailable or the Google Sheets call fails after the user deletes an item. The local deletion must still succeed — the user should not see an error that blocks them from managing their list.

**Why this priority**: Resilience matters more than strict consistency. The food item is already removed locally; a temporary failure should not undo a user's intentional action.

**Independent Test**: Delete a food item while the network is disconnected. Verify the item disappears from the local list, a warning is logged, and no error is shown to the user.

**Acceptance Scenarios**:

1. **Given** the remote food list is unreachable, **When** the user confirms deletion, **Then** the item is still removed from the local list and the app shows a success message (not an error).

2. **Given** the sync notification publish fails after deletion, **When** the deletion completes, **Then** the failure is logged silently and the user sees no error.

---

### Edge Cases

- What happens if the user tries to delete a recipe item? Recipes are shown in the Manage Food List screen but have no delete affordance — the action is unavailable.
- What if the item no longer exists in Google Sheets (already deleted on another device)? The Sheets delete should be treated as success and not block local deletion.
- What if the food item has been used in past meal log entries? Deletion removes the item from the master list only — existing log entries that reference the food by name are not affected.
- What if the deleted item is currently in the local cache? The cache must be updated after local deletion so the item does not reappear before the next refresh.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The Dashboard "Add to List" button MUST be replaced with a "Manage Food List" button that navigates to a new Manage Food List screen.
- **FR-002**: The Manage Food List screen MUST display all food items (non-recipe and recipe) and include an "Add Food Item" button that navigates to the existing add-food form.
- **FR-003**: The Manage Food List screen MUST allow the user to swipe left on a non-recipe food item to initiate deletion.
- **FR-004**: Recipe items MUST be shown on the Manage Food List screen but MUST NOT have a delete affordance.
- **FR-005**: After a swipe-left gesture, the app MUST display a confirmation modal before permanently deleting a food item. The item is only deleted if the user confirms in the modal.
- **FR-006**: Upon confirmed deletion, the system MUST remove the item from the local persistent food list immediately and update the on-screen list.
- **FR-007**: Upon confirmed deletion, the system MUST remove the matching row from the shared remote food list so all users see the change.
- **FR-008**: Upon confirmed deletion, the system MUST publish a cross-device sync notification so other devices can reflect the removal.
- **FR-009**: If the remote deletion fails, the system MUST NOT reverse or block the local deletion — the failure must be handled silently with a warning log.
- **FR-010**: If the sync notification publish fails, the system MUST NOT reverse or block the local or remote deletion — the failure must be handled silently with a warning log.
- **FR-011**: The local food list cache MUST be updated after a successful local deletion so the deleted item does not reappear.

### Key Entities

- **Manage Food List Screen**: New screen accessible from the Dashboard. Shows all food items with add and delete affordances.
- **Food Item (non-recipe)**: An entry in the master food list with a name and nutritional data. Identified by name for matching against the remote sheet row. Has a delete affordance on this screen.
- **Recipe Item**: A food list entry flagged as a recipe. Shown on the screen but not deletable here.
- **Local Food List**: The on-device persistent store of food items, used for fast in-app search and logging.
- **Remote Food List**: The shared "List" tab in Google Sheets — the cross-device source of truth.
- **Sync Notification**: A cross-device event published when the food list changes, prompting other devices to re-fetch the list.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: The "Manage Food List" button is reachable from the Dashboard in one tap.
- **SC-002**: A user can delete a food item in under 5 seconds from initiating the action to seeing it removed from the list.
- **SC-003**: 100% of confirmed deletions remove the item from the local list, regardless of network state.
- **SC-004**: When the network is available, 100% of confirmed deletions also remove the item from the shared remote list.
- **SC-005**: No deletion failure (remote list or sync) results in a user-visible error — all failures are silent with a warning log.
- **SC-006**: Recipe items are visible on the Manage Food List screen but never show a delete option.

## Assumptions

- Food items are matched to their Google Sheets row by food name (column A). If duplicate names exist in the sheet, the first matching row is deleted.
- Deleting a food item does not affect historical meal log entries that already reference that food by name.
- The delete action is only accessible to authenticated users (authentication is already enforced by the existing app flow).
- A confirmation modal is always shown after swipe-left before deletion executes — there is no undo after confirmation.
- The app uses the same cross-device sync infrastructure already in place for food list change notifications.
- The existing "Add to List" button (`btnAddToList`) in `DashboardActivity` is the button being replaced.
