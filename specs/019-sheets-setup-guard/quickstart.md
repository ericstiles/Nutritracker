# Quickstart: Setup Guard Verification

**Branch**: `019-sheets-setup-guard`

## Prerequisites

- Android emulator or physical device connected
- App installed via `./gradlew installDebug`

---

## Verification Steps

### Step 1 — First-run redirect (no Sheets ID)

1. Clear app data: Settings → Apps → NutriTrack → Storage → Clear Data
2. Launch NutriTrack
3. Sign in with a Google account
4. **Expected**: Settings screen appears immediately after sign-in (not the dashboard)
5. **Expected**: A message is shown explaining that a Sheets ID is required

### Step 2 — Back press during setup does not reach dashboard

1. Immediately after step 1 (Settings screen shown, no ID saved yet)
2. Press the device back button
3. **Expected**: The app goes to the background or exits — the dashboard is never shown

### Step 3 — Save Sheets ID reaches dashboard (clears back stack)

1. From the forced-setup Settings screen, enter a valid Sheets spreadsheet ID
2. Tap Save
3. **Expected**: Dashboard appears
4. Press back
5. **Expected**: App exits (dashboard back stack is clear — Settings is not behind it)

### Step 4 — Returning user goes directly to dashboard

1. Launch NutriTrack with a Sheets ID already saved (from step 3)
2. **Expected**: Dashboard appears directly without any setup screen

### Step 5 — Sign out + sign in uses saved Sheets ID

1. From the dashboard, sign out
2. Sign back in
3. **Expected**: Dashboard appears directly (Sheets ID is still saved)

### Step 6 — Normal Settings navigation unchanged

1. From the dashboard, tap Settings
2. Make any change and tap Save
3. **Expected**: Returns to dashboard normally (back stack intact)
4. Press back
5. **Expected**: Dashboard is visible (Settings is gone from back stack after finish())
