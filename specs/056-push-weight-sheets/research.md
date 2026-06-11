# Research: Push Daily Weight to Google Sheets

## Decision 1: How to find and update a specific row in Sheets

**Decision**: Read `wt!E:H` to fetch all date/weight rows, find the matching date row by index, then use `values().update()` for overwrites and `values().update()` for new rows (writing E and H separately via a targeted range like `wt!E{n}:H{n}`).

**Rationale**: Using `values().get()` on `wt!E:H` returns all rows as a list — the 0-indexed position in that list corresponds to row number `n+1` in the sheet. For an overwrite we can call `values().update(spreadsheetId, "wt!H{rowNum}", body)`. For a new row we write date to `wt!E{rowNum}` and weight to `wt!H{rowNum}`. This avoids `append()` which would add a full row and potentially shift columns, and avoids a `batchUpdate` for a simple single-cell write.

**Alternatives considered**:
- `values().append()` — Appends after the last data row but requires writing a full row array spanning E through H (4 cells), filling F and G with empty strings. Workable but messier.
- `batchUpdate` with `UpdateCellsRequest` — More precise but far heavier API for a simple cell write.

## Decision 2: Return type for push result (new vs. overwrite)

**Decision**: `SheetsWeightRepository.pushWeight()` returns a boolean `wasUpdated` (true = overwrote existing row, false = appended new row). The caller (`WeightEntryActivity`) uses this to select the appropriate toast message.

**Rationale**: Simple boolean is sufficient — only two outcomes exist. An enum would be cleaner but adds a class file for minimal benefit.

**Alternatives considered**: Enum `PushResult { NEW, UPDATED }` — cleaner semantics but overkill for two states.

## Decision 3: Trigger point

**Decision**: Trigger the Sheets push in `WeightEntryActivity` immediately after the successful local SQLite save, on a background thread via `new Thread()` (same pattern as `DashboardActivity`).

**Rationale**: The local save must succeed first to guarantee data durability. The Sheets push is best-effort and non-blocking. Existing activities use `new Thread(() -> {...}).start()` for background Sheets work rather than `ExecutorService`, keeping the pattern consistent with `WeightEntryActivity`'s existing threading model.

## Decision 4: Date format in "wt" tab

**Decision**: Match dates as `yyyy-MM-dd` plain text strings (e.g., `2026-06-11`). This is the app's canonical date format used everywhere in SQLite and existing Sheets tabs.

**Rationale**: Consistent with the rest of the app. No date parsing or reformatting needed.

## Decision 5: No new dependencies

**Decision**: Zero new libraries. Google Sheets API v4 and `GoogleAccountCredential` are already on the classpath.

**Rationale**: The identical infrastructure is used by `SheetsWorkoutRepository` and `SheetsEntryRepository`. Reuse is straightforward.
