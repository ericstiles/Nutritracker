# Spec 024: Migrate from JUnit 4 to JUnit 5

> **Status:** Backlog
> **Created:** 2026-04-15
> **Priority:** medium

# Spec 024: Migrate from JUnit 4 to JUnit 5

## Problem

The project currently uses JUnit 4 for unit tests. JUnit 5 (JUnit Jupiter) is the current standard, offering improved annotations, parameterized tests, nested test classes, and better extension support. Staying on JUnit 4 limits the test patterns available and means the project is running an outdated test framework.

## Solution

Migrate all unit tests from JUnit 4 to JUnit 5:

1. **Update `app/build.gradle`** — replace JUnit 4 dependency with JUnit Jupiter, add the JUnit Platform runner for Android compatibility.
2. **Update test annotations** — replace `@Test` (org.junit) with `@Test` (org.junit.jupiter.api), replace `@Before`/`@After` with `@BeforeEach`/`@AfterEach`, etc.
3. **Update assertions** — migrate from `org.junit.Assert.*` to `org.junit.jupiter.api.Assertions.*` where needed.
4. **Keep Espresso tests on JUnit 4** — Android instrumented (Espresso) tests require JUnit 4 via `AndroidJUnit4` runner; those stay unchanged.

## Scope

- Unit tests only (`src/test/`)
- Instrumented/Espresso tests (`src/androidTest/`) are excluded — they must remain on JUnit 4 due to Android test runner constraints

## Behaviour Details

- `@RunWith(JUnit4.class)` annotations are removed (JUnit 5 does not use runners)
- `@Rule` usage replaced with JUnit 5 extensions where applicable
- Mockito remains compatible — `mockito-core` works with JUnit 5 via `mockito-junit-jupiter` extension
- All existing tests must pass after migration with no reduction in coverage
