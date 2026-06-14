# Research: Green Toolbar with Back Navigation on Manage Food List Screen

**Feature**: 066-manage-food-toolbar
**Date**: 2026-06-13

## Decision 1: Use system ActionBar up button (not custom `include_title_bar`)

**Decision**: Call `getSupportActionBar().setDisplayHomeAsUpEnabled(true)` in `ManageFoodListActivity.onCreate()` and handle `android.R.id.home` in `onOptionsItemSelected()` to call `finish()`.

**Rationale**: `MealDetailActivity` (the primary "meal chip" screen) uses this exact pattern. The system action bar is already green because `AppTheme` sets `colorPrimary = #4CAF50` with `Theme.MaterialComponents.Light.DarkActionBar`. No layout change is required. The manifest already provides `android:label="Manage Food List"` so the title appears automatically.

**Alternatives considered**:
- `include_title_bar` (custom in-content back bar): Used by `AddFoodToListActivity` and `FoodDetailActivity` for a custom title/back within the scrollable content. Adds unnecessary layout XML for this case and creates a duplicate back button alongside the system bar. Rejected.
- `Toolbar` widget with `setSupportActionBar()`: More explicit but adds a layout element. Overkill for a screen that already inherits the correct style from the theme. Rejected.

---

## Decision 2: Title source — `android:label` in manifest (no `setTitle()` call needed)

**Decision**: `ManageFoodListActivity` already has `android:label="Manage Food List"` in `AndroidManifest.xml`. The system action bar reads this automatically; no `getSupportActionBar().setTitle()` call is needed.

**Rationale**: `MealDetailActivity` calls `setTitle()` because its title is dynamic (meal category name). `ManageFoodListActivity` has a static title, already set in the manifest. Adding a redundant `setTitle()` call would be extra code with no benefit.

---

## Decision 3: Back navigation — `finish()` in `onOptionsItemSelected`

**Decision**: Override `onOptionsItemSelected(MenuItem item)`, check `item.getItemId() == android.R.id.home`, and call `finish()`.

**Rationale**: Standard pattern for "up" navigation when the destination is always the previous Activity (back-stack pop). `finishAfterTransition()` is an alternative but adds animation coupling; `finish()` matches the behavior of other screens in this app.

**Alternatives considered**:
- `NavUtils.navigateUpFromSameTask()`: For apps using a parent activity declaration in the manifest. Not used here — simpler `finish()` matches the rest of the codebase. Rejected.
