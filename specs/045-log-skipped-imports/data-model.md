# Data Model: Log Skipped Food List Imports

**Branch**: `045-log-skipped-imports` | **Date**: 2026-06-05

## Schema Changes

None. This feature adds observability only — no tables, columns, or indices are added or modified.

The existing `food_list` table unique constraint on `name` (enforced via `CONFLICT_IGNORE`) is the trigger condition for the new log output.
