# Feature Specification: Espresso End-to-End Authentication Test Infrastructure

**Feature Branch**: `023-espresso-e2e-auth`
**Created**: 2026-03-31
**Status**: Draft
**Input**: User description: "Espresso integration test infrastructure: Enable Espresso tests that currently require Google Sign-In and a real Sheets ID to run end-to-end."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Run Previously @Ignored UI Tests with Real Auth (Priority: P1)

A developer connects a device or emulator, runs the instrumented test suite, and tests that were previously skipped due to missing Google credentials now execute against a real Google account and a real spreadsheet — verifying the full UI flow from sign-in through data display.

**Why this priority**: The entire point of this feature. Without it, critical UI flows (search, dashboard, food add) are never tested end-to-end. Silent regressions can ship undetected.

**Independent Test**: Un-@Ignore one previously skipped test (e.g., `searchField_isDisplayed`), run the suite on a connected device, and confirm it passes without manual sign-in intervention.

**Acceptance Scenarios**:

1. **Given** a connected device with test credentials configured, **When** the instrumented test suite runs, **Then** tests that previously required sign-in execute and produce pass/fail results rather than being skipped
2. **Given** a test that navigates to the search screen, **When** it runs with real auth, **Then** the search field is visible and interactive without being redirected to the sign-in screen
3. **Given** valid test credentials and a known spreadsheet, **When** a test loads the food list, **Then** the list populates with real data from the sheet

---

### User Story 2 — Credentials Kept Out of Source Control (Priority: P2)

A developer sets up test credentials once using a local configuration mechanism. Those credentials are never committed to the repository. Other developers on the team follow the same setup process using their own credentials.

**Why this priority**: Leaking OAuth tokens or spreadsheet IDs into source control is a security risk. The setup must be reproducible without embedding secrets in code.

**Independent Test**: Verify the credential configuration file is listed in `.gitignore` and is absent from `git status` after setup. Confirm tests still pass after a fresh clone that lacks the credential file — they should skip gracefully rather than fail with a crash.

**Acceptance Scenarios**:

1. **Given** a credential configuration file on disk, **When** `git status` is checked, **Then** the file does not appear as a tracked or untracked file
2. **Given** a fresh clone with no credential file present, **When** the instrumented test suite runs, **Then** auth-dependent tests are skipped gracefully (not crashed) with a clear reason logged
3. **Given** credential file present, **When** tests run, **Then** credentials are loaded automatically with no manual intervention required during the test run

---

### User Story 3 — Isolated Test Spreadsheet (Priority: P3)

Tests run against a dedicated test spreadsheet that is separate from any real user data. Test data can be reset to a known state before each run, ensuring tests are repeatable and don't corrupt production data.

**Why this priority**: Without isolation, tests that write data (food entries, cleanup) would corrupt a real user's sheet, making them unsafe to run repeatedly.

**Independent Test**: Run a test that adds a food entry, then verify the entry appears in the test sheet only, not in any production sheet.

**Acceptance Scenarios**:

1. **Given** a test that writes data, **When** it runs, **Then** writes go to the designated test spreadsheet, not to any production sheet
2. **Given** a known test spreadsheet state, **When** tests begin, **Then** any setup/teardown logic restores the sheet to a predictable baseline

---

### Edge Cases

- What happens when no credential file is present — auth-dependent tests skip with a logged explanation, suite does not crash
- What happens when the credential file exists but contains invalid or expired credentials — tests fail with a clear auth error message, not a generic crash
- What happens when the test spreadsheet is unavailable (network issue, wrong ID) — tests fail with a descriptive network/access error
- What happens when multiple developers each have their own credential files — each runs against their own test sheet; no shared mutable state

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The test infrastructure MUST provide a mechanism to supply a Google account credential and spreadsheet ID to the instrumented test suite without hardcoding them in source files
- **FR-002**: The credential configuration MUST be excluded from version control so it is never committed to the repository
- **FR-003**: When credential configuration is absent, auth-dependent tests MUST be skipped gracefully with a descriptive reason, not crash the suite
- **FR-004**: When credential configuration is present, previously @Ignored auth-dependent tests MUST execute against real infrastructure (real account, real sheet)
- **FR-005**: The test infrastructure MUST use a dedicated test spreadsheet, separate from any production sheet, to prevent data contamination
- **FR-006**: Setup documentation MUST describe how a developer configures credentials for their own environment in a single sitting
- **FR-007**: The credential loading mechanism MUST be available to all instrumented tests in the suite without per-test boilerplate

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of previously @Ignored auth-dependent tests execute (pass or fail with a meaningful result) when credentials are configured — zero tests remain permanently skipped due to missing auth
- **SC-002**: Zero credential or spreadsheet ID values appear in any committed file in the repository
- **SC-003**: A developer with no prior setup can follow the documentation and have auth-dependent tests running in under 15 minutes
- **SC-004**: Tests are fully repeatable — running the suite twice in succession produces the same results with no side effects left in the test spreadsheet between runs

## Assumptions

- Tests run on a physical device or emulator with network access; offline-only environments are out of scope
- Each developer provides their own Google account and creates their own test spreadsheet; there is no shared team test account
- The existing @Ignore annotations will be removed as part of this feature once the auth infrastructure is in place
- Credential setup is a one-time per-developer activity; no CI/CD integration is in scope for this spec (CI secrets management is a separate concern)
