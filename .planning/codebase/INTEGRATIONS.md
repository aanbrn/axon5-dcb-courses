---
last_mapped_commit: eff94c57e3a97c22c38c71ca396bbe7d315c776b
last_mapped_at: 2026-12-05
---
# External Integrations

**Analysis Date:** 2026-12-05

## APIs & External Services

**Event store / message routing:**
- Axon Server 2026.1.8-nonroot (DCB `default` context), digest-pinned in `gradle/libs.versions.toml` and run by `compose/infra.yaml`
  - SDK/Client: `io.axoniq.framework:axon-server-connector` via `axoniq-spring-boot-starter` (`backend/command-service`)
  - Connection: gRPC `localhost:8124` (`application.yml` `axon.axonserver.servers`). HTTP/UI is on `8024`. Both are bound to loopback only
  - Boot flags: `AXONIQ_AXONSERVER_STANDALONE_DCB=true` and devmode. There is no init container, because calling `/v2/cluster/init` twice corrupts Raft
- AxonIQ Platform (optional licence registration, ADR-0005)
  - Auth: `AXONIQ_PLATFORM_AUTHENTICATION` (`<environment-id>:<token>`), passed through from `.env`. Never set it empty (UP-0006). Without it the server stops after about 12 hours
  - The Platform client starter is not a dependency

**Developer tooling services (not runtime):**
- MCP servers context7 and Playwright, started from `.mcp.json` via mise (ADR-0014)

## Data Storage

**Databases:**
- PostgreSQL 18.7 (`compose/infra.yaml`). `compose/postgres/init/01-service-databases.sh` creates the service databases and the `query_service` / `automation_service` roles
  - Connection: `POSTGRES_PASSWORD`, `QUERY_SERVICE_DB_PASSWORD`, `AUTOMATION_SERVICE_DB_PASSWORD`, `POSTGRES_PORT` (dev defaults, see `.env.example`)
  - Client: no application uses it yet. Only the `backend/test-support` component tests use the JDBC driver. Spring Data JDBC, Flyway and the token store are not present

**File Storage:**
- Local filesystem only (Docker volumes `as-data`, `as-events`, `as-log`, `pg-data`)

**Caching:**
- None

## Authentication & Identity

**Auth Provider:**
- None. The dev Axon Server has no access control, which is why its ports are bound to loopback only

## Monitoring & Observability

**Error Tracking:**
- None

**Logs:**
- Logback (`logback-classic`, only on test runtimes) and the Spring Boot default logging. The actuator health probes are on in `backend/command-service`. OpenTelemetry/LGTM are not present

## CI/CD & Deployment

**Hosting:**
- None (local docker compose only)

**CI Pipeline:**
- GitHub Actions in `.github/workflows/`: `ci.yml` (jobs build, integration-test, functional-test), `codeql.yml` (ADR-0002), `governance.yml` (ADR-0003), `gradle-wrapper-validation.yml`, `labels.yml`, `scorecard.yml`, `settings-drift.yml`. Actions are SHA-pinned (ADR-0001)
- Maven Central mirror composite action `.github/actions/maven-central-mirror` (ADR-0016)
- Renovate (`renovate.json5`, `config:best-practices`) handles dependency updates
- Qodana gate via `scripts/qodana.sh`

## Environment Configuration

**Required env vars:**
- None. A fresh clone runs with no `.env` file. Everything is optional, see `.env.example`
- Test-time: `TESTCONTAINERS_RYUK_CONTAINER_IMAGE` is set from the catalog (`tooling/doctor/build.gradle.kts`, test tasks)

**Secrets location:**
- An untracked `.env` file at the repository root (present; not read). gitleaks runs in hooks and CI

## Webhooks & Callbacks

**Incoming:**
- None

**Outgoing:**
- None

---

*Integration audit: 2026-12-05*
