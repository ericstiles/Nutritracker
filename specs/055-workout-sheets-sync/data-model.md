# Data Model: Push/Pull Workout Data with Google Sheets

## Existing Entities (unchanged)

### WorkoutEntry (local SQLite — `workout_entries` table)

| Column | Type | Notes |
|--------|------|-------|
| `id` | INTEGER PRIMARY KEY | Auto-increment |
| `date` | TEXT NOT NULL | Format: "M/D" (e.g., "6/9") |
| `workout_type` | TEXT NOT NULL | `WorkoutType.name()` (enum name, e.g., "BURPEES") |
| `value` | TEXT NOT NULL | Quantity as string (e.g., "50") |
| `time` | TEXT | HH:mm format; null if not recorded (pre-feature-053 rows) |

**No schema changes** — this feature adds no new columns or tables. The deduplication strategy is stateless (set-intersection with Sheets) so no `synced_to_sheets` flag is needed.

---

## Sheets Representation

### Workouts Tab (Google Sheets)

The "Workouts" tab in the user's spreadsheet has a flat row-per-entry format.

**Target format (4 columns):**

| Column A | Column B | Column C | Column D |
|----------|----------|----------|----------|
| date | workout type (display label) | value | time |
| 6/9 | Burpees | 50 | 09:30 |
| 6/9 | Run | 1.5 | 10:00 |

- **Column A** (`date`): Same as `WorkoutEntry.date` — "M/D" string format.
- **Column B** (`workout_type`): `WorkoutType.getDisplayLabel()` — human-readable name (e.g., "Burpees"), not the enum name.
- **Column C** (`value`): `WorkoutEntry.value` as a string.
- **Column D** (`time`): `WorkoutEntry.time`, or empty string if null.

**Backward compatibility**: Existing rows written before this feature have only 3 columns (no column D). Pull must handle both 3-column and 4-column rows. When column D is absent, `time` is set to `null` on the imported `WorkoutEntry`.

---

## Deduplication Key

For both push (to avoid re-uploading) and pull (to avoid re-importing), entries are identified by a composite key:

```
compositeKey = date + "|" + workoutTypeDisplayLabel + "|" + value + "|" + (time != null ? time : "")
```

Two entries are considered identical if their composite key matches. This key is computed in memory and never persisted.

**Example**:
- Local entry: date="6/9", type=BURPEES (label="Burpees"), value="50", time="09:30" → key = `"6/9|Burpees|50|09:30"`
- Sheets row: A="6/9", B="Burpees", C="50", D="09:30" → same key → already synced, skip

---

## New Code Surface (no schema changes)

### WorkoutEntryDao — new method

```java
// Returns all workout entries, ordered by date then id
public List<WorkoutEntry> getAll()
```

### SheetsWorkoutRepository — new methods

```java
// Push: reads all Sheets rows, appends only entries absent from Sheets
// Creates Workouts tab if it doesn't exist
public void pushAllWorkouts(List<WorkoutEntry> localEntries) throws Exception

// Pull: reads all Sheets rows, returns them as WorkoutEntry list
// Returns empty list (no error) if Workouts tab doesn't exist
public List<WorkoutEntry> pullWorkoutsFromSheets() throws Exception
```

### SqliteWorkoutRepository — new method

```java
// Returns all local workout entries (delegates to dao.getAll())
public List<WorkoutEntry> getAllEntries()
```

### WorkoutType — required capability

The `pullWorkoutsFromSheets()` method needs to parse a display label (e.g., "Burpees") back to a `WorkoutType` enum value. Requires a static lookup: `WorkoutType.fromDisplayLabel(String)`. If no match found, the row is skipped (unrecognized type — consistent with edge case handling in spec).
