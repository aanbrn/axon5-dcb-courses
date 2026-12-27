# Axon 5 DCB Courses

## What This Is

A reference implementation of the classic "students subscribe to courses" domain built on Axon Framework 5 using Dynamic Consistency Boundaries (DCB) instead of aggregates, inspired by the article "Killing the Aggregate". It is a learning example engineered to production-grade standards — architecture, code, tests, documentation, CI/CD and observability — aimed at the community (developers moving from Axon 4 aggregates to DCB), at the author's own deep learning, and as a portfolio/showcase piece.

## Core Value

Show convincingly — in working, tested, documented code — how DCB enforces business invariants that span multiple entities (course capacity, per-student limits, unique names, transfers, schedule conflicts) without aggregates, and why that is better than the aggregate-based approach.

## Requirements

### Validated

- ✓ Repository foundation: one-command build (`./gradlew build`) over `build-logic` conventions, the version catalog and `:platform`, with pinned tools from `mise.toml` — Phase 1
- ✓ Every produced artifact type auto-formatted and style-checked (pre-commit hook, CI), with REUSE licence compliance and normalised line endings — Phase 1
- ✓ Secret leak detection in the repository (gitleaks over the full history in CI and on staged files in the pre-commit hook) — Phase 1
- ✓ Automated dependency and tool version update tracking (Renovate with grouping and a 7-day minimum release age) — Phase 1
- ✓ Repository governance as code: `main` ruleset, settings drift check, `governance-approved` label gate and GSD config policy — Phase 1
- ✓ Course creation with a unique course name, compared in a canonical normalised form and enforced by one DCB decision without a registry or saga — Phase 3
- ✓ Student registration — Phase 3
- ✓ Subscribe student to course / unsubscribe student from course — Phase 3
- ✓ Invariant: course capacity is never exceeded, proven under real concurrent subscriptions on Axon Server — Phase 3
- ✓ Invariant: per-student limit on the number of subscribed courses, proven under real concurrency — Phase 3
- ✓ Command service (DCB decision logic) with decision records, idempotency keys inside the decision and bounded conflict retry with a typed overload — Phase 3
- ✓ Unit tests (given-when-then for DCB decisions), integration tests on Axon Server, architecture tests and code coverage measurement with tiered gates and a CI coverage report — Phase 3

### Active

**Domain (write side, DCB):**
- [ ] Course lifecycle: rename course, change course capacity (creation shipped in Phase 3)
- [ ] Invariant: a renamed course releases its old name (uniqueness on creation shipped in Phase 3)
- [ ] Atomic transfer of a student from one course to another (one decision spanning three entities)
- [ ] Waiting list: subscribing to a full course enqueues the student; a freed seat automatically subscribes the next student
- [ ] Course schedule slots; a student cannot subscribe to courses with overlapping schedules

**CQRS:**
- [ ] Clear separation of command side (DCB decisions over the event store) and query side (projections into dedicated read models)
- [ ] Queries served via QueryBus; live updates via subscription queries

**Services:**
- [ ] Query/projection service (read models)
- [ ] Automation service (event-driven processes such as the waiting list)
- [ ] API gateway/BFF exposing a REST API with OpenAPI specification
- [ ] Axon Server as DCB-capable event store and message routing between services

**UI (React + TypeScript):**
- [ ] Modern, polished, functional UI covering all business operations
- [ ] Real-time updates of views (SSE/WebSocket backed by subscription queries)
- [ ] Event explorer: browse events with tags and see which events formed the consistency boundary of a given command
- [ ] Concurrency demo: many students racing for the last seat, visibly preserving the invariant
- [ ] Demo role switcher (admin / student X) instead of real authentication

**Quality & testing:**
- [ ] Component tests per service (command service covered since Phase 3)
- [ ] Integration tests with databases for the read side (Axon Server integration tests live since Phase 3)
- [ ] End-to-end tests through the browser (Playwright)
- [ ] Load test of concurrent subscriptions (Gatling or k6)
- [ ] Documented, idiomatic Kotlin code

**CI/CD & supply chain:**
- [ ] GitHub Actions: build, all test levels, coverage, static analysis, container image build (build and static analysis live since Phase 1; coverage and images pending)
- [ ] Vulnerability scanning of dependencies and built container images

**Observability:**
- [ ] Metrics, tracing and logs via OpenTelemetry with Grafana stack in docker compose
- [ ] Optional connection to AxonIQ Platform (author has an account and token for verification)

**Documentation:**
- [ ] Presentable README (overview, quick start, screenshots/diagrams)
- [ ] Architecture documentation: ADRs, C4 diagrams, Event Modeling / Event Storming artifacts, documentation site
- [ ] Explanation of DCB concepts as applied in this project
- [ ] Comparison with the Axon 4 aggregate approach (documentation only: diagrams and snippets showing how each scenario would look with aggregates and why it is worse)
- [ ] "How this was built" section: AI-assisted development process, with planning history kept in `.planning/` and lessons learned

**Runtime:**
- [ ] Whole system runs locally with docker compose

### Out of Scope

- Authentication/authorization (OAuth2/OIDC, Keycloak) — deferred to v2; demo role switcher keeps focus on DCB
- Working aggregate-based implementation in code — comparison lives in documentation only; a parallel implementation would roughly double the effort
- Splitting the write side by entity (separate course/student command services) — contradicts the core DCB idea, since invariants span courses and students
- Kubernetes/cloud deployment — docker compose is enough for a reference example

## Context

- The author has hands-on experience with Axon Framework 4 and its aggregate-based model, and recognized the problems described in "Killing the Aggregate" from practice.
- Axon Framework 5 introduces DCB support; the project is a way to learn it deeply and produce a reference others can follow.
- A second goal is to explore AI-assisted development; the process itself (GSD planning artifacts, decisions, lessons) is part of the deliverable.
- Audience is broad: community (public GitHub repo, "before/after" emphasis), self-study, and portfolio/article material.
- Axon 5 and its DCB support are new — APIs, Axon Server DCB support and Spring Boot integration must be verified against current official docs rather than assumed.
- Author has an AxonIQ Platform account and token, so the integration can be verified for real.

## Constraints

- **Tech stack (backend)**: Kotlin + Spring Boot + Axon Framework 5 — author's choice; idiomatic Kotlin over Java-style code
- **Event store**: Axon Server (DCB-capable) — native AxonIQ store with DCB support, run in Docker
- **Architecture**: multiple services split by CQRS role (command / query / automation) plus API gateway/BFF — makes CQRS and Axon location transparency visible
- **Frontend**: React + TypeScript, organised by Feature-Sliced Design (FSD) and enforced by Steiger
- **Test build structure**: Gradle JVM Test Suites for test levels, Java Test Fixtures for shared test helpers
- **Formatting**: every produced artifact is auto-formatted and style-checked (locally via pre-commit hook, enforced in CI)
- **Runtime**: docker compose for local run of the entire system
- **Quality bar**: "highest professional class" — every artifact (code, tests, docs, CI) must be reference quality
- **Language**: all code, docs and repository artifacts in English

## Key Decisions

| Decision | Rationale | Outcome |
|----------|-----------|---------|
| DCB instead of aggregates | Core subject of the project; invariants span multiple entities | ✓ Good — Phase 3 enforces unique name, capacity and the per-student limit in single decisions, proven under real concurrency |
| Kotlin + Spring Boot | Author preference; concise, modern | — Pending |
| Axon Server as event store | Native DCB support from AxonIQ | — Pending |
| Services split by CQRS role (command / query / automation + BFF), not by entity | DCB invariants span courses and students; role split showcases CQRS | — Pending |
| One narrow decision model per command slice (ADR-0026) | A shared model reads everything its commands need and collides as often as an aggregate | ✓ Good — Phase 3 |
| Decision records as diagnostic events, idempotency keys inside the decision (ADR-0020, ADR-0021) | DCB decisions have no single stream to replay; a resend must not need a second source of truth | ✓ Good — Phase 3 |
| Scenario-led `Coming from aggregates` sections, with their shape checked by `scripts/adr/check-coming-from-aggregates.sh` and their clarity confirmed by the author's reading (DOC-03, ADR-0044) | Correct but abstract ADR bridges did not reach a reader who knows aggregates (UAT gap G-03-116) | ✓ Good — Phase 3; to extend to the Phase 13 site (SEED-261201-dw3). The fresh-agent reader test that also gated them was removed on 2026-12-12 (quick task 261212-vcw, ADR-0044) |
| Aggregate comparison only in docs | Keeps scope manageable while preserving the "before/after" story | — Pending |
| No auth in v1, demo role switcher | Keeps focus on DCB; auth deferred to v2 | — Pending |
| AI-assisted process documented as part of the reference | Second learning goal of the author | — Pending |
| Single source of truth for versions per ecosystem (INFRA-09) | No duplicated versions; native mechanisms per ecosystem keep Renovate working | ✓ Phase 1 for catalog, `.java-version`, `.nvmrc`, `mise.toml` and Action SHAs (`checkBuildScripts` rejects literals); Phase 2 for the compose and Testcontainers images (`checkComposeVersions`, `checkImageReferences`); pnpm and the Paketo images follow in Phases 5 and 6 |
| TypeID for entity IDs (ADR-0007) | Client-generatable, time-ordered, readable and type-safe in event explorer/logs; immutable in events, so decided up front | ✓ Phase 2 (IDEM-04): the project's own Kotlin codec, checked against the official TypeID test vectors (`TypeIdVectorsTest`, ADR-0007); `typeid-js` for TypeScript follows with the frontend in Phase 5 |
| UI phasing: dedicated UI foundation phase, a UI slice in every feature phase (UI-07), a dedicated DCB teaching-UI phase, final UI review | Every feature is demonstrable end to end; showcase UI gets its own design contract | — Pending |
| Storybook + WCAG 2.2 AA (UI-08, UI-09) | Component catalogue and accessibility are part of reference quality | — Pending |
| Git workflow: branch per phase, squash merge only, `main` protected by ruleset (GH-06, GH-07) | Fits GSD ship (built around squash), clean `main`, PR as review point for a solo author | ✓ Live since Phase 1 (ruleset `main` applied 2026-11-22, squash-only merge settings) |
| release-please owns tags and releases, and GSD creates none (GH-05) | Avoid conflicting `vX.Y` (GSD) and `vX.Y.Z` (release-please) tags | ✓ Applied in config |
| Upstream-first: report defects and gaps upstream (ADR-0013) | Be useful to the products we depend on; keep local hacks visible and removable | ✓ Phase 2 (UPS-01 to UPS-04): records in `docs/upstream/` with two-way markers checked by `checkUpstreamRecords`; upstream reports and fixes follow ADR-0030 |
| CLI tools pinned via mise; documented tooling inventory and `doctor` check (TOOL-01, TOOL-02, TOOL-03) | Reproducible environment beyond Gradle-managed tools | ✓ Phase 1: `mise.toml` plus checksum-locked `mise.lock` for four platforms, the tooling inventory kept in sync by `checkToolingInventory`; Phase 2: the `doctor` check (TOOL-03, ADR-0034), run by the required `doctor` job |
| Vetted Claude Code skills plus own project skills (ADR-0014) | Better AI-assisted development; skills are code and must be reviewed | ✓ Phase 2 (AIDEV-01, AIDEV-03): third-party skills vetted under ADR-0014 and enabled as plugins, project skills tracked in the repository (ADR-0043); their plugin follows in Phase 8 (AIDEV-02) |
| Frontend and docs site as Gradle subprojects (INFRA-08) | Explicit build graph and one `./gradlew build` for the whole system | — Pending |
| Cloud Native Buildpacks (Paketo) for all images (CICD-02, ADR-0008) | One consistent image approach; built-in SBOM, base-image rebase, JVM memory tuning | — Pending (pnpm support in the Paketo Node.js buildpack moved to the Phase 2 spikes) |
| JUnit 6 runner + Kotest Assertions/Property (TEST-14) | Native Spring Boot 4, Testcontainers and Gradle Test Suites support; suspend tests in JUnit 6; idiomatic Kotlin assertions and property testing | ✓ Phase 1: JUnit 6.0.3 with Kotest assertions 6.2.7 runs on Kotlin 2.4.21 in the convention sample |
| Gradle JVM Test Suites + Java Test Fixtures | Clean separation of test levels; shared fixtures without duplication | ✓ Phase 2 (TEST-11, TEST-12, ADR-0010): the `test`, `componentTest` and `integrationTest` suites of `courses.test-suites`, shared helpers in `testFixtures` guarded by `checkTestFixtures` |
| FSD for frontend, enforced by Steiger | Explicit frontend architecture, symmetric to backend architecture tests | — Pending |
| Auto-format and style-check all produced artifacts | Consistent reference-quality code regardless of author (human or AI) | ✓ Phase 1 for every current artifact type (Kotlin, KTS, JSON, YAML, Markdown, TOML, shell, text); TS/TSX join with the frontend |
| ktfmt instead of ktlint, with KDoc checked by detekt and Dokka (TEST-10) | ktlint does not format KDoc; KDoc quality is part of reference quality | ✓ Phase 1: ktfmt via Spotless, strict detekt with no baseline, Dokka `failOnWarning`, all proven by TestKit tests |
| Governance gate trusts the pull request's own merge ref (ADR-0003) | One-maintainer repository; a `pull_request_target` split adds risk without a second maintainer | ✓ Accepted residual WR-06; revisit on a second maintainer or external contributors |
| CodeQL analyses workflows only; Kotlin analysis deferred (ADR-0002) | Two extraction spikes saw no Kotlin source under isolated projects | — Deferred with re-enable criteria in ADR-0002 |
| Gradle dependency locking and `verification-metadata.xml` deferred to Phase 6 | No runtime dependencies yet; checksum verification lands with the release pipeline | — Deferred |
| Python and uv pinned in `mise.toml` for the pipx tools | Installing pipx tools from their committed dependency locks needs uv >= 0.12.10 and a mise-installed interpreter (CI failure on PR #2) | ✓ Phase 1 |
| A dependency whose version a BOM manages may move ahead of that BOM through explicit `:platform` alignment (INFRA-11, ADR-0045); the modules of one release train move only together | Fixes and security releases often cannot wait for the next release of the BOM owner; CI, not the BOM owner's version, proves compatibility (from Phase 2 also by serialization round-trip tests). Replaces the planner-introduced "Jackson mirrors Spring Boot" rule | ✓ 2026-11-22 (author decision) |
| Node.js 26 LTS instead of 24 | Node 26 became LTS (Lithium) in October 2026; switching before any frontend code exists is the cheapest point | ✓ 2026-11-22 (author decision) |
| Maximum line width 120 for every formatted artifact, with detekt `MaxLineLength` 140 as a backstop for lines no formatter can break (`maxLineWidth` in `courses.formatting.gradle.kts`) | Long DCB and Axon type names and annotations wrap badly at 100 columns; 120 is the IntelliJ, Spring and Axon convention; switching before any domain code exists is the cheapest point. Trade-off: less room for side-by-side diffs and wider code blocks on the docs site | ✓ 2026-11-22 (author decision) |
| The `renovate[bot]` version-only governance exemption covers the version moves of mise sidecar lockfiles (ADR-0041) | Every `npm:renovate` or `pipx:reuse` bump moved its sidecar lock to a new versioned directory and needed the label by hand, which also stopped the mise patch automerge | ✓ 2026-11-22 (author decision) |
| A JVM test class name ends with the suffix of its Gradle test suite (ADR-0010); Playwright `*.spec.ts`, Vitest `*.test.ts(x)` and Gatling `*Simulation` keep their runners' conventions | One subject is tested at several levels (`SubscribeDecisionTest`, `SubscribeDecisionIntegrationTest`), so suffixes keep class names unique across suites and show the level in IDE, CI reports, Kover and stack traces; full words match the existing `*FunctionalTest` and need no decoding, and Gradle suites do not need an `IT` marker to select tests | ✓ 2026-11-22 (author decision; applied from Phase 2, TEST-11) |
| Qodana JVM Community is a required CI gate at zero problems with no baseline; ADR-0018 decides its profile, Spring entry point and Axon Framework plugin | The compiler, detekt and ktfmt cannot see the inspections that only IntelliJ IDEA reports | ✓ 2026-11-22 (author decision) |
| Gradle wrapper 9.9.3 adopted on 2026-12-01 as an exception to the seven-day Renovate cooldown (ADR-0046) | Qodana's `LatestMinorVersion` inspection failed the required `qodana` gate on every pull request until the wrapper moved | ✓ 2026-12-01 (author decision) |
| The CI `functional-test` job skips the build-logic TestKit suite on a pull request that changes none of its inputs (ADR-0033) | The suite is the longest CI job, and most pull requests cannot change its result | ✓ 2026-12-01 (author decision) |
| Renovate rebases the pull requests it does not automerge only when they conflict (`rebaseWhen: "conflicted"` in `renovate.json5`) | Every merge to `main` rebased every open Renovate pull request and reran all its CI jobs | ✓ 2026-12-01 (author decision) |
| The `main` ruleset binds administrators and requires no approval (ADR-0037) | Scorecard's Branch-Protection check warned that the rules did not bind administrators, and with one maintainer a required approval would block every merge | ✓ 2026-12-02 (author decision) |
| Renovate alone keeps the Gradle wrapper current, and the committed Qodana profile switches `LatestMinorVersion` off (ADR-0018) | The inspection failed every pull request from the day a newer Gradle appeared, while Renovate proposes the wrapper only after its seven-day cooldown | ✓ 2026-12-02 (author decision) |

## Evolution

This document evolves at phase transitions and milestone boundaries.

**After each phase transition** (via `/gsd-transition`):
1. Requirements invalidated? → Move to Out of Scope with reason
2. Requirements validated? → Move to Validated with phase reference
3. New requirements emerged? → Add to Active
4. Decisions to log? → Add to Key Decisions
5. "What This Is" still accurate? → Update if drifted

**After each milestone** (via `/gsd-complete-milestone`):
1. Full review of all sections
2. Core Value check — still the right priority?
3. Audit Out of Scope — reasons still valid?
4. Update Context with current state

---
*Last updated: 2026-12-01 after Phase 3*
