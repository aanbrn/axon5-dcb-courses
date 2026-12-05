---
last_mapped_commit: 1c205eee30be93ab689c5922e74df1e5a8f84a9e
last_mapped_at: 2026-12-05
---
# External Integrations

**Analysis Date:** 2026-12-05

## APIs & External Services

**Event store and message routing:**
- Axon Server 2026.1.8 (`docker.axoniq.io/axoniq/axonserver:2026.1.8-nonroot@sha256:90a4...`, catalog entry
  `image-axonserver` in `gradle/libs.versions.toml`) - the DCB event store of the system. The command service sources
  and conditionally appends events through it.
  - SDK/Client: `io.axoniq.framework:axon-server-connector` (gRPC, pulls `io.axoniq:axonserver-connector-java`), wired
    by `io.axoniq.framework:axoniq-spring-boot-starter`.
  - Address: `axon.axonserver.servers: localhost:8124` in
    `backend/command-service/src/main/resources/application.yml`. In Compose the gRPC port is `8124` and the HTTP
    dashboard/actuator `8024`, both published on `127.0.0.1` only (`compose/infra.yaml`).
  - DCB context: created at boot by `AXONIQ_AXONSERVER_STANDALONE_DCB=true` (never through `/v2/cluster/init`, which
    corrupts the Raft group on a second call). Dev mode `AXONIQ_AXONSERVER_DEVMODE_ENABLED=true`, update checker off.
  - Auth: none (development Axon Server has no access control). Optional `AXONIQ_PLATFORM_AUTHENTICATION`
    (`<environment-id>:<token>`) passed through from `.env` to lift the ~12-hour limit of an unregistered server
    (`docs/adr/0005-axon-server-licence-and-platform-token.md`). Never set it to an empty value (UP-0006 in
    `docs/upstream/0006-empty-platform-token.md`).
  - Licence: Axoniq Terms of Service, free for development and CI; exceptions recorded in
    `governance/dependency-licences.json` and `NOTICE`.

**How the command service uses the event store (all in `backend/command-service/src/main/kotlin/io/github/aanbrn/courses/command/`):**
- Decision models source events by tag through `EventStore.transaction(...).source(EventCriteria.havingTags(...))`;
  tags come from `KotlinTagResolver.kt` (replaces Axon's default `TagResolver`, UP-0004).
- `idempotency/IdempotencyInterceptor.kt` sources `idempotency=<key>` inside the command's transaction so the key
  joins the append condition.
- `capture/DecisionCaptureEngine.kt` decorates the `@Internal` `EventStorageEngine` to observe conditional appends
  (UP-0001).
- `capture/DecisionRecordPublisher.kt` appends `DecisionRecorded` diagnostic events with
  `EventStore.publish(null, batch)` from a daemon thread with a bounded queue (best effort, unconditioned).
- `retry/ConflictRetry.kt` decorates the `CommandBus` to retry DCB append conflicts with full-jitter backoff
  (`courses.command.retry.*`), throwing `CommandOverloadedException` when exhausted (UP-0003, UP-0021).
- Wire these through `CommandServiceConfigurationEnhancer.kt` (`ConfigurationEnhancer` registering components and
  decorators). Add new Axon infrastructure hooks there, not as ad-hoc Spring beans.

**AxonIQ Platform:**
- Optional only, through the Axon Server container's `AXONIQ_PLATFORM_AUTHENTICATION` variable. No Platform client
  library (`axoniq-platform-spring-boot-starter`) is on any classpath.

**Third-party HTTP APIs:** None detected in application code.

## Data Storage

**Databases:**
- Axon Server event store (see above) - the only store the existing code writes to.
- PostgreSQL 18.7 (`postgres:18.7@sha256:eb63...`, catalog entry `image-postgres`) - provisioned in
  `compose/infra.yaml` with one login role and database per service (`query_service`, `automation_service`) created by
  `compose/postgres/init/01-service-databases.sh` (passwords bound as psql variables, never spliced into SQL).
  - Connection: host `127.0.0.1:${POSTGRES_PORT:-5432}`; passwords `POSTGRES_PASSWORD`,
    `QUERY_SERVICE_DB_PASSWORD`, `AUTOMATION_SERVICE_DB_PASSWORD` with development defaults in `compose/infra.yaml`.
  - Client: none in production code. No service module connects to PostgreSQL; no JDBC/JPA/Flyway dependency exists
    outside the test-only `org.postgresql:postgresql` of `backend/test-support` (component test of
    `PostgresEnvironment`).
- Volumes: `as-data`, `as-events`, `as-log` (Axon Server), `pg-data` mounted at `/var/lib/postgresql` (PostgreSQL 18
  layout). `docker compose down -v` resets them and re-arms the init script.

**Test containers:**
- `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/AxonServerEnvironment.kt` - lazy
  singleton `AxonServerContainer` (`withDevMode(true)`, `withDcbContext(true)`, `withReuse(true)`); honours
  `-Pcourses.axonserver.external=localhost:8124` to use an already running server.
- `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/PostgresEnvironment.kt` - lazy singleton
  `PostgreSQLContainer` with reuse.
- `backend/test-support/src/main/kotlin/io/github/aanbrn/courses/testsupport/ContainerImages.kt` - reads image
  references from system properties set by Gradle; fails when a test runs outside Gradle. Never hard-code an image
  literal in a test.
- Ryuk reaper `testcontainers/ryuk:0.14.0@sha256:...` pinned through `TESTCONTAINERS_RYUK_CONTAINER_IMAGE`.

**File Storage:**
- Local filesystem only.

**Caching:**
- None at runtime. Gradle build cache and GitHub Actions caches (written from `main` only) in CI.

## Authentication & Identity

**Auth Provider:**
- None. The command service exposes only actuator health over HTTP; Axon Server and PostgreSQL ports bind to the
  loopback interface.

## Monitoring & Observability

**Error Tracking:**
- None.

**Logs:**
- Production code logs through `System.Logger` (`System.getLogger(...)`, e.g. in `capture/DecisionCaptureEngine.kt`,
  `capture/DecisionRecordPublisher.kt`, `retry/ConflictRetry.kt`); Spring Boot routes it to its default logging.
  Payloads are never logged.
- Tests use Logback at root level WARN (`src/componentTest/resources/logback-test.xml`,
  `src/integrationTest/resources/logback-test.xml`).

**Health:**
- Spring Boot Actuator `health` with liveness/readiness probes (`management.endpoint.health.probes.enabled=true`).
- Axon Server Compose healthcheck: `curl http://localhost:8024/actuator/health`; PostgreSQL: `pg_isready` over TCP.

**Metrics / tracing:** Not detected (no Micrometer Axon metrics, OpenTelemetry or LGTM stack).

## CI/CD & Deployment

**Hosting:**
- Not applicable; local runtime only via `docker compose up -d --wait` (`compose.yaml` includes
  `compose/infra.yaml` with `env_file: compose/versions.env`). Optional `probe` profile proves in-network reachability.

**CI Pipeline:** GitHub Actions, every action pinned by commit SHA with a version comment.
- `.github/workflows/ci.yml` - jobs `build`, `integration-test` (all suites plus aggregated Kover coverage, summary
  in the job summary, HTML report as artifact), `functional-test` (build-logic TestKit lanes), `compose-smoke`
  (real stack, host and in-network scenarios), `lint` (actionlint, zizmor, shellcheck, editorconfig-checker, reuse,
  typos, Vale, renormalisation, Renovate config validation, `docker compose config`, shell tests), `doctor`,
  `upstream-records`, `secrets` (gitleaks CLI), `qodana`; aggregated by the required `ci-success` job. Gradle steps run
  through `scripts/ci/retry-on-rate-limit.sh`.
- `.github/workflows/codeql.yml` - CodeQL for `actions` only (Kotlin extractor blocked, UP-0010); weekly schedule.
- `.github/workflows/scorecard.yml` - OpenSSF Scorecard, SARIF uploaded, results published.
- `.github/workflows/governance.yml` - `governance-success`: governed paths need the `governance-approved` label and
  branch names must match `gsd/phase-<N>-<slug>` (or bot prefixes); scripts `scripts/governance/list-pr-files.sh`,
  `scripts/governance/check-pr.sh`.
- `.github/workflows/gradle-wrapper-validation.yml`, `.github/workflows/labels.yml` (labels from
  `.github/labels.yml` via `crazy-max/ghaction-github-labeler`), `.github/workflows/settings-drift.yml` (read-only
  comparison against `.github/rulesets/main.json` and `.github/repository-settings.json`).
- Dependency downloads in CI go through a Google-hosted Maven Central mirror
  (`https://maven-central.storage-download.googleapis.com/maven2/`) installed as a Gradle init script by
  `.github/actions/maven-central-mirror/action.yml` from `scripts/ci/maven-central-mirror.init.gradle.kts`
  (`docs/adr/0016-ci-dependency-downloads.md`). Local builds use `mavenCentral()` and the Gradle Plugin Portal.
- Dependency updates: Renovate (Mend Renovate GitHub App) configured in `renovate.json5` -
  `config:best-practices`, digest pinning of actions, 7-day `minimumReleaseAge`, no automerge by default, custom
  managers for `.java-version`, `.qodana/axon-plugin.properties` (JetBrains Marketplace datasource) and
  `governance/gsd-version`.
- Releases: Not detected (no release-please configuration file in the repository).

## Environment Configuration

**Required env vars:**
- None. A fresh clone runs `docker compose up -d --wait` without a `.env`; every Compose variable has a default.

**Optional env vars (documented in `.env.example`):**
- `AXONIQ_PLATFORM_AUTHENTICATION` - Axon Server Platform token; leave unset rather than empty.
- `POSTGRES_PASSWORD`, `QUERY_SERVICE_DB_PASSWORD`, `AUTOMATION_SERVICE_DB_PASSWORD` - development passwords.
- `POSTGRES_PORT` - host port of PostgreSQL.
- `COURSES_TESTKIT_DIR` - TestKit home for build-logic functional tests (set in CI).
- Gradle property `courses.axonserver.external` - address of an already running Axon Server for the infrastructure
  suites.

**Secrets location:**
- Local: untracked `.env` in the repository root (present; git-ignored through `.env` / `.env.*` with
  `!.env.example`). Compose reads it itself; it is never listed as an `env_file`.
- CI: GitHub secrets `GRADLE_ENCRYPTION_KEY` (Gradle configuration-cache encryption in `setup-gradle`) and
  `SETTINGS_READ_TOKEN` (read-only token for `settings-drift.yml`; the job skips when absent); repository variable
  `SETTINGS_DRIFT_SECTIONS`. CI uses no Platform token and no registry login (images are pulled anonymously).

## Webhooks & Callbacks

**Incoming:**
- None.

**Outgoing:**
- None from application code. Axon Server optionally connects outbound to the AxonIQ Platform when a token is set.

## Developer Tooling Integrations

- MCP servers for Claude Code in `.mcp.json`, started through `mise x --`: Context7 (`npm:@upstash/context7-mcp`
  4.9.1) and Playwright (`npm:@playwright/mcp` 0.0.86, output in `.playwright-mcp/`).
- Claude Code plugins referenced in `.claude/settings.json`: `axoniq-app-development`, `gradle-skills`; project skills
  in `.claude/skills/` (`dynamic-consistency-boundaries`, `spike-findings-axon5-dcb-courses`, `verify-touched-modules`).
- GSD version pinned in `governance/gsd-version` (1.23.0), config policy in `governance/gsd-config-policy.json`.

---

*Integration audit: 2026-12-05*
