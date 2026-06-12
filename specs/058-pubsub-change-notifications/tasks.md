# Tasks: Pub/Sub Change Notifications

**Input**: Design documents from `/specs/058-pubsub-change-notifications/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/ ✅

**Organization**: Tasks grouped by user story. Phase 2 (Foundational) must complete before any user story phase. US1–US4 (publisher side) and US5 (subscriber side) are independent of each other after Phase 2.

**TDD**: All implementation tasks include a RED test task before the implementation task, per the project constitution.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (no blocking dependency on concurrent tasks)
- **[Story]**: User story this task belongs to (US1–US5 per spec.md)

---

## Phase 1: Setup

**Purpose**: Add new dependency and create package skeleton.

- [ ] T001 Add `google-api-services-pubsub:v1-rev20230806-2.0.0` dependency to `app/build.gradle` with same exclusions as existing Sheets API
- [ ] T002 [P] Create package directories `com/nutritrack/app/pubsub/` and `com/nutritrack/app/handler/` under `app/src/main/java/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Domain model, ports, publisher adapter, and installation identity — required by ALL user story phases.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [ ] T003 Create `ChangeEntityType` enum (MEAL_ENTRY, WORKOUT_ENTRY, WEIGHT_ENTRY, FOOD_LIST_ITEM) in `app/src/main/java/com/nutritrack/app/pubsub/ChangeEntityType.java`
- [ ] T004 [P] Create immutable `ChangeEvent` domain model (entityId, entityType, changedBy, occurredAt, changedFields) in `app/src/main/java/com/nutritrack/app/pubsub/ChangeEvent.java`
- [ ] T005 [P] Create `PublishException` checked exception in `app/src/main/java/com/nutritrack/app/pubsub/PublishException.java`
- [ ] T006 Create `ChangeNotificationPort` interface (single method: `publishChange(ChangeEvent) throws PublishException`) in `app/src/main/java/com/nutritrack/app/pubsub/ChangeNotificationPort.java`
- [ ] T007 [P] Create `ChangeEventHandler` interface (single method: `onChange(ChangeEvent)`) in `app/src/main/java/com/nutritrack/app/pubsub/ChangeEventHandler.java`
- [ ] T008 [P] Create `PubSubConfig` constants class (PROJECT_ID, TOPIC_ID, SUBSCRIPTION_ID) in `app/src/main/java/com/nutritrack/app/pubsub/PubSubConfig.java`
- [ ] T009 Write failing unit test for `InstallationIdProvider` (UUID generated on first call, same UUID returned on subsequent calls, stored in SharedPreferences key `app_installation_id`) in `app/src/test/java/com/nutritrack/app/pubsub/InstallationIdProviderTest.java`
- [ ] T010 Implement `InstallationIdProvider` in `app/src/main/java/com/nutritrack/app/pubsub/InstallationIdProvider.java` to pass T009 tests
- [ ] T011 Write failing unit test for `PubSubPublisherAdapter` (verifies JSON payload shape, `changedBy` attribute set on message, throws `PublishException` on HTTP failure) in `app/src/test/java/com/nutritrack/app/pubsub/PubSubPublisherAdapterTest.java`
- [ ] T012 Implement `PubSubPublisherAdapter` implementing `ChangeNotificationPort` using `google-api-services-pubsub` REST client and `GoogleAccountCredential` in `app/src/main/java/com/nutritrack/app/pubsub/PubSubPublisherAdapter.java`

**Checkpoint**: Foundation ready — US1–US5 phases can begin. US1–US4 are independent of US5.

---

## Phase 3: User Story 1 — Meal Entry Syncs via Change Notification (Priority: P1) 🎯 MVP

**Goal**: When the user pushes meal entries, a change notification is published first; the Sheets write only proceeds on success. Publish failure shows an error and skips the write.

**Independent Test**: Log a breakfast entry, tap "Push to Sheets" — the entry appears in Sheets only when network is available; disabling the network shows a Toast error and leaves Sheets unchanged.

- [ ] T013 [US1] Write failing unit test for `MealSyncService` (publish succeeds → BackgroundSyncManager.enqueue called; publish throws PublishException → enqueue NOT called) in `app/src/test/java/com/nutritrack/app/service/MealSyncServiceTest.java`
- [ ] T014 [US1] Implement `MealSyncService` wrapping `ChangeNotificationPort` and `BackgroundSyncManager` with publish-then-enqueue logic in `app/src/main/java/com/nutritrack/app/service/MealSyncService.java`
- [ ] T015 [US1] Modify `DashboardActivity` meal push flow to call `MealSyncService` instead of calling `BackgroundSyncManager.enqueue()` directly in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`
- [ ] T016 [US1] Handle `PublishException` in `DashboardActivity`: show Toast "Sync failed — could not notify other apps" and skip Sheets write in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`

---

## Phase 4: User Story 2 — Weight Entry Change Notification (Priority: P2)

**Goal**: Weight entries always save locally. After local save, a best-effort change notification is published on a background thread. If publish fails, a non-blocking Toast warns the user.

**Independent Test**: Disable network → enter weight → save: entry persists locally; Toast warning shown. Enable network → enter weight → save: entry persists AND notification published.

- [ ] T017 [US2] Write failing unit test for `WeightSyncService` (local save always called; publish attempted on background thread; publish failure triggers warning callback; no PublishException propagation to caller) in `app/src/test/java/com/nutritrack/app/service/WeightSyncServiceTest.java`
- [ ] T018 [US2] Implement `WeightSyncService` with local-save-always + best-effort publish pattern in `app/src/main/java/com/nutritrack/app/service/WeightSyncService.java`
- [ ] T019 [US2] Modify `WeightEntryActivity` save flow to call `WeightSyncService` and show non-blocking Toast on publish failure in `app/src/main/java/com/nutritrack/app/ui/WeightEntryActivity.java`

---

## Phase 5: User Story 3 — Workout Entry Syncs via Change Notification (Priority: P3)

**Goal**: When a workout is logged and pushed, a change notification is published first. Sheets write only proceeds on successful publish.

**Independent Test**: Log a Burpees workout, tap save/push — workout appears in Sheets "Workouts" tab only when notification published successfully.

- [ ] T020 [US3] Write failing unit test for `WorkoutSyncService` (publish succeeds → Sheets write called; publish fails → Sheets write skipped) in `app/src/test/java/com/nutritrack/app/service/WorkoutSyncServiceTest.java`
- [ ] T021 [US3] Implement `WorkoutSyncService` wrapping `ChangeNotificationPort` and `SheetsWorkoutRepository` in `app/src/main/java/com/nutritrack/app/service/WorkoutSyncService.java`
- [ ] T022 [US3] Modify `AddWorkoutActivity` to call `WorkoutSyncService` instead of calling the Sheets repository directly, and handle `PublishException` with a Toast error in `app/src/main/java/com/nutritrack/app/ui/AddWorkoutActivity.java`

---

## Phase 6: User Story 4 — Food List Item Add Triggers Change Notification (Priority: P4)

**Goal**: Adding a food item to the meal food list publishes a change notification and then writes to the Sheets "List" tab. Publish failure shows an error and skips the Sheets write; local SQLite save always succeeds.

**Independent Test**: Add a new food item in `AddFoodToListActivity` — item appears in Sheets "List" tab only after successful publish. Disabling network shows error Toast and leaves Sheets unchanged.

- [ ] T023 [US4] Write failing unit test for `FoodListSyncService` (local save always succeeds; publish succeeds → Sheets write called; publish fails → Sheets write skipped) in `app/src/test/java/com/nutritrack/app/service/FoodListSyncServiceTest.java`
- [ ] T024 [US4] Implement `FoodListSyncService` wrapping `ChangeNotificationPort` and `SheetsFoodRepository` in `app/src/main/java/com/nutritrack/app/service/FoodListSyncService.java`
- [ ] T025 [US4] Modify `AddFoodToListActivity` save flow to call `FoodListSyncService`, handling `PublishException` with a Toast error in `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java`

---

## Phase 7: User Story 5 — Incoming Change Notifications Applied Without User Action (Priority: P5)

**Goal**: The app polls the subscription in the background, filters self-originated messages, deduplicates re-deliveries, routes events to per-entity handlers, and refreshes affected screens without user action.

**Independent Test**: Publish a synthetic `MEAL_ENTRY` event from GCP console (different `changedBy`) → within 30 s, DashboardActivity Lunch section shows the new entry without a manual refresh.

### ChangeEventRouter

- [ ] T026 [US5] Write failing unit test for `ChangeEventRouter` (MEAL_ENTRY → MealChangeHandler; WORKOUT_ENTRY → WorkoutChangeHandler; WEIGHT_ENTRY → WeightChangeHandler; FOOD_LIST_ITEM → FoodListChangeHandler; unknown type → silently discarded) in `app/src/test/java/com/nutritrack/app/pubsub/ChangeEventRouterTest.java`
- [ ] T027 [US5] Implement `ChangeEventRouter` dispatching `ChangeEvent` by `entityType` to the appropriate `ChangeEventHandler` in `app/src/main/java/com/nutritrack/app/pubsub/ChangeEventRouter.java`

### PubSubSubscriberAdapter

- [ ] T028 [US5] Write failing unit test for `PubSubSubscriberAdapter` (self-originated message skipped; duplicate messageId skipped; valid foreign message passed to router; malformed message triggers nack; unrecognised type not propagated as error) in `app/src/test/java/com/nutritrack/app/pubsub/PubSubSubscriberAdapterTest.java`
- [x] T029 [US5] Implement `PubSubSubscriberAdapter` with 30-second polling via `ScheduledExecutorService`, self-echo filter using `InstallationIdProvider`, 100-entry LRU deduplication `LinkedHashSet`, Gson deserialization, and REST `pull`/`acknowledge` calls in `app/src/main/java/com/nutritrack/app/pubsub/PubSubSubscriberAdapter.java`

### Inbound Change Handlers

- [x] T030 [US5] Write failing unit test for `MealChangeHandler` (inbound MEAL_ENTRY event upserts `FoodEntry` to `food_entries` via `FoodEntryDao`; applying same event twice produces no duplicate row) in `app/src/test/java/com/nutritrack/app/handler/MealChangeHandlerTest.java`
- [ ] T031 [US5] Implement `MealChangeHandler` (upsert to SQLite via `FoodEntryDao`, post UI refresh broadcast on main thread) in `app/src/main/java/com/nutritrack/app/handler/MealChangeHandler.java`
- [ ] T032 [P] [US5] Write failing unit test for `WorkoutChangeHandler` (WORKOUT_ENTRY event upserts `WorkoutEntry` to `workout_entries` via `WorkoutEntryDao`; idempotent on re-delivery) in `app/src/test/java/com/nutritrack/app/handler/WorkoutChangeHandlerTest.java`
- [ ] T033 [P] [US5] Implement `WorkoutChangeHandler` (upsert to SQLite via `WorkoutEntryDao`, post UI refresh broadcast) in `app/src/main/java/com/nutritrack/app/handler/WorkoutChangeHandler.java`
- [ ] T034 [P] [US5] Write failing unit test for `WeightChangeHandler` (WEIGHT_ENTRY event upserts weight into `daily_snapshots` via `DailySnapshotDao`; idempotent on re-delivery) in `app/src/test/java/com/nutritrack/app/handler/WeightChangeHandlerTest.java`
- [ ] T035 [P] [US5] Implement `WeightChangeHandler` (upsert to SQLite via `DailySnapshotDao`, post UI refresh broadcast) in `app/src/main/java/com/nutritrack/app/handler/WeightChangeHandler.java`
- [ ] T036 [P] [US5] Write failing unit test for `FoodListChangeHandler` (FOOD_LIST_ITEM event upserts food item into `food_list` via `FoodListDao`; idempotent on re-delivery) in `app/src/test/java/com/nutritrack/app/handler/FoodListChangeHandlerTest.java`
- [ ] T037 [P] [US5] Implement `FoodListChangeHandler` (upsert to SQLite via `FoodListDao`, post UI refresh broadcast) in `app/src/main/java/com/nutritrack/app/handler/FoodListChangeHandler.java`

### Subscriber Lifecycle Wiring

- [ ] T038 [US5] Register `BroadcastReceiver` in `DashboardActivity` for MEAL_ENTRY and WORKOUT_ENTRY refresh broadcasts; reload relevant adapter on receipt in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`
- [ ] T039 [P] [US5] Register `BroadcastReceiver` in `WeightEntryActivity` for WEIGHT_ENTRY refresh broadcast; reload weight list on receipt in `app/src/main/java/com/nutritrack/app/ui/WeightEntryActivity.java`
- [ ] T040 [P] [US5] Register `BroadcastReceiver` in `AddFoodToListActivity` and `MealDetailActivity` for FOOD_LIST_ITEM refresh broadcast; invalidate food list cache and reload on receipt in `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java` and `app/src/main/java/com/nutritrack/app/ui/MealDetailActivity.java`
- [ ] T041 [US5] Wire `PubSubSubscriberAdapter` lifecycle into `MainActivity`: start after successful Google Sign-In, stop on sign-out or `onStop()` in `app/src/main/java/com/nutritrack/app/ui/MainActivity.java`

---

## Phase 8: Polish & Cross-Cutting Concerns

**Purpose**: Config surface, lint, and end-to-end verification.

- [ ] T042 Surface GCP Project ID as a user-configurable setting in `SettingsActivity` (stored in `nutritrack_settings` SharedPreferences, read by `PubSubConfig` at runtime) in `app/src/main/java/com/nutritrack/app/ui/SettingsActivity.java`
- [ ] T043 [P] Add `app_installation_id` SharedPreferences key to the backup exclusion list so the UUID is not restored from cloud backup (prevents cross-device UUID collision) in `app/src/main/res/xml/backup_rules.xml` or equivalent
- [ ] T044 [P] Run `./gradlew lint` and resolve any warnings introduced by this feature in `app/`

---

## Dependencies

```
Phase 1 (Setup)
  └─► Phase 2 (Foundational: T003–T012)
        ├─► Phase 3 (US1: T013–T016)   ← independent of US2–US5
        ├─► Phase 4 (US2: T017–T019)   ← independent of US1, US3–US5
        ├─► Phase 5 (US3: T020–T022)   ← independent of US1–US2, US4–US5
        ├─► Phase 6 (US4: T023–T025)   ← independent of US1–US3, US5
        └─► Phase 7 (US5: T026–T041)   ← independent of US1–US4
              └─► Phase 8 (Polish)
```

Within Phase 7:
- T026–T027 (Router) must precede T028–T029 (Subscriber)
- T030–T037 (Handlers) can all run in parallel after T027
- T038–T041 (Lifecycle wiring) can run in parallel after T031, T033, T035, T037 respectively

---

## Parallel Execution Examples

### After Phase 2 completes — run all publisher stories in parallel

```
Agent 1: Phase 3 (US1) — T013 → T014 → T015 → T016
Agent 2: Phase 4 (US2) — T017 → T018 → T019
Agent 3: Phase 5 (US3) — T020 → T021 → T022
Agent 4: Phase 6 (US4) — T023 → T024 → T025
Agent 5: Phase 7 (US5) — T026 → T027 → T028 → T029 → [T030–T037 in parallel] → T038 → T041
```

### Within Phase 7 — handlers run in parallel

```
After T027:
  Agent A: T030 → T031 → T038
  Agent B: T032 → T033
  Agent C: T034 → T035 → T039
  Agent D: T036 → T037 → T040
After all handlers done: T041
```

---

## Implementation Strategy

**MVP** (Phase 2 + Phase 3 only):
- Foundation + Meal sync is the highest-value deliverable.
- Once T016 is done, meal changes are reliably announced before Sheets writes.
- All other user stories are additive on top of the same publisher adapter.

**Incremental delivery order**:
1. Phase 1–2 (foundation) → enables all subsequent work
2. Phase 3 (US1 meals) → MVP: highest frequency data type
3. Phase 4 (US2 weight) → local-save-always pattern, simple addition
4. Phase 5 (US3 workout) → same pattern as meals
5. Phase 6 (US4 food list) → completes publisher side
6. Phase 7 (US5 subscriber) → enables full bidirectional sync

---

## Task Count Summary

| Phase | Tasks | Parallelizable |
|-------|-------|----------------|
| Phase 1 — Setup | 2 | 1 |
| Phase 2 — Foundational | 10 | 4 |
| Phase 3 — US1 (Meals) | 4 | 0 |
| Phase 4 — US2 (Weight) | 3 | 0 |
| Phase 5 — US3 (Workouts) | 3 | 0 |
| Phase 6 — US4 (Food List) | 3 | 0 |
| Phase 7 — US5 (Subscriber) | 16 | 8 |
| Phase 8 — Polish | 3 | 2 |
| **Total** | **44** | **15** |
