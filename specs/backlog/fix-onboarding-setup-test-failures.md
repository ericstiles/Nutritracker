# Fix OnboardingSetupTest Failures

> **Status:** Backlog
> **Created:** 2026-04-26
> **Priority:** medium

## Overview

Four tests in `OnboardingSetupTest` fail consistently with a Mockito initialization error. They block a clean test run and mask any new failures introduced alongside them.

## Problem Statement

All four tests in `com.nutritrack.app.ui.OnboardingSetupTest` throw `org.mockito.exceptions.base.MockitoException` at line 24, caused by `java.lang.IllegalStateException` → `java.lang.IllegalArgumentException`. The failures are pre-existing and unrelated to feature work — every `./gradlew test` run reports 4 failures regardless of changes made.

Failing tests:
- `shouldNotBeCompleteWhenOnlySheetIdSaved`
- `shouldNotBeCompleteWhenOnlySignedIn`
- `shouldNotBeCompleteWhenNeitherSignedInNorSheetIdSaved`
- `shouldBeCompleteWhenBothSignedInAndSheetIdSaved`

## Proposed Solution

<!-- High-level description of the solution or feature. -->

Investigate the Mockito setup at line 24 of `OnboardingSetupTest.java`. Likely causes: an Android class being mocked without Robolectric/PowerMock support, a Mockito version incompatibility, or a missing `@RunWith` annotation. Fix the mock setup or replace with a test double that works in a plain JVM context.

## Acceptance Criteria

- [ ] All four `OnboardingSetupTest` tests pass
- [ ] No other tests regress as a result of the fix
- [ ] `./gradlew test` reports zero pre-existing failures

## Notes

- Confirmed pre-existing — fails on unmodified branch before any feature changes
- Mockito version in use: 5.8.0 (see `build.gradle`)
- Test file: `app/src/test/java/com/nutritrack/app/ui/OnboardingSetupTest.java:24`
