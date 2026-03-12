<!--
  Sync Impact Report
  ==================
  Version change: 0.0.0 → 1.0.0 (initial ratification)
  Modified principles: N/A (all new)
  Added sections:
    - I. Behavior-Driven Development (BDD)
    - II. SOLID Principles
    - III. Test-Driven Development (TDD)
    - Technology Stack
    - Development Workflow
    - Governance
  Removed sections: None
  Templates requiring updates:
    - .specify/templates/plan-template.md ✅ No changes needed (generic)
    - .specify/templates/spec-template.md ✅ Compatible (BDD scenarios align)
    - .specify/templates/tasks-template.md ✅ Compatible (TDD flow supported)
  Follow-up TODOs: None
-->

# NutriTrack Constitution

## Core Principles

### I. Behavior-Driven Development (BDD)

- All features MUST begin with behavioral specifications written as
  Given/When/Then scenarios before any design or implementation work.
- Scenarios MUST be written in plain language that non-technical
  stakeholders can read and validate.
- Acceptance scenarios defined in the spec are the source of truth for
  whether a feature is complete.
- Each user story MUST have at least one acceptance scenario that can
  be independently verified.

### II. SOLID Principles

- **Single Responsibility**: Every class and module MUST have one
  clearly defined reason to change. UI, business logic, and data
  access MUST reside in separate layers.
- **Open/Closed**: Components MUST be open for extension but closed
  for modification. Use interfaces and abstractions to allow new
  behavior without altering existing code.
- **Liskov Substitution**: Subtypes MUST be substitutable for their
  base types without altering correctness. Avoid inheritance hierarchies
  that violate behavioral contracts.
- **Interface Segregation**: Clients MUST NOT be forced to depend on
  methods they do not use. Prefer small, focused interfaces over large
  general-purpose ones.
- **Dependency Inversion**: High-level modules MUST NOT depend on
  low-level modules. Both MUST depend on abstractions. Inject
  dependencies rather than instantiating them directly.

### III. Test-Driven Development (TDD)

- The Red-Green-Refactor cycle is NON-NEGOTIABLE:
  1. Write a failing test that defines expected behavior.
  2. Write the minimum code to make the test pass.
  3. Refactor while keeping all tests green.
- Tests MUST be written and verified to fail before implementation
  begins for each task.
- Unit tests MUST cover business logic in isolation. Integration tests
  MUST cover cross-layer interactions (e.g., Activity to Service to
  Google Sheets API).
- Test names MUST describe the behavior under test, not the method
  name (e.g., `shouldShowNutritionValuesWhenFoodSelected`).

## Technology Stack

- **Language**: Java
- **Platform**: Android (Android SDK)
- **External Integration**: Google Sheets API for data persistence
- **Testing**: JUnit, Espresso (UI), Mockito (unit isolation)
- **Build**: Gradle
- **Min SDK**: To be determined based on Google Sheets API requirements

## Development Workflow

- Every feature begins with a spec containing BDD scenarios (Given/When/Then).
- Specs MUST be reviewed and accepted before planning begins.
- Implementation follows the TDD cycle for every task.
- Code reviews MUST verify SOLID compliance and test coverage.
- Each user story MUST be independently deployable and testable.
- Commits MUST use conventional commit format.

## Governance

- This constitution supersedes all other development practices for
  this project.
- Amendments require: documentation of the change, rationale, and
  update to the version below.
- All code contributions MUST comply with the three core principles.
  Non-compliance MUST be justified in writing and approved before merge.
- Complexity MUST be justified. When in doubt, choose the simpler
  approach (YAGNI).

**Version**: 1.0.0 | **Ratified**: 2026-03-12 | **Last Amended**: 2026-03-12
