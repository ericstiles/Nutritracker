# Feature Specification: Migrate Unit Tests to JUnit 5

**Feature Branch**: `030-junit5-migration`
**Created**: 2026-04-20
**Status**: Draft
**Input**: User description: "Migrate all unit tests from JUnit 4 to JUnit 5 (Jupiter). Update build.gradle dependencies, migrate test annotations, update assertions. Keep Espresso/instrumented tests on JUnit 4."

## User Scenarios & Testing *(mandatory)*

### User Story 1 — Developer runs unit tests on JUnit 5 (Priority: P1)

After migration, all unit tests in `src/test/` run on the JUnit 5 platform and pass with no reduction in coverage. The test suite produces the same results it did before migration.

**Why this priority**: This is the entire scope of the feature. There is one migration path and one acceptance condition: tests pass on JUnit 5 with the same coverage.

**Independent Test**: Run the unit test suite after migration and verify all unit tests pass. No tests should be removed or skipped. Coverage must be equal to or greater than before.

**Acceptance Scenarios**:

1. **Given** the migration is complete, **When** the unit test suite is run, **Then** all unit tests pass with zero failures.
2. **Given** the migration is complete, **When** the instrumented test suite is run, **Then** all Espresso/instrumented tests still pass (they remain on JUnit 4 and are unaffected).
3. **Given** a developer adds a new test using JUnit 5 annotations after migration, **When** the test suite runs, **Then** the new test is discovered and executed correctly.
4. **Given** setup methods previously annotated with the JUnit 4 setup annotation are now annotated with the JUnit 5 equivalent, **When** any test class with setup logic runs, **Then** the setup method is invoked before each test as before.

---

### Edge Cases

- A test using a JUnit 4-only rule construct must be converted to the JUnit 5 extension equivalent or removed.
- A test using Mockito with a JUnit 4 runner annotation must be switched to the JUnit 5 Mockito extension.
- Instrumented tests must remain on JUnit 4 and must not be modified.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: All unit tests MUST run on the JUnit 5 platform after migration. The migration MUST be strictly mechanical — limited to swapping annotations, imports, and runner declarations. No new test patterns (parameterized tests, nested classes, etc.) are to be introduced in this migration.
- **FR-002**: The build configuration MUST be updated to include JUnit 5 platform dependencies and remove the JUnit 4 unit test dependency.
- **FR-003**: All JUnit 4 test lifecycle annotations MUST be replaced with their JUnit 5 equivalents.
- **FR-004**: All JUnit 4 runner annotations MUST be removed (JUnit 5 does not use runners).
- **FR-005**: All JUnit 4 assertion imports MUST be replaced with JUnit 5 assertion imports.
- **FR-006**: Mockito usage in unit tests MUST be updated to use the JUnit 5 Mockito extension rather than the JUnit 4 runner approach.
- **FR-007**: Instrumented tests MUST remain on JUnit 4 and MUST NOT be modified.
- **FR-008**: All existing tests MUST pass after migration with no reduction in test coverage.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% of unit tests pass on the JUnit 5 platform after migration — zero failures, zero tests removed or skipped without pre-existing justification.
- **SC-002**: 100% of instrumented (Espresso) tests continue to pass, unaffected by the migration.
- **SC-003**: Test coverage is equal to or greater than pre-migration coverage — no coverage regression.
- **SC-004**: A new test written using JUnit 5 annotations after migration is discovered and executed correctly by the test runner on the first attempt.

## Clarifications

### Session 2026-04-20

- Q: Should the migration be strictly mechanical (swap annotations/imports only) or opportunistically modernize tests? → A: Strictly mechanical — swap annotations and imports only; no new test patterns introduced.

## Assumptions

- The project has no custom JUnit 4 rule implementations that lack a JUnit 5 extension equivalent.
- The Mockito version already in use is compatible with the JUnit 5 Mockito extension; no major Mockito upgrade is required.
- The Android build tooling supports running JUnit 5 unit tests alongside JUnit 4 instrumented tests in separate source sets.
- "No reduction in coverage" is measured by the number of test methods that existed before migration, all of which must remain present and passing after.

## Future Suggestions (out of scope for this migration)

The following JUnit 5 improvements were noted but explicitly deferred to a future spec:

- **Parameterized tests**: Several validation tests (e.g., `shouldRejectNegative*` tests in `NewFoodListEntryTest`) repeat the same assertion pattern with different values — good candidates for `@ParameterizedTest` + `@ValueSource`.
- **Nested test classes**: Test files with many related scenarios could be grouped with `@Nested` for better readability and IDE navigation.
- **Dynamic tests**: Any data-driven scenarios could use `@TestFactory` instead of copy-pasted test methods.
