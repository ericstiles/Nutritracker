# Macro Tracking

> **Status:** Backlog
> **Created:** 2026-05-24
> **Priority:** medium

## Overview

Surface protein, carbs, and fat totals per meal and per day. NutriTrack already captures this data via food logging and the local food_list table — this item is about displaying it clearly in the UI.

## Problem Statement

The data for macro tracking (protein, fat, carbs, fiber) is already stored in the food_list and food_entries tables. However, the app does not yet show per-macro breakdowns prominently on the dashboard or meal detail views.

## Proposed Solution

<!-- High-level description of the solution or feature. -->

## Acceptance Criteria

- [ ] Dashboard shows daily totals for protein (g), carbs (g), fat (g), and fiber (g)
- [ ] Meal detail view shows macro breakdown per meal
- [ ] Data is sourced from local SQLite (no network required)

## Notes

- Core data already present — this is a display/UI task, not a data modeling task
- Fat display: decide whether to show grams of fat or fat calories (currently both are stored)
- Pairs with calorie-target.md for a complete nutrition dashboard
