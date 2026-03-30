# Quickstart: Auth Guard on App Start

## What This Feature Does

Ensures the app always shows the sign-in screen when no account session exists — at launch, after process death, and after sign-out. After sign-out the back stack is cleared so pressing back cannot return to the dashboard.

## How to Verify

1. Build and install: `bin/redeploy`
2. Sign out (menu → Sign Out) — verify sign-in screen appears
3. Press back — app should exit (not navigate back to dashboard)
4. Clear app data in Android Settings, relaunch — verify sign-in screen appears directly
5. Sign in — verify dashboard appears
6. Kill the app process (recent apps → swipe away), relaunch — verify dashboard appears (session still valid)
7. Sign out, then sign in again — verify dashboard appears (not a second sign-in prompt)

## Files Changed

| File | Change |
|------|--------|
| `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` | Fix `signOut()` to restart Activity with clear-task flags |
| `app/src/main/java/com/nutritrack/app/ui/MainActivity.java` | Fix null credential check to navigate to DashboardActivity |
| `app/src/androidTest/java/com/nutritrack/app/ui/DashboardActivityTest.java` | New Espresso tests for auth guard scenarios |
