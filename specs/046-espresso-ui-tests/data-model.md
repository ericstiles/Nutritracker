# Data Model: Automated Espresso UI Testing with Emulator

**Feature**: 046-espresso-ui-tests  
**Date**: 2026-06-05

## No Schema Changes

This feature is test-only. No new tables, columns, or migrations are required.

All test state is either:
- **In-memory** (`SQLiteDatabase.create(null)` in `SqliteRepositoryIntegrationTest`) — discarded after each test class
- **Activity lifecycle** — `ActivityScenario` creates and destroys the activity per test
- **Ignored** — credential-dependent tests annotated `@Ignore` and not executed

The existing schema (V1 + V2 migrations) is exercised read-only by the instrumented integration tests.
