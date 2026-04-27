# Show Restaurant Names as a Choice

> **Status:** Backlog
> **Created:** 2026-04-26
> **Priority:** medium

## Overview

Add restaurant names as selectable filter choices in the food search screen. Tapping a restaurant name narrows the list to only food items associated with that restaurant.

## Problem Statement

When searching for food items, users have no quick way to browse by restaurant. Finding all McDonald's items, for example, requires scrolling or typing partial names. A restaurant-level filter would reduce friction for users who frequently log meals from the same restaurant.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

Display restaurant names as tappable chips or list choices (similar to meal-context quick-pick). Selecting a restaurant filters the visible food list to items whose restaurant field matches that name. The restaurant values are derived from the existing food list data.

## Acceptance Criteria

- [ ] Restaurant names are extracted from the food list and shown as selectable choices
- [ ] Selecting a restaurant filters the food search results to items under that restaurant
- [ ] Deselecting (or tapping again) clears the restaurant filter and shows all items
- [ ] If a food item has no restaurant name, it is not shown when a restaurant filter is active

## Notes

<!-- Any open questions, dependencies, or considerations. -->
- Needs to align with how restaurant names are currently stored in the food list (column/field TBD)
- Consider how this interacts with existing meal-context quick-pick suggestions
