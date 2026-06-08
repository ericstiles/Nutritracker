# Research: Workout Save Time

## Decision 1: Time Storage Format

**Decision**: Store as `HH:mm` plain text (24-hour, e.g., `"09:14"`)

**Rationale**: The app is local-only with no timezone concerns. Text storage is trivially human-readable in the DB, requires no epoch arithmetic, and parses without failure on any Android version. The stored value is locale-independent (`Locale.US` for format) while display uses the device locale.

**Alternatives considered**:
- Epoch milliseconds (long) — more precise but unnecessary; adds complexity for display formatting; existing project avoids numeric time fields
- Full ISO-8601 timestamp — overkill for time-of-day display; date is already a separate field

---

## Decision 2: SQLite Migration Approach

**Decision**: `ALTER TABLE workout_entries ADD COLUMN time TEXT` in a new `V5WorkoutTime` migration class registered in `MigrationRegistry`

**Rationale**: This is the established pattern in the project (V1–V4 all follow it). SQLite `ADD COLUMN` is a safe, non-destructive operation; existing rows get NULL for the new column. `DB_VERSION` must increment to 5 to trigger `onUpgrade()` on existing installs.

**Alternatives considered**:
- Drop and recreate table — destructive; would erase existing workout data; rejected
- Store time in a separate table — unnecessary complexity for a single scalar field

---

## Decision 3: Time Capture Point

**Decision**: Capture in `AddWorkoutActivity.onSaveClicked()` using `SimpleDateFormat("HH:mm", Locale.US).format(new Date())`

**Rationale**: This is the moment the user explicitly triggers the save. Capturing in the DAO would make the DAO harder to test with a known time. Passing time from the Activity keeps the DAO stateless and testable.

**Alternatives considered**:
- Capture in DAO `insert()` — couples time to persistence layer; harder to test deterministically
- Capture via `System.currentTimeMillis()` and format later — equivalent; `new Date()` is cleaner

---

## Decision 4: Display Format

**Decision**: `h:mm a` (12-hour with AM/PM, e.g., "9:14 AM") via `SimpleDateFormat` applied to the stored `HH:mm` string

**Rationale**: Matches Android and US conventions the user likely expects. The stored `HH:mm` string is parsed back to a `Date` for formatting — a two-step operation but robust and avoids storing locale-specific strings.

**Alternatives considered**:
- Store as 12-hour directly — locale-bakes the stored value; bad for future timezone/locale work
- Use `DateTimeFormatter` (Java 8 `java.time`) — requires `minSdkVersion` ≥ 26 or desugaring; `SimpleDateFormat` works on all supported API levels without configuration

---

## Decision 5: NULL Handling for Existing Entries

**Decision**: `WorkoutEntry.getTime()` returns `null` for old rows; `buildHistoryRows()` omits the time segment when null

**Rationale**: Spec FR-004 and acceptance scenario 3 explicitly require graceful degradation. NULL in SQLite TEXT column is the natural result of `ADD COLUMN` without a DEFAULT.

**Alternatives considered**:
- DEFAULT `''` (empty string) in migration — avoids null checks but empty string vs. null requires different display logic; null is more semantically clear
