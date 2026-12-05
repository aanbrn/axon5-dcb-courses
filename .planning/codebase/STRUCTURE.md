---
last_mapped_commit: eff94c57e3a97c22c38c71ca396bbe7d315c776b
last_mapped_at: 2026-12-05
---
# Codebase Structure

**Analysis Date:** 2026-12-05

## Directory Layout

The layout is decided by ADR-0009. Projects get flat Gradle names, and nested directories are mapped with `projectDir` in `settings.gradle.kts`.

```
axon5-dcb-courses/
├── backend/
│   ├── contracts/
│   │   ├── kernel/            # :contracts-kernel — TypeID IDs, tags, value objects, rejections, idempotency key
│   │   ├── commands/          # :contracts-commands — commands + sealed results, CommandOverloaded
│   │   ├── events/            # :contracts-events — domain events, EventCatalogue, diagnostics/DecisionRecorded
│   │   └── queries/           # :contracts-queries — project declared, no sources yet
│   ├── serialization-jackson/ # :serialization-jackson — CoursesJsonModule, coursesJsonMapper()
│   ├── command-service/       # :command-service — the only service (Spring Boot + Axon)
│   ├── test-support/          # :test-support — Testcontainers environments (Axon Server, Postgres) for tests
│   └── architecture-rules/    # :architecture-rules — Konsist DCB rules + catalogue generator
├── tooling/
│   ├── code-rules/            # :code-rules — repo-wide Kotlin hygiene rules (Konsist)
│   └── doctor/                # :doctor — developer environment check
├── platform/                  # :platform — Java platform from the version catalog
├── build-logic/               # included build: convention plugins courses.* + governance checks
├── gradle/                    # wrapper, libs.versions.toml, verification metadata
├── compose.yaml, compose/     # local runtime (infra.yaml, postgres/, generated versions.env)
├── config/                    # detekt, spotless (ktfmt), vale
├── docs/                      # adr/, event-model/, catalogues/ (generated), upstream/, templates/, quick-start, tooling
├── governance/                # governed-paths.txt, dependency-licences.json, GSD config policy
├── scripts/                   # ci/, governance/, adr/, upstream/, doctor.sh, qodana.sh, format-staged.sh
├── lefthook.yml, mise.toml, qodana.yaml, renovate.json5, REUSE.toml, _typos.toml
└── settings.gradle.kts        # authoritative list of projects
```

The repository has no `frontend/`, `docs-site/`, `backend/query-service`, `backend/automation-service` or `backend/bff` yet. They are planned in ADR-0009 and arrive with their phases.

## Directory Purposes

**`backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/`:**
- Root package: `CommandServiceApplication.kt`, `CommandServiceConfiguration.kt`, `CommandServiceConfigurationEnhancer.kt`, `KotlinTagResolver.kt`, `UuidGeneratorIdentifierFactory.kt`
- `idempotency/`: `IdempotencyInterceptor.kt`, `IdempotencyMetadataProvider.kt`, `CommandFingerprint.kt`, `CommandOutcomes.kt`
- `capture/`: `DecisionCaptureEngine.kt`, `DecisionRecord.kt`, `DecisionRecorder.kt`, `DecisionRecordPublisher.kt`, `DecisionReferenceProvider.kt`, `RejectionCodeInterceptor.kt`, `DecisionCaptureKeys.kt`
- `retry/`: `ConflictRetry.kt`, `ConflictRetryProperties.kt`, `FullJitterRetryPolicy.kt`, `CommandOverloadedException.kt`
- `slice/`: `EventNames.kt` plus one package per command: `createcourse/CreateCourseSlice.kt`, `registerstudent/RegisterStudentSlice.kt`, `subscribe/SubscribeStudentSlice.kt`, `unsubscribe/UnsubscribeStudentSlice.kt`
- Resources: `src/main/resources/application.yml`

**`backend/command-service/src/testFixtures/.../command/fixtures/`:**
- Purpose: Test helpers that the service's own suites consume.
- Key files: `CommandServiceTestApplication.kt`, `CommandServiceFixture.kt`, `SliceRegistrations.kt`, `CollectingDecisionRecorder.kt`, `AppendBarrier.kt`, `ArrivalBarrier.kt`

**`backend/contracts/kernel/src/testFixtures/.../kernel/fixtures/`:** `TestIds.kt`, `IdArbs.kt`, `ClockedUuidV7Generator.kt`, `UuidV7Assertions.kt`, `InParallel.kt`. Consumed by the command-service suites.

**`backend/architecture-rules/`:** `src/main` holds `BackendScopes.kt` and `catalogue/` (`RuleCatalogue`, `RejectionCatalogue`, `GenerateCatalogues`, `Requirements`, `MarkdownTable`). `src/architectureTest` holds the rule suites (`SliceArchitectureTest`, `ContractsArchitectureTest`, `DiagnosticsIsolationArchitectureTest`, ...).

**`build-logic/src/main/kotlin/`:** Convention plugins `courses.kotlin-library`, `courses.test-suites`, `courses.architecture-tests`, `courses.coverage`, `courses.governance`, `courses.licences`, `courses.root` and `courses.settings`. Task classes live under `io/github/aanbrn/courses/buildlogic/` (`governance/TestFixturesCheck.kt`, `AdrCheck.kt`, `DependencyLicenceCheck.kt`, `diagrams/RenderDiagrams.kt`, `ComposeVersions.kt`, ...).

## Key File Locations

**Entry Points:**
- `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceApplication.kt`: service `main`
- `compose.yaml`: `docker compose up -d --wait` (infrastructure only)

**Configuration:**
- `settings.gradle.kts`: projects and `projectDir` mapping
- `gradle/libs.versions.toml`: all versions, consumed through `:platform`
- `.java-version`, `mise.toml`: tool versions
- `backend/command-service/src/main/resources/application.yml`: Axon Server address and retry settings (`courses.command.retry.*`)
- `compose/versions.env`: generated by `./gradlew generateComposeVersions`. Never edit it by hand.

**Core Logic:** `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/`

**Testing:** Per-module suites in `src/test`, `src/componentTest`, `src/integrationTest` and `src/architectureTest` (ADR-0010, `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`).

## Naming Conventions

**Files:**
- One file per slice, `<Command>Slice.kt`, holding the key/ID class, decision model, ID resolver and `<Command>Handler`.
- Contracts: one file per command (`SubscribeStudent.kt`). Events are grouped by area (`CourseEvents.kt`, `StudentEvents.kt`).
- Tests: `<Subject>Test.kt` (unit), `<Subject>ComponentTest.kt`, `<Subject>IntegrationTest.kt`, `<Rule>ArchitectureTest.kt`.

**Directories:**
- Gradle project names are flat and kebab-case (`:contracts-kernel`). Directories nest (`backend/contracts/kernel`).
- Packages follow `io.github.aanbrn.courses.<module>[.<area>]`, with slice packages in lowercase without separators (`slice.registerstudent`). Fixtures go under `.fixtures`.

## Where to Add New Code

**New command (slice):**
- Command + sealed result: `backend/contracts/commands/src/main/kotlin/io/github/aanbrn/courses/contracts/commands/<Command>.kt`
- Events: `backend/contracts/events/.../events/` and register them in `EventCatalogue.kt` (ADR-0023)
- Slice: `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/slice/<lowercase>/<Command>Slice.kt`
- Unit test: `backend/command-service/src/test/kotlin/io/github/aanbrn/courses/command/slice/<lowercase>/<Command>Test.kt` (`AxonTestFixture`). Add the slice to `testFixtures/.../fixtures/SliceRegistrations.kt`.
- Integration test: `backend/command-service/src/integrationTest/kotlin/io/github/aanbrn/courses/command/<Command>IntegrationTest.kt`
- Event-model page: `docs/event-model/<slice>.md` + `.mmd`, with rendered SVGs (ADR-0017)

**Cross-cutting command behaviour:** Use the `idempotency/`, `capture/` or `retry/` packages, wired in `CommandServiceConfigurationEnhancer.kt`. Never put it in a slice.

**New service (query/automation/BFF):** `backend/<service-name>/`. Add it to `include(...)` and map it with `project(":<name>").projectDir = file("backend/<name>")` in `settings.gradle.kts` (ADR-0009).

**Utilities:**
- Code that any `main` needs goes in the `main` of the owning module (shared message types go in `contracts-kernel`).
- Test helpers for other modules' tests go in `src/testFixtures/.../fixtures/`. Infrastructure test environments go in `backend/test-support`. `checkTestFixtures` enforces ADR-0010.

## Special Directories

**`build/` (root and per module):** Build output. Generated: Yes. Committed: No.
**`docs/catalogues/`:** Rule and rejection catalogues generated by `GenerateCatalogues.kt`. Generated: Yes. Committed: Yes.
**`docs/event-model/*.svg`:** Rendered from `.mmd`. Generated: Yes. Committed: Yes.
**`compose/versions.env`:** Generated from the catalog. Committed: Yes.
**`docs/upstream/`:** Upstream records UP-NNNN, referenced by `// UPSTREAM:` markers. Committed: Yes.
**`.planning/`:** GSD planning artifacts. Committed: Yes.

---

*Structure analysis: 2026-12-05*
