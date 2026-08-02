# NutriTrack Android — Development Guidelines

Last updated: 2026-06-19

## Technology Stack

- **Language**: Java 11 (source and build tooling), Android SDK 34 (minSdk 26)
- **Build**: Gradle with JaCoCo coverage, jenv 17 for JAVA_HOME
- **Data (local)**: Plain SQLite via `SQLiteOpenHelper` — 6 migrations (V1–V6), managed by `MigrationRunner`/`MigrationRegistry`
- **Data (remote)**: Google Sheets API v4 (food entries, workouts, weight on per-date tabs + "List"/"Workouts"/"wt" tabs)
- **Auth**: Google Play Services Auth (`GoogleSignIn`, `GoogleAccountCredential`)
- **Sync**: Google Cloud Pub/Sub for change notifications (`PubSubPublisherAdapter`/`PubSubSubscriberAdapter`)
- **UI**: Material Design Components, RecyclerView, ConstraintLayout
- **Other**: Gson, ML Kit Text Recognition (on-device)
- **Testing**: JUnit 4, Mockito 5.8.0, Robolectric 4.12.2, Espresso 3.7.0, ArchUnit 1.3.0

## Project Structure

```text
app/src/main/java/com/nutritrack/app/
├── adapter/       # RecyclerView adapters
├── cache/         # SharedPreferences caches (FoodListCache, etc.)
├── db/            # SQLite DAOs, migrations, DatabaseProvider
│   └── migrations/  # V1InitialSchema through V6FoodEntryNutritionSnapshot
├── handler/       # Change handlers (Meal, Workout, Weight, FoodList)
├── model/         # Domain models (Food, FoodEntry, WorkoutEntry, DailySnapshot, etc.)
├── pubsub/        # Pub/Sub adapters and subscription lifecycle
├── repository/    # Data repositories (Sqlite*, Sheets*, DailySnapshot*)
├── service/       # Business services (FoodListSyncService, etc.)
├── streak/        # Daily streak calculation
├── ui/            # Activities (Dashboard, MealDetail, Settings, etc.)
└── util/          # Utility classes

app/src/test/         # Unit tests (JUnit 4 + Mockito + Robolectric)
app/src/androidTest/  # Instrumented tests (Espresso)
```

## Commands

```bash
./gradlew assembleDebug              # Build debug APK
./gradlew testDebugUnitTest          # Run unit tests
./gradlew jacocoUnitTestReport       # Generate coverage report (app/build/reports/jacoco/jacocoUnitTestReport/html/index.html)
./gradlew jacocoCoverageVerification # Fail if non-UI line coverage < 70%
./gradlew lint                       # Android lint
```

## Code Style

- Java 11 standard conventions
- Immutable data objects preferred
- Repository pattern for all data access (SQLite and Sheets)
- Change handlers for cross-cutting Sheets sync concerns

## Design Principles

**SOLID** — enforced on all production code:
- **Single Responsibility**: one reason to change per class/module
- **Open/Closed**: extend via new classes, not modifying existing ones
- **Liskov Substitution**: subtypes must be drop-in replaceable for their base types
- **Interface Segregation**: small, focused interfaces — no forced unused dependencies
- **Dependency Inversion**: depend on abstractions (e.g., repository interfaces), not concrete implementations

**TDD** — mandatory for new features and bug fixes:
1. Write test first (RED) — test must fail
2. Write minimal implementation (GREEN) — test must pass
3. Refactor (IMPROVE) — clean up while tests stay green
4. Verify coverage — 70% minimum enforced by JaCoCo gate

## SQLite Schema (DB_VERSION = 6)

| Table | Description |
|-------|-------------|
| `food_entries` | Per-date food entries with 12 snapshotted nutrition columns (V6) |
| `workout_entries` | Workout entries with timestamp (V5) |
| `food_list` | Master food list with `is_recipe` flag, `default_servings` |
| `daily_snapshots` | Daily weight/stats snapshots (V2) |
| `recipe_ingredients` | Recipe ingredient links with `ingredient_name` (V3, updated V6) |
| `meal_quick_picks` | Saved meal quick-pick selections (V4) |
| `schema_migrations` | Migration history tracking |

## Project Conventions

- Per-date cache persists when navigating between dates — always load from the existing cache first before making API calls; switching dates should load (or create) that date's cache without discarding other dates' cached data.
- After merging a feature branch, rebase onto main and delete the branch.
- **SQLite migration rule**: When adding a new `Migration` class to `MigrationRegistry`, `NutriTrackDatabase.DB_VERSION` MUST be incremented by 1. Without this, `SQLiteOpenHelper.onUpgrade()` never fires on existing installs and the new migration never runs. The version integer must equal the total number of migrations (V1 → 1, V2 → 2, etc.).
- **Gradle JAVA_HOME**: The project uses `jenv local 17` (`.java-version` file) with the jenv export plugin. `JAVA_HOME` is exported from `~/.zshenv` (via jenv init), so it's set automatically in every shell — interactive or not, including Claude Code's Bash tool. No prefix needed.
- **Coverage gate**: JaCoCo enforces 70% line coverage on non-UI packages (`ui/` and `adapter/` are excluded — covered by Espresso instead).

## Common Mistakes

- SQLite DB_VERSION must equal the total migration count — forgetting to increment it means `onUpgrade()` never fires on existing installs
- Per-date cache must persist when navigating between dates — never discard other dates' cached data when switching
- JaCoCo coverage gate excludes `ui/` and `adapter/` packages — don't expect coverage metrics from those; they're covered by Espresso instead
- Always run `./gradlew testDebugUnitTest` before committing

## Verification Scripts

- `scripts/check-build.sh` — build, tests, coverage gate, lint (all must PASS)
- `scripts/check-architecture.sh` — ArchUnit rules, DB_VERSION consistency, forbidden imports
- `scripts/check-consistency.sh` — source packages vs docs, migration count, TODO scan

## Automated Maintenance

- `.claude/agents/doc-gardener.md` — subagent that fixes documentation drift (never modifies code)
- `.github/workflows/consistency-check.yml` — weekly cron + PR trigger for drift detection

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

## Active Technologies
- Java 11 (Android SDK 34, minSdk 26) + MPAndroidChart (`com.github.mikephil.charting.charts.LineChart`), Android SQLite (`SQLiteOpenHelper`) (077-weight-graph-missing-dates)
- Local SQLite — `daily_snapshots` table (`weight_lbs`, `date`) via `DailySnapshotDao` (077-weight-graph-missing-dates)
- Java 11 (source and build tooling), Android SDK 34 (minSdk 26) + MPAndroidChart (`com.github.mikephil.charting.charts.LineChart`, `IndexAxisValueFormatter`) — already in use, no new dependency (078-weight-graph-label)
- Local SQLite — `daily_snapshots` table (`weight_lbs`, `date`) via `DailySnapshotRepository.getWeightHistory(endDate, days)` — no schema changes, read-only consumer of existing 077 data shape (078-weight-graph-label)
- Docker Compose v2 (`docker compose`) joining `server/db` and `server/api` on one network — no new application code, DB port never published, API published host-local only (`127.0.0.1:8000`) (079-docker-network-isolation)
- PostgreSQL 16 via `server/db`, unchanged schema — no schema changes, network topology only (079-docker-network-isolation)

## Recent Changes
- 077-weight-graph-missing-dates: Added Java 11 (Android SDK 34, minSdk 26) + MPAndroidChart (`com.github.mikephil.charting.charts.LineChart`), Android SQLite (`SQLiteOpenHelper`)
