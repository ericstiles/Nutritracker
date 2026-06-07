# Default Value of Food List

> **Status:** Backlog
> **Created:** 2026-06-07
> **Priority:** high

## Overview

Each food list item should have a configurable default serving value. When a user opens a food item to insert it (e.g., tapping "Coffee"), the serving count field should pre-populate with a user-defined default rather than always starting at 1.0. This eliminates repetitive tapping of the plus/minus stepper for foods with predictable serving amounts.

## Problem Statement

Currently, every food item opens with a serving count of 1.0 (or the food's default serving size if set). Users who consistently insert a food with the same non-default serving count must tap the stepper multiple times on every insert. For example, a user who always logs 8 servings of coffee has to tap plus 7 times each time — a friction point for daily use.

## Proposed Solution

Add a per-food configurable default serving count, editable from `FoodDetailActivity` similar to how quick pick meal slots are toggled. When the user opens a food detail screen, the serving field initializes to this stored default instead of 1.0. The default should be stored persistently (SQLite or alongside the food list entry) and editable at any time.

## Acceptance Criteria

- [ ] Each food item can have a user-set default serving count
- [ ] Opening a food detail pre-populates the serving count with the stored default
- [ ] The default is editable from the food detail screen (similar to quick picks toggle)
- [ ] If no default is set, behavior falls back to the existing default (1.0 or food's default serving)
- [ ] Default persists across app restarts

## Notes

- The existing `food_list` table already has a `default_servings` column — check if this can be repurposed or if a separate per-user preference is needed
- UI entry point: a serving count input in the Quick Picks section of `FoodDetailActivity`, or a dedicated "Set Default Servings" field
- Should work for all foods, not just quick picks
