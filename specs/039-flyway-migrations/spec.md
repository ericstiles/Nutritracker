# Feature Specification: Database Schema Migration Management

**Feature Branch**: `039-flyway-migrations`
**Created**: 2026-05-28
**Status**: Draft
**Input**: User description: "implement flyway"

## Overview

The app currently manages its SQLite schema with a single hand-written upgrade block. As the schema evolves over time (new tables, new columns, indexes), this approach becomes error-prone: migrations are scattered inline, there is no record of which migrations have run, and adding a new migration requires editing existing production code. This feature introduces a structured, versioned migration system — inspired by Flyway — that applies schema changes automatically on startup, tracks applied migrations, and makes it safe to add future changes without touching previously deployed code.

## Clarifications

### Session 2026-05-28

- Q: When a migration fails at launch, what does the user see? → A: Show a one-button error dialog ("App failed to start. Please reinstall.") then force-close; also write full diagnostic detail to the system log.
- Q: If a migration is registered with a version number lower than the highest already-applied version, what should happen? → A: Hard error at startup — show error dialog, log the out-of-order version conflict, force-close. Out-of-order versions are never allowed (matches Flyway's default behavior).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - App Upgrades Without Data Loss (Priority: P1)

A user installs an app update. Their existing food entries, workout logs, and food list are all intact after the update, even though the database schema has changed.

**Why this priority**: Data preservation on upgrade is the most critical user-facing guarantee. Any schema change that destroys data is a regression regardless of correctness.

**Independent Test**: Install the app, add food entries and workouts, upgrade to a version with a new schema version, verify all previously entered data is still present and readable.

**Acceptance Scenarios**:

1. **Given** a user has existing data at schema version 1, **When** the app is upgraded and the database is opened, **Then** all existing rows in all tables are still accessible and unmodified.
2. **Given** a new column is added to an existing table, **When** a user with old data opens the app, **Then** existing rows have a default value for the new column and no data is lost.
3. **Given** a new table is added, **When** a user with old data opens the app, **Then** existing tables and their data are unaffected.

---

### User Story 2 - Migration History is Tracked (Priority: P2)

A developer (or automated test) can inspect the database and see which migrations have been applied, including their version numbers and the date they were applied.

**Why this priority**: Without a migration history, there is no reliable way to know what state a given user's database is in, making debugging upgrade issues very difficult.

**Independent Test**: After the app opens on a fresh install or upgrade, query the migration history and confirm the applied versions and timestamps match what was expected.

**Acceptance Scenarios**:

1. **Given** the app is installed fresh, **When** the first launch completes, **Then** the migration history contains one entry for the initial schema (version 1) with a timestamp.
2. **Given** a migration to version 2 exists, **When** the app is upgraded and opened, **Then** the migration history contains an entry for version 2, and the version 1 entry is still present.
3. **Given** the migration history already contains version 2, **When** the app is opened again without an upgrade, **Then** no duplicate migration history entry is created.

---

### User Story 3 - Adding a New Migration Requires No Changes to Existing Code (Priority: P3)

A developer adds a new schema change (e.g., a new column or index) by creating a single new migration artifact, without editing any previously written migration or the migration runner itself.

**Why this priority**: The primary ergonomic benefit of a Flyway-style system is open/closed behavior — new migrations extend the system without modifying existing parts.

**Independent Test**: Add a new migration artifact with the next version number. Running the app applies only that migration, leaves earlier migrations untouched, and records the new version in migration history.

**Acceptance Scenarios**:

1. **Given** migrations V1 and V2 have been applied, **When** a developer adds migration V3 and the app is run, **Then** only V3 is applied (V1 and V2 are skipped as already applied).
2. **Given** a migration artifact is added with a version number that already exists, **When** the app opens, **Then** the system shows an error dialog, logs the duplicate version conflict, and force-closes without touching the database.
3. **Given** a migration artifact is added with a version number lower than the highest already-applied version, **When** the app opens, **Then** the system shows an error dialog, logs the out-of-order conflict, and force-closes without touching the database.

---

### Edge Cases

- What happens if the app crashes mid-migration? The database must not be left in a partially migrated state; data must not be corrupted.
- What happens if two migrations have the same version number? The system must show an error dialog, log the conflict with full detail, and force-close without touching the database.
- What happens if a migration script contains a syntax error? The system must show an error dialog, log the failure with full detail, roll back any partial changes, and force-close.
- What happens if a migration is registered with a version number lower than the highest already-applied version? The system must show an error dialog, log the out-of-order conflict, and force-close — out-of-order migrations are never applied.
- What happens on a fresh install (no existing database)? All migrations run in order, including the initial schema, resulting in the same final schema as a fully upgraded install.
- What if a user skips one or more app versions (e.g., jumps from v1 to v5)? All intermediate migrations must apply in sequence.
- What if the database's recorded schema version is higher than the highest migration the app knows about? The system must show an error dialog, log the version mismatch with full detail, and force-close without modifying the database.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST apply pending schema migrations automatically each time the app starts, before any data access occurs.
- **FR-002**: The system MUST execute migrations in strict ascending version order.
- **FR-003**: The system MUST skip any migration whose version is already recorded in the migration history.
- **FR-004**: The system MUST record each applied migration (version number, description, timestamp) in a durable migration history log within the same database.
- **FR-005**: The system MUST apply each migration within a transaction; if a migration fails, the transaction MUST be rolled back and no partial schema changes committed.
- **FR-006**: The system MUST display an error dialog and force-close if the database's recorded schema version exceeds the highest known migration version (database is newer than the app code); the failure MUST also be written to the system log with full diagnostic detail.
- **FR-007**: The system MUST display an error dialog and force-close if duplicate version numbers are detected among registered migrations; the conflict MUST also be written to the system log with full diagnostic detail.
- **FR-008**: The system MUST display an error dialog and force-close if any registered migration has a version number lower than the highest already-applied version (out-of-order migration detected); the conflict MUST also be written to the system log with full diagnostic detail.
- **FR-009**: Adding a new schema migration MUST NOT require modifying any previously written migration or the migration execution engine.
- **FR-010**: The migration history log MUST be queryable for diagnostic and test purposes.
- **FR-011**: A fresh install MUST produce an identical final schema as a database that has been incrementally migrated through all versions.

### Key Entities

- **Migration**: A versioned unit of schema change. Attributes: version number (integer), human-readable description, the schema operations to apply.
- **Migration History Entry**: A record that a given migration was applied. Attributes: version number, description, applied timestamp.
- **Schema Version**: The highest migration version number successfully applied to a specific database instance.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of schema changes in future features are delivered via the migration system with no direct upgrade-block edits.
- **SC-002**: A device upgrading across any number of skipped versions arrives at the correct final schema with all existing data intact, verified by automated test.
- **SC-003**: Migration history can be queried programmatically in under 50ms.
- **SC-004**: A simulated mid-migration failure (tested automatically) leaves the database in its exact pre-migration state with no partial writes.
- **SC-005**: A developer can add a new migration by creating one artifact — no other source files require modification.

## Assumptions

- The current database is at version 1. The migration system will treat the existing `onCreate` schema as V1 and record it in migration history on first run against an existing database.
- Users may skip multiple app versions between updates; the system must handle gaps.
- No rollback (downgrade) support is required — migrations are forward-only.
- Out-of-order migrations (version numbers inserted below the current max) are never permitted — this matches Flyway's default behavior.
- The migration history table is stored in the same database file as application data.
- Migration failures surface as a one-button error dialog followed by force-close, with full diagnostic detail written to the system log.
- No specific migration library is mandated; any approach satisfying the functional requirements is acceptable.
