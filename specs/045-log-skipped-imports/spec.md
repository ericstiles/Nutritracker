# Feature Specification: Log Skipped Food List Imports

**Feature Branch**: `045-log-skipped-imports`  
**Created**: 2026-06-05  
**Status**: Draft  
**Input**: User description: "log-skipped-food-list-imports"

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Diagnose a Short Import Count (Priority: P1)

A developer or tester triggers a food list import from the Settings screen. The import reports fewer items imported than exist in the sheet. They open the device log and immediately see which item names were skipped (duplicates), rather than having to manually diff the sheet against the database.

**Why this priority**: This is the sole purpose of the feature — making silent skips observable. Without it the feature delivers no value.

**Independent Test**: Trigger an import that includes at least one duplicate name; open the device log and confirm the skipped name appears at info level.

**Acceptance Scenarios**:

1. **Given** a food list import is run and one item's name already exists in the local database, **When** the import batch completes, **Then** a log message containing the skipped item's name appears in the device log at info level.
2. **Given** all items in the import are new (no duplicates), **When** the import batch completes, **Then** no skip log messages appear — only the existing import-complete summary.
3. **Given** multiple items are duplicates, **When** the import batch completes, **Then** each skipped item name appears as a separate log entry.

---

### Edge Cases

- What happens when every item in the import is a duplicate? All are logged as skipped; count returned is 0.
- What happens when an item has a null or empty name? The log message still emits (empty string is acceptable); no crash.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The system MUST emit an info-level log message for each food list item skipped during import due to a duplicate name conflict.
- **FR-002**: Each log message MUST include the name of the skipped item so it is identifiable in the device log.
- **FR-003**: The log tag MUST match the class name for consistency with existing log output in the same class.
- **FR-004**: Successfully imported items MUST NOT produce per-item log messages (no noise on the happy path).
- **FR-005**: The import return count MUST accurately reflect only successfully inserted rows; skipped rows are not counted.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Every food list item skipped due to a duplicate produces exactly one log entry containing its name — verifiable by running an import with known duplicates and inspecting the device log.
- **SC-002**: An import with zero duplicates produces zero skip log entries — confirming no noise is added to the normal flow.
- **SC-003**: At least one automated test exercises the skip path and asserts the correct inserted count is returned, and all existing tests continue to pass.

## Assumptions

- The only skip condition being logged is a duplicate-name conflict (rowId == -1). Other failure modes are out of scope for this change.
- Log verbosity is info level, so it appears under standard log filtering without requiring verbose mode.
