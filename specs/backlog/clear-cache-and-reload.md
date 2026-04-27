# Clear Cache and Reload

> **Status:** Backlog
> **Created:** 2026-04-25
> **Priority:** high

## Overview

If food items are added outside of the app (e.g., directly in the Google Sheet), there is no clear way for the app to get triggered to load those changes. The food list cache becomes stale and the new items don't appear until the app is restarted or the cache naturally expires.

## Problem Statement

The app caches the food list locally for performance. When a user adds or edits food items directly in the Google Sheet (outside the app), the cached data is out of date. There is currently no user-accessible action to force a fresh reload of the food list from the sheet.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] User can trigger a manual cache clear and food list reload from within the app
- [ ] After reload, newly added food items appear in search results
- [ ] A loading indicator is shown during the reload
- [ ] The action is accessible without restarting the app

## Notes

<!-- Any open questions, dependencies, or considerations. -->
