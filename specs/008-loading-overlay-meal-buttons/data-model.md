# Data Model: Loading Overlay and Meal Quick-Link Buttons

**Feature**: 008-loading-overlay-meal-buttons | **Date**: 2026-03-19

## No New Persistent Entities

This feature introduces no new data storage or persistent entities. The meal category selection is transient UI state passed via intent extras.

## Intent Extra

**`EXTRA_MEAL_CATEGORY`** (`"meal_category"`)

- **Type**: `String` (serialized `MealCategory` enum name, e.g., `"BREAKFAST"`, `"SNACK_1"`)
- **Direction**: DashboardActivity → food search activity → FoodDetailActivity
- **Optional**: Yes — if absent, no meal is pre-selected (existing behavior)
- **Validation**: Deserialized with `MealCategory.valueOf()`; invalid values fall back to no pre-selection

## Existing Entity Referenced

**`MealCategory`** (enum, unchanged)

| Value | Display Label |
|-------|---------------|
| `BREAKFAST` | Breakfast |
| `SNACK_1` | Snack 1 |
| `LUNCH` | Lunch |
| `SNACK_2` | Snack 2 |
| `DINNER` | Dinner |
| `SNACK_3` | Snack 3 |
