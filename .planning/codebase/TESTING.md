---
last_mapped_commit: eff94c57e3a97c22c38c71ca396bbe7d315c776b
last_mapped_at: 2026-12-05
---
# Testing Patterns

**Analysis Date:** 2026-12-05

## Test Framework

**Runner:**
- JUnit Jupiter on the JUnit Platform, version from the catalog (`libs.versions.junit` in `gradle/libs.versions.toml`), configured by `useJUnitJupiter(...)` in `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`.
- Axon `AxonTestFixture` (`org.axonframework:axon-test`) with the Kotlin `whenever()` helper (`org.axonframework.extension.kotlin.test.whenever`) for given-when-then decisions.
- Konsist 1.0.0-beta.1 for architecture tests (`backend/architecture-rules`, `tooling/code-rules`).
- Gradle TestKit for build-logic functional tests (`build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt`).
- No Kotest runner: Kotest is used for assertions and property testing only.

**Assertion Library:**
- Kotest assertions 6.2.7 (`io.kotest.matchers.*`: `shouldBe`, `shouldHaveSize`, `shouldContain`, `withClue`, `shouldThrow`).
- Kotest property testing (`io.kotest.property.checkAll`, `Arb`).
- Awaitility for results that arrive eventually (`backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/capture/DecisionReferenceTest.kt`).
- Every suite gets Kotest assertions, Kotest property and Awaitility from the convention; no suite declares them itself.

**Run Commands:**
```bash
mise x -- ./gradlew :command-service:check --console=plain     # Every suite, detekt, coverage, licences of one module
mise x -- ./gradlew test --console=plain                       # Fast loop: unit suites only
mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain
mise x -- ./gradlew :build-logic:check --console=plain         # TestKit functional suite in four lanes
mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain  # Root coverage rules
mise x -- ./gradlew build --console=plain                      # Regression gate (needs Docker)
mise x -- ./gradlew test -Pcourses.axonserver.external=localhost:8124  # Use a running Axon Server
```
`check` runs every suite of a module; there is no `quickCheck` or `fullCheck` (ADR-0010). A targeted `--tests` run is never sufficient evidence (`.claude/skills/verify-touched-modules/SKILL.md`).

## Test File Organization

**Location:**
- Separate source sets per level, declared as Gradle JVM Test Suites by `courses.test-suites` (ADR-0010):
  - `src/test` — unit: no Spring context, no containers; DCB decisions on `AxonTestFixture` in memory.
  - `src/componentTest` — one service: Spring context, PostgreSQL in Testcontainers, Axon in memory; single fork.
  - `src/integrationTest` — a real Axon Server container (conditional appends, races); single fork.
  - `src/architectureTest` — Konsist rules, added by `courses.architecture-tests`.
  - `src/functionalTest` — build-logic TestKit tests.
- Suites run in order `test` → `componentTest` → `integrationTest` through `mustRunAfter`.
- Test packages mirror the production package of the class under test (`command/slice/subscribe/SubscribeStudentTest.kt` tests `command/slice/subscribe/SubscribeStudentSlice.kt`).

**Naming:**
- Class suffix equals the suite: `*Test`, `*ComponentTest`, `*IntegrationTest`, `*ArchitectureTest`, `*FunctionalTest` (`tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt`).
- Test functions have backticked business-language prose names and a block body, never an expression body (JUnit silently skips a test that returns a value).

**Structure:**
```
backend/<module>/src/
├── main/kotlin/io/github/aanbrn/courses/<module>/
├── test/kotlin/...                # unit
├── test/resources/golden/events/  # golden JSON (serialization-jackson)
├── componentTest/kotlin/...
├── integrationTest/kotlin/...
└── testFixtures/kotlin/.../fixtures/   # opt-in via `java-test-fixtures`
```

## Test Structure

**Decision test (unit, `AxonTestFixture` on production wiring):**
```kotlin
class SubscribeStudentTest {
    private val recorder = CollectingDecisionRecorder()
    private lateinit var fixture: AxonTestFixture

    @BeforeEach
    fun startFixture() { fixture = CommandServiceFixture.create(recorder) }

    @AfterEach
    fun stopFixture() { fixture.stop() }

    @Test
    @Tag("SUBS-01")
    fun `a registered student subscribes to an existing course with a free seat and the event is tagged with both`() {
        val student = StudentId.random()
        val course = CourseId.random()

        fixture
            .given()
            .events(registered(student), created(course, capacity = 2))
            .whenever()
            .command(SubscribeStudent(course, student), CommandServiceFixture.keyed())
            .then()
            .success()
            .resultMessagePayload(SubscribeResult.Subscribed)
            .events(StudentSubscribed(course, student))

        recorder.shouldHaveAppended(STUDENT_SUBSCRIBED_TYPE, Tags.COURSE to course.toString(), Tags.STUDENT to student.toString())
    }
}
```
(`backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/subscribe/SubscribeStudentTest.kt`)

**Patterns:**
- Build the fixture only through `CommandServiceFixture.create(...)`, which wires `CommandServiceConfigurationEnhancer` and all slices exactly as production; no per-test wiring (`backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt`).
- Send an idempotency key in metadata with every state-changing command (`CommandServiceFixture.keyed()`).
- Assert tags and the consistency boundary through the captured decision record (`shouldHaveAppended`), because fixture messages carry no tags.
- Tag every decision test (slice packages and the race, narrow-boundary, overload and idempotency tests) with the requirement ID it proves, `@Tag("SUBS-05")`, on the function or an enclosing class; IDs match `^[A-Z]+-[0-9]{2}$` and exist in `.planning/REQUIREMENTS.md` (`RuleTagArchitectureTest.kt`, `CatalogueArchitectureTest.kt`).
- Reference every rejection code from at least one test; the business-rules and rejection-code pages in `docs/catalogues/` are generated from the tags (`./gradlew :architecture-rules:generateCatalogues`), never edited by hand.
- Cite each Event Modeling example's test by its prose name on a `Test:` line of the page (`EventModelPageArchitectureTest.kt`).
- Begin each test class with KDoc that states the behaviour it specifies and the requirements it covers.

## Mocking

**Framework:** None. No MockK or other mocking library is used in any module.

**Patterns:**
```kotlin
// Hand-written collecting fake, registered as a component of the real configuration
private val recorder = CollectingDecisionRecorder()
fixture = CommandServiceFixture.create(recorder)
```
- Replace collaborators with small fakes from `testFixtures` (`CollectingDecisionRecorder`, `AppendBarrier`, `ArrivalBarrier`, `ClockedUuidV7Generator`) or with injectable functions (the random source of `FullJitterRetryPolicy`, ADR-0024).

**What to Mock:**
- Clocks and random sources only, through constructor parameters or fixture generators.

**What NOT to Mock:**
- Axon infrastructure: use `AxonTestFixture` in memory (unit) or a real Axon Server (integration).
- Databases: use real PostgreSQL in Testcontainers; H2 is rejected (ADR-0010).

## Fixtures and Factories

**Test Data:**
```kotlin
// Fresh IDs per test; the store is never purged, so tests never overlap
val course = CourseId.random()
runBlocking<Unit> { checkAll(Arb.courseId()) { id -> CourseId.parse(id.toString()) shouldBe id } }
```

**Location:**
- `src/testFixtures` of the module that owns the type, applied with `java-test-fixtures` in that module's plugins block; every suite of the module, and consumers via `testFixtures(project(...))`, see them (`backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/IdArbs.kt`, `TestIds.kt`, `InParallel.kt`).
- Test fixtures hold only test helpers consumed by tests; never put code that `main` needs there (ADR-0010, `checkTestFixtures`).
- Container environments that tests share live in `main` of `:test-support` (`backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt`, `PostgresEnvironment.kt`), one lazy container per JVM.
- Container images come from the catalog as system properties (`ContainerImageArguments`, `ContainerImages.kt`); no image literal appears in a test.
- Golden JSON per event version lives in `backend/serialization-jackson/src/test/resources/golden/events/` and is read by `GoldenEventJsonTest`.
- Single-file helpers used by one module's tests stay in `src/test` (`backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidV7Bits.kt`).

## Coverage

**Requirements:** Kover instruments every test task, and the root project enforces at least 80 % lines and 70 % branches over the whole backend plus a higher tier for decision logic and correctness mechanisms (`build-logic/src/main/kotlin/courses.coverage.gradle.kts`, bounds in `CoverageTiers`). Bounds only move up; exclusions are by package or class pattern with a reason in `CoverageTiers.EXCLUDED_CLASSES`. Suite source sets are excluded from the report so tests never measure themselves.

**View Coverage:**
```bash
mise x -- ./gradlew :koverHtmlReport --console=plain
mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain
```

## Test Types

**Unit Tests:**
- Value types, codecs and decisions; property tests for codecs; TypeID spec vectors (`TypeIdVectorsTest.kt`, `TypeIdPropertyTest.kt`).

**Component Tests:**
- `@SpringBootTest` of one service with its real context (`backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt`).

**Integration Tests:**
- Real Axon Server via `AxonServerEnvironment`; `@TestInstance(PER_CLASS)` with `@BeforeAll` starting `CommandServiceTestApplication.onAxonServer(...)`; races forced deterministically with barriers, never asserted on timing (`SubscribeRaceIntegrationTest.kt`).

**Architecture Tests:**
- Konsist rules; each rule file has a scope-sanity test that names what must be in scope, and probe tests that run the rule over a synthetic violating source (`BackendScopeSanityArchitectureTest.kt`, `ScopeSanityArchitectureTest.kt`).

**Functional Tests:**
- TestKit builds in a `@TempDir` through `GradleFixture` (`run`, `runAndFail`), one class per convention or governance check.

**E2E Tests:**
- Not used yet.

## Common Patterns

**Async Testing:**
```kotlin
await().atMost(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS).until { decisionRecords().isNotEmpty() }
```

**Error Testing:**
```kotlin
shouldThrow<IllegalArgumentException> { AllowedCompilerSuppression("fixture/Sample.kt", "UNCHECKED_CAST", " ") }
// Business rejections are results, asserted as payloads:
.then().success().resultMessagePayload(SubscribeResult.Rejected(SubscribeRejection.COURSE_FULL))
```

---

*Testing analysis: 2026-12-05*
