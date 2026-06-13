# Tasks: Pub/Sub Subscription Lifecycle Management

**Input**: Design documents from `/specs/059-pubsub-sub-lifecycle/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, quickstart.md

**Organization**: Tasks grouped by user story. US1 (auto-create on sign-in) and US2 (auto-delete on sign-out) are independent increments.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story (US1, US2)

---

## Phase 1: Setup (Config Cleanup)

**Purpose**: Remove static subscription configuration replaced by dynamic per-device naming.

**⚠️ CRITICAL**: Must complete before any user story work — callers of `PubSubConfig.subscriptionName()` must be updated before the signature change.

- [ ] T001 Remove `pubsub.subscriptionId` key from `local.properties`
- [ ] T002 Remove `PUBSUB_SUBSCRIPTION_ID` buildConfigField block from `app/build.gradle` (the 3-line block inside `defaultConfig` that reads `pubsub.subscriptionId` from `localProps`)

**Checkpoint**: `./gradlew assembleDebug` must still succeed after T001-T002.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Update `PubSubConfig` and the one existing caller before adding new lifecycle methods.

**⚠️ CRITICAL**: US1 and US2 both depend on this phase being complete.

- [ ] T003 Update `app/src/main/java/com/nutritrack/app/pubsub/PubSubConfig.java`: remove the `SUBSCRIPTION_ID` constant, change `subscriptionName()` to `subscriptionName(String installationId)` returning `"projects/" + PROJECT_ID + "/subscriptions/" + TOPIC_ID + "-" + installationId`
- [ ] T004 Update `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` `startSubscriber()` method: change the `PubSubSubscriberAdapter` constructor call to pass `PubSubConfig.subscriptionName(installId)` (using the new signature) and add `PubSubConfig.topicName()` as a new constructor argument (to be used by `createSubscription()` in Phase 3)

**Checkpoint**: `./gradlew assembleDebug` compiles. `./gradlew test` passes (existing tests may need updating for the new `subscriptionName` signature).

---

## Phase 3: User Story 1 — Automatic Subscription Creation on Sign-In (Priority: P1) 🎯 MVP

**Goal**: Device auto-creates its per-device Pub/Sub subscription before starting polling. No manual GCP Console setup needed.

**Independent Test**: Sign in on a fresh install → verify `Nutritrack-meals-{installationId}` subscription appears in GCP Console. Sign in again (reinstall, same UUID) → no duplicate subscription, no error.

### Tests for User Story 1

> **Write these FIRST — verify they FAIL before implementing T007**

- [ ] T005 [P] [US1] Write failing unit tests for `createSubscription()` in `app/src/test/java/com/nutritrack/app/pubsub/PubSubSubscriberAdapterTest.java`:
  - Test 1: `createSubscription_success_logsCreated` — mock `pubsub.projects().subscriptions().create()` returns successfully; verify no exception thrown
  - Test 2: `createSubscription_alreadyExists_treatedAsSuccess` — mock create throws `GoogleJsonResponseException` with HTTP 409; verify no exception propagated
  - Test 3: `createSubscription_networkError_doesNotThrow` — mock create throws `IOException`; verify no exception propagated

### Implementation for User Story 1

- [ ] T006 [US1] Update `app/src/main/java/com/nutritrack/app/pubsub/PubSubSubscriberAdapter.java`: add `topicName` field to constructor (new second-to-last param), add `createSubscription()` method that calls `pubsub.projects().subscriptions().create(subscriptionName, new Subscription().setTopic(topicName).setExpirationPolicy(new ExpirationPolicy().setTtl("2678400s")))`, handles HTTP 409 as idempotent success, and logs all outcomes (INFO for success/already-exists, WARN for other errors)
- [ ] T007 [US1] Update `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java` `startSubscriber()`: call `subscriberAdapter.createSubscription()` immediately after constructing `subscriberAdapter` and before calling `subscriberAdapter.start()`

**Checkpoint**: US1 complete. Sign in → subscription created in GCP. Sign in again → 409 handled silently. Network unavailable → sign-in still completes.

---

## Phase 4: User Story 2 — Automatic Subscription Deletion on Sign-Out (Priority: P2)

**Goal**: Device deletes its per-device Pub/Sub subscription when user signs out. Sign-out completes regardless of delete outcome.

**Independent Test**: Sign in → sign out → verify subscription absent in GCP Console. Sign in → manually delete subscription in GCP → sign out → verify sign-out completes without error.

### Tests for User Story 2

> **Write these FIRST — verify they FAIL before implementing T009**

- [ ] T008 [P] [US2] Write failing unit tests for `deleteSubscription()` in `app/src/test/java/com/nutritrack/app/pubsub/PubSubSubscriberAdapterTest.java`:
  - Test 1: `deleteSubscription_success_logsDeleted` — mock `pubsub.projects().subscriptions().delete()` returns successfully; verify no exception thrown
  - Test 2: `deleteSubscription_notFound_treatedAsSuccess` — mock delete throws `GoogleJsonResponseException` with HTTP 404; verify no exception propagated
  - Test 3: `deleteSubscription_networkError_doesNotThrow` — mock delete throws `IOException`; verify no exception propagated

### Implementation for User Story 2

- [ ] T009 [US2] Add `deleteSubscription()` method to `app/src/main/java/com/nutritrack/app/pubsub/PubSubSubscriberAdapter.java`: calls `pubsub.projects().subscriptions().delete(subscriptionName)`, handles HTTP 404 as idempotent success, logs all outcomes (INFO for success/not-found, WARN for other errors)
- [ ] T010 [US2] Update sign-out flow in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`: in `stopSubscriber()` (called by sign-out), before calling `subscriberAdapter.stop()`, submit `subscriberAdapter.deleteSubscription()` to a new background thread (`new Thread(() -> subscriberAdapter.deleteSubscription()).start()`) so deletion is fire-and-forget and sign-out is not blocked

**Checkpoint**: US1 + US2 complete. Sign in → subscription appears. Sign out → subscription deleted. Subscription manually deleted before sign-out → sign-out still completes.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [ ] T011 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew lint` and fix any new warnings introduced by this feature
- [ ] T012 Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test` and verify all tests pass (including T005 and T008 unit tests)
- [ ] T013 Verify `PUBSUB_SUBSCRIPTION_ID` is no longer referenced anywhere: `grep -r "PUBSUB_SUBSCRIPTION_ID" app/src/` should return empty

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — start immediately
- **Phase 2 (Foundational)**: Depends on Phase 1 — blocks both user stories
- **Phase 3 (US1)**: Depends on Phase 2 — T005 (tests) and T006-T007 (implementation)
- **Phase 4 (US2)**: Depends on Phase 2 — can run in parallel with Phase 3 since T008-T010 touch different methods
- **Phase 5 (Polish)**: Depends on all phases complete

### Within Phase 3

- T005 (tests) → must FAIL before T006-T007
- T006 (adapter method) → before T007 (activity wiring)

### Within Phase 4

- T008 (tests) → must FAIL before T009-T010
- T009 (adapter method) → before T010 (activity wiring)

### Parallel Opportunities

- T001 and T002 can run in parallel (different files)
- T005 and T008 can run in parallel (same file but different test methods — sequence carefully or write both before running)
- Phase 3 and Phase 4 can overlap after Phase 2: T005+T008 together, then T006+T009 together, then T007+T010

---

## Parallel Example: Writing Tests First

```bash
# Write all failing tests together before any implementation:
Task: "Write T005 createSubscription tests in PubSubSubscriberAdapterTest.java"
Task: "Write T008 deleteSubscription tests in PubSubSubscriberAdapterTest.java"

# Verify both FAIL:
JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew test --tests "*PubSubSubscriberAdapterTest*"

# Then implement both methods together:
Task: "T006 Add createSubscription() to PubSubSubscriberAdapter"
Task: "T009 Add deleteSubscription() to PubSubSubscriberAdapter"
```

---

## Implementation Strategy

### MVP (User Story 1 only)

1. Phase 1: Remove static subscription config (T001-T002)
2. Phase 2: Update PubSubConfig + DashboardActivity (T003-T004)
3. Phase 3: Write tests → implement createSubscription → wire into sign-in (T005-T007)
4. **Validate**: Sign in → subscription appears in GCP

### Full Delivery

1. MVP above
2. Phase 4: Write tests → implement deleteSubscription → wire into sign-out (T008-T010)
3. Phase 5: Lint, test, verify cleanup (T011-T013)

---

## Notes

- `GoogleJsonResponseException` is in `com.google.api.client.googleapis.json` — already on classpath
- `Subscription` and `ExpirationPolicy` are in `com.google.api.services.pubsub.model` — already on classpath
- The `installId` variable already exists in `DashboardActivity.startSubscriber()` as `String installId = InstallationIdProvider.getInstallationId(this)`
- Do NOT block the UI thread on create or delete calls — both must run on background threads
