# Automated Testing with Emulator Running

> **Status:** Backlog
> **Created:** 2026-05-24
> **Priority:** high

## Overview

Establish a working Espresso UI test workflow against the Android emulator, including documentation on how to run tests and at least one passing end-to-end test that demonstrates the setup.

## Problem Statement

The project has 11 `androidTest/` files but no documented process for running them locally, and several planned Espresso tests (T019, T020, T026, T031) are unwritten. Without a working example and runbook, UI testing remains a gap even though the emulator is available.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] At least one Espresso test passes against a running emulator (`./gradlew connectedAndroidTest`)
- [ ] Runbook documents how to start the emulator, run tests, and read results
- [ ] Existing `androidTest/` files compile and run without errors
- [ ] CI path identified (even if not yet wired up)

## Notes

- Emulator AVD `NutriTrack_API34` is already configured and bootable
- `adb` and `emulator` are on PATH via `.zshrc`
- Run command: `JAVA_HOME=... ./gradlew connectedAndroidTest`
- Good first test candidate: `SqliteRepositoryIntegrationTest` (already written, tests DB round-trip)
- Espresso tests T019, T020, T026, T031 still need to be written (per tasks.md)
