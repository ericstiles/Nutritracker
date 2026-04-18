# Spec 023: Add Food UX Fixes

> **Status:** Backlog
> **Created:** 2026-04-15
> **Priority:** medium

# Spec 023: Add Food UX Fixes

## Problem

Two UX issues on the Add Food screen:

1. **No auto-focus on search bar** — when the screen opens the user must tap the search bar before typing. The keyboard is not shown and focus is not placed automatically.

2. **Add Food button shifts position** — the button is the last item in the list. When no food has been added it sits at the bottom of the screen, but as items are added the button moves up to sit just below the last item. This causes the button to appear in an unpredictable location depending on how many items are in the list.

## Solution

1. **Auto-focus search bar on open** — when the Add Food screen opens, automatically focus the search bar and show the keyboard so the user can start typing immediately.

2. **Pin button to bottom** — remove the button from the inline list and anchor it to the bottom of the screen. The scrollable item list fills the space between the search bar and the pinned button. The button stays in the same position regardless of list length.

## Behaviour Details

- Search bar receives focus and the soft keyboard appears as soon as the screen is shown (no user tap required).
- The confirm button is rendered outside the scrollable list, fixed to the bottom edge of the screen.
- When the keyboard is visible the button sits just above the keyboard.
- Scrolling the item list does not move the button.
