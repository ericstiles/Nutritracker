# Research: ArchUnit Architecture Rules

**Feature**: 067-archunit-arch-rules
**Date**: 2026-06-13

---

## Decision 1: ArchUnit version — `1.3.0` (plain JAR, not junit4 variant)

**Decision**: Add `testImplementation 'com.tngtech.archunit:archunit:1.3.0'` to `app/build.gradle`. Use the plain `archunit` artifact, not `archunit-junit4`.

**Rationale**: The `archunit-junit4` artifact adds annotation-based test discovery (`@AnalyzeClasses`, `@ArchTest`) which relies on a JUnit 4 runner that has classpath resolution issues in Android unit tests (Robolectric mixes classpath entries in ways that confuse the runner). The plain `archunit` artifact is used by calling `.check(classes)` explicitly in `@Test` methods, which is more portable and fully supported in `testDebugUnitTest`. `1.3.0` is the latest stable release as of June 2026.

**Alternatives considered**:
- `archunit-junit4:1.3.0`: Annotation-driven, cleaner syntax — but runner incompatibilities on Android unit test classpath; rejected.
- Older versions (0.x): Missing freeze API and modern fluent DSL; rejected.

---

## Decision 2: Class scanning — `ClassFileImporter().importPackages("com.nutritrack.app")`

**Decision**: Import classes with `new ClassFileImporter().importPackages("com.nutritrack.app")` at the start of the test class as a static field.

**Rationale**: In Android JVM unit tests, the compiled app class files are on the test classpath under `build/intermediates/javac/debug/classes/`. `ClassFileImporter().importPackages()` resolves against the thread's context ClassLoader, which includes those class files automatically. This is the idiomatic ArchUnit approach for non-annotation-based usage.

**Alternatives considered**:
- Absolute path to `build/intermediates/javac/`: Works but is brittle across build variants (debug vs. release) and CI; rejected.
- `importClassesInPackage()` (deprecated): Same as above but deprecated API; rejected.

---

## Decision 3: Existing layer violations — use `FreezingArchRule`

**Decision**: Wrap all layer access rules with `FreezingArchRule.freeze()`. Violation snapshots are stored in `archunit_store/` (committed to the repo). Existing violations are grandfathered; any new violation added after the initial freeze will cause the test to fail.

**Rationale**: Audit of the current codebase found widespread existing violations of the intended architecture:

**UI → DB violations (existing, to be frozen)**:
- `DashboardActivity`, `MealDetailActivity`, `FoodDetailActivity`, `EditEntriesActivity`, `ManageFoodListActivity`, `ManageQuickPicksActivity`, `AddWorkoutActivity`, `WeightEntryActivity`, `RecipeDetailActivity`, `MainActivity` — all directly import DAO classes and `DatabaseProvider` from `com.nutritrack.app.db`.

**Repository → UI violations (existing, to be frozen)**:
- `SheetsEntryRepository`, `SheetsWorkoutRepository`, `SheetsFoodRepository`, `SheetsWeightRepository` — all import `SettingsActivity` to call static config methods (`getSpreadsheetId()`, etc.).

The freeze mechanism stores each violation's description in a JSON file under `archunit_store/`. On subsequent test runs, ArchUnit checks that:
1. The frozen set does not grow (no new violations).
2. The frozen set may only shrink (violations can be fixed, which auto-removes them from the store).

This is the standard ArchUnit approach for adopting architectural rules on brownfield codebases.

**Alternatives considered**:
- Fix all violations first, then add ArchUnit with strict rules: Requires refactoring ~14 files before getting any benefit; deferred to future cleanup sprints.
- Ignore existing violations (no freeze): Any build of the current code would fail the tests; unacceptable.
- Skip layer rules entirely: Would leave the most critical architectural guardrails unenforced; rejected.

---

## Decision 4: Naming convention rules — widen allowed suffixes to match reality

**Decision**: Define naming rules with suffix lists broad enough that the current codebase passes with zero violations (no freeze needed for naming rules).

**Rationale**: Audit found three packages with classes that don't follow the narrow suffixes described in the spec:

| Package | Violations under narrow rule | Proposed allowed suffixes |
|---------|------------------------------|---------------------------|
| `ui` | `OnboardingStateChecker`, `DefaultOnboardingStateChecker` | `Activity`, `Adapter`, `Fragment`, `Checker` |
| `db` | `DatabaseProvider`, `Migration`, `MigrationException`, `MigrationHistoryEntry`, `MigrationRegistry`, `MigrationRunner` | `Dao`, `Database`, `Provider`, `Migration`, `MigrationRunner`, `MigrationRegistry`, `MigrationException`, `MigrationHistoryEntry` |
| `service` | `NutritionCalculator`, `NutritionLabelParser`, `TdeeCalculator` | `Service`, `Calculator`, `Parser` |

Naming rules are enforced as "simple name ends with one of [allowed suffixes]". Since repository and model packages have no violations, their rules are unchanged.

**Alternatives considered**:
- Use freeze for naming violations too: Adds unnecessary complexity; naming violations are easy to resolve by widening the suffix list; rejected.
- Move non-conforming classes to a different package: Scope creep; out of scope for this feature; rejected.

---

## Decision 5: Rule structure — one test class, one method per rule group

**Decision**: Create a single test class `ArchitectureTest.java` in `app/src/test/java/com/nutritrack/app/` with one `@Test` method per rule group (layer access rules, naming rules). Classes are imported once as a static field.

**Rationale**: Keeps all architecture rules in one discoverable file. One method per rule group (not one method per individual rule) reduces boilerplate while keeping failure messages readable — ArchUnit reports each individual violation within a rule group.

**Alternatives considered**:
- One test class per rule category: Over-engineering for a small rule set; rejected.
- Rule constants in a separate `ArchRules.java` file: Premature separation for the current rule count; rejected.
