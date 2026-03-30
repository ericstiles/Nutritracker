# Research: Setup Guard — Sheets ID Check After Sign-In

**Branch**: `019-sheets-setup-guard`
**Date**: 2026-03-30

---

## Decision 1: Where to insert the Sheets ID check

**Decision**: Add the check in `DashboardActivity.onSignedIn()`, immediately after the credential is set and before `showDashboard()` is called.

**Rationale**: `onSignedIn()` is the single convergence point for both the initial sign-in flow and any future sign-in resume. The auth guard (spec 018) already ensures the user is signed in before `onSignedIn()` fires. Inserting the Sheets ID check there keeps all post-auth routing in one place.

**Alternatives considered**:
- Checking in `showDashboard()` — rejected: `showDashboard()` is called from more contexts and mixing navigation redirection into it would violate single responsibility.
- Checking on `onCreate()` before sign-in — rejected: spec dependency states this guard runs only after auth is confirmed.

---

## Decision 2: How to detect a missing Sheets ID

**Decision**: Use the existing `SettingsActivity.getSpreadsheetId(context)` static helper, which returns `null` if no value is stored. Check `== null || .isEmpty()`.

**Rationale**: This is the exact method used by `SheetsEntryRepository` and `SheetsFoodRepository` to retrieve the ID. Using the same method ensures the guard and the data layer agree on what "no ID" means. No new storage mechanism is introduced (FR-006).

**Alternatives considered**:
- Reading SharedPreferences directly — rejected: would duplicate logic already encapsulated in the static helper.

---

## Decision 3: How to communicate setup mode to SettingsActivity

**Decision**: Pass a boolean intent extra `"from_setup" = true` when launching SettingsActivity from the guard. SettingsActivity reads this in `onCreate()` and activates setup mode.

**Rationale**: Minimal contract change. SettingsActivity already exists and handles the spreadsheet ID field. Adding a flag is the least invasive way to alter its behavior for the forced-setup case.

**Alternatives considered**:
- A new SetupActivity — rejected: spec FR-006 explicitly prohibits new screens. The existing Settings screen must be reused.
- Using a static flag on SettingsActivity — rejected: static state is harder to test and survives across unexpected Activity restarts.

---

## Decision 4: Back-press behavior in forced-setup mode

**Decision**: Override `onBackPressed()` in SettingsActivity when `from_setup=true` to call `moveTaskToBack(true)` (sends the app to background without reaching the dashboard) instead of `finish()`.

**Rationale**: FR-005 requires that pressing back from the forced-setup Settings screen never reaches the dashboard. Since SettingsActivity was launched with `FLAG_ACTIVITY_CLEAR_TASK` from the guard, there is no dashboard Activity in the back stack — calling `moveTaskToBack(true)` correctly exits to the home screen without violating this requirement. Alternatively, `finishAffinity()` would close the entire app.

**Alternatives considered**:
- `finishAffinity()` — also valid; exits the app entirely. `moveTaskToBack(true)` is slightly more user-friendly as the app is still in the recent apps list.

---

## Decision 5: Navigation after Sheets ID is saved in setup mode

**Decision**: When SettingsActivity is in setup mode and the user saves a Sheets ID, navigate to `DashboardActivity` using `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`, then call `finish()`.

**Rationale**: FR-004 requires clearing the back stack so the user cannot navigate back to the forced-setup Settings screen. This is the same pattern used for sign-out in spec 018.

**Alternatives considered**:
- Just calling `finish()` after save in normal mode — insufficient; this leaves the SettingsActivity in the back stack.

---

## Existing Code Reference

| Item | Value |
|------|-------|
| Prefs file | `"nutritrack_settings"` |
| Sheets ID key | `"spreadsheet_id"` |
| Retrieval method | `SettingsActivity.getSpreadsheetId(Context)` — returns null if unset |
| Sign-in convergence point | `DashboardActivity.onSignedIn(GoogleSignInAccount)` |
| Credential storage | `MainActivity.sharedCredential` (static, set in `onSignedIn()`) |
| SettingsActivity launched from | `DashboardActivity` (plain intent, no extras currently) |
| SettingsActivity back nav | `onSupportNavigateUp()` → `finish()` |
| SettingsActivity save flow | Reads ID, saves it, calls `finish()` |
