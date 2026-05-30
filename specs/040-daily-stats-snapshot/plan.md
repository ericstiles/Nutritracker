# Implementation Plan: Daily Stats Snapshot — Database Schema

**Branch**: `040-daily-stats-snapshot` | **Date**: 2026-05-29 | **Spec**: [spec.md](spec.md)  
**Input**: Feature specification from `/specs/040-daily-stats-snapshot/spec.md`

## Summary

Add a `daily_snapshots` table to the local SQLite database via a V2 versioned migration. The table stores one optional row per calendar date, with all value columns nullable (weight, calorie goal, macro goals, fiber goal). Implementation consists of one migration class and one registry registration — no DAO, repository, or UI code.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)  
**Primary Dependencies**: Android SDK built-in SQLite (`SQLiteOpenHelper`, `SQLiteDatabase`) — no new dependencies  
**Storage**: Plain SQLite via existing `MigrationRunner` / `MigrationRegistry` infrastructure  
**Testing**: JUnit 4 + Robolectric (existing pattern — `SQLiteDatabase.create(null)` in-memory)  
**Target Platform**: Android (minSdk 24)  
**Project Type**: Mobile app — schema-only migration deliverable  
**Performance Goals**: Migration runs once at app start; negligible — single DDL statement  
**Constraints**: Must not modify or touch existing tables; must follow existing Migration interface contract  
**Scale/Scope**: Single user, single device; table expected to grow ~365 rows/year

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-checked after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| **BDD** | ✅ PASS | Spec has Given/When/Then scenarios for table existence, nullable insert, duplicate date rejection, and upgrade safety |
| **SOLID — Single Responsibility** | ✅ PASS | `V2DailySnapshot` class has one job: create the table |
| **SOLID — Open/Closed** | ✅ PASS | New migration added without modifying `MigrationRunner` or any existing migration |
| **SOLID — Interface Segregation** | ✅ PASS | Implements the existing focused `Migration` interface (3 methods) |
| **SOLID — Dependency Inversion** | ✅ PASS | Registered via `MigrationRegistry`; `MigrationRunner` depends on the `Migration` abstraction |
| **TDD** | ✅ PASS | Test written first (RED), verifying schema via `PRAGMA table_info`; implementation then makes it GREEN |

No gate violations. No complexity justification required.

## Project Structure

### Documentation (this feature)

```text
specs/040-daily-stats-snapshot/
├── plan.md              ← this file
├── research.md          ← Phase 0 output
├── data-model.md        ← Phase 1 output
├── quickstart.md        ← Phase 1 output
└── tasks.md             ← Phase 2 output (/speckit.tasks)
```

No `contracts/` directory — this feature has no external API surface. The existing `Migration` interface contract is documented in `specs/039-flyway-migrations/contracts/migration-interfaces.md`.

### Source Code

```text
app/src/main/java/com/nutritrack/app/db/
├── Migration.java                        (existing)
├── MigrationRegistry.java                (modified — add V2 entry)
└── migrations/
    ├── V1InitialSchema.java              (existing)
    └── V2DailySnapshot.java             (NEW)

app/src/test/java/com/nutritrack/app/db/
├── MigrationRegistryTest.java            (modified — verify V2 present)
└── V2DailySnapshotMigrationTest.java    (NEW)
```

## Implementation Approach

### V2 Migration DDL

```sql
CREATE TABLE daily_snapshots (
    date           TEXT PRIMARY KEY,
    weight_lbs     REAL,
    calorie_goal   INTEGER,
    protein_goal_g REAL,
    fat_goal_g     REAL,
    carbs_goal_g   REAL,
    fiber_goal_g   REAL
)
```

- `date` is `TEXT PRIMARY KEY` using ISO format `YYYY-MM-DD` (consistent with `food_entries.date` and `workout_entries.date`)
- All value columns have no `NOT NULL` constraint — nullable by default in SQLite
- No index beyond the primary key — date lookups are exact-match only

### Registry Change

```java
// MigrationRegistry.getMigrations()
return Arrays.asList(
    new V1InitialSchema(),
    new V2DailySnapshot()    // ← append
);
```

### TDD Order

1. Write `V2DailySnapshotMigrationTest` — all tests RED
2. Create `V2DailySnapshot.java` — tests go GREEN
3. Register in `MigrationRegistry` — `MigrationRegistryTest` updated and GREEN
4. Run full test suite to confirm no regressions
