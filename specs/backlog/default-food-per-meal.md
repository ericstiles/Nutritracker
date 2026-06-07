# Set Default Food Items Per Meal

> **Status:** Backlog
> **Created:** 2026-06-07
> **Priority:** high

## Overview

Allow the user to designate food list items as defaults for specific meal slots (Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3). When a default is set, that food item appears automatically in the corresponding meal slot each day without the user having to search and add it manually.

## Problem Statement

Users who eat the same foods regularly (e.g., coffee at breakfast, a protein shake at Snack 1) must manually search and insert those items every single day. There is no way to say "always add X to Breakfast." This creates repetitive daily friction for predictable eating habits.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

Options to evaluate:

1. **Per-meal default list** — Each meal slot has a list of 0–N default food items (with a default serving count). When a new day is opened, defaults are pre-inserted into that day's entries automatically.
2. **Template meals** — A separate "meal template" screen lets the user define a template for each meal slot; applying the template inserts all items at once (manual trigger, not automatic).
3. **Hybrid** — Defaults are defined per-meal but the user can choose whether they auto-insert on new days or require a one-tap "apply defaults" button per meal.

A new `meal_defaults` table in SQLite would store `(meal_category, food_name, serving_count)` rows. The dashboard or entry flow would read this table when initializing a new date.

## Acceptance Criteria

- [ ] User can mark a food list item as a default for one or more meal slots
- [ ] Default serving count can be set independently per meal slot default
- [ ] Defaults appear automatically (or via one tap) when viewing a new date
- [ ] User can remove a default from a meal slot
- [ ] Existing manual entries for a date are not overwritten if defaults are applied again
- [ ] Defaults are stored locally in SQLite and survive app restarts

## Notes

- Should work with all 6 meal categories: Breakfast, Snack 1, Lunch, Snack 2, Dinner, Snack 3
- Needs UX thought: where does the user set defaults? In food list item detail? In a new "Meal Defaults" settings screen?
- Auto-insert vs manual-trigger is a key UX decision for clarification
- Consider interaction with the Recipes feature — a recipe could also be a meal default
