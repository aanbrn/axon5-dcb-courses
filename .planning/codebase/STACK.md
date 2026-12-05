---
last_mapped_commit: 1c205eee30be93ab689c5922e74df1e5a8f84a9e
last_mapped_at: 2026-12-05
---
# Technology Stack

**Analysis Date:** 2026-12-05

## Languages

**Primary:**
- Kotlin 2.4.21 - every backend module (`backend/**/src/**/*.kt`), the tooling modules (`tooling/**`) and the
  convention plugins and governance checks of `build-logic/` (`build-logic/src/main/kotlin/**`). Version pinned as
  `kotlin` in `gradle/libs.versions.toml`.
- Kotlin DSL (Gradle `*.gradle.kts`) - all build scripts: `settings.gradle.kts`, `build.gradle.kts`,
  `platform/build.gradle.kts`, per-module `backend/**/build.gradle.kts`, precompiled script plugins
  `build-logic/src/main/kotlin/courses.*.gradle.kts`.

**Secondary:**
- Bash - repository scripts under `scripts/` (`scripts/doctor.sh`, `scripts/qodana.sh`, `scripts/format-staged.sh`,
  `scripts/ci/*.sh`, `scripts/governance/*.sh`, `scripts/adr/*.sh`, `scripts/upstream/*.sh`) and the PostgreSQL init
  script `compose/postgres/init/01-service-databases.sh`. Each `scripts/**/foo.sh` has a shell test `test-foo.sh`.
- YAML - Spring config (`backend/command-service/src/main/resources/application.yml`), Compose (`compose.yaml`,
  `compose/infra.yaml`), GitHub workflows (`.github/workflows/*.yml`), `qodana.yaml`, `lefthook.yml`.
- Markdown + Mermaid - docs (`docs/**`), ADRs (`docs/adr/*.md`), Event Modeling diagrams (`docs/event-model/*.mmd`
  rendered to committed light/dark SVGs).
- TypeScript / React - Not detected. No `frontend/` directory exists; `settings.gradle.kts` reserves the name.

## Runtime

**Environment:**
- JDK 25 - single source of truth `.java-version` (contents `25`). `courses.kotlin-library` reads it into
  `kotlin.jvmToolchain` (`build-logic/src/main/kotlin/courses.kotlin-library.gradle.kts`). Toolchains resolve through
  the Foojay resolver (`courses.settings.settings.gradle.kts`); the Gradle daemon JVM criteria and download URLs live
  in `gradle/gradle-daemon-jvm.properties` (checked by `checkDaemonJvm`).
- Node.js 26 - single source `.nvmrc` (contents `26`). Used only to run Prettier inside Spotless; checked by the
  `verifyNodeVersion` root task (`build-logic/src/main/kotlin/io/github/aanbrn/courses/buildlogic/VerifyNodeVersion.kt`).
- Test JVMs run with `--enable-native-access=ALL-UNNAMED` (grpc-netty-shaded and JNA load native code), set in
  `build-logic/src/main/kotlin/courses.test-suites.gradle.kts`.

**Package Manager:**
- Gradle 9.9.3 via wrapper (`gradle/wrapper/gradle-wrapper.properties`, distribution checksum pinned,
  `validateDistributionUrl=true`).
- mise (`mise.toml`, `min_version = "2026.11.14"`) installs every CLI tool, `locked = true` with per-platform
  checksums in `mise.lock`; pipx tools install from committed locks in `.mise/locks/`.
- Lockfile: `mise.lock` present. Gradle dependency locking / `verification-metadata.xml`: not present.
- pnpm: Not detected (no `package.json`).

## Frameworks

**Core:**
- Spring Boot 4.1.3 - application framework of `:command-service` (`CommandServiceApplication.kt`). Imported as BOM
  `spring-boot-bom` in `platform/build.gradle.kts`. The Spring Boot Gradle plugin is not applied (no `bootRun`, no
  `bootBuildImage` task).
- Spring WebFlux (`spring-boot-starter-webflux`) - serves only the actuator endpoints of `:command-service`, no
  servlet container.
- Spring Boot Actuator - health endpoint plus liveness/readiness probes only
  (`backend/command-service/src/main/resources/application.yml`).
- Axon Framework 5.4.2 (OSS, `org.axonframework:axon-framework-bom`) - `axon-messaging`, `axon-eventsourcing`,
  `axon-modelling`, `axon-kotlin` (extension `org.axonframework.extensions.kotlin`). DCB decision models, command
  handling, tags, `EventCriteria`, `ConfigurationEnhancer`.
- Axoniq Framework 5.4.2 (`io.axoniq.framework:axoniq-framework-bom`) - `axoniq-spring-boot-starter`,
  `axon-server-connector`, `axoniq-testcontainer`. Commercial terms (free for dev/CI); listed as licence exceptions in
  `governance/dependency-licences.json`.
- Jackson 3.3.0 (`tools.jackson`) - payload conversion; `jackson-databind`, `jackson-module-kotlin`; annotations stay
  `com.fasterxml.jackson.core:jackson-annotations`. Aligned explicitly via `jackson-bom` in `platform/build.gradle.kts`
  ahead of the Boot-managed version.

**Testing:**
- JUnit 6.1.3 (`junit-bom`) - test platform for every suite, `useJUnitJupiter(libs.versions.junit)`.
- Kotest 6.2.7 - `kotest-assertions-core` and `kotest-property` only (no Kotest runner).
- Axon `axon-test` (`AxonTestFixture`) and `axon-kotlin-test` 5.4.2 - given/when/then for decisions
  (`backend/command-service/src/testFixtures/kotlin/.../fixtures/CommandServiceFixture.kt`).
- Testcontainers 2.0.5 (`testcontainers`, `testcontainers-postgresql`) + `axoniq-testcontainer` - container
  singletons in `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/`.
- Awaitility (Boot-managed) - eventual-consistency polling, added to every suite by `courses.test-suites`.
- Spring Boot test starter - component and integration suites of `:command-service`.
- Konsist 1.0.0-beta.1 - architecture rules in the `architectureTest` suites of `:architecture-rules` and `:code-rules`.
- Gradle TestKit - functional tests of `build-logic` (`build-logic/src/functionalTest/**`, run in four lanes).

**Build/Dev:**
- Gradle convention plugins in included build `build-logic/` (`courses.settings`, `courses.root`,
  `courses.governance`, `courses.coverage`, `courses.kotlin-library`, `courses.test-suites`,
  `courses.architecture-tests`, `courses.licences`).
- Spotless 8.12.0 - ktfmt 0.65 (`kotlinlangStyle`) for `*.kt`/`*.kts`, Prettier 3.10.1 for Markdown/YAML/JSON, taplo
  for TOML, shfmt for shell, licence headers from `config/spotless/license-header*.txt`
  (`build-logic/src/main/kotlin/courses.root.gradle.kts`).
- detekt 2.0.0-alpha.6 (`dev.detekt`) - type-resolved analysis on every compilation, config
  `config/detekt/detekt.yml`, no baseline; stale-suppression mutation check.
- Dokka 2.3.0 - KDoc HTML with `failOnWarning`, wired into `check`.
- Kover 0.9.11 - per-module coverage of every suite; root aggregation and tier thresholds in
  `build-logic/src/main/kotlin/courses.coverage.gradle.kts` (`CoverageTiers`: whole backend 80 % lines / 70 % branches,
  high tier 95 % / 90 %).
- CycloneDX Gradle plugin 3.6.1 - per-module SBOM of runtime classpaths (`build/licences/bom.json`) feeding
  `checkDependencyLicences` (`courses.licences.gradle.kts`).
- Foojay resolver 1.0.0 - JDK toolchain download.
- Qodana JVM Community 2026.3 (image pinned by digest in `qodana.yaml`) with profile `.qodana/profiles/courses.xml`
  and the Axon IntelliJ plugin version in `.qodana/axon-plugin.properties`; run by `scripts/qodana.sh`.
- Mermaid CLI 12.0.1 container (`image-mermaid-cli` in the catalog) - `renderDiagrams` / `checkDiagrams` root tasks.
- lefthook 2.2.4 pre-commit hook (`lefthook.yml`): format, gitleaks, reuse, typos, vale, actionlint, zizmor, shellcheck.
- CLI lint tools via mise: gitleaks 8.30.1, actionlint 1.7.12, shellcheck 0.11.0, zizmor 1.33.1,
  editorconfig-checker 4.0.2, typos 1.52.2, vale 3.29.0, reuse 6.3.0, shfmt 3.14.1, taplo 0.10.0, gradle-profiler
  0.26.0, renovate 45.3.2 (config validator), jq 1.8.2, gh 2.106.0.

## Key Dependencies

**Critical:**
- `io.axoniq.framework:axoniq-spring-boot-starter` - Axon auto-configuration on Spring Boot, `@EventSourced`
  stereotype; the command service's whole Axon wiring depends on it.
- `io.axoniq.framework:axon-server-connector` (pulls `io.axoniq:axonserver-connector-java`) - gRPC client to the DCB
  event store; the only DCB-capable store in use.
- `org.axonframework:axon-eventsourcing` / `axon-messaging` / `axon-modelling` - `EventStore`, `EventStorageEngine`,
  `TagResolver`, `CommandBus`, `EventCriteria`, interceptor and correlation registries decorated in
  `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/CommandServiceConfigurationEnhancer.kt`.
- `org.axonframework.extensions.kotlin:axon-kotlin` - Kotlin nullability and value-class support for handlers.
- `com.fasterxml.uuid:java-uuid-generator` 5.2.0 - UUIDv7 generation behind TypeID entity IDs
  (`backend/contracts/kernel/src/main/kotlin/io/github/aanbrn/courses/contracts/kernel/Version7UuidGenerator.kt`),
  plugged into Axon via `META-INF/services/org.axonframework.common.IdentifierFactory` ->
  `UuidGeneratorIdentifierFactory`. Constrained in `:platform` (not in any BOM).
- `tools.jackson.module:jackson-module-kotlin` - Kotlin serialization in `CoursesJsonModule`
  (`backend/serialization-jackson/src/main/kotlin/io/github/aanbrn/courses/serialization/CoursesJsonModule.kt`).
- `kotlin-reflect` - used by `KotlinTagResolver` to read `@EventTag` value-class properties.

**Infrastructure:**
- `org.postgresql:postgresql` - JDBC driver, used only by the component test of `PostgresEnvironment`.
- `ch.qos.logback:logback-classic` - test runtime logging (`src/*Test/resources/logback-test.xml`, root level WARN).
- `com.lemonappdev:konsist` - architecture rule engine and catalogue generator (`:architecture-rules`,
  `:code-rules`).
- `dev.detekt:detekt-core` - non-transitive runtime-only jar for the detekt-suppression architecture rule
  (`tooling/code-rules/build.gradle.kts`).

**Not present in the codebase:** Flyway, Spring Data JDBC, `JdbcTokenStore`, springdoc, OpenTelemetry, Micrometer
Axon metrics, `axon-reactor`, MockK, Gatling, any frontend package, Spring Boot Gradle plugin / `bootBuildImage`.
`docs/tooling.md` lists pnpm, pack, trivy, grype, syft, cosign, Structurizr and act as "not yet pinned".

## Configuration

**Dependency alignment:**
- `gradle/libs.versions.toml` is the single version source. Every `implementation`/`*Implementation` configuration
  receives `platform(project(":platform"))` automatically (`courses.kotlin-library.gradle.kts`).
- `platform/build.gradle.kts` (`java-platform`) imports the BOMs of Spring Boot, Axon Framework, Axoniq Framework,
  Testcontainers, Jackson, Kotlin, JUnit, Kotest and constrains `kotlin-stdlib`, `java-uuid-generator`, `konsist`.
- Declare new library coordinates without a version in `[libraries]` when a BOM governs them; add a `version.ref`
  plus a constraint in `:platform` otherwise.
- Container images are catalog entries `image-*` with tag and digest; `generateComposeVersions` writes
  `compose/versions.env`, and `ContainerImageArguments` passes them to test JVMs as system properties
  `courses.image.axonserver` / `courses.image.postgres`.

**Compiler:**
- `allWarningsAsErrors = true`, `-Xjsr305=strict`, `-Xjspecify-annotations=strict` on every Kotlin module
  (`courses.kotlin-library.gradle.kts`); `build-logic` also sets `allWarningsAsErrors`.

**Application:**
- `backend/command-service/src/main/resources/application.yml`: `spring.application.name=command-service`,
  `axon.converter.general=jackson`, `axon.axonserver.servers=localhost:8124`, actuator exposure `health` with probes,
  `courses.command.retry.{base=5ms, cap=250ms, max-retries=25}` bound to `ConflictRetryProperties`
  (`@ConfigurationProperties("courses.command.retry")`).
- Environment: `.env` file present (untracked, git-ignored) - contains local Compose overrides. `.env.example`
  documents the optional variables, all commented out.

**Gradle build:**
- `gradle.properties`: configuration cache (problems = fail), build cache, parallel, isolated projects, file-system
  watching, `-Xmx1g -XX:+UseParallelGC`.
- `settings.gradle.kts`: flat project names mapped to nested directories via `projectDir`;
  `RepositoriesMode.FAIL_ON_PROJECT_REPOS` with `mavenCentral()` only.
- Formatting configs: `.editorconfig`, `.prettierrc.yaml`, `.taplo.toml`, `config/spotless/`, `config/detekt/`.
- Prose/spelling configs: `.vale.ini` with vendored `config/vale/styles/`, `_typos.toml`.
- Licensing: `REUSE.toml`, `LICENSES/`, `NOTICE`, `governance/dependency-licences.json` (allowed: Apache-2.0, MIT,
  MIT-0, BSD-2/3, ISC, EPL-1.0/2.0, MPL-2.0; forbidden: GPL-*, AGPL-*; Axoniq artifacts as named exceptions).

## Platform Requirements

**Development:**
- mise (installs every pinned tool, `mise install`), JDK 25, Node 26, a Docker-compatible engine (colima, OrbStack or
  Docker Desktop) with Docker Compose, git. `scripts/doctor.sh` plus `./gradlew doctor` diagnose the environment.
- `docker compose up -d --wait` starts Axon Server and PostgreSQL (`compose.yaml` -> `compose/infra.yaml`).
- `./gradlew build` runs every check and every test suite; `./gradlew test` is the fast unit loop.

**Production:**
- Not applicable. No deployable image or deployment target exists in the repository; ADR-0008
  (`docs/adr/0008-container-images-with-buildpacks.md`) records Cloud Native Buildpacks as the image approach.

---

*Stack analysis: 2026-12-05*
