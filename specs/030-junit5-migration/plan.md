# Implementation Plan: Migrate Unit Tests to JUnit 5

**Branch**: `030-junit5-migration` | **Date**: 2026-04-20 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/030-junit5-migration/spec.md`

## Summary

Mechanically migrate all 29 unit test files from JUnit 4 to JUnit 5 (Jupiter). The migration touches `app/build.gradle` (dependency swap + `useJUnitPlatform()`) and all files under `src/test/`. Espresso instrumented tests remain untouched on JUnit 4. No new test patterns are introduced — annotation and import swaps only.

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: JUnit Jupiter 5.10.2 (replacing JUnit 4.13.2), Mockito 5.8.0 (unchanged), `mockito-junit-jupiter` 5.8.0 (new, for future Mockito+JUnit5 tests)
**Storage**: N/A
**Testing**: JUnit Jupiter (unit); JUnit 4 via AndroidJUnitRunner (Espresso — unchanged)
**Target Platform**: Android SDK 26–34
**Project Type**: Android mobile app — unit test migration only
**Performance Goals**: N/A
**Constraints**: Espresso tests MUST remain on JUnit 4; no reduction in test coverage; strictly mechanical migration
**Scale/Scope**: 29 unit test files across 6 packages

## Constitution Check

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD — Given/When/Then scenarios in spec | ✅ Pass | Spec has acceptance scenarios |
| TDD — test before implementation | ✅ Pass | Migration inverts this: tests ARE the deliverable; `./gradlew test` verifies completion |
| SOLID — SRP, DI, etc. | ✅ Pass | No production code changed |
| Conventional commits | ✅ Pass | Enforced by commit scripts |
| Complexity justified | ✅ Pass | Mechanical migration, no new abstractions |

No gate violations.

## Project Structure

### Documentation (this feature)

```text
specs/030-junit5-migration/
├── plan.md              ← this file
├── research.md          ← Phase 0 output
└── tasks.md             ← /speckit.tasks output
```

### Source Code (affected files)

```text
app/build.gradle                              ← dependency changes + useJUnitPlatform()
app/src/test/java/com/nutritrack/app/
├── model/       (9 files — @Test + Assert import swap)
├── cache/       (4 files — @Test + Assert import swap; 2 also have @Before→@BeforeEach)
├── ui/          (4 files — @Test + Assert import swap; 1 also has @Before→@BeforeEach + Mockito)
├── repository/  (5 files — @Test + Assert import swap)
├── util/        (1 file  — @Test + Assert import swap + @Before→@BeforeEach)
└── adapter/     (1 file  — @Test + Assert import swap + @Before→@BeforeEach)

app/src/androidTest/  ← NOT MODIFIED (stays on JUnit 4)
```

## Phase 0: Research

See [research.md](research.md).

Key decisions:
- Use AGP's built-in `useJUnitPlatform()` (no mannodermaus plugin needed — AGP 8.2.0 supports JUnit 5 unit tests natively)
- Keep `junit:junit:4.13.2` in `androidTestImplementation` for Espresso (unchanged)
- Add `mockito-junit-jupiter` for future-proofing even though current Mockito usage (`MockitoAnnotations.openMocks`) works without it

## Phase 1: Design

### No data model

This is a pure tooling migration with no domain entities. `data-model.md` is not applicable.

### No contracts

No external interfaces exposed or changed. `contracts/` is not applicable.

### Migration change map

| Change | Scope | Files affected |
|--------|-------|----------------|
| `app/build.gradle` — replace JUnit 4 dep, add Jupiter + `useJUnitPlatform()` | Build config | 1 |
| `import org.junit.Test` → `import org.junit.jupiter.api.Test` | All test files | 29 |
| `import static org.junit.Assert.*` → `import static org.junit.jupiter.api.Assertions.*` | All test files | 29 |
| `import static org.junit.Assert.assertFalse/assertTrue` → `import static org.junit.jupiter.api.Assertions.*` | Selective imports | 1 (OnboardingSetupTest) |
| `import org.junit.Before` → `import org.junit.jupiter.api.BeforeEach` | Files with @Before | 5 |
| `@Before` → `@BeforeEach` | Files with @Before | 5 |

**Files with @Before (5):**
1. `ui/OnboardingSetupTest.java` — also has Mockito (`MockitoAnnotations.openMocks` — works as-is in JUnit 5)
2. `cache/BackgroundSyncManagerTest.java`
3. `cache/DailyDataCacheTest.java`
4. `util/FoodListCacheTest.java`
5. `adapter/FoodSearchAdapterTest.java`

**No @RunWith, @Rule, @After, @BeforeClass, @AfterClass, @InjectMocks** present in the codebase — confirmed by audit. This is the cleanest possible migration.

**Assertion parameter order**: All current assertions use `assertEquals(expected, actual)` or `assertEquals(expected, actual, delta)` — no message-first form is used. No parameter reordering needed when migrating from `org.junit.Assert` to `org.junit.jupiter.api.Assertions`.
