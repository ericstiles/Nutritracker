# Fix Android Lint JDK Compatibility

> **Status:** Backlog
> **Created:** 2026-04-26
> **Priority:** medium

## Overview

`./gradlew lint` crashes with a JVM error on JDK 25.0.2 (Homebrew). Lint cannot run at all, so code quality checks are skipped on this machine.

## Problem Statement

JDK 25.0.2 (Homebrew) is incompatible with this project's Android Gradle Plugin version. `org.jetbrains.uast.UastFacade` fails to initialize, producing a `NoClassDefFoundError` crash. The failure is reproducible on the unmodified branch and is not caused by any feature code.

Root error chain:
- `IllegalArgumentException: 25.0.2`
- `NoClassDefFoundError: Could not initialize class org.jetbrains.uast.UastFacade`
- `ExceptionInInitializerError: Already disposed: MessageBus`

## Proposed Solution

<!-- High-level description of the solution or feature. -->

Either:
1. Pin the local JDK to a version supported by the current AGP (JDK 17 or 21 are typical safe choices), or
2. Upgrade AGP to a version that supports JDK 25.

## Acceptance Criteria

- [ ] `./gradlew lint` completes without a JVM crash
- [ ] Lint results (warnings/errors) are reported correctly
- [ ] Unit tests continue to pass after any dependency/toolchain change

## Notes

- Confirmed pre-existing on branch `033-burpees-workout` before any feature changes
- JDK in use: `openjdk version "25.0.2" 2026-01-20` (Homebrew)
- AGP version: see `build.gradle` / `libs.versions.toml`
