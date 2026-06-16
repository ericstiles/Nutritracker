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
- Java 8 (Android source), Java 11 (build tooling) + Google Sheets API v4, Play Services Auth, Material Design Components, Gson, Mockito, JUnit 4 (012-daily-data-cache)
- In-memory `ConcurrentHashMap` (daily cache); `SharedPreferences` via `FoodListCache` (food list, existing) (012-daily-data-cache)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK, Material Design Components (`TextInputEditText`) (016-food-form-text-select)
- N/A — purely UI interaction change, no data persistence (016-food-form-text-select)
- N/A — purely UI interaction, no data persistence (017-net-carbs-auto-calculate)
- Java 8 (Android source), Java 11 (build tooling) + Play Services Auth (`GoogleSignIn`, `GoogleAccountCredential`), Material Design Components (018-auth-guard-start)
- N/A — no new persistence; session state managed by Play Services (018-auth-guard-start)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK, Play Services Auth (GoogleSignIn), SharedPreferences (019-sheets-setup-guard)
- SharedPreferences (`"nutritrack_settings"`, key `"spreadsheet_id"`) (019-sheets-setup-guard)
- Bash (shell script fix), Markdown (command file) + Claude Code slash command system, existing `create-new-feature.sh` (021-backlog-promote)
- N/A — file system only (`.claude/commands/`, `.specify/scripts/`) (021-backlog-promote)
- Java 8 (Android source), Java 11 (build tooling) + Google Sheets API v4, Google API Client for Android, Material Design Components, Gson (025-fix-food-default-col)
- Google Sheets (remote food list — "List" tab); SharedPreferences via `FoodListCache` (local cache) (025-fix-food-default-col)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK, `java.text.SimpleDateFormat`, `java.util.Calendar`, `java.util.Locale` (027-dashboard-date-header)
- N/A — display-only change (027-dashboard-date-header)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK, Material Design Components (TextInputLayout, TextInputEditText — existing, no new deps) (029-food-default-serving)
- Google Sheets (remote — food list "List" tab, col D); `FoodListCache` via SharedPreferences (local cache, automatically handles new field via Gson) (029-food-default-serving)
- Java 8 (Android source), Java 11 (build tooling) + JUnit Jupiter 5.10.2 (replacing JUnit 4.13.2), Mockito 5.8.0 (unchanged), `mockito-junit-jupiter` 5.8.0 (new, for future Mockito+JUnit5 tests) (030-junit5-migration)
- Java 8 (Android source), Java 11 (build tooling) + Google Sheets API v4, Google API Client for Android, Material Design Components (existing — no new deps) (031-capture-workouts)
- Google Sheets remote — "Workouts" tab (pre-existing); `SharedPreferences` for spreadsheet ID (via `SettingsActivity.getSpreadsheetId()`, existing) (031-capture-workouts)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK, Material Design Components (existing) (032-common-search-choices)
- N/A — suggestions are hardcoded; no new persistence (032-common-search-choices)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK, Material Design Components (existing), Google Sheets API v4 (existing — no new deps) (033-burpees-workout)
- Google Sheets remote — "Workouts" tab (pre-existing, no column changes) (033-burpees-workout)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK, Material Design Components (existing — no new deps) (034-quick-workout-choices)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK (SQLite built-in), JUnit 4.13.2, Mockito 5.8.0, Espresso 3.6.1 (035-local-database)
- Plain SQLite via `SQLiteOpenHelper` — no ORM; 3 tables: `food_entries`, `workout_entries`, `food_list` (035-local-database)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK (SharedPreferences, Views, Spinner) — no new third-party libraries (037-tdee-body-stats)
- `nutritrack_settings` SharedPreferences — six new scalar keys added (037-tdee-body-stats)
- SharedPreferences (`nutritrack_settings`) — new key `body_weight_goal` (038-weight-loss-goal)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK (SQLiteOpenHelper, SQLiteDatabase, AlertDialog) — no new external dependencies (039-flyway-migrations)
- Plain SQLite via `SQLiteOpenHelper`; new `schema_migrations` table added to `nutritrack.db` (039-flyway-migrations)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK built-in SQLite (`SQLiteOpenHelper`, `SQLiteDatabase`) — no new dependencies (040-daily-stats-snapshot)
- Plain SQLite via existing `MigrationRunner` / `MigrationRegistry` infrastructure (040-daily-stats-snapshot)
- Plain SQLite via existing `NutriTrackDatabase` / `DatabaseProvider`; `daily_snapshots` table (created by V2 migration in feature 040) (041-capture-daily-weight)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK, Material Design Components, RecyclerView (existing — no new deps) (042-weight-entry-screen)
- Plain SQLite via existing `DailySnapshotDao` / `DailySnapshotRepository`; `daily_snapshots` table (unchanged) (042-weight-entry-screen)
- SQLite via `SqliteEntryRepository` (local) — no schema changes (043-fix-saving-servings)
- Plain SQLite via existing `SQLiteOpenHelper` + `MigrationRunner`; two schema changes: `is_recipe` column in `food_list`, new `recipe_ingredients` table (044-meal-templates)
- Java 8 (Android source), Java 11 (build tooling) + `android.util.Log` (already on classpath — no new dependencies) (045-log-skipped-imports)
- SQLite via existing `FoodListDao` — no schema changes (045-log-skipped-imports)
- Java 8 (Android source), Java 11 (build tooling) + Espresso 3.7.0, AndroidJUnit4, `ActivityScenario` (already in `build.gradle`) (046-espresso-ui-tests)
- In-memory SQLite via `SQLiteDatabase.create(null)` for integration tests — no on-device file required (046-espresso-ui-tests)
- Java 8 (Android source), Java 11 (build tooling) + Google Sheets API v4, `SheetsEntryRepository` (existing), `SqliteEntryRepository` (existing), `GoogleAccountCredential` (existing), `ExecutorService` (background threading) (047-sheets-sync)
- SQLite (local entries via `FoodEntryDao`) + Google Sheets (remote via Sheets API v4) (047-sheets-sync)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK built-in SQLite (`SQLiteOpenHelper`, `SQLiteDatabase`) — no new external dependencies (048-meal-defaults)
- Plain SQLite via existing `MigrationRunner` / `MigrationRegistry` infrastructure; new `meal_quick_picks` table added by V4 migration (048-meal-defaults)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK built-in SQLite (`SQLiteOpenHelper`, `SQLiteDatabase`), Material Design Components (TextInputLayout/TextInputEditText — existing) — no new external dependencies (049-food-default-servings)
- `food_list.default_servings REAL` column — already exists in V1InitialSchema; no migration needed (049-food-default-servings)
- Java 8 language features (Android), Java 11 build tooling + Android SDK (SQLiteDatabase, LinearLayout, TextView) — no new external libraries (050-daily-streak)
- Plain SQLite via existing `SQLiteOpenHelper` — read-only from three existing tables (050-daily-streak)
- Java 8 (Android source), Java 11 (build tooling) + Material Design Components (Chip — already on classpath) (051-workout-chip)
- N/A — purely UI change, no new persistence (051-workout-chip)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK (LinearLayout, ScrollView, AlertDialog — all already on classpath) (052-daily-workout-list)
- Plain SQLite via existing `WorkoutEntryDao` — two new methods, no schema change (052-daily-workout-list)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK (SQLiteDatabase, SimpleDateFormat — all on classpath; no new libraries) (053-workout-save-time)
- Plain SQLite via existing `WorkoutEntryDao` + `MigrationRunner` / `MigrationRegistry` (053-workout-save-time)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK (SharedPreferences, BackupManager, Toast) — no new third-party libraries (054-persist-settings)
- SharedPreferences — `nutritrack_settings` (backed up), `nutritrack_cache` (excluded), `nutritrack_runtime` (excluded — new sentinel file) (054-persist-settings)
- Java 8 (Android source), Java 11 (build tooling) + Google Sheets API v4, Google API Client for Android, Android SDK (existing — no new dependencies) (055-workout-sheets-sync)
- SQLite via existing `WorkoutEntryDao` + `MigrationRunner`; Google Sheets remote (Workouts tab) (055-workout-sheets-sync)
- Java 8 (Android source), Java 11 (build tooling) + Google Sheets API v4, Google API Client for Android (existing — no new dependencies) (056-push-weight-sheets)
- SQLite (`daily_snapshots` table — existing); Google Sheets remote "wt" tab (056-push-weight-sheets)
- Java 8 (Android source), Java 11 (build tooling) + `google-api-services-pubsub:v1-rev20251104-2.0.0` (existing), `GoogleAccountCredential` (existing) (059-pubsub-sub-lifecycle)
- No new storage — installation UUID already in `nutritrack_runtime` SharedPreferences via `InstallationIdProvider` (059-pubsub-sub-lifecycle)
- Java 8 (Android source), Java 11 (build tooling) + `SheetsFoodRepository`, `FoodListDao`, `FoodListCache`, `PubSubPublisherAdapter`, `PubSubSubscriberAdapter` — all existing; no new dependencies (062-foodlist-pubsub-sync)
- SQLite `food_list` table (existing); `FoodListCache` SharedPreferences (existing) (062-foodlist-pubsub-sync)
- Java 8 (Android source), Java 11 (build tooling) + `google-api-services-sheets:v4-rev20240319-2.0.0` (existing) — `SortRangeRequest`, `GridRange`, `SortSpec`, `BatchUpdateSpreadsheetRequest`, `Request` all confirmed presen (063-sort-food-list)
- No change — existing SQLite + Google Sheets (063-sort-food-list)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK `TextWatcher`, `EditText` (existing — no new deps) (065-manage-food-search)
- No storage changes — filter operates on in-memory list only (065-manage-food-search)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK `AppCompatActivity`, `ActionBar` (existing — no new deps) (066-manage-food-toolbar)
- N/A — purely UI change, no data persistence (066-manage-food-toolbar)
- Java 8 (Android source), Java 11 (build tooling) + ArchUnit 1.3.0 (test-scoped), JUnit 4.13.2 (existing) (067-archunit-arch-rules)
- N/A — purely test infrastructure, no data persistence (067-archunit-arch-rules)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK built-in SQLite (`SQLiteOpenHelper`, `MigrationRunner`/`MigrationRegistry` — existing), Google Sheets API v4 (existing), existing PubSub `ChangeNotificationPort`/`FoodListSyncService` — no new dependencies (068-snapshot-food-entries-delete)
- SQLite (`food_entries` gains 12 per-serving nutrition columns, `recipe_ingredients` gains `ingredient_name`, via V6 migration with backfill); Google Sheets remote (`List` tab deletion — existing; per-date entry rows gain literal nutrition columns) (068-snapshot-food-entries-delete)
- Java 8 (Android source), Java 11 (build tooling) + `google-api-services-sheets:v4-rev20240319-2.0.0` (existing — no new dependencies) (069-fix-add-food-sheets-columns)
- Google Sheets (remote — "List" tab, columns A:Q); no change to local SQLite (`food_list` table / `FoodListDao`) (069-fix-add-food-sheets-columns)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK (SQLiteOpenHelper, SQLiteDatabase), Google Sheets API v4 (existing) (071-fix-nutrition-display)
- SQLite via `FoodEntryDao` (food_entries table, V6 snapshot columns); Google Sheets (per-date daily tabs) (071-fix-nutrition-display)
- Java 8 (Android source), Java 11 (build tooling) + Android SDK built-in SQLite (`SQLiteOpenHelper`/`SQLiteDatabase` — existing `FoodEntryDao`), Google Sheets API v4 (existing `SheetsEntryRepository`) — no new dependencies (070-fix-push-nutrition-zeros)
- SQLite `food_entries` table (12 nutrition snapshot columns already present via V6 migration, feature 068); Google Sheets remote (per-date daily tab, columns A:O) (070-fix-push-nutrition-zeros)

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
- 071-fix-nutrition-display: Added Java 8 (Android source), Java 11 (build tooling) + Android SDK (SQLiteOpenHelper, SQLiteDatabase), Google Sheets API v4 (existing)
- 070-fix-push-nutrition-zeros: Added Java 8 (Android source), Java 11 (build tooling) + Android SDK built-in SQLite (`SQLiteOpenHelper`/`SQLiteDatabase` — existing `FoodEntryDao`), Google Sheets API v4 (existing `SheetsEntryRepository`) — no new dependencies
- 069-fix-add-food-sheets-columns: Added Java 8 (Android source), Java 11 (build tooling) + `google-api-services-sheets:v4-rev20240319-2.0.0` (existing — no new dependencies)
- 068-snapshot-food-entries-delete: Added Java 8 (Android source), Java 11 (build tooling) + Android SDK built-in SQLite (`SQLiteOpenHelper`, `MigrationRunner`/`MigrationRegistry` — existing), Google Sheets API v4 (existing), existing PubSub `ChangeNotificationPort`/`FoodListSyncService` — no new dependencies


<!-- MANUAL ADDITIONS START -->
## Project Conventions

- Per-date cache persists when navigating between dates — always load from the existing cache first before making API calls; switching dates should load (or create) that date's cache without discarding other dates' cached data.
- After merging a feature branch, rebase onto main and delete the branch.
- **SQLite migration rule**: When adding a new `Migration` class to `MigrationRegistry`, `NutriTrackDatabase.DB_VERSION` MUST be incremented by 1. Without this, `SQLiteOpenHelper.onUpgrade()` never fires on existing installs and the new migration never runs. The version integer must equal the total number of migrations (V1 → 1, V2 → 2, etc.).
- **Gradle JAVA_HOME**: The project uses `jenv local 17.0.19` (`.java-version` file) with the jenv export plugin. In a new shell session, `JAVA_HOME` is set automatically — no prefix needed. If running in a shell where jenv hasn't activated (e.g., a non-interactive Claude Code shell), prefix with `JAVA_HOME="$(jenv prefix 17.0.19)"` as a fallback.

## Feature Development Workflow (MANDATORY)

For ANY request that changes app behavior, UI, or functionality, you MUST follow the spec-kit pipeline. Do NOT implement directly from a user description.

**Required pipeline:**
1. `/speckit.specify` — write the spec from the user's description
2. `/speckit.clarify` — resolve ambiguities (or skip if user explicitly says so)
3. `/speckit.plan` — generate implementation plan, data model, contracts
4. `/speckit.tasks` — generate task list with TDD approach
5. `/speckit.implement` — execute all tasks

**If a user describes a feature or change without invoking the pipeline:**
- Do not implement it
- Respond: "I'll start the spec-kit pipeline for this. Running `/speckit.specify`…" and invoke it immediately

**Exceptions (no pipeline needed):**
- Bug fixes to code written in the current session
- Purely cosmetic micro-tweaks explicitly described as such by the user
- Questions, analysis, or read-only tasks (coverage reports, etc.)
<!-- MANUAL ADDITIONS END -->


<!-- BEGIN BEADS INTEGRATION v:1 profile:minimal hash:7510c1e2 -->
## Beads Issue Tracker

This project uses **bd (beads)** for issue tracking. Run `bd prime` to see full workflow context and commands.

### Quick Reference

```bash
bd ready              # Find available work
bd show <id>          # View issue details
bd update <id> --claim  # Claim work
bd close <id>         # Complete work
```

### Rules

- Use `bd` for ALL task tracking — do NOT use TodoWrite, TaskCreate, or markdown TODO lists
- Run `bd prime` for detailed command reference and session close protocol
- Use `bd remember` for persistent knowledge — do NOT use MEMORY.md files

**Architecture in one line:** issues live in a local Dolt DB; sync uses `refs/dolt/data` on your git remote; `.beads/issues.jsonl` is a passive export. See https://github.com/gastownhall/beads/blob/main/docs/SYNC_CONCEPTS.md for details and anti-patterns.

## Session Completion

**When ending a work session**, you MUST complete ALL steps below. Work is NOT complete until `git push` succeeds.

**MANDATORY WORKFLOW:**

1. **File issues for remaining work** - Create issues for anything that needs follow-up
2. **Run quality gates** (if code changed) - Tests, linters, builds
3. **Update issue status** - Close finished work, update in-progress items
4. **PUSH TO REMOTE** - This is MANDATORY:
   ```bash
   git pull --rebase
   git push
   git status  # MUST show "up to date with origin"
   ```
5. **Clean up** - Clear stashes, prune remote branches
6. **Verify** - All changes committed AND pushed
7. **Hand off** - Provide context for next session

**CRITICAL RULES:**
- Work is NOT complete until `git push` succeeds
- NEVER stop before pushing - that leaves work stranded locally
- NEVER say "ready to push when you are" - YOU must push
- If push fails, resolve and retry until it succeeds
<!-- END BEADS INTEGRATION -->
