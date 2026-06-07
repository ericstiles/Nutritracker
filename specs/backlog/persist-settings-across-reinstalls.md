# Persist Settings Data Across App Reinstalls

> **Status:** Backlog
> **Created:** 2026-06-06
> **Priority:** high

## Overview

Settings data related to daily calorie intake (body stats, goals, spreadsheet ID) should be preserved when a new version of the app is deployed. Currently all SharedPreferences are wiped on uninstall, so the user must re-enter their body stats, weight goal, protein goal, fiber goal, and spreadsheet ID every time the app is reinstalled or redeployed.

## Problem Statement

NutriTrack stores all user configuration in SharedPreferences (`nutritrack_settings`), which is local to the app installation. When a new APK is deployed and the app is reinstalled, this data is lost. The user must manually re-enter:

- Body stats (age, sex, weight, height, activity level) used for calorie target calculation
- Weight goal (maintain / lose X lb/wk)
- Protein and fiber goals
- Google Sheets spreadsheet ID

This is a recurring friction point during development and would affect any user who reinstalls the app.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

Options to evaluate:

1. **Android Auto Backup** — Enable Android's built-in backup of SharedPreferences to Google Drive (zero-code, opt-in via `android:allowBackup` + backup rules). Automatic restore on reinstall.
2. **Sync settings to Google Sheets** — Store settings as a named row/tab in the user's spreadsheet and reload on first launch if local prefs are empty.
3. **Export/import settings** — Allow the user to manually export settings to a file and reimport them.

Auto Backup is likely the lowest-effort path since `minSdk 26` guarantees it works.

## Acceptance Criteria

- [ ] Body stats (age, sex, weight, height, activity level) survive an app reinstall
- [ ] Weight goal survives an app reinstall
- [ ] Protein and fiber goals survive an app reinstall
- [ ] Spreadsheet ID survives an app reinstall
- [ ] Settings are loaded automatically on first open after reinstall (no manual action required)

## Notes

- `android:allowBackup="true"` may already be set in AndroidManifest — verify and add a `backup_rules.xml` to explicitly include `nutritrack_settings`
- Auto Backup requires the user to be signed into a Google account on the device (true for this app's use case)
- The spreadsheet ID backup is particularly important — it's the hardest to recover manually
