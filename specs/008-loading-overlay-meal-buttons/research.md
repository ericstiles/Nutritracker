# Research: Loading Overlay and Meal Quick-Link Buttons

**Feature**: 008-loading-overlay-meal-buttons | **Date**: 2026-03-19

## Research Task 1: Loading Overlay — Current Architecture

### Problem

`textLoadingTotals` is a `TextView` sitting as a sibling to the `MaterialCardView` in a vertical `LinearLayout`. When it becomes `VISIBLE`, it occupies space and pushes the card down. When it becomes `GONE`, the card jumps back up.

### Current Code (DashboardActivity.java)

- `loadDailyTotals()` (line 284): sets `textLoadingTotals.setVisibility(View.VISIBLE)` before the async fetch
- Lines 294, 307, 313: sets `View.GONE` on completion, auth error, or general error
- Same pattern for `loadWeeklyTotals()` (lines 326, 344, 359, 365)

### Decision: Wrap the nutrition card in a FrameLayout; move loading text inside it

**Approach**: In `activity_dashboard.xml`, replace the `MaterialCardView` block with a `FrameLayout` that contains:
1. The `MaterialCardView` (unchanged, `match_parent` / `wrap_content`)
2. The `textLoadingTotals` TextView, now with `match_parent` width + height, centered gravity, and a semi-transparent background — so it floats on top of the card

The `FrameLayout` takes `match_parent` width and `wrap_content` height. Since the card is always rendered (never `GONE`), the layout is stable. The loading text appears on top without shifting anything.

**Java changes**: None — `textLoadingTotals` visibility is toggled exactly as before; only the XML position changes.

**Rationale**: Minimal change. No new views, no new Java, no layout restructuring beyond wrapping two elements in a `FrameLayout`. The `View.GONE` / `View.VISIBLE` toggle stays identical.

**Alternatives considered**:
- Make the card always visible and update values in-place while loading: rejected — requires disabling interaction and doesn't eliminate the flicker from value changes.
- Use a full-screen `ProgressBar` dialog: rejected — too heavy for a simple loading label; spec says "overlay of the words".

---

## Research Task 2: Meal Quick-Link Buttons — Flow and Pre-Selection

### Problem

The dashboard's Add Food button launches the food search flow. Meal selection happens in `FoodDetailActivity` via a chip group (`chipGroupMeal`) after a food is chosen. The meal buttons need to pre-select one of six `MealCategory` values when `FoodDetailActivity` opens.

### Existing MealCategory Enum

`MealCategory.java` defines: `BREAKFAST`, `SNACK_1`, `LUNCH`, `SNACK_2`, `DINNER`, `SNACK_3`

### Existing FoodDetailActivity Chip IDs

| Chip ID | MealCategory |
|---------|--------------|
| `chipBreakfast` | `BREAKFAST` |
| `chipSnack1` | `SNACK_1` |
| `chipLunch` | `LUNCH` |
| `chipSnack2` | `SNACK_2` |
| `chipDinner` | `DINNER` |
| `chipSnack3` | `SNACK_3` |

Chip setup is in `setupMealSelection()` (lines 111-130); a `Map<Integer, MealCategory>` maps chip IDs to enum values. The insert button validates `selectedMealCategory != null`.

### Decision: Add EXTRA_MEAL_CATEGORY to FoodDetailActivity; pass it through the search chain

**Flow**:
1. Dashboard meal button tapped → launches food search with `EXTRA_MEAL_CATEGORY = "meal_category"` (enum name string)
2. Food search passes the extra forward to `FoodDetailActivity` in its result intent
3. `FoodDetailActivity.onCreate()` reads `EXTRA_MEAL_CATEGORY`; if present, calls `setupMealSelection()` then pre-selects the matching chip and sets `selectedMealCategory`

**Rationale**: Passes the pre-selection through the existing intent chain without restructuring the flow. Backward-compatible — if the extra is absent, behavior is unchanged (no chip pre-selected).

**What changes**:
- `DashboardActivity`: six new `Button` references + click handlers that launch `MainActivity` with the meal extra (`btnAddFood` already uses `MainActivity`)
- `MainActivity`: reads `EXTRA_MEAL_CATEGORY` from its own intent and forwards it when launching `FoodDetailActivity`
- `FoodDetailActivity`: reads extra in `onCreate`, pre-selects chip

**Alternatives considered**:
- Skip the search and launch `FoodDetailActivity` directly from meal buttons: rejected — user still needs to pick a food; the search step is required.
- Store the selected meal in `SharedPreferences` and read it in `FoodDetailActivity`: rejected — global state for a transient UI selection is fragile.

---

## Research Task 3: Dashboard Layout — Meal Button Grid Placement

### Problem

The spec calls for a 2×3 grid of meal buttons styled like the existing full-width action buttons (Add Food, Edit Entries, Add to List). Where do they go in the vertical `LinearLayout`?

### Decision: Place the 2×3 grid above the existing full-width buttons, below the date selector

The existing full-width buttons remain. The meal grid is a `GridLayout` (2 columns, 3 rows) or a nested `LinearLayout` (3 horizontal rows of 2 buttons each) placed between the date selector spacer and the Add Food button.

Using nested `LinearLayout` rows (same pattern already used in the nutrition card and chip groups): each row is a horizontal `LinearLayout` with `layout_weight="1"` on each button, giving equal widths. This matches the existing code patterns without adding a new view type.

**Rationale**: Consistent with project's existing approach (chip groups use the same nested horizontal row pattern). No new dependencies.

---

## Summary of Decisions

| Topic | Decision | Risk |
|-------|----------|------|
| Loading overlay | Wrap card + loading in FrameLayout; loading text floats on top | None |
| Java loading changes | None — visibility toggle unchanged | None |
| Meal pre-selection | `EXTRA_MEAL_CATEGORY` passed via intent through search chain | Low |
| Meal button grid | 3 horizontal LinearLayout rows × 2 buttons, above full-width buttons | None |
| Button style | `style="@style/Widget.MaterialComponents.Button.OutlinedButton"` matching existing buttons | None |
