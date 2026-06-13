# Tasks: Food List Pub/Sub Real-Time Sync

**Input**: Design documents from `/specs/062-foodlist-pubsub-sync/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, quickstart.md ✅

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2)
- Include exact file paths in descriptions

---

## Phase 1: Setup

**Purpose**: Verify clean build before making any changes.

- [x] T001 Verify clean build: run `./gradlew assembleDebug` and confirm BUILD SUCCESSFUL

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: New interface and DAO method used by both user stories.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [x] T002 Create interface `RemoteFoodListSyncPort` with single method `void syncFoodList()` in `app/src/main/java/com/nutritrack/app/pubsub/RemoteFoodListSyncPort.java` — mirrors `RemoteMealSyncPort` pattern
- [x] T003 Add `replaceAllNonRecipeFoods(List<Food> foods)` method to `app/src/main/java/com/nutritrack/app/db/FoodListDao.java` — deletes all rows where `is_recipe = 0`, then inserts each `Food` as a `NewFoodListEntry` using the existing `insert()` helper; run in a transaction

**Checkpoint**: Foundation ready — `RemoteFoodListSyncPort` compiles, `FoodListDao.replaceAllNonRecipeFoods()` compiles and is transactional.

---

## Phase 3: User Story 1 — Publish food list changes to other devices (Priority: P1) 🎯 MVP

**Goal**: When the user adds a food item, the app writes to Sheets first, then publishes a `FOOD_LIST_ITEM` notification. Publish failures are silent. The `isPubSubEnabled` toggle suppresses the publish when Off.

**Independent Test**: Add a food item, check logcat for `addFoodItem: local save complete` and Sheets write log, then publish log (or "skipped" if disabled). Confirm no user-facing toast appears on publish failure (simulate by toggling airplane mode after Sheets write).

### Tests for User Story 1

> **Write tests FIRST; verify they FAIL before implementing T006**

- [x] T004 Update `app/src/test/java/com/nutritrack/app/service/FoodListSyncServiceTest.java`:
  - Update `addFoodItem_publishesBeforeSheetsWrite()` → rename to `addFoodItem_writesSheetsBeforePublish()` and verify `sheetsWriter.write()` is called before `notificationPort.publishChange()` using Mockito `InOrder`
  - Update `addFoodItem_skipsSheetsWriteWhenPublishFails()` → rename to `addFoodItem_continuesSheetsWriteWhenPublishFails()` and verify `sheetsWriter.write()` IS called even when `publishChange()` throws `PublishException`
  - Add `addFoodItem_skipsPublishWhenPubSubDisabled()`: call `addFoodItem()` with `pubSubEnabled=false`; verify `notificationPort.publishChange()` is NEVER called, but `sheetsWriter.write()` IS called

### Implementation for User Story 1

- [x] T005 [US1] Update `FoodListSyncService.addFoodItem()` in `app/src/main/java/com/nutritrack/app/service/FoodListSyncService.java`:
  - Change signature to `addFoodItem(NewFoodListEntry entry, LocalSaver localSaver, SheetsWriter sheetsWriter, boolean pubSubEnabled) throws Exception`
  - New order: (1) `localSaver.save(entry)`, (2) `sheetsWriter.write(entry)`, (3) if `pubSubEnabled`: try `notificationPort.publishChange(event)` catch `PublishException` → `Log.w` only
  - Remove `throws PublishException` from method signature (exception is now swallowed)
- [x] T006 [US1] Update `AddFoodToListActivity` save handler in `app/src/main/java/com/nutritrack/app/ui/AddFoodToListActivity.java`:
  - Pass `SettingsActivity.isPubSubEnabled(this)` as 4th argument to `syncService.addFoodItem()`
  - Remove the `catch (PublishException e)` block that shows a toast — publish failures are now silent inside `FoodListSyncService`

**Checkpoint**: US1 complete — adding a food item writes to Sheets then publishes (or silently skips); no publish-failure toast visible to user.

---

## Phase 4: User Story 2 — Receive food list changes from other devices (Priority: P2)

**Goal**: `FoodListChangeHandler` uses `RemoteFoodListSyncPort` to fetch the full food list from Sheets and replace the local SQLite and cache on receive. Open screens refresh automatically via existing broadcast.

**Independent Test**: With two devices signed in, add a food item on device A. Within 60 seconds, confirm the food list on device B shows the new item without manual refresh. Logcat on device B should show `SheetsFoodListSyncAdapter: syncFoodList: replaced local list with N items`.

### Tests for User Story 2

> **Write tests FIRST; verify they FAIL before implementing T009/T010**

- [x] T007 [US2] Create `app/src/test/java/com/nutritrack/app/pubsub/SheetsFoodListSyncAdapterTest.java`:
  - Use Robolectric + Mockito; inject via package-private constructor `SheetsFoodListSyncAdapter(SheetsFoodRepository, FoodListDao)`
  - `syncFoodList_replacesLocalDaoWithSheetsData()`: mock `sheetsRepo.getFoodList()` returning 3 foods; verify `dao.replaceAllNonRecipeFoods(3-item-list)` called
  - `syncFoodList_updatesNoFoodsFromEmptySheets()`: mock `sheetsRepo.getFoodList()` returning empty list; verify `dao.replaceAllNonRecipeFoods([])` called (empty is valid)
  - `syncFoodList_swallowsExceptionAndLogs()`: mock `sheetsRepo.getFoodList()` throwing an `Exception`; verify no exception propagates out of `syncFoodList()`
- [x] T008 [P] [US2] Update `app/src/test/java/com/nutritrack/app/handler/FoodListChangeHandlerTest.java`:
  - Replace `@Mock FoodListDao dao` with `@Mock RemoteFoodListSyncPort mockSyncPort`
  - Update `FoodListChangeHandler` construction in `setUp()` to use new constructor `new FoodListChangeHandler(context, mockSyncPort)`
  - Update `onChange_insertsNewFoodItemToDao()` → rename to `onChange_callsSyncFoodList()`: verify `mockSyncPort.syncFoodList()` called once
  - Add `onChange_broadcastSentEvenWhenSyncThrows()`: mock `mockSyncPort.syncFoodList()` throwing exception; verify broadcast still sent

### Implementation for User Story 2

- [x] T009 [US2] Create `app/src/main/java/com/nutritrack/app/pubsub/SheetsFoodListSyncAdapter.java`:
  - Production constructor: `SheetsFoodListSyncAdapter(Context context)`
  - Package-private test constructor: `SheetsFoodListSyncAdapter(SheetsFoodRepository sheetsRepo, FoodListDao dao)`
  - `syncFoodList()`: guard on `MainActivity.sharedCredential == null` (log + return); fetch `List<Food>` from `SheetsFoodRepository.getFoodList()`; call `dao.replaceAllNonRecipeFoods(foods)`; call `FoodListCache.save(context, foods)`; wrap in try/catch (log failure)
- [x] T010 [US2] Update `FoodListChangeHandler` constructor and `onChange()` in `app/src/main/java/com/nutritrack/app/handler/FoodListChangeHandler.java`:
  - Replace field `FoodListDao dao` with `RemoteFoodListSyncPort remoteFoodListSync`
  - New constructor: `FoodListChangeHandler(Context context, RemoteFoodListSyncPort remoteFoodListSync)`
  - `onChange()` new body: try `remoteFoodListSync.syncFoodList()` catch log; then broadcast `ACTION_FOOD_LIST_ITEM_CHANGED` as before
- [x] T011 [US2] Update `DashboardActivity.startSubscriber()` in `app/src/main/java/com/nutritrack/app/ui/DashboardActivity.java`:
  - Change `new FoodListChangeHandler(this, new com.nutritrack.app.db.FoodListDao(DatabaseProvider.getDatabase(this)))` to `new FoodListChangeHandler(this, new com.nutritrack.app.pubsub.SheetsFoodListSyncAdapter(this))`

**Checkpoint**: US1 + US2 complete — food list changes propagate cross-device within 60 seconds; local cache replaced atomically on receive.

---

## Phase 5: Polish & Cross-Cutting Concerns

- [x] T012 Run all unit tests and confirm pass: `./gradlew test`
- [x] T013 Build and install on emulator: `./gradlew installDebug`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: No dependencies — start immediately
- **Phase 2 (Foundational)**: Depends on Phase 1 — T002 and T003 can run in parallel (different files)
- **Phase 3 (US1)**: Depends on Phase 2 — T004 (tests) before T005/T006 (implementation)
- **Phase 4 (US2)**: Depends on Phase 2 — T007 and T008 (tests, parallel) before T009/T010/T011
- **Phase 5 (Polish)**: Depends on Phase 4

### Parallel Opportunities Within Phase 2

```bash
# Run simultaneously (different files):
Task: "T002 — Create RemoteFoodListSyncPort interface"
Task: "T003 — Add replaceAllNonRecipeFoods() to FoodListDao"
```

### Parallel Opportunities Within Phase 4 (Tests)

```bash
# T007 and T008 target different test files:
Task: "T007 — Create SheetsFoodListSyncAdapterTest"
Task: "T008 — Update FoodListChangeHandlerTest"
```

---

## Implementation Strategy

### MVP First (User Story 1)

1. Phase 1: Build check
2. Phase 2: `RemoteFoodListSyncPort` + `FoodListDao.replaceAllNonRecipeFoods()` (parallel)
3. Phase 3: Update `FoodListSyncService` order + `AddFoodToListActivity` error handling
4. **STOP and VALIDATE**: Add a food item; confirm Sheets updated, publish fires, no error toast
5. Proceed to Phase 4 (US2) for cross-device receive

### Incremental Delivery

1. Phases 1–2 → foundations in place
2. Phase 3 → publish path correct and silent on failure (MVP)
3. Phase 4 → cross-device receive working (full feature)
4. Phase 5 → validated and shipped

---

## Notes

- [P] tasks affect different files and have no mutual dependencies
- `FoodListDao.replaceAllNonRecipeFoods()` must skip recipe rows (`is_recipe = 1`) — recipes are managed separately
- `SheetsFoodListSyncAdapter` uses the same self-origination filter already applied upstream in `PubSubSubscriberAdapter` — no additional filtering needed in the handler
- Manual import ("Import from Sheets" in Settings) is unaffected — FR-010
