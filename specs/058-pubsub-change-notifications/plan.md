# Implementation Plan: Pub/Sub Change Notifications

**Branch**: `058-pubsub-change-notifications` | **Date**: 2026-06-11 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/058-pubsub-change-notifications/spec.md`

## Summary

Add Google Cloud Pub/Sub change notifications to the NutriTrack Android app using the hexagonal ports-and-adapters pattern. When the app saves meal entries, workout entries, weight entries, or adds a food list item, it publishes a `ChangeEvent` via the Pub/Sub REST API before writing to Google Sheets (Sheets write is gated on a successful publish). A background polling subscriber receives events from other clients and applies them to the local SQLite database and visible UI, discarding self-originated messages via an app-installation UUID.

---

## Technical Context

**Language/Version**: Java 8 (Android source), Java 11 (build tooling)
**Primary Dependencies**: Google API Client for Android (existing), Gson (existing), google-api-services-pubsub (new REST client)
**Storage**: SQLite via existing DAOs + SharedPreferences (installation UUID)
**Testing**: JUnit 4 (unit), Mockito 5.8.0 (mocking), Espresso (UI integration)
**Target Platform**: Android (existing minSdk)
**Project Type**: Mobile app
**Performance Goals**: Publish + Sheets write ≤ 5 s end-to-end; inbound event applied to UI ≤ 10 s from publication
**Constraints**: Must not gate local SQLite persistence on publish outcome; subscriber polling must not drain battery; APK size increase must be minimal (prefer REST over gRPC)
**Scale/Scope**: Low-volume personal health app; single user; ~4 entity types; messages < 1 KB each

---

## Constitution Check

| Principle | Status | Notes |
|-----------|--------|-------|
| BDD (Given/When/Then scenarios) | ✅ Pass | 5 user stories with acceptance scenarios in spec |
| SOLID — Single Responsibility | ✅ Pass | Publisher adapter, subscriber adapter, router, and sync services are distinct classes |
| SOLID — Open/Closed | ✅ Pass | `ChangeNotificationPort` and `ChangeEventHandler` interfaces allow new entity types without modifying existing code |
| SOLID — Liskov Substitution | ✅ Pass | No inheritance hierarchies introduced |
| SOLID — Interface Segregation | ✅ Pass | `ChangeNotificationPort` (1 method) and `ChangeEventHandler` (1 method) are minimal |
| SOLID — Dependency Inversion | ✅ Pass | High-level sync services depend on port interfaces, not concrete adapters |
| TDD cycle | ✅ Required | Every task must follow RED→GREEN→REFACTOR |
| Conventional commits | ✅ Required | All commits via `/Users/wilder/repo/pre-commit-scripts/scripts/` |

*No constitution violations. Complexity Tracking table not required.*

---

## Project Structure

### Documentation (this feature)

```text
specs/058-pubsub-change-notifications/
├── plan.md              ← this file
├── research.md          ← Phase 0 output
├── data-model.md        ← Phase 1 output
├── quickstart.md        ← Phase 1 output
├── contracts/
│   └── change-event-schema.md
└── tasks.md             ← /speckit.tasks output (not yet created)
```

### Source Code (repository root)

```text
app/src/main/java/com/nutritrack/app/
├── pubsub/
│   ├── ChangeEvent.java                   ← domain model (entityId, type, sender, timestamp, fields)
│   ├── ChangeEntityType.java              ← enum: MEAL_ENTRY, WORKOUT_ENTRY, WEIGHT_ENTRY, FOOD_LIST_ITEM
│   ├── ChangeNotificationPort.java        ← outbound port: publishChange(ChangeEvent) throws PublishException
│   ├── PublishException.java              ← checked exception for publish failures
│   ├── ChangeEventHandler.java            ← inbound port: onChange(ChangeEvent)
│   ├── PubSubPublisherAdapter.java        ← REST-based publisher (google-api-services-pubsub)
│   ├── PubSubSubscriberAdapter.java       ← REST-based subscriber with background polling thread
│   ├── ChangeEventRouter.java             ← dispatches inbound events to per-entity handlers
│   └── InstallationIdProvider.java        ← generates/retrieves app UUID from SharedPreferences
├── service/
│   ├── MealSyncService.java               ← new: orchestrates publish → Sheets write for meal entries
│   ├── WorkoutSyncService.java            ← new: orchestrates publish → Sheets write for workouts
│   ├── WeightSyncService.java             ← new: publish (best-effort) → local save (always)
│   └── FoodListSyncService.java           ← new: orchestrates publish → Sheets write for food list items
└── handler/
    ├── MealChangeHandler.java             ← applies inbound MEAL_ENTRY events to SQLite + UI
    ├── WorkoutChangeHandler.java          ← applies inbound WORKOUT_ENTRY events to SQLite + UI
    ├── WeightChangeHandler.java           ← applies inbound WEIGHT_ENTRY events to SQLite + UI
    └── FoodListChangeHandler.java         ← applies inbound FOOD_LIST_ITEM events to SQLite + UI

app/src/test/java/com/nutritrack/app/
├── pubsub/
│   ├── PubSubPublisherAdapterTest.java
│   ├── PubSubSubscriberAdapterTest.java
│   ├── ChangeEventRouterTest.java
│   └── InstallationIdProviderTest.java
└── service/
    ├── MealSyncServiceTest.java
    ├── WorkoutSyncServiceTest.java
    ├── WeightSyncServiceTest.java
    └── FoodListSyncServiceTest.java
```

**Structure Decision**: Single Android project (existing structure). New `pubsub/` package for domain ports and adapters, `service/` extension for sync orchestration services, and `handler/` package for inbound event handlers. Follows existing layer conventions (`repository/`, `service/`, `model/`, `db/`).

---

## Implementation Phases

### Phase 0 — Research ✅

See [research.md](research.md)

### Phase 1 — Design & Contracts ✅

See [data-model.md](data-model.md), [contracts/change-event-schema.md](contracts/change-event-schema.md), [quickstart.md](quickstart.md)

### Phase 2 — Implementation (via `/speckit.tasks`)

Tasks are generated separately by `/speckit.tasks`. High-level breakdown:

**T1 — Foundation: Domain model and ports**
- `ChangeEvent`, `ChangeEntityType`, `ChangeNotificationPort`, `ChangeEventHandler`, `PublishException`, `InstallationIdProvider`
- Unit tests for `InstallationIdProvider` (UUID generation, persistence, stability across calls)

**T2 — Publisher adapter**
- `PubSubPublisherAdapter` using google-api-services-pubsub REST client
- Add `google-api-services-pubsub` dependency to build.gradle
- Unit tests with mocked HTTP transport

**T3 — Subscriber adapter**
- `PubSubSubscriberAdapter` with background thread polling (30 s interval)
- Self-echo filter using `InstallationIdProvider`
- Deduplication via in-memory LRU set of recently seen message IDs (last 100)
- Unit tests for filter logic and deduplication

**T4 — Change event router and inbound handlers**
- `ChangeEventRouter` dispatches by `ChangeEntityType`
- `MealChangeHandler`, `WorkoutChangeHandler`, `WeightChangeHandler`, `FoodListChangeHandler`
- Each handler: updates SQLite via existing DAOs, posts UI refresh via `Handler(Looper.getMainLooper())`
- Unit tests per handler

**T5 — Meal sync service**
- `MealSyncService`: publish → on success → call existing `BackgroundSyncManager.enqueue()` for Sheets write
- Wire into existing meal push flow (currently triggered from `DashboardActivity`)
- On publish failure: show `Toast` error, skip Sheets write
- Unit and integration tests

**T6 — Workout sync service**
- `WorkoutSyncService`: same publish-then-write pattern
- Wire into existing workout push flow (`AddWorkoutActivity`)

**T7 — Weight sync service**
- `WeightSyncService`: local save always executes; publish is best-effort on background thread
- Wire into `WeightEntryActivity` save flow
- On publish failure: show non-blocking `Toast` warning

**T8 — Food list sync service**
- `FoodListSyncService`: publish → on success → Sheets write (same pattern as meal/workout)
- Wire into `AddFoodToListActivity` save flow

**T9 — Subscriber lifecycle wiring**
- Start `PubSubSubscriberAdapter` after successful authentication (in `MainActivity` / application startup)
- Stop adapter on app exit / sign-out
- Ensure no duplicate starts if activity is recreated

**T10 — Integration verification**
- End-to-end manual test plan documented in quickstart.md
- Verify self-echo filter: publish from this device, confirm no local update triggered
- Verify 5 s publish+write target under normal network
