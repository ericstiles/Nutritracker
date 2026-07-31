# Data Model: Always Show Date Label for Recorded Weight Points

**Feature**: 078-weight-graph-label
**Date**: 2026-07-30

No new persisted entities, schema changes, or in-memory data-shaping types. This feature only changes a display condition (whether an axis label string is empty or populated) inside `WeightProgressActivity.loadWeightData`, operating on data already produced by 077's `WeightEntry` list (`DailySnapshotRepository.getWeightHistory(endDate, days)`).

No columns added or modified in `daily_snapshots`. `NutriTrackDatabase.DB_VERSION` is unaffected.
