---
last_mapped_commit: 941832b53cfbe23a80e6d06c96f446352e1c609a
last_mapped_at: 2026-12-06
---
# Codebase Structure

**Analysis Date:** 2026-12-06

## Directory Layout

```
axon5-dcb-courses/
├── backend/                         # All JVM backend code (ADR-0009)
│   ├── contracts/
│   │   ├── kernel/                  # :contracts-kernel   IDs, tags, value objects, Rejection, UUIDv7 generator
│   │   ├── commands/                # :contracts-commands commands + sealed results + rejection tables
│   │   ├── events/                  # :contracts-events   events, EventCatalogue, diagnostics/DecisionRecorded
│   │   └── queries/                 # :contracts-queries  build script only, no sources yet
│   ├── serialization-jackson/       # :serialization-jackson  CoursesJsonModule + golden event JSON
│   ├── command-service/             # :command-service    Spring Boot command service (slices + cross-cutting)
│   ├── test-support/                # :test-support       Testcontainers singletons (Axon Server, PostgreSQL)
│   ├── backend-rules/               # :backend-rules      Konsist DCB rules of the backend
│   └── catalogues/                  # :catalogues         generator of docs/catalogues + its tests
├── tooling/
│   ├── code-rules/                  # :code-rules  repo-wide Konsist rules + shared ArchitectureScopes
│   └── doctor/                      # :doctor      environment checks (./gradlew doctor)
├── platform/                        # :platform    java-platform importing all BOMs
├── build-logic/                     # included build: convention plugins + governance/diagram/coverage tasks
├── gradle/                          # libs.versions.toml, wrapper, gradle-daemon-jvm.properties
├── compose.yaml                     # local runtime entry point (includes compose/infra.yaml)
├── compose/                         # infra.yaml, versions.env (generated), postgres/init scripts
├── docs/
│   ├── adr/                         # ADRs (MADR)
│   ├── catalogues/                  # generated business-rules.md, rejection-codes.md
│   ├── event-model/                 # one page + .mmd + light/dark SVG per command, overview board
│   ├── upstream/                    # upstream records (ADR-0013)
│   ├── templates/                   # adr, doc-page, event-model-slice, upstream-issue, upstream-record
│   └── local-runtime.md, tooling.md, build-performance.md
├── config/                          # detekt (detekt.yml, stale-suppression-variants.yml), spotless headers, vale styles
├── governance/                      # governed-paths.txt, gsd-config-policy.json, dependency-licences.json, gsd-version
├── scripts/                         # doctor.sh, qodana.sh, format-staged.sh, github-settings.sh,
│                                    # ci/, governance/, adr/, upstream/ (each script has a test-*.sh sibling)
├── .github/                         # workflows, rulesets, composite actions, labels, settings, PR template
├── .qodana/                         # Qodana profile, entry points, Axon plugin properties
├── .planning/                       # GSD planning artifacts (phases, quick, research, spikes, codebase)
├── .claude/                         # tracked: settings.json, CLAUDE.md, skills (ADR-0014, ADR-0043)
├── LICENSES/, REUSE.toml, NOTICE    # REUSE licensing
├── settings.gradle.kts              # project list + projectDir mapping
├── build.gradle.kts                 # root: courses.formatting, diagrams, compose-versions, governance, coverage, kover
├── mise.toml, mise.lock, .mise/locks# pinned CLI tools
├── .java-version, .nvmrc            # JDK and Node versions (single source)
├── lefthook.yml                     # pre-commit hook (format, gitleaks, reuse, ...)
├── qodana.yaml, renovate.json5      # Qodana gate, Renovate config
├── .vale.ini, _typos.toml           # prose lint and spell check (ADR-0019)
└── build-performance.scenarios      # gradle-profiler scenarios
```

Planned top-level and backend directories that do not exist yet (ADR-0009, `settings.gradle.kts` header comment): `backend/query-service`, `backend/automation-service`, `backend/bff`, `frontend/`, `docs-site/`.

## Directory Purposes

**`backend/contracts/kernel`:**
- Purpose: The vocabulary shared by every message and service.
- Contains: Value-class IDs, TypeID codec, tag registry, metadata keys, namespaces, rejection base types, validated value objects, UUIDv7 generator.
- Key files: `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Ids.kt`, `TypedId.kt`, `TypeId.kt`, `Tags.kt`, `MessageNamespace.kt`, `MetadataKeys.kt`, `Rejection.kt`, `StateChangingCommand.kt`, `CourseName.kt`, `UuidGenerator.kt`
- Test fixtures: `backend/contracts/kernel/src/testFixtures/kotlin/io/github/aanbrn/courses/contracts/kernel/fixtures/` (`TestIds.kt`, `InParallel.kt`, `UuidV7Assertions.kt`)
- Test resources: `backend/contracts/kernel/src/test/resources/typeid/{valid,invalid}.yml` (TypeID spec vectors)

**`backend/contracts/commands`:**
- Purpose: One file per command with its sealed result and rejection table.
- Key files: `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/CreateCourse.kt`, `RegisterStudent.kt`, `SubscribeStudent.kt`, `UnsubscribeStudent.kt`, `CommandOverloaded.kt`

**`backend/contracts/events`:**
- Purpose: Domain events grouped by area, the event catalogue and diagnostic events.
- Key files: `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/CourseEvents.kt`, `StudentEvents.kt`, `EventCatalogue.kt`, `diagnostics/DecisionRecorded.kt`

**`backend/contracts/queries`:**
- Purpose: Query messages for the planned query service and BFF.
- Contains: `build.gradle.kts` only (`api(:contracts-kernel)`, `compileOnly(axon-messaging)`).

**`backend/serialization-jackson`:**
- Purpose: The Jackson 3 module and mapper for all contracts.
- Key files: `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt`; golden files `backend/serialization-jackson/src/test/resources/golden/events/<Event>-v<N>.json`

**`backend/command-service`:**
- Purpose: The Spring Boot command service.
- Contains: Root package `io.github.aanbrn.courses.command` with application, configuration, enhancer, tag resolver and identifier factory; `capture/`, `idempotency/` and `retry/` cross-cutting packages; `slice/<lowercase>/` business slices plus `slice/EventNames.kt`.
- Key files: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/subscribestudent/SubscribeStudentSlice.kt`, `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetry.kt`, `backend/command-service/src/main/resources/application.yml`
- Test fixtures: `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/` (`CommandServiceFixture.kt`, `SliceRegistrations.kt`, `CommandServiceTestApplication.kt`, `CollectingDecisionRecorder.kt`, `AppendBarrier.kt`, `ArrivalBarrier.kt`)
- Suites: `src/test` (unit, `AxonTestFixture`, mirrors the main package layout), `src/componentTest` (Spring context, no Axon Server), `src/integrationTest` (real Axon Server via `:test-support`; flat package `io.github.aanbrn.courses.command`)

**`backend/test-support`:**
- Purpose: JVM-backend infrastructure test library. Its helpers live in `main` because the whole module is a test library.
- Key files: `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt`, `PostgresEnvironment.kt`, `ContainerImages.kt`

**`backend/backend-rules`:**
- Purpose: Backend structure rules (Konsist, ArchUnit). The module has only the `architectureTest` source set.
- Key files: `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt`, `SliceArchitectureTest.kt`

**`backend/catalogues`:**
- Purpose: The generator of `docs/catalogues/*.md` and its tests. `:backend-rules` reads its tests, tags and requirement ID format.
- Key files: `backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/GenerateCatalogues.kt` (`RuleCatalogue.kt`, `RejectionCatalogue.kt`, `Requirements.kt`, `MarkdownTable.kt`, `PageOrigin.kt`), `backend/catalogues/src/architectureTest/kotlin/io/github/aanbrn/courses/catalogues/CatalogueArchitectureTest.kt`

**`tooling/code-rules`:**
- Purpose: Repository-wide Konsist rules and the shared `ArchitectureScopes`/`KotlinCodeView`/`SuppressAnnotation`.
- Key files: `tooling/code-rules/src/main/kotlin/io/github/aanbrn/courses/coderules/ArchitectureScopes.kt`, `tooling/code-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/coderules/TestNamingArchitectureTest.kt`

**`tooling/doctor`:**
- Purpose: The Testcontainers probe and the `doctor` aggregate task.
- Key files: `tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt`, `tooling/doctor/build.gradle.kts`

**`platform`:**
- Purpose: `java-platform` with every BOM and a few constraints; the only place versions enter module builds.
- Key files: `platform/build.gradle.kts`

**`build-logic`:**
- Purpose: Convention plugins and the task classes of every repository check.
- Contains: Precompiled script plugins in `build-logic/src/main/kotlin/` (`courses.kotlin-jvm`, `courses.detekt`, `courses.test-suites`, `courses.architecture-tests`, `courses.coverage`, `courses.governance`, `courses.licences`, `courses.formatting`, `courses.diagrams`, `courses.compose-versions`, `courses.settings`); task classes in `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/`, one package per concern: `architecturetests/` (the Kotlin scripts that the test JVM of the architecture rules gets), `buildscripts/` (the lint of the Gradle build scripts), `coverage/` (the coverage policy, the reader and the measurement of the Kover report, and their two tasks), `daemonjvm/` (the daemon JVM criteria against `.java-version`), `detekt/` (the detekt gates), `diagrams/` (the Mermaid diagrams), `documents/` (the checks of the repository's Markdown documents, their readers and the generator of the upstream index), `formatting/` (the guards of the formatter toolchain that Spotless runs), `generatedfiles/` (the check that a committed generated file is fresh), `governance/` (agent change control: governed paths, ask rules, hooks, GSD config policy), `images/` (the container images of the version catalog), `licences/` (the dependency licence policy and the `NOTICE` file), `qodana/` (the Qodana profile policy) and `testfixtures/` (the content rule of test fixtures, ADR-0058); the root package holds only the shared helpers `ExcludedDirectories.kt`, `ExecutableOnPath.kt`, `InputFiles.kt`, `JavaVersionFile.kt`, `MajorVersion.kt`, `ProblemReport.kt` and `SecureXml.kt`; TestKit suite in `build-logic/src/functionalTest/` (shared `GradleFixture.kt`).
- Key files: `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`, `build-logic/src/main/kotlin/courses.kotlin-jvm.gradle.kts`, `build-logic/src/main/kotlin/courses.detekt.gradle.kts`, `build-logic/src/main/kotlin/courses.governance.gradle.kts`, `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/testfixtures/TestFixturesCheck.kt`, `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/documents/UpstreamRecordCheck.kt`

**`docs/`:**
- Purpose: Reference documentation that is checked by the build.
- Contains: ADRs (`docs/adr/NNNN-kebab-title.md`, checked by `checkAdrs`), upstream records (`docs/upstream/NNNN-kebab-title.md`, checked by `checkUpstreamRecords`), event-model pages (checked by `EventModelPageArchitectureTest`), generated catalogues (checked by `CatalogueArchitectureTest`), Mermaid sources rendered to SVG (`renderDiagrams`/`checkDiagrams`, ADR-0017), tool inventory `docs/tooling.md` (checked by `checkToolingInventory`).

**`compose/`:**
- Purpose: Local runtime pieces.
- Key files: `compose/infra.yaml` (Axon Server, PostgreSQL, `probe` profile), `compose/versions.env` (generated), `compose/postgres/init/01-service-databases.sh` (`query_service`, `automation_service` databases)

**`scripts/`:**
- Purpose: Shell entry points for developers, hooks and CI.
- Key files: `scripts/doctor.sh`, `scripts/qodana.sh`, `scripts/format-staged.sh`, `scripts/governance/ask-governed-edit.sh`, `scripts/governance/ask-governed-merge.sh` (ADR-0015 hooks), `scripts/governance/check-governed-files.sh`, `scripts/ci/maven-central-mirror.init.gradle.kts`, `scripts/upstream/changed-dependencies.sh`. Each script `x.sh` has a `test-x.sh` beside it.

**`governance/`:**
- Purpose: Policy data that build checks and hooks read.
- Key files: `governance/governed-paths.txt` (paths whose edits require author confirmation), `governance/dependency-licences.json` (`checkDependencyLicences`), `governance/gsd-config-policy.json` (`checkGsdConfigPolicy`), `governance/gsd-version`

**`.planning/`:**
- Purpose: GSD artifacts. `PROJECT.md`, `REQUIREMENTS.md`, `ROADMAP.md`, `STATE.md`, `config.json`; `phases/NN-slug/`, `quick/YYMMDD-xxx-slug/`, `research/`, `spikes/` (standalone spike Gradle build), `debug/`, `todos/`, `seeds/`, `codebase/`.

## Key File Locations

**Entry Points:**
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt`: command service `main`
- `compose.yaml`: `docker compose up -d --wait` starts Axon Server and PostgreSQL
- `backend/catalogues/src/main/kotlin/io/github/aanbrn/courses/catalogues/GenerateCatalogues.kt`: `generateCatalogues` task main
- `tooling/doctor/src/main/kotlin/io/github/aanbrn/courses/doctor/TestcontainersProbe.kt`: `testcontainersProbe` main

**Configuration:**
- `settings.gradle.kts`: project list and `projectDir` mapping
- `gradle/libs.versions.toml`: every version and image tag, consumed through `:platform` and `ContainerImageArguments`
- `platform/build.gradle.kts`: BOM imports and constraints
- `.java-version`, `.nvmrc`, `mise.toml`: tool versions
- `backend/command-service/src/main/resources/application.yml`: Axon Server address, Jackson converter, health exposure, `courses.command.retry.*`
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/retry/ConflictRetryProperties.kt`: `@ConfigurationProperties("courses.command.retry")`
- `config/detekt/detekt.yml`: detekt rules
- `.qodana/profiles/courses.xml`, `qodana.yaml`: Qodana gate
- `.claude/settings.json`: Claude Code ask rules and governance hooks (checked by `checkClaudeGovernanceSettings`)
- `renovate.json5`: dependency update rules

**Core Logic:**
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/`: decision models and handlers
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`: all Axon wiring around the slices
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/capture/DecisionCaptureEngine.kt`: decision capture around the conditional append

**Testing:**
- `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`: defines the `test`, `componentTest` and `integrationTest` suites and wires them into `check`
- `build-logic/src/main/kotlin/courses.architecture-tests.gradle.kts`: adds the `architectureTest` suite
- `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/CommandServiceFixture.kt`: the production-wired `AxonTestFixture`
- `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/SubscribeRaceIntegrationTest.kt`: concurrency proof of the capacity and per-student invariants

## Naming Conventions

**Files:**
- One file per command slice, `<Command>Slice.kt` (ADR-0026): `slice/subscribestudent/SubscribeStudentSlice.kt`.
- One contract file per command, `<Command>.kt`, holding the command, `<Command>Result` and `<Command>Rejection`: `contracts/commands/SubscribeStudent.kt`.
- Events grouped by area: `CourseEvents.kt`, `StudentEvents.kt`. Diagnostic events in `events/diagnostics/`.
- Decision models end in `Decision` (`SubscriptionDecision`), composite keys end in `Key` (`SubscriptionKey`, `EnrolmentKey`, `NewCourseKey`), resolvers end in `Resolver`.
- Test classes end with the suffix of their suite and no other suite suffix (`TestNamingArchitectureTest`): `<Subject>Test.kt` (unit), `<Subject>ComponentTest.kt`, `<Subject>IntegrationTest.kt`, `<Rule>ArchitectureTest.kt`, `<Subject>FunctionalTest.kt` (build-logic TestKit). Test functions have block bodies.
- Golden files: `<EventName>-v<version>.json`.
- Event-model pages: the kebab-case of the command class (`subscribe-student.md`, `.mmd`, `-light.svg`, `-dark.svg`).
- ADRs and upstream records: `NNNN-kebab-title.md`.
- Every source file starts with `// SPDX-License-Identifier: MIT` (`# SPDX-License-Identifier: MIT` in YAML/shell).

**Directories:**
- Gradle project names are flat kebab-case and mapped by `projectDir`: `backend/contracts/kernel` is `:contracts-kernel`, `tooling/code-rules` is `:code-rules`. Services are named like their compose service and image.
- Packages follow `io.github.aanbrn.courses.<module>[.<area>]`: `contracts.kernel`, `command.capture`, `serialization`, `testsupport`, `architecture`, `coderules`, `buildlogic.governance`.
- Slice packages are the command name in lowercase without separators: `command.slice.registerstudent`, `command.slice.createcourse`.
- Test fixtures live in a `.fixtures` sub-package: `io.github.aanbrn.courses.command.fixtures`.

## Where to Add New Code

**New command (slice):**
- Command, sealed result and rejection table: `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/<Command>.kt`
- New events: `backend/contracts/events/src/main/kotlin/io/github/aanbrn/courses/contracts/events/<Area>Events.kt`, listed in `EventCatalogue.kt`, with a golden file `backend/serialization-jackson/src/test/resources/golden/events/<Event>-v1.json` (ADR-0023)
- New tag key: `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Tags.kt`
- Slice: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/<lowercase>/<Command>Slice.kt`
- Register the command in `STATE_CHANGING_COMMANDS` (`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/idempotency/StateChangingCommands.kt`)
- Register the slice for plain-Axon tests in `backend/command-service/src/testFixtures/kotlin/io/github/aanbrn/courses/command/fixtures/SliceRegistrations.kt`
- Unit test: `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/<lowercase>/<Command>Test.kt` (`CommandServiceFixture`, requirement `@Tag`s)
- Integration test: `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/<Subject>IntegrationTest.kt`
- Event-model page: `docs/event-model/<command-kebab>.md` from `docs/templates/event-model-slice.md`, plus `.mmd`, rendered SVGs (`./gradlew renderDiagrams`) and a link from `docs/event-model/overview.md`
- Regenerate catalogues: `./gradlew :catalogues:generateCatalogues`

**Cross-cutting command behaviour:**
- Implementation: the `capture/`, `idempotency/` or `retry/` package under `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/`
- Wiring: `CommandServiceConfigurationEnhancer.kt`. Never inside a slice.
- Unit tests: the matching package under `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/`

**New service (query, automation, BFF):**
- Directory: `backend/<service-name>/` (`query-service`, `automation-service`, `bff`), named like its compose service and image.
- Registration: add `":<service-name>"` to `include(...)` and `project(":<service-name>").projectDir = file("backend/<service-name>")` in `settings.gradle.kts`. Add `kover(project(":<service-name>"))` in the root `build.gradle.kts`.
- Build script: `plugins { id("courses.test-suites") }`, plus `java-test-fixtures` only if several test suites, its own or those of other modules, share its helpers (ADR-0058).
- Contracts: the query service depends on `:contracts-events` and `:contracts-queries`; the BFF on `:contracts-commands` and `:contracts-queries`, never on events (ADR-0009 D-02).
- Queries: `backend/contracts/queries/src/main/kotlin/io/github/aanbrn/courses/contracts/queries/`
- Database: `compose/postgres/init/01-service-databases.sh` already creates `query_service` and `automation_service`; `PostgresEnvironment` in `backend/test-support` serves component tests.
- Architecture rules: extend `backend/backend-rules/src/architectureTest/kotlin/io/github/aanbrn/courses/backendrules/BackendScopes.kt` and add rules in the same package.

**New shared value type or ID:**
- Implementation: `backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/`
- Serialization: `backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt`
- Tests: `backend/contracts/kernel/src/test/kotlin/io/github/aanbrn/courses/contracts/kernel/`, round trip in `backend/serialization-jackson/src/test/kotlin/io/github/aanbrn/courses/serialization/JsonRoundTripTest.kt`

**New upstream workaround:**
- Record: `docs/upstream/NNNN-kebab-title.md` from `docs/templates/upstream-record.md`
- Marker: `// UPSTREAM: UP-NNNN <reason>` at every workaround site (ADR-0013, `checkUpstreamRecords`)

**New generated and committed file:**
- A generator task plus a `GeneratedFileCheck` (expected text, committed file, fix command) registered in `check` by the convention plugin of its concern, as `courses.compose-versions` does with `checkComposeVersions` for `compose/versions.env`. INFRA-17 reuses it for `.env.example`.

**New architectural decision:**
- `docs/adr/NNNN-kebab-title.md` from `docs/templates/adr.md` (`checkAdrs`)

**Utilities:**
- Code that any `main` source set needs: `main` of the owning module (ADR-0058; shared message types in `:contracts-kernel`).
- Test helpers that several test suites share: `src/testFixtures/kotlin/.../fixtures/` of the owning module (`checkTestFixtures`, ADR-0058).
- Infrastructure test environments (containers): `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/`
- Build checks and conventions: `build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/` with a FunctionalTest in `build-logic/src/functionalTest/kotlin/io/github/aanbrn/courses/buildlogic/`.

## Special Directories

**`build/` (root and per module):**
- Purpose: Gradle output, reports (`build/reports/kover`, `build/reports/governance`)
- Generated: Yes
- Committed: No

**`docs/catalogues/`:**
- Purpose: Business-rule and rejection-code catalogues produced by `GenerateCatalogues.kt`
- Generated: Yes
- Committed: Yes (`CatalogueArchitectureTest` fails on drift)

**`docs/event-model/*.svg`:**
- Purpose: Light/dark renderings of `.mmd` sources
- Generated: Yes (`./gradlew renderDiagrams`)
- Committed: Yes (`checkDiagrams` fails on drift)

**`compose/versions.env`:**
- Purpose: Image references for compose, written from `gradle/libs.versions.toml`
- Generated: Yes (`./gradlew generateComposeVersions`; never edit by hand)
- Committed: Yes (`checkComposeVersions` fails on drift)

**`docs/upstream/`:**
- Purpose: Upstream records UP-NNNN referenced by `UPSTREAM: UP-NNNN` markers (ADR-0013)
- Generated: No
- Committed: Yes

**`.planning/`:**
- Purpose: GSD planning artifacts. `.planning/state.json` is derived and untracked.
- Generated: Partly
- Committed: Yes

**`.planning/spikes/`:**
- Purpose: Standalone spike Gradle build whose versions come from the main catalog. It is not part of the main build.
- Generated: No
- Committed: Yes

**`.claude/`:**
- Purpose: Only `settings.json`, `CLAUDE.md` and the skills that ADR-0014 and ADR-0043 admit are tracked. The GSD install (`.claude/gsd-core/`) stays untracked.
- Generated: No
- Committed: Partly

**`.mise/locks/`:**
- Purpose: Sidecar lockfiles referenced by `mise.lock`
- Generated: Yes (mise)
- Committed: Yes

**`.env`:**
- Purpose: Untracked local pass-through variables read by Compose itself (template: `.env.example`)
- Generated: No
- Committed: No

**`.gradle/`, `.kotlin/`, `.idea/`, `.build/`, `.gsd/`, `.playwright-mcp/`:**
- Purpose: Local tool caches and IDE state
- Generated: Yes
- Committed: No

---

*Structure analysis: 2026-12-06*
