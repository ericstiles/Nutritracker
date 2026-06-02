# Address Android Lint Warnings

> **Status:** Backlog
> **Created:** 2026-06-01
> **Priority:** low

## Overview

The project currently has 124 lint warnings that are advisory but represent code quality debt. None are errors — all warnings are pre-existing and do not block builds or tests. Addressing them would improve maintainability and may catch latent bugs.

## Problem Statement

Running `./gradlew lint` reports 0 errors and 124 warnings. The warnings accumulate from multiple features and are never addressed because they are not blocking. Left unresolved, they grow and may eventually mask real issues.

## Warning Breakdown (as of 2026-06-01)

| Count | Type | Description |
|-------|------|-------------|
| 33 | `SetTextI18n` | Number formatting without explicit locale (e.g. `String.valueOf(double)`) |
| 26 | `HardcodedText` | String literals in XML layouts that should use `@string/` resources |
| 14 | `UnusedResources` | Resource IDs or strings declared but never referenced |
| 7 | `GradleDependency` | Outdated dependencies available with newer stable versions |
| 6 | `DefaultLocale` | String operations (e.g. `toLowerCase()`) without explicit `Locale` |
| 6 | `PluralsCandidate` | Hardcoded plural forms that should use `<plurals>` resource |
| 5 | `NotifyDataSetChanged` | RecyclerView adapters using broad invalidation instead of diff |
| 5 | `DisableBaselineAlignment` | LinearLayouts with `layout_weight` missing `baselineAligned="false"` |
| 4 | `Overdraw` | UI layers drawing over each other unnecessarily |
| 4 | `ButtonStyle` | Buttons using default style where outlined/text style is more appropriate |

## Proposed Solution

Address warnings in priority order:
1. **`SetTextI18n` / `DefaultLocale`** — use `Locale.US` for internal formatting, `Locale.getDefault()` for user-visible strings
2. **`GradleDependency`** — update outdated dependencies in `build.gradle`
3. **`UnusedResources`** — remove dead strings/layouts to reduce binary size
4. **`HardcodedText`** — extract remaining hardcoded strings to `strings.xml`
5. **`PluralsCandidate`** — convert relevant strings to `<plurals>` resources
6. Lower priority: `NotifyDataSetChanged`, `DisableBaselineAlignment`, `Overdraw`, `ButtonStyle`

## Acceptance Criteria

- [ ] `./gradlew lint` reports 0 errors and materially fewer warnings (target: under 30)
- [ ] No regressions in unit test suite
- [ ] `SetTextI18n` and `DefaultLocale` warnings fully resolved

## Notes

- Full lint report: `app/build/reports/lint-results-debug.html`
- All 124 warnings are pre-existing — none were introduced by feature 041
- `GradleDependency` updates should be tested carefully against API compatibility
