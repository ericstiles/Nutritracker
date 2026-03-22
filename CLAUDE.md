# test-spec-kit Development Guidelines

Auto-generated from all feature plans. Last updated: 2026-03-12

## Active Technologies
- Java 8 language features (Android), Java 11 build tooling + Google API Client for Android, Google Sheets API v4, Play Services Auth, Material Design Components, RecyclerView, Gson (001-nutrition-tracker)
- Google Sheets (remote), SharedPreferences (local cache) (001-nutrition-tracker)
- Java 8 language features (Android), Java 11 build tooling + Google API Client for Android, Google Sheets API v4, Play Services Auth, Material Design Components, RecyclerView, Gson, ML Kit Text Recognition (on-device) (001-nutrition-tracker)
- Java 8 (Android), Java 11 (build tooling) + Google Sheets API v4, Google API Client for Android, Play Services Auth, Material Design Components, Gson (005-sheet-cleanup)
- Google Sheets (remote tab deletion), SharedPreferences (retention period setting) (005-sheet-cleanup)
- Google Sheets (remote — read daily totals from multiple tabs), SharedPreferences (local cache) (002-weekly-nutrition-totals)
- Java 8 (Android), Java 11 (build tooling) + Material Design Components, Play Services Auth, Google Sheets API v4 (003-date-navigation)
- N/A (date state is in-memory, existing date picker already works) (003-date-navigation)
- N/A (calculated from existing DailyTotals data) (004-macro-percentages)
- Java 8 (Android), Java 11 (build tooling) + Material Design Components, SharedPreferences, Android Views (006-nutrient-goals)
- SharedPreferences (local — goal values alongside spreadsheet ID and retention period) (006-nutrient-goals)
- Java 8 (Android), Java 11 (build tooling) + Material Design Components, Android Views, SharedPreferences (007-cleanup-ux-rework)
- N/A — no new preferences (tab count is transient, not persisted) (007-cleanup-ux-rework)
- Java 8 (Android), Java 11 (build tooling) + Material Design Components, Android Views, Google Sheets API v4 (008-loading-overlay-meal-buttons)
- N/A — no new persistence (meal category is transient intent state) (008-loading-overlay-meal-buttons)
- Java 8 (Android source), Java 11 (build tooling) + Material Design Components (Chip, MaterialCardView), RecyclerView, (009-meal-detail-view)
- Google Sheets (remote — entries read/write), SharedPreferences via `FoodListCache` (009-meal-detail-view)
- Java 8 (Android source), Java 11 (build tooling) + Material Design Components, Google Sheets API v4, RecyclerView, Gson (010-fix-meal-nutrition)
- Google Sheets (remote — food list + daily entries), SharedPreferences (food list cache via `FoodListCache`) (010-fix-meal-nutrition)
- Java 8 (Android source), Java 11 (build tooling) + Material Design Components, Android Views (LinearLayout, ImageButton, TextView) (013-page-title-bar)
- N/A — purely UI layout change, no persistence (013-page-title-bar)

- Java 11 (build tooling), Java 8 language features (Android) + Google API Client for Android, Google Sheets API v4, Play Services Auth, Material Design Components, RecyclerView, Gson (001-nutrition-tracker)

## Project Structure

```text
src/
tests/
```

## Commands

# Add commands for Java 11 (build tooling), Java 8 language features (Android)

## Code Style

Java 11 (build tooling), Java 8 language features (Android): Follow standard conventions

## Recent Changes
- 013-page-title-bar: Added Java 8 (Android source), Java 11 (build tooling) + Material Design Components, Android Views (LinearLayout, ImageButton, TextView)
- 010-fix-meal-nutrition: Added Java 8 (Android source), Java 11 (build tooling) + Material Design Components, Google Sheets API v4, RecyclerView, Gson
- 009-meal-detail-view: Added Java 8 (Android source), Java 11 (build tooling) + Material Design Components (Chip, MaterialCardView), RecyclerView,


<!-- MANUAL ADDITIONS START -->
<!-- MANUAL ADDITIONS END -->
