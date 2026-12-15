---
last_mapped_commit: 941832b53cfbe23a80e6d06c96f446352e1c609a
last_mapped_at: 2026-12-06
---
# Coding Conventions

**Analysis Date:** 2026-12-06

Every convention below is enforced by a check (Kotlin compiler, Spotless, detekt, Dokka, Konsist, a governance task or
Qodana) or fixed by an ADR. The evidence follows each bullet. Before committing, run the checks that
`.claude/skills/verify-touched-modules/SKILL.md` names for the touched modules.

## Naming Patterns

**Files:**
- Name a Kotlin file after its main declaration in PascalCase
  (`backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Capacity.kt`). A file that groups
  related messages of one entity takes a plural name (`backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt`,
  `StudentEvents.kt`).
- Put one command slice in one file `<Command>Slice.kt` under `command/slice/<lowercasecommand>/`. The file holds the key
  type (when the key is composite), the decision model, an `EntityIdResolver` when the key is composite, and the handler
  (ADR-0026). The slices are `slice/createcourse/CreateCourseSlice.kt`, `slice/registerstudent/RegisterStudentSlice.kt`,
  `slice/subscribe/SubscribeStudentSlice.kt` and `slice/unsubscribe/UnsubscribeStudentSlice.kt` under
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
  `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/GoldenFileArchitectureTest.kt`).
- Name an Event Modeling page after the kebab-case of its command class: `docs/event-model/<kebab>.md` with
  `<kebab>.mmd`, `<kebab>-light.svg` and `<kebab>-dark.svg` (`EventModelPageArchitectureTest.kt`).
- Name shell tests `test-<script>.sh` next to the script (`scripts/governance/test-check-pr.sh`). CI runs every
  tracked `scripts/test-*.sh` and `scripts/*/test-*.sh` (`.github/workflows/ci.yml`).

**Packages:**
- Use the root package `io.github.aanbrn.courses.<module>`: `contracts.kernel`, `contracts.commands`,
  `contracts.events`, `command`, `serialization`, `testsupport`, `architecture`, `coderules`, `doctor`, `buildlogic`.
- Put test fixtures in a `fixtures` sub-package
  (`backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/`). Coverage excludes
  `*.fixtures.*` by that name (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/coverage/CoverageTiers.kt`).
- Name command-service packages by role: `slice.<command>` for business rules, the root `slice` package for helpers
  shared by every slice (`slice/EventNames.kt`), and `capture`, `idempotency` and `retry` for cross-cutting mechanisms
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/`).
- Put diagnostics events in the `diagnostics` sub-package of the events module
  (`backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt`).
- Use flat Gradle project names (`:contracts-kernel`, `:command-service`, `:code-rules`) and map them to nested
  directories in `settings.gradle.kts` with `project(":x").projectDir = file("...")` (ADR-0009).

**Functions:**
- Use camelCase in production code. Backticked prose names are for test sources only. A production function with a
  backticked name fails
  `backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/RuleTagArchitectureTest.kt`.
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
  `SubscribeStudentSlice.kt`) or in a `private companion object` (`ConflictRetryProperties.DEFAULT_BASE_MILLIS`,
  `CAPTURE_DECORATION_ORDER` in `CommandServiceConfigurationEnhancer.kt`). Hold a `Regex` in a private top-level `val`
  in UPPER_SNAKE_CASE (`REJECTION_CODE_FORMAT` in `Rejection.kt`, `WHITESPACE_RUN` in `CourseName.kt`).
- Name a logger `LOGGER` and keep it in a `private companion object` (see Logging).

**Types:**
- Give every command result a sealed interface `<Name>Result` with exactly one success `data object` and one
  `data class Rejected(override val code: RejectionCode) : <Name>Result, Rejection`. Annotate the interface
  `@JsonTypeInfo(use = JsonTypeInfo.Id.SIMPLE_NAME, property = "@type")`. Every `@Command` implements
  `StateChangingCommand<Result>`. The rejection-code table `object <Name>Rejection` lives in the file of its command
  (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/CommandContractArchitectureTest.kt`).
- Write rejection codes as unique, lower-case kebab-case strings (`RejectionCode("course-full")`). A released code never
  changes meaning. Comment every code with the requirement it implements (`/** Every seat of the course is taken (SUBS-05). */`)
  (`CatalogueArchitectureTest.kt`).
- Declare entity IDs as `@JvmInline value class <Entity>Id(override val uuid: UUID) : TypedId`. Its `toString()` is the
  canonical TypeID, and its companion extends `TypedIdCompanion<…>(PREFIX, ::<Entity>Id)` and exposes `const val PREFIX`
  (ADR-0007, `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Ids.kt`).
- Make a domain value type valid by construction: a `@JvmInline value class` (`Capacity`) or a regular class
  (`RejectionCode`, `CourseName`) with `require(...)` in `init`, plus a factory `of(text)` when caller text needs
  normalising first (`CourseName.of`, `StudentName.of`).
- Use a plain `data class` for a composite decision key, never a value class (`SubscriptionId` in
  `SubscribeStudentSlice.kt`, `NewCourseKey` in `CreateCourseSlice.kt`, `EnrolmentKey` in `UnsubscribeStudentSlice.kt`).
- Put registries of string constants in an `object` of `const val` (`Tags`, `MetadataKeys`, `MessageNamespace` in
  `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/`). Never write a tag key, a
  metadata key or a namespace as a string literal elsewhere.
- Use a `fun interface` for a single-method extension point (`DecisionRecorder` in
  `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecorder.kt`).
- Give an infrastructure component its own type instead of registering a JDK type, so no component lookup finds it by
  accident (`internal class ConflictRetryExecutor : AutoCloseable` and `internal class RecorderGuard` in
  `CommandServiceConfigurationEnhancer.kt`).

## Code Style

**Formatting:**
- Format Kotlin and `*.kts` with ktfmt 0.65 in kotlinlang style through Spotless: 4-space indent, 120-column limit.
  ktlint is not used (`build-logic/src/main/kotlin/courses.root.gradle.kts`, `.editorconfig`).
- Start every Kotlin file with `// SPDX-License-Identifier: MIT`. Spotless adds it from
  `config/spotless/license-header.txt`. Shell scripts carry `# SPDX-License-Identifier: MIT` on line 2, under the
  shebang (`config/spotless/license-header-shell.txt`).
- Spotless also formats JSON, JSON5, YAML and Markdown with Prettier (`.prettierrc.yaml`: `printWidth: 120`,
  `tabWidth: 2`, `proseWrap: preserve`), TOML with taplo (`.taplo.toml`) and shell with shfmt (2-space indent). Plain
  text files get whitespace and final-newline checks only.
- Use the same line width everywhere: 120 in ktfmt, `.editorconfig`, Prettier and taplo. detekt `MaxLineLength` (140)
  only catches lines that no formatter can break (`config/detekt/detekt.yml`).
- Fix formatting with `mise x -- ./gradlew spotlessApply --console=plain`. `spotlessCheck` gates every change. The
  `lefthook.yml` pre-commit hook formats staged files (`scripts/format-staged.sh`) and runs gitleaks, reuse, typos, vale,
  actionlint, zizmor and shellcheck. CI also runs `editorconfig-checker`, which the hook does not: run
  `mise x -- editorconfig-checker` locally before pushing.
- Use trailing commas in multi-line argument and parameter lists. ktfmt keeps them, and the sources use them throughout.

**Linting and compiler:**
- Compile with `allWarningsAsErrors`, `-Xjsr305=strict` and `-Xjspecify-annotations=strict`, on the JDK that
  `.java-version` names (`build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`). build-logic also compiles
  with `allWarningsAsErrors` (`build-logic/build.gradle.kts`).
- detekt 2.0.0-alpha.6 runs type-resolved on every compilation (`detektMain`, `detektTest`, `detektTestFixtures`,
  `detektComponentTest`, `detektIntegrationTest`, `detektArchitectureTest`, `detektFunctionalTest`), with
  `buildUponDefaultConfig` and the shared overrides in `config/detekt/detekt.yml`. The overrides turn on the
  `UndocumentedPublic*`, `OutdatedDocumentation`, `KDocReferencesNonPublicProperty` and `EndOfSentenceFormat` rules,
  and exempt every test suite (but not `testFixtures`) from `FunctionNaming`, `TooManyFunctions`, `SpreadOperator` and
  the `UndocumentedPublic*` rules.
- Dokka runs as part of `check` and fails on warnings (`dokka { dokkaPublications.html { failOnWarning.set(true) } }`),
  so broken KDoc links fail the build (`courses.kotlin-library.gradle.kts`).
- Qodana must report zero problems (`qodana.yaml`, `scripts/qodana.sh`, ADR-0018). It analyses the committed HEAD.
- Never add a suppression annotation, a baseline, an exclude entry, a disabled test, a skipped task or a relaxed
  threshold, and never edit `config/detekt/**`, `qodana.yaml` or `.qodana/**` to silence a finding
  (`.claude/skills/verify-touched-modules/SKILL.md` section 5).
- An existing `@Suppress` carries a `//` reason on the same line or the line directly above
  (`tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/SuppressReasonArchitectureTest.kt`):
  ```kotlin
  @Suppress("TooGenericExceptionCaught") // A failed append must never end the worker, whatever the cause is.
  ```
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt`)
- No source or script suppresses a Kotlin compiler diagnostic (`CompilerSuppressionArchitectureTest.kt`), and no
  build-logic source suppresses a detekt rule (`BuildLogicDetektSuppressionArchitectureTest.kt`). The only allowed
  suppression in Gradle scripts is `@Suppress("UnstableApiUsage")` on incubating Gradle APIs (JVM Test Suites,
  `Project.isolated`), with a comment that explains why (`courses.test-suites.gradle.kts`,
  `backend/architecture-rules/build.gradle.kts`).
- A detekt suppression that no longer silences a finding fails `checkStaleSuppressions`
  (`courses.kotlin-library.gradle.kts`, `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/StaleSuppressionCheck.kt`).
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
- Contracts production sources import no Spring and no Jackson 3 runtime. They import only the annotation packages of
  Axon and Jackson, declared `compileOnly`
  (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/ContractsArchitectureTest.kt`).
- A slice imports nothing from another slice and nothing from the cross-cutting packages `capture`, `retry` and
  `idempotency`. The root `slice` package (`EventNames.kt`) is open to every slice. A handler injects only its own
  slice's decision model. The command service imports no tooling package, and the contracts import nothing from the
  command service
  (`backend/architecture-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/architecture/SliceArchitectureTest.kt`).
- Production messages live in the contracts module of their kind: commands in `:contracts-commands`, events in
  `:contracts-events` (`MessageArchitectureTest.kt`).
- Keep a dependency that only the runtime needs off the compile classpath of the suites with
  `compileOnly(project(...))` plus `runtimeOnly(project(...))`, and comment the reason
  (`backend/command-service/build.gradle.kts`, `backend/architecture-rules/build.gradle.kts`).

**Path Aliases:**
- Not applicable (Kotlin/JVM). Take every dependency version from `gradle/libs.versions.toml`. The `:platform` module
  aligns every `implementation` configuration. The JDK version lives only in `.java-version`, Node.js in `.nvmrc`
  (`courses.kotlin-library.gradle.kts`, `build-logic/src/main/kotlin/courses.root.gradle.kts`).
- A version held back for an upstream defect carries an `UPSTREAM:` comment in the catalog and a Renovate rule that
  skips the broken version (`axon = "5.4.1"` in `gradle/libs.versions.toml`, `renovate.json5`, ADR-0027).

## Domain and Messaging Patterns

- Every `@Event`, `@Command` and `@Query` declares `namespace`, `name` and `version` as named arguments. `name` equals
  the class name. The namespace is `MessageNamespace.COURSES`, or `MessageNamespace.DIAGNOSTICS` in the `diagnostics`
  package of the events (`MessageArchitectureTest.kt`):
  ```kotlin
  @Event(namespace = MessageNamespace.COURSES, name = "StudentSubscribed", version = "1")
  data class StudentSubscribed(
      @EventTag(key = Tags.COURSE) val courseId: CourseId,
      @EventTag(key = Tags.STUDENT) val studentId: StudentId,
  )
  ```
- Every `@EventTag` key references the `Tags` registry. Only diagnostics events carry `Tags.DECISION`, and they carry no
  other tag (`DiagnosticsIsolationArchitectureTest.kt`).
- Give event properties permissive types only: IDs, `String`, `Int`, `Long`, `Boolean`, their collections and nullable
  forms, and classes of the events module. Never use the validating kernel types (`CourseName`, `Capacity`) in an event,
  so old facts still read after a rule tightens (`EventsPackageArchitectureTest.kt`). Commands carry the validating
  types; the handler unwraps them when it builds the event (`StudentRegistered(command.studentId, command.name.value)`).
- List every event class in `EventCatalogue`
  (`backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/EventCatalogue.kt`) and add a
  golden JSON file for each version (ADR-0023, `GoldenFileArchitectureTest.kt`).
- Restrict criteria types with `eventName<T>()`, which reads the `@Event` annotation, and never with a string literal
  (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/EventNames.kt`).
- Each slice holds exactly one decision model, the class annotated `@EventSourced`, whose whole consistency boundary is
  its companion `@EventCriteriaBuilder` method (ADR-0026, `SliceArchitectureTest.kt`). Its only creator is a
  `@ForcedEntityCreator` constructor. Choose the id type and the creator by the key:
  - **Composite key** (create-course, subscribe, unsubscribe): `@EventSourced(idType = <Key>::class)`, a
    `<Key>Resolver : EntityIdResolver<Key>` in the same file, and `@InjectEntity(idResolver = <Key>Resolver::class)` on
    the handler parameter. Take the key in the creator, `@ForcedEntityCreator constructor(@InjectEntityId private val
    key: <Key>)`, only when the folds need it to tell facts apart (`CourseCreationDecision` in `CreateCourseSlice.kt`,
    `SubscriptionDecision` in `SubscribeStudentSlice.kt`); otherwise use a no-argument creator
    (`EnrolmentDecision` in `UnsubscribeStudentSlice.kt`).
  - **Single TypeID key** (register-student): `@EventSourced(idType = UUID::class)`, a no-argument
    `@ForcedEntityCreator constructor()`, the command's `@TargetEntityId`, and a plain `@InjectEntity` parameter. The
    criteria builder still takes the value class (`criteria(studentId: StudentId)`) (`RegisterStudentSlice.kt`).
  Put the `// UPSTREAM: UP-0014 ...` comment above every decision class, and `// UPSTREAM: UP-0005 ...` above one whose
  id type is `UUID`, as those files do.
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
- Keep only the business rule in a slice. Interceptors and decorators that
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
  with a message that lists every problem, and write the same list to the task's report file first
  (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/NoticeCheck.kt`).
- Catch broad exceptions only where a worker must survive, and say why in the `@Suppress` reason
  (`DecisionRecordPublisher.kt`). Fail fast at startup when a required component is missing (the `RecorderGuard` in
  `CommandServiceConfigurationEnhancer.kt`).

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
  (`tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/Doctor.kt`).

## Comments

**When to Comment:**
- Explain why, and cite the decision or requirement ID behind the code (`D-16`, `SUBS-03`, `ADR-0026`, `INFRA-09`), as
  `SubscribeStudentSlice.kt` and `ConflictRetryProperties.kt` do.
- Mark every workaround of a third-party defect with an `// UPSTREAM: UP-NNNN <one-line reason>` comment on its own line
  directly above the code (or `# UPSTREAM:` in YAML and TOML). It must name an existing record in `docs/upstream/`
  (ADR-0013, checked by `checkUpstreamRecords` in
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/governance/UpstreamRecordCheck.kt`). Examples:
  `// UPSTREAM: UP-0021 Axon 5.4.2's RetryingCommandBus can lose a retried result; retry on futures until 5.4.3.`
  (`ConflictRetry.kt`), `# UPSTREAM: UP-0021 Held at 5.4.1 until 5.4.3 ...` (`gradle/libs.versions.toml`).
- Put a leading `//` paragraph above every block of a convention plugin that explains what it wires and why
  (`build-logic/src/main/kotlin/courses.test-suites.gradle.kts`, `courses.kotlin-library.gradle.kts`). Comment every
  non-obvious dependency declaration in a module build script (`backend/command-service/build.gradle.kts`).
- Comment every configuration value whose reason is not obvious, in YAML, TOML and properties files too
  (`backend/command-service/src/main/resources/application.yml`, `gradle/libs.versions.toml`).

**KDoc:**
- Document every public class, function and property in production and `testFixtures` code with KDoc written in full
  sentences (detekt `UndocumentedPublic*`, `EndOfSentenceFormat`, `OutdatedDocumentation`). Test sources are exempt,
  but every test class still begins with KDoc that states the behaviour it specifies and the requirements it covers.
- Document a decision model's consistency boundary in its class KDoc: which tags, restricted to which event types, and
  what stays outside (`SubscriptionDecision`, `CourseCreationDecision`, `StudentRegistrationDecision`).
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

**Test fixtures:** Java Test Fixtures hold only test helpers that tests of other modules consume. Code that any `main`
needs lives in `main` and is consumed with a plain project dependency. A module whose only code is test fixtures is a
design error (ADR-0010, `checkTestFixtures` in `courses.kotlin-library.gradle.kts`). Shared container environments
therefore live in `main` of `:test-support`
(`backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/`).

**Gradle code:**
- Write convention plugins as precompiled script plugins `courses.<name>.gradle.kts` in
  `build-logic/src/main/kotlin/`, and task logic as Kotlin classes in `io.github.aanbrn.courses.buildlogic`.
- A task class is `@CacheableTask abstract class X : DefaultTask()` with abstract `Property` inputs annotated
  `@get:InputFile @get:PathSensitive(PathSensitivity.RELATIVE)`, an `@get:OutputFile` report, and one `@TaskAction`
  (`NoticeCheck.kt`).
- Register tasks lazily (`tasks.register`, `tasks.named`, `configureEach`), and read root files through
  `isolated.rootProject.projectDirectory` so the build stays isolated-projects safe.
- Read the catalog in a precompiled script plugin through `val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()`
  (`UPSTREAM: UP-0008`).
- Launch every external program by the absolute path that the `ExecutableOnPath` value source resolves over
  `System.getenv("PATH")`, never by a bare name, because the JDK resolves a bare name against the `PATH` it cached at its
  first process launch, so a warm daemon runs the binary of a stale `PATH` (G-01-2, JDK-6413313). Feed the one resolved
  path to both the version guard and the tool: `nodePath` of `courses.root` goes to `verifyNodeVersion` and to the
  Spotless `nodeExecutable`, and `VerifyNodeVersion` takes it as an `@Input @Optional executable`, so a missing binary
  fails that task first. `ExecutableOnPath` returns the first absolute `PATH` entry that holds an executable regular
  file, skips relative and empty entries and does not resolve symlinks. Keep it the only build-logic main source that
  reads the environment (`grep -rl getenv build-logic/src/main` lists only it): as a value source it invalidates the
  configuration cache only when the resolved path changes, unlike a direct read of `PATH`
  (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/ExecutableOnPath.kt`,
  `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/VerifyNodeVersion.kt`,
  `build-logic/src/main/kotlin/courses.root.gradle.kts`).

**Shell scripts:** Start with `#!/usr/bin/env bash`, the SPDX line and `set -euo pipefail`. Write shellcheck-clean
code, and add a self-contained `test-<name>.sh` (`scripts/governance/test-check-pr.sh`).

**Barrel Files:** Not applicable.

---

*Convention analysis: 2026-12-06*
