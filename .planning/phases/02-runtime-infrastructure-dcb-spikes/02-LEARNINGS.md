---
phase: 2
phase_name: "Runtime Infrastructure & DCB Spikes"
project: "Axon 5 DCB Courses"
generated: "2026-12-14"
counts:
  decisions: 135
  lessons: 69
  patterns: 66
  surprises: 42
missing_artifacts: []
---

# Phase 2 Learnings: Runtime Infrastructure & DCB Spikes

## Decisions

### Flat Gradle project names mapped to nested directories

The kernel is the Gradle project `:contracts-kernel` at `backend/contracts/kernel`, mapped by `projectDir` in `settings.gradle.kts`. The layout is `backend/contracts/{kernel,commands,events,queries}` plus `backend/{command-service,...}` (D-01).

**Rationale:** Every later module, CI path and serializer references this one layout, so it was fixed before the first module.
**Source:** 02-01-PLAN.md, 02-01-SUMMARY.md

### One `courses.test-suites` convention registers the three JVM test levels

Unit `test`, `componentTest` and `integrationTest` plus `testFixtures` come from one precompiled script plugin, and every suite is wired into `check` (D-15, D-19). Every suite gets JUnit Jupiter at the catalog version, the module, its testFixtures, Kotest assertions and kotest-property, and nothing else (D-21, TEST-14). `componentTest` and `integrationTest` run on one fork (D-22). `check` and `build` run every suite; there is no `quickCheck` (ADR-0010).

**Rationale:** Test levels as Gradle JVM Test Suites give one place for suite wiring and keep unused dependencies out (D-21). Later, quick task 261124-wp3 enabled native access (JEP 472) for every test JVM of this convention, pinned by a `TestSuitesFunctionalTest` probe.
**Source:** 02-01-PLAN.md, 02-01-SUMMARY.md, 02-23-PLAN.md, STATE.md

### Suite order uses `mustRunAfter`, not `shouldRunAfter`

The convention orders `test`, `componentTest` and `integrationTest` with `mustRunAfter`.

**Rationale:** TestKit showed Gradle running `integrationTest` before `test` and `componentTest` in a `check` build with the soft form, because suites iterate in name order. `mustRunAfter` adds no dependency, so running one suite alone still runs only that suite.
**Source:** 02-04-SUMMARY.md

### Entity ID prefixes are private file-level constants

In `Ids.kt` the prefixes `course` and `student` are file-level private constants; `CourseId.PREFIX` is still exposed as a constant for `Tags`.

**Rationale:** A companion object cannot read its own members in its super constructor call (`INSTANCE_ACCESS_BEFORE_SUPER_CALL`).
**Source:** 02-01-SUMMARY.md

### A prefix-less suffix is a valid TypeID

`TypeId.decode` accepts a bare suffix as a valid prefix-less TypeID, so `CourseId.parse` of a bare suffix fails with the wrong-prefix message (`expected 'course', got ''`), not the malformed message.

**Rationale:** The TypeID specification treats the prefix as optional; the typed parser then rejects the empty prefix.
**Source:** 02-01-SUMMARY.md

### TypeID codec shifts a two-long accumulator five bits per character

The 128-bit codec replaces the spike's per-bit loop with a five-bit shift of a two-long accumulator.

**Rationale:** The first-character limit of `7` guarantees nothing is shifted out, so overflow is rejected without per-bit work.
**Source:** 02-01-SUMMARY.md

### `parseOrNull` catches only `IllegalArgumentException`

It never catches `Throwable`, and the codec is fail-closed: every rejection is an `IllegalArgumentException` (T-02-03, ASVS V5).

**Rationale:** Programming errors must not be swallowed by a lenient parse.
**Source:** 02-01-PLAN.md, 02-01-SUMMARY.md

### One shared UUIDv7 generator for `random()`

`TypedIdCompanion.random()` uses a single shared `Generators.timeBasedEpochGenerator()` instance, not one per call. `java-uuid-generator` 5.2.0 is not in any imported BOM, so `:platform` constrains it with an `api` entry.

**Rationale:** One generator keeps UUIDv7 monotonic within the JVM; the platform constraint keeps the version in the catalog.
**Source:** 02-01-PLAN.md

### Own TypeID codec instead of a JVM library; IDEM-04 reworded

The Kotlin TypeID codec is the project's own, verified against the official vectors; TypeScript will use `typeid-js`. REQUIREMENTS.md IDEM-04 was corrected to say this instead of "vetted libraries (maturity verified in Phase 1)".

**Rationale:** No mature JVM TypeID library exists (ADR-0007).
**Source:** 02-23-PLAN.md, 02-23-SUMMARY.md

### TypeID vectors are vendored byte for byte with the upstream commit recorded

The official jetify-com/typeid `valid.yml` and `invalid.yml` (spec v0.3.0, commit 26a84e85491203834ed0d1c3423ba5f679a67114) are copied unchanged, with a `REUSE.toml` override annotation recording Apache-2.0 and the commit. Counts (9 valid, 21 invalid) are asserted.

**Rationale:** An empty or truncated resource must not pass (T-02-02), and the provenance stays traceable for a later re-sync.
**Source:** 02-01-PLAN.md, 02-01-SUMMARY.md

### INFRA-02 "contracts in dedicated modules" is met by module existence

The queries module counts as satisfied while it exists, is wired and is covered by contracts rules, holding no query message; the first query lands with the first query slice (Phase 4). Architecture rules (plan 02-11) force each production message into the module of its kind.

**Rationale:** Flagged, not auto-resolved; the review later kept the empty module on purpose (IN-05 skipped: deliberate scaffolding per D-02, the architecture test requires exactly four contracts modules).
**Source:** 02-01-PLAN.md, 02-01-SUMMARY.md, 02-REVIEW-DISPOSITION.md

### Shared MCP servers pinned as exact mise `npm:` tools

`@upstash/context7-mcp` 4.7.0 and `@playwright/mcp` 0.0.85 are exact pins in `mise.toml`, locked for four platforms (`mise.lock` plus `.mise/locks/` sidecars), and started from the project-scope `.mcp.json` through `mise x -- <binary>` (AIDEV-04, D-42).

**Rationale:** The author chose the plan's versions over the newest release at least seven days old and accepted the exact-pinned alpha Playwright dependency; one pin source follows the `npm:renovate` precedent.
**Source:** 02-02-PLAN.md, 02-02-SUMMARY.md

### `.mcp.json` has no `env` block and no `${` reference

Context7 reads an optional `CONTEXT7_API_KEY` from the user's own environment. The plain `["x","--","<binary>"]` form is used instead of `-C ${CLAUDE_PROJECT_DIR}`.

**Rationale:** An unset variable would reach a server as literal text, a committed file must carry no secret, and mise finds `mise.toml` by walking up from any subdirectory.
**Source:** 02-02-PLAN.md, 02-02-SUMMARY.md

### Project MCP servers are never pre-approved

No `enabledMcpjsonServers` or `enableAllProjectMcpServers` goes into the committed `.claude/settings.json`. IntelliJ and GitHub MCP stay personal (`claude mcp add --scope local`) and are documented only.

**Rationale:** Each user approves the servers in Claude Code themselves.
**Source:** 02-02-PLAN.md, 02-02-SUMMARY.md

### Renovate never automerges the MCP servers

The "Agent tooling (MCP servers): never automerge" rule sits after all three automerge rules and carries a `prBodyNotes` reminder to read the changelog and re-run `claude mcp list`.

**Rationale:** Later rules win, and every Playwright MCP release is a `0.0.N` patch bump that would otherwise automerge.
**Source:** 02-02-PLAN.md, 02-02-SUMMARY.md

### Playwright MCP runs `--isolated`; its output directory is ignored at any depth

Output goes to `.playwright-mcp/`, listed in `.gitignore` without a leading slash.

**Rationale:** `--output-dir` is relative to the server's cwd, so a session started from a subdirectory would write it there.
**Source:** 02-02-PLAN.md, 02-02-SUMMARY.md

### Tag keys are `const val`s derived from TypeID prefixes

`Tags.COURSE = CourseId.PREFIX` and `Tags.STUDENT = StudentId.PREFIX` (D-10). `MessageNamespace.COURSES = "courses"` is the namespace of every `@Event`, `@Command` and `@Query` (D-03). Constants carry no explicit type.

**Rationale:** A tag key cannot drift from its ID, and untyped constants let the acceptance greps match verbatim.
**Source:** 02-03-PLAN.md, 02-03-SUMMARY.md

### Business rejections are values with stable kebab-case codes

`Rejection` is an interface with `val code: RejectionCode`. `RejectionCode` is a value class validated in `init` against `^[a-z][a-z0-9]*(-[a-z0-9]+)*$` (D-05).

**Rationale:** A released code never changes meaning, because API clients and decision records match on it.
**Source:** 02-03-PLAN.md, 02-03-SUMMARY.md

### The Phase 1 sample module is retired once a real Kotlin module exists

`tooling/convention-sample` is deleted (Phase 1 D-22) and every reference is repointed, never dropped: the Qodana `All` exclusion gets `backend/contracts/kernel/build`, `performance.scenarios` targets the kernel `TypeId.kt`, and the governance `boundary_case` lines point to kernel paths with the same ungoverned intent. `docs/adr/0002-codeql-kotlin-analysis.md` stays unchanged as a historical record (D-36).

**Rationale:** The sample existed only until a real module could carry the conventions.
**Source:** 02-03-PLAN.md, 02-03-SUMMARY.md

### JUnit and Kotest test dependencies leave `courses.kotlin-library`

It no longer declares junit-jupiter, junit-platform-launcher or kotest-assertions-core, and the unused `libs` accessor was removed. A module that writes tests must apply `courses.test-suites`. JUnit 6 stays the only runner (TEST-14).

**Rationale:** `courses.test-suites` supplies them to every suite, and no project or TestKit fixture applying `courses.kotlin-library` alone declares tests.
**Source:** 02-03-PLAN.md, 02-03-SUMMARY.md

### `abi_change` benchmark targets the kernel `TypeId.kt`

The `docs/performance.md` row was re-measured (median 448 ms over 5 builds, against 278 ms for the old sample) and the note says the figures are not comparable.

**Rationale:** It is the ABI-visible file with the most fan-out in the only Kotlin module.
**Source:** 02-03-SUMMARY.md

### Kover applied inside `courses.test-suites`, per module only

Kover instruments every suite (TEST-11) with no test-task exclusion, no class filter and no verification rules. The cross-module aggregate, thresholds, exclusions and CI reporting stay with TEST-08 and the CICD-01 coverage clause in Phase 3. ADR-0010 records the rejection of leaving Kover to Phase 3.

**Rationale:** The requirement mapping took precedence over RESEARCH, which had proposed leaving Kover to Phase 3, because TEST-11 is a Phase 2 requirement. Kover adds no suite dependency, so D-21 is untouched.
**Source:** 02-04-PLAN.md, 02-04-SUMMARY.md, 02-23-PLAN.md

### detekt excludes for suite sources, but never for `testFixtures`

`**/componentTest/**`, `**/integrationTest/**` and `**/architectureTest/**` are excluded from `UndocumentedPublicFunction`, `UndocumentedPublicProperty` and `naming.FunctionNaming`; `TooManyFunctions` got the same excludes. `testFixtures` is not excluded, and test classes keep a one-line KDoc.

**Rationale:** Prose test names and undocumented test functions are the convention in suites, and a test class grows with the behaviours it proves; fixtures are consumed by other modules and stay fully checked.
**Source:** 02-04-PLAN.md, 02-04-SUMMARY.md

### Test helpers are published per module through `testFixtures`

The kernel provides `TestIds.courseId(n)`/`studentId(n)`, `Arb.courseId()`/`studentId()` and a `Clock`-driven `ClockedUuidV7Generator` (D-11, D-18, TEST-12), with `testFixturesApi(libs.kotest.property)` exposing the Arb types. Infrastructure singletons live in a separate test-support library (plan 02-07), not in a `testFixtures` variant.

**Rationale:** Shared test helpers belong to the module whose types they build; infrastructure needed across modules is a library of its own.
**Source:** 02-04-PLAN.md, 02-04-SUMMARY.md

### Awaitility, MockK and `AxonTestFixture` are not added in Phase 2

They join with the first tests that need them: MockK and `AxonTestFixture` with the first DCB decisions (TEST-01), Awaitility with the first eventual-consistency test.

**Rationale:** D-21 forbids unused dependencies, and no Phase 2 test waits on eventual consistency.
**Source:** 02-04-PLAN.md

### Third-party skills only as commit-pinned marketplace plugins

Plugins are registered in `.claude/settings.json` under `extraKnownMarketplaces` with `ref` as a full 40-hex SHA and enabled under `enabledPlugins`. Nothing is copied into `.claude/`, updates are deliberate pull requests, and no `autoUpdate` key is written. The project's `spike-findings-axon5-dcb-courses` skill and the ADRs win over third-party guidance (AIDEV-01, D-40).

**Rationale:** Supply-chain control over agent-facing content; one reviewed place per update.
**Source:** 02-05-PLAN.md, 02-05-SUMMARY.md

### Author approved the Axon and Gradle skill plugins at pinned commits

`axoniq-app-development@axoniq` is pinned at 59e7beb6bb487894aeb1294918463af1432bdece and `gradle-skills@gradle-skills` at 00b7790139dff32063976f98334b2a2301b50a9d (tag 1.1.0).

**Rationale:** The author kept the tag commit although the default branch was four commits ahead with CI bumps and notes only.
**Source:** 02-05-SUMMARY.md

### Skills survey verdicts recorded for all nine AIDEV-01 areas

`axoniq-migration` and `axoniq-framework-contribution` were rejected as not applicable; Kotlin skills rejected (JPA and Android only, plus an unpinned remote MCP server); Spring Tools deferred (CDN marketplace not pinnable by commit, runs a language server, ships hooks); community Spring skills rejected as unvetted; Playwright, shadcn and FSD deferred to their phases; GitHub Actions auditors rejected since zizmor and actionlint already gate CI; none found for Paketo and Kotlin idioms.

**Rationale:** Every area gets a recorded verdict so the survey is not repeated blind.
**Source:** 02-05-PLAN.md, 02-05-SUMMARY.md

### Review criteria for every skill candidate

Owner and licence; markdown-only content (no hooks, scripts, MCP or LSP configuration, no runtime downloads); pinned by full commit SHA; no auto-update; what it can read or run; explicit author approval recorded in the pull request.

**Rationale:** A fixed checklist makes each approval comparable and auditable.
**Source:** 02-05-PLAN.md

### Commit SHAs live only in `.claude/settings.json`

`docs/tooling.md` carries no SHAs or version numbers; the inventory rows name `.claude/settings.json (ref)` as their version source.

**Rationale:** One place to update, and the no-version-numbers rule of the docs holds.
**Source:** 02-05-SUMMARY.md

### Only a fixed allow list of `.claude/` files is tracked

These are `.claude/settings.json`, `.claude/CLAUDE.md` and the D-39 `skills/spike-findings-*` exception (AIDEV-03). The GSD installation and `settings.local.json` stay ignored; the project's own skills will live in a repository-local plugin outside `.claude/` (AIDEV-02, Phase 8).

**Rationale:** Personal and installed agent state must not leak into the repository.
**Source:** 02-05-PLAN.md, 02-05-SUMMARY.md

### Contracts take Axon and Jackson annotations as `compileOnly`, the kernel through `api`

Events, commands and queries modules depend on the kernel through `api` and on `axon-messaging`, `axon-eventsourcing` and `jackson-annotations` only through `compileOnly`. Commands do not depend on events (D-02, D-04, D-44).

**Rationale:** Contracts carry framework annotations as compile-time metadata with no runtime framework coupling, and the BFF can use commands without events.
**Source:** 02-06-PLAN.md, 02-06-SUMMARY.md

### `@JsonTypeInfo` on the sealed result type instead of a Jackson mix-in

`SubscribeResult` carries `@JsonTypeInfo(use = SIMPLE_NAME, property = "@type")` itself; the mix-in design is the rejected alternative in ADR-0007 (D-44, T-02-11).

**Rationale:** Polymorphism exists only on sealed result types, there is no default typing, and an unknown `@type` fails.
**Source:** 02-06-PLAN.md, 02-06-SUMMARY.md, 02-23-PLAN.md

### Message names and versions are one-way after the first persisted event

ADR-0007 records explicit names stored as `courses.<Name>#<version>` (for example `courses.CourseCreated#1`).

**Rationale:** Stored events are read back by name and version forever, so a rename after the first persisted event is a migration, not a refactoring.
**Source:** 02-23-PLAN.md

### The shared JSON module knows the kernel only

`:serialization-jackson` depends on `:contracts-kernel` in `main` and uses events and commands only as test dependencies. IDs are written as TypeID strings through `parse`/`toString()`.

**Rationale:** Keeps the D-02 module graph intact. The review later added that ID types are registered as values only (map keys come out as raw UUIDs and cannot be read back; the first ID-keyed map adds `addKeyDeserializer`, and the key form is left to an ADR, tracked as a pending todo).
**Source:** 02-06-PLAN.md, 02-06-SUMMARY.md, 02-REVIEW-DISPOSITION.md, STATE.md

### `RejectionCode` gets an explicit text serializer pair

`RejectionCode` is serialised as bare code text, and a malformed code fails with the value class's own message. The three module-wide serializer helpers are file-private classes rather than anonymous objects.

**Rationale:** Each helper gets KDoc and the module class stays small.
**Source:** 02-06-SUMMARY.md

### `:contracts-queries` exists source-less, with no stand-in type

The fourth D-02 contracts module is wired like its siblings (`courses.test-suites`, kernel `api`, `compileOnly(libs.axon.messaging)`, no Jackson until a query result needs `@JsonTypeInfo`) and holds only a build script until the first query slice.

**Rationale:** It sits under the contracts architecture rules from the start, and `failOnWarning` and sources are never touched to make it green.
**Source:** 02-06-PLAN.md, 02-06-SUMMARY.md

### Container images are catalog entries (tag and digest) delivered to test JVMs as `@Input` system properties

`image-axonserver`, `image-postgres` and `image-ryuk` are full references in the version catalog. A `CommandLineArgumentProvider` (`ContainerImageArguments`) with `@Input` properties passes them to `componentTest` and `integrationTest`, and `TESTCONTAINERS_RYUK_CONTAINER_IMAGE` pins Ryuk (INFRA-09 sub-scope, TOOL-04, T-02-15).

**Rationale:** No test source holds an image literal, and an image change invalidates cached test results.
**Source:** 02-07-PLAN.md, 02-07-SUMMARY.md

### Per-JVM Axon Server singleton in test-support, never the shared holder of `axoniq-testcontainer`

`AxonServerEnvironment` lazily starts one `AxonServerContainer` (`withDevMode(true)`, `withDcbContext(true)`, `withReuse(true)`) per JVM from the catalog image, or uses an external address from `-Pcourses.axonserver.external` (D-18, INFRA-10).

**Rationale:** The library's shared holder hard-codes the floating `:latest` image (RESEARCH Pitfall 12; recorded as UP-0007).
**Source:** 02-07-PLAN.md, 02-07-SUMMARY.md

### The Axon Server digest is the Docker Hub index digest

The digest was resolved from Docker Hub, and `docker inspect` confirmed the container started from the `docker.axoniq.io` name with that digest is the pinned image (assumption A14). The Ryuk tag is 0.14.0, the tag Testcontainers 2.0.5 starts, pinned by its manifest-list digest.

**Rationale:** `docker.axoniq.io` is a pull-through alias of `axoniq/axonserver` and answered the digest probe with 429/401.
**Source:** 02-07-SUMMARY.md

### The command-service Axon configuration is a `ConfigurationEnhancer` registered explicitly

`CommandServiceConfigurationEnhancer` has no `META-INF/services` entry. It registers the Jackson-based `GeneralConverter` and `KotlinTagResolver`; Phase 3 exposes it as a Spring `@Bean` (D-43).

**Rationale:** An enhancer found through service loading would apply to any other service's configuration on the classpath.
**Source:** 02-07-PLAN.md, 02-07-SUMMARY.md

### Sourcing barrier is a non-blocking `CompletableFuture` barrier, not a `CountDownLatch`

Concurrency tests hold every decision at a non-blocking barrier until each has sourced its criteria, assert each unit's outcome (null for commit, the failure for rejection) and read the store back, never a swallowed exception.

**Rationale:** A blocking latch wait could occupy the thread that has to complete the other decision's sourcing.
**Source:** 02-07-SUMMARY.md

### `KotlinTagResolverTest` pins why the custom resolver exists

The test created in 02-07 gained a fifth test showing Axon's `AnnotationBasedTagResolver` tags the raw UUID, while the custom resolver yields TypeID strings. It was extended, not duplicated, although plan 02-08 listed it as a file to create.

**Rationale:** The workaround (UP-0004) needs a test that fails when the default would suffice.
**Source:** 02-08-SUMMARY.md

### Every container singleton has a smoke test, and every smoke test exercises a singleton

`PostgresEnvironment` (component test, `SELECT 1` over JDBC plus image equality) and `AxonServerEnvironment` (integration test, `/actuator/health` or the configured external address) each have a test. `AxonServerEnvironment.httpAddress` is null for an external server.

**Rationale:** No singleton may be unused code (D-21); only the gRPC address of an external server is configured.
**Source:** 02-08-PLAN.md, 02-08-SUMMARY.md

### Integration tests run in their own required CI job

`build` runs `./gradlew build -x integrationTest`, and a parallel `integration-test` job (`contents: read`, `persist-credentials: false`, SHA-pinned actions, no token, no `.env`, no registry login) runs `./gradlew integrationTest`; `ci-success` requires it (D-20). Later, quick task 261125-bha moved the build-logic TestKit suite into a third parallel job `functional-test` as well, and `build` also excludes `:build-logic:functionalTest`.

**Rationale:** A module adding integration tests is picked up without editing `ci.yml`, and the build job gets shorter (about 13.5 to 4-5 minutes after 261125-bha).
**Source:** 02-08-PLAN.md, 02-08-SUMMARY.md, STATE.md

### `GradleFixture` catalog change is an extension function over a public property

A catalog-override parameter of `testSuites` became a public `catalog` property plus a `changeCatalog` extension.

**Rationale:** The proof must change the catalog after a first run, and a 12th member function tripped detekt `TooManyFunctions` (limit 11).
**Source:** 02-08-SUMMARY.md

### Decision capture is one central `EventStorageEngine` decorator on the `@Internal` API

`DecisionCaptureEngine` (spike 001 variant A) is registered at order 0 and records one `DecisionRecord` per command attempt (criteria, sourced events, append condition, marker, appended events with tags, outcome), with no capture code in slices (D-13, ADR-0006). The `@Internal` risk is guarded by `DecisionCaptureIntegrationTest` and UP-0001; ADR-0006 holds the per-slice stamping fallback.

**Rationale:** Variant B on the public store lacks tags and the conflicting event and needed four workarounds, and Axon's own conflict-diagnosing engine misses `CompletionException`. The AxonFramework maintainer later stated that `@Internal` means "may change", not experimental, and that `EventStorageEngine` stays in Axon Framework 5.
**Source:** 02-09-PLAN.md, 02-09-SUMMARY.md, 02-23-PLAN.md, STATE.md

### Conflict retry is a `CommandBus` decorator at `Int.MIN_VALUE + 10`, and no `RetryScheduler` component is registered

`RetryingCommandBus` with a filtering policy retries only `AppendEventsTransactionRejectedException` causes, bounded (10 retries, 5 ms exponential back-off), at `CONFLICT_RETRY_DECORATION_ORDER = Int.MIN_VALUE + 10`, below `DistributedCommandBus` at MIN+50. A grep guard checks the enhancer for `RetryScheduler::class`.

**Rationale:** The decorator wraps the local handling segment and sees the real exception type; a `RetryScheduler` component would add dispatch-side retry on top.
**Source:** 02-09-PLAN.md, 02-09-SUMMARY.md, 02-23-PLAN.md

### `DecisionRecord` holds text and numbers only, not Axon types

`RecordedEvent` carries type, payload text and tags. Phase 2 ships only the `DecisionRecorder` interface; persistence is Phase 3.

**Rationale:** Phase 3 can persist and render records without depending on Axon.
**Source:** 02-09-PLAN.md, 02-09-SUMMARY.md

### Attempt numbering is a bounded counter

`AttemptCounter` forgets a command that ends without a conflict, keeps a conflicting one for its retry and drops the oldest past 10,000 entries.

**Rationale:** Replaces the spike's unbounded map, which was a memory leak.
**Source:** 02-09-SUMMARY.md

### A throwing recorder is logged and swallowed; appends without a `ProcessingContext` pass through

A recorder failure goes to `System.Logger`; appends and sources without a `ProcessingContext` are not captured.

**Rationale:** Capture must never change a decision's outcome, `main` needs no logging dependency, and context-less calls belong to no command attempt.
**Source:** 02-09-SUMMARY.md

### The retry executor is its own component type, `ConflictRetryExecutor`

It is not a `ScheduledExecutorService` and is shut down in the last lifecycle phase.

**Rationale:** No lookup of the JDK type finds it by accident.
**Source:** 02-09-SUMMARY.md

### The capacity harness lives in testFixtures; production code has no command handler in Phase 2

`CapacityHarness` is an annotated handler sourcing through the public `EventStore` and folding the course by hand; `grep -rl '@CommandHandler' backend/command-service/src/main` must print 0.

**Rationale:** Phase 3 owns the real decisions; Phase 2 only proves the infrastructure.
**Source:** 02-09-PLAN.md, 02-09-SUMMARY.md

### Compose image references are only `${VAR}` interpolations of values generated from the catalog

`generateComposeVersions` renders `compose/versions.env` from `image-axonserver` and `image-postgres`; it is committed, and `compose.yaml` includes `compose/infra.yaml` with `env_file: compose/versions.env`. `.env` is never listed as an `env_file` (D-23, INFRA-09).

**Rationale:** One version source, and a fresh clone runs compose without Gradle.
**Source:** 02-10-PLAN.md, 02-10-SUMMARY.md

### One PostgreSQL server with per-service databases and login roles

An init script creates databases and roles `query_service` and `automation_service` with development passwords overridable from `.env`, passed as `psql -v` variables. It runs only on an empty data directory, and the volume is mounted at `/var/lib/postgresql` (PostgreSQL 18 layout, Pitfall 7) (D-24).

**Rationale:** One server is enough locally while each service still owns its database.
**Source:** 02-10-PLAN.md, 02-10-SUMMARY.md

### Published ports bind to 127.0.0.1

**Rationale:** The unauthenticated development Axon Server and the development-password PostgreSQL must not be reachable from the network (T-02-25). colima forwards loopback-bound ports, so no unbound fallback was needed.
**Source:** 02-10-PLAN.md, 02-10-SUMMARY.md

### Optional Platform token is a bare environment entry, documented only as a commented line

Compose passes `- AXONIQ_PLATFORM_AUTHENTICATION` bare, with no init container; `.env.example` carries only `# AXONIQ_PLATFORM_AUTHENTICATION=<environment-id>:<token>` with the 12-hour explanation. Axon Server runs with `AXONIQ_AXONSERVER_STANDALONE_DCB=true` and fixed `hostname: axonserver` (spike 003). ADR-0005 records the 12-hour window (every restart opens a new one) and the options weighed (`env_file` per service, committed empty default rejected, compose profile).

**Rationale:** An absent variable never reaches the container, while an empty value is treated as configured and leaves Axon Server with dead endpoints (spike 004, UP-0006); a double init corrupts the Raft group (D-25 as corrected by D-47).
**Source:** 02-10-PLAN.md, 02-10-SUMMARY.md, 02-12-PLAN.md, 02-12-SUMMARY.md, 02-23-PLAN.md, 02-23-SUMMARY.md

### PostgreSQL healthcheck probes over TCP

`pg_isready -h 127.0.0.1` replaces the plan's socket probe.

**Rationale:** During init the image runs a temporary server on the Unix socket only, so `--wait` could return before the service databases exist.
**Source:** 02-10-SUMMARY.md

### `checkImageReferences` is stricter than the planned regex

A colon followed by digits before the first slash is a registry port, not a tag, so `registry:5000/app@sha256:...` fails as untagged. After review (WR-03, IN-06) the check accepts exactly the form the Renovate image manager reads, with a parity test that reads the regex from `renovate.json5`.

**Rationale:** The planned regex accepted untagged images, and a catalog entry Renovate never matches would silently stop updating.
**Source:** 02-10-SUMMARY.md, 02-REVIEW-DISPOSITION.md

### `GeneratedFileCheck` is generic on purpose

It takes expected text, a committed file and a fix command, failing with "<path> is stale; run <fixCommand>". A missing `compose/versions.env` is reported by Gradle's own `@InputFile` validation.

**Rationale:** Phase 6 reuses it for `.env.example` (INFRA-17).
**Source:** 02-10-PLAN.md, 02-10-SUMMARY.md

### The catalog image lines are duplicated between `generateComposeVersions` and `checkComposeVersions`

A new image needs an `image-*` catalog entry plus one line in each.

**Rationale:** They live in separate precompiled plugins that cannot share a value, and a drift fails the freshness check on the next run.
**Source:** 02-10-SUMMARY.md

### Konsist 1.0.0-beta.1 for architecture rules, no fallback

Konsist 1.0.0-beta.1 is in the catalog and a `:platform` constraint.

**Rationale:** `scopeFromDirectory`, annotation arguments, `slice`, `assertTrue/assertFalse(strict = true)` and `addFailureReason` all work, so the 0.18.1 fallback was not needed.
**Source:** 02-11-PLAN.md, 02-11-SUMMARY.md

### Architecture rules run as a dedicated JVM test suite with declared scanned inputs

`courses.architecture-tests` registers an `architectureTest` suite whose task declares `backend/**`, `tooling/**` and `build-logic/src/functionalTest` as `scannedSources` inputs (RELATIVE path sensitivity), wired into `check` with `dependsOn`.

**Rationale:** An edit that breaks a rule re-runs the suite instead of reusing a cached result (D-17, T-02-22).
**Source:** 02-11-PLAN.md, 02-11-SUMMARY.md

### Every rule asserts `strict = true` on a non-empty scope, backed by a scope sanity test

`ScopeSanityArchitectureTest` proves the kernel, events, commands, serialization-jackson and command-service sources are in scope and that the four contracts module directories each have a `build.gradle.kts`; the source-less `queries` module is proven by directory and build script.

**Rationale:** Konsist rules must not pass vacuously on an empty scope; the placement rule for `Query` bites with the first query slice.
**Source:** 02-11-PLAN.md, 02-11-SUMMARY.md

### Contracts rules: imports checked in `src/main`, Spring rejected everywhere, test-scoped libraries allowed in build scripts

`tools.jackson`, Axon-package and Jackson-annotation-only import rules look at production sources; Spring is rejected in every source set. Build scripts may use `libs.axon`/`libs.jackson` only after `compileOnly(`, `testImplementation(` or `testRuntimeOnly(`; `implementation`, `api`, `runtimeOnly` and `testFixtures*` fail (D-04, D-44). ADR-0009 records the author's acceptance and the caveat that the test-scope allowance is broader than the one package the TypeID vectors test needs.

**Rationale:** `TypeIdVectorsTest` in the kernel legitimately imports a YAML mapper; a mutation run on `queries/build.gradle.kts` proved the build-script rule.
**Source:** 02-11-SUMMARY.md, 02-23-SUMMARY.md

### Container image rule is a comment-stripped text scan

`ContainerImageArchitectureTest` scans text for `DockerImageName.parse("` and `*Container("` with a string-literal first argument (INFRA-09). Known limit: an image string assigned to a variable first is not caught.

**Rationale:** Konsist beta.1 has no call-expression model.
**Source:** 02-11-SUMMARY.md

### TEST-11 suffix rule per source set, with no foreign suffix and block-bodied test functions

A class with `@Test` or `@ParameterizedTest` must end with its suite suffix (`Test`, `ComponentTest`, `IntegrationTest`, `ArchitectureTest`, `FunctionalTest`) and no other suite's suffix; test functions may not have expression bodies (Pitfall 3).

**Rationale:** The suffix shows the suite at a glance, and an expression-bodied test returning a value is silently skipped by JUnit.
**Source:** 02-11-PLAN.md, 02-11-SUMMARY.md

### In-network scenario is proven by a profile-gated `probe` service reusing the Axon Server image

The `probe` service (profile `probe`) checks the actuator health endpoint and the gRPC port from inside the compose network (D-26, D-46).

**Rationale:** The Axon Server image ships `curl`, so no new image is pinned; functional gRPC clients arrive with the Phase 3/6 services.
**Source:** 02-12-PLAN.md, 02-12-SUMMARY.md

### gRPC port probe is an HTTP/2 prior-knowledge curl; every non-zero exit fails

`curl --http2-prior-knowledge` against `axonserver:8124` exits 0 on an open port and 7 on a refused one.

**Rationale:** The planned `telnet://` probe always times out (exit 28) on an open port, so it would have needed special-casing.
**Source:** 02-12-SUMMARY.md

### Compose is linted and smoke-tested in CI with no secrets and read-only permissions

`lint` runs `docker compose config --quiet`. The required job `compose-smoke` starts the stack, runs `ConditionalAppendIntegrationTest` against `localhost:8124`, runs the probe and always tears down with `down -v`, with `contents: read`, `persist-credentials: false`, SHA-pinned actions and no secret other than the Gradle cache key (guarded by a grep count).

**Rationale:** The quick-start stack itself must be proven on every change, not only the Testcontainers path.
**Source:** 02-12-PLAN.md, 02-12-SUMMARY.md

### One Renovate regex manager moves tag and digest in both pin locations

A custom regex manager over `gradle/libs.versions.toml` `image-*` keys and `compose/versions.env` `*_IMAGE` lines captures depName, currentValue and currentDigest. Automerge is disabled, and PostgreSQL is limited to 18.x.

**Rationale:** One PR moves both files, so `checkComposeVersions` stays green; a PostgreSQL major upgrade needs a dump and restore. This closed the lesson of 02-07 to 02-10 that catalog image lines were untracked.
**Source:** 02-12-PLAN.md, 02-12-SUMMARY.md

### Renovate looks Axon Server up on Docker Hub via `overridePackageName`

A package rule maps the dependency to `axoniq/axonserver`, which serves the identical digest.

**Rationale:** `docker.axoniq.io` lists tags but answers every manifest request with 429; the rule is smaller than the planned fallback of switching the catalog reference, so pinned references, the Testcontainers image and `compose/versions.env` stay unchanged.
**Source:** 02-12-SUMMARY.md

### CycloneDX SBOM per module via a convention plugin, never from root or `allprojects`

`courses.licences` applies `org.cyclonedx.bom` to each module through `courses.kotlin-library`, writing `build/licences/bom.json` from runtime classpaths only; `checkDependencyLicences` is registered per module (D-30).

**Rationale:** A root task cannot read other projects' outputs under isolated projects.
**Source:** 02-13-PLAN.md, 02-13-SUMMARY.md

### Licence policy file with fail-closed evaluation and OR/AND semantics

`governance/dependency-licences.json` has `allowed`, `forbidden`, `aliases` and `exceptions`. A component passes if any OR alternative is fully allowed (AND requires all) or an exception matches; a missing, unknown, forbidden-only or malformed licence fails with coordinates and text, sorted by `group:name:version` (D-31).

**Rationale:** A licence gate must fail on anything it cannot classify.
**Source:** 02-13-PLAN.md, 02-13-SUMMARY.md

### Exceptions are per artifact, verbatim licence, with a reason, mirrored in NOTICE

Five Axoniq artifacts (`axonserver-connector-java`, `axon-server-connector`, `axoniq-distributed-messaging`, `axoniq-framework-bom`, `axoniq-testcontainer`) carry the SBOM licence name "Axoniq Terms of Service". A pattern, blank text or blank reason makes the policy invalid, an alias to a forbidden licence is invalid, and `checkNotice` fails when an exception artifact or the terms URL is missing from NOTICE (T-02-33).

**Rationale:** No family-wide exemption; every exception is visible and justified to readers of NOTICE. UAT test 3 confirmed the Axoniq wording.
**Source:** 02-13-PLAN.md, 02-13-SUMMARY.md, 02-UAT.md

### No JNA or logback exception; dual-licensed components pass via a permissive alternative

JNA (Apache-2.0 next to LGPL), logback (EPL-2.0 next to LGPL) and `jakarta.annotation-api` (EPL-2.0 next to GPL with classpath exception) pass by the OR rule. The aliases list is empty.

**Rationale:** Confirmed RESEARCH A4; CycloneDX normalises licences to SPDX ids.
**Source:** 02-13-SUMMARY.md

### Project dependencies are recognised by the `?project_path=` purl qualifier, not by group

The check skips components whose purl carries `?project_path=`.

**Rationale:** Project modules appear in SBOMs as unlicensed components; a group-based `firstPartyGroups` exemption was tried and dropped as too close to the prohibited family-wide exemption and not working in fixtures.
**Source:** 02-13-SUMMARY.md

### CICD-09 is split, and npm developer tools are outside the licence check

The JVM half lands in Phase 2 and the npm half joins the same policy file in Phase 5. The mise-pinned Context7 and Playwright MCP servers and Prettier via Spotless are neither shipped nor linked, so the AIDEV-04 approval gate and `docs/tooling.md` cover them; the note sits in the Notes section of `docs/tooling.md` with a CycloneDX row. The index half of UPS-02 is likewise Phase 5.

**Rationale:** The licence check governs what ships; developer tools have their own approval gate (D-30, ADR-0012).
**Source:** 02-13-PLAN.md, 02-13-SUMMARY.md, 02-20-PLAN.md, 02-20-SUMMARY.md, 02-23-PLAN.md

### One implementation per environment check: shell for bootstrap, Gradle for the rest

`doctor.sh` keeps only what must run before Gradle or what Gradle does not own (mise, tools, Java presence, Docker, GSD, MCP, token, colima, Claude Code) and delegates to `./gradlew doctor --continue`, a lifecycle task over `:verifyNodeVersion`, `:verifyShfmt`, `:verifyTaplo`, `:checkDaemonJvm` and `testcontainersProbe` by task path. A grep guard forbids version probes in the script (D-27, D-48).

**Rationale:** No check is implemented twice, and isolated projects allow task-path dependencies.
**Source:** 02-14-PLAN.md, 02-14-SUMMARY.md

### doctor is read-only and never prints secrets

Only the presence and emptiness of `AXONIQ_PLATFORM_AUTHENTICATION` are tested, with `awk` printing one state word; `.env` is never cat'ed or sourced, and `~/.gsd/defaults.json` is listed by key name only. An empty token definition fails, an absent one warns about the 12-hour window (T-02-34, T-02-36).

**Rationale:** Diagnostic output reaches terminals and CI logs.
**Source:** 02-14-PLAN.md, 02-14-SUMMARY.md

### GSD installation integrity via a pinned version file and manifest hashes

`governance/gsd-version` is compared with the manifest version, and every `.claude/gsd-file-manifest.json` entry is verified by SHA-256. Modified hooks are named as hooks, missing and unexpected files fail, only `hooks/package.json` and `scripts/changeset/README.md` may be unlisted, and a missing manifest fails with the pinned reinstall command (AIDEV-07, T-02-35). `--ci` skips it. After review (WR-05) the pin must match a plain version before the fix command is built.

**Rationale:** A tampered or drifted agent installation must be detectable, and no unvalidated text reaches a copy-paste command.
**Source:** 02-14-PLAN.md, 02-14-SUMMARY.md, 02-REVIEW-DISPOSITION.md

### Local-only checks report `skip` in `--ci`; the tracked-`.claude` check always runs

In CI, gsd, gsd-defaults, mcp, platform-token, colima and claude-code report `skip`, while `claude-tracking`, docker, image-store and Testcontainers settings still run (D-29). `CLAUDE_CODE_MIN_VERSION` lives only in `doctor.sh`.

**Rationale:** CI has no local agent installation, but the tracked-file rule (AIDEV-03) holds everywhere.
**Source:** 02-14-PLAN.md, 02-14-SUMMARY.md

### `doctor.sh` runs Gradle through `mise x --` when mise exists

**Rationale:** This puts the pinned Node and formatter binaries on the build's PATH even in a shell where mise is not activated.
**Source:** 02-14-SUMMARY.md

### TOOL-04: colima is verified, Docker Desktop is documented only

The verified colima setup is `tc.host=unix:///var/run/docker.sock`, explicit `network.dns` and `containerd-snapshotter: false`, with `DOCKER_HOST` and `TESTCONTAINERS_*` overrides as alternatives; Ryuk stays enabled with its image pinned. Docker Desktop relies on Testcontainers' automatic detection. UAT test 6 recorded the Docker Desktop run as skipped, and the verification carries it as an author-accepted override while REQUIREMENTS.md keeps TOOL-04 Pending.

**Rationale:** Docker Desktop is not installed on the author's machine and the author declined installing it (2026-11-23, confirmed 2026-11-25).
**Source:** 02-14-PLAN.md, 02-14-SUMMARY.md, 02-UAT.md, 02-VERIFICATION.md

### Spotless `misc` target covers hand-written plain-text files

`.env.example`, `NOTICE` and `governance/gsd-version` get whitespace and final-newline checks only, with no licence header step, proven by a probe that appends trailing whitespace.

**Rationale:** The aggregate `**` annotation in `REUSE.toml` covers them, and a header would break comparing `governance/gsd-version` with the manifest version.
**Source:** 02-14-PLAN.md, 02-14-SUMMARY.md

### Hand-written front-matter subset parser, no YAML library, fail closed

`FrontMatter` accepts only flat `key: scalar` and one-line `key: [a, b]` with bare or double-quoted strings, `true`, `false`, `null`; nesting, block scalars, anchors, single quotes, duplicate keys, indented lines and a missing closing `---` fail with `file:line: unsupported front matter: reason` (T-02-38). The ADR check reuses it. Quick task 261125-mwg later taught it multi-line front matter lists, after Prettier-wrapped `upstream:` lines broke it.

**Rationale:** A small, explicit grammar is safer than a general YAML parser for governance input (ToolingTableCheck precedent).
**Source:** 02-15-PLAN.md, 02-15-SUMMARY.md, STATE.md

### Upstream records validated strictly beyond the minimum

`checkUpstreamRecords` enforces eight required keys, `id` `^UP-[0-9]{4}$` matching the file number, file name `NNNN-<slug>.md`, five statuses, date format, six required sections and duplicate ids naming both files, plus unknown keys, empty sections and a missing or mismatched `# UP-NNNN: <title>` heading.

**Rationale:** The template is the one canonical shape.
**Source:** 02-15-PLAN.md, 02-15-SUMMARY.md

### Status lifecycle and two-way marker consistency; `wont-fix` keeps its markers

A `reported` record needs a non-empty `upstream` list and a non-null `reported` date. A record with `workaround: true` and status `open`, `reported`, `fixed-upstream` or `wont-fix` needs at least one marker; a `workaround-removed` or `workaround: false` record has none; every marker names an existing record (D-45, UPS-01, UPS-02).

**Rationale:** Records and code cannot drift apart in either direction.
**Source:** 02-15-PLAN.md, 02-15-SUMMARY.md

### An `UPSTREAM:` marker counts only directly after a comment opener

Openers are `//`, `/*`, `*`, `#`, `<!--`, `--`, followed by `UPSTREAM: UP-` plus exactly four digits and a word boundary; `UP-00010`, `UP-0001x`, a missing space and lower-case ids fail, and a marker outside a comment is ignored.

**Rationale:** The check's own message strings and prose must not become markers; ignoring non-comment text is stricter in the safe direction.
**Source:** 02-15-PLAN.md, 02-15-SUMMARY.md

### Upstream index is a site-ready build report; scan excludes are shared

The index `build/reports/governance/upstream-index.md` has one row per record sorted by `id` and is regenerated by every `check`; Phase 5's site takes it as input (UPS-02 split), and `docs/upstream/` holds only real records (D-37). The scanner skips `docs/upstream/**`, `docs/templates/**`, `.planning/**`, `.claude/**` and build output through one `scanExcludes` value shared with `checkBuildScripts`.

**Rationale:** No committed generated file to go stale, and the two scanners cannot drift.
**Source:** 02-15-PLAN.md, 02-15-SUMMARY.md

### Templates carry the lifecycle, product-key and publication guidance

`docs/templates/upstream-record.md` explains the lifecycle (`open`, `reported`, `fixed-upstream`, then `workaround-removed` or `wont-fix`), that products without a pinned key never match the dependency-update advisory, and that drafts are published only after explicit author approval (UPS-03). `upstream-issue.md` is a minimal-reproduction skeleton with no private data (GH-12).

**Rationale:** The rules travel with the record shape instead of living in memory.
**Source:** 02-15-PLAN.md, 02-15-SUMMARY.md

### Record every Axon and tooling defect as an upstream record with a code marker

Each defect gets a `docs/upstream/UP-NNNN` record (front matter, six sections, removal criteria, a concrete verification), and every workaround site carries an `UPSTREAM: UP-NNNN` comment. Records without a workaround (UP-0005, UP-0013) have no marker. Plans 02-16 and 02-17 split the ids (UP-0001..0005, 0007, 0013 versus UP-0006, 0008..0012) so they merge in either order.

**Rationale:** ADR-0013; `checkUpstreamRecords` enforces both directions in `check`.
**Source:** 02-16-PLAN.md, 02-16-SUMMARY.md, 02-17-PLAN.md, 02-17-SUMMARY.md

### UP-0001 asks AxonIQ for a public decision-capture extension point

The record and its draft request a public hook so the `@Internal` `EventStorageEngine` is only a temporary dependency. The author later decided (2026-11-24) to contribute pull requests after the Phase 2 PR: first #5326 (UP-0001) as an opt-in decorator definition, then #5328 (UP-0004, Kotlin-aware tag resolver), working in a fork outside the repository and removing workarounds only after a release.

**Rationale:** The internal SPI "may change"; a public seam lets the command service drop its decorator.
**Source:** 02-16-PLAN.md, STATE.md

### UP-0005 links an existing upstream issue instead of a draft

AxonFramework#3761 (value class for `@TargetEntityId`, open since 2025-10-08) is a true duplicate, so the record is `reported` with that issue's opening date and no draft; the extra findings became only a possible comment. `workaround: false` for now; Phase 3 entities register with the `UUID` id type, then set `workaround: true` and add markers.

**Rationale:** No duplicate report upstream.
**Source:** 02-16-PLAN.md, 02-16-SUMMARY.md

### UP-0013 pins the misleading signal to the v1 endpoint and targets the forum

`GET /v1/public/context` reports `dcbContext: false` while `/v2/contexts` reports `true` for the same context, confirmed on a throwaway Axon Server 2026.1.8. The project proves DCB functionally (INFRA-04 test).

**Rationale:** Axon Server has no public tracker, so the draft targets the AxonIQ forum or support.
**Source:** 02-16-PLAN.md, 02-16-SUMMARY.md

### UP-0003 draft goes to axoniq-framework, not AxonFramework

**Rationale:** The connector in `AxonIQ/axoniq-framework` converts the remote error and drops its type; the retry placement lives in AxonFramework and is cited in the record.
**Source:** 02-16-SUMMARY.md

### Markers name concepts, not forbidden class names

The UP-0007 marker in `AxonServerEnvironment` names the shared holder of `axoniq-testcontainer` by concept; the UP-0002 marker moved from the class to the `diagnose` function.

**Rationale:** Plan 02-07's gate keeps that class name out of the file, and a marker sits on the line it explains.
**Source:** 02-16-PLAN.md, 02-16-SUMMARY.md

### UP-0012 is `fixed-upstream`, with the workaround kept at first

moby/moby#52193 was closed as completed on 2026-11-16 (fix in moby#53615, Docker 29.9.0). The record kept `workaround: true` and markers, with removal requiring engine 29.9.0 or newer everywhere; that the fix covers the Paketo noble run image is likely but unverified. Superseded later: quick task 261124-uwn removed the UP-0012 workaround, and 261125-a09 made doctor warn for the containerd image store below Docker 29.9.0 (review WR-01).

**Rationale:** Removal criteria are tied to the engine version actually installed, not to the upstream fix date.
**Source:** 02-17-SUMMARY.md, STATE.md, 02-REVIEW-DISPOSITION.md

### UP-0010 names two unseparated candidate causes

Kotlin 2.4.21 outside the CodeQL extractor range, and Isolated Projects forcing the configuration cache; removal criteria are copied from ADR-0002 and made observable. Superseded by 02-26: the bundle check showed the Kotlin range already covered, so the remaining suspect is the Isolated Projects interaction.

**Rationale:** The plan's single-cause wording hid the first cause.
**Source:** 02-17-PLAN.md, 02-17-SUMMARY.md, 02-26-SUMMARY.md

### Extra marker sites where a workaround lives in two places

UP-0012 (the image-store check and the snapshotter test in the colima check) and UP-0010 (the matrix entry and the `languages` setting) each got a second marker, listed in the record's Workaround section.

**Rationale:** Every location of a workaround must be found when it is removed.
**Source:** 02-17-SUMMARY.md

### Marker edits to governed config files are comment-only

`compose/infra.yaml`, `.env.example`, `scripts/doctor.sh`, `build-logic/build.gradle.kts`, `mise.toml` and `.github/workflows/codeql.yml` changed only by comments, verified by actionlint, zizmor, `test-doctor.sh`, `docker compose config` and the build. The phase PR needs the `governance-approved` label.

**Rationale:** Comment-only edits keep governed behaviour unchanged and reviewable.
**Source:** 02-17-PLAN.md, 02-17-SUMMARY.md

### The dependency-update advisory is advisory, not blocking

The `upstream-records` CI job maps changed version keys to records with status `open`, `reported` or `fixed-upstream` and prints removal criteria to the job summary and as warnings. It never fails on a match, posts no comment, uses `contents: read` and runs on every change (UPS-04, D-32). Products `colima` and `docker` and statuses `workaround-removed` or `wont-fix` never match.

**Rationale:** The human reviewer decides whether a workaround can go. Review IN-04 later added a doctor listing of `fixed-upstream` records whose markers remain, with their removal criteria.
**Source:** 02-18-PLAN.md, 02-18-SUMMARY.md, 02-REVIEW-DISPOSITION.md

### Changed keys are compared as base-versus-head value maps, not diff lines

`[versions]` of the catalog, `[tools]` of `mise.toml`, the wrapper (`gradle`), `.java-version` (`java`), `.nvmrc` (`node`) and workflow action pins (`action:<owner>/<repo>`) are parsed per revision.

**Rationale:** Moved lines and comment edits are not changes.
**Source:** 02-18-PLAN.md, 02-18-SUMMARY.md

### The advisory reads records from the head revision and skips an unusable base

Records come from `git show` of the head revision. A base missing from the checkout (force push) or all zeros skips with exit 0; only usage errors, an unresolvable head and an unreadable record exit 2.

**Rationale:** A record added or removed in the same change is judged as merged, and the job sits under the required `ci-success`.
**Source:** 02-18-SUMMARY.md

### Every summary line of the advisory carries a prefix; annotations are escaped

Each record line gets a heading, bullet or quote prefix; `%`, CR and LF are escaped in annotations, and the title property also escapes `:` and `,` (T-02-42).

**Rationale:** Record text cannot start a workflow command even in standard-output mode.
**Source:** 02-18-PLAN.md, 02-18-SUMMARY.md

### One MADR 4 ADR template with front matter, enforced by `checkAdrs`

`docs/templates/adr.md` has `status`, `date`, `decision-makers` and optional `consulted`, `informed`; Considered Options is mandatory, Decision Drivers, Pros and Cons and More Information optional. `checkAdrs` is cacheable, in `check`, reuses `FrontMatter` (D-33, D-34, D-38), and also rejects unknown keys, empty required sections, self-supersession, number `0000` and non-conforming file names, each pinned by a TestKit case (24 tests).

**Rationale:** Mirrors the strictness of `checkUpstreamRecords`; otherwise malformed records would pass as valid.
**Source:** 02-19-PLAN.md, 02-19-SUMMARY.md

### ADR-0001..0004 were normalised structurally only

Status, date and decision-makers are byte-identical, the minimal-record note is gone, and text moved verbatim into template sections; re-enable and revisit criteria go under `## More Information`, and `### Confirmation` is reserved for how compliance is checked (D-36). UAT test 4 accepted the rewritten Considered Options.

**Rationale:** Accepted ADRs are not rewritten; only options the ADR already described were listed.
**Source:** 02-19-PLAN.md, 02-19-SUMMARY.md, 02-UAT.md

### Doc-page and Event Modeling slice templates complete the five GH-12 templates

`docs/templates/doc-page.md` and `event-model-slice.md` (Mermaid `eventmodeling` skeleton, Given/When/Then, consistency boundary, rejection codes) join the adr and upstream templates. Use by project skills is deferred to Phase 8 (AIDEV-02), carried as a deferred item in the verification.

**Rationale:** Every recurring document has one canonical shape before the content arrives.
**Source:** 02-19-PLAN.md, 02-19-SUMMARY.md, 02-VERIFICATION.md

### The licence gate's convention plugin is governed, with one stated exception

`courses.licences.gradle.kts` is a governed path with exactly one `Edit` ask rule; the header of `governed-paths.txt` states this as the one exception to "module convention plugins stay outside". The applying line in `courses.kotlin-library` stays outside.

**Rationale:** It registers a per-module governance check, so editing it could switch the gate off. (Quick task 261124-hbh later governed `courses.kotlin-library` too.)
**Source:** 02-20-PLAN.md, 02-20-SUMMARY.md, STATE.md

### CI names `checkDependencyLicences` on the existing build step

`./gradlew build checkDependencyLicences -x integrationTest` makes Gradle fail with "Task not found" if no module registers the gate.

**Rationale:** Dropping the plugin line fails CI instead of skipping the gate; D-20 is intact (no new job, no second run).
**Source:** 02-20-PLAN.md, 02-20-SUMMARY.md

### `config/detekt/**` is governed as a glob

One `Edit(/config/detekt/**)` ask rule covers the rule set and any baseline added later; the ask list grew from 55 to 57.

**Rationale:** An edit to the detekt rule set alone can switch rules off while `detekt` still passes.
**Source:** 02-20-PLAN.md, 02-20-SUMMARY.md

### Author approved the per-agent `agent_skills` mapping

`project-and-plugins` (2026-11-23, D-41): the spike-findings skill goes to planner, executor, phase-researcher, pattern-mapper, code-reviewer and verifier; `axoniq-app-dev` to planner, executor and researcher; `gradle-best-practices` to planner, executor and code-reviewer; `gradle-wrapper-upgrade` is not mapped. Config and policy carry the identical value, and ADR-0004 records the table, reasons, approval and caveats.

**Rationale:** Each agent gets only the guidance relevant to its role.
**Source:** 02-21-PLAN.md, 02-21-SUMMARY.md

### Only approved drafts leave the repository

Five drafts were published after the author's "all five" approval: UP-0001, 0002, 0004 (AxonFramework#5326, #5327, #5328) and UP-0003, 0007 (axoniq-framework#811, #812). UP-0010 and UP-0011 were held back; UP-0005 (existing issue) and the forum drafts UP-0006 and UP-0013 stayed; UP-0008, 0009 and 0012 were not published. After filing, only the "Not published" sentence became "Published as <URL> on 2026-11-23."; the draft title and body, the published text, stay unchanged.

**Rationale:** UPS-03; the reproductions of UP-0010 and UP-0011 were not re-verified on a clean setup.
**Source:** 02-22-PLAN.md, 02-22-SUMMARY.md

### Record every significant Phase 2 decision as a MADR ADR (0005-0014)

Ten ADRs record four spike outcomes (licence and token, decision capture, TypeID/tags/serialization/message names, buildpacks) and six implementation decisions (layout, test levels, local runtime and doctor, licence policy, upstream records, AI tooling). Each cites CONTEXT decision IDs, spike READMEs and upstream records, lists only options actually weighed, and names the check that confirms it. Later ADR-0015 (governance hooks) and ADR-0016 (CI dependency downloads) joined, giving 16 ADRs at verification.

**Rationale:** DOC-03 and ROADMAP success criterion 4: Phase 3 builds on recorded, checkable decisions.
**Source:** 02-23-PLAN.md, 02-23-SUMMARY.md, 02-VERIFICATION.md

### ADR front matter decision-makers is a plain list

`decision-makers: ["repository author"]`, with decision IDs in More Information.

**Rationale:** The front-matter parser accepts only one-line lists of plain strings.
**Source:** 02-23-SUMMARY.md

### ADR-0014 pins approved AI tooling and defers the `agent_skills` mapping to ADR-0004

Approved Context7 and Playwright MCP versions, plugin SHAs and the `claude-code@latest` cask are recorded where approval is the decision; version sources stay `mise.toml`, `.claude/settings.json` and the catalog.

**Rationale:** The ADR records the approval; the files remain the single source of versions.
**Source:** 02-23-SUMMARY.md

### CI Gradle steps retry once on Gradle's HTTP 429 message only

`scripts/ci/retry-on-rate-limit.sh` reruns a failed command exactly once after a delay (default 60 s), only when merged output contains `Received status code 429 from server`; the second result is final. Review fixes: `LC_ALL=C` prefixes only the 429 grep (WR-01) and the announcement is host-neutral (IN-02). Quick task 261125-mwg replaced the five copied mirror steps by one composite action (IN-04).

**Rationale:** Chosen over Gradle's internal `org.gradle.internal.network.retry.*` properties (unsupported, renamed before) and a trailing mirror (Gradle does not move on after a repository is disabled).
**Source:** 02-24-PLAN.md, 02-24-SUMMARY.md, 02-REVIEW-DISPOSITION.md, 02-VERIFICATION.md

### Qodana stays outside the retry wrapper

A 429 inside Qodana still fails that job (residual).

**Rationale:** Qodana runs Gradle in its own container, a retry would repeat an analysis of up to 60 minutes, and its cache is restored from main.
**Source:** 02-24-PLAN.md, 02-24-SUMMARY.md

### `scripts/ci/**` is a governed path

Added to `governance/governed-paths.txt` with an `Edit(/scripts/ci/**)` ask rule, so pull requests need `governance-approved`.

**Rationale:** The launchers required jobs run are governed (author decision of 2026-11-24).
**Source:** 02-24-PLAN.md, 02-24-SUMMARY.md

### Cache policy kept: `cache-provider basic` and `cache-read-only` on pull requests

No `allowInsecureContinueWhenDisabled` and no repository declaration changes.

**Rationale:** Author decision of 2026-11-25, with a cache-poisoning rationale recorded in `ci.yml`.
**Source:** 02-24-PLAN.md, 02-31-PLAN.md, 02-31-SUMMARY.md

### doctor reads install records instead of running `claude plugin list`

The `claude-plugins` check reads `${CLAUDE_CONFIG_DIR:-$HOME/.claude}/plugins/installed_plugins.json` (format version 2); a format change becomes one warning pointing to `claude plugin list --json`.

**Rationale:** doctor must stay read-only, and a CLI start can write Claude Code state.
**Source:** 02-25-PLAN.md, 02-25-SUMMARY.md

### Install-record matching rules for plugins

A user-scope record counts everywhere; project or local records count only when `projectPath` (symlinks resolved) equals the checkout or the main worktree of its repository; another project's record never counts. Every `enabledPlugins` key is validated against `<plugin>@<marketplace>` and a malformed key fails without being echoed (T-02-66).

**Rationale:** Install state must be judged for this clone, and untrusted keys are never printed.
**Source:** 02-25-PLAN.md, 02-25-SUMMARY.md

### Docs say enabling a plugin is not installing it

Each contributor runs `claude plugin install <id> --scope project` once per clone in the main checkout, then `/reload-plugins`; `docs/tooling.md` verdicts change from "Installed" to "Approved ... install once per clone". ADR-0004's first caveat was reworded without changing status, date or decision.

**Rationale:** Closes UAT gap G-02-2; accepted ADRs are not rewritten (per 02-19).
**Source:** 02-25-PLAN.md, 02-25-SUMMARY.md, 02-UAT.md

### UP-0010 stays open and the CodeQL workflow is untouched

The bundle check is recorded in the record, and the second removal criterion (a throwaway `workflow_dispatch` run with bundle 2.27.6) needs separate approval. The stale marker text in `codeql.yml` was fixed later by quick task 261125-mwg (review IN-03, comment lines only).

**Rationale:** The author agreed not to publish it for now.
**Source:** 02-26-PLAN.md, 02-26-SUMMARY.md, 02-REVIEW-DISPOSITION.md

### UP-0011 is not reported upstream (option none)

The record stayed byte-identical with status open; closing it, removing the colima doctor check and the explicit `network.dns` workaround are separate author decisions. Review IN-01 (2026-11-25) then made 261125-mwg reword UP-0011, ADR-0008, `docs/tooling.md` and the doctor marker to say the stall was observed once and not reproduced on a clean profile.

**Rationale:** The stall did not reproduce in three clean-profile variants, and the author assessed it most likely came from a nuance of the author's own DNS settings.
**Source:** 02-27-PLAN.md, 02-27-SUMMARY.md, 02-REVIEW-DISPOSITION.md, 02-VERIFICATION.md

### UP-0006 recorded as reported with the draft kept as the published text

Forum topic 6851 was public on 2026-11-25; the published first post matched the draft apart from wrapping, and only the title gained an `Axon Server 2026.1.8:` prefix. The workaround flag and markers stay until a fixed Axon Server release meets the removal criteria; AxonIQ maintainers later promised fixes for UP-0006 and UP-0013 in the next Axon Server release.

**Rationale:** The record must hold the text that is really public.
**Source:** 02-28-PLAN.md, 02-28-SUMMARY.md, STATE.md

### UP-0013 posted as a new topic linking the earlier EAP1 mention

Topic 6853 links the unanswered 2025.2.0-EAP1 reply (topic 6177) instead of replying there. The author typed and submitted the post himself.

**Rationale:** That mention is an unanswered reply to a release announcement; the ADR-0013 forum rule requires the author's own typing.
**Source:** 02-29-SUMMARY.md

### Forum publication follows the UPS-03 and ADR-0013 posting rule

Nothing is posted without the author's explicit approval of the final text; the composer is never filled in one automated action (the author types, or text is typed slowly), and a private-data scan runs first. The orchestrator uses an isolated Playwright profile so the author signs in afresh and nothing persists. Quick task 261125-k0a recorded the Discourse rule (trust-level-0 typing-speed moderation) in ADR-0013 and the upstream issue template.

**Rationale:** UAT test 5 asked the agent to publish ("If it is not done, do it yourself") within the approval rule; a new forum account is moderated by typing speed.
**Source:** 02-29-PLAN.md, 02-29-SUMMARY.md, 02-UAT.md, STATE.md

### Push only after the evidence run concludes, plain fast-forward, with the author's consent

Plan 02-30 requires the same-SHA re-run to finish first, forbids force-push and runs every lint-job step locally before pushing.

**Rationale:** A push cancels in-progress PR runs (`cancel-in-progress`), which would destroy the evidence.
**Source:** 02-30-PLAN.md, 02-30-SUMMARY.md

### CI-only Maven Central mirror first, through an init script

Google's mirror goes first in `pluginManagement` and `dependencyResolutionManagement` of every build via `beforeSettings`, with the Plugin Portal added back behind it (the implicit default disappears once the list is not empty). Rejected: `allowInsecureContinueWhenDisabled`, Gradle internal retry properties, writing caches from PRs or the enhanced cache provider, and the mirror in settings files.

**Rationale:** Author decision of 2026-11-25. It goes first, not as a fallback, because Gradle does not move on after a 429 or 5xx; settings files would change local builds and Renovate.
**Source:** 02-31-PLAN.md, 02-31-SUMMARY.md

### Mirror trust position accepted and recorded in ADR-0016

The mirror is an additional, unverified source until dependency verification (CICD-05, Phase 6); integrity rests on HTTPS and the operator, as for Maven Central today, and same-host `.sha1` files catch corruption only. A mirror 5xx fails the build without retry.

**Rationale:** Outage risk is lower than Maven Central's per-IP limit; verification metadata will later cover mirrored artifacts with no mirror-specific entry.
**Source:** 02-31-PLAN.md, 02-31-SUMMARY.md

### Install the init script into the runner's `init.d`, not via `--init-script`

The same command and content in all five Gradle jobs put the file in `${GRADLE_USER_HOME:-$HOME/.gradle}/init.d/`.

**Rationale:** The doctor job runs Gradle inside `scripts/doctor.sh --ci` and the wrapper reruns whole commands, so `init.d` reaches every invocation without changing doctor.sh; identical content keeps the configuration-cache fingerprint, so entries restored from main stay reusable.
**Source:** 02-31-PLAN.md, 02-31-SUMMARY.md

### Renovate ignores `scripts/ci/**`

Added to `ignorePaths`, repeating the `:ignoreModulesAndTests` preset paths; occurrences of the mirror URL dropped from 37 to 0 with the dependency count unchanged at 196. Quick task 261125-mwg later scoped the exclusion to the gradle manager and removed the stale preset copy (review IN-04).

**Rationale:** Renovate's gradle manager treated the init script as a Gradle file and added the mirror URL to registry URLs of other package files.
**Source:** 02-31-SUMMARY.md, 02-REVIEW-DISPOSITION.md

### Fix every Qodana finding without suppressions or a baseline

Quick tasks 261123-p1u and 261123-rzt fixed all 45 plus 4 Qodana findings on the Phase 2 branch, confirmed at 0 problems.

**Rationale:** The project rule forbids suppressions, baselines and relaxed gates.
**Source:** STATE.md

### Governance hooks: the edit hook stops asking inside verified agent worktrees, the merge hook asks once

Quick task 261124-dvp (ADR-0015). Review findings CR-01 and WR-04, WR-07..WR-09 then hardened the merge hook (shell option clusters parsed as bash does, quote-split `merge`, pipes, here-strings, `env -S`, `sudo`, non-heredoc `<<`), with residual risks listed in ADR-0015; IN-08 made doctor fail on git older than 2.36, which the hooks need.

**Rationale:** Agent worktrees need unattended edits, while governed files must still reach the main checkout only with the author's consent.
**Source:** STATE.md, 02-REVIEW-DISPOSITION.md

---

## Lessons

### Spotless's licence-header step deletes a comment above the first statement

A file-level comment at the top of `courses.test-suites.gradle.kts` was deleted by `spotlessApply`; in 02-31 the init script's explanation was deleted the same way, because the `kotlinGradle` target replaces every comment above the first non-comment line.

**Context:** Convention-file explanations go below the `plugins` block; the init script's explanation sits below the `@Suppress` annotation.
**Source:** 02-01-SUMMARY.md, 02-31-SUMMARY.md

### Formatters rewrap text, so `spotlessApply` is part of every task

ktfmt wrapped `project(...).projectDir = file(...)` when a layout comment followed it, which would have failed a one-line acceptance grep, and KDoc re-wrapping failed `spotlessCheck` in plan 03; formatter failures also hit `CoursesJsonModule.kt` and `queries/build.gradle.kts`. Prettier rewrote reference link definitions onto one line, collapsed single-element JSON arrays and re-wrapped tables; Spotless widened the whole tooling table when one row got wider.

**Context:** Place layout comments above `include(...)`, run `spotlessApply` before every check, and read whole-table diffs as formatter output.
**Source:** 02-01-SUMMARY.md, 02-03-SUMMARY.md, 02-06-SUMMARY.md, 02-16-SUMMARY.md, 02-20-SUMMARY.md, 02-21-SUMMARY.md

### A bare TypeID suffix is a valid prefix-less TypeID, so a test expectation was wrong

The first malformed-input test expected `Malformed TypeID '` for a suffix-only input.

**Context:** The case moved to its own test asserting `expected 'course', got ''`.
**Source:** 02-01-SUMMARY.md

### RED is not always available; record what kind of RED a task had

Compile-level RED (`Unresolved reference`) was the only RED for brand-new types in plans 01 and 03, recorded honestly as `build_failure` under the strict `tdd.md` classifier. Characterization tests written after tracer plans had delivered the behaviour (02-06, 02-08, 02-09) and TestKit tests ordered after the tracer slice (02-19, 24 tests) were green on the first run; mutation checks showed they were not vacuous.

**Context:** The plans were `type: execute` with `workflow.tdd_mode` off; the alternative is throwaway stubs. Plan ordering, not a skipped step, caused the green-at-RED cases.
**Source:** 02-01-SUMMARY.md, 02-03-SUMMARY.md, 02-06-SUMMARY.md, 02-08-SUMMARY.md, 02-09-SUMMARY.md, 02-19-SUMMARY.md

### With `locked = true`, `mise lock` must run before `mise install`

`mise install` refused both new tools ("is not in the lockfile"), so the plan's order was reversed.

**Context:** No `trust_policy_excludes` exception was needed.
**Source:** 02-02-SUMMARY.md

### Claude Code starts stdio MCP servers from any subdirectory

An MCP `initialize` handshake from `docs/` with the exact `.mcp.json` command worked.

**Context:** The `-C` form is unnecessary; the only caveat is the relative `--output-dir`.
**Source:** 02-02-SUMMARY.md

### Grep for a retired name beyond the files the plan lists

`docs/performance.md` described `abi_change` as "An API change to `Greeting.kt`" in a second place the plan did not list.

**Context:** A repository-wide grep for remaining references found it.
**Source:** 02-03-SUMMARY.md

### detekt rules shaped the code repeatedly

Fixture sources tripped `FunctionOnlyReturningConstant` and `MagicNumber`; `TooManyFunctions` (limit 11) hit `GradleFixture` and `TestSuitesFunctionalTest`; `MaxLineLength` hit a string literal; `OutdatedDocumentation` flagged `@property` on private constructor properties; `UndocumentedPublicClass` hit test classes; `ReturnCount` and function-size limits forced the licence check into `LicencePolicy.kt`, `LicenceExpression.kt` and `NoticeCheckFunctionalTest.kt`. One `@Suppress("MagicNumber")` with a reason was kept for `Executors.newFixedThreadPool(12)` because an acceptance grep requires the literal.

**Context:** Fixes were constants, non-constant fixture functions, top-level extensions, `@param` tags, KDoc lines, split literals and the suite `TooManyFunctions` exclude.
**Source:** 02-04-SUMMARY.md, 02-07-SUMMARY.md, 02-08-SUMMARY.md, 02-09-SUMMARY.md, 02-10-SUMMARY.md, 02-13-SUMMARY.md

### TestKit tests that must really execute a task need `--no-build-cache`

Otherwise the test JVM's Gradle home build cache answers `FROM_CACHE`.

**Context:** A fixture test that must prove a source set is analysed also adds that source set to detekt in the fixture build file.
**Source:** 02-04-SUMMARY.md, 02-08-SUMMARY.md

### Overstated fixture KDoc was corrected

The `GradleFixture` KDoc claimed test names pass detekt in every suite.

**Context:** It now says what the fixture really writes.
**Source:** 02-04-SUMMARY.md

### The stable Claude Code channel lagged the minimum for commit-pinned marketplaces

The Homebrew cask `claude-code` shipped 2.1.323, below the 2.1.324 minimum, so the author switched to `claude-code@latest` (2.1.330).

**Context:** `docs/tooling.md` records the channel advice without a version number, and `scripts/doctor.sh` checks the minimum.
**Source:** 02-05-PLAN.md, 02-05-SUMMARY.md

### The sandbox refuses compound shell commands and some writes

It refuses compound Bash commands containing "git" or "github" (including the `io/github/...` package path in a chain or heredoc), python heredocs, chains like `actionlint; zizmor`, and writes under the main repository's `.git` directory, so the per-plan HEAD ledger (`gsd-plan-head-before-NN`) could not be persisted. A harness also blocks a leading `sleep`.

**Context:** Split commands, use globs, write sources with the Write and Edit tools, keep Gradle runs plain, take `plan_head_before` from the dispatch base, count commits with `git rev-list --count`, and poll with `until` loops.
**Source:** 02-01-SUMMARY.md, 02-03-SUMMARY.md, 02-04-SUMMARY.md, 02-05-SUMMARY.md, 02-06-SUMMARY.md, 02-09-SUMMARY.md, 02-11-SUMMARY.md, 02-12-SUMMARY.md, 02-14-SUMMARY.md, 02-17-SUMMARY.md, 02-20-SUMMARY.md, 02-21-SUMMARY.md, 02-27-SUMMARY.md, 02-30-SUMMARY.md, 02-31-SUMMARY.md

### Prettier left the vendored TypeID vectors unchanged

**Context:** They were already in its format, so no Spotless exclusion was needed; keep this in mind when the vectors are re-synced.
**Source:** 02-01-SUMMARY.md

### A source-less Gradle module passes `check` under `courses.test-suites`

Compile, detekt and the three test tasks report NO-SOURCE, and Dokka 2.3.0 ends with "Exiting Generation: Nothing to document" without failing `failOnWarning`.

**Context:** `courses.kotlin-library` needed no `onlyIf` workaround, so the queries module needs nothing but its first source later.
**Source:** 02-06-SUMMARY.md

### A name forbidden by a grep must not appear even in KDoc

The zero-count grep for `SharedAxonServerContainer` holds only because the KDoc says "the shared holder that `axoniq-testcontainer` ships".

**Context:** Acceptance greps match comments too.
**Source:** 02-07-SUMMARY.md

### Kotlin strict jspecify nullability breaks `MessageStream.reduce` and `executeWithResult` inference

Under `-Xjspecify-annotations=strict`, `reduce` passes the accumulator as nullable and `executeWithResult` cannot infer its result type.

**Context:** Explicit type arguments and `orEmpty()` on accumulators were needed.
**Source:** 02-07-SUMMARY.md

### Catalog image lines were not tracked by Renovate until a regex manager existed

The catalog manager matches `# renovate: datasource=... depName=...` followed by `key = "version"` and cannot read `repo:tag@sha256:...`, so digests changed by hand through 02-10.

**Context:** Superseded by 02-12, whose custom regex manager in `renovate.json5` (a governed path) moves tag and digest in both pin locations.
**Source:** 02-07-SUMMARY.md, 02-08-SUMMARY.md, 02-10-SUMMARY.md, 02-12-SUMMARY.md

### Image-change invalidation was not proven until TestKit covered it

02-07 used `CommandLineArgumentProvider` with `@Input` as planned but had no functional test that a changed image invalidates the cached test result.

**Context:** 02-08 added `ContainerImageInputsFunctionalTest`, asserting SUCCESS versus UP_TO_DATE with `--no-build-cache` (assumption A2, T-02-55).
**Source:** 02-07-SUMMARY.md, 02-08-SUMMARY.md

### Decorators resolve dependencies lazily, so a mandatory component needs a start guard

A missing `DecisionRecorder` only failed at the first command, because the decorator resolves it when the storage engine is first built; without a guard an application with no recorder started normally.

**Context:** A `RecorderGuard` whose start handler resolves it now fails startup with a `LifecycleHandlerInvocationException` caused by `ComponentNotFoundException` naming the recorder (T-02-21).
**Source:** 02-09-SUMMARY.md

### `MaxAttemptsPolicy` counts retries, not attempts

Its parameter is named `retries`, and the scheduler history holds one entry per earlier failure (5.4.2 sources), so a command is dispatched at most `maxAttempts + 1` times.

**Context:** The KDoc of `conflictRetryScheduler` says so; the parameter is easy to misread as a total.
**Source:** 02-09-SUMMARY.md

### The spike's attempt map was a memory leak

It was a `ConcurrentHashMap` by command id that never shrank.

**Context:** Fixed by the bounded `AttemptCounter` before shipping.
**Source:** 02-09-SUMMARY.md

### A recorder exception inside completion callbacks could fail a committed decision

**Context:** Hence the catch-and-log and a unit test that a throwing recorder leaves the result `Subscribed`.
**Source:** 02-09-SUMMARY.md

### A TestKit fixture with its own `gradle/libs.versions.toml` clashes with the repository catalog import

Gradle auto-imports it as `libs` and `GradleFixture` also imports the repository catalog as `libs`, giving "Multiple 'from' invocations".

**Context:** The fix is `defaultLibrariesExtensionName.set("fixtureLibs")` in the fixture settings.
**Source:** 02-10-SUMMARY.md

### Full builds are slow; verify narrowly, then build once

A cold `./gradlew build` took 3 to 11 minutes over the phase, `:build-logic:check` about 5.5 minutes and single TestKit runs 50 to 90 s; the kernel `check` is 2 s warm. A `./gradlew build | grep | head -30` was cut short because `head` closed the pipe.

**Context:** Fixes were verified with focused tasks (`:build-logic:detekt` plus one functional class) and one full build at the end, logged to a file.
**Source:** 02-01-SUMMARY.md, 02-03-SUMMARY.md, 02-04-SUMMARY.md, 02-06-SUMMARY.md, 02-08-SUMMARY.md, 02-09-SUMMARY.md, 02-10-SUMMARY.md, 02-11-SUMMARY.md, 02-12-SUMMARY.md, 02-14-SUMMARY.md, 02-15-SUMMARY.md

### Local port clashes and parallel worktrees need compose overrides

Host port 5432 was held by a developer PostgreSQL, so compose verification ran with `POSTGRES_PORT=55432` and a worktree-unique `COMPOSE_PROJECT_NAME`, ending with `down -v`.

**Context:** The compose file's variables allow it; other worktrees' integration suites shared the same Docker engine without start failures.
**Source:** 02-08-SUMMARY.md, 02-10-SUMMARY.md, 02-12-SUMMARY.md

### Open verification items were carried forward, not hidden

Container reuse across JVMs is unexercised (opt-in, local only); the `integration-test`, `compose-smoke` and `Doctor` jobs, Renovate PRs and `mise-action` installing every locked tool were unproven until the first GitHub run; the in-network gRPC scenario was untested until the 02-12 probe; the Axoniq terms wording needed one human read.

**Context:** The first PR run, the probe and UAT test 3 later confirmed them (the compose-smoke job first failed on a 429 flake, see G-02-1).
**Source:** 02-07-SUMMARY.md, 02-08-SUMMARY.md, 02-09-SUMMARY.md, 02-10-SUMMARY.md, 02-12-SUMMARY.md, 02-13-SUMMARY.md, 02-14-SUMMARY.md, 02-UAT.md

### Konsist argument value is the unquoted literal; parameter annotations are not in `KoScope.annotations`

A first message rule comparing `value` with a quoted string rejected every message. `@EventTag` on constructor parameters must be collected from class properties and primary constructor parameters, and violations are then reported twice (harmless).

**Context:** Use the argument `text` (`name = "X"`) to tell a string literal from a constant reference.
**Source:** 02-11-SUMMARY.md

### Plan verify greps can be too loose

`check --dry-run | grep -c ':tooling:architecture:architectureTest'` expects 1 but prints 2, because `architectureTestClasses` also matches.

**Context:** Wiring was verified by the exact SKIPPED lines instead.
**Source:** 02-11-SUMMARY.md

### Suites registered after `courses.test-suites` need explicit `check` wiring

`testing.suites.named(...)` did not type-check in the script.

**Context:** The plan used `tasks.named("check") { dependsOn(tasks.named("architectureTest")) }`.
**Source:** 02-11-SUMMARY.md

### Renovate custom-regex `matchStrings` anchored with `^` found no dependencies

The log said "No dependencies found in file for custom regex manager" for both files.

**Context:** Replacing `^` with `\b` extracted all five images.
**Source:** 02-12-SUMMARY.md

### Renovate's built-in docker-compose manager also picks up spike compose files

The local extraction lists compose files under `.planning/spikes` and `.claude/skills/spike-findings-*/sources` (`eclipse-temurin:25-jre`, `spike005-*:latest`).

**Context:** This can create noisy PRs; excluding them was deferred as out of scope.
**Source:** 02-12-SUMMARY.md

### Do not assert configuration-cache reuse text in TestKit

Gradle reported "configuration cache cannot be reused because system property 'platform.random.idempotence.check.rate' has changed", a Gradle-internal property.

**Context:** The assertion was removed in favour of `UP_TO_DATE`/`FROM_CACHE` plus the isolated-projects flags; `ConventionsFunctionalTest` carries the real reuse assertion and might flake for the same reason.
**Source:** 02-13-SUMMARY.md

### The GSD check fails in an isolated executor worktree

`.claude/gsd-*` is git-ignored, so a worktree has no manifest and `doctor.sh` reports `fail  gsd:` correctly.

**Context:** It was proven via `DOCTOR_ROOT` pointing at the main checkout's `.claude`: 858 of 858 files match.
**Source:** 02-14-SUMMARY.md

### Shell tests need `bash` and `env` on the restricted PATH; check order can hide failures

Fake commands start with `#!/usr/bin/env bash`, so the restricted PATH needs symlinks to both, or every fake exits 127. The `gradle` skip message hid the Java failure under `DOCTOR_SKIP_GRADLE=1` until the Java check was tested first. shellcheck SC2034, SC2016 and SC2088 findings were fixed (`CI_MODE` hints, a justified disable for jq programs, `$HOME` text instead of a tilde).

**Context:** `scripts/test-doctor.sh` in plan 02-14.
**Source:** 02-14-SUMMARY.md

### A strict check that lands before its data needs a temporary bridge, then deletion

`UP-0001`, `UP-0002`, `UP-0004` markers existed before their records, so 02-15 set a self-removing `unrecordedMarkers` input in `courses.governance.gradle.kts`. In 02-16 adding the first record made the check fail, so Task 1 shrank the bridge to `UP-0004` and Task 2 deleted it.

**Context:** The file was outside 02-16's `files_modified`, so the orchestrator authorised the edit; the later merge with 02-19 stayed a small hunk.
**Source:** 02-15-SUMMARY.md, 02-16-SUMMARY.md

### Kotlin nested comments break KDoc

A KDoc line containing `docs/upstream/*.md` opened a nested comment and broke compilation.

**Context:** The line was reworded.
**Source:** 02-15-SUMMARY.md

### Re-check the premise of a spike-derived record before writing it

Spike 005 assumed moby#52193 and docker/cli#6457 were open, but #52193 was already fixed. Spike 004's "always a running container" for the empty token proved configuration dependent.

**Context:** Records now state what was observed and what was not.
**Source:** 02-17-SUMMARY.md

### Unreproducible claims must be labelled, not hidden

UP-0011's 10 s side rests on spike 005 (a clean colima profile download ran under 1 MB/s and was aborted), and UP-0010 needs a CodeQL bundle on Linux x86-64.

**Context:** Both records say so, and publication was held back until a re-run on a clean setup.
**Source:** 02-17-SUMMARY.md, 02-22-SUMMARY.md

### Axon Server runs were not repeated for UP-0001..0003

Their observations (43 wrapped commit failures, the erased remote error type, four gaps of the public seam) come from the phase spikes.

**Context:** Only the UP-0002 mechanism and the source lines were checked again, because `DecisionCaptureIntegrationTest` exercises the rest on every build.
**Source:** 02-16-SUMMARY.md

### GitHub code search allows 30 requests per minute

**Context:** The limit was exhausted once, so the remaining searches ran paced with no result lost.
**Source:** 02-16-SUMMARY.md

### macOS bash 3.2 keeps quotes in quoted replacements inside parameter expansion

`${content//"$old"/"$new"}` left stray quotes in edited fixtures, so two test cases failed and others passed by accident.

**Context:** The replacement stays unquoted with a comment, and the script avoids bash 4 features.
**Source:** 02-18-SUMMARY.md

### A required CI job must not fail where the advisory can say nothing

After a force push `github.event.before` is not in the clone, and exit 2 would fail `ci-success`.

**Context:** The script skips with exit 0 instead.
**Source:** 02-18-SUMMARY.md

### Moving sections can make relative position words untrue

ADR-0002 "criteria above" became "below" and ADR-0003 "alternatives below" became "alternatives under Considered Options".

**Context:** These were the only wording changes of the structural normalisation.
**Source:** 02-19-SUMMARY.md

### ADRs without an alternatives section needed derived Considered Options

ADR-0001 and ADR-0002 had none, so bullets were derived from their Context (ADR-0001: the D-09 wording, folding governance into `ci.yml`, a skipped job standing in for the check).

**Context:** New wording and a human-judgment item; UAT test 4 accepted it.
**Source:** 02-19-SUMMARY.md, 02-UAT.md

### The first `checkAdrs` run hit `OutOfMemoryError: GC overhead limit exceeded`

Sibling executors ran their own Gradle daemons at the same time.

**Context:** A rerun with a fresh daemon passed without a code change.
**Source:** 02-19-SUMMARY.md

### `AdrCheck` duplicates the heading-outline routine of `UpstreamRecordCheck`

**Context:** Both ran in parallel plans outside each other's files, so they were not merged; a later refactor can extract a shared internal helper.
**Source:** 02-19-SUMMARY.md

### `global:` plugin skills in `agent_skills` produce a load instruction even when the plugin is missing

The `agent-skills` query emits "Load the `...` skill via the Skill tool" regardless of installation.

**Context:** ADR-0004 says the entries have no effect until the plugins are installed; the plan 02-05 plugins were not yet installed at the time (later UAT gap G-02-2).
**Source:** 02-21-SUMMARY.md

### A forum topic hints at a possible Axon Server startup risk, recorded as an open concern, not a defect

AxonIQ forum topic 6639 reports that with `standalone-dcb=true` and a valid Platform token on fresh volumes the `_admin` Raft context loops in pre-vote and `default` is never created (workaround `axoniq.axonserver.autocluster.dcb=true`).

**Context:** It concerns Enterprise 2025.2.4; ADR-0011 records it as untested on 2026.1.8, to check before the first token-bearing run.
**Source:** 02-17-SUMMARY.md, 02-23-SUMMARY.md

### ADRs must list only options actually weighed

First drafts of ADR-0009 and ADR-0011 listed alternatives no source had weighed (ports on all interfaces, framework as `implementation`, one PostgreSQL server per service as the sole alternative).

**Context:** They were rewritten from the discussion log, RESEARCH and CONTEXT; a missing option (compose profile for the token) was added to ADR-0005.
**Source:** 02-23-SUMMARY.md

### Gradle's own 429 handling is too short and does not fall back

Gradle 9.9.2 treats 408 and 429 as transient and retries 3 times with 1 s doubling back-off (about 3 s), then disables the repository for the rest of the build and does not continue to the next repository.

**Context:** Maven Central's consumption window is far longer, which motivated the wrapper and the CI mirror.
**Source:** 02-24-PLAN.md

### Cold-cache PR jobs are exposed to rate limits

`cache-read-only` restores only main-written caches, and main had no compose-smoke, integration-test, functional-test or doctor job yet, so these jobs started every PR run with an empty cache and downloaded everything with no fallback. The compose-smoke failure at 729dcff (UAT gap G-02-1, blocker) was this flake: Maven Central answered 429 while Gradle resolved the build-logic plugin classpath, though only `.gitignore` had changed and four other jobs resolved the same artifacts in the same minute.

**Context:** The exposure shrinks once main writes caches for the new jobs.
**Source:** 02-24-PLAN.md, 02-30-SUMMARY.md, 02-UAT.md

### The failing chain started at the Plugin Portal

The attempt-1 log shows `Error resolving plugin [id: 'courses.settings']` and `Repository Gradle Central Plugin Repository is disabled due to earlier error ... Received status code 429`.

**Context:** The mirror must cover `pluginManagement` and the included build-logic build too.
**Source:** 02-30-SUMMARY.md, 02-31-PLAN.md

### Claude Code does not install plugins that only repository settings enable

For a remote `github` marketplace, `extraKnownMarketplaces` plus `enabledPlugins` register and enable but do not install. The symptom (UAT test 2) is `/plugin` showing the plugin on but inactive, and `Plugin "<id>" is not installed` on update; docs, the UAT expectation and doctor had treated enabled as installed.

**Context:** UAT gap G-02-2, closed by plan 02-25 and a project-scope install by the author.
**Source:** 02-25-PLAN.md, 02-25-SUMMARY.md, 02-UAT.md

### An `ignorePaths` array replaces the preset's

Adding `scripts/ci/**` to Renovate's `ignorePaths` silently drops the `:ignoreModulesAndTests` paths unless they are repeated.

**Context:** Later scoped to the gradle manager instead (review IN-04).
**Source:** 02-31-SUMMARY.md, 02-REVIEW-DISPOSITION.md

### Prettier and the front-matter parser conflicted on long upstream links

A topic URL pushed the `upstream:` line past 120 columns; Prettier wrapped it into a multi-line flow sequence the record parser rejected ("upstream has no value; write null"). A whole-line `# prettier-ignore` above `upstream:` fixed both checks.

**Context:** Superseded by quick task 261125-mwg, which taught the parser multi-line front matter lists.
**Source:** 02-28-SUMMARY.md, 02-29-SUMMARY.md, STATE.md

### The UP-0010 record contradicted its own bundle check

The record said bundle 2.27.5 documents Kotlin only to 2.4.20, but tag `codeql-cli/v2.27.5` documents "Kotlin 1.8.0 to 2.4.2x" (widened by `github/codeql#23092`, merged 2026-11-13).

**Context:** The title, Symptom and draft Analysis were corrected; the marker comment in `codeql.yml` stayed stale until 261125-mwg because the plan forbade touching it.
**Source:** 02-26-SUMMARY.md, 02-REVIEW-DISPOSITION.md

### The user colima template masks a clean-profile test

The user template sets `network.address: true` and a `dnsHosts` entry, so verifying UP-0011 needs `colima start --template=false`; the record's flag `--cpu` was wrong (`--cpus` is correct). Colima also switches and then resets the Docker CLI's current context when a profile starts and is deleted.

**Context:** Plan 02-26.
**Source:** 02-26-PLAN.md, 02-26-SUMMARY.md

### A wrapper-measured busybox control can be a pull time

The clean-defaults control took 7.28 s because it included the first pull of `busybox`.

**Context:** It is not a lookup time, and the record says so.
**Source:** 02-26-SUMMARY.md

### A forum account at trust level 0 blocks a second topic and may be put on hold

During UAT the forum refused a second topic ("Access Denied") while UP-0006 was pending (post id 70), and placed the account on hold (topic 6850). Staff released it the same day.

**Context:** That is why 02-29 depended on 02-28; the author first deferred both as an external wait (DF-02-1), resolved the same day.
**Source:** 02-28-PLAN.md, 02-28-SUMMARY.md, 02-29-PLAN.md, 02-29-SUMMARY.md, 02-UAT.md

### Raw GitHub step logs show a step's command, not its name

The "Use the Maven Central mirror (CI only)" step could not be found by name in the raw log.

**Context:** Its conclusion was read from the jobs API step list and its command from the log; reading logs needs `gh api --allow-escape-sequences`.
**Source:** 02-30-SUMMARY.md

### `status` is read-only in zsh

`status=$?` in a verify command fails.

**Context:** Use another variable name in verify commands.
**Source:** 02-23-SUMMARY.md, 02-31-SUMMARY.md

### shellcheck SC2016 on intentional single-quoted dollar strings

**Context:** Fixed in the wrapper tests by writing `"\$HOME"` instead of suppressing; in doctor tests it needed targeted `# shellcheck disable=SC2016` comments with a reason.
**Source:** 02-24-SUMMARY.md, 02-25-SUMMARY.md

### Residual coverage gaps of the CI download fixes

TestKit fixture builds inside functional-test use TestKit's own Gradle user home (no `init.d`), so they still resolve from the declared repositories; Qodana is unwrapped and unmirrored; the first main run with the init script costs one configuration-cache miss; doctor reruns all checks when the wrapper retries.

**Context:** Accepted residuals of plans 02-24 and 02-31.
**Source:** 02-24-SUMMARY.md, 02-31-SUMMARY.md

### No full `build` was run for a docs-only plan

Plan 02-23 skipped the final `./gradlew build` because only Markdown and one requirement line changed.

**Context:** `checkAdrs`, `spotlessCheck`, `checkUpstreamRecords`, `checkToolingInventory`, `checkNotice` and `checkGsdConfigPolicy` passed, and the full build runs in CI.
**Source:** 02-23-SUMMARY.md

### Do the publishable work instead of handing it to the author

UAT test 5 asked the author to post drafts and decide records; the author answered "What do you want from me here? If it is not done, do it yourself."

**Context:** The agreed resolution: Claude publishes through the Playwright browser after the author signs in and approves each final text, checks newer CodeQL bundles for UP-0010 and re-runs the UP-0011 reproduction itself.
**Source:** 02-UAT.md

### A verifier can rely on CI evidence when the local engine is down

colima was stopped during re-verification, so the conflict test was not re-run locally; `./gradlew integrationTest` green in the CI integration job at an identical code state (empty diff of the tested paths) served as evidence. doctor's `fail` lines for `docker` and `testcontainers` with their fix hints showed it failing and explaining as designed.

**Context:** Phase 2 re-verification after the gap closure.
**Source:** 02-VERIFICATION.md

### The MVP mode guard does not fit a non-story phase goal

ROADMAP marks Phase 2 `Mode: mvp`, but the goal is not a "As a ..., I want ..., so that ..." story, so the MVP guard would refuse.

**Context:** The verifier did not refuse because the goal and five success criteria state observable outcomes; rewriting the goal is a planning fix.
**Source:** 02-VERIFICATION.md

### Review finding IDs are reused across review rounds

The 2026-11-25 review reused WR-01 and IN-01..IN-04 for new findings, so the disposition file keeps a second table; a reused id drops the earlier row.

**Context:** The earlier review's IN-01 also noted that finding IDs are cited from durable code and docs and are already ambiguous (left open).
**Source:** 02-REVIEW-DISPOSITION.md

### Review fixes surfaced real doctor and documentation defects

The reviews found doctor reporting `ok` for the containerd image store on engines older than 29.9.0 (WR-01), a wrong KDoc on map-key behaviour in `CoursesJsonModule` (WR-02, IN-07), a functional test pinned to the repository's current image set (WR-10), UP-0001/UP-0004 still saying the contribution was undecided (WR-06), and doctor surviving neither a failing `--version` nor a corrupt GSD manifest.

**Context:** Fixed in quick tasks 261124-kh6, -c1g, -nlk, -oyk, -s7w and 261125-a09; older info items (pre-release engine passing the gate, a third copied setup block) stayed open.
**Source:** 02-REVIEW-DISPOSITION.md, STATE.md

---

## Patterns

### Block-bodied tests only; `runBlocking<Unit>` for property tests

A test returning a non-`Unit` value (for example `= runBlocking { checkAll(...) }`) is silently skipped by JUnit (RESEARCH Pitfall 3); an architecture rule now forbids expression-bodied tests (T-02-08).

**When to use:** Every JUnit test, especially Kotest property tests; verify the result XML reports a non-zero test count.
**Source:** 02-01-SUMMARY.md, 02-04-PLAN.md, 02-04-SUMMARY.md, 02-11-SUMMARY.md

### Prove tests ran by asserting counts

Asserting 9 valid and 21 invalid vectors, and checking `tests="N"` in the result XML in verify commands.

**When to use:** Any data-driven test or verify step where an empty resource or skipped test would give a false green.
**Source:** 02-01-PLAN.md, 02-04-PLAN.md

### Tracer first, then expansion, with the tracer gate re-run

Task 1 builds the thinnest end-to-end path (settings to a green vector test; catalog image to test input to singleton to test; catalog to compose to host test; the compose-smoke job for the wrapper and mirror; the doctor check on the author's machine), the `<verify>` is re-run after the last change, and later tasks add behaviour test-first with RED committed before GREEN. Each plan lists its edge cases as `must_haves` truths; tracer-shaped tests that pass on arrival are recorded as such.

**When to use:** GSD plan execution.
**Source:** 02-01-PLAN.md, 02-04-PLAN.md, 02-06-PLAN.md, 02-07-PLAN.md, 02-09-SUMMARY.md, 02-10-SUMMARY.md, 02-11-SUMMARY.md, 02-12-SUMMARY.md, 02-13-SUMMARY.md, 02-14-SUMMARY.md, 02-24-SUMMARY.md, 02-25-SUMMARY.md, 02-31-SUMMARY.md

### Explicit approval gate before agent-facing tooling

A `blocking-human` package-legitimacy or decision checkpoint precedes any install of MCP servers (AIDEV-04) or skills (AIDEV-01), with registry or repository evidence gathered first.

**When to use:** Any future agent-facing dependency.
**Source:** 02-02-SUMMARY.md, 02-05-SUMMARY.md

### Pin shared agent tooling once in mise and start it via `mise x --`

The `npm:renovate` precedent: the lock covers four platforms with sidecar lockfiles, and Renovate updates arrive as reviewed pull requests.

**When to use:** Any CLI tool or MCP server shared by contributors.
**Source:** 02-02-SUMMARY.md

### Value-class entity IDs with a shared `TypedIdCompanion`

`@JvmInline value class XId(override val uuid: UUID) : TypedId` with a companion extending `TypedIdCompanion` gives `of`, `random`, `parse`, `parseOrNull` and a canonical TypeID `toString()`; a wrong prefix yields `Wrong TypeID prefix in '<value>': expected '<prefix>', got '<actual>'` (D-06, D-09).

**When to use:** Every entity ID.
**Source:** 02-01-PLAN.md, 02-01-SUMMARY.md

### Pin convention behaviour with TestKit under configuration cache and isolated projects

`GradleFixture.testSuites` plus `TestSuitesFunctionalTest` cover three suite tasks in `check`, a failing `integrationTest` failing `check`, fixture reachability, classpaths, `NO-SOURCE`, ordering and single fork; `addTest` is a top-level extension to keep the class under the detekt function limit.

**When to use:** Any convention plugin; a regression then fails `build-logic` first.
**Source:** 02-04-PLAN.md, 02-04-SUMMARY.md

### Parse the coverage XML in the test instead of grepping

A TestKit test parses Kover's `report.xml` and requires covered `LINE` counters per suite and `covered="0"` for code reached by no test; a negative grep for `disabledForTestTasks` guards against excluding a suite.

**When to use:** Proving a coverage tool instruments what it should.
**Source:** 02-04-PLAN.md, 02-04-SUMMARY.md

### Guard-mutation acceptance criteria

Criteria such as "no exclude covers `testFixtures`", "no version number in `docs/tooling.md`", "ask rule count stays 55", relaxing `cache-read-only`, wrapping Qodana or leaving a throwaway VM behind are checked by grep, jq, `git diff` or `git log` against the plan base and annotated `GUARD MUTATION` with the change they catch.

**When to use:** Any acceptance criterion that protects a deliberate restriction.
**Source:** 02-02-PLAN.md, 02-04-PLAN.md, 02-05-PLAN.md, 02-24-PLAN.md, 02-25-PLAN.md, 02-26-PLAN.md, 02-31-PLAN.md

### Repoint, never delete, a governance boundary case

When a module is retired, the governance `boundary_case` lines keep their intent against new paths (T-02-52), and `test-check-pr.sh` is re-run (132 passed, 0 failed).

**When to use:** Removing or moving a path referenced by governance tests.
**Source:** 02-03-PLAN.md, 02-03-SUMMARY.md

### A new module adds its Qodana build-dir exclusion and settings include in the same commit

Documented in `docs/tooling.md`; the order of includes follows the order of module creation.

**When to use:** Every new Gradle module, so each task commit builds on its own.
**Source:** 02-03-SUMMARY.md, 02-06-SUMMARY.md

### Property-test recipe for IDs

Round trip over `Arb.courseId()`, `parseOrNull` never throws for `Arb.string()`, 100,000 seeded UUIDs with `Random(42)`, a UUIDv7 version check, monotonic clocked IDs from a fixed `Clock`, and 100,000 `CourseId.random()` from eight threads pairwise distinct; a fixed `Clock` plus fixed seed makes `ClockedUuidV7Generator` deterministic.

**When to use:** Any identifier or codec type.
**Source:** 02-04-PLAN.md, 02-04-SUMMARY.md

### Fixed readable test IDs

`TestIds.courseId(1)` yields `course_01hw000000e008000000000001`, with version 7 and variant bits set and `n` in the low bits (`require(n in 1..9_999)`); a test pins the literal string as the readability contract.

**When to use:** Tests whose failure messages should show stable, recognisable IDs.
**Source:** 02-04-PLAN.md, 02-04-SUMMARY.md

### Wire every new suite source set into detekt

`courses.test-suites` adds `src/componentTest/kotlin`, `src/integrationTest/kotlin` and `src/testFixtures/kotlin` to detekt's sources (RESEARCH Pitfall 2); a convention that registers another suite (`architectureTest`) must add its source set too.

**When to use:** Registering any new source set.
**Source:** 02-01-PLAN.md, 02-04-SUMMARY.md

### Catalog image references reach test JVMs only as tracked inputs

A `CommandLineArgumentProvider` with `@Input` properties plus `ContainerImages` accessors in test-support that fail with an actionable message when a property is missing, guarded by a literal rule.

**When to use:** Any pinned image consumed by tests.
**Source:** 02-07-PLAN.md, 02-07-SUMMARY.md

### Per-JVM lazy container singleton with an external-address escape hatch

An `object` starts a Testcontainers container once per JVM; isolation comes from fresh TypeIDs (D-16), never from purging the store; reuse is opt-in locally through `testcontainers.reuse.enable=true` and never in CI.

**When to use:** Expensive shared test infrastructure.
**Source:** 02-07-PLAN.md, 02-07-SUMMARY.md

### Test fixtures that expose framework types declare them `testFixturesApi`

The fixtures also expose the events and commands contracts through `testFixturesApi`.

**When to use:** Any fixture whose public signatures use another module's types; otherwise consuming suites do not compile.
**Source:** 02-07-SUMMARY.md, 02-09-SUMMARY.md

### Concurrency tests dispatch from a pool and hold the first round at a non-blocking barrier

12 commands from `Executors.newFixedThreadPool(12)` plus a CompletableFuture-based `ArrivalBarrier` make first-round conflicts certain.

**When to use:** Proving DCB conflicts; single-threaded dispatch yields no conflicts in memory.
**Source:** 02-07-SUMMARY.md, 02-09-PLAN.md, 02-09-SUMMARY.md

### Decorate Axon registries instead of replacing them

Capture is an `EventStorageEngine` decorator at order 0, retry a `CommandBus` decorator at `Int.MIN_VALUE + 10`, and the enhancer registers both so slices never see them.

**When to use:** Any cross-cutting Axon behaviour.
**Source:** 02-09-PLAN.md, 02-09-SUMMARY.md

### Start-phase guard for mandatory lazily resolved components

Register a guard component with an `onStart` handler that resolves the dependency.

**When to use:** A decorator resolves a component lazily but the component is mandatory.
**Source:** 02-09-SUMMARY.md

### Prove each test or rule with a recorded mutation run

Break the code under test (swallow the conflict, drop the conflicting event, introduce one rule violation, remove the `%` escape), confirm the failure names the offending declaration, and revert; also record a cache-invalidation proof (UP-TO-DATE, then a violating edit makes the task execute and fail).

**When to use:** Characterization tests written after the code, and every new architecture or governance rule.
**Source:** 02-09-SUMMARY.md, 02-11-PLAN.md, 02-11-SUMMARY.md, 02-18-SUMMARY.md

### Generated file, committed, with a cacheable freshness check in `check`

`generateComposeVersions` writes a committed file from the catalog, and `GeneratedFileCheck` (`@CacheableTask`, expected, actual, fix command) fails with the fix command; `ComposeVersions.render` is shared so check and generator compare the same text.

**When to use:** Any file derived from a single source that must also work without the build tool.
**Source:** 02-10-PLAN.md, 02-10-SUMMARY.md

### Line-scanning checks instead of a parser

Compose files are scanned line by line for `image:` entries, like `ToolingTableCheck` scans `docs/tooling.md` and `mise.toml`, with sorted problems in one exception.

**When to use:** Simple structural checks over config files where a full parser adds a dependency.
**Source:** 02-10-SUMMARY.md

### TestKit proofs of task-input tracking assert SUCCESS versus UP_TO_DATE under `--no-build-cache`

A fixture that needs another catalog edits a copy of the real one through `changeCatalog`, which fails when the edit changes nothing.

**When to use:** Proving that a task input invalidates results.
**Source:** 02-08-SUMMARY.md

### Compose conventions

Per-concern files under `compose/` listed in the root `include:`, optional parts as profiles, ports on `127.0.0.1`, development passwords as overridable `${VAR:-default}` defaults, secrets and optional tokens as bare pass-through entries, healthchecks that match what `--wait` should guarantee.

**When to use:** Every compose service.
**Source:** 02-10-PLAN.md, 02-10-SUMMARY.md

### Repository-wide source rules as a test suite with declared task inputs

Declare scanned files as inputs with RELATIVE path sensitivity; a new module under `backend/` or `tooling/` is covered without registration (a new contracts module must be added to `ArchitectureScopes.contractsModules`).

**When to use:** Any check that reads files outside its own module.
**Source:** 02-11-SUMMARY.md

### Rule failures name the offending declaration

Use `KoAssertScope.addFailureReason`.

**When to use:** Every Konsist rule.
**Source:** 02-11-SUMMARY.md

### Credential documented only as a commented template line and passed bare

Prove it with `docker compose --env-file <scratch> config --format json | jq` on a dummy value, then `--env-file .env.example` shows it absent.

**When to use:** Optional secrets where an empty value is harmful.
**Source:** 02-12-PLAN.md, 02-12-SUMMARY.md

### Reuse the service image for a profile-gated network probe

**When to use:** Network-level smoke checks in compose without adding an image.
**Source:** 02-12-SUMMARY.md

### One Renovate regex manager over two files with the same depName; `overridePackageName` for a mirror host

**When to use:** Pins duplicated across a catalog and a generated file, or registries that rate-limit manifests while the files keep the official host.
**Source:** 02-12-SUMMARY.md

### Per-module SBOM plus per-module check

A convention plugin applies the SBOM plugin and registers the check in each module; it works with configuration cache and isolated projects.

**When to use:** Any check that needs another project's output under isolated projects.
**Source:** 02-13-SUMMARY.md

### Collect, sort, report, throw: the shape of governance checks

One cacheable task over a repository-rooted file tree uses `groovy.json.JsonSlurper` or a line parser, collects every problem, sorts by path, line and message (`path:line: message`, repository-relative), writes a report and throws one `GradleException` naming it; a policy-driven check also refuses a policy that weakens its rules (pattern exception, blank reason, alias to a forbidden licence). Exclude lists are shared through one value.

**When to use:** Adding any governance check.
**Source:** 02-13-SUMMARY.md, 02-15-SUMMARY.md, 02-19-SUMMARY.md

### Policy and mirror checks match whole names

`checkNotice` matches artifacts as whole names, so `io.axoniq:connector-extra` does not mention `io.axoniq:connector`.

**When to use:** Any human-readable document that must stay consistent with a machine-readable list.
**Source:** 02-13-SUMMARY.md

### Shell tests with fake commands, fake HOME, restricted PATH and an idempotency check

The script runs under `env -i` with a PATH holding only fakes and symlinks to the few real tools needed; cases include missing docker or Java, a never-print sentinel and a second identical run with unchanged checksums. Scripts reading git history run in a copy of a baseline repository per case.

**When to use:** Testing diagnostic, install or git-reading scripts so the machine's own tools never leak into a case.
**Source:** 02-14-SUMMARY.md, 02-18-SUMMARY.md

### Shared `report` format with indented `fix:` lines

`<status>  <check>: <detail>` with ok/warn/fail/skip, a summary count and exit 1 on a fail, printed identically by the shell and the Kotlin probe.

**When to use:** Diagnostic tooling that must always tell the user the fix.
**Source:** 02-14-SUMMARY.md

### Classify secrets with an awk program that prints one state word

Never cat, source or echo the file; prove it with a sentinel-value test and a static grep guard.

**When to use:** Any check that reads a secret-bearing file.
**Source:** 02-14-SUMMARY.md

### Docker Compose verification with a unique project name and teardown

Run compose with `POSTGRES_PORT` and a worktree-unique `COMPOSE_PROJECT_NAME`, then `docker compose down -v`.

**When to use:** Parallel worktrees or machines with a local PostgreSQL.
**Source:** 02-12-SUMMARY.md

### Temporary bridge that empties itself

A task input tolerating specific known gaps fails as soon as an entry has a record or no marker, and logs tolerated items as a warning.

**When to use:** Staged rollouts where a strict check lands before its data does.
**Source:** 02-15-SUMMARY.md

### Override a convention-plugin default in the fixture, not in the check

**When to use:** TestKit fixtures for governance checks that need a different default.
**Source:** 02-15-SUMMARY.md

### Record link targets at the released tag

Source lines are linked at tags (`axon-5.4.2`, `axoniq-5.4.2`).

**When to use:** Every upstream record that cites framework source, so links stay true after upstream moves on.
**Source:** 02-16-SUMMARY.md

### Prove the mechanism in a plain reproduction

UP-0002 carries a plain-JDK 25 reproduction showing that a stage after a composed failure sees `CompletionException caused by IllegalStateException` while a direct failed future shows the bare exception.

**When to use:** When a record claims a root cause that can be isolated from the framework.
**Source:** 02-16-SUMMARY.md

### Search upstream trackers read-only before drafting or publishing

Search the target tracker (`gh issue list --search`, GitHub code search, forum `search.json?q=`) and run a private-data scan on the text shown to the author. A true duplicate is linked and the record set to `reported` with its opening date (UP-0005); related but different issues (axoniq-framework#299, #221, abiosoft/colima#1275, github/codeql#22381) still get drafts.

**When to use:** Before every upstream draft and publication.
**Source:** 02-16-PLAN.md, 02-16-SUMMARY.md, 02-17-SUMMARY.md, 02-27-PLAN.md, 02-29-PLAN.md, 02-29-SUMMARY.md

### Issue drafts sit in a four-backtick Markdown fence

**When to use:** Any record carrying a publishable issue text; it stays verbatim and the heading check ignores its content.
**Source:** 02-17-SUMMARY.md

### Reproductions use placeholders and generic version strings

`<repository>` and `$HOME` replace real paths and host names; a static grep for `/Users/`, `/home/` and e-mail patterns guards `docs/upstream` (T-02-40, T-02-56).

**When to use:** Any record or draft that could become public.
**Source:** 02-17-PLAN.md, 02-17-SUMMARY.md

### Re-run or re-fetch every claim on the execution date; correct records when contradicted

UP-0006 was re-reproduced against the pinned digest, UP-0008 verified by deleting the workaround line (`Unresolved reference 'accessors'` in four convention plugins), UP-0009 by npm registry attestations. Records carry check dates, primary-source URLs and exact documented ranges, and are corrected (title, Symptom, draft) when a later check contradicts them; a none-branch publication gate leaves the record byte-identical and records the reasoning in the SUMMARY.

**When to use:** Writing or revisiting any upstream record.
**Source:** 02-17-SUMMARY.md, 02-26-SUMMARY.md, 02-27-SUMMARY.md

### Marker comment on its own line directly above the workaround

Each record lists every marker location; a marker is a `//` line or a KDoc paragraph beginning with `UPSTREAM:`.

**When to use:** Every workaround of a third-party defect.
**Source:** 02-16-SUMMARY.md, 02-17-SUMMARY.md

### Untrusted text reaches the workflow command channel only behind a prefix or after escaping

Tests feed `%0A::error::injected` and lines starting with `::error::` and `::set-output`; retry announcements use fixed text, never command output.

**When to use:** Any script that echoes repository text into a GitHub Actions workflow command.
**Source:** 02-18-PLAN.md, 02-18-SUMMARY.md, 02-24-SUMMARY.md

### Advisory CI job shape

`contents: read`, `persist-credentials: false`, `fetch-depth: 0`, no secret or comment, the untrusted event value (`BASE_SHA`) only through `env`, and no `github.event` in `run:` (T-02-43).

**When to use:** Read-only reporting jobs that run pull-request code.
**Source:** 02-18-PLAN.md, 02-18-SUMMARY.md

### Heading outline that skips code fences and counts content lines

**When to use:** Governance checks over Markdown structure that must detect missing or empty sections.
**Source:** 02-19-SUMMARY.md

### Normalise a record by moving text, not rewording

A script moves text verbatim, a word-diff shows only structure changes, and the SUMMARY shows `git diff --stat` plus status/date/deciders before and after (T-02-44).

**When to use:** Retrofitting an existing ADR or record to a new template.
**Source:** 02-19-PLAN.md, 02-19-SUMMARY.md

### Governing a module convention plugin that registers a check

Govern the plugin file individually, leave the applying line outside the boundary, and name the task in an existing CI step so removal fails loudly.

**When to use:** A governance check registered per module rather than on the root.
**Source:** 02-20-PLAN.md, 02-20-SUMMARY.md

### Governed entries and ask rules stay in one order

One `Edit(/<entry>)` rule per entry in `.claude/settings.json`, in the order of `governed-paths.txt`, kept in sync by `checkClaudeAskRules`; gate-relaxing configuration is governed under a one-line rationale tying it to the boundary rule.

**When to use:** Adding a governed path.
**Source:** 02-20-PLAN.md, 02-20-SUMMARY.md

### Plugin skill reference form in `agent_skills`

A project skill is referenced by path (`@.claude/skills/<name>/SKILL.md`), a plugin skill as `global:<plugin>:<skill>` (Claude-only); the spike skill wins by documented precedence.

**When to use:** Configuring `agent_skills`.
**Source:** 02-21-PLAN.md, 02-21-SUMMARY.md

### Publish exactly the approved text with `gh issue create --body-file`

Write the body to a scratch file, do a read-only exact-title duplicate search, create the issue, keep the draft and link the issue; stop on a `gh` error instead of retrying with changed content.

**When to use:** Publishing an approved upstream draft.
**Source:** 02-22-PLAN.md, 02-22-SUMMARY.md

### Retry keyed to one fixed error signature, bounded to one rerun

Merge both streams, stream live and copy to a temp log; keep the exit status via `PIPESTATUS`; retry only on a fixed-string grep match; announce with a fixed-text `::warning`; no `eval`, arguments as `"$@"`.

**When to use:** A transient, identifiable infrastructure failure must not hide real failures.
**Source:** 02-24-PLAN.md, 02-24-SUMMARY.md

### CI launcher with a sibling `test-*.sh` discovered by pathspec

A launcher under `scripts/ci/` with `test-<script>.sh` next to it; the lint job runs every `scripts/*/test-*.sh`. Shell tests use fakes in a `mktemp -d` directory removed by `trap` and print `<passed> passed, <failed> failed`.

**When to use:** Any new CI shell script.
**Source:** 02-24-PLAN.md, 02-24-SUMMARY.md

### Read-only doctor check over a tool's own state file, with validated output

Read the state file with jq, compare paths physically (`cd ... && pwd -P`), print only validated ids and fixed messages, never record contents, and treat unreadable state as one warning with a manual fix.

**When to use:** Any local-only environment check that must change nothing.
**Source:** 02-25-PLAN.md, 02-25-SUMMARY.md

### Resolve a linked worktree to the main checkout's records

Candidate paths are the root and the main worktree derived from `git rev-parse --path-format=absolute --git-common-dir` (its parent when it ends in `/.git`).

**When to use:** Checks that must treat a linked worktree like its main checkout; Claude Code resolves a worktree session to the main checkout's project-scope record (observed 2026-11-25, Claude Code 2.1.331).
**Source:** 02-25-PLAN.md, 02-25-SUMMARY.md

### Throwaway-resource measurement with a cleanup trap and a profile-name guard

Register `colima delete --force dns-check` in a trap first, pass the throwaway profile name to every command, start with `--template=false`, and confirm with `colima list` that only the author's profile remains.

**When to use:** Any experiment on the author's shared tooling.
**Source:** 02-26-PLAN.md, 02-26-SUMMARY.md

### Verify a published forum post against its draft

Fetch `https://discuss.axoniq.io/raw/<topic id>/1`, compare whitespace-insensitively with the fenced draft, replace the draft with the published text if the substance differs, and check the topic URL returns anonymous HTTP 200; editor normalisations are not substantive.

**When to use:** Recording any forum publication.
**Source:** 02-28-PLAN.md, 02-28-SUMMARY.md, 02-29-SUMMARY.md, 02-VERIFICATION.md

### Same-SHA re-run as flake evidence

Success confirms a flake, a failure with the 429 string is another rate limit, and a failure without it refutes the diagnosis and stops the plan.

**When to use:** Classifying a suspected infrastructure flake in CI.
**Source:** 02-30-PLAN.md, 02-30-SUMMARY.md

### Probe init script to assert Gradle repository order from TestKit

A probe init script prints, at `settingsEvaluated`, each build's root project name and repository lists with a fixed prefix; assertions parse the lines under `--configuration-cache --isolated-projects`, with a fresh fixture for the run without the script and a second run proving `Reusing configuration cache.`. The script is added to the functionalTest `repoFiles` inputs.

**When to use:** Testing init scripts or repository configuration.
**Source:** 02-31-PLAN.md, 02-31-SUMMARY.md

### Configuration-cache-safe init script

Use `beforeSettings`, no project access, no environment or system-property reads, and never name the insecure continue option.

**When to use:** Any init script used with the configuration cache.
**Source:** 02-31-PLAN.md, 02-31-SUMMARY.md

### State a spike-only confirmation honestly in an ADR

A decision whose evidence is a spike and not yet a test says so in Confirmation (ADR-0008).

**When to use:** Any ADR whose Confirmation is not yet automated.
**Source:** 02-23-SUMMARY.md

### Treat every UAT gap as a failed item and verify its closure from the code

The re-verification checked G-02-1, G-02-2 and G-02-5 against the codebase, GitHub and the public forum, not the SUMMARY files, regression-checked the five roadmap criteria on HEAD, and recorded accepted gaps as explicit overrides with who accepted them and when.

**When to use:** Re-verifying a phase after gap-closure plans.
**Source:** 02-VERIFICATION.md

### Diagnose each UAT issue to a root cause with artifacts and missing steps

Each gap records the truth, the user's words, severity, root cause, the files involved and the concrete missing steps, with a debug session link; an external wait is recorded as a deferred follow-up instead of holding the phase.

**When to use:** Any UAT issue.
**Source:** 02-UAT.md

---

## Surprises

### `shouldRunAfter` lost to name-order iteration

A `:lib:check` build ran `integrationTest` before `test` and `componentTest`; the convention prototype under configuration cache had not shown this.

**Impact:** Only the TestKit ordering test exposed it, and the convention changed to `mustRunAfter`.
**Source:** 02-04-SUMMARY.md

### Kover worked with configuration cache and isolated projects out of the box

**Impact:** TEST-11 coverage landed per module with no workaround or upstream record, although the plan had prepared a blocker path for exactly this.
**Source:** 02-04-SUMMARY.md

### The Gradle skills default branch moved after research

It was four commits past tag 1.1.0 (CI action bump and evaluation notes only).

**Impact:** The author explicitly kept the tag commit.
**Source:** 02-05-SUMMARY.md

### The stable Claude Code channel was below the commit-pinning minimum

The Homebrew stable cask shipped 2.1.323 while commit-pinned marketplaces need 2.1.324.

**Impact:** The author had to switch channels before the settings change could land.
**Source:** 02-05-PLAN.md, 02-05-SUMMARY.md

### MCP packages were flagged SUS only because of release age

Both are mature (about 1.2 M and 11 M weekly downloads), have no install scripts, and Playwright has a provenance attestation; every Playwright MCP release depends on an alpha Playwright build.

**Impact:** The exact-pin policy plus the author gate handled the risk; newer releases already existed at approval time.
**Source:** 02-02-PLAN.md, 02-02-SUMMARY.md

### Plan 02-02 contained ordering and signal mistakes

Besides `mise lock` before `mise install`, `renovate-config-validator --strict` prints a re2 stack trace before "Config validated successfully" and still exits 0.

**Impact:** Treat the exit code, not the stack trace, as the signal.
**Source:** 02-02-SUMMARY.md

### The `abi_change` figure rose from 278 ms to 448 ms for the same task

**Impact:** The old sample was a single tiny class, so `docs/performance.md` marks the row as not comparable.
**Source:** 02-03-SUMMARY.md

### Actual token use ran far below estimates in every plan

Estimates of 20,000 to 100,000 tokens per plan (confidence low) met actuals of about 1,000 to 33,000, with durations of 5 to 95 minutes.

**Impact:** The estimate-vs-actual calibration input is strongly low-biased for this phase.
**Source:** 02-01-PLAN.md, 02-01-SUMMARY.md, 02-02-SUMMARY.md, 02-03-SUMMARY.md, 02-04-SUMMARY.md, 02-05-SUMMARY.md, 02-06-PLAN.md, 02-06-SUMMARY.md, 02-07-SUMMARY.md, 02-08-SUMMARY.md, 02-09-SUMMARY.md, 02-10-SUMMARY.md, 02-11-SUMMARY.md, 02-12-SUMMARY.md, 02-13-SUMMARY.md, 02-14-SUMMARY.md, 02-15-SUMMARY.md, 02-16-SUMMARY.md, 02-17-SUMMARY.md, 02-18-SUMMARY.md, 02-19-SUMMARY.md, 02-20-SUMMARY.md, 02-21-SUMMARY.md, 02-22-SUMMARY.md, 02-23-SUMMARY.md, 02-24-SUMMARY.md, 02-25-SUMMARY.md, 02-26-SUMMARY.md, 02-27-SUMMARY.md, 02-28-SUMMARY.md, 02-29-SUMMARY.md, 02-30-SUMMARY.md, 02-31-SUMMARY.md

### Value-class IDs in Kotlin data classes worked on the first Gradle run

The first `RejectionCode` value class inside `Rejected` and the `data object` singleton identity also passed first time.

**Impact:** Spike 002 held; the tracer needed no fixes.
**Source:** 02-06-SUMMARY.md

### Axon artifacts resolved to 5.4.2 and Jackson annotations to 2.23

The Axon BOM resolved `axon-messaging` and `axon-eventsourcing` to 5.4.2 (the SBOM showed `io.axoniq.framework:*` at 5.4.2 and `axonserver-connector-java` at 2026.1.1), while `jackson-annotations` resolved to 2.23 and `jackson-databind`/`jackson-module-kotlin` to 3.3.0.

**Impact:** Jackson 3.x uses `tools.jackson` packages while annotations stay in `com.fasterxml.jackson`; licence exceptions match `group:name`, not version, so they hold across a version change.
**Source:** 02-06-SUMMARY.md, 02-07-SUMMARY.md, 02-13-SUMMARY.md

### `docker.axoniq.io` answers manifest and digest requests with 429 or 401

Tag listing returns 200, but every manifest request returns 429, even with a valid Docker Hub bearer token; `registry-1.docker.io` serves the identical digest.

**Impact:** The digest was resolved from the Docker Hub index (verified with `docker inspect`), and Renovate needed an `overridePackageName` rule.
**Source:** 02-07-SUMMARY.md, 02-12-SUMMARY.md

### Some acceptance greps were satisfiable only through naming choices

The zero-count `SharedAxonServerContainer` grep and the `Executors.newFixedThreadPool(12)` literal grep, which forced a suppressed `MagicNumber`.

**Impact:** Greps shape code and comments; acceptance criteria should test behaviour where they can.
**Source:** 02-07-SUMMARY.md, 02-09-SUMMARY.md

### `CommandServiceConfigurationEnhancer` registered cleanly over Axon's defaults

**Impact:** There was no override-policy error when registering `GeneralConverter` and `TagResolver`.
**Source:** 02-07-SUMMARY.md

### A 12th member function broke detekt, so a planned parameter became an extension function

**Impact:** The planned `catalogOverride` parameter was replaced by `changeCatalog`.
**Source:** 02-08-SUMMARY.md

### Axon's conflict-diagnosing engine misses `CompletionException`, and conflicts surface on different paths

Conflicts are rejected in `appendEvents` in memory but in `commit()` on Axon Server.

**Impact:** Diagnosis must cover both paths and walk the cause chain (UP-0002).
**Source:** 02-09-PLAN.md, 02-09-SUMMARY.md

### A creation command that sources nothing appends with `AppendCondition.none()`

Two concurrent creations of the same ID both commit.

**Impact:** The capacity harness deliberately has no creation command; ADR-0006 notes that creation commands that source nothing have no consistency check, a finding carried to Phase 3.
**Source:** 02-09-SUMMARY.md, 02-23-PLAN.md

### The PostgreSQL socket healthcheck could report healthy before init finished

**Impact:** `docker compose up --wait` would have returned before the service databases existed; the check now probes over TCP.
**Source:** 02-10-SUMMARY.md

### The plan's registry-port regex accepted untagged images

**Impact:** `ImageReferenceCheck` got a stricter pattern.
**Source:** 02-10-SUMMARY.md

### `curl telnet://` cannot distinguish an open gRPC port from a closed one by exit code

Against the open port it prints binary data and exits 28 (timeout), against a closed one exits 7.

**Impact:** The probe was changed to HTTP/2 prior knowledge.
**Source:** 02-12-SUMMARY.md

### Contracts test code imports `tools.jackson`

`TypeIdVectorsTest` imports a YAML mapper, and the kernel declares `testImplementation(libs.jackson.dataformat.yaml)`.

**Impact:** Both contracts rules had to be narrowed, which the author accepted in ADR-0009.
**Source:** 02-11-SUMMARY.md, 02-23-SUMMARY.md

### SBOMs list sibling modules as unlicensed components

Each module's SBOM contains other modules of the build (for example `contracts-kernel:unspecified`), and the first full `functionalTest` run failed 7 fixture tests on `fixture:platform:unspecified`.

**Impact:** The check recognises project dependencies by the `?project_path=` purl qualifier.
**Source:** 02-13-SUMMARY.md

### The real dependency set needed no licence exception beyond the Axoniq modules

**Impact:** The policy is smaller than the plan expected; aliases stayed empty.
**Source:** 02-13-SUMMARY.md

### Doctor against the real GSD installation: 858 of 858 files match

`warn  gsd-defaults` fires on the author's machine as predicted, and the Testcontainers probe reports `unix:///var/run/docker.sock, server 29.5.2, ryuk enabled`.

**Impact:** Confirms the checks work end to end on the author's colima machine.
**Source:** 02-14-SUMMARY.md

### Shell test suites grew far beyond the plans

Plan 02-14 asked for four cases and delivered 125 assertions (later 365 doctor assertions); the wrapper's nine planned behaviours became 48 (later 57) assertions across 12 cases; at verification 1023 shell assertions passed.

**Impact:** Broad coverage, with each failure naming its planned behaviour.
**Source:** 02-14-SUMMARY.md, 02-24-SUMMARY.md, 02-25-SUMMARY.md, 02-VERIFICATION.md

### UP-0012 was already fixed upstream

moby#52193 had been closed on 2026-11-16 and Docker 29.10.0 was released; docker/cli#6457 was closed as not planned in 2025.

**Impact:** The record status became `fixed-upstream` instead of `reported`, with removal criteria tied to the engine version.
**Source:** 02-17-SUMMARY.md

### Only the v1 endpoint misreports the DCB context

`/v2/contexts` reported `dcbContext: true` for the same `default` context.

**Impact:** The UP-0013 record and draft pin the defect to v1.
**Source:** 02-16-SUMMARY.md

### The empty-token defect is configuration dependent

Without `AXONIQ_AXONSERVER_STANDALONE_DCB` the container exits with code 1; with it the container stayed `running` with dead endpoints in two of three runs. The `IndexOutOfBoundsException` at `AxoniqConsoleCoordinationService.kt:69` is certain.

**Impact:** The forum draft states this uncertainty instead of the plan's "always a running container".
**Source:** 02-17-SUMMARY.md

### The advisory found nothing to match in the real repository

The 02-18 worktree base had no `docs/upstream/*.md` yet because 02-16 and 02-17 ran in parallel, so the real check printed "No upstream records affected.".

**Impact:** Matching is proven by fixture records only, and records must use product keys the advisory understands.
**Source:** 02-18-SUMMARY.md

### The `eventmodeling` template was not rendered

The syntax was copied from the Mermaid 11.15+ documentation.

**Impact:** Rendering stays a human-judgment item.
**Source:** 02-19-SUMMARY.md

### `checkDependencyLicences` resolves in nine modules

The dry run of the CI invocation printed 9 matches, where the plan's HEAD value was 0 ("Task not found").

**Impact:** Confirms the per-module registration.
**Source:** 02-20-SUMMARY.md

### The 02-22 gate published five, not all GitHub drafts

The author's "all five" excluded UP-0010 and UP-0011.

**Impact:** Unpublished records stayed `open` and byte-identical, and the forum posts and clean-setup re-runs became author-owned follow-ups (later UAT gap G-02-5).
**Source:** 02-17-SUMMARY.md, 02-22-SUMMARY.md

### The INFRA-05 evidence is the author's own 12-hour observation

No multi-hour soak test ran; INFRA-05 rests on spike 004 plus the author's recorded observation (D-14).

**Impact:** The planner flagged this as an unclassified, unresolved assumption; STATE keeps the unlicensed-server behaviour as a concern for the quick start and CI.
**Source:** 02-23-PLAN.md, STATE.md

### Worktrees inherit the main checkout's plugin install

A print-mode session in a linked worktree listed both plugins and skills, while the same settings in an unrelated repository listed neither.

**Impact:** Documenting `--scope user` as a worktree alternative was unnecessary.
**Source:** 02-25-PLAN.md, 02-25-SUMMARY.md

### The colima stall did not reproduce in any of three clean variants

Go lookups took about 103 ms cold and 2-3 ms warm with no errors; untested hypotheses remain (host resolvers at the time, the rest of the user template, VM history).

**Impact:** UP-0011 was not reported, and its wording was later softened to "observed once".
**Source:** 02-26-SUMMARY.md, 02-REVIEW-DISPOSITION.md

### Bundle 2.27.5 already documented Kotlin 2.4.2x

The first removal criterion of UP-0010 was already met (latest action v4.39.5 with bundle 2.27.6; the repository pins v4.39.4 with bundle 2.27.5).

**Impact:** The remaining suspect is an Isolated Projects interaction.
**Source:** 02-26-SUMMARY.md

### Plan 02-27 did nothing by design

The `none` branch produced zero commits and `actuals.tokens: 1500`.

**Impact:** It still closed the UP-0011 item of G-02-5.
**Source:** 02-27-SUMMARY.md

### Plans 02-28 and 02-29 were halted, then resumed

02-28 halted because the forum held the post for moderation and put the new account on hold; the post became public the same day and the resumed run replaced the halted SUMMARY. 02-29 resumed from Task 2 after the author posted before the orchestrator's pre-submit look, which the ADR-0013 rule allows.

**Impact:** External waits need halt-and-resume plans and a deferred follow-up rather than blocking the phase.
**Source:** 02-28-SUMMARY.md, 02-29-SUMMARY.md, 02-UAT.md

### The wrapper's retry never fired at the green head

At 07f309d all ten CI jobs passed with 0 `retry-on-rate-limit:` and 0 `status code 429` lines.

**Impact:** The retry path is unexercised in CI, and one green run cannot prove the mirror eliminates the Plugin Portal rate limit.
**Source:** 02-30-SUMMARY.md

### The 429 came from the Gradle Plugin Portal chain, not only repo.maven.apache.org

The chain went from the Plugin Portal redirect to repo.maven.apache.org for kotlin-dsl library dependencies; the mirror answers 404 for the Plugin Portal marker, which then comes from the Portal behind it (a 404 does move on).

**Impact:** The Plugin Portal stays behind the mirror in the init script.
**Source:** 02-30-SUMMARY.md, 02-31-PLAN.md

### Doctor's whole-run retry and duplicate announcement are accepted

When the doctor job retries, `scripts/doctor.sh --ci` reruns every check, and under GitHub Actions the plain retry line and the annotation both print.

**Impact:** Accepted residual of the wrapper.
**Source:** 02-24-SUMMARY.md

### Dependency ordering shaped the gap-closure plans

02-31 depends on 02-24 (same `ci.yml` and governed `scripts/ci/**`); 02-30 depends on 02-24, 02-25, 02-26 and 02-31; 02-29 needs 02-28 (second-topic block); 02-28 depends on 02-30 so an external wait never blocks the CI gap.

**Impact:** The gap-closure wave ran in a fixed order rather than fully in parallel.
**Source:** 02-24-PLAN.md, 02-28-PLAN.md, 02-29-PLAN.md, 02-30-PLAN.md, 02-31-PLAN.md

### Three UAT tests of six failed after a passing verification

The first verification was `human_needed` at 5/5, yet UAT found a blocker (compose-smoke 429 flake) and two majors (plugins enabled but not installed; upstream drafts unpublished).

**Impact:** Eight gap-closure plans (02-24 to 02-31) and a re-verification were needed before the phase passed.
**Source:** 02-UAT.md, 02-VERIFICATION.md
