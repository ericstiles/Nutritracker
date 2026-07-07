# NutriTrack

Local-first Android nutrition and workout tracker. Food, workout, and daily weight entries are stored in a local SQLite database — no internet connection required to use the app. A Google Sheets import is available in Settings to seed the food list from a spreadsheet.

## Features

- **Food logging** — search a local food list, adjust servings, categorize by meal (Breakfast, Lunch, Dinner, Snack), and save entries per day
- **Workout logging** — record workout type and value (e.g. reps, minutes) per day
- **Daily weigh-in** — log morning weight; stored in the local database for trend tracking
- **Recipes** — group food list items into named recipes; log a recipe as a single entry
- **Date navigation** — browse any past or future date; each date has its own independent entry set
- **Nutrition dashboard** — daily calorie, protein, carb, fat, and fiber totals per meal
- **Food list import** — pull food items from a Google Sheet into the local database via Settings
- **Body stats & TDEE** — enter height, weight, activity level; app estimates TDEE and suggests a calorie target

## Development Notes

### Harness Sandbox Image

The agent harness runs unit tests in a Docker container defined in `docker/Dockerfile`. It extends `gradle:8.7-jdk17` with the Android SDK (platform 34, build-tools 34.0.0) and pre-warms the Gradle and Maven dependency caches so builds don't require network access at test time.

**Build the image** (run from the project root):

```bash
docker build --platform linux/amd64 -t ww-app-claude-android:latest -f docker/Dockerfile .
```

The build takes ~3 minutes on first run; subsequent builds are fast due to Docker layer caching. Rebuild when `build.gradle` dependencies change.

The harness uses this image automatically via `harness.yaml`:

```yaml
sandbox:
  image: ww-app-claude-android:latest
```

#### Apple Silicon / Colima requirements

Android's `build-tools` (AAPT2, `d8`, etc.) ship **x86-64-only Linux binaries** — there is no arm64-Linux build. On an Apple Silicon Mac this means the image **must** be built and run as `linux/amd64` (see the `--platform linux/amd64` flag above and the `FROM --platform=linux/amd64 gradle:8.7-jdk17` pin in `docker/Dockerfile`), and Docker must be able to emulate x86-64. Running the arm64 image directly fails AAPT2's daemon startup with a generic, misleading error:

```
AAPT2 aapt2-8.2.0-10154469-linux Daemon #2: Daemon startup failed
This should not happen under normal circumstances, please file an issue if it does.
```

If Docker runs via **Colima**, its VM needs enough CPU/RAM to run emulated JVMs — x86-64 emulation (QEMU, or Rosetta if enabled) adds real memory/CPU overhead per process, and Gradle spins up both a build daemon and separate test-worker JVMs. Colima's default (2 CPU / 2GiB) is not enough and the daemon gets OOM-killed by the VM mid-build (`Gradle build daemon disappeared unexpectedly`). Resize it:

```bash
colima stop
colima start --cpu 4 --memory 8 --disk 100 --arch aarch64 --vm-type=vz --mount-type=virtiofs
```

This does **not** require installing Rosetta — Colima's default QEMU x86-64 emulation is sufficient (just slower than Rosetta would be). Verify the VM's resources and the image's architecture before running the harness:

```bash
colima status --json                                              # confirm cpu/memory
docker image inspect ww-app-claude-android:latest --format '{{.Architecture}}'  # must print amd64
```

### Testing on the Emulator

#### Prerequisites

AVDs available: `NutriTrack_API34` (recommended), `Medium_Phone_API_36.1`

`adb` and `emulator` are on PATH via `.zshrc`. JAVA_HOME must be JDK 17:
```bash
export JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.19/libexec/openjdk.jdk/Contents/Home
```

#### Start the emulator

```bash
emulator -avd NutriTrack_API34 -no-snapshot-load &
adb wait-for-device
```

If `emulator` is not on PATH (e.g. in a Claude Code shell), use the full path:

```bash
~/Library/Android/sdk/emulator/emulator -avd NutriTrack_API34 &
```

Run this in a **separate terminal window** — it needs to stay running. Wait for the Android home screen before deploying.

#### Install and launch the app

```bash
./gradlew installDebug
adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER com.nutritrack.app/.ui.DashboardActivity
```

#### Run unit tests (no device required)

```bash
./gradlew test
```

Results: `app/build/reports/tests/testDebugUnitTest/index.html`

#### Run instrumented tests (emulator required)

```bash
./gradlew connectedAndroidTest
```

Run a single test class:
```bash
./gradlew connectedAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.nutritrack.app.db.SqliteRepositoryIntegrationTest
```

Results: `app/build/reports/androidTests/connected/debug/index.html`

```bash
open app/build/reports/androidTests/connected/debug/index.html
```

#### View logs

**Live logcat during a test run** (run in a separate terminal):
```bash
adb logcat | grep -E "nutritrack|FoodEntryDao|SheetsImportService|AndroidRuntime|TestRunner"
```

**Dump current log buffer and exit:**
```bash
adb logcat -d | grep -E "nutritrack|FAILURE|Error"
```

**Filter by severity (errors only):**
```bash
adb logcat "*:E"
```

### Managing the Local Database

The SQLite database lives in the app's private data sandbox on the device:

```
/data/data/com.nutritrack.app/databases/nutritrack.db
```

**Data lifecycle:**
- Survives app updates and reinstalls — Android preserves app data by default
- Wiped when the user uninstalls the app or clears app data in Settings
- Also wiped when `connectedAndroidTest` does a full uninstall/reinstall cycle during testing

**Back up the database before running instrumented tests:**
```bash
adb pull /data/data/com.nutritrack.app/databases/nutritrack.db ~/Desktop/nutritrack-backup.db
```

**Restore it after reinstalling:**
```bash
adb push ~/Desktop/nutritrack-backup.db /data/data/com.nutritrack.app/databases/nutritrack.db
```

**Inspect the database directly** (requires Android Studio or SQLite CLI):
```bash
adb pull /data/data/com.nutritrack.app/databases/nutritrack.db /tmp/nutritrack.db
sqlite3 /tmp/nutritrack.db ".tables"
sqlite3 /tmp/nutritrack.db "SELECT * FROM food_entries ORDER BY date DESC LIMIT 10;"
```

### Database Migrations

Schema changes are managed by a Flyway-inspired versioned migration runner. Flyway itself is JDBC-only and has no Android SQLite adapter, so the runner is hand-rolled with the same semantics.

**Key files:**

| File | Purpose |
|------|---------|
| `app/src/main/java/com/nutritrack/app/db/Migration.java` | Interface each migration implements |
| `app/src/main/java/com/nutritrack/app/db/MigrationRunner.java` | Applies pending migrations, validates ordering, tracks history |
| `app/src/main/java/com/nutritrack/app/db/MigrationRegistry.java` | Ordered list of all migration instances |
| `app/src/main/java/com/nutritrack/app/db/migrations/V1InitialSchema.java` | V1 — creates `food_entries`, `workout_entries`, `food_list` |
| `app/src/main/java/com/nutritrack/app/db/migrations/V2DailySnapshot.java` | V2 — creates `daily_snapshots` |

**How it works:**

On every app launch `NutriTrackDatabase` calls `MigrationRunner.runMigrations()`, which:

1. Creates `schema_migrations` table if it doesn't exist
2. Validates the registered list for duplicate version numbers
3. Detects if the DB version is ahead of the code (downgrade guard)
4. Detects existing V1 installs (no `schema_migrations` but `food_entries` present) and bootstraps a synthetic V1 history record without re-running the DDL
5. Applies each unapplied migration in version order inside a transaction — a failure rolls back and throws `MigrationException`

Migration history is visible via:
```bash
sqlite3 /tmp/nutritrack.db "SELECT * FROM schema_migrations ORDER BY version;"
```

**Table structure:**

```mermaid
erDiagram
    food_entries {
        INTEGER id PK
        TEXT date
        TEXT food_name
        REAL serving_count
        TEXT meal_category
    }

    workout_entries {
        INTEGER id PK
        TEXT date
        TEXT workout_type
        TEXT value
    }

    food_list {
        INTEGER id PK
        TEXT name UK
        TEXT category
        REAL serving_size
        REAL default_servings
        TEXT measurement
        REAL calories
        REAL fat_calories
        REAL protein
        REAL total_fat
        REAL sat_fat
        REAL net_carbs
        REAL carbohydrates
        REAL fiber
        REAL sugar
        REAL cholesterol
        REAL sodium
        REAL potassium
    }

    daily_snapshots {
        TEXT date PK
        REAL weight_lbs
        INTEGER calorie_goal
        REAL protein_goal_g
        REAL fat_goal_g
        REAL carbs_goal_g
        REAL fiber_goal_g
    }

    schema_migrations {
        INTEGER version PK
        TEXT description
        TEXT applied_at
    }

    food_entries }o--|| food_list : "food_name → name (soft ref)"
```

`food_entries.food_name` references `food_list.name` by value — no enforced foreign key. `daily_snapshots` stores optional daily weight and goal values keyed by date. `schema_migrations` is the migration history table; the other four are application data.

**Adding a new migration:**

1. Create `VNDescription.java` in `app/src/main/java/com/nutritrack/app/db/migrations/`:

```java
public class V2AddCalorieGoal implements Migration {
    @Override public int getVersion() { return 2; }
    @Override public String getDescription() { return "Add calorie_goal column"; }

    @Override
    public void migrate(SQLiteDatabase db) {
        db.execSQL("ALTER TABLE food_entries ADD COLUMN calorie_goal REAL");
    }
}
```

2. Register it in `MigrationRegistry.getMigrations()`:

```java
return Arrays.asList(
    new V1InitialSchema(),
    new V2AddCalorieGoal()   // ← append here
);
```

**Rules enforced at startup:**
- Version numbers must be unique — duplicates throw `MigrationException` before any migration runs
- Out-of-order versions (e.g. registering V1.5 after V2 is already applied) are rejected as a hard error
- If the DB's highest applied version exceeds the highest registered version, the app shows an error dialog and force-closes (downgrade protection)
- A failed migration rolls back its transaction and shows "App failed to start. Please reinstall."

### Google Cloud Pub/Sub — Real-Time Cross-Device Sync

When the same Google account is signed in on multiple devices, changes made on one device (a new meal entry, workout, or weight log) are pushed to the others in near-real time via Google Cloud Pub/Sub. Each device independently manages its own subscription lifecycle: it creates a subscription on sign-in and deletes it on sign-out.

#### Prerequisites

Before Pub/Sub sync works, a human administrator must do the following **once** in the GCP Console:

1. Create a GCP project (e.g. `nutritrack-490120`)
2. Enable the **Cloud Pub/Sub API**
3. Create a topic (e.g. `Nutritrack-meals`)
4. Grant the signed-in Google account the **Pub/Sub Editor** role (`roles/pubsub.editor`) on the project — this allows the app to create/delete subscriptions and publish/pull messages

The app manages per-device subscriptions automatically after that. No manual subscription setup is needed.

**In-app configuration:** Enter the GCP Project ID in Settings before signing in. The topic ID is baked into the build via `local.properties` → `BuildConfig.PUBSUB_TOPIC_ID`.

#### Architecture

The Pub/Sub integration follows a hexagonal (ports and adapters) design. Domain code never touches the Pub/Sub SDK directly.

```
┌─────────────────────────────────────────────────────────────────┐
│  Outbound (publish)                                             │
│                                                                 │
│  MealSyncService ──┐                                            │
│  WorkoutSyncService─┤─→ ChangeNotificationPort (interface)      │
│  WeightSyncService ─┘        │                                  │
│                              ↓                                  │
│                     PubSubPublisherAdapter ──→ GCP topic        │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│  Inbound (subscribe)                                            │
│                                                                 │
│  GCP subscription ──→ PubSubSubscriberAdapter (polls every 30s) │
│                              │                                  │
│                              ↓                                  │
│                       ChangeEventRouter                         │
│                       ├─ MealChangeHandler                      │
│                       ├─ WorkoutChangeHandler                   │
│                       ├─ WeightChangeHandler                    │
│                       └─ FoodListChangeHandler                  │
└─────────────────────────────────────────────────────────────────┘
```

**Key files:**

| File | Purpose |
|------|---------|
| `pubsub/ChangeNotificationPort.java` | Outbound port interface — domain calls this to publish a change |
| `pubsub/PubSubPublisherAdapter.java` | Implements the port; serializes and publishes to GCP |
| `pubsub/PubSubSubscriberAdapter.java` | Polls the device's subscription, routes inbound events; owns create/delete lifecycle |
| `pubsub/PubSubConfig.java` | Derives topic and subscription resource names from config |
| `pubsub/ChangeEvent.java` | Domain event: entity ID, type, changedBy, timestamp, changed fields |
| `pubsub/ChangeEventRouter.java` | Dispatches inbound events to the correct handler by entity type |
| `pubsub/ChangeEntityType.java` | Enum: `MEAL_ENTRY`, `WORKOUT_ENTRY`, `WEIGHT_ENTRY`, `FOOD_LIST` |

#### Subscription Lifecycle

Each device gets its own subscription, named after the device's stable installation UUID:

```
Nutritrack-meals-{installationId}
e.g. Nutritrack-meals-a3f9bc12-ef56-...
```

The installation UUID is generated once on first launch and persisted in `nutritrack_runtime` SharedPreferences (excluded from cloud backup so it is stable per install, not per account).

| Event | Action |
|-------|--------|
| User signs in | `PubSubSubscriberAdapter.createSubscription()` called on background thread before polling starts. HTTP 409 (already exists) is treated as success — safe for reinstalls. |
| User signs out | `PubSubSubscriberAdapter.deleteSubscription()` fired on a background thread (fire-and-forget). HTTP 404 (already gone) is treated as success. Sign-out completes regardless of the deletion outcome. |
| App uninstalled without sign-out | Subscription is orphaned but GCP automatically expires inactive subscriptions after 31 days (configured via `ExpirationPolicy.ttl = 2678400s`). |

Both operations fail safely — a network error or permission error logs a warning but does not block sign-in or sign-out.

#### Publishing a Change

A message is published whenever a local change is successfully written to Google Sheets:

| Sync service | Trigger | `entityType` attribute |
|---|---|---|
| `MealSyncService` | Food entry saved to Sheets | `MEAL_ENTRY` |
| `WorkoutSyncService` | Workout entry saved to Sheets | `WORKOUT_ENTRY` |
| `WeightSyncService` | Daily weight snapshot saved to Sheets | `WEIGHT_ENTRY` |

Each message carries a `changedBy` attribute set to the publishing device's installation ID. Subscribing devices that see their own ID in `changedBy` silently discard the message — no double-refresh.

Messages that have already been processed are tracked in a bounded in-memory LRU set (capacity 100) to deduplicate redeliveries.

#### Message Format

Messages are JSON-encoded and Base64-wrapped in the Pub/Sub `data` field, with key metadata also in `attributes` for fast filtering:

```json
{
  "entityId": "2026-06-12",
  "entityType": "MEAL_ENTRY",
  "changedBy": "a3f9bc12-ef56-...",
  "occurredAt": "2026-06-12T14:32:00Z",
  "changedFields": {
    "date": "2026-06-12",
    "entryCount": 3
  }
}
```

Pub/Sub `attributes`:
```
changedBy   = a3f9bc12-ef56-...
entityType  = MEAL_ENTRY
```

#### Polling

`PubSubSubscriberAdapter` uses a `ScheduledExecutorService` to pull messages every 30 seconds. It pulls up to 10 messages per call and acknowledges them in a single batch after processing. If a message fails to parse (unknown `entityType`, malformed JSON), it is acknowledged and discarded so it doesn't block subsequent messages.

#### Configuration (`local.properties`)

`local.properties` is not committed to source control. Add the following to enable Pub/Sub:

```properties
pubsub.topicId=Nutritrack-meals
```

The subscription ID is no longer configured here — it is derived dynamically at runtime from the topic ID and the device's installation UUID.

#### Running the Live Integration Test

A live integration test verifies the full lifecycle against the real GCP project:

```bash
TOKEN=$(gcloud auth print-access-token --scopes=https://www.googleapis.com/auth/cloud-platform)
JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew testReleaseUnitTest \
  -Dpubsub.integration=true \
  "-Dpubsub.access.token=$TOKEN"
```

The test (`PubSubIntegrationTest`) is skipped in normal `./gradlew test` runs. It covers:
- **Round-trip** — publish to the topic, pull from the static subscription, verify message attributes
- **Lifecycle** — create a per-device subscription, publish, receive on that subscription, delete it

Use `testReleaseUnitTest` (not `testDebugUnitTest`) — the debug build type has JaCoCo coverage instrumentation enabled which conflicts with the JaCoCo runtime agent.

#### Logcat Tags

| Tag | What to watch |
|-----|---------------|
| `PubSubSubscriber` | `createSubscription: created` / `already exists` / `failed` |
| `PubSubSubscriber` | `deleteSubscription: deleted` / `already gone` / `failed` |
| `PubSubSubscriber` | `pollOnce:` poll results and errors |
| `PubSubPublisher` | `publishChange:` publish success and errors |
| `DashboardActivity` | `startSubscriber:` / `stopSubscriber:` lifecycle events |

```bash
adb logcat | grep -E "PubSubSubscriber|PubSubPublisher|DashboardActivity"
```
