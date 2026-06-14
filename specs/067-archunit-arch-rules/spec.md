# Feature Specification: ArchUnit Architecture Rules

**Feature Branch**: `067-archunit-arch-rules`
**Created**: 2026-06-13
**Status**: Draft
**Input**: User description: "Add ArchUnit to the project to enforce architectural rules as automated tests. ArchUnit should verify that the app's layered architecture is respected (UI layer does not directly access database layer, repositories don't depend on UI, etc.) and that naming conventions and package structure rules are followed. The rules should run as part of the existing unit test suite."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Layer Dependency Rules Enforced (Priority: P1)

A developer adds ArchUnit tests that catch illegal cross-layer dependencies at build time. The layered architecture is: UI → Repository/Service → Database. If any UI class directly imports a DAO, or any Repository class imports a UI class, the test suite fails with a clear message identifying the violation.

**Why this priority**: Illegal layer dependencies are the most common form of architectural drift. Catching them automatically prevents the most damaging violations and delivers immediate value with a single test run.

**Independent Test**: Run `./gradlew testDebugUnitTest` and observe that the ArchUnit layer tests appear and pass. Manually introduce a forbidden import (e.g., import a DAO class directly in a UI Activity) and re-run — the test must fail with a message identifying the violating class and the broken rule.

**Acceptance Scenarios**:

1. **Given** the codebase has no illegal cross-layer dependencies, **When** the unit test suite runs, **Then** all ArchUnit layer tests pass.
2. **Given** a UI class (`com.nutritrack.app.ui`) directly imports a DAO class (`com.nutritrack.app.db`), **When** the unit test suite runs, **Then** the ArchUnit layer test fails and names the offending class and the rule that was violated.
3. **Given** a Repository class (`com.nutritrack.app.repository`) imports a UI class (`com.nutritrack.app.ui`), **When** the unit test suite runs, **Then** the ArchUnit test fails with a message identifying the violation.
4. **Given** a Service class (`com.nutritrack.app.service`) imports a UI class, **When** the unit test suite runs, **Then** the ArchUnit test fails with a descriptive error.

---

### User Story 2 — Naming Convention Rules Enforced (Priority: P2)

A developer adds ArchUnit tests that verify every class in each package follows the project's established naming convention. Activities end in `Activity`, DAOs end in `Dao`, Repositories end in `Repository`, Services end in `Service`, and so on. A class violating this convention causes the test suite to fail.

**Why this priority**: Naming conventions are the most visible form of structural consistency. Enforcing them automatically prevents naming drift that makes the codebase harder to navigate.

**Independent Test**: Run the unit test suite and observe the ArchUnit naming tests pass. Rename a test stub to `FoodData` inside `com.nutritrack.app.db` (which should end in `Dao`) and re-run — the naming test must fail and identify the offending class.

**Acceptance Scenarios**:

1. **Given** all classes follow naming conventions, **When** the unit test suite runs, **Then** all ArchUnit naming tests pass.
2. **Given** a class in `com.nutritrack.app.ui` does not end in `Activity`, `Adapter`, or `Fragment`, **When** the unit test suite runs, **Then** the naming test fails and names the offending class.
3. **Given** a class in `com.nutritrack.app.db` does not end in `Dao` or `Database`, **When** the unit test suite runs, **Then** the naming test fails and names the offending class.
4. **Given** a class in `com.nutritrack.app.repository` does not end in `Repository`, **When** the unit test suite runs, **Then** the naming test fails and names the offending class.
5. **Given** a class in `com.nutritrack.app.service` does not end in `Service`, **When** the unit test suite runs, **Then** the naming test fails and names the offending class.

---

### Edge Cases

- What if a class legitimately spans two layers (e.g., a utility used by both UI and DB)? → Classes in `com.nutritrack.app.util` are exempt from layer dependency rules and may be accessed by any layer.
- What if a test class in the test source tree violates a naming rule? → ArchUnit rules apply to main source classes only (`src/main/`), not test classes.
- What if ArchUnit itself cannot scan the compiled classes (e.g., missing classpath entry)? → ArchUnit throws an `AssertionError` with a message about empty class file imports; build fails with a clear error rather than silently passing.
- What if a new package is added that doesn't fit any existing layer rule? → That package is ignored by existing rules (opt-in coverage); a follow-up task is created to extend the rules.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The project MUST include ArchUnit as a test-scoped dependency in `app/build.gradle`.
- **FR-002**: An ArchUnit test class MUST exist in the unit test source tree and be executed by `./gradlew testDebugUnitTest`.
- **FR-003**: The ArchUnit tests MUST enforce that classes in `com.nutritrack.app.ui` do NOT directly access classes in `com.nutritrack.app.db`.
- **FR-004**: The ArchUnit tests MUST enforce that classes in `com.nutritrack.app.repository` do NOT access classes in `com.nutritrack.app.ui`.
- **FR-005**: The ArchUnit tests MUST enforce that classes in `com.nutritrack.app.service` do NOT access classes in `com.nutritrack.app.ui`.
- **FR-006**: The ArchUnit tests MUST enforce that classes in `com.nutritrack.app.db` do NOT access classes in `com.nutritrack.app.ui`.
- **FR-007**: The ArchUnit tests MUST enforce that classes in `com.nutritrack.app.ui` are named ending in `Activity`, `Adapter`, or `Fragment`.
- **FR-008**: The ArchUnit tests MUST enforce that classes in `com.nutritrack.app.db` are named ending in `Dao` or `Database`.
- **FR-009**: The ArchUnit tests MUST enforce that classes in `com.nutritrack.app.repository` are named ending in `Repository`.
- **FR-010**: The ArchUnit tests MUST enforce that classes in `com.nutritrack.app.service` are named ending in `Service`.
- **FR-011**: All ArchUnit tests MUST pass against the current codebase without requiring any production code changes.
- **FR-012**: When a rule is violated, the test failure message MUST identify the offending class and the rule that was broken.

### Key Entities

- **ArchUnit Rule**: A single named constraint (layer access rule or naming convention rule) that is evaluated against the compiled class files.
- **Architecture Layer**: A logical grouping of packages (`ui`, `db`, `repository`, `service`, `model`, `pubsub`, `util`) with defined access permissions relative to other layers.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: All ArchUnit rules pass against the current codebase on the first run with zero production code changes required.
- **SC-002**: Running `./gradlew testDebugUnitTest` includes ArchUnit tests among reported test results.
- **SC-003**: Introducing a known violation (e.g., importing a DAO class in a UI class) causes the test suite to fail within the same test run, with the violating class name visible in the failure output.
- **SC-004**: The ArchUnit dependency adds no new Android runtime dependency — test-only scope only.

## Assumptions

- The existing package structure (`ui`, `db`, `repository`, `service`, `model`, `pubsub`, `util`) remains stable and is the correct structure to enforce.
- `com.nutritrack.app.util` classes may be used by any layer (utility exemption).
- `com.nutritrack.app.model` classes may be used by any layer (POJO/data class exemption).
- `com.nutritrack.app.pubsub` classes may be used by `ui` and `service` layers (current usage pattern).
- ArchUnit can scan Android compiled class files when run in the JVM unit test environment (not instrumented tests).
- No production code changes are required to pass the initial rule set — the current codebase already respects the intended layering.
