# Research: Daily Stats Snapshot — Database Schema

## Decision 1: No new dependencies

**Decision**: Use existing plain SQLite via `SQLiteOpenHelper` and the hand-rolled `MigrationRunner`.

**Rationale**: The migration infrastructure from feature 039 is already in place and battle-tested. Adding a second table is a single `CREATE TABLE` statement — no ORM or new library adds value here.

**Alternatives considered**: Room (Android ORM) — rejected; introducing Room now would require migrating existing DAOs and is out of scope.

---

## Decision 2: TEXT PRIMARY KEY for date

**Decision**: Store date as `TEXT` in `YYYY-MM-DD` format, used as the primary key.

**Rationale**: Consistent with `food_entries.date` and `workout_entries.date` throughout the existing schema. SQLite lexicographic ordering on ISO date strings is correct for date comparison. No epoch integer is needed since this table is never joined or range-queried across multiple dates in a single query.

**Alternatives considered**: INTEGER (Unix epoch) — rejected for consistency; DATETIME — rejected as overkill for date-only values.

---

## Decision 3: All value columns nullable, no defaults

**Decision**: `weight_lbs`, `calorie_goal`, `protein_goal_g`, `fat_goal_g`, `carbs_goal_g`, `fiber_goal_g` — all REAL or INTEGER, no NOT NULL, no DEFAULT.

**Rationale**: The spec requires all fields to be independently optional. NULL is the correct SQL representation of "not set", distinct from 0 (which is an explicit zero goal per FR-010). Adding DEFAULT 0 would conflate "not set" with "explicitly set to zero."

**Alternatives considered**: Separate boolean "is_set" columns — rejected as unnecessary complexity when NULL already encodes absence.

---

## Decision 4: No index beyond primary key

**Decision**: No additional index on `daily_snapshots`.

**Rationale**: All queries against this table will be exact-match lookups by `date` (the primary key). SQLite B-tree on the primary key handles this efficiently. Range queries or sorting are not part of this feature's scope.
