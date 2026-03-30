# Implementation Plan: Setup Guard — Sheets ID Check

**Branch**: `019-sheets-setup-guard` | **Date**: 2026-03-30 | **Spec**: [spec.md](spec.md)

---

## Summary

After the user signs in, check whether a Google Sheets spreadsheet ID is saved. If not, redirect to SettingsActivity in "setup mode" before showing the dashboard. Setup mode prevents back-navigation to the dashboard, shows an explanatory message, and navigates to the dashboard (with a cleared back stack) once the user saves a Sheets ID.

Two files change: `DashboardActivity.java` (add Sheets ID check in `onSignedIn()`) and `SettingsActivity.java` (add setup-mode behavior via intent extra). No new screens, no new storage.

---

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Android SDK, Play Services Auth (GoogleSignIn), SharedPreferences
**Storage**: SharedPreferences (`"nutritrack_settings"`, key `"spreadsheet_id"`)
**Testing**: JUnit 4, Espresso (instrumented)
**Target Platform**: Android (min SDK per existing project)
**Project Type**: Mobile app
**Performance Goals**: N/A — this is a navigation/guard change with no performance impact
**Constraints**: Must reuse existing SettingsActivity (no new screens per spec FR-006); must use existing `spreadsheet_id` SharedPreferences key (FR-006)
**Scale/Scope**: 2 files changed, ~20 lines of new code

---

## Constitution Check

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD | ✓ PASS | 5 acceptance scenarios defined in spec; all covered by implementation |
| SOLID — Single Responsibility | ✓ PASS | Guard logic in `onSignedIn()` (routing); setup behavior in SettingsActivity (UI logic) |
| SOLID — Open/Closed | ✓ PASS | SettingsActivity extended via intent extra, not modified for normal flow |
| TDD | ✓ PASS | Tests written and confirmed failing before implementation |
| No new storage | ✓ PASS | Uses existing `spreadsheet_id` key in `"nutritrack_settings"` prefs |
| No new screens | ✓ PASS | SettingsActivity reused with setup-mode flag |

---

## Project Structure

### Documentation (this feature)

```text
specs/019-sheets-setup-guard/
├── plan.md              ← this file
├── research.md          ← Phase 0 decisions
├── quickstart.md        ← manual verification guide
├── checklists/
│   └── requirements.md  ← spec quality checklist
└── tasks.md             ← Phase 2 output (/speckit.tasks)
```

### Source Code Changes

```text
app/src/main/java/com/nutritrack/app/ui/
├── DashboardActivity.java     ← ADD: Sheets ID check in onSignedIn()
└── SettingsActivity.java      ← ADD: setup-mode intent extra + behavior

app/src/androidTest/java/com/nutritrack/app/ui/
└── SettingsActivityTest.java  ← NEW: Espresso tests for setup mode
```

---

## Implementation Design

### DashboardActivity — `onSignedIn()` change

After `MainActivity.sharedCredential = credential` and before `showDashboard()`:

```java
// Setup guard: require Sheets ID before showing dashboard
String sheetsId = SettingsActivity.getSpreadsheetId(this);
if (sheetsId == null || sheetsId.isEmpty()) {
    Intent intent = new Intent(this, SettingsActivity.class);
    intent.putExtra(SettingsActivity.EXTRA_FROM_SETUP, true);
    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    startActivity(intent);
    finish();
    return;
}
```

### SettingsActivity — setup-mode additions

1. **Constant**: `public static final String EXTRA_FROM_SETUP = "from_setup";`

2. **Field**: `private boolean fromSetup;`

3. **onCreate()**: Read extra, show setup message if present
   ```java
   fromSetup = getIntent().getBooleanExtra(EXTRA_FROM_SETUP, false);
   if (fromSetup) {
       textSetupMessage.setVisibility(View.VISIBLE);
   }
   ```

4. **btnSave listener**: After saving, if `fromSetup`, navigate to dashboard with clear-task flags instead of `finish()`:
   ```java
   if (fromSetup) {
       Intent intent = new Intent(this, DashboardActivity.class);
       intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
       startActivity(intent);
       finish();
   } else {
       finish();
   }
   ```

5. **Back navigation**: Override `onBackPressed()` (and `onSupportNavigateUp()`) to call `moveTaskToBack(true)` when `fromSetup == true`.

### Layout change: `activity_settings.xml`

Add a `TextView` (`textSetupMessage`) with text "A Sheets spreadsheet ID is required to use the app", initially `visibility="gone"`. Shown when `fromSetup = true`.

---

## Complexity Tracking

No constitution violations. Implementation is minimal: 2 files, ~25 lines of new code.
