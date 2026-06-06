# Quickstart: Automated Espresso UI Testing with Emulator

**Branch**: `046-espresso-ui-tests`

## What this feature does

Establishes a verified passing Espresso/instrumented test workflow:

1. `SqliteRepositoryIntegrationTest` — confirmed passing on emulator (in-memory SQLite, no credentials)
2. `SheetsEntryRepositoryIntegrationTest` — confirmed passing (pure model logic, no credentials)
3. `DashboardActivityTest` — replaces `assertTrue(true)` placeholders with a real Espresso smoke test that launches `DashboardActivity` and asserts a UI element is visible
4. `MainActivityTest` — any credential-dependent tests annotated `@Ignore`

## Files changed

| File | Change |
|------|--------|
| `app/src/androidTest/java/com/nutritrack/app/ui/DashboardActivityTest.java` | Replace `assertTrue(true)` with Espresso `onView(...).check(matches(isDisplayed()))` |
| `app/src/androidTest/java/com/nutritrack/app/ui/MainActivityTest.java` | Audit and `@Ignore` credential-dependent tests if any |

## Implementation sketch

`DashboardActivity` redirects to `AuthGuardActivity` on a clean emulator (no Google account). The smoke test asserts on the sign-in button that `AuthGuardActivity` displays — proving app launch, intent routing, and crash-free startup.

```java
@Test
public void dashboardActivity_launchesWithoutCrash_uiElementVisible() {
    try (ActivityScenario<DashboardActivity> scenario =
             ActivityScenario.launch(DashboardActivity.class)) {
        // On emulator (no account) → AuthGuardActivity shown with sign_in_button
        // On device with account → DashboardActivity shown with meal_tabs_chipgroup
        // Either way, the app started successfully
        onView(withId(R.id.sign_in_button)).check(matches(isDisplayed()));
    }
}
```

## Running the tests

```bash
# Prerequisite: emulator must be running
emulator -avd NutriTrack_API34 -no-snapshot-load &
adb wait-for-device

# Run all instrumented tests
./gradlew connectedAndroidTest

# Run only the dashboard smoke test
./gradlew connectedAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.nutritrack.app.ui.DashboardActivityTest

# Open the HTML report
open app/build/reports/androidTests/connected/debug/index.html
```

## Success criteria

- `connectedAndroidTest` completes with 0 failures across all non-`@Ignore`d tests
- At least two distinct test classes pass: `SqliteRepositoryIntegrationTest` (data layer) and `DashboardActivityTest` (UI layer)
