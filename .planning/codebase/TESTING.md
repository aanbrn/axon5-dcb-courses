---
last_mapped_commit: 941832b53cfbe23a80e6d06c96f446352e1c609a
last_mapped_at: 2026-12-06
---
# Testing Patterns

**Analysis Date:** 2026-12-06

## Test Framework

**Runner:**
- JUnit 6.1.3 (Jupiter on the JUnit Platform), version `junit` in `gradle/libs.versions.toml`. The convention plugin
  sets it with `useJUnitJupiter(libs.versions.junit)` on every suite
  (`build-logic/src/main/kotlin/courses.test-suites.gradle.kts`).
- Axon `AxonTestFixture` (`org.axonframework:axon-test`, at the catalog's `axon` version, held at 5.4.1 by ADR-0027)
  with the Kotlin `whenever()` helper (`org.axonframework.extension.kotlin.test.whenever`, from `axon-kotlin-test`) for
  given-when-then decision tests.
- Konsist 1.0.0-beta.1 for architecture tests (`backend/architecture-rules`, `tooling/code-rules`).
- Gradle TestKit for build-logic functional tests
  (`build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/GradleFixture.kt`).
- Spring Boot test (`@SpringBootTest`, `ApplicationContextRunner`) for the service context.
- Testcontainers 2.0.5 with `axoniq-testcontainer` behind the shared environments of `:test-support`.
- Plain Bash self-tests for shell scripts (`scripts/**/test-*.sh`).
- The Kotest runner is not used. Kotest provides assertions and property testing only.

**Assertion Library:**
- Kotest assertions 6.2.7 (`io.kotest.matchers.*`): `shouldBe`, `shouldHaveSize`, `shouldContain`, `shouldBeEmpty`,
  `shouldBeInstanceOf<T>()`, `shouldNotBeNull()`, `shouldBeIn`, `shouldBeTrue()`, `withClue`, `shouldThrow<T>`.
- Kotest property testing (`io.kotest.property.checkAll`, `Arb`).
- Awaitility for results that arrive eventually.
- Every suite gets `kotest-assertions-core`, `kotest-property` and `awaitility` from `courses.test-suites`, so no module
  declares them for its suites. The build-logic `functionalTest` suite declares `kotest-assertions-core` itself
  (`build-logic/build.gradle.kts`).
- Under `allWarningsAsErrors` a deprecated Kotest matcher fails the build, so use the `io.kotest.matchers.comparables`
  variants (`shouldBeBetween` in `FullJitterRetryPolicyTest.kt`) instead of the deprecated type-specific ones. A
  property whose generator uses `filter` loops forever when no value can pass, for example against a RED stub whose
  `toString()` is empty, and leaves a test worker spinning: give the stub a value the filter can accept or generate the
  wanted values directly.

**Run Commands:**
```bash
mise x -- ./gradlew :command-service:check --console=plain     # Every suite, detekt, Dokka, coverage, licences of one module
mise x -- ./gradlew :contracts-kernel:check :command-service:check --console=plain  # Name every touched module in one run
mise x -- ./gradlew test --console=plain                       # Fast loop: unit suites only
mise x -- ./gradlew :command-service:integrationTest --console=plain  # Real Axon Server (needs Docker)
mise x -- ./gradlew :architecture-rules:architectureTest :code-rules:architectureTest --console=plain
mise x -- ./gradlew :architecture-rules:generateCatalogues --console=plain  # Regenerate docs/catalogues after a tag or code change
mise x -- ./gradlew :build-logic:check --console=plain         # TestKit functional suite in four lanes
mise x -- ./gradlew :build-logic:functionalTest --tests '*NoticeCheckFunctionalTest' --console=plain  # Focused TestKit run
mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain  # Root coverage rules
mise x -- ./gradlew build --console=plain                      # Regression gate (needs Docker)
mise x -- ./gradlew integrationTest -Pcourses.axonserver.external=localhost:8124  # Use an Axon Server that already runs
bash scripts/governance/test-check-pr.sh                       # One shell self-test
scripts/qodana.sh                                              # Zero-problem gate on the committed HEAD (needs Docker)
```
`check` runs every suite of a module. There is no `quickCheck` or `fullCheck` (ADR-0010). A targeted `--tests` run, a
compile task or `spotlessCheck` alone is never enough evidence for a commit
(`.claude/skills/verify-touched-modules/SKILL.md` section 6). Run `:architecture-rules:generateCatalogues` on its own
before the architecture suite: in one invocation with `architectureTest` the catalogue drift test can fail.

## Test File Organization

**Location:**
- Each level has its own source set, declared as a Gradle JVM Test Suite by `courses.test-suites` (ADR-0010):
  - `src/test`: unit tests. No Spring context, no containers. DCB decisions run on `AxonTestFixture` with an in-memory
    store.
  - `src/componentTest`: one service with its Spring context. The command service runs it with Axon Server switched
    off and an in-memory event store. PostgreSQL in Testcontainers is available through `:test-support` and is proven
    by `backend/test-support/src/componentTest/kotlin/io/github/aanbrn/courses/testsupport/PostgresEnvironmentComponentTest.kt`.
    Single fork.
  - `src/integrationTest`: a real Axon Server container (conditional appends, races, overload, serialization). Single
    fork.
  - `src/architectureTest`: Konsist rules, added by `courses.architecture-tests`
    (`build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts`), which wires the suite into `check` with an
    explicit `dependsOn`. A suite registered outside `courses.test-suites` runs in `check` only through such wiring.
  - `build-logic/src/functionalTest`: TestKit tests of the convention plugins and governance tasks.
  - `src/testFixtures`: shared test helpers, opt-in per module through `java-test-fixtures`.
- Suites run in the order `test`, `componentTest`, `integrationTest`, `architectureTest`, enforced with `mustRunAfter`.
  The unit suite forks up to half the processors (`courses.kotlin-library.gradle.kts`). Every test JVM gets
  `--enable-native-access=ALL-UNNAMED` (`courses.test-suites.gradle.kts`).
- Test packages mirror the production package of the class under test:
  `command/slice/subscribe/SubscribeStudentTest.kt` tests `command/slice/subscribe/SubscribeStudentSlice.kt`,
  `command/retry/ConflictRetryTest.kt` tests `command/retry/ConflictRetry.kt`, and
  `command/ConflictRetryExecutorTest.kt` tests the `ConflictRetryExecutor` in `command/CommandServiceConfigurationEnhancer.kt`.
- One decision-test class per slice: `CreateCourseTest`, `RegisterStudentTest`, `SubscribeStudentTest` and
  `UnsubscribeStudentTest` under `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/`.

**Naming:**
- The class suffix names the suite: `*Test`, `*ComponentTest`, `*IntegrationTest`, `*ArchitectureTest`,
  `*FunctionalTest`
  (`tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt`).
- Name test functions with backticked prose in business language, and always give them a block body, never an
  expression body. JUnit silently skips a test that returns a value (`TestNamingArchitectureTest.kt`, rule
  `a test function has a block body`).
- Name helper classes and files that are not tests without a suite suffix (`IgnorableSamples.kt`, `UuidV7Bits.kt` in
  `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/`).

**Structure:**
```
backend/<module>/src/
├── main/kotlin/io/github/aanbrn/courses/<module>/
├── test/kotlin/...                      # unit
├── test/resources/golden/events/        # golden JSON (serialization-jackson)
├── test/resources/typeid/               # TypeID spec vectors (contracts-kernel)
├── componentTest/kotlin/...             # Spring context, one service
├── componentTest/resources/logback-test.xml
├── integrationTest/kotlin/...           # real Axon Server
├── integrationTest/resources/logback-test.xml
└── testFixtures/kotlin/.../fixtures/    # opt-in via `java-test-fixtures`
```

## Test Structure

**Decision test (unit, `AxonTestFixture` on the production wiring):**
```kotlin
/**
 * The specification of unsubscribe-student (SUBS-06) as given-when-then decisions on the production wiring.
 * ...
 * Every test sends an idempotency key in the command metadata, the way the BFF does.
 */
class UnsubscribeStudentTest {
    private val recorder = CollectingDecisionRecorder()
    private lateinit var fixture: AxonTestFixture

    @BeforeEach
    fun startFixture() {
        fixture = CommandServiceFixture.create(recorder)
    }

    @AfterEach
    fun stopFixture() {
        fixture.stop()
    }

    @Test
    @Tag("SUBS-06")
    fun `a subscribed student unsubscribes and the event is tagged with the course and the student`() {
        val course = CourseId.random()
        val student = StudentId.random()

        unsubscribing(course, student, StudentSubscribed(course, student))
            .resultMessagePayload(UnsubscribeResult.Unsubscribed)
            .events(StudentUnsubscribed(course, student))

        recorder.shouldHaveAppended(
            STUDENT_UNSUBSCRIBED_TYPE,
            Tags.COURSE to course.toString(),
            Tags.STUDENT to student.toString(),
        )
    }

    @Test
    @Tag("SUBS-06")
    fun `a student who never subscribed is not subscribed and nothing is appended`() {
        val course = CourseId.random()
        val student = StudentId.random()

        unsubscribing(course, student, StudentRegistered(student, "Ada Lovelace"), created(course))
            .resultMessagePayload(notSubscribed())
            .noEvents()

        val decision = decisionOfUnsubscription()
        decision.outcome shouldBe DecisionRecord.Outcome.NothingAppended
        decision.appendedEvents.shouldBeEmpty()
    }
    ...
}
```
(`backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/unsubscribe/UnsubscribeStudentTest.kt`;
the same shape in `SubscribeStudentTest.kt`, `CreateCourseTest.kt`, `RegisterStudentTest.kt`)

**Patterns:**
- Build a decision fixture only through `CommandServiceFixture.create(...)`, which wires
  `CommandServiceConfigurationEnhancer` and every slice (`registerCommandSlices()`) the way production does. Never wire
  a fixture per test
  (`backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt`).
- Start the fixture in `@BeforeEach` and stop it in `@AfterEach` with `fixture.stop()`.
- Send an idempotency key in the metadata of every state-changing command (`CommandServiceFixture.keyed()`), the way the
  BFF does.
- Put the given-when part that tests share in a private helper that returns the `then().success()` stage
  (`unsubscribing`, `subscribing`), and build event history with small private factories (`registered`, `created`,
  `subscribed`):
  ```kotlin
  private fun subscribing(course: CourseId, student: StudentId, vararg history: Any) =
      fixture
          .given()
          .let { given -> if (history.isEmpty()) given else given.events(history.toList()) }
          .whenever()
          .command(SubscribeStudent(course, student), CommandServiceFixture.keyed())
          .then()
          .success()
  ```
- Assert a business rejection as a result payload, and assert that nothing was appended:
  `.resultMessagePayload(SubscribeResult.Rejected(SubscribeRejection.COURSE_FULL)).noEvents()`.
- Assert tags and the consistency boundary through the captured decision record (`recorder.shouldHaveAppended(...)`,
  `recorder.records`, `recorder.committed()`), because fixture messages carry no tags. `shouldHaveAppended` compares the
  domain tags as an exact set and leaves out `Tags.IDEMPOTENCY`, which the idempotency tests assert separately.
- Test a boundary at its edges with loops inside one test instead of parameterized tests: for example, every capacity
  from 1 to 10 against every number of taken seats (`SubscribeStudentTest`). `@ParameterizedTest` and `@Nested` are not
  used in real test classes; the rule-tag and catalogue rules support them (a tag on a `@Nested` class applies to its
  functions) only so a later test can use them.
- Tag every decision test with the requirement ID it proves, `@Tag("SUBS-05")`, on the function or on an enclosing class.
  A test may carry several tags. Decision tests are the tests in the slice packages, plus the race, narrow-boundary,
  overload and idempotency tests. IDs match `^[A-Z]+-[0-9]{2}$` and must exist in `.planning/REQUIREMENTS.md`
  (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt`,
  `CatalogueArchitectureTest.kt`). Infrastructure tests carry no requirement tag.
- Reference every rejection code from at least one test. The business-rules and rejection-code pages in
  `docs/catalogues/` are generated from the tags and the codes with `./gradlew :architecture-rules:generateCatalogues`.
  Never edit them by hand.
- Cite each Event Modeling example's test by its prose name on a `Test:` line of the page in `docs/event-model/`
  (`EventModelPageArchitectureTest.kt`).
- Begin each test class with KDoc that states the behaviour it specifies, the requirements it covers and how it avoids
  timing dependence.
- Name the numbers and strings of a test as constants in a `private companion object` (`TIMEOUT_SECONDS`, `CAPACITY`,
  `SEED`, `STUDENT_UNSUBSCRIBED_TYPE = "courses.StudentUnsubscribed#1"`). Never scatter literals.

**Integration test (real Axon Server):**
```kotlin
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SubscribeRaceIntegrationTest {
    private val recorder = CollectingDecisionRecorder()
    private val barrier = AtomicReference<ArrivalBarrier?>()
    private lateinit var application: CommandServiceTestApplication

    @BeforeAll
    fun startApplication() {
        application =
            CommandServiceTestApplication.onAxonServer(
                AxonServerEnvironment.address,
                recorder,
                appendBarrier = { barrier.get() },
            )
    }

    @AfterAll
    fun stopApplication() {
        application.close()
    }

    @BeforeEach
    fun forgetEarlierRecords() {
        recorder.clear()
    }
    ...
}
```
(`backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt`)
- Start one application per class with `@TestInstance(PER_CLASS)` and `@BeforeAll`, and close it in `@AfterAll`. Send
  commands with `application.send(command, ResultType::class.java, key)`
  (`backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceTestApplication.kt`).
- Create fresh entities from new IDs in every test. The store is never purged, so tests never overlap and can run
  repeatedly against the same server (D-16).
- Force races deterministically with `AppendBarrier` and `ArrivalBarrier` on a fixed pool sized to the contenders. The
  barriers hold the first append round of every command until all contenders have decided. Seed the history with the
  barrier off, clear the recorder, then arm a new barrier. The default wiring registers no barrier, so test wiring
  equals production. Never rely on or assert timing.
- Classify every result of a race by its cause chain into a sealed `Answer` and assert that `Answer.Unexpected` is empty
  (`OverloadIntegrationTest`). Assert on the decision records and the stored events, not only on the results: the exact
  number of conflicts, one winner, every retry preceded by a conflict, and stored events equal to the `Subscribed`
  results. For decisions on disjoint boundaries held at the barrier, assert `attempt == 1` and no `Conflict` record
  (TEST-01, `NarrowBoundariesIntegrationTest`).
- Never weaken a concurrency proof to make it pass: no sequential dispatch where contention is the subject, no timing
  assertion, no swallowed exception, no store purge between tests and no retry bound raised to hide an exhausted race.
  The `CommandServiceTestApplication` factories take a `retry` parameter, so an overload test runs at `maxRetries = 1`
  and asserts at least one overload (`OverloadIntegrationTest`).
- Publish evidence values with JUnit's `TestReporter.publishEntry(...)` for the evidence of a race, and for a test that
  backs a configured default (`reporter.publishEntry("maxAttempt", ...)` in `SubscribeRaceIntegrationTest`).
- Assert a stored fact by reading the store the way a projection does: source in a unit of work through
  `EventStore.transaction(context).source(SourcingCondition)` and convert the payloads with the application's converter
  (`ConditionalAppendIntegrationTest`). The store returns no tags, so prove a tag by sourcing with a criterion that
  holds it.
- For the Spring path against Axon Server, use `@SpringBootTest(webEnvironment = NONE)` with
  `@DirtiesContext(classMode = AFTER_CLASS)` and point the context at the shared server with
  `@DynamicPropertySource` (`registry.add("axon.axonserver.servers") { AxonServerEnvironment.address }`)
  (`backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt`).

**Component test (Spring context, no Axon Server):**
- Use `@SpringBootTest(classes = [CommandServiceApplication::class], webEnvironment = RANDOM_PORT,
  properties = ["axon.axonserver.enabled=false"])`. Inject collaborators with `@Autowired constructor(...)`. Replace the
  storage engine with a nested `@TestConfiguration(proxyBeanMethods = false)` that registers an
  `InMemoryEventStorageEngine` through a `ConfigurationEnhancer` bean
  (`backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt`).
- Prove property binding with `ApplicationContextRunner().withUserConfiguration(...).withPropertyValues(...)`.
- Prove production wiring by reading the Axon configuration (`axonConfiguration.getComponent(TagResolver::class.java)`)
  and describing components with `FilesystemStyleComponentDescriptor`.

**Architecture test (Konsist):**
- Build a scope from `ArchitectureScopes` / `BackendScopes`
  (`tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt`,
  `backend/architecture-rules/src/main/kotlin/io/github/aanbrn/courses/architecture/BackendScopes.kt`) and assert with
  `assertTrue(strict = true) { ... addFailureReason(...) }` or with Kotest matchers on a list of violation strings
  inside `withClue("<rule> (D-NN)")`:
  ```kotlin
  modelsBySlice.keys.shouldNotBeEmpty()
  withClue("a slice must hold exactly one decision model (D-26)") { violations.shouldBeEmpty() }
  ```
  (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt`)
- Give each rule a scope-sanity test that names the classes that must be in scope, so an empty scope cannot pass
  vacuously (`BackendScopeSanityArchitectureTest.kt`, `ScopeSanityArchitectureTest.kt`, `the scope finds ...` tests),
  and assert the grouped set is non-empty before asserting no violations (as above).
- Give each rule probe tests that write a synthetic violating source to a `@TempDir` and assert that the rule reports
  it, and that comments and string literals do not count (`RuleTagArchitectureTest.kt`, `IdentifierArchitectureTest.kt`).
- Declare any file a rule reads outside the module as a test-task input in `courses.architecture-tests.gradle.kts`
  (`scannedKotlinFiles`, `scannedDataFiles`): golden files, Event Modeling pages, catalogues and the requirements file.
  Otherwise Gradle serves a stale cached pass (T-03-19).
- Give a test that reads a contract annotation by reflection the annotation's library on its runtime classpath. The
  contracts carry Axon only as `compileOnly`, so without it the annotation is absent and reflection silently finds
  nothing: `:serialization-jackson` adds `axon-messaging` as `testImplementation` so `GoldenEventJsonTest` can read
  `@Event` (`backend/serialization-jackson/build.gradle.kts`).
- Mind the Konsist resolution details. An annotation argument's `value` is the unquoted literal, and its `text`
  (`name = "X"`) tells a string literal from a constant reference. `KoScope.annotations` holds no parameter
  annotations, so collect `@EventTag` from class properties and primary-constructor parameters (a violation is then
  reported twice). A parent name carries its type arguments (`StateChangingCommand<R>`). `KoTypeDeclaration.packagee`
  is the package of the mentioning file, so resolve through `asClassDeclaration()?.packagee` (`SliceArchitectureTest`).
  `Konsist.scopeFromFile` takes a repository-relative path and doubles an absolute one
  (`EventModelPageArchitectureTest`).
- Write a rule about what code does, such as which call creates an ID, as a type-resolved check over compiled classes
  with ArchUnit's `ClassFileImporter` (`IdentifierArchitectureTest`), never as a regex over source text. A regex misses
  a companion-qualified call, an anonymous subclass in an argument list and nested parentheses.

**Functional test (TestKit):**
```kotlin
class NoticeCheckFunctionalTest {
    @TempDir lateinit var projectDir: Path

    private fun fixture(notice: String, vararg artifacts: String): GradleFixture =
        GradleFixture.governance(projectDir).apply {
            file("governance/dependency-licences.json", """{ "allowed": [], "exceptions": [...] }""")
            file("NOTICE", notice)
        }

    @Test
    fun `an exception artifact missing from NOTICE fails naming it`() {
        val output =
            fixture(notice("`io.axoniq:connector`"), "io.axoniq:connector", "io.axoniq:other").runAndFail(TASK).output

        output shouldContain "missing from NOTICE: io.axoniq:other"
    }
}
```
(`build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/governance/NoticeCheckFunctionalTest.kt`)
- Write one class per convention or governance check. Build the fixture project in a `@TempDir` through
  `GradleFixture` (`standard`, `testSuites`, `governance` factories; `file`, `copyFromRepo`, `include`, `run`,
  `runAndFail`, `runWithout(tool, ...)`), and assert task outcomes with `shouldBeIn GradleFixture.PASSED`
  (`SUCCESS` or `FROM_CACHE`).
- A test that must prove a task really ran, or that an input invalidates its result, is the exception: it runs with
  `--no-build-cache` and asserts `SUCCESS` against `UP_TO_DATE`, because TestKit shares the user's Gradle home, whose
  build cache otherwise answers `FROM_CACHE` (`ContainerImageInputsFunctionalTest`, `TestSuitesFunctionalTest`). A
  fixture that needs another catalog edits a copy of the real one through `changeCatalog`, which fails when the edit
  changes nothing. A fixture that must prove a source set is analysed adds it to detekt in the fixture build file.
- Use the default injected-classpath mode. Opt into `includeBuildLogic = true` only when the test asserts something
  about the included build itself (`DiagramsFunctionalTest`, `CiMavenMirrorFunctionalTest`). Such runs hold a
  cross-fork lock (`GradleFixture.exclusively`).
- Prove every quality gate three ways: it fails on a violation, its fix (`spotlessApply` for formatting) repairs the
  file and the gate then passes, and a second apply changes nothing (`FormattingFunctionalTest`).
- Assert configuration-cache reuse text only in the test that proves the reuse (`ConventionsFunctionalTest`). Gradle can
  stop the reuse for an internal system property (`platform.random.idempotence.check.rate`), so every other test asserts
  `UP_TO_DATE` or `FROM_CACHE` and the isolated-projects flags.
- Exercise behaviour that depends on the environment (a tool version switched on PATH, a warm daemon) by changing the
  environment between the builds of one test, because a guard test that only shows the wiring exists does not cover it.
  Give such a test its own daemon with a per-test `-Djava.io.tmpdir=<fresh dir>` in `org.gradle.jvmargs`, keeping
  Gradle's default `-Xmx512m -XX:MaxMetaspaceSize=384m`, and print `daemon-pid=` from a `doLast` to prove every build
  reused it (`ExecutableOnPathFunctionalTest`).

**Shell self-test:**
- Write `scripts/<dir>/test-<name>.sh` as a self-contained script: build inputs in `mktemp -d` with a `trap` cleanup,
  run the real script under `env -i`, and check exit code and output with a `run_case <name> <code> <regex> [VAR=value]`
  helper that prints `ok   -` or `FAIL -` (`scripts/governance/test-check-pr.sh`). CI runs every tracked
  `scripts/test-*.sh` and `scripts/*/test-*.sh` with `bash` (`.github/workflows/ci.yml`).
- Keep the logic that CI runs in one function of the script, which the test calls, and build fixtures from real tool
  output (a real `mise lock` diff), never by hand.
- When a shell script and a build-logic parser read one file, cross-reference them in comments, state the grammar in the
  Kotlin KDoc and run one case table on both sides (G1-G9 in `scripts/governance/test-check-pr.sh`, K1-K9 in
  `GovernedPathsFormatFunctionalTest`). A change to `load_globs` changes `GovernedPaths.parse` and both tables together.
- Pin every governed path, and every exclusion that the comments of `governance/governed-paths.txt` state, with
  `boundary_case <path> <governed|ungoverned>`. It runs the real gate against the real commented list with no label and
  a human author: governed expects exit 1 with `touches governed files`, ungoverned exit 0 with
  `no governed file is touched` (`scripts/governance/test-check-pr.sh`).
- Give a cleanup test its own empty `TMPDIR` (`run_tmpdir_case`). It passes only when the exit code and output match, a
  log written by a wrapper shows that the temp file existed during the run, and the directory is empty afterwards.
- Keep every token-shaped literal out of tests, plans, summaries and committed files. A test of secret scanning
  generates a synthetic token at run time into a scratch file that it deletes (T-01-14).

## Mocking

**Framework:** None. MockK, Mockito and other mocking libraries are not used in any module or in the catalog.

**Patterns:**
```kotlin
// A hand-written collecting fake, registered as a component of the real configuration
private val recorder = CollectingDecisionRecorder()
fixture = CommandServiceFixture.create(recorder)

// A scripted collaborator that implements the real interface and counts calls
private class ScriptedBus(private val answer: (Int) -> CompletableFuture<CommandResultMessage>) : CommandBus {
    val dispatches = AtomicInteger()

    override fun dispatch(command: CommandMessage, processingContext: ProcessingContext?) =
        answer(dispatches.incrementAndGet())

    override fun subscribe(name: QualifiedName, commandHandler: CommandHandler): CommandBus = this

    override fun describeTo(descriptor: org.axonframework.common.infra.ComponentDescriptor) = Unit
}

// The decorator under test over the fake, a seeded random source and a test-owned executor
ConflictRetryingCommandBus(bus, conflictRetryPolicy(properties, SplittableRandom(SEED)), executor)
```
(`backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CollectingDecisionRecorder.kt`,
`backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryTest.kt`)
- Replace collaborators with small fakes. Put fakes that several modules or suites share in `testFixtures`
  (`CollectingDecisionRecorder`, `AppendBarrier`, `ArrivalBarrier`, `ClockedUuidV7Generator`). Keep a fake that one
  test needs as a private nested class of that test (`ScriptedBus`).
- Make randomness, clocks and executors injectable through constructor or function parameters with production
  defaults, and pass a seeded or test-owned one in tests (`conflictRetryPolicy(properties, SplittableRandom(SEED))`,
  `ClockedUuidV7Generator`).
- Use a `fun interface` lambda for a collaborator that can be ignored (`DecisionRecorder {}` as the default recorder in
  `CommandServiceFixture.create`).
- For narrow use of a wide Axon interface, build the double with `java.lang.reflect.Proxy` so that it fails on any call
  the code under test must not make (`DecisionRecordPublisherTest`).

**What to Mock:**
- Clocks, random sources, executors and the bus or recorder directly under a decorator under test, through
  hand-written fakes.

**What NOT to Mock:**
- Axon infrastructure: use `AxonTestFixture` in memory (unit), `InMemoryEventStorageEngine` (component) or a real Axon
  Server (integration).
- Databases: use real PostgreSQL in Testcontainers (`PostgresEnvironment`). H2 is rejected (ADR-0010).
- Serialization: use the real `coursesJsonMapper()` (`backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/`).

## Fixtures and Factories

**Test Data:**
```kotlin
// Fresh random IDs per test; the store is never purged, so tests never overlap
val course = CourseId.random()

// Fixed readable IDs where a value is compared between runs (golden files, failure messages)
private val course = TestIds.courseId(1)

// Property-based generators from the kernel fixtures
runBlocking<Unit> { checkAll(Arb.courseId()) { id -> CourseId.parse(id.toString()) shouldBe id } }

// Real contention with every thread released at once
val ids = inParallel(THREADS) { List(ROUNDS / THREADS) { CourseId.random() } }.flatten()
```
(`backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt`,
`backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/GoldenEventJsonTest.kt`)

**Location:**
- Put fixtures in `src/testFixtures/kotlin/.../fixtures/` of the module that owns the type, and apply
  `java-test-fixtures` in that module's `plugins` block. Every suite of the module sees them automatically. Other
  modules consume them with `testImplementation(testFixtures(project(":contracts-kernel")))`, declared per suite
  (`backend/command-service/build.gradle.kts`).
  - Kernel: `TestIds`, `Arb.courseId()` (`IdArbs.kt`), `inParallel` (`InParallel.kt`), `ClockedUuidV7Generator`,
    `shouldBeUuidV7` (`UuidV7Assertions.kt`) in
    `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/`.
  - Command service: `CommandServiceFixture` (`create`, `keyed`), `shouldHaveAppended`, `CommandServiceTestApplication`
    (`onAxonServer`, `inMemory`, `send`, `submitDecision`), `SliceRegistrations.kt` (`registerCommandSlices`),
    `CollectingDecisionRecorder`, `AppendBarrier`, `ArrivalBarrier` in
    `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/`.
- Declare another module's types that the public signatures of a fixture use with `testFixturesApi`, otherwise the
  consuming suites do not compile (`backend/command-service/build.gradle.kts` exposes `axon-eventsourcing`,
  `:contracts-events` and `axon-test` this way).
- Test fixtures hold only test helpers that tests consume. Never put code that `main` needs there (ADR-0010,
  `checkTestFixtures`). Document fixtures with full KDoc: detekt does not exempt `testFixtures`.
- Shared container environments live in `main` of `:test-support`, one lazy container per JVM:
  `AxonServerEnvironment.address` (DCB context, dev mode, reuse opt-in locally) and `PostgresEnvironment`
  (`backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt`,
  `PostgresEnvironment.kt`). Each has its own test in the module
  (`backend/test-support/src/integrationTest/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironmentIntegrationTest.kt`,
  `PostgresEnvironmentComponentTest.kt`).
- Container images come from the catalog as system properties (`ContainerImageArguments`,
  `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/ContainerImages.kt`). An image literal in a
  test fails `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ContainerImageArchitectureTest.kt`.
- Golden JSON for each event version lives in `backend/serialization-jackson/src/test/resources/golden/events/` and is
  read by `GoldenEventJsonTest`. A golden file records a released fact: never regenerate it from the current class. A
  new version adds a new file.
- Keep a helper that one module's tests use in `src/test` of that module
  (`backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidV7Bits.kt`).

## Coverage

**Requirements:** Kover 0.9.11 instruments every test task of a module (`courses.test-suites.gradle.kts`). The root
project merges the reports of `:contracts-kernel`, `:contracts-events`, `:contracts-commands`, `:contracts-queries`,
`:serialization-jackson` and `:command-service` (`build.gradle.kts`) and enforces:
- whole backend: at least 80 % of lines and 70 % of branches (`koverVerify`);
- high tier (`command.slice.*`, `command.capture.*`, `command.retry.*`, `command.idempotency.*`, `KotlinTagResolver`,
  and the kernel value types and IDs): at least 95 % of lines and 90 % of branches (`checkCoverageTiers`).

Bounds and exclusions live only in
`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt` (`HIGH_LINE`, `HIGH_BRANCH`,
`ALL_LINE`, `ALL_BRANCH`, `HIGH_TIER_CLASSES`, `EXCLUDED_CLASSES`), and bounds only move up. Exclusions are by package
or class pattern, each with a reason (the Spring Boot entry point, the Spring and Axon wiring classes, `*.fixtures.*`).
No exclusion annotation exists. Suite source sets are left out of the report, so tests never measure themselves. Never
buy coverage with tests that run code without asserting its behaviour. CI computes coverage in the `integration-test`
job, where every suite runs, and writes the table to the job summary (`.github/workflows/ci.yml`).

**View Coverage:**
```bash
mise x -- ./gradlew :koverHtmlReport --console=plain          # build/reports/kover/html
mise x -- ./gradlew :coverageSummary --console=plain          # build/reports/kover/summary.md
mise x -- ./gradlew :koverVerify :checkCoverageTiers --console=plain
```

## Test Types

**Unit Tests:**
- Value types and their validation (`CapacityTest.kt`, `CourseNameTest.kt`, `StudentNameTest.kt`), the TypeID codec
  with spec vectors from YAML (`TypeIdVectorsTest.kt`, `src/test/resources/typeid/`) and property tests
  (`TypeIdPropertyTest.kt`), JSON round trips and golden files (`backend/serialization-jackson/src/test/`), every slice
  decision on `AxonTestFixture`, and the cross-cutting mechanisms over fakes or the in-memory engine
  (`ConflictRetryTest.kt`, `ConflictRetryExecutorTest.kt`, `DecisionCaptureEngineTest.kt`, `IdempotencyTest.kt`).
- Pure helpers of the tooling modules (`KotlinCodeViewTest.kt`, `SuppressAnnotationTest.kt` in `tooling/code-rules`,
  `MarkdownTableTest.kt`, `RequirementsTest.kt` in `backend/architecture-rules`).
- Test each JSON edge that a message crosses explicitly. A top-level JSON `null` never reaches a Jackson deserializer,
  so test a null value inside a message. A constant property beside the constructor properties
  (`CommandOverloaded.code`) needs `@JsonIgnoreProperties` and a round-trip test.
- Pin a valid-by-construction value or a persisted normalisation with property tests that draw from the whole Unicode
  range mixed with tricky code points, and pin idempotence, whitespace invariance, locale independence (under a `tr-TR`
  default locale) and the exact bounds (`CourseNameTest`).

**Component Tests:**
- `@SpringBootTest` of one service with its real context and an in-memory event store
  (`backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt`).
  It proves stereotype discovery, wiring, health-only HTTP exposure and property binding.

**Integration Tests:**
- A real Axon Server through `AxonServerEnvironment`, driven through `CommandServiceTestApplication.onAxonServer(...)` or
  through the Spring application. Covers conditional appends, registration, the capacity and per-student races, narrow
  boundaries, overload, idempotency, decision capture and records, and Axon Server serialization
  (`backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/`). CI runs
  `:command-service:integrationTest` with `--rerun`, so a cached pass never stands in for a race.

**Architecture Tests:**
- Konsist rules over the whole repository's Kotlin sources, scripts, golden files, Event Modeling pages, catalogues and
  `.planning/REQUIREMENTS.md` (`backend/architecture-rules/src/architectureTest/`,
  `tooling/code-rules/src/architectureTest/`).

**Functional Tests:**
- TestKit builds in a `@TempDir` through `GradleFixture`, one class per convention or governance check
  (`build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/`). `check` and CI run them in four
  parallel lanes (`functionalTestLanes` in `build-logic/build.gradle.kts`).

**Process-Wide Wiring:**
- Prove process-wide wiring, such as the identifier factory, on the real store (`CommandServiceIntegrationTest`), inside
  the running Spring context (`CommandServiceComponentTest`) and in a unit specification
  (`UuidGeneratorIdentifierFactoryTest`). Only the unit specification carries the requirement tag.

**E2E Tests:**
- Not used. No frontend or BFF module exists.

## Common Patterns

**Async Testing:**
```kotlin
// Eventual results: Awaitility with an upper bound from a named constant
await().atMost(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS).until { decisionRecords().isNotEmpty() }

// Futures: always a bounded get
val outcome = bus.dispatch(command, null).get(TIMEOUT_SECONDS, TimeUnit.SECONDS)

// Latches: bounded await, asserted
started.await(JOIN_SECONDS, TimeUnit.SECONDS).shouldBeTrue()
```
- Never wait for a result with `Thread.sleep` and never wait without a bound. The only `Thread.sleep` in the tests is
  the blocked worker that `InParallelTest` interrupts on purpose
  (`backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/InParallelTest.kt`).
- Shut executors down in `@AfterEach` / `@AfterAll` (`executor.shutdownNow()` in `ConflictRetryTest`).
- Call a suspending Kotest API from a JUnit test with `runBlocking<Unit> { ... }` so the test returns `Unit`.

**Error Testing:**
```kotlin
// Exceptions: shouldThrow, then inspect the typed failure
val failure = shouldThrow<ExecutionException> { future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS) }.cause.shouldNotBeNull()
val overload = failure.shouldBeInstanceOf<CommandOverloadedException>()
overload.getDetails(CommandOverloaded::class.java).get().attempts shouldBe MAX_RETRIES + 1

// Business rejections are results, asserted as payloads with no appended events
subscribing(course, student).resultMessagePayload(rejected(SubscribeRejection.STUDENT_NOT_FOUND)).noEvents()

// Context for a failing collection assertion
withClue("an event class or version has no golden file under $GOLDEN_DIRECTORY (D-23)") {
    missingGoldenFiles(events, existing).shouldBeEmpty()
}
```
(`ConflictRetryTest.kt`, `SubscribeStudentTest.kt`,
`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt`)

**Non-Vacuous Tests:**
- Prove every new test or rule can fail with a mutation run, and record it in the plan summary. Break only the code
  under test (swallow the conflict, drop the conflicting event, add one rule violation, remove the one condition the
  test is about), confirm the failure names the offending declaration, then restore and confirm no leftover diff. When
  the passing state could be explained by the scenario not happening, add a control probe in the same run. For a cached
  task or rule, also show invalidation: up to date, then a violating edit makes it run and fail.
- Assert how many cases a data-driven test read, so an empty resource cannot pass (`valid shouldHaveSize 9` and
  `invalid shouldHaveSize 21` in `TypeIdVectorsTest`), and let a verify command check `tests="N"` in the JUnit result
  XML, not only the exit code.
- Record which kind of RED a test had. A test of a new type may fail only to compile (`Unresolved reference`), recorded
  as `build_failure`. A characterisation test of behaviour that already exists, or a test ordered after the tracer that
  delivered the behaviour, is green on its first run and records no RED commit: its mutation run is the evidence. Never
  present a compile error as a behavioural RED.

**Fake Tools on PATH:**
- A fake that replaces a tool acts by variables (`FAKE_GH_LOG`, `FAKE_GH_STDOUT`, `FAKE_GH_EXIT` in
  `scripts/governance/test-list-pr-files.sh`). Chain cases run the real gate on its output to prove that the gate
  evaluates the real data or fails closed.
- A pass-through wrapper first on PATH `exec`s the real binary and either logs its arguments to a file outside the
  fixture, to prove which executable a build launched (`ExecutableOnPathFunctionalTest`), or breaks one call chosen by
  a mode variable (`fake_jq` with `FAKE_JQ_MODE` in `scripts/governance/test-check-pr.sh`), so that each of several
  independent guards is proven to fail on its own.
- Find the real binary through an oracle independent of the production resolver (`realNode()`), and keep wrappers and
  logs in a directory outside the Spotless targets (`toolsDir`).

---

*Testing analysis: 2026-12-06*
