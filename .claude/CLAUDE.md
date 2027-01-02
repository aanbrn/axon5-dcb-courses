<!-- GSD:project-start source:PROJECT.md -->

## Project

**Axon 5 DCB Courses**

A reference implementation of the classic "students subscribe to courses" domain built on Axon Framework 5 using Dynamic Consistency Boundaries (DCB) instead of aggregates, inspired by the article "Killing the Aggregate". It is a learning example engineered to production-grade standards — architecture, code, tests, documentation, CI/CD and observability — aimed at the community (developers moving from Axon 4 aggregates to DCB), at the author's own deep learning, and as a portfolio/showcase piece.

**Core Value:** Show convincingly — in working, tested, documented code — how DCB enforces business invariants that span multiple entities (course capacity, per-student limits, unique names, transfers, schedule conflicts) without aggregates, and why that is better than the aggregate-based approach.

### Constraints

- **Tech stack (backend)**: Kotlin + Spring Boot + Axon Framework 5 — author's choice; idiomatic Kotlin over Java-style code
- **Event store**: Axon Server (DCB-capable) — native AxonIQ store with DCB support, run in Docker
- **Architecture**: multiple services split by CQRS role (command / query / automation) plus API gateway/BFF — makes CQRS and Axon location transparency visible
- **Frontend**: React + TypeScript, organised by Feature-Sliced Design (FSD) and enforced by Steiger
- **Test build structure**: Gradle JVM Test Suites for test levels, Java Test Fixtures for shared test helpers
- **Formatting**: every produced artifact is auto-formatted and style-checked (locally via pre-commit hook, enforced in CI)
- **Runtime**: docker compose for local run of the entire system
- **Quality bar**: "highest professional class" — every artifact (code, tests, docs, CI) must be reference quality
- **Language**: all code, docs and repository artifacts in English

<!-- GSD:project-end -->

<!-- GSD:stack-start source:codebase/STACK.md -->

## Technology Stack

## Languages
- Kotlin (catalog key `kotlin`) - every backend module (`backend/**/src/**/*.kt`), the tooling modules
- Kotlin DSL (Gradle `*.gradle.kts`) - all build scripts: `settings.gradle.kts`, `build.gradle.kts`,
- Bash - repository scripts under `scripts/` (`scripts/doctor.sh`, `scripts/qodana.sh`, `scripts/format-staged.sh`,
- YAML - Spring config (`backend/command-service/src/main/resources/application.yml`), Compose (`compose.yaml`,
- JSON - golden event files (`backend/serialization-jackson/src/test/resources/golden/events/*-v1.json`), governance
- Markdown + Mermaid - docs (`docs/**`), ADRs (`docs/adr/*.md`), upstream records (`docs/upstream/*.md`),
- TypeScript / React - Not detected. No `frontend/` directory and no `package.json` exist; `settings.gradle.kts`

## Runtime
- JDK - single source of truth `.java-version`. `courses.kotlin-jvm` reads it into
- Node.js - single source `.nvmrc`. Used only to run Prettier inside Spotless; checked by the
- Test JVMs run with `--enable-native-access=ALL-UNNAMED` (grpc-netty-shaded and JNA load native code), set in
- Gradle via wrapper (`gradle/wrapper/gradle-wrapper.properties`, `distributionSha256Sum` pinned,
- mise (`mise.toml`, its `min_version`) installs every CLI tool with `locked = true`; per-platform checksums
- Lockfile: `mise.lock` present. Gradle dependency locking and `gradle/verification-metadata.xml`: not present.
- pnpm: Not detected (no `package.json`).
## Frameworks
- Spring Boot (catalog key `spring-boot`) - application framework of `:command-service`
- Spring WebFlux (`spring-boot-starter-webflux`) - serves only the actuator endpoints of `:command-service`, no servlet
- Spring Boot Actuator (`spring-boot-starter-actuator`) - `health` endpoint with liveness/readiness probes only
- Axon Framework (OSS, `org.axonframework:axon-framework-bom`, catalog key `axon`) - `axon-messaging`,
- Axoniq Framework (`io.axoniq.framework:axoniq-framework-bom`, shares the `axon` version key) -
- Jackson (`tools.jackson`, catalog key `jackson`), aligned through `jackson-bom` in `platform/build.gradle.kts`
- JUnit (`junit-bom`, catalog key `junit`) - test platform for every suite, `useJUnitJupiter(libs.versions.junit)`.
- Kotest (catalog key `kotest`) - `kotest-assertions-core` and `kotest-property` only (no Kotest runner).
- Axon `axon-test` (`AxonTestFixture`) and `axon-kotlin-test` - given/when/then for decisions
- Testcontainers (catalog key `testcontainers`) + `axoniq-testcontainer` - container singletons in
- Awaitility (Boot-managed) - eventual-consistency polling, added to every suite by `courses.test-suites`.
- Spring Boot test starter - `componentTest` and `integrationTest` suites of `:command-service`.
- Konsist (catalog key `konsist`) - architecture rules in the `architectureTest` suites of `:backend-rules`
- Gradle TestKit - functional tests of `build-logic` (`build-logic/src/functionalTest/**`), run in four balanced
- Test levels are Gradle JVM Test Suites: `test`, `componentTest`, `integrationTest` (`courses.test-suites`) and
- Gradle convention plugins in included build `build-logic/`: `courses.settings`, `courses.formatting`,
- Spotless (catalog keys `spotless`, `ktfmt`, `prettier`) - ktfmt in `kotlinlangStyle` for `*.kt`/`*.kts`, Prettier for
- detekt (catalog key `detekt`, plugin `dev.detekt`) - type-resolved analysis on every compilation, config
- Dokka (catalog key `dokka`) - KDoc HTML with `failOnWarning`, wired into `check`.
- Kover (catalog key `kover`) - per-module coverage of every suite; root aggregation in `build.gradle.kts` and the
- CycloneDX Gradle plugin (catalog key `cyclonedx`) - per-module SBOM of runtime classpaths feeding
- Foojay resolver (catalog key `foojay`) - JDK toolchain download.
- Qodana JVM Community (image `jetbrains/qodana-jvm-community`, tag and digest pinned only in `qodana.yaml`) with
- Mermaid CLI container (catalog key `image-mermaid-cli`) - `renderDiagrams` / `checkDiagrams` root tasks
- gradle-profiler (`github:gradle/gradle-profiler` in `mise.toml`) - manual benchmark scenarios in
- lefthook (`mise.toml`) pre-commit hook (`lefthook.yml`): `scripts/format-staged.sh`, gitleaks, reuse, typos, vale,
- CLI lint tools via mise (versions in the `[tools]` table of `mise.toml`): gitleaks, actionlint, shellcheck, zizmor,
## Key Dependencies

- `io.axoniq.framework:axoniq-spring-boot-starter` - Axon auto-configuration on Spring Boot and the `@EventSourced`
- `io.axoniq.framework:axon-server-connector` (pulls `io.axoniq:axonserver-connector-java`, gRPC) - client to the DCB
- `org.axonframework:axon-eventsourcing` / `axon-messaging` / `axon-modelling` - `EventStore`, `EventStorageEngine`,
- `org.axonframework.extensions.kotlin:axon-kotlin` - Kotlin nullability and value-class support for handlers.
- `com.fasterxml.uuid:java-uuid-generator` (catalog key `java-uuid-generator`) - UUIDv7 generation behind TypeID
- `tools.jackson.module:jackson-module-kotlin` - Kotlin serialization in `CoursesJsonModule`
- `kotlin-reflect` - used by `KotlinTagResolver`
- `org.postgresql:postgresql` - JDBC driver, used only by the component test of `PostgresEnvironment`
- `ch.qos.logback:logback-classic` - test runtime logging (`backend/command-service/src/*Test/resources/logback-test.xml`).
- `com.lemonappdev:konsist` - architecture rule engine and catalogue generator (`:backend-rules`, `:catalogues`, `:code-rules`).
- `org.jetbrains.kotlin:kotlin-compiler-embeddable` - front end of the suppression checks (`:code-rules`, build-logic).
- `dev.detekt:detekt-core` - non-transitive `architectureTestRuntimeOnly` jar for the detekt-suppression rule
- `org.testcontainers:testcontainers` - also used by `:doctor` (`tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt`)
## Configuration

- `gradle/libs.versions.toml` is the single version source. Every `implementation`/`*Implementation` configuration
- `platform/build.gradle.kts` (`java-platform`, `allowDependencies()`) imports the BOMs of Spring Boot, Axon Framework,
- Declare new library coordinates without a version in `[libraries]` when a BOM governs them; add a `version.ref` plus
- A `[versions]` key that no library or plugin alias uses (`ktfmt`, `prettier`) carries a
- Container images are catalog entries `image-*` with tag and digest (`image-axonserver`, `image-postgres`,
- `allWarningsAsErrors = true`, `-Xjsr305=strict`, `-Xjspecify-annotations=strict` on every Kotlin module
- `backend/command-service/src/main/resources/application.yml`: `spring.application.name=command-service`,
- Environment: `.env` file present (untracked, git-ignored) - contains local Compose overrides. `.env.example`
- `gradle.properties`: configuration cache (problems = fail), build cache, parallel, isolated projects, file-system
- `settings.gradle.kts`: flat project names (`:contracts-kernel`, `:command-service`, ...) mapped to nested directories
- Formatting configs: `.editorconfig`, `.editorconfig-checker.json`, `.prettierrc.yaml`, `.taplo.toml`,
- Prose/spelling configs: `.vale.ini` with vendored `config/vale/styles/`, `_typos.toml` (ADR-0019).
- Licensing: `LICENSE` (MIT), `REUSE.toml`, `LICENSES/`, `NOTICE`, and `governance/dependency-licences.json`, which
## Platform Requirements
- mise (`mise install` installs every pinned tool), the JDK of `.java-version`, the Node.js of `.nvmrc`, a
- `docker compose up -d --wait` starts Axon Server and PostgreSQL (`compose.yaml` -> `compose/infra.yaml`).
- `./gradlew build` runs every check and every test suite; `./gradlew test` is the fast unit loop. Use
- Not applicable. No deployable image or deployment target exists in the repository; ADR-0008

<!-- GSD:stack-end -->

<!-- GSD:conventions-start source:CONVENTIONS.md -->

## Conventions

## Naming Patterns

- Name a Kotlin file after its main declaration in PascalCase
- Put one command slice in one file `<Command>Slice.kt` under `command/slice/<lowercasecommand>/` (ADR-0026). The slices
- Put a command, its sealed result and its `<Name>Rejection` table in one file named after the command
- Give a test class the suffix of its suite and no other suite suffix: `*Test` in `src/test`, `*ComponentTest` in
- Name golden event files `golden/events/<EventName>-v<version>.json`, one per event version
- Name an Event Modeling page after the kebab-case of its command class: `docs/event-model/<kebab>.md` with
- Name shell tests `test-<script>.sh` next to the script (`scripts/governance/test-check-governed-files.sh`). CI runs
- Use the root package `io.github.aanbrn.courses.<module>`: `contracts.kernel`, `contracts.commands`,
- Put test fixtures in a `fixtures` sub-package
- Name command-service packages by role: `slice.<command>` for business rules, the root `slice` package for helpers
- Put diagnostics events in the `diagnostics` sub-package of the events module
- Use flat Gradle project names (ADR-0009), such as `:contracts-kernel`, `:command-service` and `:code-rules`, mapped to
- Use camelCase in production code. Prose names are for tests (TEST-15, `ProductionFunctionNamingArchitectureTest`).
- Name `@EventSourcingHandler` methods `on(event: X)`. When the handler needs no field of the event, declare it without
- Name the companion `@EventCriteriaBuilder` method `criteria(id)`. Annotate it `@JvmStatic` (ADR-0026).
- Name a command handler method `handle(command, decision, appender)` in a `@Component` class `<Command>Handler`.
- Name a test-fixture factory `create(...)` and give optional collaborators default arguments
- Use camelCase for locals and properties. Expose the mutable state of a decision model as `var x: T = ... private set`
- Write constants in `UPPER_SNAKE_CASE`, either `const val` at top level (`MAX_COURSES_PER_STUDENT` in
- Name a logger `LOGGER` and keep it in a `private companion object` (see Logging).
- Give every command result a sealed interface `<Name>Result` with exactly one success `data object` and one
- Write rejection codes as unique, lower-case kebab-case strings (`RejectionCode("course-full")`). A released code never
- Declare entity IDs as `@JvmInline value class <Entity>Id(override val uuid: UUID) : TypedId`. Its `toString()` is the
- Make a domain value type valid by construction: a `@JvmInline value class` (`Capacity`) or a regular class
- Use a plain `data class` for a composite decision key, never a value class (`SubscriptionKey` in
- Put registries of string constants in an `object` of `const val` (`Tags`, `MetadataKeys`, `MessageNamespace` in
- Use a `fun interface` for a single-method extension point (`DecisionRecorder` in
- Give an infrastructure component its own type instead of registering a JDK type, so no component lookup finds it by

## Code Style
- Format Kotlin and `*.kts` with ktfmt (catalog key `ktfmt`) in kotlinlang style through Spotless: 4-space indent,
- Start every Kotlin file with `// SPDX-License-Identifier: MIT`. Spotless adds it from
- REUSE reads any SPDX tag text as a tag. SPDX text in a string literal, or in prose outside the paths that `REUSE.toml`
- Spotless also formats JSON, JSON5, YAML and Markdown with Prettier (`.prettierrc.yaml`: `tabWidth: 2`,
- Use one line width for every formatter, as the Maximum line width row of the Key Decisions decides: `maxLineWidth`
- Fix formatting with `mise x -- ./gradlew spotlessApply --console=plain`. `spotlessCheck` gates every change. The
- Use trailing commas in multi-line argument and parameter lists. ktfmt keeps them, and the sources use them throughout.
- Compile with `allWarningsAsErrors`, `-Xjsr305=strict` and `-Xjspecify-annotations=strict`, on the JDK that
- detekt (catalog key `detekt`) runs with the rule set of ADR-0035 in `config/detekt/detekt.yml`, type-resolved on every
- Dokka runs as part of `check` and fails on warnings (`dokka { dokkaPublications.html { failOnWarning.set(true) } }`),
- Qodana must report zero problems (`qodana.yaml`, `scripts/qodana.sh`, ADR-0018). It analyses the committed HEAD.
- Fix a finding instead of silencing it: the suppression rule of ADR-0035.
- An existing `@Suppress` carries a `//` reason on the same line or the line directly above
- No source or script suppresses a Kotlin compiler diagnostic (`CompilerSuppressionArchitectureTest.kt`), and no
- A detekt suppression that no longer silences a finding fails `checkStaleSuppressions`
- Never use `!!`. Use `checkNotNull(x) { "message" }` or `requireNotNull(...)` with a message instead. No production

## Import Organization

- Write one block of explicit imports, sorted lexicographically as ktfmt writes it (`io.github...`, `io.kotest...`,
- Resolve a name clash with an import alias: `import org.axonframework.messaging.eventstreaming.Tag as AxonTag` next to
- Contracts carry framework annotations as metadata only (ADR-0038,
- A slice imports nothing from another slice and nothing from the cross-cutting packages `capture`, `retry` and
- Production messages live in the contracts module of their kind: commands in `:contracts-commands`, events in
- Keep a dependency that only the runtime needs off the compile classpath of the suites with
- Not applicable (Kotlin/JVM). Take every dependency version from `gradle/libs.versions.toml`. The `:platform` module
- A version held back for an upstream defect carries an `UPSTREAM:` comment in the catalog and a Renovate rule that

## Domain and Messaging Patterns
- Every `@Event`, `@Command` and `@Query` declares its namespace, name and version explicitly (ADR-0042,
- Every `@EventTag` key references the `Tags` registry. Only diagnostics events carry `Tags.DECISION`, and they carry no
- Give event properties permissive types only: IDs, `String`, `Int`, `Long`, `Boolean`, their collections and nullable
- List every event class in `EventCatalogue`
- Restrict criteria types with `eventName<T>()`, which reads the `@Event` annotation, and never with a string literal
- Each slice holds exactly one decision model, the `@EventSourced` class of ADR-0026 (`SliceArchitectureTest.kt`), with
- Write a handler as a single expression over the decision model: a `when` for several rules, an `if`/`else` for one.
- Keep only the business rule in a slice (ADR-0026). Interceptors and decorators that
- Generate UUIDs only through the kernel `UuidGenerator` (UUIDv7). `UuidGeneratorIdentifierFactory` is the only
- Decorate Axon registries instead of replacing them (`registry.registerDecorator(CommandBus::class.java, ORDER) { config, _, bus -> ... }`),
- Bind service settings to a `@ConfigurationProperties` data class with defaults, validated in `init` so a bad value
- Declare Spring Boot applications `@SpringBootApplication(proxyBeanMethods = false)` and configuration classes with

## Error Handling

- Validate input in value-type constructors with `require(...)` in `init`, so an invalid value cannot exist and
- Return business rejections as typed `Rejected(code)` results, never as exceptions (`StateChangingCommand.kt`,
- Report that conflict retries ran out as the typed, causeless `CommandOverloadedException`, which carries
- Retry only the failure that is meant to be retried: classify by walking the cause chain
- In asynchronous code, compose `CompletableFuture`s and unwrap `CompletionException` with `FutureUtils.unwrap`. Wrap
- On `InterruptedException`, finish the cleanup, log, and restore the flag with `Thread.currentThread().interrupt()`
- Use `check(...)`/`checkNotNull(...)` for broken internal invariants and `error("...")` for impossible states, with a
- Throw the framework's own exception when a framework contract is broken (`EntityIdResolutionException` in an
- Catch broad exceptions only where a worker must survive, and say why in the `@Suppress` reason

## Logging

- Declare one logger per class in a private companion object:
- Log only operational anomalies, at `WARNING` (retries ran out, records dropped, scheduled retries dropped on an
- Log the store's own exception inside the service and send the caller a causeless typed error, so no Axon Server text
- In Gradle tasks, use the task `logger` (`UpstreamRecordCheck.kt`). In the CLI tool, print with `println`

## Comments

- Explain why, and cite the decision or requirement ID behind the code (`D-16`, `SUBS-03`, `ADR-0026`, `INFRA-09`), as
- Mark every workaround of a third-party defect with an `// UPSTREAM: UP-NNNN <one-line reason>` comment (ADR-0013,
- Put a leading `//` paragraph above every block of a convention plugin that explains what it wires and why
- Comment every configuration value whose reason is not obvious, in YAML, TOML and properties files too
- Document every public class, function and property in production and `testFixtures` code with KDoc written in full
- Say in the KDoc of a class why it exists when its name does not tell: what would go wrong or be missing without it.
- Document a decision model's consistency boundary in its class KDoc: which tags, restricted to which event types, and
- Never write a slash-star sequence inside a comment, such as a glob of Markdown files in a path, because Kotlin
- End the first sentence of a KDoc block with a period, and write `@param` for every parameter or for none (detekt
- Use the `@property`, `@param`, `@return` and `@throws` tags, and link names with `[Name]` (`Capacity.kt`,
- Give an overridden `toString()` a one-line `/** @return ... */` (`Ids.kt`, `Capacity.kt`).
- Document a companion object with a one-line KDoc of its role (`/** Builds the criteria of the model. */`,

## Function Design

## Module Design
- Write convention plugins as precompiled script plugins `courses.<name>.gradle.kts` in
- A task class is `@CacheableTask abstract class X : DefaultTask()` with abstract `Property` inputs annotated
- Register tasks lazily (`tasks.register`, `tasks.named`, `configureEach`), and read root files through
- Read the catalog in a precompiled script plugin through `val libs = the<org.gradle.accessors.dm.LibrariesForLibs>()`
- Launch every external program by the absolute path that the `ExecutableOnPath` value source resolves over
- Check an external binary or runtime in its own task (`VerifyNodeVersion`, `VerifyFormatterBinary`), never in a
- Declare an input whose absence is itself a finding as a `ConfigurableFileCollection`, so the task can raise a message
- Write the pattern of a line-based source scanner in an escaped form that its own source does not match
- Read the one TOML table or Markdown table a check needs (the `[tools]` table of `mise.toml`, the tool table of the
- Keep a file that is derived from one source and committed fresh with a generator task and a cacheable
- Make a strict check that lands before its data a temporary bridge that empties itself: a task input names the known
- When a tool cannot express a rule, enforce it with a build-logic task over the tool's report that reads the same
- Start with `#!/usr/bin/env bash`, the SPDX line and `set -euo pipefail`. Write shellcheck-clean code, and add a
- Never let a failed read look like an empty result. `set -e` does not reach a command substitution, and it is
- Keep temporary paths in script-level globals and remove them with an `EXIT` trap that `main` registers before it
- Validate every input variable first, with a message that names the variable and not its value, so an unset or bad
- Set `defaults.run.shell: bash` in a workflow, so GitHub runs every step with `-e -o pipefail` and a failing producer
- Put the decision and parsing logic of a CI policy in a tested script, never in an inline `run:` body (event values
- Write for macOS bash 3.2 and for bash 5, because either can be first on the local `PATH`: no associative arrays, no
- Set the locale of one command through `env`, as in `env LC_ALL=C sort`, or export it near the top (UP-0038).
- Fix a shellcheck finding in the code, never with a `disable` directive. For an intentional dollar sign in a
<!-- GSD:conventions-end -->

<!-- GSD:architecture-start source:ARCHITECTURE.md -->

## Architecture

## System Overview

```text

```

## Component Responsibilities

| Component | Responsibility | File |
|-----------|----------------|------|
| `CommandServiceApplication` | Spring Boot entry point. The only HTTP surface is actuator health (D-28). | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt` |
| `CommandServiceConfiguration` | Spring beans: the enhancer with bound `ConflictRetryProperties`, the `DecisionRecordPublisher` as the `DecisionRecorder` through `registerDecisionRecorder` (`capture/DecisionRecorderRegistration.kt`), which closes it at `Phase.OUTBOUND_EVENT_CONNECTORS`, the `CoursesJsonModule` bean | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfiguration.kt` |
| `CommandServiceConfigurationEnhancer` | Axon `ConfigurationEnhancer`. Registers the converter (only if absent), `KotlinTagResolver` and its decorator `IdempotencyTagResolver`, `AttemptCounter`, both correlation data providers, both command interceptors, the capture decorator, `ConflictRetryExecutor` and the `ConflictRetryingCommandBus` decorator | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt` |
| `KotlinTagResolver` | Resolves `@EventTag` through kotlin-reflect so value-class IDs become TypeID strings: one tag for each non-null element of a tagged collection, none for a null value. Workaround UP-0004 (ADR-0056). | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/KotlinTagResolver.kt` |
| `UuidGeneratorIdentifierFactory` | Axon `IdentifierFactory` backed by the single UUIDv7 `UuidGenerator` (ADR-0025). Registered through `META-INF/services`. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/UuidGeneratorIdentifierFactory.kt`, `backend/command-service/src/main/resources/META-INF/services/org.axonframework.common.IdentifierFactory` |
| `IdempotencyInterceptor` | Sources `idempotency=<key>` events inside the command's DCB transaction. First use proceeds, a resend with the same fingerprint gets the stored success, a reused key gets `idempotency-key-reused` (ADR-0021) | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/IdempotencyInterceptor.kt` |
| `IdempotencyTagResolver`, `IdempotencyMetadataProvider`, `CommandFingerprint`, `CommandOutcomes`, `STATE_CHANGING_COMMANDS` | Add `idempotency=<key>` to every event appended in a keyed command, whatever tag resolver is registered. Stamp key and fingerprint into event metadata. Restore sealed result outcomes by reflection. List every state-changing command. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/` |
| `DecisionCaptureEngine`, `AttemptCounter` | Decorates the `@Internal` `EventStorageEngine`. Builds one `DecisionRecord` per attempt (sourcing criteria, sourced events, append condition, verdict, conflicting event). Workaround UP-0001/UP-0002/UP-0015 (ADR-0006, ADR-0020) | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/AttemptCounter.kt` |
| `DecisionRecordPublisher` | Best-effort publisher. Bounded `ArrayBlockingQueue`, one daemon worker thread, batched `EventStore.publish(null, batch)`. Never delays or fails a command. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecordPublisher.kt` |
| `RejectionCodeInterceptor`, `DecisionReferenceProvider` | Put the returned rejection code on the record. Stamp `commandId`/`attempt` on appended events. | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/` |
| `ConflictRetryingCommandBus`, `conflictRetryPolicy`, `FullJitterRetryPolicy`, `ConflictRetryProperties`, `CommandOverloadedException` | Handling-side bounded retry of DCB append conflicts composed on `CompletableFuture`s only (no message streams), spaced by capped full jitter. When retries run out the caller gets `CommandOverloadedException` carrying `CommandOverloaded(attempts)`. ADR-0024, UP-0003, UP-0021, UP-0026 | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/` |
| Slices | One narrow decision model, one ID resolver and one handler per command (ADR-0026) | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/{createcourse,registerstudent,subscribestudent,unsubscribestudent}/` |
| `eventName<T>()` | Reads the `@Event` qualified name so criteria never hold type-name string literals | `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/EventNames.kt` |
| Contracts | TypeID IDs, tag registry, value objects, commands with sealed results, events, event catalogue | `backend/contracts/{kernel,commands,events}/src/main/kotlin/io/github/aanbrn/courses/contracts/` |
| `CoursesJsonModule` / `coursesJsonMapper()` | Jackson 3 serialization of TypeIDs, value objects and sealed results (ADR-0007) | `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt` |
| `AxonServerEnvironment`, `PostgresEnvironment`, `ContainerImages` | JVM-wide Testcontainers singletons with catalog-pinned images; external Axon Server via `-Pcourses.axonserver.external` | `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/` |
| `BackendScopes` | Konsist scopes and tables that only the backend rules read | `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt` |
| Catalogue generator (`GenerateCatalogues.kt`) | Writes `docs/catalogues/*.md` from contracts and test tags | `backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/` |
| `ArchitectureScopes`, `KotlinCodeView`, `SuppressAnnotation`, `isTest` | Repository-wide Konsist scopes, the scopes of the contracts, the test suites of the backend and the source views, shared by the rule suites and the catalogue generator | `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/` |
## Pattern Overview
- **One narrow decision model per slice (ADR-0026).** `SubscriptionDecision.criteria` in `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt:141` is `EventCriteria.either(course axis, student axis)`.
- **Composite decision keys** are plain `data class`es (`NewCourseKey`, `SubscriptionKey`, `EnrolmentKey`), never value classes. They are resolved by an `EntityIdResolver` named in `@InjectEntity(idResolver = ...)`. A single-ID command uses `@TargetEntityId` on the command and `@EventSourced(idType = UUID::class)` (UP-0005, `slice/registerstudent/RegisterStudentSlice.kt:37`).
- **Always-initialised models (ADR-0026, UP-0014).** Every decision model has a `@ForcedEntityCreator` constructor, so a decision with no prior events still appends with a condition.
- **Business failures are values.** Handlers return a sealed result (`SubscribeStudentResult.Subscribed` / `SubscribeStudentResult.Rejected(code)`) and append through `EventAppender`. Rules are checked in a fixed order in a `when` expression (D-16).
- **Handlers hold only business rules (ADR-0026, D-10, D-26).** `SliceArchitectureTest` fails the build when a slice breaks it.
- **Location transparency (D-28).** Commands arrive over Axon Server. The service exposes no command REST API.
- **Contracts carry framework annotations as metadata only (ADR-0038).** `ContractsArchitectureTest` enforces it.
- **Upstream workarounds are marked** `// UPSTREAM: UP-NNNN` (also `# UPSTREAM:` in `gradle/libs.versions.toml`, `renovate.json5`) and tracked in `docs/upstream/` (ADR-0013). `checkUpstreamRecords` validates the markers.

## Layers

- Purpose: The shared vocabulary of every message.
- Location: `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/`
- Contains: TypeID value-class IDs (`Ids.kt`: `CourseId`, `StudentId`; `TypedId.kt`, `TypeId.kt`), the tag registry (`Tags.kt`: `course`, `student`, `course-name`, `idempotency`, `decision`), `MessageNamespace.kt` (`courses`, `courses-diagnostics`), `MetadataKeys.kt`, `Rejection.kt` (`Rejection`, `RejectionCode`), `IdempotencyRejection.kt`, `StateChangingCommand.kt`, valid-by-construction values (`CourseName.kt`, `StudentName.kt`, `Capacity.kt`, `IdempotencyKey.kt`, `IgnorableCodePoints.kt`; ADR-0022), the UUIDv7 generator (`UuidGenerator.kt`, `Version7UuidGenerator.kt`, selected through `ServiceLoader`).
- Depends on: `java-uuid-generator` only.
- Used by: every other contracts module, `:serialization-jackson`, `:command-service`.
- Purpose: Commands with their sealed results and rejection tables; events; queries (empty).
- Location: `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/` (`CreateCourse.kt`, `RegisterStudent.kt`, `SubscribeStudent.kt`, `UnsubscribeStudent.kt`, `CommandOverloaded.kt`), `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/` (`CourseEvents.kt`, `StudentEvents.kt`, `EventCatalogue.kt`, `diagnostics/DecisionRecorded.kt`), `backend/contracts/queries/` (build script only).
- Depends on: `:contracts-kernel` (`api`), Axon/Jackson annotations (`compileOnly`, ADR-0038: commands use `axon-messaging`, `axon-modelling`, `jackson-annotations`; events use `axon-messaging`, `axon-eventsourcing`; queries use `axon-messaging`). Commands and events do not depend on each other (D-02).
- Used by: `:command-service`; later the query service (events + queries) and the BFF (commands + queries).
- Purpose: The one Jackson 3 mapper shared by services (TypeID strings, `Capacity` as number, sealed results).
- Location: `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt`
- Depends on: `:contracts-kernel` (`implementation`), `jackson-databind` (`api`), `jackson-module-kotlin`.
- Used by: `:command-service` (`compileOnly` + `runtimeOnly`). Golden JSON files in `backend/serialization-jackson/src/test/resources/golden/events/` pin every event version.
- Purpose: Decides commands and appends events.
- Location: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/`
- Contains: Wiring in the root package (`CommandServiceApplication`, `CommandServiceConfiguration`, `CommandServiceConfigurationEnhancer`, `KotlinTagResolver`, `UuidGeneratorIdentifierFactory`); cross-cutting packages `capture/`, `idempotency/`, `retry/`; business slices under `slice/`.
- Depends on: `:contracts-commands`, `:contracts-events`, `axoniq-spring-boot-starter`, `axon-eventsourcing`, `axon-kotlin`, `axon-server-connector`, `spring-boot-starter-actuator`, `spring-boot-starter-webflux`, `kotlin-reflect` (`backend/command-service/build.gradle.kts`).
- Used by: Nothing at compile time. Its testFixtures are consumed by its own suites.
- Purpose: The JVM-backend infrastructure test library. As a test library its helpers live in `main`.
- Location: `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/`
- Depends on: `testcontainers`, `axoniq-testcontainer`, `testcontainers-postgresql` (all `api`).
- Used by: `integrationTestImplementation` of `:command-service`.
- Purpose: Enforce structure, generate catalogues, check the developer environment, and supply convention plugins plus repository checks.
- Location: `backend/backend-rules/`, `backend/catalogues/`, `tooling/code-rules/`, `tooling/doctor/`, `build-logic/`
- Depends on: Konsist (`:backend-rules`, `:catalogues`, `:code-rules`), Testcontainers (`:doctor`). `:backend-rules` depends on `:catalogues` and both on `:code-rules`. Product code never imports them (`SliceArchitectureTest` "the command service imports no tooling package").
- Purpose: `java-platform` that imports the Spring Boot, Axon, Axoniq, Testcontainers, Jackson, Kotlin, JUnit and Kotest BOMs, plus constraints for the Kotlin stdlib, `java-uuid-generator` and Konsist.
- Location: `platform/build.gradle.kts`
- Used by: every module through `courses.kotlin-jvm`.
## Data Flow

### Primary Command Path

### Resend of an Idempotent Command

### Test Wiring Path (no Spring)

- All domain state is events in Axon Server. Decision models are sourced per command and never cached.
- In-memory state is limited to components owned by the Axon configuration: `AttemptCounter` (bounded map of attempt numbers), the `ConflictRetryExecutor` thread pool (daemon threads `conflict-retry-N`, as many as `THREADS` in `CommandServiceConfigurationEnhancer.kt`) and the publisher queue plus its worker thread `decision-record-publisher`.
## Key Abstractions

- Purpose: The minimal state one invariant needs.
- Examples: `CourseCreationDecision` + `NewCourseKey` (`slice/createcourse/CreateCourseSlice.kt`), `StudentRegistrationDecision` (`slice/registerstudent/RegisterStudentSlice.kt`), `SubscriptionDecision` + `SubscriptionKey` (`slice/subscribestudent/SubscribeStudentSlice.kt`), `EnrolmentDecision` + `EnrolmentKey` (`slice/unsubscribestudent/UnsubscribeStudentSlice.kt`).
- Pattern: the decision model of ADR-0026, as in this example from `slice/createcourse/CreateCourseSlice.kt`:
```kotlin

```
- Purpose: Apply the slice's rules to the sourced model and append at most one event.
- Examples: `CreateCourseHandler` in `slice/createcourse/CreateCourseSlice.kt`, `SubscribeStudentHandler` in `slice/subscribestudent/SubscribeStudentSlice.kt`.
- Pattern: Spring `@Component` class with one `@CommandHandler fun handle(command, @InjectEntity(idResolver = XResolver::class) decision, appender: EventAppender): XResult = when { ... }`. The resolver is a top-level `class XResolver : EntityIdResolver<Key>` that throws `EntityIdResolutionException` for an unexpected payload.
- Purpose: Typed command outcomes and stable rejection codes.
- Examples: `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/SubscribeStudent.kt`
- Pattern: `@Command(namespace = MessageNamespace.COURSES, name = "<Class>", version = "1") data class X(...) : StateChangingCommand<XResult>`; `@JsonTypeInfo(use = SIMPLE_NAME, property = "@type") sealed interface XResult { data object <Success>; data class Rejected(override val code: RejectionCode) : XResult, Rejection }`; `object XRejection { val CODE: RejectionCode = RejectionCode("kebab-case") }` in the same file. Enforced by `CommandContractArchitectureTest`.
- Purpose: Stored facts tagged for DCB criteria.
- Examples: `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt`
- Pattern: `@Event(namespace, name, version) data class` with `@EventTag(key = Tags.X)` on ID properties; properties use permissive types only (`EventsPackageArchitectureTest`); every class is listed in `EventCatalogue.all` and has a golden file per version (`GoldenFileArchitectureTest`, ADR-0023).
- Purpose: Value classes over UUIDv7 whose `toString()` is a TypeID (`course_01h...`), used for tags and JSON.
- Examples: `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Ids.kt`, `TypedId.kt` (`TypedIdCompanion.of/random/parse/parseOrNull`)
- Pattern: `@JvmInline value class XId(override val uuid: UUID) : TypedId` with `companion object : TypedIdCompanion<XId>(PREFIX, ::XId)`. New IDs come only from `UuidGenerator.instance` (`IdentifierArchitectureTest`).
- Purpose: Diagnostic snapshot of each command attempt for the DCB teaching UI.
- Examples: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionRecord.kt`, `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/diagnostics/DecisionRecorded.kt`
- Pattern: Sealed `Outcome` (`Committed`, `NothingAppended`, `Conflict`, `Failed`) mapped to string constants in `DecisionOutcomes`. The event carries exactly one tag, `decision`, in the `courses-diagnostics` namespace (`DiagnosticsIsolationArchitectureTest`).
- Purpose: Every module's build behaviour, applied by id.
- Examples: `build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts`, `courses.detekt.gradle.kts`, `courses.test-suites.gradle.kts`, `courses.architecture-tests.gradle.kts`, `courses.coverage.gradle.kts`, `courses.governance.gradle.kts`, `courses.licences.gradle.kts`, `courses.formatting.gradle.kts`, `courses.diagrams.gradle.kts`, `courses.compose-versions.gradle.kts`, `courses.settings.settings.gradle.kts`.
- Pattern: Precompiled script plugins; task logic lives in typed task classes under `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/` and is covered by TestKit tests in `build-logic/src/functionalTest/`.

## Entry Points

- Location: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt` (`main`)
- Triggers: JVM start. Config in `backend/command-service/src/main/resources/application.yml` (`axon.converter.general: jackson`, `axon.axonserver.servers: localhost:8124`, health endpoint only with probes, `courses.command.retry.{base,cap,max-retries}`).
- Responsibilities: Spring discovers `@Component` handlers and `@EventSourced` models. `CommandServiceConfiguration` installs the enhancer and the recorder.
- Location: `compose.yaml` (includes `compose/infra.yaml` with `compose/versions.env`)
- Triggers: `docker compose up -d --wait`
- Responsibilities: Axon Server (`AXONIQ_AXONSERVER_STANDALONE_DCB=true`, ports 8024/8124 on 127.0.0.1), PostgreSQL (catalog entry `image-postgres`) with per-service databases from `compose/postgres/init/01-service-databases.sh`, and the optional `probe` profile.
- `./gradlew build`: every module's `check`, including all test suites, coverage rules and governance checks.
- `./gradlew :catalogues:generateCatalogues`: regenerates `docs/catalogues/*.md` (`backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/GenerateCatalogues.kt`).
- `./gradlew generateComposeVersions`: writes `compose/versions.env` from `gradle/libs.versions.toml` (`checkComposeVersions` guards drift).
- `./gradlew renderDiagrams` / `checkDiagrams`: renders `.mmd` sources to light/dark SVG and checks drift (ADR-0017).
- `./gradlew doctor` / `scripts/doctor.sh`: environment checks, including `testcontainersProbe` (`tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt`).
- `scripts/qodana.sh`: the Qodana gate (`qodana.yaml`, `.qodana/profiles/courses.xml`).
- `.github/workflows/ci.yml`: jobs `build`, `integration-test`, `functional-test`, `compose-smoke`, `lint`, `doctor`, `upstream-records`, `secrets`, `qodana`, `dependency-review` (ADR-0057), aggregated by `ci-success`.
- `.github/workflows/governance.yml`: `governance` and `governance-success` (branch naming, governed paths).
- `.github/workflows/dependency-submission.yml`: `generate` and `submit`, the Gradle dependency graph of `main` (ADR-0045) and of pull requests from branches of this repository (ADR-0057).
- Also `codeql.yml`, `scorecard.yml`, `gradle-wrapper-validation.yml`, `labels.yml`, `settings-drift.yml`.

## Architectural Constraints
- **Threading:** Axon units of work are asynchronous (`CompletableFuture`/`MessageStream`). Conflict retries run on `ConflictRetryExecutor` (daemon threads, as many as `THREADS`, closed last at `Phase.EXTERNAL_CONNECTIONS`, waits `SHUTDOWN_WAIT_SECONDS` for scheduled retries; both constants in `CommandServiceConfigurationEnhancer.kt`). Decision records are published by one daemon worker.
- **Retry composes futures only (ADR-0024):** `ConflictRetryingCommandBus` builds no message stream (UP-0021) and replaces Axon's retry chain until UP-0026 is fixed (`retry/ConflictRetry.kt`).
- **Global state:** `UuidGenerator.instance` (lazy `ServiceLoader` singleton in `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/UuidGenerator.kt`) and `AxonServerEnvironment`/`PostgresEnvironment` objects in `backend/test-support`. Other shared components are registered in the Axon `ComponentRegistry`.
- **Circular imports:** None. `PackageCycleArchitectureTest` of `:code-rules` fails the build on a ring of packages in any Kotlin source set (ADR-0029). The capture/publisher cycle (recorder → engine → event store) is broken by lazy lookups in `DecisionRecordPublisher.forConfiguration`.
- **Explicit enhancer registration:** `CommandServiceConfigurationEnhancer` has no `META-INF/services` entry, so it never applies to another service's configuration on the classpath.
- **No `RetryScheduler` component (ADR-0024):** The enhancer registers none (`retry/ConflictRetry.kt:32`).
- **A `DecisionRecorder` is mandatory (ADR-0006):** The capture decorator resolves it when the storage engine is built, which the command service does at start, so a missing recorder stops startup.
- **New state-changing commands must be added to `STATE_CHANGING_COMMANDS`** (`idempotency/StateChangingCommands.kt`). `StateChangingCommandsTest` fails when one is missing.
- **Test fixtures:** the test fixtures rule of Build Rules in `.claude/CLAUDE.md` (ADR-0058), checked by `checkTestFixtures` (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt`).
- **Architecture rules fail the build:** Konsist suites in `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/` (`SliceArchitectureTest`, `ContractsArchitectureTest`, `CommandContractArchitectureTest`, `MessageArchitectureTest`, `EventsPackageArchitectureTest`, `EventTagValueArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, `IdentifierArchitectureTest`, `RuntimeClasspathArchitectureTest`, `GoldenFileArchitectureTest`, `RuleTagArchitectureTest`, `EventModelPageArchitectureTest`, `BackendScopeSanityArchitectureTest`), the catalogue checks in `backend/catalogues/src/architectureTest/kotlin/io/github/aanbrn/courses/catalogues/CatalogueArchitectureTest.kt` and repository rules in `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/` (no compiler or detekt suppressions, `@Suppress` reasons, no container image literals, test naming, no backticked production function names, scope sanity, `PackageCycleArchitectureTest` for package rings).
## Anti-Patterns

### Cross-cutting code inside a slice

### Shared or wide decision models

### Type names or tag keys as string literals

### Axon's default tag resolver or a value class as a composite key

### Axon's retry chain in the retry path

### Production code in testFixtures

## Error Handling

- A missing or malformed idempotency key returns `MessageStream.failed` (D-12). It is never a business rejection.
- A reused idempotency key returns the command's own `Rejected(IdempotencyRejection.IDEMPOTENCY_KEY_REUSED)`.
- A DCB conflict is retried, then reported as `CommandOverloadedException`, a `HandlerExecutionException` whose details are `CommandOverloaded(attempts)` with code `command-overloaded` (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/CommandOverloadedException.kt`, `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CommandOverloaded.kt`). It has no cause on purpose, so the connector does not leak the store's text (UP-0003).
- A retry rejected by a shutting-down executor fails the command with the rejection instead of leaving it waiting.
- Decision capture never changes outcomes. It rethrows the original failure after recording it, and a throwing recorder is logged, not propagated (`capture/DecisionCaptureEngine.kt:345`).
- The publisher drops and counts records on overload or store failure, and logs sizes and failure types, never payloads.

## Cross-Cutting Concerns

<!-- GSD:architecture-end -->

<!-- GSD:skills-start source:skills/ -->

## Project Skills

| Skill | Description | Path |
|-------|-------------|------|
| add-project-skill | The steps of adding a project skill to the repository, from the author's admission through the .gitignore exception and the ADR-0043 entry to the regenerated .claude/CLAUDE.md. Use it whenever a task adds a project skill, whether a knowledge reconciliation routes a procedure to a new skill or any other task needs one. | `.claude/skills/add-project-skill/SKILL.md` |
| change-outside-services | How the session changes GitHub or a third-party service on the author's behalf, with the exact read-only dry-run delta in a blocking decision first, the approved change applied by the session with secret values typed only by the author, and a read-only check afterwards. Use it before changing a GitHub setting, an issue, a comment or a pull request from outside the repository, or anything on a third-party service, and when a plan or task holds such a change. | `.claude/skills/change-outside-services/SKILL.md` |
| contribute-to-axoniq | What work in a repository of the AxonIQ organisation needs on top of upstream-contribution, with the rules of the target to read first, the official skill for each kind of work, the CLA, the checks with their commands, what the maintainers keep asking for and the release notes that stay untouched. Use it when planning, writing, reviewing or verifying a change for AxonIQ/AxonFramework or another AxonIQ repository, and when answering a review there. | `.claude/skills/contribute-to-axoniq/SKILL.md` |
| contribute-to-detekt | What work in detekt/detekt needs on top of upstream-contribution, with the rules of the target to read first, its policy on AI-assisted contributions, the checks with their commands, what the maintainers keep asking for and the files that stay untouched. Use it when planning, writing, reviewing or verifying a change for detekt/detekt, and when answering a review there. | `.claude/skills/contribute-to-detekt/SKILL.md` |
| contribute-to-gsd-core | What work in open-gsd/gsd-core needs on top of upstream-contribution, with the gates that decide the order of the work, the rules of the target to read first, the checks with their commands, what the maintainer keeps asking for and the files that stay untouched. Use it when planning, writing, reviewing or verifying a change for open-gsd/gsd-core, and when answering a review there. | `.claude/skills/contribute-to-gsd-core/SKILL.md` |
| dependency-conflict-resolver | Diagnose and resolve Gradle and Spring classpath conflicts, version drift, and binary incompatibilities in Kotlin applications. Use when `NoSuchMethodError`, `ClassNotFoundException`, linkage errors, duplicate logging bindings, Jackson or Hibernate mismatches, or BOM-versus-explicit-version conflicts appear, and the fix must respect the repository's real version authorities. | `.claude/skills/dependency-conflict-resolver/SKILL.md` |
| dynamic-consistency-boundaries | Explain and reason about Dynamic Consistency Boundaries (DCB) and how Axon Framework 5 and Axon Server implement them. Use when the user asks about "DCB", "dynamic consistency boundary", "consistency boundary", "killing the aggregate", modeling consistency across multiple entities, "EventCriteria", "@EventCriteriaBuilder", "@EventTag", "@EventSourcedEntity", "Tag", tags vs streams, "AppendCondition", "SourcingCondition", "ConsistencyMarker", optimistic concurrency in the event store, how to choose a consistency boundary, why an aggregate is too big or too small, or how Axon Server's DCB event store (dcb.proto) sources and appends events with criteria. | `.claude/skills/dynamic-consistency-boundaries/SKILL.md` |
| handle-incoming-pull-request | How the maintainer's agent handles an incoming pull request, one that a contributor opens against this repository, made by hand or through Claude Code, as untrusted data, completing one made by hand and merging one prepared through Claude Code at the commit the maintainer read. Use it when the maintainer asks to review, merge, complete or take over a pull request from a fork or by another author, and when its contributor pushes to it again. | `.claude/skills/handle-incoming-pull-request/SKILL.md` |
| independent-reviews | How the author's agent runs the independent reviews of a text or patch that GSD does not review, the fact pass of a fresh Claude agent, the Codex second opinion and the cold reader pass of both. Use it when an upstream issue, comment, forum post or pull request draft, an upstream patch or a decision document that puts options to the author is reviewed before the author sees it, when choosing the model of the fresh review agent, and when listing the findings of these reviews. | `.claude/skills/independent-reviews/SKILL.md` |
| merge-pull-request | How a pull request of this repository reaches its merge and what follows it, with the maintainer's approval of each pull request, the wait for the required checks, the governance run that counts for the merge, the governance-approved label, and the main CI run of the merge commit. Use it while any pull request of the repository waits to merge, whoever opened it, the session's own branch, a phase, Renovate or a contributor, and right after one merges. | `.claude/skills/merge-pull-request/SKILL.md` |
| orchestrate-gsd | How the orchestrating session runs GSD workflows where this project refines them. Use it when starting or proposing a quick task or batch, when running work in parallel, in a batch or in parallel lanes, when dispatching an executor or an agent that checks or reviews work, such as the plan checker, verifier or code reviewer, when merging the branch of an executor's worktree back, when an executor returns at a checkpoint, when a plan waits on someone outside the repository, when .planning/config.json changes, when the post-merge gate fails, when recording code review dispositions, when running /gsd-review or /gsd-verify-work, before the pull request of a phase or quick task merges, when shipping a phase, or when a workflow suggests the next step. | `.claude/skills/orchestrate-gsd/SKILL.md` |
| reconcile-knowledge | Knowledge reconciliation before a phase ships. Use it at ship:pre of /gsd-ship (a project GSD capability injects the call), when shipping a phase, or when the author asks to reconcile memory. It extracts the phase learnings, reviews the auto-memories created or changed since the last reconciliation, routes each one with the author's approval and records the run. | `.claude/skills/reconcile-knowledge/SKILL.md` |
| select-agent-skills | How the orchestrating session re-selects the agent skill set, by surveying the installed skills and the community candidates against the Review criteria, running A/B trials of a shortlisted skill and recording the verdicts that the author confirms. Use it at the start of every phase, right after the codebase map refresh and before /gsd-discuss-phase, whenever the author asks to survey, add, replace or drop an agent skill, and when a trial of a skill is designed, run or scored. | `.claude/skills/select-agent-skills/SKILL.md` |
| ship-pull-request | How a session opens a pull request against this repository and ships it, the maintainer's from a branch of the repository or a contributor's from a fork, with the push, the title and the body, squash auto-merge, a further push while auto-merge is on, and cleaning up after the merge. Use it when asked to open a pull request, when a quick-task or docs branch is ready to ship, before a further push to a pull request whose auto-merge is on, and when the pull request of a branch of the session has merged. | `.claude/skills/ship-pull-request/SKILL.md` |
| spike-findings-axon5-dcb-courses | Implementation blueprint from spike experiments. Requirements, proven patterns, and verified knowledge for building axon5-dcb-courses. Auto-loaded during implementation work. | `.claude/skills/spike-findings-axon5-dcb-courses/SKILL.md` |
| spring-context-di-reasoning | Diagnose Spring application context startup failures, bean graph problems, missing or duplicate beans, circular dependencies, conditional auto-configuration mismatches, and profile-related wiring issues in Kotlin + Spring projects. Use when the app does not start, a bean is not created or is created unexpectedly, auto-configuration behaves strangely, or a minimal DI fix is needed instead of a broad rewrite. | `.claude/skills/spring-context-di-reasoning/SKILL.md` |
| triage-ci-failures | How a failed GitHub Actions run of this repository is triaged, by reading the conclusion of each step and the raw log through the API, re-running a failed job on the same commit before the failure counts as a flake, and re-running a failed Gradle wrapper validation run on main before Scorecard. Use it when a check of a pull request fails, when a CI run on main fails, and when a debug session starts from a failed CI run. | `.claude/skills/triage-ci-failures/SKILL.md` |
| update-dependencies | How an agent takes in a dependency update that is not merged automatically, the vendored copies included: the DCB and Kotlin backend skills, the Google style of Vale and the Claude Code settings schema. Use it when a Renovate pull request waits for a manual merge, when Renovate proposes a GSD release in governance/gsd-version or an Axon Framework or Vale update, when the mise lock file pull request is open, when .claude/settings.json needs a field the schema copy lacks, before a phase that designs DCB decisions, and at a milestone start or when a vendored copy is due. | `.claude/skills/update-dependencies/SKILL.md` |
| upstream-contribution | Working details for every text or patch that leaves this repository for an upstream project, on top of ADR-0030. Use it when drafting, reviewing or publishing an upstream issue, comment, forum post or pull request, when answering a maintainer, when planning, sizing or verifying an upstream fix, when triaging local CodeRabbit findings, or when reporting upstream status. | `.claude/skills/upstream-contribution/SKILL.md` |
| verify-before-commit | Verification that every code-changing agent of this repository runs before it commits. Use after editing Kotlin sources, Gradle scripts, build-logic or the documents the architecture rules read, before every commit, before marking a finding fixed or a task done, and when the hook or scripts/lint.sh reports a Vale or typos finding. It maps the touched files to the Gradle check of each module, the architecture suite, the coverage rules and the Qodana gate, forbids suppressions and baselines, says how to wait for a gate and what to report, and orders the fixes of a prose finding. | `.claude/skills/verify-before-commit/SKILL.md` |
| write-codebase-map | How a document of the codebase map is written in this repository, by starting from the committed document, keeping the lines that others rely on and citing the owner of a rule instead of restating it. Use it when a gsd-codebase-mapper writes or updates a map document in /gsd-map-codebase, when a map document is edited by hand, and when the diff of a regenerated map is checked. | `.claude/skills/write-codebase-map/SKILL.md` |
| writing-for-readers | Writing discipline for every text a person reads, told as a story from what the reader knows to what is new instead of a wall of correct terms and analysis. Use it before drafting, rewriting or reviewing an upstream issue, comment, forum post, pull request body or maintainer reply, a README or documentation page, an ADR section for readers or a decision document for the author, and when writing or applying the reader role of a review brief. | `.claude/skills/writing-for-readers/SKILL.md` |
<!-- GSD:skills-end -->

<!-- GSD:workflow-start source:GSD defaults -->

## GSD Workflow Enforcement

Before using Edit, Write, or other file-changing tools, start work through a GSD command so planning artifacts and execution context stay in sync.

Use these entry points:
- `/gsd-fast` for a trivial task inline, with no subagents and no PLAN.md
- `/gsd-quick` for small fixes, doc updates, and ad-hoc tasks
- `/gsd-debug` for investigation and bug fixing
- `/gsd-execute-phase` for planned phase work

Do not make direct repo edits outside a GSD workflow unless the user explicitly asks to bypass it.
<!-- GSD:workflow-end -->

**No deviation from GSD.** Every step goes through the GSD command, workflow or `gsd-tools` verb that covers it. When
GSD has no mechanism for a situation, or a workflow step or one of its guards seems not to fit, stop and ask the author
before doing anything else; an improvised substitute needs the author's explicit approval. Going past a guard that
refuses, even when the way past it looks clear, is a deviation.

<!-- GSD:profile-start -->

## Developer Profile

> Profile not yet configured. Run `/gsd-profile-user` to generate your developer profile.
> This section is managed by `generate-claude-profile` -- do not edit manually.
<!-- GSD:profile-end -->

## Decision Precedence

Where a section between the GSD markers above conflicts with the Key Decisions in `.planning/PROJECT.md` or with
`.planning/REQUIREMENTS.md`, the decisions and requirements win. The Key Decisions and requirements that the generated
sections do not state are CICD-02, GH-05, GH-07, INFRA-09, INFRA-10, INFRA-11 and TEST-18.

## Build Rules

Rules of the build that every plan and change must follow from the start; each has a check that fails the build.

- Java Test Fixtures hold only test helpers that several test suites share, and `checkTestFixtures` fails the build when
  production code consumes them or a module has nothing else
  ([ADR-0058](../docs/adr/0058-test-fixtures-hold-only-test-helpers.md)).
- A shell test starts every repository script it runs (a bash script whose name ends in `.sh` and does not start with
  `test-`), and every copy of one, with `env -i` and an explicit allowlist: a `PATH` of the fakes first and then the
  directory in which `link_tools` of `scripts/lib/tool-links.sh` links the real tools that the test names; a `HOME` and
  a `TMPDIR` in its own temporary directory when the script or a tool it runs reads them; the git isolation pair
  `GIT_CONFIG_NOSYSTEM=1` and `GIT_CONFIG_GLOBAL=/dev/null` when the script runs git; a locale only when a case depends
  on it, with a comment that names the dependency; the variables of the case; nothing else. It never starts one with an
  inherited environment, the `PATH` of its caller or an `env` that only unsets names, because a runner exports
  `GITHUB_*` variables that a workstation lacks, and the two have different tools. The `shell-tests-and-isolation` step
  of `scripts/lint.sh` fails otherwise, in the Lint job and locally.

## Working Rules

Short rules that nearly every session needs. The routing of the knowledge reconciliation decides which rules belong
here ([ADR-0032](../docs/adr/0032-knowledge-reconciliation-before-a-phase-ships.md)).

- **Starting quick tasks.** Start every quick task and batch with `--validate`; a hook refuses a start without the checks
  ([ADR-0060](../docs/adr/0060-quick-tasks-run-with-plan-check-and-verification.md)). Write the task description as the
  end state: what is true when the work is done and how it is proven, not a list of places to edit.
- **Shipping.** `/gsd-ship` ships a verified phase only. A quick-task or docs branch ships through a pull request,
  as `ship-pull-request` says.
- **Branches.** Every change reaches `main` through a pull request. A branch of this repository is named
  `gsd/phase-<N>-<slug>` (GH-06, GH-07), or `governance-success` fails, and a branch of a fork may have any name.
  Rename an `EnterWorktree` branch (`worktree-<name>`) before the first push.
- **No force-push.** Never rewrite a pushed branch of this repository. After a rebase, push the result under a new
  branch name and delete the old remote branch.
- **No `git stash`.** Every worktree of the clone shares one stash stack, so a pop can take another session's changes.
  Set work aside with a temporary commit on the own branch instead.
- **Git in a worktree.** Run each git command on its own, and never hand the human a terminal step: the sandbox
  refuses git mixed with loops, `&&` chains, redirects or `cd`, and git aimed at the main checkout, `!` commands too.
- **Governed paths.** Edit a path that `governance/governed-paths.txt` lists with the file tools, never with a shell
  write, so the hooks of ADR-0015 can ask. When the author declines a prompt, stop and report, never work around it.
- **No half measures.** When a gate fails or a check is flawed, fix the root cause (the check itself when it is wrong)
  and finish. Never offer to ship with a known open item or to defer the fix. The one exception is a wait on someone
  outside the repository, such as forum moderation or a maintainer: it is allowed only as a todo that names the
  condition that brings it back, and unfinished own work never is.
- **Simplest first.** Before showing a change, a plan or a text, compare it with the smallest one that fully meets the
  goal and every other rule of the repository, the coupling and cohesion rule of ADR-0029 included. Every piece beyond
  it needs a failure a user would actually meet; otherwise cut it. Never cut what the goal or a rule needs: a case a
  user meets, a test of promised behaviour, a check that guards a real failure, or a split that gives each artifact one
  purpose.
- **Acceptance criteria.** Acceptance criteria test behaviour where a test can. A grep gate also counts comments and
  KDoc, so a name it forbids stays out of them too. A gate that demands a literal shapes the code to the gate (one
  demanded a thread-pool size literal and forced a magic number), so it is the last resort.
- **Verify after every fix round.** After a code fixer, an executor or your own edit, run the `verify-before-commit`
  checks before the next gate, in the main session too.
- **Lint before every push.** Lint, and run Qodana where it applies, as `verify-before-commit` says.
- **Operating a tool.** Before you drive a tool or an outside system (a bot's pull request, a CI run, a GitHub
  setting), find how the repository documents operating it and do what that says instead of improvising. Before you
  wait for something, check what will make it happen and that it is under way. Wait with the tool's own blocking
  command (`gh pr checks --watch`, `gh run watch --exit-status`) or, for a command that the shell tool runs in the
  background, with the tool's report of its end. Where neither exists, such as for a Renovate rebase, wait with a loop
  that has an upper bound.
- **Captured output.** In zsh `echo` corrupts JSON escapes: pass data with `printf '%s'`, a here-string or a file, and
  check the plumbing before blaming a tool. `status` is read-only in zsh, so a command keeps an exit status under
  another name (for example `rc`).
- **Clean up after the work.** When a task or an upstream pull request ends, remove what it left on the disk, at once
  and without a reminder. Before you delete anything, write down what a record or a summary still needs from it. Then
  make sure that no work exists only there, uncommitted or committed, and that no script, no run in progress and no
  open pull request still uses it. Show the author what you did not provably create instead of deleting it.
- **Generated sections.** Only `generate-claude-md` writes the text between `<!-- GSD:<name>-start ... -->` and
  `<!-- GSD:<name>-end -->` markers. A rule goes outside the markers or into the source of its section
  (`.planning/PROJECT.md`, `.planning/codebase/*.md`, the `description` of a skill's `SKILL.md`), then
  `node .claude/gsd-core/bin/gsd-tools.cjs generate-claude-md` regenerates the file. A skill gets no routing line, and
  Developer Profile stays GSD's placeholder. The `claude-md` lint step and an edit hook enforce this
  ([ADR-0028](../docs/adr/0028-generated-claude-md-sections.md)).
- **Coupling and cohesion.** Every agent, in every kind of work, applies the review questions of
  [ADR-0029](../docs/adr/0029-low-coupling-and-high-cohesion-for-every-artifact.md) to every artifact it
  creates, changes or reviews, program code included. A plan names the owner of each rule it touches.
- **Where a text belongs.** Before you write or move a procedure, a how-to, a rule or a page for people, place it where
  [ADR-0048](../docs/adr/0048-documentation-for-people-and-skills-for-agents.md) says.
