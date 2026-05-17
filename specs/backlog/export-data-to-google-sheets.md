# Export Data to Google Sheets

> **Status:** Backlog
> **Created:** 2026-05-16
> **Priority:** medium

## Overview

Allow users to export locally stored nutrition and workout data back to Google Sheets on demand, as an optional backup or data portability feature.

## Problem Statement

After migrating to local storage (feature 035), data lives only on the device. Users who want a cloud backup, want to share their data, or prefer to analyze it in Sheets have no way to get their data out.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] User can trigger a Sheets export from within the app (location TBD at spec time)
- [ ] All food entries, workout entries, and food list items are written to the user's Google Sheet
- [ ] Export requires Google Sign-In; users without a Google account can skip
- [ ] Export progress is shown and errors are reported clearly

## Notes

- Deferred from feature 035-local-database during clarification (2026-05-16)
- Requires Google Sign-In / Sheets API — scope carefully against 035 to avoid re-introducing the removed dependency prematurely
