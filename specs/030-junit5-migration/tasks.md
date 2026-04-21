# Tasks: Migrate Unit Tests to JUnit 5

**Input**: Design documents from `/specs/030-junit5-migration/`
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓

> **Scope**: Strictly mechanical migration — annotation/import swaps only. No new test patterns.
> **29 unit test files** across 6 packages. **5 files** also need `@Before` → `@BeforeEach`.
> Espresso tests in `src/androidTest/` are NOT modified.

---

## Phase 1: Setup

*n/a — existing Android project, no new project initialization needed. Skip to Phase 2.*

---

## Phase 2: Foundational (Blocking Prerequisite)

**Purpose**: Update `app/build.gradle` to enable JUnit 5. This blocks all test file migrations — the build must be wired before migrating imports or the tests won't compile.

- [x] T001 Update `app/build.gradle`: (1) replace `testImplementation 'junit:junit:4.13.2'` with `testImplementation 'org.junit.jupiter:junit-jupiter-api:5.10.2'` and `testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine:5.10.2'`; (2) add `testImplementation 'org.mockito:mockito-junit-jupiter:5.8.0'`; (3) add `useJUnitPlatform()` inside the `testOptions { unitTests { all { ... } } }` block. Run `./gradlew test` — tests will FAIL (JUnit 4 imports still present) but the build must succeed.

**Checkpoint**: Build compiles. `useJUnitPlatform()` is active. Test files still import JUnit 4 — migration begins next.

---

## Phase 3: User Story 1 — Unit Tests Run on JUnit 5 (Priority: P1)

**Goal**: All 29 unit test files migrated to JUnit 5 imports and annotations. `./gradlew test` passes with zero failures.

**Independent Test**: Run `./gradlew test` after all tasks complete — all tests must pass. Then run `./gradlew connectedAndroidTest` to confirm Espresso tests are unaffected.

### Migration tasks (all parallelizable — different file packages)

- [x] T002 [P] [US1] Migrate `app/src/test/java/com/nutritrack/app/model/` (9 files): in each file replace `import org.junit.Test;` → `import org.junit.jupiter.api.Test;` and `import static org.junit.Assert.*;` → `import static org.junit.jupiter.api.Assertions.*;`. Files: `CleanupCandidateTest.java`, `CleanupResultTest.java`, `DailyDataTest.java`, `DailyTotalsTest.java`, `FoodTest.java`, `MealCategoryTest.java`, `NewFoodListEntryTest.java`, `NutritionLabelDataTest.java`, `SheetEntryTest.java`.

- [x] T003 [P] [US1] Migrate `app/src/test/java/com/nutritrack/app/repository/` (5 files): replace `import org.junit.Test;` → `import org.junit.jupiter.api.Test;` and `import static org.junit.Assert.*;` → `import static org.junit.jupiter.api.Assertions.*;`. Files: `DailyTotalsRepositoryTest.java`, `EditEntryRepositoryTest.java`, `SheetsEntryRepositoryLoadDailyDataTest.java`, `SheetsEntryRepositoryTest.java`, `SheetsFoodRepositoryTest.java`.

- [x] T004 [P] [US1] Migrate `app/src/test/java/com/nutritrack/app/cache/` (4 files): replace `import org.junit.Test;` → `import org.junit.jupiter.api.Test;` and `import static org.junit.Assert.*;` → `import static org.junit.jupiter.api.Assertions.*;`. Additionally for `BackgroundSyncManagerTest.java` and `DailyDataCacheTest.java`: replace `import org.junit.Before;` → `import org.junit.jupiter.api.BeforeEach;` and `@Before` → `@BeforeEach`. Files: `DailyCacheEntryTest.java`, `SyncOperationTest.java`, `BackgroundSyncManagerTest.java`, `DailyDataCacheTest.java`.

- [x] T005 [P] [US1] Migrate `app/src/test/java/com/nutritrack/app/ui/` (4 files): replace `import org.junit.Test;` → `import org.junit.jupiter.api.Test;` and `import static org.junit.Assert.*;` → `import static org.junit.jupiter.api.Assertions.*;`. Additionally for `OnboardingSetupTest.java`: replace `import org.junit.Before;` → `import org.junit.jupiter.api.BeforeEach;`, `import static org.junit.Assert.assertFalse;` → `import static org.junit.jupiter.api.Assertions.assertFalse;`, `import static org.junit.Assert.assertTrue;` → `import static org.junit.jupiter.api.Assertions.assertTrue;`, and `@Before` → `@BeforeEach`. Files: `DashboardActivityTest.java`, `FoodDetailActivityTest.java`, `OnboardingSetupTest.java`, `SignInFlowTest.java`.

- [x] T006 [P] [US1] Migrate `app/src/test/java/com/nutritrack/app/util/FoodListCacheTest.java` and `app/src/test/java/com/nutritrack/app/adapter/FoodSearchAdapterTest.java` (2 files): replace `import org.junit.Test;` → `import org.junit.jupiter.api.Test;`, `import org.junit.Before;` → `import org.junit.jupiter.api.BeforeEach;`, `import static org.junit.Assert.*;` → `import static org.junit.jupiter.api.Assertions.*;`, and `@Before` → `@BeforeEach`.

**Checkpoint**: All 29 test files now import from `org.junit.jupiter.api`. Ready to verify.

---

## Phase 4: Polish & Verification

**Purpose**: Confirm tests pass and no regressions.

- [x] T007 Run `./gradlew test` and confirm all unit tests pass with zero failures.
- [x] T008 Run `./gradlew assembleDebug` to confirm the production build is unaffected.

---

## Dependencies & Execution Order

- **T001 → T002, T003, T004, T005, T006**: Build must be updated before import swaps are meaningful. Run T001 first.
- **T002 ∥ T003 ∥ T004 ∥ T005 ∥ T006**: All in different packages — fully parallelizable once T001 is done.
- **T002–T006 → T007 → T008**: All files must be migrated before running the test suite.

### Parallel Opportunities

T002 through T006 can all run simultaneously — each touches a separate package directory with no file overlap.

---

## Implementation Strategy

### Single pass (small scope — complete in one session)

1. T001 — Update build.gradle (build wired for JUnit 5)
2. T002 + T003 + T004 + T005 + T006 in parallel — migrate all 29 test files
3. T007 — Verify tests pass
4. T008 — Verify build clean

---

## Notes

- [P] tasks = different file packages, no dependencies between them
- [US1] label maps every task to User Story 1 (only story in this spec)
- `src/androidTest/` files must NOT be touched — they remain on JUnit 4
- `junit:junit:4.13.2` stays in `androidTestImplementation` (via `androidx.test.ext:junit` transitively)
- No assertion parameter reordering needed — audit confirmed zero message-first assertions in the codebase
- `MockitoAnnotations.openMocks(this)` in `OnboardingSetupTest` works identically in JUnit 5; no Mockito strategy change required
