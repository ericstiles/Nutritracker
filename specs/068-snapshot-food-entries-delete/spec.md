# Feature Specification: Snapshot Nutrition on Log & Enable Food List Deletion

**Feature Branch**: `068-snapshot-food-entries-delete`
**Created**: 2026-06-14
**Status**: Draft
**Input**: User description: "Snapshot nutritional values into food entries at log time so that food list items can be safely deleted without losing historical meal data. ... This snapshot makes food entries self-contained and independent of the food list, which unlocks true hard deletion of food list items: remove from local list, publish a delete change-notification, and delete the corresponding row from the Google Sheets food list tab. Additionally, when syncing entries to Google Sheets, paste the hardcoded (snapshotted) nutritional values for each entry rather than relying on a lookup against the food list tab."

## Clarifications

### Session 2026-06-14

- Q: When a meal entry's nutritional values are snapshotted, should they be stored as per-serving values or pre-multiplied totals for that entry? → A: Per-serving values; totals = snapshot × serving_count, recomputed on read/edit. This preserves the ability to edit an entry's serving count after the source food is deleted.
- Q: If deleting a food item succeeds locally but the Google Sheets row removal or PubSub change-notification publish fails, what should happen? → A: All-or-nothing — the local delete is rolled back if Sheets or PubSub fails, and the user sees an error. The food item remains in the food list until all three steps (local, Sheets, PubSub) succeed.
- Q: When a food item used as a recipe ingredient is deleted, how should the recipe's ingredient breakdown placeholder identify it? → A: Snapshot the ingredient's name onto the recipe so the placeholder shows "<Name> (deleted)".

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Logged meals keep their nutrition after a food is deleted (Priority: P1)

As a user, when I log a meal, the nutritional values for that food (calories, fat, protein, fiber, etc.) are captured and stored with that meal entry. Later, if I delete that food from my food list, my previously logged meals — and my daily/weekly nutrition totals — remain unchanged and accurate.

**Why this priority**: This is the core motivation for the feature — the user explicitly does not want to lose historical nutritional information when cleaning up their food list. Without this, deletion remains unsafe and the rest of the feature has no purpose.

**Independent Test**: Log a meal using a food item, record the daily totals shown on the dashboard, delete that food item from the food list, then confirm the daily totals and the meal entry's displayed nutrition are unchanged.

**Acceptance Scenarios**:

1. **Given** a food item exists in the food list with known nutritional values, **When** the user logs that food as a meal entry, **Then** the meal entry stores its own copy of that food's nutritional values at that moment.
2. **Given** a meal entry has been logged with its nutritional snapshot, **When** the underlying food list item is later deleted, **Then** the meal entry continues to display the same nutritional values and contributes the same amounts to daily and weekly totals as before the deletion.
3. **Given** a food list item's nutritional values are edited after a meal entry referencing that food was logged, **When** the user views the previously logged meal entry, **Then** the meal entry still reflects the values captured at the time it was logged, not the updated values.

---

### User Story 2 - Permanently remove a food from the food list (Priority: P2)

As a user, I want to permanently delete a food item from my food list so it no longer appears when searching or selecting foods to log, and have that removal apply everywhere I use the app (local list, Google Sheets food list, and any other devices signed into the same data).

**Why this priority**: This is the capability the snapshot (User Story 1) unlocks. It delivers the user-facing cleanup value, but depends on Story 1 being in place first to be safe.

**Independent Test**: Delete a food item from the food list on one device, then confirm it no longer appears in the food list/search, no longer appears in the Google Sheets food list tab, and a second device subscribed to changes also no longer shows it.

**Acceptance Scenarios**:

1. **Given** a food item exists in the food list, **When** the user deletes it, **Then** it is permanently removed from the local food list and no longer appears in food search or selection.
2. **Given** a food item is deleted from the food list, **When** the deletion completes, **Then** the corresponding row is removed from the food list tab in the user's Google Sheet.
3. **Given** a food item is deleted from the food list on one device, **When** another device subscribed to food list changes next syncs, **Then** that device also removes the food item from its local food list.

---

### User Story 3 - Google Sheets meal log shows fixed nutrition values (Priority: P3)

As a user, when I look at my Google Sheets meal log, each logged meal row shows the actual nutritional values that applied when I logged it — fixed numbers, not formulas that depend on the food list tab — so the sheet remains historically accurate even after foods are edited or removed.

**Why this priority**: This extends the snapshot guarantee (Story 1) to the user's external spreadsheet, completing the "don't lose history" goal across both the app and the synced sheet. It depends on Stories 1 and 2 but is the lowest-impact of the three on its own.

**Independent Test**: Log a meal entry, sync to Google Sheets, then delete the corresponding food list item and re-sync; confirm the previously synced row's nutritional values in the sheet are unchanged and still correct.

**Acceptance Scenarios**:

1. **Given** a meal entry with a captured nutritional snapshot, **When** it is synced to Google Sheets, **Then** the row in the daily sheet contains the actual nutritional values for that entry, not a formula referencing the food list tab.
2. **Given** a meal entry was synced to Google Sheets with its snapshotted values, **When** the corresponding food list item is later deleted or edited, **Then** the previously synced row's values remain unchanged.

---

### Edge Cases

- What happens when a user logs a **recipe** (a food list item composed of other ingredients)? The snapshot MUST capture the recipe's own aggregated nutritional values (as currently stored on the recipe's food list entry) at the moment it is logged — the same as for any other food.
- What happens if a food list item being deleted is currently used as an **ingredient within one or more recipes**? Deletion proceeds without being blocked. The recipe's already-aggregated nutritional values are unaffected (they were computed and stored when the recipe was saved). The recipe's ingredient breakdown displays a "deleted" placeholder in place of the removed ingredient.
- What happens to **meal entries logged before this feature ships**, which have no nutritional snapshot stored? A one-time migration backfills a nutritional snapshot for every existing meal entry, looked up from the current food list values at upgrade time. If a food's values changed since an entry was originally logged, the backfilled snapshot reflects the food's current values (best effort), not the original values at logging time.
- What happens if the device is **offline** when a food list deletion is requested? Per FR-015, deletion is all-or-nothing — the food item is NOT removed locally, and the user sees an error indicating the deletion requires connectivity. The user can retry the deletion once back online.
- What happens if a user attempts to delete a food list item that has **never been logged**? Deletion proceeds normally — there are no meal entries to protect.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST capture and store a complete copy of a food item's per-serving nutritional values (including, at minimum, calories, fat calories, protein, total fat, saturated fat, carbohydrates, net carbs, fiber, sugar, cholesterol, sodium, and potassium) with each meal entry at the moment it is logged.
- **FR-002**: This nutritional snapshot MUST be captured for meal entries created via manual food selection and via logging a recipe.
- **FR-003**: Daily and weekly nutritional totals MUST be calculated by multiplying each meal entry's own stored per-serving snapshot values by that entry's serving count, and MUST NOT depend on the food item still existing in the food list.
- **FR-014**: Users MUST be able to edit a meal entry's serving count (including after the source food item has been deleted from the food list), with nutritional totals recalculated from the entry's stored per-serving snapshot values.
- **FR-004**: A previously logged meal entry's displayed nutritional values MUST remain unchanged even if the corresponding food list item's nutritional values are later edited.
- **FR-005**: Users MUST be able to permanently delete a food item from their food list.
- **FR-006**: Deleting a food item from the food list MUST NOT change the nutritional values, totals, or display of any meal entry that was previously logged using that food.
- **FR-007**: After a food item is deleted, it MUST NOT appear in food search, selection lists, or the manage-food-list screen.
- **FR-008**: Deleting a food item from the food list MUST remove the corresponding row from the food list tab in the user's connected Google Sheet.
- **FR-009**: Deleting a food item from the food list MUST publish a change notification so other devices/installations subscribed to food list changes remove the item locally as well.
- **FR-015**: Deletion of a food item MUST be all-or-nothing: if removing the food list row from Google Sheets or publishing the change notification fails, the local deletion MUST be rolled back, the food item MUST remain visible in the food list, and the user MUST be shown an error indicating the deletion did not complete.
- **FR-010**: When a meal entry is synced to Google Sheets, the system MUST write that entry's snapshotted nutritional values directly into the sheet row, rather than relying on the sheet computing values via a lookup/formula against the food list tab.
- **FR-011**: Previously synced Google Sheets rows for meal entries MUST NOT be altered as a result of a later food list deletion or edit.
- **FR-012**: Deleting a food item that is referenced as an ingredient in one or more recipes MUST be allowed to proceed; affected recipes MUST display the ingredient's name with a "(deleted)" indicator in their ingredient breakdown, while the recipe's own stored nutritional totals remain unchanged. The ingredient's name MUST be snapshotted onto the recipe's ingredient record so it remains available after the underlying food list item is removed.
- **FR-013**: On upgrade, the system MUST backfill a nutritional snapshot for every meal entry that does not yet have one, using a best-effort lookup of the corresponding food's current values in the food list.

### Key Entities

- **Meal Entry (Food Entry)**: A logged instance of a food being consumed on a given date, with a meal category (e.g., Breakfast, Lunch). Gains a full set of nutritional values captured at logging time, making it self-contained and independent of the food list.
- **Food List Item**: A reusable food (or recipe) definition with a name and nutritional values per serving, used as a template when logging meals. Can now be permanently deleted once no longer needed.
- **Food List Change Notification**: An event published when a food list item is deleted (or otherwise changed), consumed by other devices/installations to keep their local food lists in sync.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: After deleting a food item from the food list, 100% of previously logged meal entries using that food continue to display correct nutritional values and contribute correctly to daily/weekly totals.
- **SC-002**: Users can permanently delete an unwanted food item from their food list, and it no longer appears in search/selection within the same session, with zero residual references in the app's food list.
- **SC-003**: A deleted food list item is removed from the user's Google Sheet food list within one sync cycle, and from any other connected device within one sync cycle.
- **SC-004**: 100% of newly logged meal entries synced to Google Sheets show fixed nutritional values that do not change when the source food item is later edited or deleted.
