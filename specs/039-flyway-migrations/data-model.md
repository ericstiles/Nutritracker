# Data Model: Database Schema Migration Management

**Branch**: `039-flyway-migrations` | **Date**: 2026-05-28

## Persistent Storage: `schema_migrations` Table (SQLite)

This table is the migration history log. It lives inside `nutritrack.db`, the same file as all application data.

```sql
CREATE TABLE IF NOT EXISTS schema_migrations (
    version     INTEGER PRIMARY KEY,
    description TEXT    NOT NULL,
    applied_at  TEXT    NOT NULL   -- ISO-8601 UTC timestamp, e.g. "2026-05-28T14:30:00Z"
);
```

### Constraints

| Column | Rule |
|--------|------|
| `version` | Primary key — enforces uniqueness at the database level |
| `description` | Human-readable label; matches the `Migration.getDescription()` return value |
| `applied_at` | Written once on successful application; never updated |

### Invariants

- A row exists if and only if the corresponding migration was successfully applied (committed).
- A row is never written for a migration that failed or was rolled back.
- `MAX(version)` from this table represents the current schema version of this database instance.

---

## In-Memory Entities (Java)

### `Migration` (interface)

Represents one versioned, forward-only schema change.

| Field/Method | Type | Description |
|---|---|---|
| `getVersion()` | `int` | Monotonically increasing integer; no gaps required but no duplicates allowed |
| `getDescription()` | `String` | Short human-readable label stored in migration history |
| `migrate(SQLiteDatabase)` | `void` | DDL/DML to apply; called inside a transaction; may throw any exception on failure |

### `MigrationHistoryEntry`

Read-only view of a `schema_migrations` row, used for diagnostic queries.

| Field | Type | Description |
|---|---|---|
| `version` | `int` | Applied migration version |
| `description` | `String` | Label at time of application |
| `appliedAt` | `String` | ISO-8601 UTC timestamp string |

### `MigrationException` (unchecked)

Thrown by `MigrationRunner` on any fatal migration condition. Carries a human-readable message for the error dialog and the underlying cause (if any) for the system log.

---

## State Transitions

```
Fresh install
    └─→ schema_migrations does not exist
        └─→ CREATE TABLE schema_migrations
        └─→ Run V1 migration → insert row version=1
        └─→ Run V2 migration → insert row version=2
        └─→ ... (all registered migrations)
        └─→ Database ready

Existing V1 install (pre-runner)
    └─→ schema_migrations does not exist, food_entries exists
        └─→ CREATE TABLE schema_migrations
        └─→ Insert synthetic row version=1 (skip V1 migrate() body)
        └─→ Run V2 migration → insert row version=2
        └─→ ... (pending migrations only)
        └─→ Database ready

Upgrade (runner already present, new migrations available)
    └─→ schema_migrations exists with applied versions {1, 2}
        └─→ Validation: no duplicates, no out-of-order
        └─→ Skip V1, skip V2 (already applied)
        └─→ Run V3 migration → insert row version=3
        └─→ Database ready

Fatal conditions (any of the following → MigrationException thrown)
    ├─→ Duplicate version numbers in registered migrations
    ├─→ Registered migration version < MAX(applied version) [out-of-order]
    ├─→ MAX(applied version) > MAX(registered version) [DB newer than code]
    └─→ Any exception during migration execution (transaction rolled back first)
```
