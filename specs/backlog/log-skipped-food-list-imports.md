# Log Skipped Food List Import Items

> **Status:** Backlog
> **Created:** 2026-06-05
> **Priority:** medium

## Overview

When importing food list items from Google Sheets, items skipped due to CONFLICT_IGNORE (e.g. duplicate names) are silently dropped. A `Log.i` statement would surface which items were skipped, aiding debugging when imports produce fewer items than expected.

## Problem Statement

`FoodListDao.importBatch()` uses `CONFLICT_IGNORE` to skip duplicate food list entries. When an item is skipped, there is no indication in the logs of which item was dropped or why. Developers and testers cannot tell whether a short import count is due to true duplicates or a data issue.

## Proposed Solution

In `FoodListDao.importBatch()`, when `db.insertWithOnConflict()` returns `-1` (indicating the row was skipped), emit `Log.i(TAG, "Skipped import: " + entry.getName())` so the item name appears in logcat.

## Acceptance Criteria

- [ ] When a food list item is skipped during import (rowId == -1), `Log.i` is called with the item's name
- [ ] Log tag is consistent with the class (e.g. `"FoodListDao"`)
- [ ] Successfully imported items are not logged (no noise for the happy path)
- [ ] Unit test verifies the skip path returns the correct inserted count

## Notes

- Target file: `app/src/main/java/com/nutritrack/app/db/FoodListDao.java`, method `importBatch()`
- Use `android.util.Log` — no new dependencies needed
