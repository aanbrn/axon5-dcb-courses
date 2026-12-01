---
phase: quick-261130-pzs
plan: 01
type: execute
wave: 1
depends_on: []
files_modified:
  - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/UuidV7Assertions.kt
  - backend/contracts/kernel/build.gradle.kts
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidV7Bits.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedIdTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt
  - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt
  - backend/command-service/build.gradle.kts
  - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt
  - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt
  - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt
autonomous: true
requirements: [TEST-12, TEST-03, TEST-04, TEST-10, IDEM-04]

estimate:
  tokens: 70000
  raw_tokens: 70000
  tasks: 3
  confidence: low

must_haves:
  truths:
    - "The rule \"a UUIDv7\" has one definition in the backend: `UUID.shouldBeUuidV7()` and `String.shouldBeUuidV7()` in the kernel's `testFixtures` assert version 7 and the IETF variant, and the String form also asserts the canonical lower-case text. The two constants are declared once, in that file only."
    - "Every former version-and-variant assertion calls the shared helper: the kernel tests (`TypeIdPropertyTest`, `TypedIdTest`, `Version7UuidGeneratorTest`, `IdempotencyKeyTest`), the factory unit test and the component and integration tests of the command service. No copy of the helper or of the constants is left, and no test name or `@Tag` changes."
    - "The component and integration suites of the command service get the kernel fixtures through explicit suite dependencies. The kernel fixtures get kotest-assertions-core as an `implementation` dependency, and no `api` dependency or new library is added."
    - "The KDoc of `Both` in `CommandServiceIntegrationTest` gives the order that the code uses, memory first and the journal publisher second. It also says why memory goes first. The code order is unchanged."
    - "The actuator requests of `CommandServiceComponentTest` go through one `HttpClient`. The health test opens it and `use` closes it, and each request has a 10-second timeout, so a hung endpoint fails with `HttpTimeoutException` instead of hanging until the Gradle timeout."
    - "`awaitRecordOf` collects every matching `DecisionRecorded` and fails with an explicit `Duplicate decision records ...` message that names the command IDs when more than one record mentions the student. It no longer ends in an unexplained Awaitility timeout."
    - "Three commits, one for each finding, each with a `fix(03): IN-0N ...` subject that names its ledger ID (IN-07, IN-08, IN-09). The unit, component and integration suites, detekt on every changed compilation, spotlessCheck, the Konsist architecture tests and the catalogue drift check pass, with no suppression and no baseline."
  artifacts:
    - path: "backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/UuidV7Assertions.kt"
      provides: "The one shared UUIDv7 assertion (UUID and canonical-text forms) and the version and variant constants"
      contains: "fun String.shouldBeUuidV7"
    - path: "backend/contracts/kernel/build.gradle.kts"
      provides: "The assertion library on the kernel fixtures' implementation classpath"
      contains: "testFixturesImplementation(libs.kotest.assertions.core)"
    - path: "backend/command-service/build.gradle.kts"
      provides: "The kernel fixtures on the component and integration suite classpaths"
      contains: "componentTestImplementation(testFixtures(project(\":contracts-kernel\")))"
    - path: "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt"
      provides: "Both KDoc that matches the memory-first call order and gives its reason"
      contains: "to memory first"
    - path: "backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt"
      provides: "Bounded actuator requests on one closed client and an explicit duplicate-record failure"
      contains: "Duplicate decision records"
  key_links:
    - from: "backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/UuidV7Assertions.kt"
      to: "backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt"
      via: "import io.github.aanbrn.courses.contracts.kernel.fixtures.shouldBeUuidV7, resolved through componentTestImplementation(testFixtures(project(\":contracts-kernel\"))) in backend/command-service/build.gradle.kts"
    - from: "backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/UuidV7Assertions.kt"
      to: "backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt"
      via: "import io.github.aanbrn.courses.contracts.kernel.fixtures.shouldBeUuidV7, resolved through integrationTestImplementation(testFixtures(project(\":contracts-kernel\")))"
    - from: "backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/UuidV7Assertions.kt"
      to: "backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt"
      via: "courses.test-suites gives every suite of a module with java-test-fixtures its own testFixtures (build-logic/src/main/kotlin/courses.test-suites.gradle.kts, pluginManager.withPlugin(\"java-test-fixtures\"))"
---

<objective>
Close the phase 03 code review findings IN-07, IN-08 and IN-09 of
`.planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md`. They are the old IN-02, IN-03 and IN-04 of the
review at commit 7904197 (`git show 7904197:.planning/phases/03-command-walking-skeleton/03-REVIEW.md`).

- IN-07: the KDoc of the `Both` recorder in `CommandServiceIntegrationTest` gives the opposite call order from the code.
- IN-08: the UUIDv7 assertion and its constants (`UUID_VERSION_7 = 7`, `IETF_VARIANT = 2`) are copied in several
  places. At planning time there are 5 constant pairs in 5 files and 16 version-or-variant assertion lines in 8 test
  files, which is more than the four places the review named.
- IN-09: `CommandServiceComponentTest` creates an unclosed `HttpClient` for each request and sets no timeout, and
  `awaitRecordOf` hides a duplicate record behind an Awaitility timeout.

Purpose: the test code says what it does, the UUIDv7 rule is defined once for kernel and service tests (TEST-12), and the
component suite fails fast and with a clear message instead of hanging or timing out.
Output: one new kernel test-fixture file, two Gradle dependency edits, and the migrated tests. There are three commits,
one for each finding. The orchestrator, not the executor, marks the ledger rows `fixed` after the merge, so no task
edits `03-REVIEW-DISPOSITION.md`.
</objective>

<execution_context>
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/workflows/execute-plan.md
@/Users/afanasyev/Development/axon5-dcb-courses/.claude/gsd-core/templates/summary.md
</execution_context>

<context>
@.planning/STATE.md
@.claude/CLAUDE.md
@.planning/phases/03-command-walking-skeleton/03-REVIEW-DISPOSITION.md

Planning base: `4386f81` on `gsd/phase-03-command-walking-skeleton`. Line numbers below are from that commit. Find
each site by its content.

Facts verified at planning time:

- Gradle project paths: `:contracts-kernel` (`backend/contracts/kernel`), `:command-service`
  (`backend/command-service`), `:serialization-jackson` (its unit suite also consumes the kernel fixtures) and
  `:tooling:architecture`. There is no dependency locking and no `verification-metadata.xml`, so a new project
  dependency between existing modules needs no lock or checksum update.
- `build-logic/src/main/kotlin/courses.test-suites.gradle.kts` gives every suite of a module that applies
  `java-test-fixtures` the module's own `testFixtures`, so the kernel's `test` suite sees new kernel fixtures with no
  build change. Another module's fixtures must be declared for each suite: `backend/command-service/build.gradle.kts`
  line 46 declares `testImplementation(testFixtures(project(":contracts-kernel")))` only, so `componentTest` and
  `integrationTest` do not see the kernel fixtures yet.
- `courses.kotlin-library` aligns every `*Implementation` configuration through `:platform`, so
  `testFixturesImplementation(libs.kotest.assertions.core)` resolves without a version. The command service already
  declares the same line, with the comment "`shouldHaveAppended` is an assertion that every decision test shares, so
  it lives in the fixtures" (`backend/command-service/build.gradle.kts` lines 42-43). Use it as the model.
- `config/detekt/detekt.yml`: `UndocumentedPublicFunction` and `UndocumentedPublicProperty` exclude the `test`,
  `componentTest`, `integrationTest` and `architectureTest` paths but not `testFixtures`. A public declaration in the
  kernel fixtures needs KDoc. `allWarningsAsErrors` is on. Detekt and compiler suppressions are forbidden
  (`SuppressReasonArchitectureTest`, `CompilerSuppressionArchitectureTest`), and so are baselines.
- The JDK toolchain is 25 (`.java-version`). `java.net.http.HttpClient` has implemented `AutoCloseable` since JDK 21, so
  Kotlin's default-imported `use` closes it.
- `DecisionCaptureEngine.kt` (`DecisionDraft.finish`, about lines 328-352) calls `recorder.record(record)` inside one
  try/catch that logs and swallows any recorder exception. `DecisionRecordPublisher.record` is documented as "never
  blocks and never throws". It offers the event to a queue that a worker publishes later.
- `docs/catalogues/business-rules.md` and `rejection-codes.md` link tagged tests by class, test name and file path,
  with no line numbers. `CatalogueArchitectureTest` (in `:tooling:architecture:check`) fails on drift. This plan
  renames no test and moves no tagged test, so the catalogues must not change. If they do, something was renamed by
  mistake.
- Konsist rules about identifiers read only `main` source sets (`IdentifierArchitectureTest` KDoc), and no
  architecture rule targets `testFixtures`.
- Docker 29.10.0 (colima) answered at planning time. `:command-service:integrationTest` needs it.
- Every Kotlin source starts with `// SPDX-License-Identifier: MIT` (REUSE lint in CI).
</context>

<tasks>

<task type="tracer">
  <name>Task 1 (IN-08): one shared UUIDv7 assertion in the kernel fixtures, used by every kernel and command-service suite</name>
  <files>backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/UuidV7Assertions.kt, backend/contracts/kernel/build.gradle.kts, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidV7Bits.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypeIdPropertyTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/TypedIdTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGeneratorTest.kt, backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/IdempotencyKeyTest.kt, backend/command-service/build.gradle.kts, backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt, backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt, backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt</files>
  <read_first>
    - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt (private helper about lines 277-283, companion constants about lines 344-345)
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt (private helper about lines 272-278, companion constants about lines 376-377)
    - backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactoryTest.kt (lines 41-49 and the companion)
    - backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidV7Bits.kt (internal constants, lines 12-13)
    - backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/ClockedUuidV7Generator.kt (KDoc and package style of the kernel fixtures)
    - backend/command-service/build.gradle.kts and backend/contracts/kernel/build.gradle.kts
  </read_first>
  <action>
This is the tracer. It is the only change of this plan that crosses every layer: kernel fixtures, Gradle wiring between
modules, kernel unit tests, and the unit, component and integration suites of the command service. It migrates every
call site in one commit. A partial migration would leave copies behind and would split the one atomic commit that this
finding gets. The task touches more than five files because every edit is a one-to-three-line mechanical replacement.
The sizing rule gives way to the one-commit-per-finding requirement.

1. Create `UuidV7Assertions.kt` in the kernel's `testFixtures`, in package
   `io.github.aanbrn.courses.contracts.kernel.fixtures`, with the SPDX header. It holds:
   - Two private top-level constants, `UUID_VERSION_7 = 7` and `IETF_VARIANT = 2`. They are private because after this
     task the helpers are their only readers. This is the one declaration that IN-08 asks for.
   - A public `UUID.shouldBeUuidV7()` (returns `Unit`) that asserts with kotest `shouldBe` that `version()` is
     `UUID_VERSION_7` and `variant()` is `IETF_VARIANT`.
   - A public `String.shouldBeUuidV7()` (returns `Unit`) that parses the text with `UUID.fromString`, applies the
     UUID assertion, and asserts that the parsed UUID's `toString()` equals the text. This is the canonical lower-case
     check that the two service helpers make today. Keep it.

   KDoc both functions, because detekt requires it in `testFixtures`. Say that version 7 is the RFC 9562 time-ordered
   layout, that variant 2 is how `java.util.UUID.variant()` reports the IETF (RFC 9562) variant, and that this is the
   one definition of "a UUIDv7" for the kernel and service tests, so a change to the rule is one edit.
2. In `backend/contracts/kernel/build.gradle.kts`, add `testFixturesImplementation(libs.kotest.assertions.core)` with
   a one-line comment modelled on the command service's `shouldHaveAppended` comment, for example "`shouldBeUuidV7` is
   an assertion that the tests of the kernel and of the services share, so it lives in the fixtures". Use
   `implementation`, not `api`, because the helper signatures expose only JDK types.
3. In `backend/command-service/build.gradle.kts`, next to the existing
   `testImplementation(testFixtures(project(":contracts-kernel")))`, add
   `componentTestImplementation(testFixtures(project(":contracts-kernel")))` and
   `integrationTestImplementation(testFixtures(project(":contracts-kernel")))`. Put one comment above the three lines
   saying that the kernel fixtures carry the shared UUIDv7 assertion that all three suites use. Each suite uses the
   dependency, so D-21 (no unused suite dependency) holds.
4. Migrate the kernel tests. Add the import `io.github.aanbrn.courses.contracts.kernel.fixtures.shouldBeUuidV7` to
   each file below, and replace each pair of version and variant assertion lines with one helper call:
   - `UuidV7Bits.kt`: delete the two internal constants. The file header comment does not name them, so leave it as
     it is.
   - `Version7UuidGeneratorTest.kt`: both pairs (about lines 29-30 and 80-81) become `uuid.shouldBeUuidV7()`.
   - `IdempotencyKeyTest.kt`: the pair in the random-key test becomes `it.value.shouldBeUuidV7()`.
   - `TypeIdPropertyTest.kt`: the version-only assertion in `a generated course id is a UUIDv7` becomes
     `CourseId.random().uuid.shouldBeUuidV7()`, and the pair in the fixed-ids test becomes `uuid.shouldBeUuidV7()`.
     Delete the two companion constants that shadowed the internal ones.
   - `TypedIdTest.kt`: the literal-7 version assertion in `a random ID is a version 7 UUID` becomes
     `CourseId.random().uuid.shouldBeUuidV7()`.

   The two version-only assertions now also check the variant. Both IDs come from the UUIDv7 generator, so this makes
   them stricter and must still pass.
5. Migrate the command-service tests:
   - `UuidGeneratorIdentifierFactoryTest.kt`: the body of
     `an identifier is the canonical lower-case text of a UUIDv7 with the IETF variant` becomes
     `factory.generateIdentifier().shouldBeUuidV7()`. Delete the two companion constants.
   - `CommandServiceComponentTest.kt` and `CommandServiceIntegrationTest.kt`: delete the private `String.shouldBeUuidV7`
     helper and the two companion constants, and import the fixture function. The call sites stay as they are.
6. In every file you changed, delete each import that is no longer used. In the two service suite files, the JDK UUID
   import becomes unused. Qodana flags unused imports, and the compiler does not. Do not rename any test and do not
   change any `@Tag`. Then run `mise x -- ./gradlew spotlessApply --console=plain`.
7. Commit only these files with the subject
   `fix(03): IN-08 share the UUIDv7 assertion through the kernel test fixtures`, ending the message with the session's
   attribution trailer.
  </action>
  <verify>
    <automated>mise x -- ./gradlew spotlessCheck :contracts-kernel:check :serialization-jackson:check :command-service:check :tooling:architecture:check --console=plain</automated>
  </verify>
  <acceptance_criteria>
    - `grep -rh --include='*.kt' --exclude-dir=build 'const val UUID_VERSION_7' backend | wc -l` prints 1 [HEAD=5 EXPECT==1 @4386f81]
    - `grep -rh --include='*.kt' --exclude-dir=build 'const val IETF_VARIANT' backend | wc -l` prints 1 [HEAD=5 EXPECT==1 @4386f81]
    - `grep -rl --include='*.kt' --exclude-dir=build -e UUID_VERSION_7 -e IETF_VARIANT backend | wc -l` prints 1, the fixture file [HEAD=7 EXPECT==1 @4386f81]
    - `grep -rn --include='*.kt' --exclude-dir=build -e '\.version() shouldBe' -e '\.variant() shouldBe' backend | grep -v '/src/testFixtures/' | wc -l` prints 0 [HEAD=16 EXPECT==0 @4386f81]
    - `grep -rh --include='*.kt' --exclude-dir=build 'fun String.shouldBeUuidV7' backend | wc -l` prints 1 [HEAD=2 EXPECT==1 @4386f81]
    - `grep -c -e 'fun String.shouldBeUuidV7' -e 'fun UUID.shouldBeUuidV7' backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/UuidV7Assertions.kt` [HEAD=error:2 EXPECT==2 @4386f81]
    - `grep -c 'testFixturesImplementation(libs.kotest.assertions.core)' backend/contracts/kernel/build.gradle.kts` [HEAD=0 EXPECT==1 @4386f81]
    - `grep -c 'componentTestImplementation(testFixtures(project(":contracts-kernel")))' backend/command-service/build.gradle.kts` [HEAD=0 EXPECT==1 @4386f81]
    - `grep -c 'integrationTestImplementation(testFixtures(project(":contracts-kernel")))' backend/command-service/build.gradle.kts` [HEAD=0 EXPECT==1 @4386f81]
    - `grep -c '^import java.util.UUID$' backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt` [HEAD=1 EXPECT==0 @4386f81]
    - `grep -c '^import java.util.UUID$' backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt` [HEAD=1 EXPECT==0 @4386f81]
    - `git diff --exit-code 4386f81 -- docs/catalogues` exits 0 (no tagged test renamed or moved)
  </acceptance_criteria>
  <done>The fixture defines the rule once, and every kernel and command-service test asserts UUIDv7 through it. The
  unit, component and integration suites of the kernel, `serialization-jackson` and the command service pass. So do
  detekt on every compilation, spotlessCheck and the architecture tests with the catalogue drift check. The commit
  `fix(03): IN-08 ...` holds exactly these files.</done>
</task>

<task type="auto">
  <name>Task 2 (IN-07): make the KDoc of the Both recorder match its memory-first order and give the reason</name>
  <files>backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt</files>
  <read_first>
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt (the `Recording` test configuration and the private class `Both`, about lines 330-358 at 4386f81)
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt (`finish`, about lines 328-352: one try/catch around the whole recorder call)
    - backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt (`record`: queues the event for a worker; documented as never throwing)
  </read_first>
  <action>
Keep the code of `Both.record` exactly as it is: memory first, journal second. Replace only the one-line KDoc above
`private class Both`. The old KDoc gives the reverse order. The new KDoc must:

- State the real order with the phrase "to memory first" and name the journal publisher as second, keeping
  "and closes what it wraps".
- Say why memory goes first, in two or three sentences grounded in the files above. The engine's `DecisionDraft.finish`
  catches a recorder failure only around the whole call. So if the publisher went first and ever failed, the test would
  lose its copy, even though the publisher is built never to throw. Memory first also collects every record before its
  journal event can be queued for publication.

Keep each line of the KDoc within 120 characters, and let `mise x -- ./gradlew spotlessApply --console=plain` rewrap it.
Commit only this file with the subject
`fix(03): IN-07 state the memory-first order of the Both recorder in its KDoc`, ending the message with the session's
attribution trailer.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:compileIntegrationTestKotlin :command-service:detektIntegrationTest spotlessCheck --console=plain</automated>
  </verify>
  <acceptance_criteria>
    - `grep -c 'journal publisher first' backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt` [HEAD=1 EXPECT==0 @4386f81]
    - `grep -c 'to memory first' backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt` [HEAD=0 EXPECT==1 @4386f81]
    - `awk '/memory\.record\(record\)/{m=NR} /journal\.record\(record\)/{j=NR} END{print ((m && j && m < j) ? 1 : 0)}' backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt` prints 1 [HEAD=1 EXPECT==1 @4386f81 GUARD MUTATION: swapping the two record calls in Both.record instead of fixing the KDoc]
    - `git show --stat --format= "$(git log -1 --format=%H --grep='^fix(03): IN-07 ' 4386f81..HEAD)"` lists only CommandServiceIntegrationTest.kt
  </acceptance_criteria>
  <done>The KDoc and the code agree on memory first, journal second, and the KDoc gives the reason. The integration
  test sources compile and pass detekt and spotlessCheck. The commit `fix(03): IN-07 ...` holds only this file.</done>
</task>

<task type="auto">
  <name>Task 3 (IN-09): bound the actuator requests on one closed client and fail explicitly on a duplicate decision record</name>
  <files>backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt</files>
  <read_first>
    - backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt (the health test about lines 230-238, `get` about 251-258, `awaitRecordOf` about 260-275, the companion object; Task 1 already removed the UUIDv7 helper)
    - backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/CommandServiceIntegrationTest.kt (`decisionEventsOf`: the captured-var Awaitility pattern; companion `TIMEOUT: Duration` pattern)
  </read_first>
  <action>
Two reliability fixes in the component test. Do not rename any test.

1. HTTP client and timeout. The health test is the only caller of `get`. Replace the helper, which today builds a new
   unclosed client for each request and sets no timeout, with a private extension `HttpClient.get(path: String):
   HttpResponse<String>`. It builds the request with `HttpRequest.newBuilder(URI.create(...)).timeout(HTTP_TIMEOUT)
   .GET().build()` against the same `local.server.port` address. In the health test, open one client with
   `HttpClient.newHttpClient().use { http -> ... }` and send all four requests through `http.get(...)`. `use` closes
   the client, and with it its selector thread, when the test ends.

   Add `private val HTTP_TIMEOUT: Duration = Duration.ofSeconds(10)` to the companion object, following the
   integration test's `TIMEOUT` pattern, and import `java.time.Duration`. A hung actuator endpoint then fails the test
   with `HttpTimeoutException` after 10 seconds.

   Why a client for each test and not one for the class: it is shared by every request that exists today. A
   class-wide client would need an `@AfterAll` on a non-private companion object to be closed, which changes the
   structure of the test class for no gain. Record this choice in the SUMMARY.
2. Duplicate records in `awaitRecordOf`. Collect every matching record inside the Awaitility loop, in a captured
   `var matches = emptyList<DecisionRecorded>()` that each poll reassigns. A record matches when one of its appended
   events carries the student tag, which is the current predicate. Use `matches.isNotEmpty()` as the condition. This
   replaces the selection that returns null when two records match. After the await, call
   `check(matches.size <= 1) { "Duplicate decision records for the registration of $student: ${matches.map { it.commandId }}" }`
   and return `matches.single()`. Update the KDoc of `awaitRecordOf` to say that it fails with that message, naming
   the command IDs, when more than one record mentions the student.

Run `mise x -- ./gradlew spotlessApply --console=plain`, then commit only this file with the subject
`fix(03): IN-09 bound the actuator requests and report duplicate decision records`, ending the message with the
session's attribution trailer.
  </action>
  <verify>
    <automated>mise x -- ./gradlew :command-service:componentTest :command-service:detektComponentTest spotlessCheck --console=plain</automated>
  </verify>
  <acceptance_criteria>
    - `grep -c 'singleOrNull' backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt` [HEAD=1 EXPECT==0 @4386f81]
    - `grep -c 'Duplicate decision records' backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt` [HEAD=0 EXPECT==1 @4386f81]
    - `grep -c '\.timeout(HTTP_TIMEOUT)' backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt` [HEAD=0 EXPECT==1 @4386f81]
    - `grep -c 'HttpClient.newHttpClient().use' backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt` [HEAD=0 EXPECT==1 @4386f81]
    - `grep -c 'newHttpClient' backend/command-service/src/componentTest/kotlin/io/github/aanbrn/courses/command/CommandServiceComponentTest.kt` [HEAD=1 EXPECT==1 @4386f81 GUARD MUTATION: creating a client inside the request helper again besides the one opened by use]
    - `git show --stat --format= "$(git log -1 --format=%H --grep='^fix(03): IN-09 ' 4386f81..HEAD)"` lists only CommandServiceComponentTest.kt
  </acceptance_criteria>
  <done>The actuator requests share one client that `use` closes and each has a 10-second timeout. `awaitRecordOf`
  fails with an explicit duplicate message. The component suite, its detekt task and spotlessCheck pass. The commit
  `fix(03): IN-09 ...` holds only this file.</done>
</task>

</tasks>

<threat_model>
## Trust Boundaries

| Boundary | Description |
|----------|-------------|
| Test JVM -> service under test (HTTP, actuator) | The component suite calls the actuator endpoints of the application it started; a stalled endpoint stalls the test JVM |
| Shared test fixture -> consuming suites | One assertion in the kernel `testFixtures` decides for three modules' suites what a valid UUIDv7 is |

## STRIDE Threat Register

ASVS level 1, block on high. Quick-task IDs use the `T-pzs-NN` namespace. All changes are test code. No production
path, secret or network exposure changes.

| Threat ID | Category | Component | Severity | Disposition | Mitigation Plan |
|-----------|----------|-----------|----------|-------------|-----------------|
| T-pzs-01 | Denial of Service | `CommandServiceComponentTest` actuator requests | low | mitigate | Task 3: a 10-second request timeout (`HTTP_TIMEOUT`) on every request, and one client closed by `use`, so a hung endpoint fails in seconds and no selector thread leaks per request |
| T-pzs-02 | Repudiation | `awaitRecordOf` hides duplicated decision records behind a timeout | low | mitigate | Task 3: an explicit `check` that names the command IDs of every duplicate record |
| T-pzs-03 | Tampering | Consolidated UUIDv7 assertion weaker than the copies it replaces | medium | mitigate | Task 1: the fixture keeps version, variant and the canonical-text check, and the gates require zero remaining local version/variant assertions; the two version-only kernel tests become stricter, not weaker |
| T-pzs-04 | Tampering | Documentation that contradicts the code (`Both` KDoc) misleads debugging of record ordering | low | mitigate | Task 2: KDoc states the real order and its reason; an order guard (awk gate) fails if the code is swapped instead |
| T-pzs-SC | Tampering | npm/pip/cargo installs | low | accept | No package-manager install and no new library: `kotest-assertions-core` is already in the catalog and used by the command-service fixtures; the only new edges are project dependencies between existing modules |
</threat_model>

<verification>
After all three tasks, run the project gate exactly as configured (`workflow.test_command`, about 15 to 45 minutes;
`test_gate_timeout` is 2700 s):

`mise x -- ./gradlew build -x :build-logic:functionalTest :command-service:integrationTest --rerun --console=plain && scripts/qodana.sh`

It must pass with zero Qodana findings and no new suppression or baseline. Then run the CI lint steps locally on the
tracked files: `mise x -- editorconfig-checker`, `mise x -- reuse lint` and
`git ls-files -z | xargs -0 -r mise x -- typos --isolated --config _typos.toml --force-exclude`.

Then confirm with `git log --oneline 4386f81..HEAD` that there are exactly three commits, with the subjects
`fix(03): IN-08 ...`, `fix(03): IN-07 ...` and `fix(03): IN-09 ...`. Confirm with `git diff --exit-code 4386f81 --
docs/catalogues` that the catalogues did not change.

Record in the SUMMARY: the gate outcome (including `> Task :command-service:integrationTest` executed), the Qodana
result line, the final gate values of the acceptance criteria, and the Task 3 client-scope choice.
</verification>

<success_criteria>
- IN-07: the `Both` KDoc and the code agree on memory first, journal second, and the reason is stated.
- IN-08: the UUIDv7 rule and its constants are defined once, in the kernel `testFixtures`, and every kernel and
  command-service test uses that definition.
- IN-09: the actuator requests share one closed client and each has a 10-second timeout, and a duplicate decision
  record fails with an explicit message.
- The full gate is green: all suites, detekt, spotless, architecture tests with no catalogue drift, and Qodana with zero
  findings. No suppression, baseline or new library was added. There are three commits, one for each finding, each
  naming its ledger ID.
</success_criteria>

<output>
Create `.planning/quick/261130-pzs-close-phase-03-code-review-findings-in-0/261130-pzs-SUMMARY.md` when done
</output>
