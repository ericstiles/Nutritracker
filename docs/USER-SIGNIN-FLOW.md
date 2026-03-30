# User Sign-In Flow

Documents the app launch flow covering authentication and Sheets ID setup gates.

## Flow Diagram

```mermaid
flowchart TD
    A([App Opens]) --> B{Signed in?}

    B -- No --> C[Show Sign-In Screen]
    C --> D[User taps Sign In]
    D --> E[Google Account Picker]
    E --> F{Sign-in\nsuccessful?}
    F -- No --> C
    F -- Yes --> G[Credential set]

    B -- Yes --> G

    G --> H{Sheets ID\nsaved?}

    H -- Yes --> I[Show Dashboard]
    I --> J([Done])

    H -- No --> K[Open Settings\nin Setup Mode]
    K --> L[Show message:\nSheets ID required]
    L --> M{User action?}

    M -- Presses Back --> N[App goes to\nbackground]
    N --> O([Never reaches\nDashboard])

    M -- Enters ID\n& taps Save --> P[Save Sheets ID\nto SharedPreferences]
    P --> Q[Clear back stack\nOpen DashboardActivity]
    Q --> I

    style O fill:#ffcccc,stroke:#cc0000
    style J fill:#ccffcc,stroke:#00aa00
    style N fill:#fff3cd,stroke:#cc8800
```

## Step-by-Step Description

### Gate 1 — Authentication

1. `DashboardActivity.onCreate()` calls `GoogleSignIn.getLastSignedInAccount()`
2. **Not signed in** → sign-in screen shown; user taps Sign In → Google account picker
3. **Signed in** (or after successful sign-in) → credential set on `MainActivity.sharedCredential`

### Gate 2 — Sheets ID

4. `onSignedIn()` calls `SettingsActivity.getSpreadsheetId()`
5. **ID present** → dashboard shown normally
6. **ID missing** → SettingsActivity launched with `EXTRA_FROM_SETUP=true`; back stack cleared

### Setup Mode (SettingsActivity)

- Message displayed: *"A Sheets spreadsheet ID is required to use the app"*
- **Back pressed** → app goes to background; dashboard is never reached
- **ID entered + Save tapped** → ID written to SharedPreferences; DashboardActivity launched with cleared back stack

## Key Invariants

| Invariant | Enforced by |
|-----------|-------------|
| Dashboard never shown without a signed-in account | `DashboardActivity.onCreate()` auth check |
| Dashboard never shown without a Sheets ID | `DashboardActivity.onSignedIn()` setup guard |
| Back-press from setup Settings never reaches dashboard | `SettingsActivity.onBackPressed()` → `moveTaskToBack(true)` |
| After setup completes, Settings is not in the back stack | `FLAG_ACTIVITY_CLEAR_TASK` on both redirects |

## Related Specs

- **018-auth-guard-start** — Sign-in guard and sign-out back-stack clearing
- **019-sheets-setup-guard** — Sheets ID gate and SettingsActivity setup mode
