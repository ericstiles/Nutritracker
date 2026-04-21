# Research: JUnit 5 Migration for Android

## Decision 1: How to enable JUnit 5 on Android

**Decision**: Use AGP's native `useJUnitPlatform()` in `testOptions` — no third-party plugin required.

**Rationale**: Android Gradle Plugin 8.2.0 (used in this project) supports JUnit 5 unit tests natively by adding `useJUnitPlatform()` to the `unitTests.all` block in `testOptions`. This is simpler and has no external plugin dependency.

**Alternatives considered**:
- `de.mannodermaus.android-junit5` plugin — adds JUnit 5 support for both unit and instrumented tests, including Espresso. Not needed here since instrumented tests stay on JUnit 4.

**Configuration required** in `app/build.gradle`:
```groovy
testOptions {
    unitTests {
        returnDefaultValues = true
        all {
            useJUnitPlatform()    // ← add this
            jacoco { ... }        // existing, unchanged
        }
    }
}
```

---

## Decision 2: JUnit 5 dependency versions

**Decision**: Use JUnit Jupiter 5.10.2 (API + Engine).

**Rationale**: 5.10.x is the current stable release line. Aligns with Mockito 5.8.0 (already in use).

**Dependencies**:
```groovy
// Replace:
testImplementation 'junit:junit:4.13.2'

// With:
testImplementation 'org.junit.jupiter:junit-jupiter-api:5.10.2'
testRuntimeOnly   'org.junit.jupiter:junit-jupiter-engine:5.10.2'
testImplementation 'org.mockito:mockito-junit-jupiter:5.8.0'
```

**Note**: `junit:junit:4.13.2` stays in `androidTestImplementation` (via `androidx.test.ext:junit` transitively) — instrumented tests are unaffected.

---

## Decision 3: Mockito approach

**Decision**: Keep `MockitoAnnotations.openMocks(this)` in `@BeforeEach` — no change to Mockito strategy.

**Rationale**: `OnboardingSetupTest` uses `MockitoAnnotations.openMocks(this)` programmatically. This works identically in JUnit 5 — it does not depend on the JUnit runner. The `mockito-junit-jupiter` extension (`@ExtendWith(MockitoExtension.class)`) is added as a dependency for future tests but not required to convert existing tests.

---

## Audit summary (pre-migration baseline)

| Pattern | Count | Migration action |
|---------|-------|-----------------|
| Total unit test files | 29 | All need `@Test` + Assert import swap |
| Files with `@Before` | 5 | Also need `@Before` → `@BeforeEach` |
| Files with `@RunWith` | 0 | No action needed |
| Files with `@Rule` | 0 | No action needed |
| Files with `@After` | 0 | No action needed |
| Files with Mockito | 1 | `openMocks` call works as-is; no runner change needed |
| Assertions with message-first form | 0 | No parameter reordering needed |
