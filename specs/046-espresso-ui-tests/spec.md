# Feature Specification: Automated Espresso UI Testing with Emulator

**Feature Branch**: `046-espresso-ui-tests`  
**Created**: 2026-06-05  
**Status**: Draft  
**Input**: User description: "automated-testing-with-emulator-running"

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Verified Passing Instrumented Test Suite (Priority: P1)

A developer runs the instrumented test command against a connected emulator and sees at least one test suite pass end-to-end. This establishes that the test infrastructure is healthy: the app installs, the database initialises, and assertions against real Android SQLite succeed.

**Why this priority**: Without at least one verified passing instrumented test, there is no confidence that UI or integration regressions will be caught. This is the baseline gate before any further Espresso coverage is added.

**Independent Test**: Run the instrumented test command with a connected emulator and observe a green result with at least one passing test class.

**Acceptance Scenarios**:

1. **Given** an emulator is running and the app is not installed, **When** the instrumented test command is executed, **Then** the app builds, installs, and at least one test class completes with all tests passing.
2. **Given** the test suite runs against a fresh database, **When** the SQLite integration test exercises food entry persistence, **Then** entries saved during the test are retrieved correctly and assertions pass.
3. **Given** the instrumented test command completes successfully, **When** the developer opens the test report, **Then** a human-readable HTML report is available showing test names, pass/fail status, and execution time.

---

### User Story 2 — UI Smoke Test for Core Navigation (Priority: P2)

A developer can run at least one Espresso UI test that launches the Dashboard activity, verifies key UI elements are visible, and confirms the app does not crash on startup.

**Why this priority**: Integration tests verify the data layer; a UI smoke test verifies that the Activity wiring, layouts, and basic navigation are not broken by a code change.

**Independent Test**: Run the Dashboard UI test in isolation and observe it pass without the emulator crashing or displaying an error screen.

**Acceptance Scenarios**:

1. **Given** the emulator is running and the app is installed, **When** the Dashboard UI test launches the activity, **Then** the main navigation elements (meal chips, date display, navigation buttons) are visible on screen.
2. **Given** the Dashboard is displayed, **When** no user interaction occurs, **Then** the app remains stable for the duration of the test with no crash or ANR.

---

### Edge Cases

- What happens if the emulator is not running when the test command is issued? The build fails with a clear "no devices" error — not a silent pass.
- What happens if a test leaves data in the database that affects a subsequent test? Each test class must manage its own setup and teardown to ensure isolation.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: At least one instrumented test class MUST pass completely when run against a connected emulator with no manual intervention beyond starting the emulator. Tests that require external credentials (e.g., Google Sheets auth) MUST be annotated to skip automatically rather than fail.
- **FR-002**: The SQLite integration test MUST exercise the full round-trip: insert a record, retrieve it, assert correctness — using the real on-device database engine.
- **FR-003**: At least one Espresso UI test MUST launch the Dashboard activity and assert that core UI elements are visible without crashing.
- **FR-004**: Each test class MUST be independently runnable — no shared mutable state between test classes that causes order-dependent failures.
- **FR-005**: The test suite MUST produce a human-readable report showing which tests passed, which failed, and execution time per test.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Running the instrumented test command against a connected emulator produces a result of 0 failures across all test classes that are executed — verifiable from the test report.
- **SC-002**: At least two distinct test classes pass: one covering the data persistence layer and one covering UI rendering — confirming coverage at both layers.
- **SC-003**: A developer unfamiliar with the project can follow the existing README runbook, start the emulator, and get a green test run within 10 minutes.

## Clarifications

### Session 2026-06-05

- Q: How should instrumented tests that require live Google Sheets credentials be handled? → A: Annotate them with `@Ignore` and document the reason — keeps placeholders in the codebase without blocking the green run.

## Assumptions

- The emulator AVD `NutriTrack_API34` is already configured and bootable — no AVD creation is required.
- The runbook (emulator start commands, test invocation, report location) already exists in the README Development Notes and does not need to be rewritten.
- The scope is limited to making existing tests pass and adding one UI smoke test — not writing comprehensive Espresso coverage for all screens.
- Tests requiring live Google Sheets credentials (e.g., `SheetsEntryRepositoryIntegrationTest`) are annotated `@Ignore` with a comment explaining the credential dependency. SC-001's "0 failures" applies only to non-ignored tests.
