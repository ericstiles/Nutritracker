# Quickstart: ArchUnit Architecture Rules

**Feature**: 067-archunit-arch-rules
**Date**: 2026-06-13

## Integration Scenarios

### Scenario 1 — All ArchUnit tests pass on first run

**Steps**:
1. Add `archunit:1.3.0` to `app/build.gradle` testImplementation
2. Create `ArchitectureTest.java` with layer and naming rules
3. Run `JAVA_HOME="$(jenv prefix 17.0.19)" ./gradlew testDebugUnitTest`

**Expected**: ArchUnit test class appears in test results; all tests pass. `archunit_store/` directory is created with freeze JSON files for the two frozen layer rules.

---

### Scenario 2 — New UI → DB violation is caught

**Steps**:
1. In any Activity, add `import com.nutritrack.app.db.SomeNewDao;` as a new direct dependency
2. Run `./gradlew testDebugUnitTest`

**Expected**: `ArchitectureTest.ui_should_not_directly_access_db` fails. Failure message names the Activity and the frozen rule it violated. The freeze store prevents this new violation from being grandfathered.

---

### Scenario 3 — New Repository → UI violation is caught

**Steps**:
1. In a new or existing repository class, add `import com.nutritrack.app.ui.SomeActivity;`
2. Run `./gradlew testDebugUnitTest`

**Expected**: `ArchitectureTest.repository_should_not_access_ui` fails. Failure message names the repository class and the violated rule.

---

### Scenario 4 — New class with wrong naming is caught

**Steps**:
1. Add a new class `FoodHelper.java` to `com.nutritrack.app.service`
2. Run `./gradlew testDebugUnitTest`

**Expected**: `ArchitectureTest.service_classes_should_follow_naming_conventions` fails. Failure message names `FoodHelper` and the naming rule.

---

### Scenario 5 — Fixing an existing frozen violation shrinks the freeze store

**Steps**:
1. Refactor `ManageFoodListActivity` to access DB via a repository instead of DAO directly
2. Run `./gradlew testDebugUnitTest`

**Expected**: All tests still pass. The freeze store JSON for the layer rule now contains one fewer entry (ManageFoodListActivity removed), confirming that fixing violations is automatically reflected in the store.

---

## Boundary Conditions

| Condition | Expected Behavior |
|-----------|-------------------|
| `archunit_store/` does not exist on first run | ArchUnit creates it and writes initial freeze JSON; test passes |
| `archunit_store/` JSON has more violations than the current code | Test fails — ArchUnit reports that frozen violations no longer exist (net improvement detected); update the store by running with `-Darchunit.freeze.auto-save=true` |
| ArchUnit scans zero classes (misconfigured package name) | `AssertionError: no classes found` — test fails immediately with clear message |
| New package added to `com.nutritrack.app` | Existing rules are unaffected; new package is not covered until a rule is added for it |
