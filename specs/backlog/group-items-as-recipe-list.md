# Group Items Together as a Recipe List

> **Status:** Backlog
> **Created:** 2026-06-01
> **Priority:** high

## Overview

Allow users to group multiple food list items together into a named "recipe" or meal template. A recipe can then be selected as a single entry when logging food, automatically adding all constituent items and their combined nutritional values in one action.

## Problem Statement

Logging a meal that consists of multiple known ingredients requires adding each item individually. For frequently eaten combinations (e.g., a standard breakfast, a homemade salad, a protein shake), this is repetitive and slow. There is no way to save a multi-item combination and reuse it as a single food choice.

## Proposed Solution

Introduce a "Recipes" concept backed by the food list. A recipe is a named collection of (food item, serving count) pairs. When a user selects a recipe in the food logging flow, all constituent items are added as individual entries for that date/meal, and the totals (calories, protein, fat, carbs, fiber) reflect the full recipe.

## Acceptance Criteria

- [ ] User can create a named recipe by selecting one or more items from the food list with serving counts
- [ ] Recipe appears as a selectable option in the food logging search/choice flow
- [ ] Selecting a recipe adds all constituent items as individual food entries for the selected date and meal
- [ ] Nutritional totals on the dashboard reflect the full recipe after it is logged
- [ ] User can edit or delete an existing recipe
- [ ] A recipe with 1 item behaves identically to logging that item directly

## Notes

- Dependency: food list must be populated before recipes can be built from it
- Consider whether recipes are stored locally (SQLite) or synced to Google Sheets
- A recipe could share the `food_list` table structure with a `is_recipe` flag, or use a separate `recipes` + `recipe_items` join table
- UX entry point: could be a new "Recipes" tab in the food search, or a dedicated "Create Recipe" button in the food list screen
