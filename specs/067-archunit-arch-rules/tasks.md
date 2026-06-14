# Tasks: ArchUnit Architecture Rules

**Input**: Design documents from `/specs/067-archunit-arch-rules/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, quickstart.md ✅

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2)
- Exact file paths included in all descriptions

---

## Phase 1: Setup

**Purpose**: Add ArchUnit test dependency — the only prerequisite for all subsequent tasks.

- [x] T001 Add `testImplementation 'com.tngtech.archunit:archunit:1.3.0'` to the `dependencies` block in `app/build.gradle` (after the existing `testImplementation` lines)

**Checkpoint**: `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew dependencies --configuration testDebugRuntimeClasspath | grep archunit` confirms `archunit-1.3.0.jar` is resolved.

---

## Phase 2: Foundational

**Purpose**: No shared infrastructure beyond the dependency — proceed directly to User Story phases.

_No foundational tasks — T001 is the only prerequisite._

---

## Phase 3: User Story 1 — Layer Dependency Rules (Priority: P1) 🎯 MVP

**Goal**: Enforce that no class crosses architectural layer boundaries in a direction that violates the intended layering (UI → Repository/Service → DB). Existing violations are grandfathered via `FreezingArchRule`; new violations fail the build.

**Independent Test**: Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew testDebugUnitTest` after T006 — all 4 layer tests pass and `archunit_store/` freeze files exist on disk.

### Implementation for User Story 1

- [x] T002 [US1] Create `app/src/test/java/com/nutritrack/app/ArchitectureTest.java` with: package declaration, imports for `ClassFileImporter`, `JavaClasses`, `FreezingArchRule`, `ArchRule`, `noClasses` (static import from `ArchRuleDefinition`), JUnit `@Test` and `@BeforeClass`, and a static `JavaClasses classes` field initialized in `@BeforeClass` via `new ClassFileImporter().importPackages("com.nutritrack.app")`

- [x] T003 [US1] Add test method `ui_should_not_directly_access_db()` to `app/src/test/java/com/nutritrack/app/ArchitectureTest.java`: `ArchRule rule = noClasses().that().resideInAPackage("..ui..").should().accessClassesThat().resideInAPackage("..db.."); FreezingArchRule.freeze(rule).check(classes);`

- [x] T004 [US1] Add test method `repository_should_not_access_ui()` to `app/src/test/java/com/nutritrack/app/ArchitectureTest.java`: `ArchRule rule = noClasses().that().resideInAPackage("..repository..").should().accessClassesThat().resideInAPackage("..ui.."); FreezingArchRule.freeze(rule).check(classes);`

- [x] T005 [US1] Add two test methods (no freeze needed — zero violations) to `app/src/test/java/com/nutritrack/app/ArchitectureTest.java`:
  - `service_should_not_access_ui()`: `noClasses().that().resideInAPackage("..service..").should().accessClassesThat().resideInAPackage("..ui..").check(classes);`
  - `db_should_not_access_ui()`: `noClasses().that().resideInAPackage("..db..").should().accessClassesThat().resideInAPackage("..ui..").check(classes);`

- [x] T006 [US1] Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew testDebugUnitTest` to execute the layer tests for the first time; this generates `archunit_store/` freeze JSON files for the two frozen rules; confirm all 4 layer tests pass and `archunit_store/` directory is created at the project root

**Checkpoint**: All 4 layer tests pass. `archunit_store/` exists with at least 2 JSON files (one per frozen rule). US1 is independently validated.

---

## Phase 4: User Story 2 — Naming Convention Rules (Priority: P2)

**Goal**: Enforce that every class in `ui`, `db`, `repository`, and `service` packages follows the project's established naming suffixes. All rules pass against the current codebase with zero violations (no freeze needed).

**Independent Test**: After T010, run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew testDebugUnitTest` — all naming convention tests pass.

### Implementation for User Story 2

- [x] T007 [US2] Add test method `ui_classes_should_follow_naming_conventions()` to `app/src/test/java/com/nutritrack/app/ArchitectureTest.java`: check that classes in `..ui..` have simple names ending with "Activity", "Adapter", "Fragment", or "Checker" using `classes().that().resideInAPackage("..ui..").should().haveSimpleNameEndingWith("Activity").orShould().haveSimpleNameEndingWith("Adapter").orShould().haveSimpleNameEndingWith("Fragment").orShould().haveSimpleNameEndingWith("Checker").check(classes);`

- [x] T008 [US2] Add test method `db_classes_should_follow_naming_conventions()` to `app/src/test/java/com/nutritrack/app/ArchitectureTest.java`: scope to exact package `com.nutritrack.app.db` (NOT `..db..` to exclude the migrations subpackage); allowed suffixes: "Dao", "Database", "Provider", "Migration", "Runner", "Registry", "MigrationException", "MigrationHistoryEntry"

- [x] T009 [US2] Add test method `db_migration_classes_should_follow_naming_conventions()` to `app/src/test/java/com/nutritrack/app/ArchitectureTest.java`: scope to `com.nutritrack.app.db.migrations`; require simple names match the regex `V\d+.*` using `haveSimpleNameMatching("V\\d+.*")`

- [x] T010 [US2] Add two test methods to `app/src/test/java/com/nutritrack/app/ArchitectureTest.java`:
  - `repository_classes_should_follow_naming_conventions()`: classes in `..repository..` must end with "Repository"
  - `service_classes_should_follow_naming_conventions()`: classes in `..service..` must end with "Service", "Calculator", or "Parser"

- [x] T011 [US2] Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew testDebugUnitTest` and confirm all 6 naming convention tests pass with zero violations (no freeze files needed for naming rules)

**Checkpoint**: All 10 ArchUnit tests pass (4 layer + 6 naming). Full rule set operational.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [x] T012 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew testDebugUnitTest` and confirm ALL tests pass (ArchUnit + all existing unit tests unchanged)
- [x] T013 Run `/android-lint` and confirm no new errors introduced by the dependency addition

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — start immediately
- **User Story 1 (Phase 3)**: Depends on T001 (dependency resolved)
- **User Story 2 (Phase 4)**: Depends on Phase 3 complete (T006 freeze store must exist before adding more tests)
- **Polish (Phase 5)**: Depends on Phase 4 complete

### Within User Story 1

- T002 (class creation) must precede T003, T004, T005 (method additions)
- T003 and T004 each add a frozen rule method — sequential (same file)
- T005 adds two non-frozen rule methods — can follow T004
- T006 (test run) must follow T005 — generates freeze store from the written rules

### Within User Story 2

- T007–T010 all add methods to the same file — run sequentially
- T011 (test run) must follow T010

### Parallel Opportunities

None — all tasks modify `app/build.gradle` (T001) or `ArchitectureTest.java` (T002–T010). Run sequentially.

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Add dependency (T001)
2. Create `ArchitectureTest.java` (T002)
3. Add all 4 layer tests (T003–T005)
4. Run tests to generate freeze store (T006)
5. **STOP and validate**: 4 layer rules operational, freeze store committed

### Full Implementation

6. Add all 6 naming tests (T007–T010)
7. Run tests (T011)
8. Polish (T012–T013)

### Total

- **13 tasks** across 3 active phases
- **2 modified files**: `app/build.gradle`, `ArchitectureTest.java` (new)
- **1 generated artifact**: `archunit_store/` (auto-created on first test run, commit after T006)
- **No parallel opportunities** (single test file)
