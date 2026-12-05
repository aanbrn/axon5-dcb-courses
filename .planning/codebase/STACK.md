---
last_mapped_commit: eff94c57e3a97c22c38c71ca396bbe7d315c776b
last_mapped_at: 2026-12-05
---
# Technology Stack

**Analysis Date:** 2026-12-05

## Languages

**Primary:**
- Kotlin 2.4.21 (`gradle/libs.versions.toml` `kotlin`). Used for all backend modules under `backend/`, the tooling under `tooling/`, and the Gradle convention plugins in `build-logic/src/main/kotlin/`

**Secondary:**
- Gradle Kotlin DSL (`*.gradle.kts`) for every build script
- Shell (`scripts/`, `compose/postgres/init/01-service-databases.sh`), formatted by shfmt through Spotless
- YAML/TOML for config: `compose.yaml`, `compose/infra.yaml`, `mise.toml`, `qodana.yaml`, `lefthook.yml`, `renovate.json5`
- TypeScript/React: **not present**. `frontend/` and `docs-site/` do not exist yet. Only `.nvmrc` and the root `verifyNodeVersion` task (`build-logic/src/main/kotlin/courses.root.gradle.kts`) exist, for the Node tooling (Prettier through Spotless, renovate and MCP servers through mise)

## Runtime

**Environment:**
- JDK 25. The single source is `.java-version`, read by mise (`idiomatic_version_file_enable_tools`) and by the Gradle toolchain (`courses.root.gradle.kts`, foojay resolver 1.0.0)
- Node.js 26. The single source is `.nvmrc`. It runs only the tooling, there is no app code

**Package Manager:**
- Gradle 9.9.3 wrapper, checksum-pinned (`gradle/wrapper/gradle-wrapper.properties`)
- mise (min `2026.11.14`) for CLI tools, `locked = true` with checksums in `mise.lock` (`mise.toml`)
- Lockfiles: `mise.lock` is present. Python tool locks are in `.mise/locks`
- Gradle properties (`gradle.properties`): configuration cache (problems=fail), build cache, parallel, isolated projects, `group=io.github.aanbrn.courses`

## Frameworks

**Core:**
- Axon Framework (OSS) 5.4.2 (`axon-messaging`, `axon-eventsourcing`, `axon-modelling`, `axon-kotlin`). Supplies the DCB decision models (`@EventSourced`, `@EventTag`, `EventCriteria`, `SourcingCondition`) in `backend/command-service`
- Axoniq Framework 5.4.2 (`axoniq-spring-boot-starter`, `axon-server-connector`). These connect the app to Axon Server (see ADR-0005)
- Spring Boot 4.1.3 BOM. `backend/command-service` uses `spring-boot-starter-actuator` plus `spring-boot-starter-webflux`, and exposes only health endpoints (D-28)
- Jackson 3.3.0 (`tools.jackson`), aligned explicitly through `:platform`, with `jackson-module-kotlin`. Axon uses it via `axon.converter.general: jackson`. The `CoursesJsonModule` lives in `backend/serialization-jackson` (ADR-0007)
- java-uuid-generator 5.2.0 generates the UUIDv7 entity IDs (`backend/contracts/kernel`, ADR-0025)

**Testing:**
- JUnit 6.1.3 (BOM)
- Kotest 6.2.7: `kotest-assertions-core` and `kotest-property` only, not the runner
- `axon-test` (`AxonTestFixture`) and `axon-kotlin-test`
- Testcontainers 2.0.5 plus `axoniq-testcontainer`, wrapped in `backend/test-support`
- Awaitility (Boot-managed)
- Konsist 1.0.0-beta.1 runs the architecture rules in `backend/architecture-rules` and `tooling/code-rules`
- Test levels are JVM Test Suites (`test`, `componentTest`, `integrationTest`, `architectureTest`) set up in `build-logic/src/main/kotlin/courses.test-suites.gradle.kts` (ADR-0010)

**Build/Dev:**
- Convention plugins in `build-logic/src/main/kotlin/`: `courses.settings`, `courses.root`, `courses.kotlin-library`, `courses.test-suites`, `courses.architecture-tests`, `courses.coverage`, `courses.governance`, `courses.licences`
- Spotless 8.12.0 with ktfmt 0.65 (kotlinlang style), Prettier 3.10.1, taplo and shfmt
- detekt 2.0.0-alpha.6, Dokka 2.3.0, Kover 0.9.11 (`checkCoverageTiers`), CycloneDX 3.6.1
- Qodana `jetbrains/qodana-jvm-community:2026.3` (digest-pinned, `qodana.yaml`, ADR-0018) via `scripts/qodana.sh`
- lefthook 2.2.4 for pre-commit (`lefthook.yml`)
- mise tools: gitleaks, actionlint, shellcheck, zizmor, editorconfig-checker, typos, vale (ADR-0019), reuse, gradle-profiler, renovate 45.3.2, jq, gh
- Container image builds: decided as Cloud Native Buildpacks (`bootBuildImage`, ADR-0008), but the Spring Boot Gradle plugin is **not applied yet** (comment in `backend/command-service/build.gradle.kts`: Phase 6)

## Key Dependencies

**Critical:**
- `io.axoniq.framework:axoniq-spring-boot-starter` and `axon-server-connector` 5.4.2. Without them there is no DCB event store
- `org.axonframework:axon-eventsourcing` 5.4.2, for DCB criteria and append conditions
- `tools.jackson.module:jackson-module-kotlin`, for payload serialization of Kotlin value types

**Infrastructure:**
- `:platform` (`platform/build.gradle.kts`) is a `java-platform` that imports the Spring Boot, Axon, Axoniq, Testcontainers, Jackson, Kotlin, JUnit and Kotest BOMs. It also constrains `kotlin-stdlib` (above Boot's version), `java-uuid-generator` and `konsist`. All versions come from the catalog
- `org.postgresql:postgresql`. Used only by the `backend/test-support` component tests today

## Configuration

**Environment:**
- `backend/command-service/src/main/resources/application.yml` sets `axon.axonserver.servers: localhost:8124`, the Jackson converter, health-only actuator exposure, and `courses.command.retry.*` (ConflictRetryProperties, ADR-0024)
- `.env.example` documents the optional vars. `.env` exists but is untracked
- Image references live only in the catalog (`image-axonserver`, `image-postgres`, `image-ryuk`, `image-mermaid-cli`). `./gradlew generateComposeVersions` writes them into `compose/versions.env`, and `checkComposeVersions` / `checkImageReferences` guard the copy

**Build:**
- `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`, `build-logic/`, `gradle.properties`, `.editorconfig`, `.prettierrc.yaml`, `.taplo.toml`, `config/` (detekt, vale and others)

## Platform Requirements

**Development:**
- mise, JDK 25, Docker (Colima works; Docker Desktop is not required), and `docker compose up -d --wait` (ADR-0011). `tooling/doctor` checks the environment

**Production:**
- Production deployment is out of scope. The target is local docker compose. Only `axonserver` and `postgres` are in compose today. The application services (query, automation, bff) are not present yet

---

*Stack analysis: 2026-12-05*
