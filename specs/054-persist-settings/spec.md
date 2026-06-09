# Feature Specification: Persist Settings Across App Reinstalls

**Feature Branch**: `054-persist-settings`
**Created**: 2026-06-08
**Status**: Draft
**Input**: User description: "Persist all settings across app reinstalls — body stats (age, sex, weight, height, activity level including sedentary), weight loss goal (how much to lose per week), protein goal, fiber goal, and spreadsheet ID should survive uninstall/reinstall automatically without user re-entry"

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Settings Survive an App Reinstall (Priority: P1)

After uninstalling and reinstalling NutriTrack, all user settings are automatically restored without the user having to re-enter them. The settings that must survive include:

- **Body stats**: age, sex, weight, height, activity level (e.g., Sedentary, Lightly Active, etc.)
- **Weight loss goal**: how much to lose per week (e.g., Maintain, Lose 0.5 lb/wk, Lose 1 lb/wk, etc.)
- **Nutrition goals**: daily protein target (g) and fiber target (g)
- **Spreadsheet ID**: the Google Sheets ID used for food list import

On first open after reinstall, the app loads these settings from backup storage and the user sees their existing values pre-filled — not the defaults.

**Why this priority**: This is the entire feature. Without it, every development deployment (and any future user reinstall) wipes all configuration, forcing time-consuming manual re-entry of 10+ fields.

**Independent Test**: Record current settings values. Uninstall and reinstall the app. Open the app and verify each setting is pre-filled with the previously saved value — no manual input required.

**Acceptance Scenarios**:

1. **Given** the user has configured body stats (age 35, female, 150 lbs, 5'6", Sedentary), **When** the app is uninstalled and reinstalled, **Then** the Settings screen shows those exact body stats without any re-entry.
2. **Given** the user has set a weight loss goal of "Lose 1 lb/wk", **When** the app is reinstalled, **Then** the weight loss goal is still "Lose 1 lb/wk" — not "Maintain Weight" (the default).
3. **Given** the user has set protein goal to 120g and fiber goal to 35g, **When** the app is reinstalled, **Then** both goals are restored to those values.
4. **Given** the user has a spreadsheet ID configured in Settings, **When** the app is reinstalled, **Then** the spreadsheet ID field is pre-filled and the app can import food data without requiring the user to re-enter the ID.
5. **Given** the app is installed fresh with no backup (first-ever install), **When** the user opens Settings, **Then** all fields show their default values — no error or crash occurs.
6. **Given** settings were successfully restored from backup, **When** the user opens the app for the first time after reinstall, **Then** a brief "Settings restored" message appears — confirming restoration happened without requiring the user to check the Settings screen.

---

### Edge Cases

- What if the backup is unavailable or the restore fails? → The app opens with default values; no crash. The user can re-enter settings normally.
- What if the backup contains a setting value that is no longer valid (e.g., an old activity level key removed in a future version)? → The invalid value is ignored and the default is used for that field only; all other fields still restore correctly.
- What if the user deliberately clears app data from Android Settings? → Settings are wiped as expected — this is an explicit user action, not a reinstall.
- What if the user signs into a different Google account after reinstall? → The backup is per-Google-account; if a different account is used, settings from that account's backup are restored (or defaults if no backup exists for that account).
- Are food entries and workout entries backed up too? → No — this feature covers **settings only**. Food entries, workout entries, and the food list (SQLite database) are out of scope.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Body stats (age, sex, body weight, height, activity level) MUST be automatically restored after an app reinstall without user action.
- **FR-002**: The weight loss goal (maintain / lose 0.5 lb/wk / lose 1 lb/wk / lose 1.5 lb/wk / lose 2 lb/wk) MUST be automatically restored after reinstall.
- **FR-003**: Nutrition goals (daily protein target in grams, daily fiber target in grams) MUST be automatically restored after reinstall.
- **FR-004**: The Google Sheets spreadsheet ID MUST be automatically restored after reinstall.
- **FR-005**: Settings restoration MUST happen automatically on first open after reinstall — no manual import action required from the user. When settings are successfully restored from backup, the app MUST briefly display a "Settings restored" confirmation message to the user on that first launch.
- **FR-006**: If no backup exists (fresh install), the app MUST open with default values and MUST NOT crash or show an error to the user.
- **FR-007**: The SQLite database (food entries, workout entries, food list) is explicitly out of scope — only SharedPreferences settings are covered by this feature. The calorie goal is excluded because it is derived from the backed-up body stats and does not need its own backup key.

### Key Entities

- **UserSettings**: The complete set of user-configurable values stored in `nutritrack_settings` SharedPreferences — body stats, weight goal, nutrition goals, spreadsheet ID. This is what gets backed up and restored.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: After reinstalling the app, a user can open the Settings screen and see all previously entered values present — zero re-entry required for any of the 10+ setting fields.
- **SC-002**: The time to recover from a reinstall drops from ~5 minutes (manually re-entering all settings) to under 30 seconds (app restores automatically on first open).
- **SC-003**: A fresh install (no backup) opens successfully with default values and no error messages — 100% crash-free on first install.

## Clarifications

### Session 2026-06-08

- Q: When settings are restored silently after a reinstall, should the user see any indication that their settings were recovered? → A: Show a brief "Settings restored" toast on first launch after restore
- Q: Should the calorie goal (if stored as a separate SharedPreferences value) be included in the backup? → A: No — calorie goal is derived from body stats, which are already backed up; no separate calorie goal key to include

## Assumptions

- The device is signed into a Google account (required for Android Auto Backup to Google Drive — this is standard for any device that uses the app's Google Sheets integration).
- Android Auto Backup (via `android:allowBackup` and a `backup_rules.xml` file) is the implementation approach — it requires zero user action and restores automatically on reinstall.
- The current `minSdk` supports Auto Backup (requires API 23+; confirmed by the Google Sheets integration already requiring Play Services).
- Only the `nutritrack_settings` SharedPreferences file is included in the backup rules; all other app data (SQLite database) is excluded.
- `android:allowBackup` may already be set to `true` in the manifest — the implementation adds explicit backup rules to ensure the correct file is included and nothing unintended is backed up.
