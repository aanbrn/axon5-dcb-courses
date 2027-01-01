---
last_mapped_commit: 941832b53cfbe23a80e6d06c96f446352e1c609a
last_mapped_at: 2026-12-06
---
# Coding Conventions

**Analysis Date:** 2026-12-06

Most conventions below are enforced by a check (Kotlin compiler, Spotless, detekt, Dokka, Konsist, a governance task or
Qodana) or fixed by an ADR, and a few are rules of practice that no check reads. The evidence follows each bullet, and
the checks that enforce a rule are named where they exist.

## Naming Patterns

**Files:**
- Name a Kotlin file after its main declaration in PascalCase
  (`backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Capacity.kt`). A file that groups
  related messages of one entity takes a plural name (`backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt`,
  `StudentEvents.kt`).
- Put one command slice in one file `<Command>Slice.kt` under `command/slice/<lowercasecommand>/` (ADR-0026). The slices
  are `slice/createcourse/CreateCourseSlice.kt`, `slice/registerstudent/RegisterStudentSlice.kt`,
  `slice/subscribestudent/SubscribeStudentSlice.kt` and `slice/unsubscribestudent/UnsubscribeStudentSlice.kt` under
  `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/`.
- Put a command, its sealed result and its `<Name>Rejection` table in one file named after the command
  (`backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt`).
- Give a test class the suffix of its suite and no other suite suffix: `*Test` in `src/test`, `*ComponentTest` in
  `src/componentTest`, `*IntegrationTest` in `src/integrationTest`, `*ArchitectureTest` in `src/architectureTest`,
  `*FunctionalTest` in `build-logic/src/functionalTest`
  (`tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt`,
  suffix map in `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt`).
- Name golden event files `golden/events/<EventName>-v<version>.json`, one per event version
  (`backend/serialization-jackson/src/test/resources/golden/events/`, enforced by
  `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/GoldenFileArchitectureTest.kt`).
- Name an Event Modeling page after the kebab-case of its command class: `docs/event-model/<kebab>.md` with
  `<kebab>.mmd`, `<kebab>-light.svg` and `<kebab>-dark.svg` (`EventModelPageArchitectureTest.kt`).
- Name shell tests `test-<script>.sh` next to the script (`scripts/governance/test-check-pr.sh`). CI runs every
  tracked `scripts/test-*.sh` and `scripts/*/test-*.sh` (`.github/workflows/ci.yml`).

**Packages:**
- Use the root package `io.github.aanbrn.courses.<module>`: `contracts.kernel`, `contracts.commands`,
  `contracts.events`, `command`, `serialization`, `testsupport`, `backendrules`, `catalogues`, `coderules`, `doctor`,
  `buildlogic`.
- Put test fixtures in a `fixtures` sub-package
  (`backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/`). Coverage excludes
  `*.fixtures.*` by that name (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt`).
- Name command-service packages by role: `slice.<command>` for business rules, the root `slice` package for helpers
  shared by every slice (`slice/EventNames.kt`), and `capture`, `idempotency` and `retry` for cross-cutting mechanisms
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/`).
- Put diagnostics events in the `diagnostics` sub-package of the events module
  (`backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt`).
- Use flat Gradle project names (ADR-0009), such as `:contracts-kernel`, `:command-service` and `:code-rules`, mapped to
  nested directories in `settings.gradle.kts`.

**Functions:**
- Use camelCase in production code. Prose names are for tests (TEST-15, `ProductionFunctionNamingArchitectureTest`).
  The check fails on a function with a backticked name in a `.kt` file of the `main` source set of any module
  (`tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/ProductionFunctionNamingArchitectureTest.kt`).
- Name `@EventSourcingHandler` methods `on(event: X)`. When the handler needs no field of the event, declare it without
  a parameter and name the type in the annotation:
  `@EventSourcingHandler(payloadType = StudentRegistered::class) fun onStudentRegistered()` (`SubscribeStudentSlice.kt`,
  `RegisterStudentSlice.kt`).
- Name the companion `@EventCriteriaBuilder` method `criteria(id)`. Annotate it `@JvmStatic` (ADR-0026).
- Name a command handler method `handle(command, decision, appender)` in a `@Component` class `<Command>Handler`.
- Name a test-fixture factory `create(...)` and give optional collaborators default arguments
  (`CommandServiceFixture.create(recorder = ...)`).

**Variables:**
- Use camelCase for locals and properties. Expose the mutable state of a decision model as `var x: T = ... private set`
  (`SubscriptionDecision` in `SubscribeStudentSlice.kt`).
- Write constants in `UPPER_SNAKE_CASE`, either `const val` at top level (`MAX_COURSES_PER_STUDENT` in
  `SubscribeStudentSlice.kt`) or in a `private companion object` (`ConflictRetryProperties.DEFAULT_BASE_MILLIS`), or
  an `internal` one when a test fixture derives a value from the constant (`CommandServiceConfigurationEnhancer.kt`).
  Hold a `Regex` in a private top-level `val` in UPPER_SNAKE_CASE (`REJECTION_CODE_FORMAT` in `Rejection.kt`,
  `WHITESPACE_RUN` in `CourseName.kt`).
- Name a logger `LOGGER` and keep it in a `private companion object` (see Logging).

**Types:**
- Give every command result a sealed interface `<Name>Result` with exactly one success `data object` and one
  `data class Rejected(override val code: RejectionCode) : <Name>Result, Rejection`. Annotate the interface
  `@JsonTypeInfo(use = JsonTypeInfo.Id.SIMPLE_NAME, property = "@type")`. Every `@Command` implements
  `StateChangingCommand<Result>`. The rejection-code table `object <Name>Rejection` lives in the file of its command
  (`backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/CommandContractArchitectureTest.kt`).
- Write rejection codes as unique, lower-case kebab-case strings (`RejectionCode("course-full")`). A released code never
  changes meaning. Comment every code with the requirement it implements (`/** Every seat of the course is taken (SUBS-05). */`)
  (`CatalogueArchitectureTest.kt`).
- Declare entity IDs as `@JvmInline value class <Entity>Id(override val uuid: UUID) : TypedId`. Its `toString()` is the
  canonical TypeID, and its companion extends `TypedIdCompanion<…>(PREFIX, ::<Entity>Id)` and exposes `const val PREFIX`
  (ADR-0007, `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Ids.kt`).
- Make a domain value type valid by construction: a `@JvmInline value class` (`Capacity`) or a regular class
  (`RejectionCode`) with `require(...)` in `init`, plus a factory `of(text)` when caller text needs
  normalising first (`CourseName.of`, `StudentName.of`).
- Use a plain `data class` for a composite decision key, never a value class (`SubscriptionKey` in
  `SubscribeStudentSlice.kt`, `NewCourseKey` in `CreateCourseSlice.kt`, `EnrolmentKey` in `UnsubscribeStudentSlice.kt`).
- Put registries of string constants in an `object` of `const val` (`Tags`, `MetadataKeys`, `MessageNamespace` in
  `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/`). Never write a tag key, a
  metadata key or a namespace as a string literal elsewhere.
- Use a `fun interface` for a single-method extension point (`DecisionRecorder` in
  `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecorder.kt`).
- Give an infrastructure component its own type instead of registering a JDK type, so no component lookup finds it by
  accident (`internal class ConflictRetryExecutor : AutoCloseable` in `CommandServiceConfigurationEnhancer.kt`).

## Code Style

**Formatting:**
- Format Kotlin and `*.kts` with ktfmt (catalog key `ktfmt`) in kotlinlang style through Spotless: 4-space indent,
  120-column limit. ktlint is not used (`build-logic/src/main/kotlin/courses.formatting.gradle.kts`, `.editorconfig`).
- Start every Kotlin file with `// SPDX-License-Identifier: MIT`. Spotless adds it from
  `config/spotless/license-header.txt`. Shell scripts carry `# SPDX-License-Identifier: MIT` on line 2, under the
  shebang (`config/spotless/license-header-shell.txt`).
- REUSE reads any SPDX tag text as a tag. SPDX text in a string literal, or in prose outside the paths that `REUSE.toml`
  overrides (`.planning/**` and `.claude/CLAUDE.md`), sits between `REUSE-IgnoreStart` and `REUSE-IgnoreEnd` comments,
  never rewritten and never overridden by a new path entry, so the source keeps its own authoritative header
  (`build-logic/src/main/kotlin/courses.formatting.gradle.kts`, `REUSE.toml`).
- Spotless also formats JSON, JSON5, YAML and Markdown with Prettier (`.prettierrc.yaml`: `tabWidth: 2`,
  `proseWrap: preserve`), TOML with taplo (`.taplo.toml`) and shell with shfmt (2-space indent). Plain text files get
  whitespace and final-newline checks only.
- Use one line width for every formatter, as the Maximum line width row of the Key Decisions decides: `maxLineWidth`
  (120) in `build-logic/src/main/kotlin/courses.formatting.gradle.kts`. detekt `MaxLineLength` (140,
  `config/detekt/detekt.yml`) is only a backstop.
- Fix formatting with `mise x -- ./gradlew spotlessApply --console=plain`. `spotlessCheck` gates every change. The
  `lefthook.yml` pre-commit hook formats staged files (`scripts/format-staged.sh`) and runs the other checks that it
  lists on them. Never skip the hook with `--no-verify`.
- Use trailing commas in multi-line argument and parameter lists. ktfmt keeps them, and the sources use them throughout.

**Linting and compiler:**
- Compile with `allWarningsAsErrors`, `-Xjsr305=strict` and `-Xjspecify-annotations=strict`, on the JDK that
  `.java-version` names (`build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts`). build-logic also compiles
  with `allWarningsAsErrors` (`build-logic/build.gradle.kts`).
- detekt (catalog key `detekt`) runs with the rule set of ADR-0035 in `config/detekt/detekt.yml`, type-resolved on every
  compilation (`detektMain`, `detektTest`, `detektTestFixtures`, `detektComponentTest`, `detektIntegrationTest`,
  `detektArchitectureTest`, `detektFunctionalTest`).
- Dokka runs as part of `check` and fails on warnings (`dokka { dokkaPublications.html { failOnWarning.set(true) } }`),
  so broken KDoc links fail the build (`courses.kotlin-jvm.gradle.kts`).
- Qodana must report zero problems (`qodana.yaml`, `scripts/qodana.sh`, ADR-0018). It analyses the committed HEAD.
- Fix a finding instead of silencing it: the suppression rule of ADR-0035.
- An existing `@Suppress` carries a `//` reason on the same line or the line directly above
  (`tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/SuppressReasonArchitectureTest.kt`):
  ```kotlin
  @Suppress("TooGenericExceptionCaught") // A failed append must never end the worker, whatever the cause is.
  ```
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt`)
- No source or script suppresses a Kotlin compiler diagnostic (`CompilerSuppressionArchitectureTest.kt`), and no
  build-logic source suppresses a detekt rule (`BuildLogicDetektSuppressionArchitectureTest.kt`). The only allowed
  suppression in Gradle scripts is `@Suppress("UnstableApiUsage")` on incubating Gradle APIs, with a comment that
  explains why: the JVM Test Suites (`courses.test-suites.gradle.kts`) and the repositories block
  (`courses.settings.settings.gradle.kts`).
- A detekt suppression that no longer silences a finding fails `checkStaleSuppressions`
  (`courses.detekt.gradle.kts`, `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/detekt/StaleSuppressionCheck.kt`).
- Never use `!!`. Use `checkNotNull(x) { "message" }` or `requireNotNull(...)` with a message instead. No production
  source contains `!!`.

## Import Organization

**Order:**
- Write one block of explicit imports, sorted lexicographically as ktfmt writes it (`io.github...`, `io.kotest...`,
  `java...`, `kotlin...`, `kotlinx...`, `org...`). Never use wildcard imports. Unused imports fail the build through
  `allWarningsAsErrors` and detekt.
- Resolve a name clash with an import alias: `import org.axonframework.messaging.eventstreaming.Tag as AxonTag` next to
  JUnit's `Tag`
  (`backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt`).

**Module boundaries (enforced by Konsist):**
- Contracts carry framework annotations as metadata only (ADR-0038,
  `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/ContractsArchitectureTest.kt`).
- A slice imports nothing from another slice and nothing from the cross-cutting packages `capture`, `retry` and
  `idempotency`. The root `slice` package (`EventNames.kt`) is open to every slice. A handler injects only its own
  slice's decision model. The command service imports no tooling package, and the contracts import nothing from the
  command service
  (`backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/SliceArchitectureTest.kt`).
- Production messages live in the contracts module of their kind: commands in `:contracts-commands`, events in
  `:contracts-events` (`MessageArchitectureTest.kt`).
- Keep a dependency that only the runtime needs off the compile classpath of the suites with
  `compileOnly(project(...))` plus `runtimeOnly(project(...))`, and comment the reason
  (`backend/command-service/build.gradle.kts`, `backend/catalogues/build.gradle.kts`).

**Path Aliases:**
- Not applicable (Kotlin/JVM). Take every dependency version from `gradle/libs.versions.toml`. The `:platform` module
  aligns every `implementation` configuration. The JDK version lives only in `.java-version`, Node.js in `.nvmrc`
  (`courses.kotlin-jvm.gradle.kts`, `build-logic/src/main/kotlin/courses.formatting.gradle.kts`).
- A version held back for an upstream defect carries an `UPSTREAM:` comment in the catalog and a Renovate rule that
  skips the broken version. ADR-0027 records a past case.

## Domain and Messaging Patterns

- Every `@Event`, `@Command` and `@Query` declares its namespace, name and version explicitly (ADR-0042,
  `MessageArchitectureTest.kt`):
  ```kotlin
  @Event(namespace = MessageNamespace.COURSES, name = "StudentSubscribed", version = "1")
  data class StudentSubscribed(
      @EventTag(key = Tags.COURSE) val courseId: CourseId,
      @EventTag(key = Tags.STUDENT) val studentId: StudentId,
  )
  ```
- Every `@EventTag` key references the `Tags` registry. Only diagnostics events carry `Tags.DECISION`, and they carry no
  other tag (`DiagnosticsIsolationArchitectureTest.kt`). Every value class in the type of a tagged property declares its
  own `toString()` (`EventTagValueArchitectureTest.kt`).
- Give event properties permissive types only: IDs, `String`, `Int`, `Long`, `Boolean`, their collections and nullable
  forms, and classes of the events module. Never use the validating kernel types (`CourseName`, `Capacity`) in an event,
  so old facts still read after a rule tightens (`EventsPackageArchitectureTest.kt`). Commands carry the validating
  types; the handler unwraps them when it builds the event (`StudentRegistered(command.studentId, command.name.value)`).
- List every event class in `EventCatalogue`
  (`backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/EventCatalogue.kt`) and add a
  golden JSON file for each version (ADR-0023, `GoldenFileArchitectureTest.kt`).
- Restrict criteria types with `eventName<T>()`, which reads the `@Event` annotation, and never with a string literal
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/EventNames.kt`).
- Each slice holds exactly one decision model, the `@EventSourced` class of ADR-0026 (`SliceArchitectureTest.kt`), with
  its companion `@EventCriteriaBuilder` method as the whole boundary and a `@ForcedEntityCreator` constructor as its only
  creator. Choose the id type and the creator by the key:
  - **Composite key** (create-course, subscribe, unsubscribe): `@EventSourced(idType = <Key>::class)`, a
    `<Key>Resolver : EntityIdResolver<Key>` in the same file, and `@InjectEntity(idResolver = <Key>Resolver::class)` on
    the handler parameter. Take the key in the creator, `@ForcedEntityCreator constructor(@InjectEntityId private val
    key: <Key>)`, only when the folds need it to tell facts apart (`CourseCreationDecision` in `CreateCourseSlice.kt`,
    `SubscriptionDecision` in `SubscribeStudentSlice.kt`); otherwise use a no-argument creator
    (`EnrolmentDecision` in `UnsubscribeStudentSlice.kt`).
  - **Single TypeID key** (register-student): `@EventSourced(idType = UUID::class)`, a no-argument
    `@ForcedEntityCreator constructor()`, the command's `@TargetEntityId`, and a plain `@InjectEntity` parameter. The
    criteria builder still takes the value class (`criteria(studentId: StudentId)`) (`RegisterStudentSlice.kt`).
  Mark the decision classes as ADR-0026 says (UP-0014) and, for an id type of `UUID`, with the marker of UP-0005
  (ADR-0056), as those files do.
- Write a handler as a single expression over the decision model: a `when` for several rules, an `if`/`else` for one.
  Check the rules in the declared order of the `<Name>Rejection` object, so the first broken rule wins and a repeated
  command gets the same code:
  ```kotlin
  @CommandHandler
  fun handle(
      command: CreateCourse,
      @InjectEntity(idResolver = NewCourseKeyResolver::class) decision: CourseCreationDecision,
      appender: EventAppender,
  ): CreateCourseResult =
      when {
          decision.courseExists -> CreateCourseResult.Rejected(CreateCourseRejection.COURSE_ALREADY_EXISTS)
          decision.nameTaken -> CreateCourseResult.Rejected(CreateCourseRejection.COURSE_NAME_TAKEN)
          else -> {
              appender.append(CourseCreated(...))
              CreateCourseResult.Created
          }
      }
  ```
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/createcourse/CreateCourseSlice.kt`)
- Keep only the business rule in a slice (ADR-0026). Interceptors and decorators that
  `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`
  registers apply tagging, idempotency, decision capture, decision references and conflict retry (ADR-0020, ADR-0021,
  ADR-0024). When you add a slice, register it in Spring through its stereotypes (`@EventSourced`, `@Component`) and in
  `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt`.
  `CommandServiceComponentTest` proves that both paths agree.
- Generate UUIDs only through the kernel `UuidGenerator` (UUIDv7). `UuidGeneratorIdentifierFactory` is the only
  `IdentifierFactory` subclass (ADR-0025, `IdentifierArchitectureTest.kt`).
- Decorate Axon registries instead of replacing them (`registry.registerDecorator(CommandBus::class.java, ORDER) { config, _, bus -> ... }`),
  so Axon's own interceptors and providers stay in place, and give each decoration order a named constant
  (`CommandServiceConfigurationEnhancer.kt`). Register a component that owns threads with an `onShutdown(Phase...)`
  handler that closes it (`ConflictRetryExecutor`).
- Bind service settings to a `@ConfigurationProperties` data class with defaults, validated in `init` so a bad value
  stops startup. Write the defaults out in `application.yml` as documentation
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryProperties.kt`,
  `backend/command-service/src/main/resources/application.yml`).
- Declare Spring Boot applications `@SpringBootApplication(proxyBeanMethods = false)` and configuration classes with
  `proxyBeanMethods = false`. The Kotlin Spring plugin is not used
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt`).

## Error Handling

**Patterns:**
- Validate input in value-type constructors with `require(...)` in `init`, so an invalid value cannot exist and
  decisions check business rules only (ADR-0022):
  ```kotlin
  init {
      require(value in MIN..MAX) { "A capacity must be between $MIN and $MAX" }
  }
  ```
  (`backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Capacity.kt`)
- Return business rejections as typed `Rejected(code)` results, never as exceptions (`StateChangingCommand.kt`,
  `Rejection.kt`).
- Report that conflict retries ran out as the typed, causeless `CommandOverloadedException`, which carries
  `CommandOverloaded(attempts)` details with code `command-overloaded`. Keep it apart from rejection codes, and never
  make it an `AxonNonTransientException` (ADR-0024,
  `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt`,
  `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CommandOverloaded.kt`).
- Retry only the failure that is meant to be retried: classify by walking the cause chain
  (`generateSequence(failure) { it.cause }.any { it is AppendEventsTransactionRejectedException }`), and pass every
  other failure to the caller unchanged
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`).
- In asynchronous code, compose `CompletableFuture`s and unwrap `CompletionException` with `FutureUtils.unwrap`. Wrap
  a delegate call in `FutureUtils.runFailing { ... }` so a thrown failure counts as a returned one (`ConflictRetry.kt`).
  Never drop a scheduled task that completes a caller's future: an executor that owns such tasks lets them run after
  `shutdown()` and waits a bounded time (`ConflictRetryExecutor.close()` in `CommandServiceConfigurationEnhancer.kt`).
- On `InterruptedException`, finish the cleanup, log, and restore the flag with `Thread.currentThread().interrupt()`
  (`ConflictRetryExecutor.close()`, `inParallel` in
  `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/InParallel.kt`).
- Use `check(...)`/`checkNotNull(...)` for broken internal invariants and `error("...")` for impossible states, with a
  message that names the offending value
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt`,
  `EventNames.kt`).
- Throw the framework's own exception when a framework contract is broken (`EntityIdResolutionException` in an
  `EntityIdResolver`, `CreateCourseSlice.kt`, `SubscribeStudentSlice.kt`). In Gradle tasks, throw `GradleException`
  with a message that lists every problem and names the offending file and how to fix it (the command to run, the
  policy to update, the label to request), and write the same list to the task's report file first
  (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/licences/NoticeCheck.kt`,
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt`,
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/JavaVersionFile.kt`, which names `.java-version` when
  the file is empty or not numeric). `reportProblems` does both (`ProblemReport.kt` in the root package of build-logic),
  and `requiredFile` and `parseJson` name an input file that is missing or is not valid JSON (`InputFiles.kt` beside it).
- Catch broad exceptions only where a worker must survive, and say why in the `@Suppress` reason
  (`DecisionRecordPublisher.kt`). Fail fast at startup when a required component is missing (the `DecisionRecorder`: the
  capture decorator in `CommandServiceConfigurationEnhancer.kt` looks it up when the storage engine is built, which the
  command service does at start).

## Logging

**Framework:** The JDK platform logger, `System.Logger`. No SLF4J or kotlin-logging API is used in sources. Logback is
added only as a `runtimeOnly` dependency of the test suites (`backend/command-service/build.gradle.kts`), with `WARN` as
the root level (`backend/command-service/src/componentTest/resources/logback-test.xml`,
`backend/command-service/src/integrationTest/resources/logback-test.xml`).

**Patterns:**
- Declare one logger per class in a private companion object:
  ```kotlin
  private companion object {
      private val LOGGER: System.Logger = System.getLogger(ConflictRetryingCommandBus::class.java.name)
  }
  ```
  (`ConflictRetry.kt`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`,
  `DecisionRecordPublisher.kt`, `CommandServiceConfigurationEnhancer.kt`)
- Log only operational anomalies, at `WARNING` (retries ran out, records dropped, scheduled retries dropped on an
  interrupted shutdown) or `ERROR` (the recorder failed). Pass the exception as the last argument. Never log normal
  command flow. Decision outcomes are observed through decision records that are published as diagnostics events
  (ADR-0020, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/`).
- Log the store's own exception inside the service and send the caller a causeless typed error, so no Axon Server text
  crosses the hop (`ConflictRetry.kt`, `UPSTREAM: UP-0003`).
- In Gradle tasks, use the task `logger` (`UpstreamRecordCheck.kt`). In the CLI tool, print with `println`
  (`tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt`).

## Comments

**When to Comment:**
- Explain why, and cite the decision or requirement ID behind the code (`D-16`, `SUBS-03`, `ADR-0026`, `INFRA-09`), as
  `SubscribeStudentSlice.kt` and `ConflictRetryProperties.kt` do.
- Mark every workaround of a third-party defect with an `// UPSTREAM: UP-NNNN <one-line reason>` comment (ADR-0013,
  checked by `checkUpstreamRecords` in
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt`). Examples:
  `// UPSTREAM: UP-0021 5.4.3 fixed the lost retry result; restoring Axon's retry chain waits for the UP-0026 fix.`
  (`ConflictRetry.kt`), `# UPSTREAM: UP-0009 @yarnpkg/libzip@3.2.2 was published without provenance (yarnpkg/berry#7182).`
  (`mise.toml`).
- Put a leading `//` paragraph above every block of a convention plugin that explains what it wires and why
  (`build-logic/src/main/kotlin/courses.test-suites.gradle.kts`, `courses.detekt.gradle.kts`). Put a file-level
  explanation below the `plugins` block, never above it, because the licence-header step of the Spotless `kotlinGradle`
  target replaces every comment above the first statement. Comment every non-obvious dependency declaration in a module
  build script (`backend/command-service/build.gradle.kts`).
- Comment every configuration value whose reason is not obvious, in YAML, TOML and properties files too
  (`backend/command-service/src/main/resources/application.yml`, `gradle/libs.versions.toml`).

**KDoc:**
- Document every public class, function and property in production and `testFixtures` code with KDoc written in full
  sentences (detekt `UndocumentedPublic*`, `EndOfSentenceFormat`, `OutdatedDocumentation`). Test sources are exempt,
  but every test class still begins with KDoc that states the behaviour it specifies and the requirements it covers.
- Say in the KDoc of a class why it exists when its name does not tell: what would go wrong or be missing without it.
  This concerns above all a workaround, a precaution, an adapter, a wrapper and a test fixture, such as
  `ConflictRetryExecutor` and `AppendBarrier`. A simple class, such as `Created` ("The course was created."), needs no
  such sentence: it would add only empty words.
- Document a decision model's consistency boundary in its class KDoc: which tags, restricted to which event types, and
  what stays outside (`SubscriptionDecision`, `CourseCreationDecision`, `StudentRegistrationDecision`).
- Never write a slash-star sequence inside a comment, such as a glob of Markdown files in a path, because Kotlin
  comments nest and the sequence opens a comment that breaks compilation.
- End the first sentence of a KDoc block with a period, and write `@param` for every parameter or for none (detekt
  `EndOfSentenceFormat` and `OutdatedDocumentation`, `config/detekt/detekt.yml`). Name JDK, Gradle and Spotless types in
  backticks instead of `[Name]` links, because Dokka fails on a link it cannot resolve
  (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPath.kt`).
- Use the `@property`, `@param`, `@return` and `@throws` tags, and link names with `[Name]` (`Capacity.kt`,
  `SubscribeStudent.kt`, `ConflictRetry.kt`). Document a value type's `init` failure with `@throws` on the class.
- Give an overridden `toString()` a one-line `/** @return ... */` (`Ids.kt`, `Capacity.kt`).
- Document a companion object with a one-line KDoc of its role (`/** Builds the criteria of the model. */`,
  `/** Bounds of [Capacity]. */`).

## Function Design

**Size:** Keep a handler a single expression over the decision model (`CreateCourseHandler.handle`,
`RegisterStudentHandler.handle`). Split asynchronous control flow into small private steps (`attempt`, `afterFailure`,
`finalFailure` in `ConflictRetry.kt`). detekt's default complexity limits apply to production code.

**Parameters:** Use typed value classes (`CourseId`, `Capacity`, `IdempotencyKey`) instead of raw `UUID`, `Int` or
`String` in commands and APIs. Use default arguments for optional collaborators and for injectable randomness or clocks
(`conflictRetryPolicy(properties = ConflictRetryProperties(), random = CurrentThreadRandom)`). Pass an executor into
the component that schedules on it instead of creating one inside (`ConflictRetryingCommandBus(bus, policy, executor)`).

**Return Values:** Prefer expression bodies for functions that compute one value. Return sealed results for outcomes
and `CompletableFuture` for asynchronous Axon contracts. Return a nullable value from a `parseOrNull` and throw from a
`parse` (`TypedId.kt`).

## Module Design

**Exports:** The contracts modules expose messages, value types and the `Tags`, `MetadataKeys` and `MessageNamespace`
registries. Services expose nothing to other modules. Mark helpers that other files of the module need `internal`
(`FullJitterRetryPolicy.kt`, `IgnorableCodePoints.kt`, `ConflictRetryExecutor`), and keep everything else `private`.
`:contracts-queries` exists in `settings.gradle.kts` but holds no sources yet.

**Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0058, `checkTestFixtures` in
`courses.test-suites.gradle.kts`). Shared container environments therefore live in `main` of `:test-support`
(`backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/`).

**Gradle code:**
- Write convention plugins as precompiled script plugins `courses.<name>.gradle.kts` in
  `build-logic/src/main/kotlin/`, and task logic as Kotlin classes in the sub-package of
  `io.github.aanbrn.courses.buildlogic` named after their one concern; the root package keeps only helpers that several
  packages or plugins share (ADR-0029). A new or moved file that holds a governance check, or a helper that such a check
  relies on, gets its own entry in `governance/governed-paths.txt` and its ask rule in `.claude/settings.json`, unless
  a package entry already covers it (ADR-0041 owns the scope of the list, `checkClaudeGovernanceSettings` pairs entries
  and rules).
- A task class is `@CacheableTask abstract class X : DefaultTask()` with abstract `Property` inputs annotated
  `@get:InputFile @get:PathSensitive(PathSensitivity.RELATIVE)`, an `@get:OutputFile` report, and one `@TaskAction`
  (`NoticeCheck.kt`).
- Register tasks lazily (`tasks.register`, `tasks.named`, `configureEach`), and read root files through
  `layout.settingsDirectory` so the build stays isolated-projects safe.
- Read the catalog in a precompiled script plugin through `val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()`
  (`UPSTREAM: UP-0008`).
- Launch every external program by the absolute path that the `ExecutableOnPath` value source resolves over
  `System.getenv("PATH")`, never by a bare name, because the JDK resolves a bare name against the `PATH` it cached at its
  first process launch, so a warm daemon runs the binary of a stale `PATH` (G-01-2, JDK-6413313). Feed the one resolved
  path to both the version guard and the tool: `nodePath` of `courses.formatting` goes to `verifyNodeVersion` and to the
  Spotless `nodeExecutable`, and `VerifyNodeVersion` takes it as an `@Input @Optional executable`, so a missing binary
  fails that task first. `ExecutableOnPath` returns the first absolute `PATH` entry that holds an executable regular
  file, skips relative and empty entries and does not resolve symlinks. Keep it the only build-logic main source that
  reads the environment (`grep -rl getenv build-logic/src/main` lists only it): as a value source it invalidates the
  configuration cache only when the resolved path changes, unlike a direct read of `PATH`
  (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPath.kt`,
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyNodeVersion.kt`,
  `build-logic/src/main/kotlin/courses.formatting.gradle.kts`).
- Check an external binary or runtime in its own task (`VerifyNodeVersion`, `VerifyFormatterBinary`), never in a
  `doFirst`, because Spotless fingerprints its step state before any `doFirst` runs and only an upstream task can fail
  first with a useful message. The task runs every build (`outputs.upToDateWhen { false }`), writes its result to a file,
  and every dependent cacheable task takes that file as an input
  (`build-logic/src/main/kotlin/courses.formatting.gradle.kts`,
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/formatting/VerifyFormatterBinary.kt`).
- Declare an input whose absence is itself a finding as a `ConfigurableFileCollection`, so the task can raise a message
  that names the missing file
  (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/daemonjvm/DaemonJvmConsistencyCheck.kt`,
  `QodanaConfigurationCheck.kt`).
- Write the pattern of a line-based source scanner in an escaped form that its own source does not match
  (`\btasks\.(create|getByName)\(`, not the call it forbids), and change a rule only together with its test
  (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/buildscripts/BuildScriptLintCheck.kt`,
  `BuildScriptLintCheckFunctionalTest.kt`).
- Read the one TOML table or Markdown table a check needs (the `[tools]` table of `mise.toml`, the tool table of the
  tooling page) with a line reader instead of adding a parser to build-logic, and tolerate the column padding that
  Prettier writes
  (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/ToolingTableCheck.kt`).
- Keep a file that is derived from one source and committed fresh with a generator task and a cacheable
  `GeneratedFileCheck` in `check` that fails with the fix command, both registered by the plugin of their concern.
  Render the text in one function that both use (`ComposeVersions.render`), so they compare the same text
  (`build-logic/src/main/kotlin/courses.compose-versions.gradle.kts`,
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/images/ComposeVersions.kt`).
- Make a strict check that lands before its data a temporary bridge that empties itself: a task input names the known
  gaps it tolerates, logs them as a warning, and fails as soon as a tolerated entry gets a record or loses its marker
  (`UpstreamRecordCheck.unrecordedMarkers`, empty now,
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt`).
- When a tool cannot express a rule, enforce it with a build-logic task over the tool's report that reads the same
  constants as the tool's own configuration (`CoverageTiers` feeds the Kover rules and `checkCoverageTiers`), so the two
  enforcers cannot drift apart
  (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt`,
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiersCheck.kt`,
  `build-logic/src/main/kotlin/courses.coverage.gradle.kts`).

**Shell scripts:**
- Start with `#!/usr/bin/env bash`, the SPDX line and `set -euo pipefail`. Write shellcheck-clean code, and add a
  self-contained `test-<name>.sh` (`scripts/governance/test-check-pr.sh`).
- Never let a failed read look like an empty result. `set -e` does not reach a command substitution, and it is
  suspended inside a function that is called from an `||` list, so end such a line with an explicit `|| exit 1` or
  `|| return 1`, or capture the status (`|| status=$?`) and fail with a message that names it. Run an API call as a
  plain command, never inside a pipeline, check its status, reject empty output, then count what the consumer saw, which
  also catches a producer that exits 0 but wrote a short or torn result
  (`scripts/governance/list-pr-files.sh`, `scripts/governance/check-pr.sh`, `scripts/github-settings.sh`).
- Keep temporary paths in script-level globals and remove them with an `EXIT` trap that `main` registers before it
  creates the first temporary file, because the trap runs after `main` has returned and no longer sees a `local`. Create
  a result next to its destination and rename it onto the destination, after removing a stale destination
  (`scripts/governance/list-pr-files.sh`, `RECORDS_FILE` in `scripts/governance/check-pr.sh`).
- Validate every input variable first, with a message that names the variable and not its value, so an unset or bad
  value stops the script instead of reaching the first command that uses it
  (`validate_inputs` in `scripts/governance/list-pr-files.sh`).
- Set `defaults.run.shell: bash` in a workflow, so GitHub runs every step with `-e -o pipefail` and a failing producer
  of a pipeline is no longer invisible (`.github/workflows/governance.yml`).
- Put the decision and parsing logic of a CI policy in a tested script, never in an inline `run:` body (event values
  reach it through `env`, ADR-0040). Use NUL-separated output of `jq` for file names that hold odd characters
  (`scripts/governance/check-pr.sh`, `.github/workflows/governance.yml`).
- Write for macOS bash 3.2 and for bash 5, because either can be first on the local `PATH`: no associative arrays, no
  expansion of a possibly empty array under `set -u`, and an unquoted replacement in a pattern substitution, because
  bash 3.2 keeps the quotes of a quoted replacement (`${content//"$old"/$new}`, `replace_in` in
  `scripts/upstream/test-changed-dependencies.sh`). Start a shim with `#!/bin/sh`. Start a heredoc line at column 0 or at
  a multiple of two spaces, because `editorconfig-checker` reads the indent size of shell files from `.editorconfig`.
- Set the locale of one command through `env`, as in `env LC_ALL=C sort`, or export it near the top (UP-0038).
  Other forms can crash a subshell of Homebrew bash on macOS, and the header of `scripts/lint/locale-assignments.sh`
  names them.
- Fix a shellcheck finding in the code, never with a `disable` directive. For an intentional dollar sign in a
  single-quoted string (SC2016), write the string in double quotes with the dollar sign escaped (`"\$HOME"`,
  `scripts/ci/test-retry-on-rate-limit.sh`).

**Barrel Files:** Not applicable.

---

*Convention analysis: 2026-12-06*
