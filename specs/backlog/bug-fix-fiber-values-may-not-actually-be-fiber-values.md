# Bug Fix: Fiber Values May Not Actually Be Fiber Values

> **Status:** Backlog
> **Created:** 2026-04-23
> **Priority:** medium

## Overview

Fiber values displayed in the app may be reading from the wrong column or field in the data source, causing incorrect nutrition data to be shown to the user.

## Problem Statement

The fiber values shown in the app may not actually represent dietary fiber. This could be a column mapping error in the Google Sheets data or a parsing issue in the app. The bug needs to be confirmed by comparing what the app displays against the raw sheet data, and fixed if a mismatch is found.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] Confirmed whether fiber values displayed in the app match the actual fiber column in the Google Sheet
- [ ] If a mismatch exists, the root cause (wrong column index, wrong field name, etc.) is identified and fixed
- [ ] After fix, fiber values in the app match the source data for all food items

## Notes

<!-- Any open questions, dependencies, or considerations. -->
