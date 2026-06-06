# Research: Automated Espresso UI Testing with Emulator

**Feature**: 046-espresso-ui-tests  
**Date**: 2026-06-05

## Finding 1: DashboardActivity Sign-In Redirect

**Decision**: The smoke test must handle two possible initial states.

**Rationale**: `DashboardActivity` checks for a Google account on launch. If no account is found it fires an intent to `AuthGuardActivity`, which shows a sign-in button. On the emulator (no Google account), the test will land on the sign-in screen, not the dashboard. The smoke test must assert on whichever screen is actually visible.

**Alternatives considered**:
- Launch `DashboardActivity` directly and assert dashboard elements — fails without an account
- Mock the auth guard — requires production code changes, violates the "test-only changes" constraint
- **Chosen**: Assert on what IS visible regardless of auth state: either `R.id.sign_in_button` or `R.id.meal_tabs_chipgroup` (or any other dashboard element)

## Finding 2: Existing Test Files Audit

| File | Status | Action |
|------|--------|--------|
| `DashboardActivityTest.java` | 2 `assertTrue(true)` placeholders; 2 auth tests already `@Ignore`d | Replace placeholders with real Espresso assertion |
| `SqliteRepositoryIntegrationTest.java` | In-memory SQLite (`SQLiteDatabase.create(null)`); no external deps | Verify passes — no changes expected |
| `SheetsEntryRepositoryIntegrationTest.java` | Pure model/static method tests; no Google Sheets calls | Verify passes — no `@Ignore` needed |
| `MainActivityTest.java` | Needs audit | Annotate any credential-dependent test with `@Ignore` |

## Finding 3: Espresso ViewInteraction Pattern for Auth Redirect

**Decision**: Use `onView(withId(...)).check(matches(isDisplayed()))` wrapped in a try/catch or use `ViewActions` with `Intents.init()` — simpler approach is to check for a known element that exists on whichever screen is rendered.

**Rationale**: `DashboardActivity` is the entry point. On a clean emulator it redirects to `AuthGuardActivity`. The smoke test can assert `R.id.sign_in_button` is displayed (the element shown by `AuthGuardActivity`) — this proves the app launched, the intent routing worked, and no crash occurred.

**Alternatives considered**:
- Stub the auth check with a test variant of `AuthGuard` — requires new production abstraction
- Use `Intents.intending()` to intercept the redirect — more complex, fragile
- **Chosen**: Assert `R.id.sign_in_button` is displayed after launching `DashboardActivity` — self-contained, no credentials, confirms the app starts and navigates correctly

## Finding 4: ActivityScenario vs ActivityTestRule

**Decision**: Use `ActivityScenario.launch()`.

**Rationale**: `ActivityTestRule` is deprecated as of Espresso 3.x. `ActivityScenario` is the current AndroidX API, is already imported in `build.gradle`, and handles lifecycle correctly.

## Finding 5: `@Ignore` Annotation Strategy

**Decision**: Use `@org.junit.Ignore("Requires live Google account — run manually")` on credential-dependent tests.

**Rationale**: Keeps tests in the codebase for manual regression use without blocking `connectedAndroidTest`. The reason string documents the dependency clearly.
