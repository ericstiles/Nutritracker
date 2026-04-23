# Show Common Choices in Search Bar to Quickly Add to Meal

> **Status:** Backlog
> **Created:** 2026-04-23
> **Priority:** high

## Overview

Show meal-context-aware quick-pick suggestions in the food search screen before the user starts typing. For example, when opening Breakfast search, the user sees common breakfast foods (e.g., coffee creamer, bacon) as tappable chips or buttons. Tapping one immediately adds it to the meal without typing. Once the user starts typing, the suggestions disappear and normal search results take over.

## Problem Statement

Users frequently add the same foods to the same meals (e.g., coffee creamer every morning at breakfast). Today, they must type each food name every time. This friction slows down the logging experience, especially for high-frequency, predictable meal items.

## Proposed Solution

Display a small set of "common choices" suggestions (chips/buttons) in the food search screen when the search field is empty. Suggestions are meal-context-aware (different for Breakfast vs Lunch vs Dinner). When the user starts typing, the suggestions area collapses and search results render normally.

## Acceptance Criteria

- [ ] Common choices are shown in the food search screen when the search field is empty.
- [ ] Suggestions are meal-context-aware (Breakfast suggestions differ from Dinner suggestions).
- [ ] Tapping a suggestion immediately adds the food to the meal (same as selecting a search result).
- [ ] Once the user starts typing, suggestions disappear and search results display.
- [ ] If the user clears the search field, suggestions reappear.

## Notes

- How are "common choices" determined? Options: hardcoded per meal, derived from the user's most-frequently-logged foods per meal, or user-configurable. To be resolved at `/speckit.clarify`.
- Depends on the existing food search flow (`MainActivity` / `FoodDetailActivity`).
