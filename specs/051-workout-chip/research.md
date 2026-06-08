# Research: Dashboard Workout Chip

**Feature**: 051-workout-chip
**Date**: 2026-06-07

---

## Decision 1: Chip placement strategy

**Decision**: Add `chipDashWorkout` as the last child of the existing chip group `LinearLayout`, after `chipDashRecipes`.
**Rationale**: The spec places "Add Workout" after the Weight chip. The current layout has a Recipes chip as the last row. Appending after Recipes preserves the existing order and avoids renumbering rows.
**Alternatives considered**: Insert between Weight and Recipes — rejected; spec says "after Weight chip (last in group)" and Recipes was added later, making workout the last.

## Decision 2: Chip style

**Decision**: Use `style="@style/Widget.MaterialComponents.Chip.Choice"` with `android:checkable="false"` — identical to all other chips in the group.
**Rationale**: FR-004 requires the same visual style as other action chips.
**Alternatives considered**: Action chip style — rejected; the group uses Choice style.

## Decision 3: No new string resource needed beyond label

**Decision**: Add `<string name="add_workout_chip_label">Add Workout</string>` (reuse existing `add_workout_button` value pattern).
**Rationale**: Existing string `add_workout_button` already holds "Add Workout" — can reuse that string resource to avoid duplication.
**Resolution**: Use `@string/add_workout_button` directly on the chip (the string value is the same text needed for the chip). No new string needed.

## Decision 4: Remove standalone Button entirely

**Decision**: Delete the `<Button android:id="@+id/btnAddWorkout" ...>` block from the layout and remove the `Button btnAddWorkout = findViewById(...)` block from `DashboardActivity.java`.
**Rationale**: FR-003 requires the standalone button to be removed; SC-002 requires exactly one "Add Workout" entry point.
**Alternatives considered**: Hide button with `visibility="gone"` — rejected; the spec requires removal, not hiding.
